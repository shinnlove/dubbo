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
package org.apache.dubbo.rpc.protocol;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.serialize.support.SerializableClassRegistry;
import org.apache.dubbo.common.serialize.support.SerializationOptimizer;
import org.apache.dubbo.common.utils.ConcurrentHashSet;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.rpc.Exporter;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Protocol;
import org.apache.dubbo.rpc.ProtocolServer;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ScopeModelAware;
import org.apache.dubbo.rpc.support.ProtocolUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.apache.dubbo.common.constants.CommonConstants.ANYHOST_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.ANYHOST_VALUE;
import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_SERVER_SHUTDOWN_TIMEOUT;
import static org.apache.dubbo.common.constants.CommonConstants.OPTIMIZER_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.SHUTDOWN_WAIT_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_FAILED_DESTROY_INVOKER;

/**
 * RPC 协议适配中的 {@code AbstractProtocol}。
 * 承接 {@link org.apache.dubbo.rpc.Protocol} 的约定。
 * 主要处理入口为 {@code loadServerProperties}。
 *
 * abstract ProtocolSupport.
 */
public abstract class AbstractProtocol implements Protocol, ScopeModelAware {

    /** 记录 AbstractProtocol 的运行日志。 */
    protected final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(getClass());

    /** 导出句柄映射表的索引，映射类型为 {@code Map<String, Exporter<?>>}。 */
    protected final Map<String, Exporter<?>> exporterMap = new ConcurrentHashMap<>();

    /**
     * 服务端映射表的索引，映射类型为 {@code ConcurrentMap<String, ProtocolServer>}。
     *
     * <host:port, ProtocolServer>
     */
    protected final ConcurrentMap<String, ProtocolServer> serverMap = new ConcurrentHashMap<>();

    // TODO SoftReference
    /** 候选调用器集合。 */
    protected final Set<Invoker<?>> invokers = new ConcurrentHashSet<>();

    /** 框架作用域模型。由 {@link #setFrameworkModel} 更新的状态。 */
    protected FrameworkModel frameworkModel;

    /** 由 {@link #optimizeSerialization} 添加元素的集合字符串。 */
    private final Set<String> optimizers = new ConcurrentHashSet<>();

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
     * 相关处理委托给 {@code url.getParameter}。
     *
     * @param url 本次操作使用的 URL
     */
    protected static String serviceKey(URL url) {
        int port = url.getParameter(Constants.BIND_PORT_KEY, url.getPort());
        return serviceKey(port, url.getPath(), url.getVersion(), url.getGroup());
    }

    /**
     * 结果取自 {@code ProtocolUtils.serviceKey(port, serviceName, serviceVersion, serviceGroup)}。
     *
     * @param port 端口
     * @param serviceName 服务名
     * @param serviceVersion 服务版本
     * @param serviceGroup 服务分组
     */
    protected static String serviceKey(int port, String serviceName, String serviceVersion, String serviceGroup) {
        return ProtocolUtils.serviceKey(port, serviceName, serviceVersion, serviceGroup);
    }

    /**
     * 结果取自 {@code Collections.unmodifiableList(new ArrayList<>(serverMap.values()))}。
     *
     * @see org.apache.dubbo.rpc.Protocol#getServers
     */
    @Override
    public List<ProtocolServer> getServers() {
        return Collections.unmodifiableList(new ArrayList<>(serverMap.values()));
    }

    /**
     * 加载服务端属性集合。相关处理委托给 {@code ConfigurationUtils.getServerShutdownTimeout}。
     *
     * @param server 服务端
     */
    protected void loadServerProperties(ProtocolServer server) {
        // read and hold config before destroy
        int serverShutdownTimeout =
                ConfigurationUtils.getServerShutdownTimeout(server.getUrl().getScopeModel());
        server.getAttributes().put(SHUTDOWN_WAIT_KEY, serverShutdownTimeout);
    }

    /**
     * 相关处理委托给 {@code server.getAttributes}。
     *
     * @param server 服务端
     */
    protected int getServerShutdownTimeout(ProtocolServer server) {
        return (int) server.getAttributes().getOrDefault(SHUTDOWN_WAIT_KEY, DEFAULT_SERVER_SHUTDOWN_TIMEOUT);
    }

    /**
     * 执行期间释放 {@code invoker}。
     *
     * @see org.apache.dubbo.rpc.Protocol#destroy
     */
    @Override
    public void destroy() {
        for (Invoker<?> invoker : invokers) {
            if (invoker != null) {
                try {
                    if (logger.isInfoEnabled()) {
                        logger.info("Destroy reference: " + invoker.getUrl());
                    }
                    invoker.destroy();
                } catch (Throwable t) {
                    logger.warn(PROTOCOL_FAILED_DESTROY_INVOKER, "", "", t.getMessage(), t);
                }
            }
        }
        invokers.clear();

        exporterMap.forEach((key, exporter) -> {
            if (exporter != null) {
                try {
                    if (logger.isInfoEnabled()) {
                        logger.info("Unexport service: " + exporter.getInvoker().getUrl());
                    }
                    exporter.unexport();
                } catch (Throwable t) {
                    logger.warn(PROTOCOL_FAILED_DESTROY_INVOKER, "", "", t.getMessage(), t);
                }
            }
        });
        exporterMap.clear();
    }

    /**
     * 结果取自 {@code protocolBindingRefer(type, url)}。
     *
     * @param type 类型
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.rpc.Protocol#refer
     */
    @Override
    public <T> Invoker<T> refer(Class<T> type, URL url) throws RpcException {
        return protocolBindingRefer(type, url);
    }

    /**
     * 实现 {@code protocolBindingRefer} 时以类型、URL为输入，返回 {@code Invoker<T>} 类型的结果。
     *
     * @param type 类型
     * @param url 本次操作使用的 URL
     * @return 供上层发起调用的 Invoker
     */
    @Deprecated
    protected abstract <T> Invoker<T> protocolBindingRefer(Class<T> type, URL url) throws RpcException;

    /**
     * 读取导出句柄映射表。
     *
     * @return 导出句柄映射表
     */
    public Map<String, Exporter<?>> getExporterMap() {
        return exporterMap;
    }

    /**
     * 结果取自 {@code Collections.unmodifiableCollection(exporterMap.values())}。
     */
    public Collection<Exporter<?>> getExporters() {
        return Collections.unmodifiableCollection(exporterMap.values());
    }

    /**
     * {@code StringUtils.isEmpty(className) || optimizers.contains(className)} 成立时直接结束处理。
     * 相关处理委托给 {@code SerializableClassRegistry.registerClass}。
     *
     * @param url 本次操作使用的 URL
     */
    protected void optimizeSerialization(URL url) throws RpcException {
        String className = url.getParameter(OPTIMIZER_KEY, "");
        if (StringUtils.isEmpty(className) || optimizers.contains(className)) {
            return;
        }

        logger.info("Optimizing the serialization process for Kryo, FST, etc...");

        try {
            Class clazz = Thread.currentThread().getContextClassLoader().loadClass(className);
            if (!SerializationOptimizer.class.isAssignableFrom(clazz)) {
                throw new RpcException("The serialization optimizer " + className + " isn't an instance of "
                        + SerializationOptimizer.class.getName());
            }

            SerializationOptimizer optimizer = (SerializationOptimizer) clazz.newInstance();

            if (optimizer.getSerializableClasses() == null) {
                return;
            }

            for (Class c : optimizer.getSerializableClasses()) {
                SerializableClassRegistry.registerClass(c);
            }

            optimizers.add(className);

        } catch (ClassNotFoundException e) {
            throw new RpcException("Cannot find the serialization optimizer class: " + className, e);

        } catch (InstantiationException | IllegalAccessException e) {
            throw new RpcException("Cannot instantiate the serialization optimizer class: " + className, e);
        }
    }

    /**
     * 相关处理委托给 {@code url.getParameter}。
     *
     * @param url 本次操作使用的 URL
     */
    protected String getAddr(URL url) {
        String bindIp = url.getParameter(org.apache.dubbo.remoting.Constants.BIND_IP_KEY, url.getHost());
        if (url.getParameter(ANYHOST_KEY, false)) {
            bindIp = ANYHOST_VALUE;
        }
        return NetUtils.getIpByHost(bindIp) + ":"
                + url.getParameter(org.apache.dubbo.remoting.Constants.BIND_PORT_KEY, url.getPort());
    }
}
