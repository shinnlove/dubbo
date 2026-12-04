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
package org.apache.dubbo.metrics.prometheus;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.JsonUtils;
import org.apache.dubbo.metrics.report.MetricsReporter;
import org.apache.dubbo.qos.api.BaseCommand;
import org.apache.dubbo.qos.api.Cmd;
import org.apache.dubbo.qos.api.CommandContext;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.io.CharArrayReader;
import java.io.IOException;
import java.io.LineNumberReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 在 Dubbo SPI 配置中以 {@code metrics} 登记到 {@link org.apache.dubbo.qos.api.BaseCommand}。
 * 所在模块负责运行指标采集。
 */
@Cmd(name = "metrics", summary = "reuse qos report")
public class PrometheusMetricsReporterCmd implements BaseCommand {

    /** 记录 PrometheusMetricsReporterCmd 的运行日志。 */
    private final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(PrometheusMetricsReporterCmd.class);

    /** 框架作用域模型。 */
    public FrameworkModel frameworkModel;

    /**
     * 构造时保存框架作用域模型。
     *
     * @param frameworkModel 框架作用域模型
     */
    public PrometheusMetricsReporterCmd(FrameworkModel frameworkModel) {
        this.frameworkModel = frameworkModel;
    }

    /**
     * 内部调用 {@link #notSpecifyApplication}。
     *
     * @param commandContext 命令上下文
     * @param args 实参数组
     * @see org.apache.dubbo.qos.api.BaseCommand#execute
     */
    @Override
    public String execute(CommandContext commandContext, String[] args) {

        List<ApplicationModel> models = frameworkModel.getApplicationModels();
        String result = "There is no application with data";

        if (notSpecifyApplication(args)) {
            result = useFirst(models, result);
        } else {
            result = specifyApplication(args[0], models);
        }
        return result;
    }

    /**
     * 检查当前状态。判定条件为 {@code args == null || args.length == 0}。
     *
     * @param args 实参数组
     * @return 条件是否成立
     */
    private boolean notSpecifyApplication(String[] args) {
        return args == null || args.length == 0;
    }

    /**
     * 内部调用 {@link #getResponseByApplication}。
     *
     * @param result 结果
     */
    private String useFirst(List<ApplicationModel> models, String result) {
        for (ApplicationModel model : models) {
            String current = getResponseByApplication(model);
            // Contains at least one line "text/plain; version=0.0.4; charset=utf-8"
            if (getLineNumber(current) > 1) {
                result = current;
                break;
            }
        }
        return result;
    }

    /**
     * {@code "application_all".equals(appName)} 成立时返回 {@code allApplication(models)}。
     * 内部调用 {@link #allApplication}。
     *
     * @param appName 应用名称
     */
    private String specifyApplication(String appName, List<ApplicationModel> models) {
        if ("application_all".equals(appName)) {
            return allApplication(models);
        } else {
            return specifySingleApplication(appName, models);
        }
    }

    /**
     * {@code modelOptional.isPresent()} 成立时返回 {@code getResponseByApplication(modelOptional.get())}。
     * 内部调用 {@link #getResponseByApplication}。
     *
     * @param appName 应用名称
     */
    private String specifySingleApplication(String appName, List<ApplicationModel> models) {
        Optional<ApplicationModel> modelOptional = models.stream()
                .filter(applicationModel -> appName.equals(applicationModel.getApplicationName()))
                .findFirst();
        if (modelOptional.isPresent()) {
            return getResponseByApplication(modelOptional.get());
        } else {
            return "Not exist application: " + appName;
        }
    }

    /**
     * 内部调用 {@link #getResponseByApplication}。
     */
    private String allApplication(List<ApplicationModel> models) {
        Map<String, String> appResultMap = new HashMap<>();
        for (ApplicationModel model : models) {
            appResultMap.put(model.getApplicationName(), getResponseByApplication(model));
        }
        return JsonUtils.toJson(appResultMap);
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @see org.apache.dubbo.qos.api.BaseCommand#logResult
     */
    @Override
    public boolean logResult() {
        return false;
    }

    /**
     * 相关处理委托给 {@code applicationModel.getBeanFactory}。
     *
     * @param applicationModel 应用作用域模型
     */
    private String getResponseByApplication(ApplicationModel applicationModel) {

        String response = "MetricsReporter not init";
        MetricsReporter metricsReporter = applicationModel.getBeanFactory().getBean(PrometheusMetricsReporter.class);
        if (metricsReporter != null) {
            long begin = System.currentTimeMillis();
            if (logger.isDebugEnabled()) {
                logger.debug("scrape begin");
            }

            metricsReporter.resetIfSamplesChanged();

            if (logger.isDebugEnabled()) {
                logger.debug(String.format("scrape end,Elapsed Time：%s", System.currentTimeMillis() - begin));
            }
            response = metricsReporter.getResponse();
        }
        return response;
    }

    /**
     * 执行期间关闭 {@code lnr}。
     *
     * @param content 内容
     */
    private static long getLineNumber(String content) {

        LineNumberReader lnr = new LineNumberReader(new CharArrayReader(content.toCharArray()));
        try {
            lnr.skip(Long.MAX_VALUE);
            lnr.close();
        } catch (IOException ignore) {
        }
        return lnr.getLineNumber();
    }
}
