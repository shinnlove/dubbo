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
package org.apache.dubbo.rpc.protocol.tri;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.model.MethodDescriptor;
import org.apache.dubbo.rpc.model.PackableMethod;
import org.apache.dubbo.rpc.model.PackableMethodFactory;

/**
 * 在 Dubbo SPI 配置中以 {@code default} 登记到 {@link org.apache.dubbo.rpc.model.PackableMethodFactory}。
 * 所在模块负责Triple 协议调用。
 */
public class DefaultPackableMethodFactory implements PackableMethodFactory {

    /**
     * 结果取自 {@code ReflectionPackableMethod.init(methodDescriptor, url)}。
     *
     * @param methodDescriptor 方法描述符
     * @param url 本次操作使用的 URL
     * @param contentType 内容类型
     * @see org.apache.dubbo.rpc.model.PackableMethodFactory#create
     */
    @Override
    public PackableMethod create(MethodDescriptor methodDescriptor, URL url, String contentType) {
        return ReflectionPackableMethod.init(methodDescriptor, url);
    }
}
