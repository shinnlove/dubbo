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
package org.apache.dubbo.rpc.model;

import java.io.OutputStream;

/**
 * 服务运行时模型的接口。调用方可通过 {@code pack} 使用这一契约。
 */
public interface Pack {

    /**
     * 实现 {@code pack} 时以对象为输入，返回 {@code byte[]} 类型的结果。
     *
     * @deprecated use {@link #pack(Object, OutputStream)} instead
     * @param obj 对象
     */
    @Deprecated
    byte[] pack(Object obj) throws Exception;

    /**
     * 将处理委托给下层对象。具体调用 {@code out.write(pack(obj))}。
     *
     * @param obj 对象
     */
    default void pack(Object obj, OutputStream out) throws Exception {
        out.write(pack(obj));
    }
}
