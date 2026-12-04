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

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import zipkin2.reporter.Call;
import zipkin2.reporter.Callback;

/**
 * Spring Boot 集成中的 {@code ZipkinWebClientSender}。
 * 承接 {@link org.apache.dubbo.spring.boot.autoconfigure.observability.zipkin.HttpSender} 的约定。
 */
class ZipkinWebClientSender extends HttpSender {
    /** 端点。 */
    private final String endpoint;

    private final WebClient webClient;

    /**
     * 构造时保存端点、{@code webClient}。
     *
     * @param endpoint 端点
     */
    ZipkinWebClientSender(String endpoint, WebClient webClient) {
        this.endpoint = endpoint;
        this.webClient = webClient;
    }

    /**
     * 新建并返回 {@code WebClientHttpPostCall}。
     *
     * @see org.apache.dubbo.spring.boot.autoconfigure.observability.zipkin.HttpSender#sendSpans(byte[])
     */
    @Override
    public HttpPostCall sendSpans(byte[] batchedEncodedSpans) {
        return new WebClientHttpPostCall(this.endpoint, batchedEncodedSpans, this.webClient);
    }

    /**
     * 保存Spring Boot 集成所需的端点、{@code webClient}。
     */
    private static class WebClientHttpPostCall extends HttpPostCall {

        /** 端点。 */
        private final String endpoint;

        private final WebClient webClient;

        /**
         * 构造时保存端点、{@code webClient}。
         *
         * @param endpoint 端点
         * @param body 消息体
         */
        WebClientHttpPostCall(String endpoint, byte[] body, WebClient webClient) {
            super(body);
            this.endpoint = endpoint;
            this.webClient = webClient;
        }

        /**
         * 新建并返回 {@code WebClientHttpPostCall}。建立此对象的副本。
         */
        @Override
        public Call<Void> clone() {
            return new WebClientHttpPostCall(this.endpoint, getUncompressedBody(), this.webClient);
        }

        /**
         * 其中发送请求的步骤交给 {@link #sendRequest}。
         */
        @Override
        protected Void doExecute() {
            sendRequest().block();
            return null;
        }

        /**
         * 将处理委托给下层对象。
         * 具体调用 {@code sendRequest().subscribe((entity) -> callback.onSuccess(null), callback::onError)}。
         *
         * @param callback 回调
         */
        @Override
        protected void doEnqueue(Callback<Void> callback) {
            sendRequest().subscribe((entity) -> callback.onSuccess(null), callback::onError);
        }

        /**
         * 发送请求。
         */
        private Mono<ResponseEntity<Void>> sendRequest() {
            return this.webClient
                    .post()
                    .uri(this.endpoint)
                    .headers(this::addDefaultHeaders)
                    .bodyValue(getBody())
                    .retrieve()
                    .toBodilessEntity();
        }

        /**
         * 添加默认首部集合。具体调用 {@code headers.addAll(getDefaultHeaders())}。
         *
         * @param headers 首部集合
         */
        private void addDefaultHeaders(HttpHeaders headers) {
            headers.addAll(getDefaultHeaders());
        }
    }
}
