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
package org.apache.dubbo.metadata.report;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.URLBuilder;
import org.apache.dubbo.common.resource.Disposable;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.MetadataReportConfig;
import org.apache.dubbo.metadata.report.support.NopMetadataReport;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.apache.dubbo.common.constants.CommonConstants.APPLICATION_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_DIRECTORY;
import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_METADATA_STORAGE_TYPE;
import static org.apache.dubbo.common.constants.CommonConstants.PORT_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.REGISTRY_LOCAL_FILE_CACHE_ENABLED;
import static org.apache.dubbo.common.utils.StringUtils.isEmpty;
import static org.apache.dubbo.metadata.MetadataConstants.NAMESPACE_KEY;
import static org.apache.dubbo.metadata.report.support.Constants.METADATA_REPORT_KEY;

/**
 * 服务元数据中的 {@code MetadataReportInstance}。
 * 承接 {@link org.apache.dubbo.common.resource.Disposable} 的约定。
 *
 * Repository of MetadataReport instances that can talk to remote metadata server.
 *
 * MetadataReport instances are initiated during the beginning of deployer.start() and used by components that
 * need to interact with metadata server.
 *
 * If multiple metadata reports and registries need to be declared, it is recommended to group each two metadata report and registry together by giving them the same id:
 * <dubbo:registry id=demo1 address="registry://"/>
 * <dubbo:metadata id=demo1 address="metadata://"/>
 *
 * <dubbo:registry id=demo2 address="registry://"/>
 * <dubbo:metadata id=demo2 address="metadata://"/>
 */
public class MetadataReportInstance implements Disposable {

    /** 初始化标志。 */
    private final AtomicBoolean initialized = new AtomicBoolean(false);

    /** 元数据存储类型。保存 {@link #getMetadataType} 返回的值。 */
    private String metadataType;

    // mapping of registry id to metadata report instance, registry instances will use this mapping to find related
    // metadata reports
    /** {@code metadataReports}的索引，映射类型为 {@code Map<String, MetadataReport>}。 */
    private final Map<String, MetadataReport> metadataReports = new HashMap<>();

    /** 应用作用域模型。 */
    private final ApplicationModel applicationModel;

    /** 保存 {@link #getNopMetadataReport} 返回的值。 */
    private final NopMetadataReport nopMetadataReport;

    /**
     * 构造时保存应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     */
    public MetadataReportInstance(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
        this.nopMetadataReport = new NopMetadataReport();
    }

    /**
     * {@code !initialized.compareAndSet(false, true)} 成立时直接结束处理。
     * 相关处理委托给 {@code initialized.compareAndSet}。
     */
    public void init(List<MetadataReportConfig> metadataReportConfigs) {
        if (!initialized.compareAndSet(false, true)) {
            return;
        }

        this.metadataType = applicationModel
                .getApplicationConfigManager()
                .getApplicationOrElseThrow()
                .getMetadataType();
        if (metadataType == null) {
            this.metadataType = DEFAULT_METADATA_STORAGE_TYPE;
        }

        MetadataReportFactory metadataReportFactory =
                applicationModel.getExtensionLoader(MetadataReportFactory.class).getAdaptiveExtension();
        for (MetadataReportConfig metadataReportConfig : metadataReportConfigs) {
            init(metadataReportConfig, metadataReportFactory);
        }
    }

    /**
     * 内部调用 {@link #getRelatedRegistryId}。
     *
     * @param config 配置
     */
    private void init(MetadataReportConfig config, MetadataReportFactory metadataReportFactory) {
        URL url = config.toUrl();
        if (METADATA_REPORT_KEY.equals(url.getProtocol())) {
            String protocol = url.getParameter(METADATA_REPORT_KEY, DEFAULT_DIRECTORY);
            url = URLBuilder.from(url)
                    .setProtocol(protocol)
                    .setPort(url.getParameter(PORT_KEY, url.getPort()))
                    .setScopeModel(config.getScopeModel())
                    .removeParameter(METADATA_REPORT_KEY)
                    .build();
        }
        url = url.addParameterIfAbsent(
                APPLICATION_KEY, applicationModel.getCurrentConfig().getName());
        url = url.addParameterIfAbsent(
                REGISTRY_LOCAL_FILE_CACHE_ENABLED,
                String.valueOf(applicationModel.getCurrentConfig().getEnableFileCache()));
        //        RegistryConfig registryConfig = applicationModel.getConfigManager().getRegistry(relatedRegistryId)
        //                .orElseThrow(() -> new IllegalStateException("Registry id " + relatedRegistryId + " does not
        // exist."));
        MetadataReport metadataReport = metadataReportFactory.getMetadataReport(url);
        if (metadataReport != null) {
            metadataReports.put(getRelatedRegistryId(config, url), metadataReport);
        }
    }

    /**
     * 相关处理委托给 {@code config.getRegistry}。
     *
     * @param config 配置
     * @param url 本次操作使用的 URL
     */
    private String getRelatedRegistryId(MetadataReportConfig config, URL url) {
        String relatedRegistryId = config.getRegistry();
        if (isEmpty(relatedRegistryId)) {
            relatedRegistryId = config.getId();
        }
        if (isEmpty(relatedRegistryId)) {
            relatedRegistryId = DEFAULT_KEY;
        }
        String namespace = url.getParameter(NAMESPACE_KEY);
        if (!StringUtils.isEmpty(namespace)) {
            relatedRegistryId += ":" + namespace;
        }
        return relatedRegistryId;
    }

    /**
     * 返回字段 {@code metadataReports}。
     */
    public Map<String, MetadataReport> getMetadataReports(boolean checked) {
        return metadataReports;
    }

    /**
     * 读取元数据报告器。相关处理委托给 {@code metadataReports.values}。
     *
     * @param registryKey 注册中心键
     * @return 元数据报告器
     */
    public MetadataReport getMetadataReport(String registryKey) {
        MetadataReport metadataReport = metadataReports.get(registryKey);
        if (metadataReport == null && metadataReports.size() > 0) {
            metadataReport = metadataReports.values().iterator().next();
        }
        return metadataReport;
    }

    /**
     * 返回字段 {@code nopMetadataReport}。
     */
    public MetadataReport getNopMetadataReport() {
        return nopMetadataReport;
    }

    /**
     * 读取元数据存储类型。
     *
     * @return 元数据存储类型
     */
    public String getMetadataType() {
        return metadataType;
    }

    /**
     * 判断初始化条件是否成立。判定条件为 {@code initialized.get()}。
     *
     * @return 条件是否成立
     */
    public boolean isInitialized() {
        return initialized.get();
    }

    /**
     * 执行期间清空 {@code metadataReports}。
     *
     * @see org.apache.dubbo.common.resource.Disposable#destroy
     */
    @Override
    public void destroy() {
        metadataReports.forEach((k, reporter) -> reporter.destroy());
        metadataReports.clear();
    }
}
