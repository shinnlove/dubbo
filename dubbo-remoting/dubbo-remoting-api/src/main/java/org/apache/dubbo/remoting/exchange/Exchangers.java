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
package org.apache.dubbo.remoting.exchange;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.exchange.support.ExchangeHandlerDispatcher;
import org.apache.dubbo.remoting.exchange.support.Replier;
import org.apache.dubbo.remoting.transport.ChannelHandlerAdapter;

/**
 * 请求与应答的关联中的 {@code Exchangers}。可从 {@code bind} 查看具体处理。
 *
 * Exchanger facade. (API, Static, ThreadSafe)
 */
public class Exchangers {
    private Exchangers() {}

    /**
     * 结果取自 {@code bind(URL.valueOf(url), replier)}。
     *
     * @param url 本次操作使用的 URL
     */
    public static ExchangeServer bind(String url, Replier<?> replier) throws RemotingException {
        return bind(URL.valueOf(url), replier);
    }

    /**
     * 结果取自 {@code bind(url, new ChannelHandlerAdapter(), replier)}。
     *
     * @param url 本次操作使用的 URL
     */
    public static ExchangeServer bind(URL url, Replier<?> replier) throws RemotingException {
        return bind(url, new ChannelHandlerAdapter(), replier);
    }

    /**
     * 结果取自 {@code bind(URL.valueOf(url), handler, replier)}。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    public static ExchangeServer bind(String url, ChannelHandler handler, Replier<?> replier) throws RemotingException {
        return bind(URL.valueOf(url), handler, replier);
    }

    /**
     * 相关处理委托给 {@code url.getOrDefaultFrameworkModel}。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    public static ExchangeServer bind(URL url, ChannelHandler handler, Replier<?> replier) throws RemotingException {
        return bind(url, new ExchangeHandlerDispatcher(url.getOrDefaultFrameworkModel(), replier, handler));
    }

    /**
     * 结果取自 {@code bind(URL.valueOf(url), handler)}。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    public static ExchangeServer bind(String url, ExchangeHandler handler) throws RemotingException {
        return bind(URL.valueOf(url), handler);
    }

    /**
     * URL为空时抛出 {@code IllegalArgumentException}。内部调用 {@link #getExchanger}。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    public static ExchangeServer bind(URL url, ExchangeHandler handler) throws RemotingException {
        if (url == null) {
            throw new IllegalArgumentException("url == null");
        }
        if (handler == null) {
            throw new IllegalArgumentException("handler == null");
        }
        url = url.addParameterIfAbsent(Constants.CODEC_KEY, "exchange");
        return getExchanger(url).bind(url, handler);
    }

    /**
     * 结果取自 {@code connect(URL.valueOf(url))}。
     *
     * @param url 本次操作使用的 URL
     */
    public static ExchangeClient connect(String url) throws RemotingException {
        return connect(URL.valueOf(url));
    }

    /**
     * 结果取自 {@code connect(url, new ChannelHandlerAdapter(), null)}。
     *
     * @param url 本次操作使用的 URL
     */
    public static ExchangeClient connect(URL url) throws RemotingException {
        return connect(url, new ChannelHandlerAdapter(), null);
    }

    /**
     * 结果取自 {@code connect(URL.valueOf(url), new ChannelHandlerAdapter(), replier)}。
     *
     * @param url 本次操作使用的 URL
     */
    public static ExchangeClient connect(String url, Replier<?> replier) throws RemotingException {
        return connect(URL.valueOf(url), new ChannelHandlerAdapter(), replier);
    }

    /**
     * 结果取自 {@code connect(url, new ChannelHandlerAdapter(), replier)}。
     *
     * @param url 本次操作使用的 URL
     */
    public static ExchangeClient connect(URL url, Replier<?> replier) throws RemotingException {
        return connect(url, new ChannelHandlerAdapter(), replier);
    }

    /**
     * 结果取自 {@code connect(URL.valueOf(url), handler, replier)}。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    public static ExchangeClient connect(String url, ChannelHandler handler, Replier<?> replier)
            throws RemotingException {
        return connect(URL.valueOf(url), handler, replier);
    }

    /**
     * 相关处理委托给 {@code url.getOrDefaultFrameworkModel}。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    public static ExchangeClient connect(URL url, ChannelHandler handler, Replier<?> replier) throws RemotingException {
        return connect(url, new ExchangeHandlerDispatcher(url.getOrDefaultFrameworkModel(), replier, handler));
    }

    /**
     * 结果取自 {@code connect(URL.valueOf(url), handler)}。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    public static ExchangeClient connect(String url, ExchangeHandler handler) throws RemotingException {
        return connect(URL.valueOf(url), handler);
    }

    /**
     * URL为空时抛出 {@code IllegalArgumentException}。内部调用 {@link #getExchanger}。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    public static ExchangeClient connect(URL url, ExchangeHandler handler) throws RemotingException {
        if (url == null) {
            throw new IllegalArgumentException("url == null");
        }
        if (handler == null) {
            throw new IllegalArgumentException("handler == null");
        }
        return getExchanger(url).connect(url, handler);
    }

    /**
     * 相关处理委托给 {@code url.getParameter}。
     *
     * @param url 本次操作使用的 URL
     */
    public static Exchanger getExchanger(URL url) {
        String type = url.getParameter(Constants.EXCHANGER_KEY, Constants.DEFAULT_EXCHANGER);
        return url.getOrDefaultFrameworkModel()
                .getExtensionLoader(Exchanger.class)
                .getExtension(type);
    }
}
