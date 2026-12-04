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
package org.apache.dubbo.config.bootstrap.builders;

import org.apache.dubbo.config.ProviderConfig;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.config.bootstrap.builders.ProviderBuilder} 的测试。
 * 可从 {@code setHost} 查看测试输入和断言。
 */
class ProviderBuilderTest {

    /**
     * 核对 {@code builder.build().getHost()} 的结果，预期为 {@code "host"}。
     */
    @Test
    void setHost() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.host("host");
        Assertions.assertEquals("host", builder.build().getHost());
    }

    /**
     * 核对 {@code builder.build().getPort()} 的结果，预期为 {@code 8080}。
     */
    @Test
    void port() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.port(8080);
        Assertions.assertEquals(8080, builder.build().getPort());
    }

    /**
     * 核对 {@code builder.build().getContextpath()} 的结果，预期为 {@code "contextpath"}。
     */
    @Test
    void contextPath() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.contextPath("contextpath");
        Assertions.assertEquals("contextpath", builder.build().getContextpath());
    }

    /**
     * 核对 {@code builder.build().getThreadpool()} 的结果，预期为 {@code "mockthreadpool"}。
     */
    @Test
    void threadPool() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.threadPool("mockthreadpool");
        Assertions.assertEquals("mockthreadpool", builder.build().getThreadpool());
    }

    /**
     * 核对 {@code builder.build().getThreads()} 的结果，预期为 {@code 20}。
     */
    @Test
    void threads() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.threads(20);
        Assertions.assertEquals(20, builder.build().getThreads());
    }

    /**
     * 核对 {@code builder.build().getIothreads()} 的结果，预期为 {@code 25}。
     */
    @Test
    void ioThreads() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.ioThreads(25);
        Assertions.assertEquals(25, builder.build().getIothreads());
    }

    /**
     * 核对 {@code builder.build().getQueues()} 的结果，预期为 {@code 30}。
     */
    @Test
    void queues() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.queues(30);
        Assertions.assertEquals(30, builder.build().getQueues());
    }

    /**
     * 核对 {@code builder.build().getAccepts()} 的结果，预期为 {@code 35}。
     */
    @Test
    void accepts() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.accepts(35);
        Assertions.assertEquals(35, builder.build().getAccepts());
    }

    /**
     * 核对 {@code builder.build().getCodec()} 的结果，预期为 {@code "mockcodec"}。
     */
    @Test
    void codec() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.codec("mockcodec");
        Assertions.assertEquals("mockcodec", builder.build().getCodec());
    }

    /**
     * 核对 {@code builder.build().getCharset()} 的结果，预期为 {@code "utf-8"}。
     */
    @Test
    void charset() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.charset("utf-8");
        Assertions.assertEquals("utf-8", builder.build().getCharset());
    }

    /**
     * 核对 {@code builder.build().getPayload()} 的结果，预期为 {@code 40}。
     */
    @Test
    void payload() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.payload(40);
        Assertions.assertEquals(40, builder.build().getPayload());
    }

    /**
     * 核对 {@code builder.build().getBuffer()} 的结果，预期为 {@code 1024}。
     */
    @Test
    void buffer() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.buffer(1024);
        Assertions.assertEquals(1024, builder.build().getBuffer());
    }

    /**
     * 核对 {@code builder.build().getTransporter()} 的结果，预期为 {@code "mocktransporter"}。
     */
    @Test
    void transporter() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.transporter("mocktransporter");
        Assertions.assertEquals("mocktransporter", builder.build().getTransporter());
    }

    /**
     * 核对 {@code builder.build().getExchanger()} 的结果，预期为 {@code "mockexchanger"}。
     */
    @Test
    void exchanger() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.exchanger("mockexchanger");
        Assertions.assertEquals("mockexchanger", builder.build().getExchanger());
    }

    /**
     * 核对 {@code builder.build().getDispatcher()} 的结果，预期为 {@code "mockdispatcher"}。
     */
    @Test
    void dispatcher() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.dispatcher("mockdispatcher");
        Assertions.assertEquals("mockdispatcher", builder.build().getDispatcher());
    }

    /**
     * 核对 {@code builder.build().getNetworker()} 的结果，预期为 {@code "networker"}。
     */
    @Test
    void networker() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.networker("networker");
        Assertions.assertEquals("networker", builder.build().getNetworker());
    }

    /**
     * 核对 {@code builder.build().getServer()} 的结果，预期为 {@code "server"}。
     */
    @Test
    void server() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.server("server");
        Assertions.assertEquals("server", builder.build().getServer());
    }

    /**
     * 核对 {@code builder.build().getClient()} 的结果，预期为 {@code "client"}。
     */
    @Test
    void client() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.client("client");
        Assertions.assertEquals("client", builder.build().getClient());
    }

    /**
     * 核对 {@code builder.build().getTelnet()} 的结果，预期为 {@code "mocktelnethandler"}。
     */
    @Test
    void telnet() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.telnet("mocktelnethandler");
        Assertions.assertEquals("mocktelnethandler", builder.build().getTelnet());
    }

    /**
     * 核对 {@code builder.build().getPrompt()} 的结果，预期为 {@code "prompt"}。
     */
    @Test
    void prompt() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.prompt("prompt");
        Assertions.assertEquals("prompt", builder.build().getPrompt());
    }

    /**
     * 核对 {@code builder.build().getStatus()} 的结果，预期为 {@code "mockstatuschecker"}。
     */
    @Test
    void status() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.status("mockstatuschecker");
        Assertions.assertEquals("mockstatuschecker", builder.build().getStatus());
    }

    /**
     * 核对 {@code builder.build().getWait()} 的结果，预期为 {@code 1000}。
     */
    @Test
    void Wait() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.wait(Integer.valueOf(1000));
        Assertions.assertEquals(1000, builder.build().getWait());
    }

    /**
     * 验证 {@code builder.build().isDefault()} 为真。
     */
    @Test
    void isDefault() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.isDefault(true);
        Assertions.assertTrue(builder.build().isDefault());
    }

    /**
     * 核对 {@code config.getId()} 的结果，预期为 {@code "id"}。
     */
    @Test
    void build() {
        ProviderBuilder builder = ProviderBuilder.newBuilder();
        builder.host("host")
                .port(8080)
                .contextPath("contextpath")
                .threadPool("mockthreadpool")
                .threads(2)
                .ioThreads(3)
                .queues(4)
                .accepts(5)
                .codec("mockcodec")
                .charset("utf-8")
                .payload(6)
                .buffer(1024)
                .transporter("mocktransporter")
                .exchanger("mockexchanger")
                .dispatcher("mockdispatcher")
                .networker("networker")
                .server("server")
                .client("client")
                .telnet("mocktelnethandler")
                .prompt("prompt")
                .status("mockstatuschecker")
                .wait(Integer.valueOf(1000))
                .isDefault(true)
                .id("id");

        ProviderConfig config = builder.build();
        ProviderConfig config2 = builder.build();

        Assertions.assertEquals(8080, config.getPort());
        Assertions.assertEquals(2, config.getThreads());
        Assertions.assertEquals(3, config.getIothreads());
        Assertions.assertEquals(4, config.getQueues());
        Assertions.assertEquals(5, config.getAccepts());
        Assertions.assertEquals(6, config.getPayload());
        Assertions.assertEquals(1024, config.getBuffer());
        Assertions.assertEquals(1000, config.getWait());
        Assertions.assertEquals("host", config.getHost());
        Assertions.assertEquals("contextpath", config.getContextpath());
        Assertions.assertEquals("mockthreadpool", config.getThreadpool());
        Assertions.assertEquals("mockcodec", config.getCodec());
        Assertions.assertEquals("utf-8", config.getCharset());
        Assertions.assertEquals("mocktransporter", config.getTransporter());
        Assertions.assertEquals("mockexchanger", config.getExchanger());
        Assertions.assertEquals("mockdispatcher", config.getDispatcher());
        Assertions.assertEquals("networker", config.getNetworker());
        Assertions.assertEquals("server", config.getServer());
        Assertions.assertEquals("client", config.getClient());
        Assertions.assertEquals("mocktelnethandler", config.getTelnet());
        Assertions.assertEquals("prompt", config.getPrompt());
        Assertions.assertEquals("mockstatuschecker", config.getStatus());
        Assertions.assertTrue(config.isDefault());
        Assertions.assertEquals("id", config.getId());
        Assertions.assertNotSame(config, config2);
    }
}
