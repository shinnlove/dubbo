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
package org.apache.dubbo.registry.client.migration;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.status.reporter.FrameworkStatusReportService;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.registry.Registry;
import org.apache.dubbo.registry.client.migration.model.MigrationRule;
import org.apache.dubbo.registry.client.migration.model.MigrationStep;
import org.apache.dubbo.registry.integration.DynamicDirectory;
import org.apache.dubbo.registry.integration.RegistryProtocol;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.cluster.Cluster;
import org.apache.dubbo.rpc.cluster.ClusterInvoker;
import org.apache.dubbo.rpc.cluster.Directory;
import org.apache.dubbo.rpc.diagnostics.RpcDiagnostics;
import org.apache.dubbo.rpc.model.ConsumerModel;
import org.apache.dubbo.rpc.model.ScopeModelUtil;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.REGISTRY_FAILED_NOTIFY_EVENT;
import static org.apache.dubbo.registry.client.migration.model.MigrationStep.APPLICATION_FIRST;
import static org.apache.dubbo.rpc.cluster.Constants.REFER_KEY;

/**
 * 在接口级和应用级两条服务发现路径之间按迁移规则选择集群调用器。每条路径各有自己的目录和地址通知时机。
 */
public class MigrationInvoker<T> implements MigrationClusterInvoker<T> {
    /** 记录 MigrationInvoker 的运行日志。 */
    private final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(MigrationInvoker.class);

    /** URL。保存 {@link #getRegistryUrl} 返回的值。 */
    private URL url;

    /** 消费者URL。保存 {@link #getUrl} 返回的值。 */
    private final URL consumerUrl;

    /** 集群。保存 {@link #getCluster} 返回的值。 */
    private final Cluster cluster;

    /** 注册中心。 */
    private final Registry registry;

    /** 类型。保存 {@link #getInterface} 返回的值。 */
    private final Class<T> type;

    /** 注册中心协议。 */
    private final RegistryProtocol registryProtocol;

    /** 由 {@link #setMigrationRuleListener} 更新的状态。 */
    private MigrationRuleListener migrationRuleListener;

    /** 消费者模型。 */
    private final ConsumerModel consumerModel;

    private final FrameworkStatusReportService reportService;

    /** 调用器。由 {@link #setInvoker} 更新，{@link #getInvoker} 读取。 */
    private volatile ClusterInvoker<T> invoker;

    /** 服务发现调用器。由 {@link #setServiceDiscoveryInvoker} 更新，{@link #getServiceDiscoveryInvoker} 读取。 */
    private volatile ClusterInvoker<T> serviceDiscoveryInvoker;

    /** 当前可用状态调用器。由 {@link #setCurrentAvailableInvoker} 更新，{@link #getCurrentAvailableInvoker} 读取。 */
    private volatile ClusterInvoker<T> currentAvailableInvoker;

    /** 由 {@link #setMigrationStep} 更新，{@link #getMigrationStep} 读取。 */
    private volatile MigrationStep step;

    /** 规则。由 {@link #setMigrationRule} 更新，{@link #getMigrationRule} 读取。 */
    private volatile MigrationRule rule;

    /** 由 {@link #setMigrationRule} 更新的状态。 */
    private volatile int promotion = 100;

    /**
     * 沿用本类的构造流程，以 {@code null, null, registryProtocol, cluster, registry, type, url, consumerUrl} 作为委托参数。
     *
     * @param registryProtocol 注册中心协议
     * @param cluster 集群
     * @param registry 注册中心
     * @param type 类型
     * @param url 本次操作使用的 URL
     * @param consumerUrl 消费者URL
     */
    public MigrationInvoker(
            RegistryProtocol registryProtocol,
            Cluster cluster,
            Registry registry,
            Class<T> type,
            URL url,
            URL consumerUrl) {
        this(null, null, registryProtocol, cluster, registry, type, url, consumerUrl);
    }

    /**
     * 构造时保存调用器、服务发现调用器、注册中心协议。
     *
     * @param invoker 调用器
     * @param serviceDiscoveryInvoker 服务发现调用器
     * @param registryProtocol 注册中心协议
     * @param cluster 集群
     * @param registry 注册中心
     * @param type 类型
     * @param url 本次操作使用的 URL
     * @param consumerUrl 消费者URL
     */
    @SuppressWarnings("unchecked")
    public MigrationInvoker(
            ClusterInvoker<T> invoker,
            ClusterInvoker<T> serviceDiscoveryInvoker,
            RegistryProtocol registryProtocol,
            Cluster cluster,
            Registry registry,
            Class<T> type,
            URL url,
            URL consumerUrl) {
        this.invoker = invoker;
        this.serviceDiscoveryInvoker = serviceDiscoveryInvoker;
        this.registryProtocol = registryProtocol;
        this.cluster = cluster;
        this.registry = registry;
        this.type = type;
        this.url = url;
        this.consumerUrl = consumerUrl;
        this.consumerModel = (ConsumerModel) consumerUrl.getServiceModel();
        this.reportService =
                consumerUrl.getOrDefaultApplicationModel().getBeanFactory().getBean(FrameworkStatusReportService.class);

        if (consumerModel != null) {
            Object object =
                    consumerModel.getServiceMetadata().getAttribute(CommonConstants.CURRENT_CLUSTER_INVOKER_KEY);
            Map<Registry, MigrationInvoker<?>> invokerMap;
            if (object instanceof Map) {
                invokerMap = (Map<Registry, MigrationInvoker<?>>) object;
            } else {
                invokerMap = new ConcurrentHashMap<>();
            }
            invokerMap.put(registry, this);
            consumerModel.getServiceMetadata().addAttribute(CommonConstants.CURRENT_CLUSTER_INVOKER_KEY, invokerMap);
        }
    }

    /**
     * 读取调用器。
     *
     * @return 用于执行目标调用的 Invoker
     */
    public ClusterInvoker<T> getInvoker() {
        return invoker;
    }

    /**
     * 设置调用器。
     *
     * @param invoker 调用器
     */
    public void setInvoker(ClusterInvoker<T> invoker) {
        this.invoker = invoker;
    }

    /**
     * 读取服务发现调用器。
     *
     * @return 服务发现调用器
     */
    public ClusterInvoker<T> getServiceDiscoveryInvoker() {
        return serviceDiscoveryInvoker;
    }

    /**
     * 设置服务发现调用器。
     *
     * @param serviceDiscoveryInvoker 服务发现调用器
     */
    public void setServiceDiscoveryInvoker(ClusterInvoker<T> serviceDiscoveryInvoker) {
        this.serviceDiscoveryInvoker = serviceDiscoveryInvoker;
    }

    /**
     * 读取当前可用状态调用器。
     *
     * @return 当前可用状态调用器
     */
    public ClusterInvoker<T> getCurrentAvailableInvoker() {
        return currentAvailableInvoker;
    }

    /**
     * 读取类型。
     *
     * @return 接口
     * @see org.apache.dubbo.rpc.Invoker#getInterface
     */
    @Override
    public Class<T> getInterface() {
        return type;
    }

    /**
     * 内部调用 {@link #doReSubscribe}。
     *
     * @see org.apache.dubbo.registry.client.migration.MigrationClusterInvoker#reRefer
     */
    @Override
    public void reRefer(URL newSubscribeUrl) {
        // update url to prepare for migration refresh
        this.url = url.addParameter(REFER_KEY, StringUtils.toQueryString(newSubscribeUrl.getParameters()));

        // re-subscribe immediately
        if (invoker != null && !invoker.isDestroyed()) {
            doReSubscribe(invoker, newSubscribeUrl);
        }
        if (serviceDiscoveryInvoker != null && !serviceDiscoveryInvoker.isDestroyed()) {
            doReSubscribe(serviceDiscoveryInvoker, newSubscribeUrl);
        }
    }

    /**
     * 相关处理委托给 {@code registry.unregister}。
     *
     * @param invoker 调用器
     */
    private void doReSubscribe(ClusterInvoker<T> invoker, URL newSubscribeUrl) {
        DynamicDirectory<T> directory = (DynamicDirectory<T>) invoker.getDirectory();
        URL oldSubscribeUrl = directory.getRegisteredConsumerUrl();
        Registry registry = directory.getRegistry();
        registry.unregister(directory.getRegisteredConsumerUrl());
        directory.unSubscribe(RegistryProtocol.toSubscribeUrl(oldSubscribeUrl));
        if (directory.isShouldRegister()) {
            registry.register(directory.getRegisteredConsumerUrl());
            directory.setRegisteredConsumerUrl(newSubscribeUrl);
        }
        directory.buildRouterChain(newSubscribeUrl);
        directory.subscribe(RegistryProtocol.toSubscribeUrl(newSubscribeUrl));
    }

    /**
     * 其中刷新接口调用器的步骤交给 {@link #refreshInterfaceInvoker}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.registry.client.migration.MigrationClusterInvoker#migrateToForceInterfaceInvoker
     */
    @Override
    public boolean migrateToForceInterfaceInvoker(MigrationRule newRule) {
        CountDownLatch latch = new CountDownLatch(1);
        refreshInterfaceInvoker(latch);

        if (serviceDiscoveryInvoker == null) {
            // serviceDiscoveryInvoker is absent, ignore threshold check
            this.currentAvailableInvoker = invoker;
            return true;
        }

        // wait and compare threshold
        waitAddressNotify(newRule, latch);

        if (newRule.getForce(consumerUrl)) {
            // force migrate, ignore threshold check
            this.currentAvailableInvoker = invoker;
            this.destroyServiceDiscoveryInvoker();
            return true;
        }

        Set<MigrationAddressComparator> detectors = ScopeModelUtil.getApplicationModel(
                        consumerUrl == null ? null : consumerUrl.getScopeModel())
                .getExtensionLoader(MigrationAddressComparator.class)
                .getSupportedExtensionInstances();
        if (CollectionUtils.isNotEmpty(detectors)) {
            if (detectors.stream()
                    .allMatch(comparator -> comparator.shouldMigrate(invoker, serviceDiscoveryInvoker, newRule))) {
                this.currentAvailableInvoker = invoker;
                this.destroyServiceDiscoveryInvoker();
                return true;
            }
        }

        // compare failed, will not change state
        if (step == MigrationStep.FORCE_APPLICATION) {
            destroyInterfaceInvoker();
        }
        return false;
    }

    /**
     * 其中刷新服务发现调用器的步骤交给 {@link #refreshServiceDiscoveryInvoker}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.registry.client.migration.MigrationClusterInvoker#migrateToForceApplicationInvoker
     */
    @Override
    public boolean migrateToForceApplicationInvoker(MigrationRule newRule) {
        CountDownLatch latch = new CountDownLatch(1);
        refreshServiceDiscoveryInvoker(latch);

        if (invoker == null) {
            // invoker is absent, ignore threshold check
            this.currentAvailableInvoker = serviceDiscoveryInvoker;
            return true;
        }

        // wait and compare threshold
        waitAddressNotify(newRule, latch);

        if (newRule.getForce(consumerUrl)) {
            // force migrate, ignore threshold check
            this.currentAvailableInvoker = serviceDiscoveryInvoker;
            this.destroyInterfaceInvoker();
            return true;
        }

        Set<MigrationAddressComparator> detectors = ScopeModelUtil.getApplicationModel(
                        consumerUrl == null ? null : consumerUrl.getScopeModel())
                .getExtensionLoader(MigrationAddressComparator.class)
                .getSupportedExtensionInstances();
        if (CollectionUtils.isNotEmpty(detectors)) {
            if (detectors.stream()
                    .allMatch(comparator -> comparator.shouldMigrate(serviceDiscoveryInvoker, invoker, newRule))) {
                this.currentAvailableInvoker = serviceDiscoveryInvoker;
                this.destroyInterfaceInvoker();
                return true;
            }
        }

        // compare failed, will not change state
        if (step == MigrationStep.FORCE_INTERFACE) {
            destroyServiceDiscoveryInvoker();
        }
        return false;
    }

    /**
     * 其中刷新接口调用器的步骤交给 {@link #refreshInterfaceInvoker}。
     *
     * @see org.apache.dubbo.registry.client.migration.MigrationClusterInvoker#migrateToApplicationFirstInvoker
     */
    @Override
    public void migrateToApplicationFirstInvoker(MigrationRule newRule) {
        CountDownLatch latch = new CountDownLatch(0);
        refreshInterfaceInvoker(latch);
        refreshServiceDiscoveryInvoker(latch);

        // directly calculate preferred invoker, will not wait until address notify
        // calculation will re-occurred when address notify later
        calcPreferredInvoker(newRule);
    }

    /**
     * 相关处理委托给 {@code newRule.getDelay}。
     */
    @SuppressWarnings("all")
    private void waitAddressNotify(MigrationRule newRule, CountDownLatch latch) {
        // wait and compare threshold
        int delay = newRule.getDelay(consumerUrl);
        if (delay > 0) {
            try {
                Thread.sleep(delay * 1000L);
            } catch (InterruptedException e) {
                logger.error(REGISTRY_FAILED_NOTIFY_EVENT, "", "", "Interrupted when waiting for address notify!" + e);
            }
        } else {
            // do not wait address notify by default
            delay = 0;
        }
        try {
            latch.await(delay, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            logger.error(REGISTRY_FAILED_NOTIFY_EVENT, "", "", "Interrupted when waiting for address notify!" + e);
        }
    }

    /**
     * 内部调用 {@link #invokeSelected}。
     *
     * @param invocation 本次调用描述
     * @return 此次调用的 Dubbo 结果
     * @throws RpcException RPC 调用、引用或导出失败时抛出，具体阶段见错误码及原因
     * @see org.apache.dubbo.rpc.Invoker#invoke
     */
    @Override
    public Result invoke(Invocation invocation) throws RpcException {
        if (currentAvailableInvoker != null) {
            if (step == APPLICATION_FIRST) {
                // call ratio calculation based on random value
                if (promotion < 100 && ThreadLocalRandom.current().nextDouble(100) > promotion) {
                    // fall back to interface mode
                    return invokeSelected(invoker, invocation, "PROMOTION_INTERFACE");
                }
                // check if invoker available for each time
                return invokeSelected(decideInvoker(), invocation, "AVAILABILITY_CHECK");
            }
            return invokeSelected(currentAvailableInvoker, invocation, "RULE_SELECTION");
        }

        switch (step) {
            case APPLICATION_FIRST:
                currentAvailableInvoker = decideInvoker();
                break;
            case FORCE_APPLICATION:
                currentAvailableInvoker = serviceDiscoveryInvoker;
                break;
            case FORCE_INTERFACE:
            default:
                currentAvailableInvoker = invoker;
        }

        return invokeSelected(currentAvailableInvoker, invocation, "RULE_SELECTION");
    }

    /**
     * 通过 {@code selected} 委托执行调用。
     *
     * @param invocation 本次调用描述
     * @return 此次调用的 Dubbo 结果
     */
    private Result invokeSelected(ClusterInvoker<T> selected, Invocation invocation, String reason) {
        RpcDiagnostics.Call owner = RpcDiagnostics.start(getUrl(), invocation, "consumer");
        RpcDiagnostics.stage(
                invocation,
                "migration.choose",
                "success",
                reason,
                RpcDiagnostics.fields(
                        "migrationStep",
                        step,
                        "promotion",
                        promotion,
                        "discoveryMode",
                        selected == serviceDiscoveryInvoker ? "application" : "interface"));
        try {
            Result result = selected.invoke(invocation);
            if (owner != null) {
                RpcDiagnostics.whenComplete(
                        result,
                        (response, error) -> owner.complete(
                                error != null ? error : response == null ? null : response.getException()));
            }
            return result;
        } catch (RuntimeException | Error error) {
            if (owner != null) {
                owner.complete(error);
            }
            throw error;
        }
    }

    /**
     * 其中检查调用器可用状态的步骤交给 {@link #checkInvokerAvailable}。
     */
    private ClusterInvoker<T> decideInvoker() {
        if (currentAvailableInvoker == serviceDiscoveryInvoker) {
            if (checkInvokerAvailable(serviceDiscoveryInvoker)) {
                return serviceDiscoveryInvoker;
            }
            return invoker;
        } else {
            return currentAvailableInvoker;
        }
    }

    /**
     * 判断可用状态条件是否成立。相关处理委托给 {@code currentAvailableInvoker.isAvailable}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.common.Node#isAvailable
     */
    @Override
    public boolean isAvailable() {
        return currentAvailableInvoker != null
                ? currentAvailableInvoker.isAvailable()
                : (invoker != null && invoker.isAvailable())
                        || (serviceDiscoveryInvoker != null && serviceDiscoveryInvoker.isAvailable());
    }

    /**
     * 相关处理委托给 {@code migrationRuleListener.removeMigrationInvoker}。
     *
     * @see org.apache.dubbo.common.Node#destroy
     */
    @SuppressWarnings("unchecked")
    @Override
    public void destroy() {
        if (migrationRuleListener != null) {
            migrationRuleListener.removeMigrationInvoker(this);
        }
        if (invoker != null) {
            invoker.destroy();
        }
        if (serviceDiscoveryInvoker != null) {
            serviceDiscoveryInvoker.destroy();
        }
        if (consumerModel != null) {
            Object object =
                    consumerModel.getServiceMetadata().getAttribute(CommonConstants.CURRENT_CLUSTER_INVOKER_KEY);
            Map<Registry, MigrationInvoker<?>> invokerMap;
            if (object instanceof Map) {
                invokerMap = (Map<Registry, MigrationInvoker<?>>) object;
                invokerMap.remove(registry);
                if (invokerMap.isEmpty()) {
                    consumerModel
                            .getServiceMetadata()
                            .getAttributeMap()
                            .remove(CommonConstants.CURRENT_CLUSTER_INVOKER_KEY);
                }
            }
        }
    }

    /**
     * 读取URL。当前可用状态调用器有值时返回 {@code currentAvailableInvoker.getUrl()}。
     *
     * @return URL
     * @see org.apache.dubbo.common.Node#getUrl
     */
    @Override
    public URL getUrl() {
        if (currentAvailableInvoker != null) {
            return currentAvailableInvoker.getUrl();
        } else if (invoker != null) {
            return invoker.getUrl();
        } else if (serviceDiscoveryInvoker != null) {
            return serviceDiscoveryInvoker.getUrl();
        }

        return consumerUrl;
    }

    /**
     * 读取注册中心URL。当前可用状态调用器有值时返回 {@code currentAvailableInvoker.getRegistryUrl()}。
     *
     * @return 注册中心URL
     * @see org.apache.dubbo.rpc.cluster.ClusterInvoker#getRegistryUrl
     */
    @Override
    public URL getRegistryUrl() {
        if (currentAvailableInvoker != null) {
            return currentAvailableInvoker.getRegistryUrl();
        } else if (invoker != null) {
            return invoker.getRegistryUrl();
        } else if (serviceDiscoveryInvoker != null) {
            return serviceDiscoveryInvoker.getRegistryUrl();
        }
        return url;
    }

    /**
     * 读取调用目录。当前可用状态调用器有值时返回 {@code currentAvailableInvoker.getDirectory()}。
     *
     * @return 调用目录
     * @see org.apache.dubbo.rpc.cluster.ClusterInvoker#getDirectory
     */
    @Override
    public Directory<T> getDirectory() {
        if (currentAvailableInvoker != null) {
            return currentAvailableInvoker.getDirectory();
        } else if (invoker != null) {
            return invoker.getDirectory();
        } else if (serviceDiscoveryInvoker != null) {
            return serviceDiscoveryInvoker.getDirectory();
        }
        return null;
    }

    /**
     * 判断销毁条件是否成立。相关处理委托给 {@code currentAvailableInvoker.isDestroyed}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.rpc.cluster.ClusterInvoker#isDestroyed
     */
    @Override
    public boolean isDestroyed() {
        return currentAvailableInvoker != null
                ? currentAvailableInvoker.isDestroyed()
                : (invoker == null || invoker.isDestroyed())
                        && (serviceDiscoveryInvoker == null || serviceDiscoveryInvoker.isDestroyed());
    }

    /**
     * 判断服务发现组件条件是否成立。该实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.registry.client.migration.MigrationClusterInvoker#isServiceDiscovery
     */
    @Override
    public boolean isServiceDiscovery() {
        return false;
    }

    /**
     * 返回字段 {@code step}。
     *
     * @see org.apache.dubbo.registry.client.migration.MigrationClusterInvoker#getMigrationStep
     */
    @Override
    public MigrationStep getMigrationStep() {
        return step;
    }

    /**
     * 将 {@code step} 保存到字段 {@code step}。
     *
     * @see org.apache.dubbo.registry.client.migration.MigrationClusterInvoker#setMigrationStep
     */
    @Override
    public void setMigrationStep(MigrationStep step) {
        this.step = step;
    }

    /**
     * 读取规则。
     *
     * @see org.apache.dubbo.registry.client.migration.MigrationClusterInvoker#getMigrationRule
     */
    @Override
    public MigrationRule getMigrationRule() {
        return rule;
    }

    /**
     * 相关处理委托给 {@code rule.getProportion}。
     *
     * @param rule 规则
     * @see org.apache.dubbo.registry.client.migration.MigrationClusterInvoker#setMigrationRule
     */
    @Override
    public void setMigrationRule(MigrationRule rule) {
        this.rule = rule;
        promotion = rule.getProportion(consumerUrl);
    }

    /**
     * 销毁服务发现调用器。执行期间释放 {@code serviceDiscoveryInvoker}。
     */
    protected void destroyServiceDiscoveryInvoker() {
        if (this.invoker != null) {
            this.currentAvailableInvoker = this.invoker;
        }
        if (serviceDiscoveryInvoker != null && !serviceDiscoveryInvoker.isDestroyed()) {
            if (logger.isInfoEnabled()) {
                logger.info(
                        "Destroying instance address invokers, will not listen for address changes until re-subscribed, "
                                + type.getName());
            }
            serviceDiscoveryInvoker.destroy();
            serviceDiscoveryInvoker = null;
        }
    }

    /**
     * 刷新服务发现调用器。其中清除监听器的步骤交给 {@link #clearListener}。
     */
    protected void refreshServiceDiscoveryInvoker(CountDownLatch latch) {
        clearListener(serviceDiscoveryInvoker);
        if (needRefresh(serviceDiscoveryInvoker)) {
            if (logger.isDebugEnabled()) {
                logger.debug("Re-subscribing instance addresses, current interface " + type.getName());
            }

            if (serviceDiscoveryInvoker != null) {
                serviceDiscoveryInvoker.destroy();
            }
            serviceDiscoveryInvoker = registryProtocol.getServiceDiscoveryInvoker(cluster, registry, type, url);
        }
        setListener(serviceDiscoveryInvoker, () -> {
            latch.countDown();
            if (reportService.hasReporter()) {
                reportService.reportConsumptionStatus(reportService.createConsumptionReport(
                        consumerUrl.getServiceInterface(), consumerUrl.getVersion(), consumerUrl.getGroup(), "app"));
            }
            if (step == APPLICATION_FIRST) {
                calcPreferredInvoker(rule);
            }
        });
    }

    /**
     * 刷新接口调用器。其中清除监听器的步骤交给 {@link #clearListener}。
     */
    protected void refreshInterfaceInvoker(CountDownLatch latch) {
        clearListener(invoker);
        if (needRefresh(invoker)) {
            if (logger.isDebugEnabled()) {
                logger.debug("Re-subscribing interface addresses for interface " + type.getName());
            }

            if (invoker != null) {
                invoker.destroy();
            }
            invoker = registryProtocol.getInvoker(cluster, registry, type, url);
        }
        setListener(invoker, () -> {
            latch.countDown();
            if (reportService.hasReporter()) {
                reportService.reportConsumptionStatus(reportService.createConsumptionReport(
                        consumerUrl.getServiceInterface(),
                        consumerUrl.getVersion(),
                        consumerUrl.getGroup(),
                        "interface"));
            }
            if (step == APPLICATION_FIRST) {
                calcPreferredInvoker(rule);
            }
        });
    }

    /**
     * {@code serviceDiscoveryInvoker == null || invoker == null} 成立时直接结束处理。
     * 相关处理委托给 {@code ScopeModelUtil.getApplicationModel}。
     */
    private synchronized void calcPreferredInvoker(MigrationRule migrationRule) {
        if (serviceDiscoveryInvoker == null || invoker == null) {
            return;
        }
        Set<MigrationAddressComparator> detectors = ScopeModelUtil.getApplicationModel(
                        consumerUrl == null ? null : consumerUrl.getScopeModel())
                .getExtensionLoader(MigrationAddressComparator.class)
                .getSupportedExtensionInstances();
        if (CollectionUtils.isNotEmpty(detectors)) {
            // pick preferred invoker
            // the real invoker choice in invocation will be affected by promotion
            if (detectors.stream()
                    .allMatch(
                            comparator -> comparator.shouldMigrate(serviceDiscoveryInvoker, invoker, migrationRule))) {
                this.currentAvailableInvoker = serviceDiscoveryInvoker;
            } else {
                this.currentAvailableInvoker = invoker;
            }
        }
    }

    /**
     * 销毁接口调用器。执行期间释放 {@code invoker}。
     */
    protected void destroyInterfaceInvoker() {
        if (this.serviceDiscoveryInvoker != null) {
            this.currentAvailableInvoker = this.serviceDiscoveryInvoker;
        }
        if (invoker != null && !invoker.isDestroyed()) {
            if (logger.isInfoEnabled()) {
                logger.info(
                        "Destroying interface address invokers, will not listen for address changes until re-subscribed, "
                                + type.getName());
            }
            invoker.destroy();
            invoker = null;
        }
    }

    /**
     * 清除监听器。调用器为空时直接结束处理。
     *
     * @param invoker 调用器
     */
    private void clearListener(ClusterInvoker<T> invoker) {
        if (invoker == null) {
            return;
        }
        DynamicDirectory<T> directory = (DynamicDirectory<T>) invoker.getDirectory();
        directory.setInvokersChangedListener(null);
    }

    /**
     * 设置监听器。调用器为空时直接结束处理。
     *
     * @param invoker 调用器
     * @param listener 监听器
     */
    private void setListener(ClusterInvoker<T> invoker, InvokersChangedListener listener) {
        if (invoker == null) {
            return;
        }
        DynamicDirectory<T> directory = (DynamicDirectory<T>) invoker.getDirectory();
        directory.setInvokersChangedListener(listener);
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code invoker == null || invoker.isDestroyed() || !invoker.hasProxyInvokers()}。
     *
     * @param invoker 调用器
     * @return 条件是否成立
     */
    private boolean needRefresh(ClusterInvoker<T> invoker) {
        return invoker == null || invoker.isDestroyed() || !invoker.hasProxyInvokers();
    }

    /**
     * 检查调用器可用状态。
     * 判定条件为 {@code invoker != null && !invoker.isDestroyed() && invoker.isAvailable()}。
     *
     * @param invoker 调用器
     * @return 条件是否成立
     */
    public boolean checkInvokerAvailable(ClusterInvoker<T> invoker) {
        return invoker != null && !invoker.isDestroyed() && invoker.isAvailable();
    }

    /**
     * 设置当前可用状态调用器。
     *
     * @param currentAvailableInvoker 当前可用状态调用器
     */
    protected void setCurrentAvailableInvoker(ClusterInvoker<T> currentAvailableInvoker) {
        this.currentAvailableInvoker = currentAvailableInvoker;
    }

    /**
     * 将 {@code migrationRuleListener} 保存到字段 {@code migrationRuleListener}。
     */
    protected void setMigrationRuleListener(MigrationRuleListener migrationRuleListener) {
        this.migrationRuleListener = migrationRuleListener;
    }

    /**
     * 读取集群。
     *
     * @return 集群
     */
    public Cluster getCluster() {
        return cluster;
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
     * 转换为字符串。内部调用 {@link #decideInvoker}。
     */
    @Override
    public String toString() {
        return "MigrationInvoker{" + "serviceKey="
                + consumerUrl.getServiceKey() + ", invoker="
                + decideInvoker() + ", step="
                + step + '}';
    }
}
