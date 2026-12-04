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
package org.apache.dubbo.remoting.exchange.support;

import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.exchange.ExchangeChannel;
import org.apache.dubbo.remoting.exchange.ExchangeHandler;
import org.apache.dubbo.remoting.telnet.support.TelnetHandlerAdapter;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.util.concurrent.CompletableFuture;

/**
 * 请求与应答的关联中的适配器。
 * 承接 {@link org.apache.dubbo.remoting.telnet.support.TelnetHandlerAdapter} 的约定。
 */
public abstract class ExchangeHandlerAdapter extends TelnetHandlerAdapter implements ExchangeHandler {
    /**
     * 将 {@code frameworkModel} 传给父类构造器。
     *
     * @param frameworkModel 框架作用域模型
     */
    public ExchangeHandlerAdapter(FrameworkModel frameworkModel) {
        super(frameworkModel);
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param channel 通道
     * @param msg 消息
     * @see org.apache.dubbo.remoting.exchange.ExchangeHandler#reply
     */
    @Override
    public CompletableFuture<Object> reply(ExchangeChannel channel, Object msg) throws RemotingException {
        return null;
    }
}
