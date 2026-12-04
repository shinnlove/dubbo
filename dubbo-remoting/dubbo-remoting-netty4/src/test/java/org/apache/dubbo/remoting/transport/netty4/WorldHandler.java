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

import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.exchange.ExchangeChannel;
import org.apache.dubbo.remoting.exchange.support.Replier;

/**
 * 测试使用的 {@code WorldHandler}，以 {@link org.apache.dubbo.remoting.exchange.support.Replier} 作为协作契约。
 *
 * DataHandler
 */
public class WorldHandler implements Replier<World> {

    /**
     * 返回路径中使用 {@code World.class} 作为结果。
     *
     * @return 对应的 Java 类型
     */
    public Class<World> interest() {
        return World.class;
    }

    /**
     * 新建并返回 {@code Hello}。
     *
     * @param channel 通道
     * @param msg 消息
     */
    public Object reply(ExchangeChannel channel, World msg) throws RemotingException {
        return new Hello("hello," + msg.getName());
    }
}
