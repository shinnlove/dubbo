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
package org.apache.dubbo.springboot.demo.consumer;

import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.apache.dubbo.springboot.demo.DemoService;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Service;

/**
 * Spring Boot 消费者示例。main 从容器取得自身 Bean，分别调用同步、异步示例。
 * 字段 demoService 由 Dubbo 注入接口代理。
 */
@SpringBootApplication
@Service
@EnableDubbo
public class ConsumerApplication {
    /** 记录 ConsumerApplication 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(ConsumerApplication.class);

    /** 在 {@link #doSayHello} 中通过 {@code sayHello} 访问的 {@code DemoService}。 */
    @DubboReference
    private DemoService demoService;

    /**
     * 相关处理委托给 {@code SpringApplication.run}。
     *
     * @param args 实参数组
     */
    public static void main(String[] args) {

        ConfigurableApplicationContext context = SpringApplication.run(ConsumerApplication.class, args);
        ConsumerApplication application = context.getBean(ConsumerApplication.class);
        String result = application.doSayHello("world");
        logger.info("result: {}", result);

        CompletableFuture<String> future = application.doSayHelloAsync("world");
        try {
            logger.info("async call returned: {}", future.get());
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 从业务代码进入代理的最短断点。继续单步可看到接口的 Method 和实参被封装为 RpcInvocation。
     *
     * @param name 名称
     */
    public String doSayHello(String name) {
        return demoService.sayHello(name);
    }

    /**
     * 相关处理委托给 {@code demoService.sayHelloAsync}。
     *
     * @param name 名称
     * @return 表示后续完成结果的 Future
     */
    public CompletableFuture<String> doSayHelloAsync(String name) {
        CompletableFuture<String> sayHelloAsyncFuture = demoService.sayHelloAsync(name);
        return sayHelloAsyncFuture;
    }
}
