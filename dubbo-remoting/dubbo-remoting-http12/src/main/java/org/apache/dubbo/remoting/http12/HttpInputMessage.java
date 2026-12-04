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
package org.apache.dubbo.remoting.http12;

import java.io.IOException;
import java.io.InputStream;

/**
 * HTTP 消息与传输的接口。调用方可通过 {@code getBody} 使用这一契约。
 */
public interface HttpInputMessage extends AutoCloseable {

    /**
     * 读取消息体。
     *
     * @return 消息体
     */
    InputStream getBody();

    /**
     * 将处理委托给下层对象。具体调用 {@code getBody().close()}。
     */
    @Override
    default void close() throws IOException {
        getBody().close();
    }
}
