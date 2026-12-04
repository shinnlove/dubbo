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
package org.apache.dubbo.config.mock;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.registry.Registry;
import org.apache.dubbo.registry.RegistryFactory;

/**
 * 测试使用的 {@code MockRegistryFactory2}，以 {@link org.apache.dubbo.registry.RegistryFactory} 作为协作契约。
 */
public class MockRegistryFactory2 implements RegistryFactory {
    /** 保存 {@link #getRegistry} 返回的值。 */
    public static Registry registry;

    /**
     * 读取注册中心。
     *
     * @param url 本次操作使用的 URL
     * @return 注册中心
     */
    @Override
    public Registry getRegistry(URL url) {
        return registry;
    }
}
