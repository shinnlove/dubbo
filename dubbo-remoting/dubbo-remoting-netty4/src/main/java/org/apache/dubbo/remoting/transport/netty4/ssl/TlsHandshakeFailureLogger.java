/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.dubbo.remoting.transport.netty4.ssl;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;

import java.util.concurrent.TimeUnit;
import java.util.function.LongSupplier;

/**
 * 保存Netty 4 传输所需的{@code clock}、{@code windowStart}、{@code logged}。
 *
 * Records bounded summaries for failures during TLS negotiation.
 *
 * @date 2026/11/29
 */
public final class TlsHandshakeFailureLogger {

    private static final long WINDOW_NANOS = TimeUnit.SECONDS.toNanos(10);
    private static final int MAX_PER_WINDOW = 5;
    private static final int MAX_TEXT_LENGTH = 2048;

    /** 记录 TlsHandshakeFailureLogger 的运行日志。 */
    private final ErrorTypeAwareLogger logger;

    /** 在 构造函数 中通过 {@code getAsLong} 访问的 {@code LongSupplier}。 */
    private final LongSupplier clock;

    private long windowStart;
    private int logged;
    private long suppressed;

    /**
     * 沿用本类的构造流程，以 {@code logger, System::nanoTime} 作为委托参数。
     *
     * @param logger 日志记录器
     */
    public TlsHandshakeFailureLogger(ErrorTypeAwareLogger logger) {
        this(logger, System::nanoTime);
    }

    /**
     * 构造时保存日志记录器、{@code clock}。
     *
     * @param logger 日志记录器
     */
    TlsHandshakeFailureLogger(ErrorTypeAwareLogger logger, LongSupplier clock) {
        this.logger = logger;
        this.clock = clock;
        this.windowStart = clock.getAsLong();
    }

    /**
     * {@code !logger.isErrorEnabled()} 成立时直接结束处理。内部调用 {@link #admit}。
     *
     * @param code 代码
     * @param failure 失败
     */
    public void log(String code, String phase, Throwable failure) {
        if (!logger.isErrorEnabled()) {
            return;
        }
        long skipped = admit();
        if (skipped < 0) {
            return;
        }

        StringBuilder message = new StringBuilder(phase);
        if (skipped > 0) {
            message.append(", previous window suppressed ").append(skipped).append(" TLS failures");
        }
        appendFailure(message, failure);
        logger.error(code, "", "", message.substring(0, Math.min(message.length(), MAX_TEXT_LENGTH)));
    }

    /**
     * 相关处理委托给 {@code clock.getAsLong}。
     */
    private synchronized long admit() {
        long now = clock.getAsLong();
        long previousSuppressed = 0;
        if (now - windowStart >= WINDOW_NANOS) {
            windowStart = now;
            logged = 0;
            previousSuppressed = suppressed;
            suppressed = 0;
        }
        if (logged >= MAX_PER_WINDOW) {
            suppressed++;
            return -1;
        }
        logged++;
        return previousSuppressed;
    }

    /**
     * 追加失败。相关处理委托给 {@code message.length}。
     *
     * @param message 消息
     * @param cause 异常原因
     */
    private static void appendFailure(StringBuilder message, Throwable cause) {
        try {
            for (int depth = 0; cause != null && depth < 4 && message.length() < MAX_TEXT_LENGTH; depth++) {
                message.append(depth == 0 ? ", failure=" : ", caused by=")
                        .append(cause.getClass().getName());
                StackTraceElement[] frames = cause.getStackTrace();
                for (int i = 0; i < Math.min(3, frames.length) && message.length() < MAX_TEXT_LENGTH; i++) {
                    StackTraceElement frame = frames[i];
                    message.append(" at ")
                            .append(frame.getClassName())
                            .append('.')
                            .append(frame.getMethodName())
                            .append(':')
                            .append(frame.getLineNumber());
                }
                Throwable next = cause.getCause();
                cause = next == cause ? null : next;
            }
        } catch (RuntimeException | LinkageError ignored) {
            message.append(", further cause details unavailable");
        }
    }
}
