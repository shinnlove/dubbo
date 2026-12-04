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
package com.alibaba.dubbo.common.serialize;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import com.alibaba.dubbo.common.DelegateURL;
import com.alibaba.dubbo.common.URL;

/**
 * 旧包名下的兼容入口。
 * 对应的新包类型为 {@link org.apache.dubbo.common.serialize.Serialization}。
 */
@Deprecated
public interface Serialization extends org.apache.dubbo.common.serialize.Serialization {

    /**
     * 实现 {@code serialize} 时以URL、输出为输入，返回 {@code ObjectOutput} 类型的结果。
     *
     * @param url 本次操作使用的 URL
     * @param output 输出
     */
    ObjectOutput serialize(URL url, OutputStream output) throws IOException;

    /**
     * 实现 {@code deserialize} 时以URL、输入为输入，返回 {@code ObjectInput} 类型的结果。
     *
     * @param url 本次操作使用的 URL
     * @param input 输入
     */
    ObjectInput deserialize(URL url, InputStream input) throws IOException;

    /**
     * 结果取自 {@code this.serialize(new DelegateURL(url), output)}。
     *
     * @param url 本次操作使用的 URL
     * @param output 输出
     * @see org.apache.dubbo.common.serialize.Serialization#serialize
     */
    @Override
    default org.apache.dubbo.common.serialize.ObjectOutput serialize(
            org.apache.dubbo.common.URL url, OutputStream output) throws IOException {
        return this.serialize(new DelegateURL(url), output);
    }

    /**
     * 结果取自 {@code this.deserialize(new DelegateURL(url), input)}。
     *
     * @param url 本次操作使用的 URL
     * @param input 输入
     * @see org.apache.dubbo.common.serialize.Serialization#deserialize
     */
    @Override
    default org.apache.dubbo.common.serialize.ObjectInput deserialize(
            org.apache.dubbo.common.URL url, InputStream input) throws IOException {
        return this.deserialize(new DelegateURL(url), input);
    }
}
