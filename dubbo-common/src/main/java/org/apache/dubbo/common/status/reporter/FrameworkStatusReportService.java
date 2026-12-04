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
package org.apache.dubbo.common.status.reporter;

import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.JsonUtils;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.ScopeModelAware;

import java.util.HashMap;
import java.util.Set;

/**
 * Dubbo 公共组件中的 {@code FrameworkStatusReportService}。
 * 承接 {@link org.apache.dubbo.rpc.model.ScopeModelAware} 的约定。
 * 主要处理入口为 {@code createRegistrationReport}。
 */
public class FrameworkStatusReportService implements ScopeModelAware {

    /** 记录 FrameworkStatusReportService 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(FrameworkStatusReporter.class);

    /** 字符串常量，取值为 {@code "registration"}。 */
    public static final String REGISTRATION_STATUS = "registration";

    /** 字符串常量，取值为 {@code "consumption"}。 */
    public static final String ADDRESS_CONSUMPTION_STATUS = "consumption";

    /** 字符串常量，取值为 {@code "migrationStepStatus"}。 */
    public static final String MIGRATION_STEP_STATUS = "migrationStepStatus";

    /** 应用作用域模型。由 {@link #setApplicationModel} 更新的状态。 */
    private ApplicationModel applicationModel;

    /** 在 {@link #hasReporter} 中通过 {@code size} 访问的 {@code Set}。 */
    private Set<FrameworkStatusReporter> reporters;

    /**
     * 设置应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     * @see org.apache.dubbo.rpc.model.ScopeModelAware#setApplicationModel
     */
    @Override
    public void setApplicationModel(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
        reporters = applicationModel
                .getExtensionLoader(FrameworkStatusReporter.class)
                .getSupportedExtensionInstances();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code doReport(REGISTRATION_STATUS, obj)}。
     *
     * @param obj 对象
     */
    public void reportRegistrationStatus(Object obj) {
        doReport(REGISTRATION_STATUS, obj);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code doReport(ADDRESS_CONSUMPTION_STATUS, obj)}。
     *
     * @param obj 对象
     */
    public void reportConsumptionStatus(Object obj) {
        doReport(ADDRESS_CONSUMPTION_STATUS, obj);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code doReport(MIGRATION_STEP_STATUS, obj)}。
     *
     * @param obj 对象
     */
    public void reportMigrationStepStatus(Object obj) {
        doReport(MIGRATION_STEP_STATUS, obj);
    }

    /**
     * 检查当前对象是否包含报告器。判定条件为 {@code reporters.size() > 0}。
     *
     * @return 条件是否成立
     */
    public boolean hasReporter() {
        return reporters.size() > 0;
    }

    /**
     * 相关处理委托给 {@code reporter.report}。
     *
     * @param type 类型
     * @param obj 对象
     */
    private void doReport(String type, Object obj) {
        // TODO, report asynchronously
        try {
            if (CollectionUtils.isNotEmpty(reporters)) {
                for (FrameworkStatusReporter reporter : reporters) {
                    reporter.report(type, obj);
                }
            }
        } catch (Exception e) {
            logger.info("Report " + type + " status failed because of " + e.getMessage());
        }
    }

    /**
     * 通过 {@code registration} 记录键值映射。
     *
     * @param status 状态
     */
    public String createRegistrationReport(String status) {
        HashMap<String, String> registration = new HashMap<>();
        registration.put("application", applicationModel.getApplicationName());
        registration.put("status", status);
        return JsonUtils.toJson(registration);
    }

    /**
     * 通过 {@code migrationStatus} 记录键值映射。
     *
     * @param interfaceName 接口全名
     * @param version 版本
     * @param group 分组
     * @param status 状态
     */
    public String createConsumptionReport(String interfaceName, String version, String group, String status) {
        HashMap<String, String> migrationStatus = new HashMap<>();
        migrationStatus.put("type", "consumption");
        migrationStatus.put("application", applicationModel.getApplicationName());
        migrationStatus.put("service", interfaceName);
        migrationStatus.put("version", version);
        migrationStatus.put("group", group);
        migrationStatus.put("status", status);
        return JsonUtils.toJson(migrationStatus);
    }

    /**
     * 通过 {@code migrationStatus} 记录键值映射。
     */
    public String createMigrationStepReport(
            String interfaceName, String version, String group, String originStep, String newStep, String success) {
        HashMap<String, String> migrationStatus = new HashMap<>();
        migrationStatus.put("type", "migrationStepStatus");
        migrationStatus.put("application", applicationModel.getApplicationName());
        migrationStatus.put("service", interfaceName);
        migrationStatus.put("version", version);
        migrationStatus.put("group", group);
        migrationStatus.put("originStep", originStep);
        migrationStatus.put("newStep", newStep);
        migrationStatus.put("success", success);
        return JsonUtils.toJson(migrationStatus);
    }
}
