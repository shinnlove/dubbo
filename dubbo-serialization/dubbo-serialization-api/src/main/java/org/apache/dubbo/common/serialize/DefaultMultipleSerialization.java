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
package org.apache.dubbo.common.serialize;

import org.apache.dubbo.common.URL;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * 在 Dubbo SPI 配置中以 {@code default} 登记到 {@link org.apache.dubbo.common.serialize.MultipleSerialization}。
 * 所在模块负责对象序列化。
 */
public class DefaultMultipleSerialization implements MultipleSerialization {

    /**
     * 内部调用 {@link #convertHessian}。
     *
     * @param url 本次操作使用的 URL
     * @param serializeType 序列化类型
     * @param obj 对象
     * @see org.apache.dubbo.common.serialize.MultipleSerialization#serialize
     */
    @Override
    public void serialize(URL url, String serializeType, Class<?> clz, Object obj, OutputStream os) throws IOException {
        serializeType = convertHessian(serializeType);
        final Serialization serialization = url.getOrDefaultFrameworkModel()
                .getExtensionLoader(Serialization.class)
                .getExtension(serializeType);
        final ObjectOutput serialize = serialization.serialize(null, os);
        serialize.writeObject(obj);
        serialize.flushBuffer();
    }

    /**
     * 内部调用 {@link #convertHessian}。
     *
     * @param url 本次操作使用的 URL
     * @param serializeType 序列化类型
     * @see org.apache.dubbo.common.serialize.MultipleSerialization#deserialize
     */
    @Override
    public Object deserialize(URL url, String serializeType, Class<?> clz, InputStream os)
            throws IOException, ClassNotFoundException {
        serializeType = convertHessian(serializeType);
        final Serialization serialization = url.getOrDefaultFrameworkModel()
                .getExtensionLoader(Serialization.class)
                .getExtension(serializeType);
        final ObjectInput in = serialization.deserialize(null, os);
        return in.readObject(clz);
    }

    /**
     * {@code ser.equals("hessian4")} 成立时返回 {@code "hessian2"}。
     */
    private String convertHessian(String ser) {
        if (ser.equals("hessian4")) {
            return "hessian2";
        }
        return ser;
    }
}
