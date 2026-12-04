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
import org.apache.dubbo.common.extension.ExtensionScope;
import org.apache.dubbo.common.extension.SPI;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * 对象序列化的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 */
@SPI(scope = ExtensionScope.FRAMEWORK)
public interface MultipleSerialization {

    /**
     * 实现 {@code serialize} 时以URL、序列化类型为输入。
     *
     * @param url 本次操作使用的 URL
     * @param serializeType 序列化类型
     * @param obj 对象
     */
    void serialize(URL url, String serializeType, Class<?> clz, Object obj, OutputStream os) throws IOException;

    /**
     * 实现 {@code deserialize} 时以URL、序列化类型为输入，返回 {@code Object} 类型的结果。
     *
     * @param url 本次操作使用的 URL
     * @param serializeType 序列化类型
     */
    Object deserialize(URL url, String serializeType, Class<?> clz, InputStream os)
            throws IOException, ClassNotFoundException;
}
