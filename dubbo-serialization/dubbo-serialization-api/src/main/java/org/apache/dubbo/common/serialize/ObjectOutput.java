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

import java.io.IOException;
import java.util.Map;

/**
 * 对象序列化的接口。实现者通过 {@code writeObject} 参与处理。
 *
 * Object output interface.
 */
public interface ObjectOutput extends DataOutput {

    /**
     * 写入对象。
     *
     * write object.
     *
     * @param obj object.
     */
    void writeObject(Object obj) throws IOException;

    /**
     * 写入异常对象。具体调用 {@code writeObject(obj)}。
     *
     * The following methods are customized for the requirement of Dubbo's RPC protocol implementation. Legacy protocol
     * implementation will try to write Map, Throwable and Null value directly to the stream, which does not meet the
     * restrictions of all serialization protocols.
     *
     * <p>
     * See how ProtobufSerialization, KryoSerialization implemented these methods for more details.
     * <p>
     *
     * The binding of RPC protocol and biz serialization protocol is not a good practice. Encoding of RPC protocol
     * should be highly independent and portable, easy to cross platforms and languages, for example, like the http headers,
     * restricting the content of headers / attachments to Ascii strings and uses ISO_8859_1 to encode them.
     * https://tools.ietf.org/html/rfc7540#section-8.1.2
     *
     * @param obj 对象
     */
    default void writeThrowable(Throwable obj) throws IOException {
        writeObject(obj);
    }

    /**
     * 写入事件。具体调用 {@code writeUTF(data)}。
     *
     * @param data 数据
     */
    default void writeEvent(String data) throws IOException {
        writeUTF(data);
    }

    /**
     * 写入调用附加信息。具体调用 {@code writeObject(attachments)}。
     *
     * @param attachments 调用附加信息
     */
    default void writeAttachments(Map<String, Object> attachments) throws IOException {
        writeObject(attachments);
    }
}
