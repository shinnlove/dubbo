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
package org.apache.dubbo.rpc.protocol.tri;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.Configuration;
import org.apache.dubbo.rpc.Constants;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Triple 协议调用中的 {@code ServletExchanger}。可从 {@code init} 查看具体处理。
 */
public final class ServletExchanger {

    private static final AtomicReference<URL> url = new AtomicReference<>();

    /** 服务端端口。 */
    private static final AtomicReference<Integer> serverPort = new AtomicReference<>();

    private static boolean ENABLED = false;

    /**
     * 相关处理委托给 {@code configuration.getBoolean}。
     *
     * @param configuration 配置
     */
    public static void init(Configuration configuration) {
        ENABLED = configuration.getBoolean(Constants.H2_SETTINGS_SERVLET_ENABLED, false);
    }

    private ServletExchanger() {}

    /**
     * 读取启用标志。
     *
     * @return 条件是否成立
     */
    public static boolean isEnabled() {
        return ENABLED;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code ServletExchanger.url.compareAndSet(null, url)}。
     *
     * @param url 本次操作使用的 URL
     */
    public static void bind(URL url) {
        ServletExchanger.url.compareAndSet(null, url);
    }

    /**
     * 绑定服务端端口。
     * 具体调用 {@code ServletExchanger.serverPort.compareAndSet(null, serverPort)}。
     *
     * @param serverPort 服务端端口
     */
    public static void bindServerPort(int serverPort) {
        ServletExchanger.serverPort.compareAndSet(null, serverPort);
    }

    /**
     * 读取URL。
     *
     * @return URL
     */
    public static URL getUrl() {
        return Objects.requireNonNull(url.get(), "ServletExchanger not bound to triple protocol");
    }

    /**
     * 读取服务端端口。结果取自 {@code serverPort.get()}。
     *
     * @return 服务端端口
     */
    public static Integer getServerPort() {
        return serverPort.get();
    }
}
