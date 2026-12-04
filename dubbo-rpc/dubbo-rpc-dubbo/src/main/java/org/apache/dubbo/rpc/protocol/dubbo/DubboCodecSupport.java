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
package org.apache.dubbo.rpc.protocol.dubbo;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.serialize.Serialization;
import org.apache.dubbo.remoting.transport.CodecSupport;
import org.apache.dubbo.remoting.utils.UrlUtils;
import org.apache.dubbo.rpc.AppResponse;
import org.apache.dubbo.rpc.Invocation;

import static org.apache.dubbo.rpc.Constants.INVOCATION_KEY;
import static org.apache.dubbo.rpc.Constants.SERIALIZATION_ID_KEY;

/**
 * 经典 Dubbo 协议调用中的 {@code DubboCodecSupport}。
 * 可从 {@code getRequestSerialization} 查看具体处理。
 */
public class DubboCodecSupport {

    /**
     * 读取请求序列化方式。
     * 序列化方式类型对象有值时返回 {@code CodecSupport.getSerializationById((byte) serializationTypeObj)}。
     *
     * @param url 本次操作使用的 URL
     * @param invocation 本次调用描述
     * @return 请求序列化方式
     */
    public static Serialization getRequestSerialization(URL url, Invocation invocation) {
        Object serializationTypeObj = invocation.get(SERIALIZATION_ID_KEY);
        if (serializationTypeObj != null) {
            return CodecSupport.getSerializationById((byte) serializationTypeObj);
        }
        return url.getOrDefaultFrameworkModel()
                .getExtensionLoader(Serialization.class)
                .getExtension(UrlUtils.serializationOrDefault(url));
    }

    /**
     * 读取响应序列化方式。相关处理委托给 {@code appResponse.getAttribute}。
     *
     * @param url 本次操作使用的 URL
     * @param appResponse 应用响应
     * @return 响应序列化方式
     */
    public static Serialization getResponseSerialization(URL url, AppResponse appResponse) {
        Object invocationObj = appResponse.getAttribute(INVOCATION_KEY);
        if (invocationObj != null) {
            Invocation invocation = (Invocation) invocationObj;
            Object serializationTypeObj = invocation.get(SERIALIZATION_ID_KEY);
            if (serializationTypeObj != null) {
                return CodecSupport.getSerializationById((byte) serializationTypeObj);
            }
        }
        return url.getOrDefaultFrameworkModel()
                .getExtensionLoader(Serialization.class)
                .getExtension(UrlUtils.serializationOrDefault(url));
    }
}
