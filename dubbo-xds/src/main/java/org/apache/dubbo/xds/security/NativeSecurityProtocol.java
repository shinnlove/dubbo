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
package org.apache.dubbo.xds.security;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.Wrapper;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.config.RegistryConfig;
import org.apache.dubbo.rpc.Exporter;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Protocol;
import org.apache.dubbo.rpc.ProtocolServer;
import org.apache.dubbo.xds.bootstrap.Bootstrapper;
import org.apache.dubbo.xds.bootstrap.Bootstrapper.BootstrapInfo;
import org.apache.dubbo.xds.registry.XdsEndpoint;
import org.apache.dubbo.xds.security.XdsServerBindings.ServerLease;
import org.apache.dubbo.xds.traffic.XdsAdmissionInvoker;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.apache.dubbo.common.constants.CommonConstants.ANYHOST_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.ANYHOST_VALUE;
import static org.apache.dubbo.rpc.cluster.Constants.EXPORT_KEY;

/**
 * 在 Dubbo SPI 配置中以 {@code xds-security} 登记到 {@link org.apache.dubbo.rpc.Protocol}。
 * 所在模块负责xDS 配置与流量管理。
 *
 * Initializes native inbound policy before any metadata/business socket can be exported.
 */
@Wrapper(
        matches = {"tri", "dubbo", "registry", "service-discovery-registry"},
        order = 1000)
public final class NativeSecurityProtocol implements Protocol {
    /** 委托对象。 */
    private final Protocol delegate;

    /** 由 {@link #destroy} 清空的{@code Set<OwnedExporter<?>>}。 */
    private final Set<OwnedExporter<?>> exporters = ConcurrentHashMap.newKeySet();

    /** 由 {@link #destroy} 清空的{@code Set<Integer>}。 */
    private final Set<Integer> ports = ConcurrentHashMap.newKeySet();

    /**
     * 构造时保存委托对象。
     *
     * @param delegate 委托对象
     */
    public NativeSecurityProtocol(Protocol delegate) {
        this.delegate = delegate;
    }

    /**
     * 读取默认端口。结果取自 {@code delegate.getDefaultPort()}。
     *
     * @see org.apache.dubbo.rpc.Protocol#getDefaultPort
     */
    @Override
    public int getDefaultPort() {
        return delegate.getDefaultPort();
    }

    /**
     * 结果取自 {@code delegate.getServers()}。
     *
     * @see org.apache.dubbo.rpc.Protocol#getServers
     */
    @Override
    public List<ProtocolServer> getServers() {
        return delegate.getServers();
    }

    /**
     * 通过 {@code sources} 追加条目。
     *
     * @param invoker 调用器
     * @see org.apache.dubbo.rpc.Protocol#export
     */
    @Override
    public <T> Exporter<T> export(Invoker<T> invoker) {
        URL origin = invoker.getUrl();
        URL provider = origin;
        List<URL> sources = new ArrayList<>();
        if ("registry".equals(origin.getProtocol()) || "service-discovery-registry".equals(origin.getProtocol())) {
            if (!"xds".equals(origin.getParameter("registry"))) {
                return delegate.export(invoker);
            }
            Object value = origin.getAttribute(EXPORT_KEY);
            if (!(value instanceof URL)) {
                throw new IllegalArgumentException("Missing native registry provider URL");
            }
            provider = (URL) value;
            sources.add(origin);
        } else if ("tri".equals(provider.getProtocol())) {
            if (provider.getParameter("xds.enabled", false)) {
                sources.add(provider);
            }
            for (RegistryConfig registry : provider.getOrDefaultApplicationModel()
                    .getApplicationConfigManager()
                    .getRegistries()) {
                if ("xds".equals(registry.getProtocol())
                        || (registry.getAddress() != null
                                && registry.getAddress().startsWith("xds://"))) {
                    URL registryUrl = registry.getAddress() == null
                            ? URL.valueOf("xds://localhost")
                            : URL.valueOf(registry.getAddress());
                    if (registry.getParameters() != null) {
                        registryUrl = registryUrl.addParameters(registry.getParameters());
                    }
                    sources.add(registryUrl);
                }
            }
        }
        if (!"tri".equals(provider.getProtocol()) || sources.isEmpty()) {
            return delegate.export(invoker);
        }
        BootstrapInfo bootstrap = null;
        long wait = 30000;
        try {
            for (URL source : sources) {
                long sourceWait = source.getParameter("xds.bootstrap.wait", 30000L);
                BootstrapInfo candidate = Bootstrapper.load(
                        System.getenv(),
                        source.getParameter("xds.bootstrap.file"),
                        source.getParameter("xds.bootstrap.config"),
                        sourceWait);
                if (bootstrap != null && !bootstrap.getFingerprint().equals(candidate.getFingerprint())) {
                    throw new IllegalStateException("Conflicting native bootstrap sources for one provider");
                }
                bootstrap = candidate;
                wait = Math.min(wait, sourceWait);
            }
        } catch (IOException error) {
            throw new IllegalStateException("Unable to initialize provider xDS bootstrap", error);
        }
        int port = provider.getParameter("bind.port", provider.getPort());
        String host = provider.getParameter("bind.ip", "0.0.0.0");
        // Normal ServiceConfig publishes a concrete bind.ip while ANYHOST makes transport listen on wildcard.
        if (provider.getParameter(ANYHOST_KEY, false) || NetUtils.isInvalidLocalHost(host)) {
            host = ANYHOST_VALUE;
        }
        String address = (host.contains(":") ? "[" + host + "]" : host) + ":" + port;
        ServerLease lease = XdsServerBindings.acquire(bootstrap, address, port);
        ports.add(port);
        try {
            lease.awaitInitial(wait);
            OwnedExporter<T> exported = new OwnedExporter<>(delegate.export(invoker), lease);
            exporters.add(exported);
            return exported;
        } catch (RuntimeException | Error error) {
            lease.close();
            throw error;
        }
    }

    /**
     * 相关处理委托给 {@code delegate.refer}。
     *
     * @param type 类型
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.rpc.Protocol#refer
     */
    @Override
    public <T> Invoker<T> refer(Class<T> type, URL url) {
        Invoker<T> invoker = delegate.refer(type, NativeTlsAdapter.decorate(url));
        XdsEndpoint endpoint = NativeTlsAdapter.endpoint(url);
        return endpoint != null && "tri".equals(url.getProtocol())
                ? new XdsAdmissionInvoker<>(invoker, endpoint)
                : invoker;
    }

    /**
     * 执行期间释放 {@code delegate}。
     *
     * @see org.apache.dubbo.rpc.Protocol#destroy
     */
    @Override
    public void destroy() {
        try {
            delegate.destroy();
        } finally {
            exporters.forEach(OwnedExporter::release);
            exporters.clear();
            ports.forEach(XdsServerBindings::discardRetired);
            ports.clear();
        }
    }

    /**
     * xDS 配置与流量管理中的 {@code OwnedExporter}。
     * 承接 {@link org.apache.dubbo.rpc.Exporter} 的约定。
     */
    private final class OwnedExporter<T> implements Exporter<T> {
        /** 委托对象。 */
        final Exporter<T> delegate;

        /** 由 {@link #unexport} 关闭的{@code ServerLease}。 */
        final ServerLease lease;

        /** 关闭标志。 */
        final AtomicBoolean closed = new AtomicBoolean();

        /**
         * 构造时保存委托对象、{@code lease}。
         *
         * @param delegate 委托对象
         */
        OwnedExporter(Exporter<T> delegate, ServerLease lease) {
            this.delegate = delegate;
            this.lease = lease;
        }

        /**
         * 读取调用器。结果取自 {@code delegate.getInvoker()}。
         *
         * @see org.apache.dubbo.rpc.Exporter#getInvoker
         */
        @Override
        public Invoker<T> getInvoker() {
            return delegate.getInvoker();
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code delegate.register()}。
         *
         * @see org.apache.dubbo.rpc.Exporter#register
         */
        @Override
        public void register() {
            delegate.register();
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code delegate.unregister()}。
         *
         * @see org.apache.dubbo.rpc.Exporter#unregister
         */
        @Override
        public void unregister() {
            delegate.unregister();
        }

        /**
         * 执行期间关闭 {@code lease}。
         *
         * @see org.apache.dubbo.rpc.Exporter#unexport
         */
        @Override
        public void unexport() {
            if (closed.compareAndSet(false, true)) {
                try {
                    delegate.unexport();
                } finally {
                    lease.close();
                    exporters.remove(this);
                }
            }
        }

        /**
         * 执行期间关闭 {@code lease}。
         */
        void release() {
            if (closed.compareAndSet(false, true)) {
                lease.close();
            }
        }
    }
}
