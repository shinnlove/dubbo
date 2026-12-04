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
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.status.reporter.FrameworkStatusReportService;
import org.apache.dubbo.registry.client.migration.model.MigrationRule;
import org.apache.dubbo.registry.client.migration.model.MigrationStep;

import java.util.concurrent.locks.ReentrantLock;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.INTERNAL_ERROR;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.REGISTRY_NO_PARAMETERS_URL;

/**
 * 服务发现模式迁移中的处理器。内部持有 {@code migrationInvoker}。
 */
public class MigrationRuleHandler<T> {
    /** 字符串常量，取值为 {@code "dubbo.application.migration.step"}。 */
    public static final String DUBBO_SERVICEDISCOVERY_MIGRATION = "dubbo.application.migration.step";

    /** 记录 MigrationRuleHandler 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(MigrationRuleHandler.class);

    /** 在 {@link #refreshInvoker} 中通过 {@code migrateToApplicationFirstInvoker} 访问的 {@code MigrationClusterInvoker}。 */
    private final MigrationClusterInvoker<T> migrationInvoker;

    /** 保存 {@link #getMigrationStep} 返回的值。 */
    private volatile MigrationStep currentStep;

    /** 在 {@link #refreshInvoker} 中通过 {@code equals} 访问的 {@code Float}。 */
    private volatile Float currentThreshold = 0f;

    /** 消费者URL。 */
    private final URL consumerURL;

    /** 锁。 */
    private final ReentrantLock lock = new ReentrantLock();

    /**
     * 构造时保存{@code migrationInvoker}、消费者URL。
     *
     * @param invoker 调用器
     * @param url 本次操作使用的 URL
     */
    public MigrationRuleHandler(MigrationClusterInvoker<T> invoker, URL url) {
        this.migrationInvoker = invoker;
        this.consumerURL = url;
    }

    /**
     * 其中刷新调用器的步骤交给 {@link #refreshInvoker}。
     *
     * @param rule 规则
     */
    public void doMigrate(MigrationRule rule) {
        lock.lock();
        try {
            if (migrationInvoker instanceof ServiceDiscoveryMigrationInvoker) {
                refreshInvoker(MigrationStep.FORCE_APPLICATION, 1.0f, rule);
                return;
            }

            // initial step : APPLICATION_FIRST
            MigrationStep step = MigrationStep.APPLICATION_FIRST;
            float threshold = -1f;

            try {
                step = rule.getStep(consumerURL);
                threshold = rule.getThreshold(consumerURL);
            } catch (Exception e) {
                logger.error(
                        REGISTRY_NO_PARAMETERS_URL,
                        "",
                        "",
                        "Failed to get step and threshold info from rule: " + rule,
                        e);
            }

            if (refreshInvoker(step, threshold, rule)) {
                // refresh success, update rule
                setMigrationRule(rule);
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * 刷新调用器。
     * {@code step == null || threshold == null} 成立时抛出 {@code IllegalStateException}。
     *
     * @return 条件是否成立
     */
    private boolean refreshInvoker(MigrationStep step, Float threshold, MigrationRule newRule) {
        if (step == null || threshold == null) {
            throw new IllegalStateException("Step or threshold of migration rule cannot be null");
        }
        MigrationStep originStep = currentStep;

        if ((currentStep == null || currentStep != step) || !currentThreshold.equals(threshold)) {
            boolean success = true;
            switch (step) {
                case APPLICATION_FIRST:
                    migrationInvoker.migrateToApplicationFirstInvoker(newRule);
                    break;
                case FORCE_APPLICATION:
                    success = migrationInvoker.migrateToForceApplicationInvoker(newRule);
                    break;
                case FORCE_INTERFACE:
                default:
                    success = migrationInvoker.migrateToForceInterfaceInvoker(newRule);
            }

            if (success) {
                setCurrentStepAndThreshold(step, threshold);
                logger.info(
                        "Succeed Migrated to " + step + " mode. Service Name: " + consumerURL.getDisplayServiceKey());
                report(step, originStep, "true");
            } else {
                // migrate failed, do not save new step and rule
                logger.warn(
                        INTERNAL_ERROR,
                        "unknown error in registry module",
                        "",
                        "Migrate to " + step + " mode failed. Probably not satisfy the threshold you set " + threshold
                                + ". Please try re-publish configuration if you still after check.");
                report(step, originStep, "false");
            }

            return success;
        }
        // ignore if step is same with previous, will continue override rule for MigrationInvoker
        return true;
    }

    /**
     * 相关处理委托给 {@code consumerURL.getOrDefaultApplicationModel}。
     *
     * @param success 成功
     */
    private void report(MigrationStep step, MigrationStep originStep, String success) {
        FrameworkStatusReportService reportService =
                consumerURL.getOrDefaultApplicationModel().getBeanFactory().getBean(FrameworkStatusReportService.class);

        if (reportService.hasReporter()) {
            reportService.reportMigrationStepStatus(reportService.createMigrationStepReport(
                    consumerURL.getServiceInterface(),
                    consumerURL.getVersion(),
                    consumerURL.getGroup(),
                    String.valueOf(originStep),
                    String.valueOf(step),
                    success));
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code this.migrationInvoker.setMigrationRule(rule)}。
     *
     * @param rule 规则
     */
    private void setMigrationRule(MigrationRule rule) {
        this.migrationInvoker.setMigrationRule(rule);
    }

    /**
     * 相关处理委托给 {@code this.migrationInvoker.setMigrationStep}。
     */
    private void setCurrentStepAndThreshold(MigrationStep currentStep, Float currentThreshold) {
        if (currentThreshold != null) {
            this.currentThreshold = currentThreshold;
        }
        if (currentStep != null) {
            this.currentStep = currentStep;
            this.migrationInvoker.setMigrationStep(currentStep);
        }
    }

    // for test purpose
    /**
     * 返回字段 {@code currentStep}。
     */
    public MigrationStep getMigrationStep() {
        return currentStep;
    }
}
