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
package org.apache.dubbo.metadata.tools;

import org.apache.dubbo.config.annotation.Service;
import org.apache.dubbo.metadata.annotation.processing.model.Model;

import java.util.concurrent.TimeUnit;

/**
 * 测试使用的 {@code DefaultTestService}，以 {@link org.apache.dubbo.metadata.tools.TestService} 作为协作契约。
 *
 * {@link TestService} Implementation
 *
 * @since 2.7.6
 */
@Service(interfaceName = "org.apache.dubbo.metadata.tools.TestService", version = "1.0.0", group = "default")
public class DefaultTestService implements TestService {

    /** 测试使用的名称。 */
    private String name;

    /**
     * 返回路径中使用 {@code "[ECHO] " + message} 作为结果。
     *
     * @param message 消息
     */
    @Override
    public String echo(String message) {
        return "[ECHO] " + message;
    }

    /**
     * 返回路径中使用 {@code model} 作为结果。
     *
     * @param model 模型
     */
    @Override
    public Model model(Model model) {
        return model;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public String testPrimitive(boolean z, int i) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public Model testEnum(TimeUnit timeUnit) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param intArray 整数数组
     * @param modelArray 模型数组
     */
    @Override
    public String testArray(String[] strArray, int[] intArray, Model[] modelArray) {
        return null;
    }
}
