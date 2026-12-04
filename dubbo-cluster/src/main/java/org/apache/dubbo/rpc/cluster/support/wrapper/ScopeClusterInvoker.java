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
package org.apache.dubbo.rpc.cluster.support.wrapper;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.url.component.DubboServiceAddressURL;
import org.apache.dubbo.common.url.component.ServiceConfigURL;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.rpc.Exporter;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Protocol;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.cluster.Cluster;
import org.apache.dubbo.rpc.cluster.ClusterInvoker;
import org.apache.dubbo.rpc.cluster.Directory;
import org.apache.dubbo.rpc.cluster.directory.StaticDirectory;
import org.apache.dubbo.rpc.listener.ExporterChangeListener;
import org.apache.dubbo.rpc.listener.InjvmExporterListener;
import org.apache.dubbo.rpc.support.RpcUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.apache.dubbo.common.constants.CommonConstants.BROADCAST_CLUSTER;
import static org.apache.dubbo.common.constants.CommonConstants.CLUSTER_KEY;
import static org.apache.dubbo.rpc.Constants.GENERIC_KEY;
import static org.apache.dubbo.rpc.Constants.LOCAL_PROTOCOL;
import static org.apache.dubbo.rpc.Constants.SCOPE_KEY;
import static org.apache.dubbo.rpc.Constants.SCOPE_LOCAL;
import static org.apache.dubbo.rpc.Constants.SCOPE_REMOTE;
import static org.apache.dubbo.rpc.cluster.Constants.PEER_KEY;

/**
 * 集群调用与容错中的 {@code ScopeClusterInvoker}。
 * 承接 {@link org.apache.dubbo.rpc.cluster.ClusterInvoker} 的约定。
 * 主要处理入口为 {@code invoke}。
 *
 * ScopeClusterInvoker is a cluster invoker which handles the invocation logic of a single service in a specific scope.
 * <p>
 * It selects between local and remote invoker at runtime.
 *
 * @param <T> the type of service interface
 */
public class ScopeClusterInvoker<T> implements ClusterInvoker<T>, ExporterChangeListener {

    /** 记录 ScopeClusterInvoker 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(ScopeClusterInvoker.class);

    private final Object createLock = new Object();

    /** 协议SPI。 */
    private Protocol protocolSPI;

    /** 调用目录。保存 {@link #getDirectory} 返回的值。 */
    private final Directory<T> directory;

    /** 调用器。保存 {@link #getInvoker} 返回的值。 */
    private final Invoker<T> invoker;

    /** 由 {@link #isAvailable} 查询的{@code AtomicBoolean}。 */
    private final AtomicBoolean isExported;

    /** 由 {@link #invoke} 执行调用的{@code Invoker<T>}。 */
    private volatile Invoker<T> injvmInvoker;

    /** 在 {@link #destroy} 中通过 {@code removeExporterChangeListener} 访问的 {@code InjvmExporterListener}。 */
    private volatile InjvmExporterListener injvmExporterListener;

    private boolean peerFlag;
    private boolean injvmFlag;

    /**
     * 构造时保存调用目录、调用器。
     *
     * @param directory 调用目录
     * @param invoker 调用器
     */
    public ScopeClusterInvoker(Directory<T> directory, Invoker<T> invoker) {
        this.directory = directory;
        this.invoker = invoker;
        this.isExported = new AtomicBoolean(false);
        init();
    }

    /**
     * 读取URL。结果取自 {@code directory.getConsumerUrl()}。
     *
     * @see org.apache.dubbo.common.Node#getUrl
     */
    @Override
    public URL getUrl() {
        return directory.getConsumerUrl();
    }

    /**
     * 读取注册中心URL。结果取自 {@code directory.getUrl()}。
     *
     * @see org.apache.dubbo.rpc.cluster.ClusterInvoker#getRegistryUrl
     */
    @Override
    public URL getRegistryUrl() {
        return directory.getUrl();
    }

    /**
     * 读取调用目录。
     *
     * @see org.apache.dubbo.rpc.cluster.ClusterInvoker#getDirectory
     */
    @Override
    public Directory<T> getDirectory() {
        return directory;
    }

    /**
     * 判断销毁条件是否成立。判定条件为 {@code directory.isDestroyed()}。
     *
     * @see org.apache.dubbo.rpc.cluster.ClusterInvoker#isDestroyed
     */
    @Override
    public boolean isDestroyed() {
        return directory.isDestroyed();
    }

    /**
     * 判断可用状态条件是否成立。
     * {@code peerFlag || isBroadcast()} 成立时返回 {@code invoker.isAvailable()}。
     *
     * @see org.apache.dubbo.common.Node#isAvailable
     */
    @Override
    public boolean isAvailable() {
        if (peerFlag || isBroadcast()) {
            // If it's a point-to-point direct connection or broadcasting, it should be called remotely.
            return invoker.isAvailable();
        }
        if (injvmFlag && isForceLocal()) {
            // If it's a local call, it should be called locally.
            return isExported.get();
        }
        if (injvmFlag && isExported.get()) {
            // If allow local call, check if local exported first
            return true;
        }
        return invoker.isAvailable();
    }

    /**
     * 内部调用 {@link #destroyInjvmInvoker}。
     *
     * @see org.apache.dubbo.common.Node#destroy
     */
    @Override
    public void destroy() {
        if (injvmExporterListener != null) {
            injvmExporterListener.removeExporterChangeListener(this, getUrl().getServiceKey());
        }
        destroyInjvmInvoker();
        this.invoker.destroy();
    }

    /**
     * 读取接口。结果取自 {@code directory.getInterface()}。
     *
     * @see org.apache.dubbo.rpc.Invoker#getInterface
     */
    @Override
    public Class<T> getInterface() {
        return directory.getInterface();
    }

    /**
     * 内部调用 {@link #isBroadcast}。
     *
     * Checks if the current ScopeClusterInvoker is exported to the local JVM and invokes the corresponding Invoker.
     * If it's not exported locally, then it delegates the invocation to the original Invoker.
     *
     * @param invocation the invocation to be performed
     * @return the result of the invocation
     * @throws RpcException if there was an error during the invocation
     * @see org.apache.dubbo.rpc.Invoker#invoke
     */
    @Override
    public Result invoke(Invocation invocation) throws RpcException {
        // When broadcasting, it should be called remotely.
        if (isBroadcast()) {
            if (logger.isDebugEnabled()) {
                logger.debug("Performing broadcast call for method: " + RpcUtils.getMethodName(invocation)
                        + " of service: " + getUrl().getServiceKey());
            }
            return invoker.invoke(invocation);
        }
        if (peerFlag) {
            if (logger.isDebugEnabled()) {
                logger.debug("Performing point-to-point call for method: " + RpcUtils.getMethodName(invocation)
                        + " of service: " + getUrl().getServiceKey());
            }
            // If it's a point-to-point direct connection, invoke the original Invoker
            return invoker.invoke(invocation);
        }
        if (isInjvmExported()) {
            if (logger.isDebugEnabled()) {
                logger.debug("Performing local JVM call for method: " + RpcUtils.getMethodName(invocation)
                        + " of service: " + getUrl().getServiceKey());
            }
            // If it's exported to the local JVM, invoke the corresponding Invoker
            return injvmInvoker.invoke(invocation);
        }
        if (logger.isDebugEnabled()) {
            logger.debug("Performing remote call for method: " + RpcUtils.getMethodName(invocation) + " of service: "
                    + getUrl().getServiceKey());
        }
        // Otherwise, delegate the invocation to the original Invoker
        return invoker.invoke(invocation);
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code BROADCAST_CLUSTER.equalsIgnoreCase(getUrl().getParameter(CLUSTER_KEY))}。
     *
     * @return 条件是否成立
     */
    private boolean isBroadcast() {
        return BROADCAST_CLUSTER.equalsIgnoreCase(getUrl().getParameter(CLUSTER_KEY));
    }

    /**
     * 处理导出句柄变更导出。{@code isExported.get()} 成立时直接结束处理。
     *
     * @param exporter 导出句柄
     * @see org.apache.dubbo.rpc.listener.ExporterChangeListener#onExporterChangeExport
     */
    @Override
    public void onExporterChangeExport(Exporter<?> exporter) {
        if (isExported.get()) {
            return;
        }
        if (getUrl().getServiceKey().equals(exporter.getInvoker().getUrl().getServiceKey())
                && exporter.getInvoker().getUrl().getProtocol().equalsIgnoreCase(LOCAL_PROTOCOL)) {
            createInjvmInvoker(exporter);
            isExported.compareAndSet(false, true);
        }
    }

    /**
     * 内部调用 {@link #destroyInjvmInvoker}。
     *
     * @param exporter 导出句柄
     * @see org.apache.dubbo.rpc.listener.ExporterChangeListener#onExporterChangeUnExport
     */
    @Override
    public void onExporterChangeUnExport(Exporter<?> exporter) {
        if (getUrl().getServiceKey().equals(exporter.getInvoker().getUrl().getServiceKey())
                && exporter.getInvoker().getUrl().getProtocol().equalsIgnoreCase(LOCAL_PROTOCOL)) {
            destroyInjvmInvoker();
            isExported.compareAndSet(true, false);
        }
    }

    /**
     * 读取调用器。
     *
     * @return 用于执行目标调用的 Invoker
     */
    public Invoker<?> getInvoker() {
        return invoker;
    }

    /**
     * 其中读取注册中心URL的步骤交给 {@link #getRegistryUrl}。
     *
     * Initializes the ScopeClusterInvoker instance.
     */
    private void init() {
        Boolean peer = (Boolean) getUrl().getAttribute(PEER_KEY);
        String isInjvm = getUrl().getParameter(LOCAL_PROTOCOL);
        // When the point-to-point direct connection is directly connected,
        // the initialization is directly ended
        if (peer != null && peer) {
            peerFlag = true;
            return;
        }
        // Check if the service has been exported through Injvm protocol
        if (injvmInvoker == null
                && LOCAL_PROTOCOL.equalsIgnoreCase(getRegistryUrl().getProtocol())) {
            injvmInvoker = invoker;
            isExported.compareAndSet(false, true);
            injvmFlag = true;
            return;
        }
        // Check if the service has been exported through Injvm protocol or the SCOPE_LOCAL parameter is set
        if (Boolean.TRUE.toString().equalsIgnoreCase(isInjvm)
                || SCOPE_LOCAL.equalsIgnoreCase(getUrl().getParameter(SCOPE_KEY))) {
            injvmFlag = true;
        } else if (isInjvm == null) {
            injvmFlag = isNotRemoteOrGeneric();
        }

        protocolSPI = getUrl().getApplicationModel()
                .getExtensionLoader(Protocol.class)
                .getAdaptiveExtension();
        injvmExporterListener =
                getUrl().getOrDefaultFrameworkModel().getBeanFactory().getBean(InjvmExporterListener.class);
        injvmExporterListener.addExporterChangeListener(this, getUrl().getServiceKey());
    }

    /**
     * 相关处理委托给 {@code SCOPE_REMOTE.equalsIgnoreCase}。
     *
     * Check if the service is a generalized call or the SCOPE_REMOTE parameter is set
     *
     * @return boolean
     */
    private boolean isNotRemoteOrGeneric() {
        return !SCOPE_REMOTE.equalsIgnoreCase(getUrl().getParameter(SCOPE_KEY))
                && !getUrl().getParameter(GENERIC_KEY, false);
    }

    /**
     * {@code isExportedValue && localOnce} 成立时返回 {@code true}。
     * 内部调用 {@link #isForceLocal}。
     *
     * Checks whether the current ScopeClusterInvoker is exported to the local JVM and returns a boolean value.
     *
     * @return true if the ScopeClusterInvoker is exported to the local JVM, false otherwise
     * @throws RpcException if there was an error during the invocation
     */
    private boolean isInjvmExported() {
        Boolean localInvoke = RpcContext.getServiceContext().getLocalInvoke();
        boolean isExportedValue = isExported.get();
        boolean localOnce = (localInvoke != null && localInvoke);
        // Determine whether this call is local
        if (isExportedValue && localOnce) {
            return true;
        }

        // Determine whether this call is remote
        if (localInvoke != null && !localInvoke) {
            return false;
        }

        // When calling locally, determine whether it does not meet the requirements
        if (!isExportedValue && (isForceLocal() || localOnce)) {
            // If it's supposed to be exported to the local JVM ,but it's not, throw an exception
            throw new RpcException(
                    "Local service for " + getUrl().getServiceInterface() + " has not been exposed yet!");
        }

        return isExportedValue && injvmFlag;
    }

    /**
     * 相关处理委托给 {@code SCOPE_LOCAL.equalsIgnoreCase}。
     *
     * @return 条件是否成立
     */
    private boolean isForceLocal() {
        return SCOPE_LOCAL.equalsIgnoreCase(getUrl().getParameter(SCOPE_KEY))
                || Boolean.TRUE.toString().equalsIgnoreCase(getUrl().getParameter(LOCAL_PROTOCOL));
    }

    /**
     * 相关处理委托给 {@code url.setScopeModel}。
     *
     * Creates a new Invoker for the current ScopeClusterInvoker and exports it to the local JVM.
     *
     * @param exporter 导出句柄
     */
    private void createInjvmInvoker(Exporter<?> exporter) {
        if (injvmInvoker == null) {
            synchronized (createLock) {
                if (injvmInvoker == null) {
                    URL url = new ServiceConfigURL(
                            LOCAL_PROTOCOL,
                            NetUtils.getLocalHost(),
                            getUrl().getPort(),
                            getInterface().getName(),
                            getUrl().getParameters());
                    url = url.setScopeModel(getUrl().getScopeModel());
                    url = url.setServiceModel(getUrl().getServiceModel());

                    DubboServiceAddressURL consumerUrl = new DubboServiceAddressURL(
                            url.getUrlAddress(),
                            url.getUrlParam(),
                            exporter.getInvoker().getUrl(),
                            null);

                    Invoker<?> invoker = protocolSPI.refer(getInterface(), consumerUrl);
                    List<Invoker<?>> invokers = new ArrayList<>();
                    invokers.add(invoker);
                    injvmInvoker = Cluster.getCluster(url.getScopeModel(), Cluster.DEFAULT, false)
                            .join(new StaticDirectory(url, invokers), true);
                }
            }
        }
    }

    /**
     * 执行期间释放 {@code injvmInvoker}。
     *
     * Destroy the existing InjvmInvoker.
     */
    private void destroyInjvmInvoker() {
        if (injvmInvoker != null) {
            injvmInvoker.destroy();
            injvmInvoker = null;
        }
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "ScopeClusterInvoker{" + "directory="
                + directory + ", isExported="
                + isExported + ", peerFlag="
                + peerFlag + ", injvmFlag="
                + injvmFlag + '}';
    }
}
