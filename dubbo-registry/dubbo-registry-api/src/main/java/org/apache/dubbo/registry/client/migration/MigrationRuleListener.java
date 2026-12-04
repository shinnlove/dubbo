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
import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.common.config.configcenter.ConfigChangedEvent;
import org.apache.dubbo.common.config.configcenter.ConfigurationListener;
import org.apache.dubbo.common.config.configcenter.DynamicConfiguration;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.threadpool.manager.FrameworkExecutorRepository;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.common.utils.NamedThreadFactory;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.registry.client.migration.model.MigrationRule;
import org.apache.dubbo.registry.integration.RegistryProtocol;
import org.apache.dubbo.registry.integration.RegistryProtocolListener;
import org.apache.dubbo.rpc.Exporter;
import org.apache.dubbo.rpc.cluster.ClusterInvoker;
import org.apache.dubbo.rpc.model.ModuleModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_PROPERTY_TYPE_MISMATCH;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_THREAD_INTERRUPTED_EXCEPTION;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.INTERNAL_ERROR;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.REGISTRY_EMPTY_ADDRESS;
import static org.apache.dubbo.common.constants.RegistryConstants.INIT;

/**
 * 在 Dubbo SPI 配置中以 {@code migration} 登记到 {@link org.apache.dubbo.registry.integration.RegistryProtocolListener}。
 * 所在模块负责服务发现模式迁移。
 *
 * Listens to {@MigrationRule} from Config Center.
 * <p>
 * - Migration rule is of consumer application scope.
 * - Listener is shared among all invokers (interfaces), it keeps the relation between interface and handler.
 * <p>
 * There are two execution points:
 * - Refer, invoker behaviour is determined with default rule.
 * - Rule change, invoker behaviour is changed according to the newly received rule.
 */
@Activate
public class MigrationRuleListener implements RegistryProtocolListener, ConfigurationListener {
    /** 记录 MigrationRuleListener 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(MigrationRuleListener.class);

    /** 字符串常量，取值为 {@code "DUBBO_SERVICEDISCOVERY_MIGRATION"}。 */
    private static final String DUBBO_SERVICEDISCOVERY_MIGRATION = "DUBBO_SERVICEDISCOVERY_MIGRATION";

    /** 参数键，取值为 {@code "dubbo.application.migration.delay"}。 */
    private static final String MIGRATION_DELAY_KEY = "dubbo.application.migration.delay";

    private static final int MIGRATION_DEFAULT_DELAY_TIME = 60000;

    /** 规则键。 */
    private String ruleKey;

    /** {@code handlers}的索引，映射类型为 {@code ConcurrentMap<MigrationInvoker<?>, MigrationRuleHandler<?>>}。 */
    protected final ConcurrentMap<MigrationInvoker<?>, MigrationRuleHandler<?>> handlers = new ConcurrentHashMap<>();

    /** 规则队列。 */
    protected final LinkedBlockingQueue<String> ruleQueue = new LinkedBlockingQueue<>();

    /** 由 {@link #process} 原子更新的{@code AtomicBoolean}。 */
    private final AtomicBoolean executorSubmit = new AtomicBoolean(false);

    /** 在 {@link #process} 中通过 {@code submit} 访问的 {@code ExecutorService}。 */
    private final ExecutorService ruleManageExecutor =
            Executors.newFixedThreadPool(1, new NamedThreadFactory("Dubbo-Migration-Listener"));

    /** 由 {@link #onDestroy} 取消任务的定时调度异步结果。 */
    protected ScheduledFuture<?> localRuleMigrationFuture;

    /** 由 {@link #onDestroy} 取消任务的异步结果。 */
    protected Future<?> ruleMigrationFuture;

    /** 配置。 */
    private DynamicConfiguration configuration;

    /** 原始内容规则。由 {@link #setRawRule} 更新的状态。 */
    private volatile String rawRule;

    /** 规则。由 {@link #setRawRule} 更新，{@link #getRule} 读取。 */
    private volatile MigrationRule rule;

    /** 模块作用域模型。 */
    private final ModuleModel moduleModel;

    /**
     * 构造时保存模块作用域模型。
     *
     * @param moduleModel 模块作用域模型
     */
    public MigrationRuleListener(ModuleModel moduleModel) {
        this.moduleModel = moduleModel;
        init();
    }

    /**
     * 其中设置原始内容规则的步骤交给 {@link #setRawRule}。
     */
    private void init() {
        this.ruleKey = moduleModel.getApplicationModel().getApplicationName() + ".migration";
        this.configuration =
                moduleModel.modelEnvironment().getDynamicConfiguration().orElse(null);

        if (this.configuration != null) {
            logger.info("Listening for migration rules on dataId " + ruleKey + ", group "
                    + DUBBO_SERVICEDISCOVERY_MIGRATION);
            configuration.addListener(ruleKey, DUBBO_SERVICEDISCOVERY_MIGRATION, this);

            String rawRule = configuration.getConfig(ruleKey, DUBBO_SERVICEDISCOVERY_MIGRATION);
            if (StringUtils.isEmpty(rawRule)) {
                rawRule = INIT;
            }
            setRawRule(rawRule);
        } else {
            if (logger.isWarnEnabled()) {
                logger.warn(
                        REGISTRY_EMPTY_ADDRESS,
                        "",
                        "",
                        "Using default configuration rule because config center is not configured!");
            }
            setRawRule(INIT);
        }

        String localRawRule = moduleModel.modelEnvironment().getLocalMigrationRule();
        if (!StringUtils.isEmpty(localRawRule)) {
            localRuleMigrationFuture = moduleModel
                    .getApplicationModel()
                    .getFrameworkModel()
                    .getBeanFactory()
                    .getBean(FrameworkExecutorRepository.class)
                    .getSharedScheduledExecutor()
                    .schedule(
                            () -> {
                                if (this.rawRule.equals(INIT)) {
                                    this.process(new ConfigChangedEvent(null, null, localRawRule));
                                }
                            },
                            getDelay(),
                            TimeUnit.MILLISECONDS);
        }
    }

    /**
     * 读取延迟。{@code StringUtils.isEmpty(delayStr)} 成立时返回 {@code delay}。
     *
     * @return 延迟
     */
    private int getDelay() {
        int delay = MIGRATION_DEFAULT_DELAY_TIME;
        String delayStr = ConfigurationUtils.getProperty(moduleModel, MIGRATION_DELAY_KEY);
        if (StringUtils.isEmpty(delayStr)) {
            return delay;
        }

        try {
            delay = Integer.parseInt(delayStr);
        } catch (Exception e) {
            logger.warn(COMMON_PROPERTY_TYPE_MISMATCH, "", "", "Invalid migration delay param " + delayStr);
        }
        return delay;
    }

    /**
     * 通过 {@code ruleQueue} 记录键值映射。
     *
     * @param event 事件
     * @see org.apache.dubbo.common.config.configcenter.ConfigurationListener#process
     */
    @Override
    public synchronized void process(ConfigChangedEvent event) {
        String rawRule = event.getContent();
        if (StringUtils.isEmpty(rawRule)) {
            // fail back to startup status
            rawRule = INIT;
            // logger.warn(COMMON_PROPERTY_TYPE_MISMATCH, "", "", "Received empty migration rule, will ignore.");
        }
        try {
            ruleQueue.put(rawRule);
        } catch (InterruptedException e) {
            logger.error(
                    COMMON_THREAD_INTERRUPTED_EXCEPTION,
                    "",
                    "",
                    "Put rawRule to rule management queue failed. rawRule: " + rawRule,
                    e);
        }

        if (executorSubmit.compareAndSet(false, true)) {
            ruleMigrationFuture = ruleManageExecutor.submit(() -> {
                while (true) {
                    String rule = "";
                    try {
                        rule = ruleQueue.take();
                        if (StringUtils.isEmpty(rule)) {
                            Thread.sleep(1000);
                        }
                    } catch (InterruptedException e) {
                        logger.error(
                                COMMON_THREAD_INTERRUPTED_EXCEPTION, "", "", "Poll Rule from config center failed.", e);
                    }
                    if (StringUtils.isEmpty(rule)) {
                        continue;
                    }
                    if (Objects.equals(this.rawRule, rule)) {
                        logger.info("Ignore duplicated rule");
                        continue;
                    }

                    logger.info("Using the following migration rule to migrate:");
                    logger.info(rule);

                    setRawRule(rule);

                    if (CollectionUtils.isEmptyMap(handlers)) {
                        continue;
                    }

                    ExecutorService executorService = null;
                    try {
                        executorService = Executors.newFixedThreadPool(
                                Math.min(handlers.size(), 100), new NamedThreadFactory("Dubbo-Invoker-Migrate"));
                        List<Future<?>> migrationFutures = new ArrayList<>(handlers.size());
                        for (MigrationRuleHandler<?> handler : handlers.values()) {
                            Future<?> future = executorService.submit(() -> handler.doMigrate(this.rule));
                            migrationFutures.add(future);
                        }

                        for (Future<?> future : migrationFutures) {
                            try {
                                future.get();
                            } catch (InterruptedException ie) {
                                logger.warn(
                                        INTERNAL_ERROR,
                                        "unknown error in registry module",
                                        "",
                                        "Interrupted while waiting for migration async task to finish.");
                            } catch (ExecutionException ee) {
                                logger.error(
                                        INTERNAL_ERROR,
                                        "unknown error in registry module",
                                        "",
                                        "Migration async task failed.",
                                        ee.getCause());
                            }
                        }
                    } catch (Throwable t) {
                        logger.error(
                                INTERNAL_ERROR,
                                "unknown error in registry module",
                                "",
                                "Error occurred when migration.",
                                t);
                    } finally {
                        if (executorService != null) {
                            executorService.shutdown();
                        }
                    }
                }
            });
        }
    }

    /**
     * 设置原始内容规则。其中解析规则的步骤交给 {@link #parseRule}。
     *
     * @param rawRule 原始内容规则
     */
    public void setRawRule(String rawRule) {
        this.rawRule = rawRule;
        this.rule = parseRule(this.rawRule);
    }

    /**
     * 解析规则。相关处理委托给 {@code MigrationRule.getInitRule}。
     *
     * @param rawRule 原始内容规则
     */
    private MigrationRule parseRule(String rawRule) {
        MigrationRule tmpRule = rule == null ? MigrationRule.getInitRule() : rule;
        if (INIT.equals(rawRule)) {
            tmpRule = MigrationRule.getInitRule();
        } else {
            try {
                tmpRule = MigrationRule.parse(rawRule);
            } catch (Exception e) {
                logger.error(COMMON_PROPERTY_TYPE_MISMATCH, "", "", "Failed to parse migration rule...", e);
            }
        }
        return tmpRule;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param registryProtocol 注册中心协议
     * @param exporter 导出句柄
     * @see org.apache.dubbo.registry.integration.RegistryProtocolListener#onExport
     */
    @Override
    public void onExport(RegistryProtocol registryProtocol, Exporter<?> exporter) {}

    /**
     * 相关处理委托给 {@code ConcurrentHashMapUtils.computeIfAbsent}。
     *
     * @param registryProtocol 注册中心协议
     * @param invoker 调用器
     * @param consumerUrl 消费者URL
     * @param registryURL 注册中心URL
     * @see org.apache.dubbo.registry.integration.RegistryProtocolListener#onRefer
     */
    @Override
    public void onRefer(
            RegistryProtocol registryProtocol, ClusterInvoker<?> invoker, URL consumerUrl, URL registryURL) {
        MigrationRuleHandler<?> migrationRuleHandler =
                ConcurrentHashMapUtils.computeIfAbsent(handlers, (MigrationInvoker<?>) invoker, _key -> {
                    ((MigrationInvoker<?>) invoker).setMigrationRuleListener(this);
                    return new MigrationRuleHandler<>((MigrationInvoker<?>) invoker, consumerUrl);
                });

        migrationRuleHandler.doMigrate(rule);
    }

    /**
     * 相关处理委托给 {@code configuration.removeListener}。
     *
     * @see org.apache.dubbo.registry.integration.RegistryProtocolListener#onDestroy
     */
    @Override
    public void onDestroy() {
        if (configuration != null) {
            configuration.removeListener(ruleKey, DUBBO_SERVICEDISCOVERY_MIGRATION, this);
        }
        if (ruleMigrationFuture != null) {
            ruleMigrationFuture.cancel(true);
        }
        if (localRuleMigrationFuture != null) {
            localRuleMigrationFuture.cancel(true);
        }
        ruleManageExecutor.shutdown();
        ruleQueue.clear();
    }

    /**
     * 返回字段 {@code handlers}。
     */
    public Map<MigrationInvoker<?>, MigrationRuleHandler<?>> getHandlers() {
        return handlers;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code handlers.remove(migrationInvoker)}。
     */
    protected void removeMigrationInvoker(MigrationInvoker<?> migrationInvoker) {
        handlers.remove(migrationInvoker);
    }

    /**
     * 读取规则。
     *
     * @return 规则
     */
    public MigrationRule getRule() {
        return rule;
    }
}
