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
package org.apache.dubbo.remoting.transport.netty4;

import org.apache.dubbo.remoting.api.ssl.ContextOperator;

import io.netty.handler.ssl.SslContext;

/**
 * Netty 4 传输中的 {@code NettySslContextOperator}。
 * 承接 {@link org.apache.dubbo.remoting.api.ssl.ContextOperator} 的约定。
 * 主要处理入口为 {@code buildContext}。
 */
public class NettySslContextOperator implements ContextOperator {

    /**
     * 构造上下文。该实现固定返回 {@code null}。
     *
     * @see org.apache.dubbo.remoting.api.ssl.ContextOperator#buildContext
     */
    @Override
    public SslContext buildContext() {
        return null;
    }
}
