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

/**
 * 对象序列化中传递的异常类型。
 *
 * Serialized runtime exceptions, internal flow,
 * will be converted into general exceptions and added to serialization tags when returning to rpc
 */
public class SerializationException extends Exception {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -3160452149606778709L;

    /**
     * 将 {@code msg} 传给父类构造器。
     *
     * @param msg 消息
     */
    public SerializationException(String msg) {
        super(msg);
    }

    /**
     * 将 {@code cause} 传给父类构造器。
     *
     * @param cause 异常原因
     */
    public SerializationException(Throwable cause) {
        super(cause);
    }
}
