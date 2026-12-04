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
package org.apache.dubbo.rpc.service;

/**
 * RPC 调用的接口。调用方可通过 {@code $echo} 使用这一契约。
 *
 * Echo service.
 * @export
 */
public interface EchoService {

    /**
     * 实现 {@code $echo} 时以消息为输入，返回 {@code Object} 类型的结果。
     *
     * echo test.
     *
     * @param message message.
     * @return message.
     */
    Object $echo(Object message);
}
