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

/**
 * Triple 协议调用中的包装器。内部持有 {@code original}。
 */
public final class ThrowableWrapper extends RuntimeException {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 1L;

    /** 原始。保存 {@link #getOriginal} 返回的值。 */
    private final Throwable original;

    /**
     * 构造时保存原始。
     *
     * @param original 原始
     */
    public ThrowableWrapper(Throwable original) {
        super(original.getMessage(), null);
        this.original = original;
        setStackTrace(original.getStackTrace());
    }

    /**
     * 读取原始。
     *
     * @return 原始
     */
    public Throwable getOriginal() {
        return original;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public Throwable fillInStackTrace() {
        return null;
    }

    /**
     * 读取原始。
     *
     * @return 异常原因
     */
    @Override
    public Throwable getCause() {
        return original;
    }
}
