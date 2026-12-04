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
package com.alibaba.dubbo.remoting;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.remoting.ChannelHandler;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.remoting.Dispatcher}。
 */
@Deprecated
public interface Dispatcher extends org.apache.dubbo.remoting.Dispatcher {

    /**
     * 实现 {@code dispatch} 时以处理器、URL为输入，返回 {@code com.alibaba.dubbo.remoting.ChannelHandler} 类型的结果。
     *
     * @param handler 处理器
     * @param url 本次操作使用的 URL
     */
    com.alibaba.dubbo.remoting.ChannelHandler dispatch(
            com.alibaba.dubbo.remoting.ChannelHandler handler, com.alibaba.dubbo.common.URL url);

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param handler 处理器
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.remoting.Dispatcher#dispatch
     */
    @Override
    default ChannelHandler dispatch(ChannelHandler handler, URL url) {
        return null;
    }
}
