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
package org.apache.dubbo.remoting.http12.exception;

/**
 * HTTP 消息与传输中传递的异常类型。
 * 承接 {@link org.apache.dubbo.remoting.http12.exception.HttpStatusException} 的约定。
 */
public class UnimplementedException extends HttpStatusException {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 1L;

    /** 保存 {@link #getUnimplemented} 返回的值。 */
    private final String unimplemented;

    /**
     * 构造时保存{@code unimplemented}。
     */
    public UnimplementedException(String unimplemented) {
        // 404 as for an unknown service: gRPC clients get UNIMPLEMENTED, also those that read the code from :status
        super(404, "unimplemented " + unimplemented);
        this.unimplemented = unimplemented;
    }

    /**
     * 返回字段 {@code unimplemented}。
     */
    public String getUnimplemented() {
        return unimplemented;
    }
}
