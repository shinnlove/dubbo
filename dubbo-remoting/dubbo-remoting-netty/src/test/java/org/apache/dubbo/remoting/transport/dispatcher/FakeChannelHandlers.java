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
package org.apache.dubbo.remoting.transport.dispatcher;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.Dispatcher;

/**
 * 测试使用的 {@code FakeChannelHandlers}，以 {@link org.apache.dubbo.remoting.transport.dispatcher.ChannelHandlers} 作为协作契约。
 */
public class FakeChannelHandlers extends ChannelHandlers {

    /**
     * 初始化 {@code FakeChannelHandlers}。
     */
    public FakeChannelHandlers() {
        super();
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code ChannelHandlers.setTestingChannelHandlers(new FakeChannelHandlers())}。
     */
    public static void setTestingChannelHandlers() {
        ChannelHandlers.setTestingChannelHandlers(new FakeChannelHandlers());
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code ChannelHandlers.setTestingChannelHandlers(new ChannelHandlers())}。
     */
    public static void resetChannelHandlers() {
        ChannelHandlers.setTestingChannelHandlers(new ChannelHandlers());
    }

    /**
     * 包装内部。相关处理委托给 {@code ExtensionLoader.getExtensionLoader}。
     *
     * @param handler 处理器
     * @param url 本次操作使用的 URL
     */
    @Override
    protected ChannelHandler wrapInternal(ChannelHandler handler, URL url) {
        return ExtensionLoader.getExtensionLoader(Dispatcher.class)
                .getAdaptiveExtension()
                .dispatch(handler, url);
    }
}
