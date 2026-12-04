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
package org.apache.dubbo.rpc.cluster.directory;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.Version;
import org.apache.dubbo.common.config.Configuration;
import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.common.constants.LoggerCodeConstants;
import org.apache.dubbo.common.diagnostics.RegistryPushTrace;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.threadpool.manager.FrameworkExecutorRepository;
import org.apache.dubbo.common.utils.ConcurrentHashSet;
import org.apache.dubbo.common.utils.LockUtils;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.metrics.event.MetricsEventBus;
import org.apache.dubbo.metrics.model.key.MetricsKey;
import org.apache.dubbo.metrics.registry.event.RegistryEvent;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.cluster.Directory;
import org.apache.dubbo.rpc.cluster.Router;
import org.apache.dubbo.rpc.cluster.RouterChain;
import org.apache.dubbo.rpc.cluster.SingleRouterChain;
import org.apache.dubbo.rpc.cluster.router.state.BitList;
import org.apache.dubbo.rpc.cluster.support.ClusterUtils;
import org.apache.dubbo.rpc.diagnostics.RpcDiagnostics;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

import static org.apache.dubbo.common.constants.CommonConstants.CONSUMER;
import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_RECONNECT_TASK_PERIOD;
import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_RECONNECT_TASK_TRY_COUNT;
import static org.apache.dubbo.common.constants.CommonConstants.INTERFACE_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.MONITOR_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.PATH_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.PROTOCOL_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.RECONNECT_TASK_PERIOD;
import static org.apache.dubbo.common.constants.CommonConstants.RECONNECT_TASK_TRY_COUNT;
import static org.apache.dubbo.common.constants.CommonConstants.REGISTER_IP_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.CLUSTER_NO_VALID_PROVIDER;
import static org.apache.dubbo.common.utils.StringUtils.isNotEmpty;
import static org.apache.dubbo.rpc.cluster.Constants.CONSUMER_URL_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.REFER_KEY;

/**
 * 持有全部、有效和暂不可用的 Invoker 集合。读路径取候选快照并执行路由，刷新路径负责替换集合或调整连通状态。
 *
 * Abstract implementation of Directory: Invoker list returned from this Directory's list method have been filtered by Routers
 */
public abstract class AbstractDirectory<T> implements Directory<T> {

    // logger
    /** 记录 AbstractDirectory 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(AbstractDirectory.class);

    /** URL。保存 {@link #getUrl} 返回的值。 */
    private final URL url;

    /** 销毁标志。由 {@link #destroy} 更新，{@link #isDestroyed} 读取。 */
    private volatile boolean destroyed = false;

    /** 消费者URL。由 {@link #setConsumerUrl} 更新，{@link #getConsumerUrl} 读取。 */
    protected volatile URL consumerUrl;

    /** 路由链。由 {@link #setRouterChain} 更新，{@link #getRouterChain} 读取。 */
    protected RouterChain<T> routerChain;

    /** 查询参数表的索引，映射类型为 {@code Map<String, String>}。 */
    protected final Map<String, String> queryMap;

    /**
     * 候选调用器集合初始化标志。
     *
     * Invokers initialized flag.
     */
    private volatile boolean invokersInitialized = false;

    /**
     * 候选调用器集合。
     *
     * All invokers from registry
     */
    private volatile BitList<Invoker<T>> invokers = BitList.emptyList();

    /**
     * 有效候选调用器集合。由 {@link #refreshInvokerInternal} 更新的状态。
     *
     * Valid Invoker. All invokers from registry exclude unavailable and disabled invokers.
     */
    private volatile BitList<Invoker<T>> validInvokers = BitList.emptyList();

    /**
     * 保存 {@link #getInvokersToReconnect} 返回的值。
     *
     * Waiting to reconnect invokers.
     */
    protected volatile List<Invoker<T>> invokersToReconnect = new CopyOnWriteArrayList<>();

    /**
     * 已禁用候选调用器集合。保存 {@link #getDisabledInvokers} 返回的值。
     *
     * Disabled Invokers. Will not be recovered in reconnect task, but be recovered if registry remove it.
     */
    protected final Set<Invoker<T>> disabledInvokers = new ConcurrentHashSet<>();

    /** 保存 {@link #getCheckConnectivityPermit} 返回的值。 */
    private final Semaphore checkConnectivityPermit = new Semaphore(1);

    /** 在 {@link #checkConnectivity} 中通过 {@code schedule} 访问的 {@code ScheduledExecutorService}。 */
    private final ScheduledExecutorService connectivityExecutor;

    /** 保存 {@link #getConnectivityCheckFuture} 返回的值。 */
    private volatile ScheduledFuture<?> connectivityCheckFuture;

    /** 调用器刷新锁。 */
    private final ReentrantReadWriteLock invokerRefreshLock = new ReentrantReadWriteLock(true);

    /** 调用器刷新读锁。 */
    private final ReentrantReadWriteLock.ReadLock invokerRefreshReadLock = invokerRefreshLock.readLock();

    /** 调用器刷新写锁。 */
    private final ReentrantReadWriteLock.WriteLock invokerRefreshWriteLock = invokerRefreshLock.writeLock();

    /**
     * The max count of invokers for each reconnect task select to try to reconnect.
     */
    private final int reconnectTaskTryCount;

    /**
     * The period of reconnect task if needed. (in ms)
     */
    private final int reconnectTaskPeriod;

    /** 应用作用域模型。 */
    private ApplicationModel applicationModel;

    /** 保存 {@link #getDiagnostics} 返回的值。 */
    protected final DirectoryDiagnostics diagnostics;

    /**
     * 沿用本类的构造流程，以 {@code url, null, false} 作为委托参数。
     *
     * @param url 本次操作使用的 URL
     */
    public AbstractDirectory(URL url) {
        this(url, null, false);
    }

    /**
     * 沿用本类的构造流程，以 {@code url, null, isUrlFromRegistry} 作为委托参数。
     *
     * @param url 本次操作使用的 URL
     */
    public AbstractDirectory(URL url, boolean isUrlFromRegistry) {
        this(url, null, isUrlFromRegistry);
    }

    /**
     * 使用URL、路由链、{@code isUrlFromRegistry} 创建 {@code AbstractDirectory}。
     *
     * @param url 本次操作使用的 URL
     * @param routerChain 路由链
     */
    public AbstractDirectory(URL url, RouterChain<T> routerChain, boolean isUrlFromRegistry) {
        if (url == null) {
            throw new IllegalArgumentException("url == null");
        }

        this.url = url.removeAttribute(REFER_KEY).removeAttribute(MONITOR_KEY);

        Map<String, String> queryMap;
        Object referParams = url.getAttribute(REFER_KEY);
        if (referParams instanceof Map) {
            queryMap = (Map<String, String>) referParams;
            this.consumerUrl = (URL) url.getAttribute(CONSUMER_URL_KEY);
        } else {
            queryMap = StringUtils.parseQueryString(url.getParameterAndDecoded(REFER_KEY));
        }

        // remove some local only parameters
        applicationModel = url.getOrDefaultApplicationModel();
        this.queryMap =
                applicationModel.getBeanFactory().getBean(ClusterUtils.class).mergeLocalParams(queryMap);

        if (consumerUrl == null) {
            String host =
                    isNotEmpty(queryMap.get(REGISTER_IP_KEY)) ? queryMap.get(REGISTER_IP_KEY) : this.url.getHost();
            String path = isNotEmpty(queryMap.get(PATH_KEY)) ? queryMap.get(PATH_KEY) : queryMap.get(INTERFACE_KEY);
            String consumedProtocol = isNotEmpty(queryMap.get(PROTOCOL_KEY)) ? queryMap.get(PROTOCOL_KEY) : CONSUMER;

            URL consumerUrlFrom = this.url
                    .setHost(host)
                    .setPort(0)
                    .setProtocol(consumedProtocol)
                    .setPath(path);
            if (isUrlFromRegistry) {
                // reserve parameters if url is already a consumer url
                consumerUrlFrom = consumerUrlFrom.clearParameters();
            }
            this.consumerUrl = consumerUrlFrom.addParameters(queryMap);
        }

        this.connectivityExecutor = applicationModel
                .getFrameworkModel()
                .getBeanFactory()
                .getBean(FrameworkExecutorRepository.class)
                .getConnectivityScheduledExecutor();
        Configuration configuration = ConfigurationUtils.getGlobalConfiguration(url.getOrDefaultModuleModel());
        this.reconnectTaskTryCount = configuration.getInt(RECONNECT_TASK_TRY_COUNT, DEFAULT_RECONNECT_TASK_TRY_COUNT);
        this.reconnectTaskPeriod = configuration.getInt(RECONNECT_TASK_PERIOD, DEFAULT_RECONNECT_TASK_PERIOD);
        setRouterChain(routerChain);
        diagnostics = new DirectoryDiagnostics(this.url, this.consumerUrl);
    }

    /**
     * 在目录与路由链的读锁保护下取得可用集合快照，按本次 Invocation 调用 doList，最后返回只读的路由结果。
     *
     * @param invocation 本次调用描述
     * @throws RpcException RPC 调用、引用或导出失败时抛出，具体阶段见错误码及原因
     * @see org.apache.dubbo.rpc.cluster.Directory#list
     */
    @Override
    public List<Invoker<T>> list(Invocation invocation) throws RpcException {
        if (destroyed) {
            throw new RpcException(
                    "Directory of type " + this.getClass().getSimpleName() + " already destroyed for service "
                            + getConsumerUrl().getServiceKey() + " from registry " + getUrl());
        }

        BitList<Invoker<T>> availableInvokers;
        SingleRouterChain<T> singleChain = null;
        try {
            if (routerChain != null) {
                routerChain.getLock().readLock().lock();
            }
            boolean lockAcquired = false;
            try {
                if (!invokerRefreshReadLock.tryLock(LockUtils.DEFAULT_TIMEOUT, TimeUnit.MILLISECONDS)) {
                    throw new RpcException(
                            "Failed to acquire read lock on invokerRefreshLock within timeout. " + "Timeout: "
                                    + LockUtils.DEFAULT_TIMEOUT + "ms, " + "Lock state: [readLockHeld="
                                    + invokerRefreshLock.getReadLockCount() + ", writeLockHeld="
                                    + invokerRefreshLock.isWriteLocked() + ", writeLockHeldByCurrentThread="
                                    + invokerRefreshLock.isWriteLockedByCurrentThread() + "], Service: "
                                    + getConsumerUrl().getServiceKey());
                }
                lockAcquired = true;
                // use clone to avoid being modified at doList().
                // 在读锁内复制当前候选集合，避免遍历时与地址刷新交错。
                if (invokersInitialized) {
                    availableInvokers = validInvokers.clone();
                } else {
                    availableInvokers = invokers.clone();
                }
                RpcDiagnostics.Call diagnosticCall = RpcDiagnostics.call(invocation);
                if (diagnosticCall != null) {
                    diagnosticCall.directory(
                            diagnostics.getId(),
                            diagnostics.getAppliedVersion(),
                            invokers.size(),
                            availableInvokers.size());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RpcException(
                        "Interrupted while acquiring read lock for invoker access, cause: " + e.getMessage(), e);
            } finally {
                if (lockAcquired) {
                    invokerRefreshReadLock.unlock();
                }
            }

            if (routerChain != null) {
                singleChain = routerChain.getSingleChain(getConsumerUrl(), availableInvokers, invocation);
                singleChain.getLock().readLock().lock();
            }
            // 对本次调用应用路由约束，集群容错层从剩余节点中做最终选择。
            List<Invoker<T>> routedResult = doList(singleChain, availableInvokers, invocation);
            if (routedResult.isEmpty()) {
                // 2-2 - No provider available.

                logger.warn(
                        CLUSTER_NO_VALID_PROVIDER,
                        "provider server or registry center crashed",
                        "",
                        "No provider available after connectivity filter for the service "
                                + getConsumerUrl().getServiceKey()
                                + " All routed invokers' size: " + routedResult.size()
                                + " from registry " + this
                                + " on the consumer " + NetUtils.getLocalHost()
                                + " using the dubbo version " + Version.getVersion() + ".");
            }
            return Collections.unmodifiableList(routedResult);
        } finally {
            if (singleChain != null) {
                singleChain.getLock().readLock().unlock();
            }
            if (routerChain != null) {
                routerChain.getLock().readLock().unlock();
            }
        }
    }

    /**
     * 读取URL。
     *
     * @return URL
     * @see org.apache.dubbo.common.Node#getUrl
     */
    @Override
    public URL getUrl() {
        return url;
    }

    /**
     * 读取路由链。
     *
     * @return 路由链
     */
    public RouterChain<T> getRouterChain() {
        return routerChain;
    }

    /**
     * 设置路由链。
     *
     * @param routerChain 路由链
     */
    public void setRouterChain(RouterChain<T> routerChain) {
        this.routerChain = routerChain;
    }

    /**
     * 添加路由器集合。相关处理委托给 {@code routerChain.addRouters}。
     *
     * @param routers 路由器集合
     */
    protected void addRouters(List<Router> routers) {
        routers = routers == null ? Collections.emptyList() : routers;
        routerChain.addRouters(routers);
    }

    /**
     * 读取消费者URL。
     *
     * @return 消费者URL
     */
    public URL getConsumerUrl() {
        return consumerUrl;
    }

    /**
     * 设置消费者URL。
     *
     * @param consumerUrl 消费者URL
     */
    public void setConsumerUrl(URL consumerUrl) {
        this.consumerUrl = consumerUrl;
    }

    /**
     * 读取销毁标志。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.rpc.cluster.Directory#isDestroyed
     */
    @Override
    public boolean isDestroyed() {
        return destroyed;
    }

    /**
     * 其中销毁候选调用器集合的步骤交给 {@link #destroyInvokers}。
     *
     * @see org.apache.dubbo.common.Node#destroy
     */
    @Override
    public void destroy() {
        destroyed = true;
        destroyInvokers();
        invokersToReconnect.clear();
        disabledInvokers.clear();
        diagnostics.destroy();
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @see org.apache.dubbo.rpc.cluster.Directory#discordAddresses
     */
    @Override
    public void discordAddresses() {
        // do nothing by default
    }

    /**
     * 相关处理委托给 {@code LockUtils.safeLock}。
     *
     * @param invoker 调用器
     * @see org.apache.dubbo.rpc.cluster.Directory#addInvalidateInvoker
     */
    @Override
    public void addInvalidateInvoker(Invoker<T> invoker) {
        LockUtils.safeLock(invokerRefreshWriteLock, LockUtils.DEFAULT_TIMEOUT, () -> {
            // 1. remove this invoker from validInvokers list, this invoker will not be listed in the next time
            if (removeValidInvoker(invoker)) {
                // 2. add this invoker to reconnect list
                invokersToReconnect.add(invoker);
                diagnostics.counts(
                        invokers.size(),
                        validInvokers.size(),
                        disabledInvokers.size(),
                        invokersToReconnect.size(),
                        "CONNECTIVITY_LOST");
                // 3. try start check connectivity task
                checkConnectivity();

                logger.info("The invoker " + invoker.getUrl()
                        + " has been added to invalidate list due to connectivity problem. "
                        + "Will trying to reconnect to it in the background.");
            }
        });
    }

    /**
     * 内部调用 {@link #getSummary}。
     */
    public void checkConnectivity() {
        // try to submit task, to ensure there is only one task at most for each directory
        if (checkConnectivityPermit.tryAcquire()) {
            this.connectivityCheckFuture = connectivityExecutor.schedule(
                    () -> {
                        try {
                            if (isDestroyed()) {
                                return;
                            }
                            RpcContext.getServiceContext().setConsumerUrl(getConsumerUrl());
                            List<Invoker<T>> needDeleteList = new ArrayList<>();
                            List<Invoker<T>> invokersToTry = new ArrayList<>();

                            // 1. pick invokers from invokersToReconnect
                            // limit max reconnectTaskTryCount, prevent this task hang up all the connectivityExecutor
                            // for long time
                            LockUtils.safeLock(invokerRefreshWriteLock, LockUtils.DEFAULT_TIMEOUT, () -> {
                                if (invokersToReconnect.size() < reconnectTaskTryCount) {
                                    invokersToTry.addAll(invokersToReconnect);
                                } else {
                                    for (int i = 0; i < reconnectTaskTryCount; i++) {
                                        Invoker<T> tInvoker = invokersToReconnect.get(
                                                ThreadLocalRandom.current().nextInt(invokersToReconnect.size()));
                                        if (!invokersToTry.contains(tInvoker)) {
                                            // ignore if is selected, invokersToTry's size is always smaller than
                                            // reconnectTaskTryCount + 1
                                            invokersToTry.add(tInvoker);
                                        }
                                    }
                                }
                            });

                            // 2. try to check the invoker's status
                            for (Invoker<T> invoker : invokersToTry) {
                                AtomicBoolean invokerExist = new AtomicBoolean(false);
                                LockUtils.safeLock(invokerRefreshWriteLock, LockUtils.DEFAULT_TIMEOUT, () -> {
                                    invokerExist.set(invokers.contains(invoker));
                                });
                                // Should not lock here, `invoker.isAvailable` may need some time to check
                                if (invokerExist.get()) {
                                    if (invoker.isAvailable()) {
                                        needDeleteList.add(invoker);
                                    }
                                } else {
                                    needDeleteList.add(invoker);
                                }
                            }

                            // 3. recover valid invoker
                            LockUtils.safeLock(invokerRefreshWriteLock, LockUtils.DEFAULT_TIMEOUT, () -> {
                                for (Invoker<T> tInvoker : needDeleteList) {
                                    if (invokers.contains(tInvoker)) {
                                        addValidInvoker(tInvoker);
                                        logger.info("Recover service address: " + tInvoker.getUrl()
                                                + "  from invalid list.");
                                    } else {
                                        logger.info(
                                                "The invoker " + tInvoker.getUrl()
                                                        + " has been removed from invokers list. Will remove it in reconnect list.");
                                    }
                                    invokersToReconnect.remove(tInvoker);
                                }
                            });
                        } catch (Throwable t) {
                            logger.error(
                                    LoggerCodeConstants.INTERNAL_ERROR,
                                    "",
                                    "",
                                    "Error occurred when check connectivity. ",
                                    t);
                        } finally {
                            checkConnectivityPermit.release();
                        }

                        // 4. submit new task if it has more to recover
                        LockUtils.safeLock(invokerRefreshWriteLock, LockUtils.DEFAULT_TIMEOUT, () -> {
                            if (!invokersToReconnect.isEmpty()) {
                                checkConnectivity();
                            }
                        });
                        diagnostics.counts(
                                invokers.size(),
                                validInvokers.size(),
                                disabledInvokers.size(),
                                invokersToReconnect.size(),
                                "CONNECTIVITY_CHECK");
                        MetricsEventBus.publish(RegistryEvent.refreshDirectoryEvent(
                                applicationModel, getSummary(), getDirectoryMeta()));
                    },
                    reconnectTaskPeriod,
                    TimeUnit.MILLISECONDS);
        }
        MetricsEventBus.publish(
                RegistryEvent.refreshDirectoryEvent(applicationModel, getSummary(), getDirectoryMeta()));
    }

    /**
     * 刷新调用器。内部调用 {@link #getSummary}。
     *
     * Refresh invokers from total invokers
     * 1. all the invokers in need to reconnect list should be removed in the valid invokers list
     * 2. all the invokers in disabled invokers list should be removed in the valid invokers list
     * 3. all the invokers disappeared from total invokers should be removed in the need to reconnect list
     * 4. all the invokers disappeared from total invokers should be removed in the disabled invokers list
     */
    public void refreshInvoker() {
        LockUtils.safeLock(invokerRefreshWriteLock, LockUtils.DEFAULT_TIMEOUT, () -> {
            // 在读锁内复制当前候选集合，避免遍历时与地址刷新交错。
            if (invokersInitialized) {
                refreshInvokerInternal();
            }
        });
        MetricsEventBus.publish(
                RegistryEvent.refreshDirectoryEvent(applicationModel, getSummary(), getDirectoryMeta()));
    }

    /**
     * 结果取自 {@code Collections.emptyMap()}。
     */
    protected Map<String, String> getDirectoryMeta() {
        return Collections.emptyMap();
    }

    /**
     * 刷新调用器内部。其中刷新候选调用器集合的步骤交给 {@link #refreshInvokers}。
     */
    private void refreshInvokerInternal() {
        BitList<Invoker<T>> copiedInvokers = invokers.clone();
        refreshInvokers(copiedInvokers, invokersToReconnect);
        refreshInvokers(copiedInvokers, disabledInvokers);
        validInvokers = copiedInvokers;
    }

    /**
     * 刷新候选调用器集合。通过 {@code targetInvokers} 移除相应条目。
     *
     * @param targetInvokers 目标候选调用器集合
     */
    private void refreshInvokers(BitList<Invoker<T>> targetInvokers, Collection<Invoker<T>> invokersToRemove) {
        List<Invoker<T>> needToRemove = new LinkedList<>();
        for (Invoker<T> tInvoker : invokersToRemove) {
            if (targetInvokers.contains(tInvoker)) {
                targetInvokers.remove(tInvoker);
            } else {
                needToRemove.add(tInvoker);
            }
        }
        invokersToRemove.removeAll(needToRemove);
    }

    /**
     * 添加已禁用调用器。内部调用 {@link #getSummary}。
     *
     * @param invoker 调用器
     * @see org.apache.dubbo.rpc.cluster.Directory#addDisabledInvoker
     */
    @Override
    public void addDisabledInvoker(Invoker<T> invoker) {
        LockUtils.safeLock(invokerRefreshWriteLock, LockUtils.DEFAULT_TIMEOUT, () -> {
            if (invokers.contains(invoker)) {
                disabledInvokers.add(invoker);
                removeValidInvoker(invoker);
                logger.info("Disable service address: " + invoker.getUrl() + ".");
            }
        });
        MetricsEventBus.publish(
                RegistryEvent.refreshDirectoryEvent(applicationModel, getSummary(), getDirectoryMeta()));
    }

    /**
     * 恢复已禁用调用器。内部调用 {@link #getSummary}。
     *
     * @param invoker 调用器
     * @see org.apache.dubbo.rpc.cluster.Directory#recoverDisabledInvoker
     */
    @Override
    public void recoverDisabledInvoker(Invoker<T> invoker) {
        LockUtils.safeLock(invokerRefreshWriteLock, LockUtils.DEFAULT_TIMEOUT, () -> {
            if (disabledInvokers.remove(invoker)) {
                try {
                    addValidInvoker(invoker);
                    logger.info("Recover service address: " + invoker.getUrl() + "  from disabled list.");
                } catch (Throwable ignore) {

                }
            }
        });
        MetricsEventBus.publish(
                RegistryEvent.refreshDirectoryEvent(applicationModel, getSummary(), getDirectoryMeta()));
    }

    /**
     * 刷新路由器。其中读取消费者URL的步骤交给 {@link #getConsumerUrl}。
     */
    protected final void refreshRouter(BitList<Invoker<T>> newlyInvokers, Runnable switchAction) {
        try {
            long version = diagnostics.getCandidateVersion();
            RegistryPushTrace trace = RegistryPushTrace.current();
            String service = trace == null ? null : getConsumerUrl().getServiceKey();
            routerChain.setInvokers(newlyInvokers.clone(), () -> {
                switchAction.run();
                diagnostics.applied(
                        version,
                        newlyInvokers.size(),
                        newlyInvokers.isEmpty() ? 0 : validInvokers.size(),
                        newlyInvokers.isEmpty() ? 0 : disabledInvokers.size(),
                        newlyInvokers.isEmpty() ? 0 : invokersToReconnect.size(),
                        newlyInvokers.isEmpty() ? "EXPLICIT_EMPTY" : "ADDRESS_UPDATE");
                if (trace != null) {
                    trace.record(
                            "invoker.publish",
                            "success",
                            "",
                            RpcDiagnostics.fields(
                                    "service", service, "publishedVersion", version, "invokers", newlyInvokers.size()));
                }
            });
        } catch (Throwable t) {
            diagnostics.rejected("ROUTER_REFRESH_FAILED", newlyInvokers.size());
            logger.error(
                    LoggerCodeConstants.INTERNAL_ERROR,
                    "",
                    "",
                    "Error occurred when refreshing router chain. " + "The addresses from notification: "
                            + newlyInvokers.stream()
                                    .map(Invoker::getUrl)
                                    .map(URL::getAddress)
                                    .collect(Collectors.joining(", ")),
                    t);

            throw t;
        }
    }

    /**
     * 返回字段 {@code checkConnectivityPermit}。
     *
     * for ut only
     */
    @Deprecated
    public Semaphore getCheckConnectivityPermit() {
        return checkConnectivityPermit;
    }

    /**
     * 返回字段 {@code connectivityCheckFuture}。
     *
     * for ut only
     */
    @Deprecated
    public ScheduledFuture<?> getConnectivityCheckFuture() {
        return connectivityCheckFuture;
    }

    /**
     * 读取候选调用器集合。结果取自 {@code invokers.clone()}。
     *
     * @return 候选调用器集合
     */
    public BitList<Invoker<T>> getInvokers() {
        // return clone to avoid being modified.
        return invokers.clone();
    }

    /**
     * 读取有效候选调用器集合。结果取自 {@code validInvokers.clone()}。
     *
     * @return 有效候选调用器集合
     */
    public BitList<Invoker<T>> getValidInvokers() {
        // return clone to avoid being modified.
        return validInvokers.clone();
    }

    /**
     * 返回字段 {@code invokersToReconnect}。
     */
    public List<Invoker<T>> getInvokersToReconnect() {
        return invokersToReconnect;
    }

    /**
     * 读取已禁用候选调用器集合。
     *
     * @return 已禁用候选调用器集合
     */
    public Set<Invoker<T>> getDisabledInvokers() {
        return disabledInvokers;
    }

    /**
     * 设置候选调用器集合。内部调用 {@link #getSummary}。
     *
     * @param invokers 候选调用器集合
     */
    protected void setInvokers(BitList<Invoker<T>> invokers) {
        LockUtils.safeLock(invokerRefreshWriteLock, LockUtils.DEFAULT_TIMEOUT, () -> {
            this.invokers = invokers;
            refreshInvokerInternal();
            this.invokersInitialized = true;
        });

        MetricsEventBus.publish(
                RegistryEvent.refreshDirectoryEvent(applicationModel, getSummary(), getDirectoryMeta()));
    }

    /**
     * 销毁候选调用器集合。相关处理委托给 {@code LockUtils.safeLock}。
     */
    protected void destroyInvokers() {
        // set empty instead of clearing to support concurrent access.
        LockUtils.safeLock(invokerRefreshWriteLock, LockUtils.DEFAULT_TIMEOUT, () -> {
            this.invokers = BitList.emptyList();
            this.validInvokers = BitList.emptyList();
            this.invokersInitialized = false;
        });
    }

    /**
     * 添加有效调用器。内部调用 {@link #getSummary}。
     *
     * @param invoker 调用器
     * @return 条件是否成立
     */
    private boolean addValidInvoker(Invoker<T> invoker) {
        AtomicBoolean result = new AtomicBoolean(false);
        LockUtils.safeLock(invokerRefreshWriteLock, LockUtils.DEFAULT_TIMEOUT, () -> {
            result.set(this.validInvokers.add(invoker));
        });
        MetricsEventBus.publish(
                RegistryEvent.refreshDirectoryEvent(applicationModel, getSummary(), getDirectoryMeta()));
        diagnostics.counts(
                invokers.size(),
                validInvokers.size(),
                disabledInvokers.size(),
                invokersToReconnect.size(),
                "CONNECTIVITY_RECOVERED");
        return result.get();
    }

    /**
     * 移除有效调用器。内部调用 {@link #getSummary}。
     *
     * @param invoker 调用器
     * @return 条件是否成立
     */
    private boolean removeValidInvoker(Invoker<T> invoker) {
        AtomicBoolean result = new AtomicBoolean(false);
        LockUtils.safeLock(invokerRefreshWriteLock, LockUtils.DEFAULT_TIMEOUT, () -> {
            result.set(this.validInvokers.remove(invoker));
        });
        MetricsEventBus.publish(
                RegistryEvent.refreshDirectoryEvent(applicationModel, getSummary(), getDirectoryMeta()));
        diagnostics.counts(
                invokers.size(),
                validInvokers.size(),
                disabledInvokers.size(),
                invokersToReconnect.size(),
                "CONNECTIVITY_OR_DISABLED");
        return result.get();
    }

    /**
     * 返回字段 {@code diagnostics}。
     */
    public DirectoryDiagnostics getDiagnostics() {
        return diagnostics;
    }

    /**
     * 实现 {@code doList} 时以{@code singleRouterChain}、候选调用器集合为输入，返回 {@code List<Invoker<T>>} 类型的结果。
     *
     * @param invokers 候选调用器集合
     * @param invocation 本次调用描述
     * @throws RpcException RPC 调用、引用或导出失败时抛出，具体阶段见错误码及原因
     */
    protected abstract List<Invoker<T>> doList(
            SingleRouterChain<T> singleRouterChain, BitList<Invoker<T>> invokers, Invocation invocation)
            throws RpcException;

    /**
     * {@code validInvokers.isEmpty()} 成立时返回 {@code "empty"}。
     * 其中读取有效候选调用器集合的步骤交给 {@link #getValidInvokers}。
     */
    protected String joinValidInvokerAddresses() {
        BitList<Invoker<T>> validInvokers = getValidInvokers().clone();
        if (validInvokers.isEmpty()) {
            return "empty";
        }
        return validInvokers.stream()
                .limit(5)
                .map(Invoker::getUrl)
                .map(URL::getAddress)
                .collect(Collectors.joining(","));
    }

    /**
     * 内部调用 {@link #groupByServiceKey}。
     */
    private Map<MetricsKey, Map<String, Integer>> getSummary() {
        Map<MetricsKey, Map<String, Integer>> summaryMap = new HashMap<>();

        summaryMap.put(MetricsKey.DIRECTORY_METRIC_NUM_VALID, groupByServiceKey(getValidInvokers()));
        summaryMap.put(MetricsKey.DIRECTORY_METRIC_NUM_DISABLE, groupByServiceKey(getDisabledInvokers()));
        summaryMap.put(MetricsKey.DIRECTORY_METRIC_NUM_TO_RECONNECT, groupByServiceKey(getInvokersToReconnect()));
        summaryMap.put(MetricsKey.DIRECTORY_METRIC_NUM_ALL, groupByServiceKey(getInvokers()));
        return summaryMap;
    }

    /**
     * 结果取自 {@code Collections.singletonMap(getConsumerUrl().getServiceKey(), invokers.size())}。
     *
     * @param invokers 候选调用器集合
     */
    private Map<String, Integer> groupByServiceKey(Collection<Invoker<T>> invokers) {
        return Collections.singletonMap(getConsumerUrl().getServiceKey(), invokers.size());
    }

    /**
     * 转换为字符串。相关处理委托给 {@code invokers.stream}。
     */
    @Override
    public String toString() {
        return "Directory(" + "invokers: "
                + invokers.size() + "["
                + invokers.stream()
                        .map(Invoker::getUrl)
                        .map(URL::getAddress)
                        .limit(3)
                        .collect(Collectors.joining(", "))
                + "]" + ", validInvokers: "
                + validInvokers.size() + "["
                + validInvokers.stream()
                        .map(Invoker::getUrl)
                        .map(URL::getAddress)
                        .limit(3)
                        .collect(Collectors.joining(", "))
                + "]" + ", invokersToReconnect: "
                + invokersToReconnect.size() + "["
                + invokersToReconnect.stream()
                        .map(Invoker::getUrl)
                        .map(URL::getAddress)
                        .limit(3)
                        .collect(Collectors.joining(", "))
                + "]" + ')';
    }
}
