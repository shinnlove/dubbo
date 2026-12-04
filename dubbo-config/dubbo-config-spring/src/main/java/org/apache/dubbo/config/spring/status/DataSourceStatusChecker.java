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
package org.apache.dubbo.config.spring.status;

import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.status.Status;
import org.apache.dubbo.common.status.StatusChecker;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.config.spring.extension.SpringExtensionInjector;
import org.apache.dubbo.rpc.model.ApplicationModel;

import javax.sql.DataSource;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.Map;

import org.springframework.context.ApplicationContext;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CONFIG_WARN_STATUS_CHECKER;

/**
 * 在 Dubbo SPI 配置中以 {@code datasource} 登记到 {@link org.apache.dubbo.common.status.StatusChecker}。
 * 所在模块负责Spring 容器中的服务配置。
 */
@Activate
public class DataSourceStatusChecker implements StatusChecker {

    /** 记录 DataSourceStatusChecker 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(DataSourceStatusChecker.class);

    /** 应用作用域模型。 */
    private ApplicationModel applicationModel;

    /** Spring应用上下文。 */
    private ApplicationContext applicationContext;

    /**
     * 构造时保存应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     */
    public DataSourceStatusChecker(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
    }

    /**
     * 构造时保存Spring应用上下文。
     *
     * @param context 上下文
     */
    public DataSourceStatusChecker(ApplicationContext context) {
        this.applicationContext = context;
    }

    /**
     * Spring应用上下文为空时返回 {@code new Status(Status.Level.UNKNOWN)}。
     * 相关处理委托给 {@code springExtensionInjector.getContext}。
     *
     * @see org.apache.dubbo.common.status.StatusChecker#check
     */
    @Override
    public Status check() {
        if (applicationContext == null) {
            SpringExtensionInjector springExtensionInjector = SpringExtensionInjector.get(applicationModel);
            applicationContext = springExtensionInjector.getContext();
        }

        if (applicationContext == null) {
            return new Status(Status.Level.UNKNOWN);
        }

        Map<String, DataSource> dataSources = applicationContext.getBeansOfType(DataSource.class, false, false);
        if (CollectionUtils.isEmptyMap(dataSources)) {
            return new Status(Status.Level.UNKNOWN);
        }
        Status.Level level = Status.Level.OK;
        StringBuilder buf = new StringBuilder();
        for (Map.Entry<String, DataSource> entry : dataSources.entrySet()) {
            DataSource dataSource = entry.getValue();
            if (buf.length() > 0) {
                buf.append(", ");
            }
            buf.append(entry.getKey());

            try (Connection connection = dataSource.getConnection()) {
                DatabaseMetaData metaData = connection.getMetaData();
                try (ResultSet resultSet = metaData.getTypeInfo()) {
                    if (!resultSet.next()) {
                        level = Status.Level.ERROR;
                    }
                }
                buf.append(metaData.getURL());
                buf.append('(');
                buf.append(metaData.getDatabaseProductName());
                buf.append('-');
                buf.append(metaData.getDatabaseProductVersion());
                buf.append(')');
            } catch (Throwable e) {
                logger.warn(CONFIG_WARN_STATUS_CHECKER, "", "", e.getMessage(), e);
                return new Status(level, e.getMessage());
            }
        }
        return new Status(level, buf.toString());
    }
}
