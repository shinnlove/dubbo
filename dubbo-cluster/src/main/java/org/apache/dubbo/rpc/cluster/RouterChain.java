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
package org.apache.dubbo.rpc.cluster;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.common.constants.LoggerCodeConstants;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.cluster.router.RouterSnapshotSwitcher;
import org.apache.dubbo.rpc.cluster.router.state.BitList;
import org.apache.dubbo.rpc.cluster.router.state.StateRouter;
import org.apache.dubbo.rpc.cluster.router.state.StateRouterFactory;
import org.apache.dubbo.rpc.model.ModuleModel;
import org.apache.dubbo.rpc.model.ScopeModelUtil;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

import static org.apache.dubbo.rpc.cluster.Constants.ROUTER_KEY;

/**
 * 组织目录上的路由规则。目录更新会影响预计算的状态，调用时再结合消费者 URL 和 Invocation 选用相应路由链。
 *
 * Router chain
 */
public class RouterChain<T> {
    /** 记录 RouterChain 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(RouterChain.class);

    /** 主入口链。保存 {@link #getSingleChain} 返回的值。 */
    private volatile SingleRouterChain<T> mainChain;

    /** 在 {@link #setInvokers} 中通过 {@code getLock} 访问的 {@code SingleRouterChain}。 */
    private volatile SingleRouterChain<T> backupChain;

    /** 当前链。由 {@link #destroy} 更新，{@link #getSingleChain} 读取。 */
    private volatile SingleRouterChain<T> currentChain;

    /**
     * 构造链。内部调用 {@link #buildSingleChain}。
     *
     * @param <T> 此方法使用的类型参数
     * @param interfaceClass 服务接口类型
     * @param url 本次操作使用的 URL
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static <T> RouterChain<T> buildChain(Class<T> interfaceClass, URL url) {
        SingleRouterChain<T> chain1 = buildSingleChain(interfaceClass, url);
        SingleRouterChain<T> chain2 = buildSingleChain(interfaceClass, url);
        return new RouterChain<>(new SingleRouterChain[] {chain1, chain2});
    }

    /**
     * 相关处理委托给 {@code url.getOrDefaultModuleModel}。
     *
     * @param <T> 此方法使用的类型参数
     * @param interfaceClass 服务接口类型
     * @param url 本次操作使用的 URL
     */
    public static <T> SingleRouterChain<T> buildSingleChain(Class<T> interfaceClass, URL url) {
        ModuleModel moduleModel = url.getOrDefaultModuleModel();

        List<RouterFactory> extensionFactories =
                moduleModel.getExtensionLoader(RouterFactory.class).getActivateExtension(url, ROUTER_KEY);

        List<Router> routers = extensionFactories.stream()
                .map(factory -> factory.getRouter(url))
                .sorted(Router::compareTo)
                .collect(Collectors.toList());

        List<StateRouter<T>> stateRouters =
                moduleModel.getExtensionLoader(StateRouterFactory.class).getActivateExtension(url, ROUTER_KEY).stream()
                        .map(factory -> factory.getRouter(interfaceClass, url))
                        .collect(Collectors.toList());

        boolean shouldFailFast = Boolean.parseBoolean(
                ConfigurationUtils.getProperty(moduleModel, Constants.SHOULD_FAIL_FAST_KEY, "true"));

        RouterSnapshotSwitcher routerSnapshotSwitcher =
                ScopeModelUtil.getFrameworkModel(moduleModel).getBeanFactory().getBean(RouterSnapshotSwitcher.class);

        return new SingleRouterChain<>(routers, stateRouters, shouldFailFast, routerSnapshotSwitcher);
    }

    /**
     * 使用{@code chains} 创建 {@code RouterChain}。
     */
    public RouterChain(SingleRouterChain<T>[] chains) {
        if (chains.length != 2) {
            throw new IllegalArgumentException("chains' size should be 2.");
        }
        this.mainChain = chains[0];
        this.backupChain = chains[1];
        this.currentChain = this.mainChain;
    }

    /** 由 {@link #getSingleChain} 查询的{@code AtomicReference<BitList<Invoker<T>>>}。 */
    private final AtomicReference<BitList<Invoker<T>>> notifyingInvokers = new AtomicReference<>();

    /** 锁。保存 {@link #getLock} 返回的值。 */
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    /**
     * 读取锁。
     *
     * @return 锁
     */
    public ReadWriteLock getLock() {
        return lock;
    }

    /**
     * 相关处理委托给 {@code availableInvokers.getOriginList}。
     *
     * @param url 本次操作使用的 URL
     * @param availableInvokers 可用状态候选调用器集合
     * @param invocation 本次调用描述
     */
    public SingleRouterChain<T> getSingleChain(URL url, BitList<Invoker<T>> availableInvokers, Invocation invocation) {
        // If current is in:
        // 1. `setInvokers` is in progress
        // 2. Most of the invocation should use backup chain => currentChain == backupChain
        // 3. Main chain has been update success => notifyingInvokers.get() != null
        //     If `availableInvokers` is created from origin invokers => use backup chain
        //     If `availableInvokers` is created from newly invokers  => use main chain
        BitList<Invoker<T>> notifying = notifyingInvokers.get();
        if (notifying != null
                && currentChain == backupChain
                && availableInvokers.getOriginList() == notifying.getOriginList()) {
            return mainChain;
        }
        return currentChain;
    }

    /**
     * 内部调用 {@link #getSingleChain}。
     *
     * @deprecated use {@link RouterChain#getSingleChain(URL, BitList, Invocation)} and {@link SingleRouterChain#route(URL, BitList, Invocation)} instead
     * @param url 本次操作使用的 URL
     * @param availableInvokers 可用状态候选调用器集合
     * @param invocation 本次调用描述
     */
    @Deprecated
    public List<Invoker<T>> route(URL url, BitList<Invoker<T>> availableInvokers, Invocation invocation) {
        return getSingleChain(url, availableInvokers, invocation).route(url, availableInvokers, invocation);
    }

    /**
     * 设置候选调用器集合。相关处理委托给 {@code lock.writeLock}。
     *
     * Notify router chain of the initial addresses from registry at the first time.
     * Notify whenever addresses in registry change.
     *
     * @param invokers 候选调用器集合
     */
    public synchronized void setInvokers(BitList<Invoker<T>> invokers, Runnable switchAction) {
        try {
            // Lock to prevent directory continue list
            lock.writeLock().lock();

            // Switch to back up chain. Will update main chain first.
            currentChain = backupChain;
        } finally {
            // Release lock to minimize the impact for each newly created invocations as much as possible.
            // Should not release lock until main chain update finished. Or this may cause long hang.
            lock.writeLock().unlock();
        }

        // Refresh main chain.
        // No one can request to use main chain. `currentChain` is backup chain. `route` method cannot access main
        // chain.
        try {
            // Lock main chain to wait all invocation end
            // To wait until no one is using main chain.
            mainChain.getLock().writeLock().lock();

            // refresh
            mainChain.setInvokers(invokers);
        } catch (Throwable t) {
            logger.error(LoggerCodeConstants.INTERNAL_ERROR, "", "", "Error occurred when refreshing router chain.", t);
            throw t;
        } finally {
            // Unlock main chain
            mainChain.getLock().writeLock().unlock();
        }

        // Set the reference of newly invokers to temp variable.
        // Reason: The next step will switch the invokers reference in directory, so we should check the
        // `availableInvokers`
        //         argument when `route`. If the current invocation use newly invokers, we should use main chain to
        // route, and
        //         this can prevent use newly invokers to route backup chain, which can only route origin invokers now.
        notifyingInvokers.set(invokers);

        // Switch the invokers reference in directory.
        // Cannot switch before update main chain or after backup chain update success. Or that will cause state
        // inconsistent.
        switchAction.run();

        try {
            // Lock to prevent directory continue list
            // The invokers reference in directory now should be the newly one and should always use the newly one once
            // lock released.
            lock.writeLock().lock();

            // Switch to main chain. Will update backup chain later.
            currentChain = mainChain;

            // Clean up temp variable.
            // `availableInvokers` check is useless now, because `route` method will no longer receive any
            // `availableInvokers` related
            // with the origin invokers. The getter of invokers reference in directory is locked now, and will return
            // newly invokers
            // once lock released.
            notifyingInvokers.set(null);
        } finally {
            // Release lock to minimize the impact for each newly created invocations as much as possible.
            // Will use newly invokers and main chain now.
            lock.writeLock().unlock();
        }

        // Refresh main chain.
        // No one can request to use main chain. `currentChain` is main chain. `route` method cannot access backup
        // chain.
        try {
            // Lock main chain to wait all invocation end
            backupChain.getLock().writeLock().lock();

            // refresh
            backupChain.setInvokers(invokers);
        } catch (Throwable t) {
            logger.error(LoggerCodeConstants.INTERNAL_ERROR, "", "", "Error occurred when refreshing router chain.", t);
            throw t;
        } finally {
            // Unlock backup chain
            backupChain.getLock().writeLock().unlock();
        }
    }

    /**
     * 执行期间释放 {@code backupChain}。
     */
    public synchronized void destroy() {
        // 1. destroy another
        backupChain.destroy();

        // 2. switch
        lock.writeLock().lock();
        currentChain = backupChain;
        lock.writeLock().unlock();

        // 4. destroy
        mainChain.destroy();
    }

    /**
     * 添加路由器集合。相关处理委托给 {@code mainChain.addRouters}。
     *
     * @param routers 路由器集合
     */
    public void addRouters(List<Router> routers) {
        mainChain.addRouters(routers);
        backupChain.addRouters(routers);
    }

    /**
     * 读取当前链。
     *
     * @return 当前链
     */
    public SingleRouterChain<T> getCurrentChain() {
        return currentChain;
    }

    /**
     * 读取路由器集合。结果取自 {@code currentChain.getRouters()}。
     *
     * @return 路由器集合
     */
    public List<Router> getRouters() {
        return currentChain.getRouters();
    }

    /**
     * 结果取自 {@code currentChain.getHeadStateRouter()}。
     */
    public StateRouter<T> getHeadStateRouter() {
        return currentChain.getHeadStateRouter();
    }

    /**
     * 读取状态路由器集合。结果取自 {@code currentChain.getStateRouters()}。
     *
     * @return 状态路由器集合
     */
    @Deprecated
    public List<StateRouter<T>> getStateRouters() {
        return currentChain.getStateRouters();
    }
}
