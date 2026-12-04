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
package org.apache.dubbo.remoting.transport.netty;

import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.exchange.ExchangeChannel;
import org.apache.dubbo.remoting.exchange.support.Replier;

/**
 * 测试使用的 {@code TelnetClientHandler}，以 {@link org.apache.dubbo.remoting.exchange.support.Replier} 作为协作契约。
 *
 * Date: 4/28/11
 * Time: 11:15 AM
 */
public class TelnetClientHandler implements Replier<String> {

    /**
     * 返回路径中使用 {@code String.class} 作为结果。
     *
     * @return 对应的 Java 类型
     */
    public Class<String> interest() {
        return String.class;
    }

    /**
     * 返回路径中使用 {@code msg} 作为结果。
     *
     * @param channel 通道
     * @param msg 消息
     */
    public Object reply(ExchangeChannel channel, String msg) throws RemotingException {
        return msg;
    }
}
