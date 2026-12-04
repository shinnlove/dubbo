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
package org.apache.dubbo.serialization;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import com.alibaba.dubbo.common.URL;
import com.alibaba.dubbo.common.serialize.ObjectInput;
import com.alibaba.dubbo.common.serialize.ObjectOutput;
import com.alibaba.dubbo.common.serialize.Serialization;

/**
 * 测试使用的 {@code MySerialization}，以 {@link com.alibaba.dubbo.common.serialize.Serialization} 作为协作契约。
 */
public class MySerialization implements Serialization {

    /**
     * 新建并返回 {@code MyObjectOutput}。
     *
     * @param url 本次操作使用的 URL
     * @param output 输出
     */
    @Override
    public ObjectOutput serialize(URL url, OutputStream output) throws IOException {
        return new MyObjectOutput(output);
    }

    /**
     * 新建并返回 {@code MyObjectInput}。
     *
     * @param url 本次操作使用的 URL
     * @param input 输入
     */
    @Override
    public ObjectInput deserialize(URL url, InputStream input) throws IOException {
        return new MyObjectInput(input);
    }

    /**
     * 读取内容类型标识。该实现固定返回 {@code 101}。
     *
     * @return 内容类型标识
     */
    @Override
    public byte getContentTypeId() {
        return 101;
    }

    /**
     * 读取内容类型。该实现固定返回 {@code "x-application/my"}。
     *
     * @return 内容类型
     */
    @Override
    public String getContentType() {
        return "x-application/my";
    }
}
