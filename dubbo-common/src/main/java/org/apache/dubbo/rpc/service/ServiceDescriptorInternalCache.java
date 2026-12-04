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
package org.apache.dubbo.rpc.service;

import org.apache.dubbo.rpc.model.ReflectionServiceDescriptor;
import org.apache.dubbo.rpc.model.ServiceDescriptor;

/**
 * RPC 调用中的 {@code ServiceDescriptorInternalCache}。
 * 可从 {@code genericService} 查看具体处理。
 */
public class ServiceDescriptorInternalCache {
    /** 泛化调用标记服务描述符。保存 {@link #genericService} 返回的值。 */
    private static final ServiceDescriptor genericServiceDescriptor =
            new ReflectionServiceDescriptor(GenericService.class);

    /** 保存 {@link #echoService} 返回的值。 */
    private static final ServiceDescriptor echoServiceDescriptor = new ReflectionServiceDescriptor(EchoService.class);

    /**
     * 读取泛化调用标记服务描述符。
     */
    public static ServiceDescriptor genericService() {
        return genericServiceDescriptor;
    }

    /**
     * 返回字段 {@code echoServiceDescriptor}。
     */
    public static ServiceDescriptor echoService() {
        return echoServiceDescriptor;
    }
}
