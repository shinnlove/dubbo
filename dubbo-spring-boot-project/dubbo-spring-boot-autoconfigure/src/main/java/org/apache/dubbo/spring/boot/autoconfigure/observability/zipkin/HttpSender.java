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
package org.apache.dubbo.spring.boot.autoconfigure.observability.zipkin;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Collections;
import java.util.List;
import java.util.zip.GZIPOutputStream;

import org.springframework.http.HttpHeaders;
import org.springframework.util.unit.DataSize;
import zipkin2.reporter.BytesMessageEncoder;
import zipkin2.reporter.Call;
import zipkin2.reporter.CheckResult;
import zipkin2.reporter.ClosedSenderException;
import zipkin2.reporter.Encoding;
import zipkin2.reporter.Sender;

/**
 * Spring Boot 集成中的 {@code HttpSender}。承接 {@code Sender} 的约定。
 *
 * A Zipkin {@link Sender} that uses an HTTP client to send JSON spans. Supports automatic compression with gzip.
 */
abstract class HttpSender extends Sender {
    /** 消息最大值大小的取值为 {@code DataSize.ofKilobytes(512)}。 */
    private static final DataSize MESSAGE_MAX_SIZE = DataSize.ofKilobytes(512);

    /** 关闭标志。由 {@link #close} 更新的状态。 */
    private volatile boolean closed;

    /**
     * 返回路径中使用 {@code Encoding.JSON} 作为结果。
     */
    @Override
    public Encoding encoding() {
        return Encoding.JSON;
    }

    /**
     * 相关处理委托给 {@code MESSAGE_MAX_SIZE.toBytes}。
     */
    @Override
    public int messageMaxBytes() {
        return (int) MESSAGE_MAX_SIZE.toBytes();
    }

    /**
     * 结果取自 {@code encoding().listSizeInBytes(encodedSpans)}。
     */
    @Override
    public int messageSizeInBytes(List<byte[]> encodedSpans) {
        return encoding().listSizeInBytes(encodedSpans);
    }

    /**
     * 结果取自 {@code encoding().listSizeInBytes(encodedSizeInBytes)}。
     */
    @Override
    public int messageSizeInBytes(int encodedSizeInBytes) {
        return encoding().listSizeInBytes(encodedSizeInBytes);
    }

    /**
     * 内部调用 {@code sendSpans}。
     */
    @Override
    public CheckResult check() {
        try {
            sendSpans(Collections.emptyList()).execute();
            return CheckResult.OK;
        } catch (IOException | RuntimeException ex) {
            return CheckResult.failed(ex);
        }
    }

    /**
     * 将 {@code true} 保存到字段 {@code closed}。
     */
    @Override
    public void close() throws IOException {
        this.closed = true;
    }

    /**
     * 实现 {@code sendSpans} 时以{@code batchedEncodedSpans}为输入，返回 {@code HttpPostCall} 类型的结果。
     *
     * The returned {@link HttpPostCall} will send span(s) as a POST to a zipkin endpoint
     * when executed.
     *
     * @param batchedEncodedSpans list of encoded spans as a byte array
     * @return an instance of a Zipkin {@link Call} which can be executed
     */
    protected abstract HttpPostCall sendSpans(byte[] batchedEncodedSpans);

    /**
     * {@code this.closed} 成立时抛出 {@code ClosedSenderException}。
     * 相关处理委托给 {@code BytesMessageEncoder.JSON.encode}。
     */
    @Override
    public Call<Void> sendSpans(List<byte[]> encodedSpans) {
        if (this.closed) {
            throw new ClosedSenderException();
        }
        return sendSpans(BytesMessageEncoder.JSON.encode(encodedSpans));
    }

    /**
     * 保存Spring Boot 集成所需的消息体。
     */
    abstract static class HttpPostCall extends Call.Base<Void> {

        /**
         * Only use gzip compression on data which is bigger than this in bytes.
         */
        private static final DataSize COMPRESSION_THRESHOLD = DataSize.ofKilobytes(1);

        /** 消息体。保存 {@link #getBody} 返回的值。 */
        private final byte[] body;

        /**
         * 构造时保存消息体。
         *
         * @param body 消息体
         */
        HttpPostCall(byte[] body) {
            this.body = body;
        }

        /**
         * 读取消息体。{@code needsCompression()} 成立时返回 {@code compress(this.body)}。
         *
         * @return 消息体
         */
        protected byte[] getBody() {
            if (needsCompression()) {
                return compress(this.body);
            }
            return this.body;
        }

        /**
         * 读取消息体。
         */
        protected byte[] getUncompressedBody() {
            return this.body;
        }

        /**
         * 读取默认首部集合。内部调用 {@link #needsCompression}。
         *
         * @return 默认首部集合
         */
        protected HttpHeaders getDefaultHeaders() {
            HttpHeaders headers = new HttpHeaders();
            headers.set("b3", "0");
            headers.set("Content-Type", "application/json");
            if (needsCompression()) {
                headers.set("Content-Encoding", "gzip");
            }
            return headers;
        }

        /**
         * 检查当前状态。判定条件为 {@code this.body.length > COMPRESSION_THRESHOLD.toBytes()}。
         *
         * @return 条件是否成立
         */
        private boolean needsCompression() {
            return this.body.length > COMPRESSION_THRESHOLD.toBytes();
        }

        /**
         * 相关处理委托给 {@code gzip.write}。
         *
         * @param input 输入
         */
        private byte[] compress(byte[] input) {
            ByteArrayOutputStream result = new ByteArrayOutputStream();
            try (GZIPOutputStream gzip = new GZIPOutputStream(result)) {
                gzip.write(input);
            } catch (IOException ex) {
                throw new UncheckedIOException(ex);
            }
            return result.toByteArray();
        }
    }
}
