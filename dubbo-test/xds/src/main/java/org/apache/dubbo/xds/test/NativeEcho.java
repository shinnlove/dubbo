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
package org.apache.dubbo.xds.test;

import org.apache.dubbo.common.stream.StreamObserver;

import java.util.concurrent.CompletableFuture;

/**
 * xDS 配置与流量管理的接口。调用方可通过 {@code echo} 使用这一契约。
 *
 * Business API used by the native application; metadata is exported by Dubbo itself.
 */
public interface NativeEcho {
    /**
     * 实现 {@code echo} 时以消息为输入，返回 {@code String} 类型的结果。
     *
     * @param message 消息
     */
    String echo(String message);

    /**
     * 实现 {@code asyncEcho} 时以消息为输入，返回 {@code CompletableFuture<String>} 类型的结果。
     *
     * @param message 消息
     * @return 表示后续完成结果的 Future
     */
    CompletableFuture<String> asyncEcho(String message);

    /**
     * 实现 {@code watch} 时以消息、{@code observer}为输入。
     *
     * @param message 消息
     */
    void watch(String message, StreamObserver<String> observer);
}
