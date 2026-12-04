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
package org.apache.dubbo.remoting.api.pu;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.api.WireProtocol;
import org.apache.dubbo.remoting.transport.AbstractServer;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.apache.dubbo.common.constants.CommonConstants.COMMA_SEPARATOR;
import static org.apache.dubbo.common.constants.CommonConstants.EXT_PROTOCOL;

/**
 * 远程通信中的 {@code AbstractPortUnificationServer}。
 * 承接 {@link org.apache.dubbo.remoting.transport.AbstractServer} 的约定。
 */
public abstract class AbstractPortUnificationServer extends AbstractServer {

    /**
     * 协议集合的索引，映射类型为 {@code Map<String, WireProtocol>}。
     *
     * extension name -> activate WireProtocol
     */
    private volatile Map<String, WireProtocol> protocols;

    /*
    protocol name --> URL object
    wire protocol will get url object to config server pipeline for channel
     */
    /** 支持的URL集合的索引，映射类型为 {@code Map<String, URL>}。 */
    private Map<String, URL> supportedUrls;

    /*
    protocol name --> ChannelHandler object
    wire protocol will get handler to config server pipeline for channel
    (for triple protocol, it's a default handler that do nothing)
     */
    /** {@code supportedHandlers}的索引，映射类型为 {@code Map<String, ChannelHandler>}。 */
    private Map<String, ChannelHandler> supportedHandlers;

    /**
     * 将 {@code url, handler} 传给父类构造器。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    public AbstractPortUnificationServer(URL url, ChannelHandler handler) throws RemotingException {
        super(url, handler);
    }

    /**
     * 读取协议集合。
     *
     * @return 协议集合
     */
    public Map<String, WireProtocol> getProtocols() {
        return protocols;
    }

    /**
     * 内部调用 {@link #doOpen0}。
     *
     * @see org.apache.dubbo.remoting.transport.AbstractServer#doOpen
     */
    @Override
    protected final void doOpen() {
        // initialize supportedUrls and supportedHandlers before potential usage to avoid NPE.
        supportedUrls = new ConcurrentHashMap<>();
        supportedHandlers = new ConcurrentHashMap<>();

        ExtensionLoader<WireProtocol> loader =
                getUrl().getOrDefaultFrameworkModel().getExtensionLoader(WireProtocol.class);
        Map<String, WireProtocol> protocols = loader.getActivateExtension(getUrl(), new String[0]).stream()
                .collect(Collectors.toConcurrentMap(loader::getExtensionName, Function.identity()));
        // load extra protocols
        String extraProtocols = getUrl().getParameter(EXT_PROTOCOL);
        if (StringUtils.isNotEmpty(extraProtocols)) {
            Arrays.stream(extraProtocols.split(COMMA_SEPARATOR)).forEach(p -> {
                protocols.put(p, loader.getExtension(p));
            });
        }
        this.protocols = protocols;
        doOpen0();
    }

    protected abstract void doOpen0();

    /*
    This method registers URL object and corresponding channel handler to pu server.
    In PuServerExchanger.bind, this method is called with ConcurrentHashMap.computeIfPresent to register messages to
    this supportedUrls and supportedHandlers
     */
    /**
     * 添加支持的协议。通过 {@code this.supportedUrls} 记录键值映射。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    public void addSupportedProtocol(URL url, ChannelHandler handler) {
        this.supportedUrls.put(url.getProtocol(), url);
        this.supportedHandlers.put(url.getProtocol(), handler);
    }

    /**
     * 读取支持的URL集合。
     *
     * @return 支持的URL集合
     */
    protected Map<String, URL> getSupportedUrls() {
        // this getter is just used by implementation of this class
        return supportedUrls;
    }

    /**
     * 返回字段 {@code supportedHandlers}。
     */
    public Map<String, ChannelHandler> getSupportedHandlers() {
        // this getter is just used by implementation of this class
        return supportedHandlers;
    }
}
