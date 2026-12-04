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
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.cluster.RouterChain;
import org.apache.dubbo.rpc.cluster.SingleRouterChain;
import org.apache.dubbo.rpc.cluster.router.state.BitList;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CLUSTER_FAILED_SITE_SELECTION;
import static org.apache.dubbo.common.constants.RegistryConstants.REGISTER_MODE_KEY;
import static org.apache.dubbo.common.constants.RegistryConstants.REGISTRY_KEY;

/**
 * 调用目录中的 {@code StaticDirectory}。
 * 承接 {@link org.apache.dubbo.rpc.cluster.directory.AbstractDirectory} 的约定。
 * 主要处理入口为 {@code buildRouterChain}。
 *
 * StaticDirectory
 */
public class StaticDirectory<T> extends AbstractDirectory<T> {
    /** 记录 StaticDirectory 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(StaticDirectory.class);

    /** 服务接口类型。保存 {@link #getInterface} 返回的值。 */
    private final Class<T> interfaceClass;

    /**
     * 沿用本类的构造流程，以 {@code null, invokers, null} 作为委托参数。
     *
     * @param invokers 候选调用器集合
     */
    public StaticDirectory(List<Invoker<T>> invokers) {
        this(null, invokers, null);
    }

    /**
     * 沿用本类的构造流程，以 {@code null, invokers, routerChain} 作为委托参数。
     *
     * @param invokers 候选调用器集合
     * @param routerChain 路由链
     */
    public StaticDirectory(List<Invoker<T>> invokers, RouterChain<T> routerChain) {
        this(null, invokers, routerChain);
    }

    /**
     * 沿用本类的构造流程，以 {@code url, invokers, null} 作为委托参数。
     *
     * @param url 本次操作使用的 URL
     * @param invokers 候选调用器集合
     */
    public StaticDirectory(URL url, List<Invoker<T>> invokers) {
        this(url, invokers, null);
    }

    /**
     * 使用URL、候选调用器集合、路由链 创建 {@code StaticDirectory}。
     *
     * @param url 本次操作使用的 URL
     * @param invokers 候选调用器集合
     * @param routerChain 路由链
     */
    public StaticDirectory(URL url, List<Invoker<T>> invokers, RouterChain<T> routerChain) {
        super(
                url == null && CollectionUtils.isNotEmpty(invokers)
                        ? invokers.get(0).getUrl()
                        : url,
                routerChain,
                false);
        if (CollectionUtils.isEmpty(invokers)) {
            throw new IllegalArgumentException("invokers == null");
        }
        this.setInvokers(new BitList<>(invokers));
        this.interfaceClass = invokers.get(0).getInterface();
    }

    /**
     * 读取服务接口类型。
     *
     * @see org.apache.dubbo.rpc.cluster.Directory#getInterface
     */
    @Override
    public Class<T> getInterface() {
        return interfaceClass;
    }

    /**
     * 结果取自 {@code getInvokers()}。
     *
     * @see org.apache.dubbo.rpc.cluster.Directory#getAllInvokers
     */
    @Override
    public List<Invoker<T>> getAllInvokers() {
        return getInvokers();
    }

    /**
     * 判断可用状态条件是否成立。{@code isDestroyed()} 成立时返回 {@code false}。
     *
     * @see org.apache.dubbo.common.Node#isAvailable
     */
    @Override
    public boolean isAvailable() {
        if (isDestroyed()) {
            return false;
        }
        for (Invoker<T> invoker : getValidInvokers()) {
            if (invoker.isAvailable()) {
                return true;
            } else {
                addInvalidateInvoker(invoker);
            }
        }
        return false;
    }

    /**
     * {@code isDestroyed()} 成立时直接结束处理。执行期间释放 {@code invoker}。
     *
     * @see org.apache.dubbo.rpc.cluster.directory.AbstractDirectory#destroy
     */
    @Override
    public void destroy() {
        if (isDestroyed()) {
            return;
        }
        for (Invoker<T> invoker : getInvokers()) {
            invoker.destroy();
        }
        super.destroy();
    }

    /**
     * 构造路由链。相关处理委托给 {@code routerChain.setInvokers}。
     */
    public void buildRouterChain() {
        RouterChain<T> routerChain = RouterChain.buildChain(getInterface(), getUrl());
        routerChain.setInvokers(getInvokers(), () -> {});
        this.setRouterChain(routerChain);
    }

    /**
     * 相关处理委托给 {@code this.setInvokers}。
     *
     * @param invokers 候选调用器集合
     */
    public void notify(List<Invoker<T>> invokers) {
        BitList<Invoker<T>> bitList = new BitList<>(invokers);
        if (routerChain != null) {
            refreshRouter(bitList.clone(), () -> this.setInvokers(bitList));
        } else {
            this.setInvokers(bitList);
        }
    }

    /**
     * 相关处理委托给 {@code singleRouterChain.route}。
     *
     * @param invokers 候选调用器集合
     * @param invocation 本次调用描述
     * @see org.apache.dubbo.rpc.cluster.directory.AbstractDirectory#doList
     */
    @Override
    protected List<Invoker<T>> doList(
            SingleRouterChain<T> singleRouterChain, BitList<Invoker<T>> invokers, Invocation invocation)
            throws RpcException {
        if (singleRouterChain != null) {
            try {
                List<Invoker<T>> finalInvokers = singleRouterChain.route(getConsumerUrl(), invokers, invocation);
                return finalInvokers == null ? BitList.emptyList() : finalInvokers;
            } catch (Throwable t) {
                logger.error(
                        CLUSTER_FAILED_SITE_SELECTION,
                        "Failed to execute router",
                        "",
                        "Failed to execute router: " + getUrl() + ", cause: " + t.getMessage(),
                        t);
                return BitList.emptyList();
            }
        }
        return invokers;
    }

    /**
     * 通过 {@code metas} 记录键值映射。
     *
     * @see org.apache.dubbo.rpc.cluster.directory.AbstractDirectory#getDirectoryMeta
     */
    @Override
    protected Map<String, String> getDirectoryMeta() {
        Map<String, String> metas = new HashMap<>();
        metas.put(REGISTRY_KEY, "static");
        metas.put(REGISTER_MODE_KEY, "static");
        return metas;
    }
}
