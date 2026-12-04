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

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.web.client.RestTemplate;
import zipkin2.reporter.Call;
import zipkin2.reporter.Callback;

/**
 * Spring Boot 集成中的 {@code ZipkinRestTemplateSender}。
 * 承接 {@link org.apache.dubbo.spring.boot.autoconfigure.observability.zipkin.HttpSender} 的约定。
 */
class ZipkinRestTemplateSender extends HttpSender {
    /** 端点。 */
    private final String endpoint;

    private final RestTemplate restTemplate;

    /**
     * 构造时保存端点、{@code restTemplate}。
     *
     * @param endpoint 端点
     */
    ZipkinRestTemplateSender(String endpoint, RestTemplate restTemplate) {
        this.endpoint = endpoint;
        this.restTemplate = restTemplate;
    }

    /**
     * 新建并返回 {@code RestTemplateHttpPostCall}。
     *
     * @see org.apache.dubbo.spring.boot.autoconfigure.observability.zipkin.HttpSender#sendSpans(byte[])
     */
    @Override
    public HttpPostCall sendSpans(byte[] batchedEncodedSpans) {
        return new RestTemplateHttpPostCall(this.endpoint, batchedEncodedSpans, this.restTemplate);
    }

    /**
     * 保存Spring Boot 集成所需的端点、{@code restTemplate}。
     */
    private static class RestTemplateHttpPostCall extends HttpPostCall {

        /** 端点。 */
        private final String endpoint;

        /** 在 {@link #doExecute} 中通过 {@code exchange} 访问的 {@code RestTemplate}。 */
        private final RestTemplate restTemplate;

        /**
         * 构造时保存端点、{@code restTemplate}。
         *
         * @param endpoint 端点
         * @param body 消息体
         */
        RestTemplateHttpPostCall(String endpoint, byte[] body, RestTemplate restTemplate) {
            super(body);
            this.endpoint = endpoint;
            this.restTemplate = restTemplate;
        }

        /**
         * 新建并返回 {@code RestTemplateHttpPostCall}。建立此对象的副本。
         */
        @Override
        public Call<Void> clone() {
            return new RestTemplateHttpPostCall(this.endpoint, getUncompressedBody(), this.restTemplate);
        }

        /**
         * 相关处理委托给 {@code this.restTemplate.exchange}。
         */
        @Override
        protected Void doExecute() {
            HttpEntity<byte[]> request = new HttpEntity<>(getBody(), getDefaultHeaders());
            this.restTemplate.exchange(this.endpoint, HttpMethod.POST, request, Void.class);
            return null;
        }

        /**
         * 内部调用 {@link #doExecute}。
         *
         * @param callback 回调
         */
        @Override
        protected void doEnqueue(Callback<Void> callback) {
            try {
                doExecute();
                callback.onSuccess(null);
            } catch (Exception ex) {
                callback.onError(ex);
            }
        }
    }
}
