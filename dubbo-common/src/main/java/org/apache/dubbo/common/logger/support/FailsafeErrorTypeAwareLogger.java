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
package org.apache.dubbo.common.logger.support;

import org.apache.dubbo.common.Version;
import org.apache.dubbo.common.logger.ListenableLogger;
import org.apache.dubbo.common.logger.LogListener;
import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.utils.NetUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;

/**
 * 框架日志中的 {@code FailsafeErrorTypeAwareLogger}。
 * 承接 {@link org.apache.dubbo.common.logger.support.FailsafeLogger} 的约定。
 * 主要处理入口为 {@code onEvent}。
 *
 * A fail-safe (ignoring exception thrown by logger) wrapper of error type aware logger.
 */
public class FailsafeErrorTypeAwareLogger extends FailsafeLogger implements ListenableLogger {

    /**
     * Template address for formatting.
     */
    private static final String INSTRUCTIONS_URL = "https://dubbo.apache.org/faq/%d/%d";

    private static final Pattern ERROR_CODE_PATTERN = Pattern.compile("\\d+-\\d+");

    /**
     * Listeners that listened to all Loggers.
     */
    private static final List<LogListener> GLOBAL_LISTENERS = Collections.synchronizedList(new ArrayList<>());

    /**
     * 监听器集合。
     *
     *  Listeners that listened to this listener.
     */
    private final AtomicReference<List<LogListener>> listeners = new AtomicReference<>();

    /**
     * 将 {@code logger} 传给父类构造器。
     *
     * @param logger 日志记录器
     */
    public FailsafeErrorTypeAwareLogger(Logger logger) {
        super(logger);
    }

    /**
     * 其中读取错误URL的步骤交给 {@link #getErrorUrl}。
     *
     * @param code 代码
     * @param cause 异常原因
     * @param msg 消息
     */
    private String appendContextMessageWithInstructions(
            String code, String cause, String extendedInformation, String msg) {
        return " [DUBBO] " + msg + ", dubbo version: " + Version.getVersion() + ", current host: "
                + NetUtils.getLocalHost() + ", error code: " + code + ". This may be caused by "
                + cause + ", " + "go to "
                + getErrorUrl(code) + " to find instructions. " + extendedInformation;
    }

    /**
     * 读取错误URL。内部调用 {@code error}。
     *
     * @param code 代码
     * @return 错误URL
     */
    private String getErrorUrl(String code) {

        String trimmedString = code.trim();

        if (!ERROR_CODE_PATTERN.matcher(trimmedString).matches()) {
            error("Invalid error code: " + code + ", the format of error code is: X-X (where X is a number).");
            return "";
        }

        String[] segments = trimmedString.split("[-]");

        int[] errorCodeSegments = new int[2];

        try {
            errorCodeSegments[0] = Integer.parseInt(segments[0]);
            errorCodeSegments[1] = Integer.parseInt(segments[1]);
        } catch (NumberFormatException numberFormatException) {
            error(
                    "Invalid error code: " + code + ", the format of error code is: X-X (where X is a number).",
                    numberFormatException);

            return "";
        }

        return String.format(INSTRUCTIONS_URL, errorCodeSegments[0], errorCodeSegments[1]);
    }

    /**
     * {@code getDisabled()} 成立时直接结束处理。其中处理事件的步骤交给 {@link #onEvent}。
     *
     * @param code 代码
     * @param cause 异常原因
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.ErrorTypeAwareLogger#warn(String,String,String,String)
     */
    @Override
    public void warn(String code, String cause, String extendedInformation, String msg) {
        if (getDisabled()) {
            return;
        }

        try {
            onEvent(code, msg);
            if (!getLogger().isWarnEnabled()) {
                return;
            }
            getLogger().warn(appendContextMessageWithInstructions(code, cause, extendedInformation, msg));
        } catch (Throwable t) {
            // ignored.
        }
    }

    /**
     * {@code getDisabled()} 成立时直接结束处理。其中处理事件的步骤交给 {@link #onEvent}。
     *
     * @param code 代码
     * @param cause 异常原因
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.ErrorTypeAwareLogger#warn(String,String,String,String,Throwable)
     */
    @Override
    public void warn(String code, String cause, String extendedInformation, String msg, Throwable e) {
        if (getDisabled()) {
            return;
        }

        try {
            onEvent(code, msg);
            if (!getLogger().isWarnEnabled()) {
                return;
            }
            getLogger().warn(appendContextMessageWithInstructions(code, cause, extendedInformation, msg), e);
        } catch (Throwable t) {
            // ignored.
        }
    }

    /**
     * {@code getDisabled()} 成立时直接结束处理。其中处理事件的步骤交给 {@link #onEvent}。
     *
     * @param code 代码
     * @param cause 异常原因
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.ErrorTypeAwareLogger#error(String,String,String,String)
     */
    @Override
    public void error(String code, String cause, String extendedInformation, String msg) {
        if (getDisabled()) {
            return;
        }

        try {
            onEvent(code, msg);
            if (!getLogger().isErrorEnabled()) {
                return;
            }
            getLogger().error(appendContextMessageWithInstructions(code, cause, extendedInformation, msg));
        } catch (Throwable t) {
            // ignored.
        }
    }

    /**
     * {@code getDisabled()} 成立时直接结束处理。其中处理事件的步骤交给 {@link #onEvent}。
     *
     * @param code 代码
     * @param cause 异常原因
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.ErrorTypeAwareLogger#error(String,String,String,String,Throwable)
     */
    @Override
    public void error(String code, String cause, String extendedInformation, String msg, Throwable e) {
        if (getDisabled()) {
            return;
        }

        try {
            onEvent(code, msg);
            if (!getLogger().isErrorEnabled()) {
                return;
            }
            getLogger().error(appendContextMessageWithInstructions(code, cause, extendedInformation, msg), e);
        } catch (Throwable t) {
            // ignored.
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code GLOBAL_LISTENERS.add(listener)}。
     *
     * @param listener 监听器
     */
    public static void registerGlobalListen(LogListener listener) {
        GLOBAL_LISTENERS.add(listener);
    }

    /**
     * 相关处理委托给 {@code listeners.getAndUpdate}。
     *
     * @param listener 监听器
     * @see org.apache.dubbo.common.logger.ListenableLogger#registerListen
     */
    @Override
    public void registerListen(LogListener listener) {
        listeners.getAndUpdate(logListeners -> {
            if (logListeners == null) {
                logListeners = Collections.synchronizedList(new ArrayList<>());
            }
            logListeners.add(listener);
            return logListeners;
        });
    }

    /**
     * 处理事件。相关处理委托给 {@code Optional.ofNullable}。
     *
     * @param code 代码
     * @param msg 消息
     */
    private void onEvent(String code, String msg) {
        Optional.ofNullable(listeners.get())
                .ifPresent(logListeners -> logListeners.forEach(logListener -> {
                    try {
                        logListener.onMessage(code, msg);
                    } catch (Exception e) {
                        // ignored.
                    }
                }));

        GLOBAL_LISTENERS.forEach(logListener -> {
            try {
                logListener.onMessage(code, msg);
            } catch (Exception e) {
                // ignored.
            }
        });
    }
}
