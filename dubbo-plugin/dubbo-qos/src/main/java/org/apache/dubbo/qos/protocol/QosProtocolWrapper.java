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
package org.apache.dubbo.qos.protocol;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.qos.api.PermissionLevel;
import org.apache.dubbo.qos.common.QosConstants;
import org.apache.dubbo.qos.server.Server;
import org.apache.dubbo.rpc.Exporter;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Protocol;
import org.apache.dubbo.rpc.ProtocolServer;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ScopeModelAware;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.QOS_FAILED_START_SERVER;
import static org.apache.dubbo.common.constants.QosConstants.ACCEPT_FOREIGN_IP;
import static org.apache.dubbo.common.constants.QosConstants.ACCEPT_FOREIGN_IP_WHITELIST;
import static org.apache.dubbo.common.constants.QosConstants.ANONYMOUS_ACCESS_ALLOW_COMMANDS;
import static org.apache.dubbo.common.constants.QosConstants.ANONYMOUS_ACCESS_PERMISSION_LEVEL;
import static org.apache.dubbo.common.constants.QosConstants.QOS_CHECK;
import static org.apache.dubbo.common.constants.QosConstants.QOS_ENABLE;
import static org.apache.dubbo.common.constants.QosConstants.QOS_HOST;
import static org.apache.dubbo.common.constants.QosConstants.QOS_PORT;

/**
 * 在 Dubbo SPI 配置中以 {@code qos} 登记到 {@link org.apache.dubbo.rpc.Protocol}。
 * 所在模块负责RPC 协议适配。
 */
@Activate(order = 200)
public class QosProtocolWrapper implements Protocol, ScopeModelAware {

    /** 记录 QosProtocolWrapper 的运行日志。 */
    private final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(QosProtocolWrapper.class);

    /** 由 {@link #startQosServer} 原子更新的{@code AtomicBoolean}。 */
    private final AtomicBoolean hasStarted = new AtomicBoolean(false);

    /** 协议。 */
    private final Protocol protocol;

    /** 框架作用域模型。由 {@link #setFrameworkModel} 更新的状态。 */
    private FrameworkModel frameworkModel;

    /**
     * 构造时保存协议。
     *
     * @param protocol 协议
     */
    public QosProtocolWrapper(Protocol protocol) {
        if (protocol == null) {
            throw new IllegalArgumentException("protocol == null");
        }
        this.protocol = protocol;
    }

    /**
     * 设置框架作用域模型。
     *
     * @param frameworkModel 框架作用域模型
     * @see org.apache.dubbo.rpc.model.ScopeModelAware#setFrameworkModel
     */
    @Override
    public void setFrameworkModel(FrameworkModel frameworkModel) {
        this.frameworkModel = frameworkModel;
    }

    /**
     * 读取默认端口。结果取自 {@code protocol.getDefaultPort()}。
     *
     * @see org.apache.dubbo.rpc.Protocol#getDefaultPort
     */
    @Override
    public int getDefaultPort() {
        return protocol.getDefaultPort();
    }

    /**
     * 内部调用 {@link #startQosServer}。
     *
     * @param invoker 调用器
     * @see org.apache.dubbo.rpc.Protocol#export
     */
    @Override
    public <T> Exporter<T> export(Invoker<T> invoker) throws RpcException {
        startQosServer(invoker.getUrl(), true);
        return protocol.export(invoker);
    }

    /**
     * 内部调用 {@link #startQosServer}。
     *
     * @param type 类型
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.rpc.Protocol#refer
     */
    @Override
    public <T> Invoker<T> refer(Class<T> type, URL url) throws RpcException {
        startQosServer(url, false);
        return protocol.refer(type, url);
    }

    /**
     * 其中停止服务端的步骤交给 {@link #stopServer}。
     *
     * @see org.apache.dubbo.rpc.Protocol#destroy
     */
    @Override
    public void destroy() {
        protocol.destroy();
        stopServer();
    }

    /**
     * 结果取自 {@code protocol.getServers()}。
     *
     * @see org.apache.dubbo.rpc.Protocol#getServers
     */
    @Override
    public List<ProtocolServer> getServers() {
        return protocol.getServers();
    }

    /**
     * 其中停止服务端的步骤交给 {@link #stopServer}。
     *
     * @param url 本次操作使用的 URL
     */
    private void startQosServer(URL url, boolean isServer) throws RpcException {
        boolean qosCheck = url.getParameter(QOS_CHECK, false);

        try {
            if (!hasStarted.compareAndSet(false, true)) {
                return;
            }

            boolean qosEnable = url.getParameter(QOS_ENABLE, true);
            if (!qosEnable) {
                logger.info("qos won't be started because it is disabled. "
                        + "Please check dubbo.application.qos.enable is configured either in system property, "
                        + "dubbo.properties or XML/spring-boot configuration.");
                return;
            }

            String host = url.getParameter(QOS_HOST);
            int port = url.getParameter(QOS_PORT, QosConstants.DEFAULT_PORT);
            boolean acceptForeignIp = Boolean.parseBoolean(url.getParameter(ACCEPT_FOREIGN_IP, "false"));
            String acceptForeignIpWhitelist = url.getParameter(ACCEPT_FOREIGN_IP_WHITELIST, StringUtils.EMPTY_STRING);
            String anonymousAccessPermissionLevel =
                    url.getParameter(ANONYMOUS_ACCESS_PERMISSION_LEVEL, PermissionLevel.PUBLIC.name());
            String anonymousAllowCommands = url.getParameter(ANONYMOUS_ACCESS_ALLOW_COMMANDS, StringUtils.EMPTY_STRING);
            Server server = frameworkModel.getBeanFactory().getBean(Server.class);

            if (server.isStarted()) {
                return;
            }

            server.setHost(host);
            server.setPort(port);
            server.setAcceptForeignIp(acceptForeignIp);
            server.setAcceptForeignIpWhitelist(acceptForeignIpWhitelist);
            server.setAnonymousAccessPermissionLevel(anonymousAccessPermissionLevel);
            server.setAnonymousAllowCommands(anonymousAllowCommands);
            server.start();

        } catch (Throwable throwable) {
            logger.warn(QOS_FAILED_START_SERVER, "", "", "Fail to start qos server: ", throwable);

            if (qosCheck) {
                try {
                    // Stop QoS Server to support re-start if Qos-Check is enabled
                    stopServer();
                } catch (Throwable stop) {
                    logger.warn(QOS_FAILED_START_SERVER, "", "", "Fail to stop qos server: ", stop);
                }
                if (isServer) {
                    // Only throws exception when export services
                    throw new RpcException(throwable);
                }
            }
        }
    }

    /*package*/ void stopServer() {
        if (hasStarted.compareAndSet(true, false)) {
            Server server = frameworkModel.getBeanFactory().getBean(Server.class);
            if (server.isStarted()) {
                server.stop();
            }
        }
    }
}
