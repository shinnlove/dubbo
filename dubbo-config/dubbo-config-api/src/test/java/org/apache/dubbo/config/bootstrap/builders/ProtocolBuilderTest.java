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

import org.apache.dubbo.config.ProtocolConfig;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.config.bootstrap.builders.ProtocolBuilder} 的测试。
 * 可从 {@code name} 查看测试输入和断言。
 */
class ProtocolBuilderTest {

    /**
     * 核对 {@code builder.build().getName()} 的结果，预期为 {@code "name"}。
     */
    @Test
    void name() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.name("name");
        Assertions.assertEquals("name", builder.build().getName());
    }

    /**
     * 核对 {@code builder.build().getHost()} 的结果，预期为 {@code "host"}。
     */
    @Test
    void host() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.host("host");
        Assertions.assertEquals("host", builder.build().getHost());
    }

    /**
     * 核对 {@code builder.build().getPort()} 的结果，预期为 {@code 8080}。
     */
    @Test
    void port() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.port(8080);
        Assertions.assertEquals(8080, builder.build().getPort());
    }

    /**
     * 核对 {@code builder.build().getContextpath()} 的结果，预期为 {@code "contextpath"}。
     */
    @Test
    void contextpath() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.contextpath("contextpath");
        Assertions.assertEquals("contextpath", builder.build().getContextpath());
    }

    /**
     * 核对 {@code builder.build().getPath()} 的结果，预期为 {@code "path"}。
     */
    @Test
    void path() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.path("path");
        Assertions.assertEquals("path", builder.build().getPath());
    }

    /**
     * 核对 {@code builder.build().getThreadpool()} 的结果，预期为 {@code "mockthreadpool"}。
     */
    @Test
    void threadpool() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.threadpool("mockthreadpool");
        Assertions.assertEquals("mockthreadpool", builder.build().getThreadpool());
    }

    /**
     * 核对 {@code builder.build().getCorethreads()} 的结果，预期为 {@code 10}。
     */
    @Test
    void corethreads() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.corethreads(10);
        Assertions.assertEquals(10, builder.build().getCorethreads());
    }

    /**
     * 核对 {@code builder.build().getThreads()} 的结果，预期为 {@code 20}。
     */
    @Test
    void threads() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.threads(20);
        Assertions.assertEquals(20, builder.build().getThreads());
    }

    /**
     * 核对 {@code builder.build().getIothreads()} 的结果，预期为 {@code 25}。
     */
    @Test
    void iothreads() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.iothreads(25);
        Assertions.assertEquals(25, builder.build().getIothreads());
    }

    /**
     * 核对 {@code builder.build().getQueues()} 的结果，预期为 {@code 30}。
     */
    @Test
    void queues() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.queues(30);
        Assertions.assertEquals(30, builder.build().getQueues());
    }

    /**
     * 核对 {@code builder.build().getAccepts()} 的结果，预期为 {@code 35}。
     */
    @Test
    void accepts() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.accepts(35);
        Assertions.assertEquals(35, builder.build().getAccepts());
    }

    /**
     * 核对 {@code builder.build().getCodec()} 的结果，预期为 {@code "mockcodec"}。
     */
    @Test
    void codec() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.codec("mockcodec");
        Assertions.assertEquals("mockcodec", builder.build().getCodec());
    }

    /**
     * 核对 {@code builder.build().getSerialization()} 的结果，预期为 {@code "serialization"}。
     */
    @Test
    void serialization() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.serialization("serialization");
        Assertions.assertEquals("serialization", builder.build().getSerialization());
    }

    /**
     * 核对 {@code builder.build().getCharset()} 的结果，预期为 {@code "utf-8"}。
     */
    @Test
    void charset() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.charset("utf-8");
        Assertions.assertEquals("utf-8", builder.build().getCharset());
    }

    /**
     * 核对 {@code builder.build().getPayload()} 的结果，预期为 {@code 40}。
     */
    @Test
    void payload() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.payload(40);
        Assertions.assertEquals(40, builder.build().getPayload());
    }

    /**
     * 核对 {@code builder.build().getBuffer()} 的结果，预期为 {@code 1024}。
     */
    @Test
    void buffer() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.buffer(1024);
        Assertions.assertEquals(1024, builder.build().getBuffer());
    }

    /**
     * 核对 {@code builder.build().getHeartbeat()} 的结果，预期为 {@code 1000}。
     */
    @Test
    void heartbeat() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.heartbeat(1000);
        Assertions.assertEquals(1000, builder.build().getHeartbeat());
    }

    /**
     * 核对 {@code builder.build().getAccesslog()} 的结果，预期为 {@code "accesslog"}。
     */
    @Test
    void accesslog() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.accesslog("accesslog");
        Assertions.assertEquals("accesslog", builder.build().getAccesslog());
    }

    /**
     * 核对 {@code builder.build().getTransporter()} 的结果，预期为 {@code "mocktransporter"}。
     */
    @Test
    void transporter() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.transporter("mocktransporter");
        Assertions.assertEquals("mocktransporter", builder.build().getTransporter());
    }

    /**
     * 核对 {@code builder.build().getExchanger()} 的结果，预期为 {@code "mockexchanger"}。
     */
    @Test
    void exchanger() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.exchanger("mockexchanger");
        Assertions.assertEquals("mockexchanger", builder.build().getExchanger());
    }

    /**
     * 核对 {@code builder.build().getDispatcher()} 的结果，预期为 {@code "mockdispatcher"}。
     */
    @Test
    void dispatcher() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.dispatcher("mockdispatcher");
        Assertions.assertEquals("mockdispatcher", builder.build().getDispatcher());
    }

    /**
     * 核对 {@code builder.build().getDispatcher()} 的结果，预期为 {@code "mockdispatcher"}。
     */
    @Test
    void dispather() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.dispather("mockdispatcher");
        Assertions.assertEquals("mockdispatcher", builder.build().getDispatcher());
    }

    /**
     * 核对 {@code builder.build().getNetworker()} 的结果，预期为 {@code "networker"}。
     */
    @Test
    void networker() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.networker("networker");
        Assertions.assertEquals("networker", builder.build().getNetworker());
    }

    /**
     * 核对 {@code builder.build().getServer()} 的结果，预期为 {@code "server"}。
     */
    @Test
    void server() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.server("server");
        Assertions.assertEquals("server", builder.build().getServer());
    }

    /**
     * 核对 {@code builder.build().getClient()} 的结果，预期为 {@code "client"}。
     */
    @Test
    void client() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.client("client");
        Assertions.assertEquals("client", builder.build().getClient());
    }

    /**
     * 核对 {@code builder.build().getTelnet()} 的结果，预期为 {@code "mocktelnethandler"}。
     */
    @Test
    void telnet() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.telnet("mocktelnethandler");
        Assertions.assertEquals("mocktelnethandler", builder.build().getTelnet());
    }

    /**
     * 核对 {@code builder.build().getPrompt()} 的结果，预期为 {@code "prompt"}。
     */
    @Test
    void prompt() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.prompt("prompt");
        Assertions.assertEquals("prompt", builder.build().getPrompt());
    }

    /**
     * 核对 {@code builder.build().getStatus()} 的结果，预期为 {@code "mockstatuschecker"}。
     */
    @Test
    void status() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.status("mockstatuschecker");
        Assertions.assertEquals("mockstatuschecker", builder.build().getStatus());
    }

    /**
     * 验证 {@code builder.build().isRegister()} 为真。
     */
    @Test
    void register() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.register(true);
        Assertions.assertTrue(builder.build().isRegister());
    }

    /**
     * 验证 {@code builder.build().getKeepAlive()} 为真。
     */
    @Test
    void keepAlive() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.keepAlive(true);
        Assertions.assertTrue(builder.build().getKeepAlive());
    }

    /**
     * 核对 {@code builder.build().getOptimizer()} 的结果，预期为 {@code "optimizer"}。
     */
    @Test
    void optimizer() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.optimizer("optimizer");
        Assertions.assertEquals("optimizer", builder.build().getOptimizer());
    }

    /**
     * 核对 {@code builder.build().getExtension()} 的结果，预期为 {@code "extension"}。
     */
    @Test
    void extension() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.extension("extension");
        Assertions.assertEquals("extension", builder.build().getExtension());
    }

    /**
     * 核对 {@code parameters.get("num")} 的结果，预期为 {@code "ONE"}。
     */
    @Test
    void appendParameter() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.appendParameter("default.num", "one").appendParameter("num", "ONE");

        Map<String, String> parameters = builder.build().getParameters();

        Assertions.assertTrue(parameters.containsKey("default.num"));
        Assertions.assertEquals("ONE", parameters.get("num"));
    }

    /**
     * 核对 {@code parameters.get("num")} 的结果，预期为 {@code "ONE"}。
     */
    @Test
    void appendParameters() {
        Map<String, String> source = new HashMap<>();
        source.put("default.num", "one");
        source.put("num", "ONE");

        ProtocolBuilder builder = new ProtocolBuilder();
        builder.appendParameters(source);

        Map<String, String> parameters = builder.build().getParameters();

        Assertions.assertTrue(parameters.containsKey("default.num"));
        Assertions.assertEquals("ONE", parameters.get("num"));
    }

    /**
     * 验证 {@code builder.build().isDefault()} 为真。
     */
    @Test
    void isDefault() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.isDefault(true);
        Assertions.assertTrue(builder.build().isDefault());
    }

    /**
     * 核对 {@code config.getId()} 的结果，预期为 {@code "id"}。
     */
    @Test
    void build() {
        ProtocolBuilder builder = new ProtocolBuilder();
        builder.name("name")
                .host("host")
                .port(8080)
                .contextpath("contextpath")
                .threadpool("mockthreadpool")
                .corethreads(1)
                .threads(2)
                .iothreads(3)
                .queues(4)
                .accepts(5)
                .codec("mockcodec")
                .serialization("serialization")
                .charset("utf-8")
                .payload(6)
                .buffer(1024)
                .heartbeat(1000)
                .accesslog("accesslog")
                .transporter("mocktransporter")
                .exchanger("mockexchanger")
                .dispatcher("mockdispatcher")
                .networker("networker")
                .server("server")
                .client("client")
                .telnet("mocktelnethandler")
                .prompt("prompt")
                .status("mockstatuschecker")
                .register(true)
                .keepAlive(false)
                .optimizer("optimizer")
                .extension("extension")
                .isDefault(true)
                .appendParameter("default.num", "one")
                .id("id");

        ProtocolConfig config = builder.build();
        ProtocolConfig config2 = builder.build();

        Assertions.assertEquals(8080, config.getPort());
        Assertions.assertEquals(1, config.getCorethreads());
        Assertions.assertEquals(2, config.getThreads());
        Assertions.assertEquals(3, config.getIothreads());
        Assertions.assertEquals(4, config.getQueues());
        Assertions.assertEquals(5, config.getAccepts());
        Assertions.assertEquals(6, config.getPayload());
        Assertions.assertEquals(1024, config.getBuffer());
        Assertions.assertEquals(1000, config.getHeartbeat());
        Assertions.assertEquals("name", config.getName());
        Assertions.assertEquals("host", config.getHost());
        Assertions.assertEquals("contextpath", config.getContextpath());
        Assertions.assertEquals("mockthreadpool", config.getThreadpool());
        Assertions.assertEquals("mockcodec", config.getCodec());
        Assertions.assertEquals("serialization", config.getSerialization());
        Assertions.assertEquals("utf-8", config.getCharset());
        Assertions.assertEquals("accesslog", config.getAccesslog());
        Assertions.assertEquals("mocktransporter", config.getTransporter());
        Assertions.assertEquals("mockexchanger", config.getExchanger());
        Assertions.assertEquals("mockdispatcher", config.getDispatcher());
        Assertions.assertEquals("networker", config.getNetworker());
        Assertions.assertEquals("server", config.getServer());
        Assertions.assertEquals("client", config.getClient());
        Assertions.assertEquals("mocktelnethandler", config.getTelnet());
        Assertions.assertEquals("prompt", config.getPrompt());
        Assertions.assertEquals("mockstatuschecker", config.getStatus());
        Assertions.assertEquals("optimizer", config.getOptimizer());
        Assertions.assertEquals("extension", config.getExtension());
        Assertions.assertTrue(config.isRegister());
        Assertions.assertFalse(config.getKeepAlive());
        Assertions.assertTrue(config.isDefault());
        Assertions.assertTrue(config.getParameters().containsKey("default.num"));
        Assertions.assertEquals("one", config.getParameters().get("default.num"));
        Assertions.assertEquals("id", config.getId());
        Assertions.assertNotSame(config, config2);
    }
}
