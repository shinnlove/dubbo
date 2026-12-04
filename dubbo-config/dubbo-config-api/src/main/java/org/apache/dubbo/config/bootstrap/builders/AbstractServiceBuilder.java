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
package org.apache.dubbo.config.bootstrap.builders;

import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.AbstractServiceConfig;
import org.apache.dubbo.config.ProtocolConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

/**
 * Dubbo 启动配置中的构建器。
 * 承接 {@link org.apache.dubbo.config.bootstrap.builders.AbstractInterfaceBuilder} 的约定。
 *
 * AbstractBuilder
 *
 * @since 2.7
 */
public abstract class AbstractServiceBuilder<T extends AbstractServiceConfig, B extends AbstractServiceBuilder<T, B>>
        extends AbstractInterfaceBuilder<T, B> {

    /**
     * 版本。由 {@link #version} 更新的状态。
     *
     * The service version
     */
    protected String version;

    /**
     * 分组。由 {@link #group} 更新的状态。
     *
     * The service group
     */
    protected String group;

    /**
     * 由 {@link #deprecated} 更新的状态。
     *
     * whether the service is deprecated
     */
    protected Boolean deprecated;

    /**
     * 延迟。由 {@link #delay} 更新的状态。
     *
     * The time delay register service (milliseconds)
     */
    protected Integer delay;

    /**
     * 导出。由 {@link #export} 更新的状态。
     *
     * Whether to export the service
     */
    protected Boolean export;

    /**
     * 权重。由 {@link #weight} 更新的状态。
     *
     * The service weight
     */
    protected Integer weight;

    /**
     * 由 {@link #document} 更新的状态。
     *
     * Document center
     */
    protected String document;

    /**
     * 动态。由 {@link #dynamic} 更新的状态。
     *
     * Whether to register as a dynamic service or not on register center, it the value is false, the status will be disabled
     * after the service registered,and it needs to be enabled manually; if you want to disable the service, you also need
     * manual processing
     */
    protected Boolean dynamic;

    /**
     * 令牌。由 {@code token} 更新的状态。
     *
     * Whether to use token
     */
    protected String token;

    /**
     * 由 {@code accesslog} 更新的状态。
     *
     * Whether to export access logs to logs
     */
    protected String accesslog;

    /**
     * 协议集合。
     *
     * The protocol list the service will export with
     */
    protected List<ProtocolConfig> protocols;

    /** 由 {@link #protocolIds} 更新的状态。 */
    protected String protocolIds;

    // max allowed execute times
    /** 由 {@link #executes} 更新的状态。 */
    private Integer executes;

    /**
     * 注册。由 {@link #register} 更新的状态。
     *
     * Whether to register
     */
    private Boolean register;

    /**
     * 由 {@link #warmup} 更新的状态。
     *
     * Warm up period
     */
    private Integer warmup;

    /**
     * 序列化方式。由 {@link #serialization} 更新的状态。
     *
     * The serialization type
     */
    private String serialization;

    /**
     * 执行器。由 {@link #executor} 更新的状态。
     *
     * used for thread pool isolation between services
     */
    private Executor executor;

    /**
     * 由 {@link #preferSerialization} 更新的状态。
     *
     * The prefer serialization type
     */
    private String preferSerialization;

    /**
     * 设置版本。
     *
     * @param version 版本
     */
    public B version(String version) {
        this.version = version;
        return getThis();
    }

    /**
     * 设置分组。
     *
     * @param group 分组
     */
    public B group(String group) {
        this.group = group;
        return getThis();
    }

    /**
     * 将 {@code deprecated} 保存到字段 {@code deprecated}。
     */
    public B deprecated(Boolean deprecated) {
        this.deprecated = deprecated;
        return getThis();
    }

    /**
     * 设置延迟。
     *
     * @param delay 延迟
     */
    public B delay(Integer delay) {
        this.delay = delay;
        return getThis();
    }

    /**
     * 设置导出。
     *
     * @param export 导出
     */
    public B export(Boolean export) {
        this.export = export;
        return getThis();
    }

    /**
     * 设置权重。
     *
     * @param weight 权重
     */
    public B weight(Integer weight) {
        this.weight = weight;
        return getThis();
    }

    /**
     * 将 {@code document} 保存到字段 {@code document}。
     */
    public B document(String document) {
        this.document = document;
        return getThis();
    }

    /**
     * 设置动态。
     *
     * @param dynamic 动态
     */
    public B dynamic(Boolean dynamic) {
        this.dynamic = dynamic;
        return getThis();
    }

    /**
     * 设置令牌。
     *
     * @param token 令牌
     */
    public B token(String token) {
        this.token = token;
        return getThis();
    }

    /**
     * 返回路径中使用 {@code getThis()} 作为结果。
     *
     * @param token 令牌
     */
    public B token(Boolean token) {
        if (token != null) {
            this.token = token.toString();
        } else {
            this.token = null;
        }
        return getThis();
    }

    /**
     * 将 {@code accesslog} 保存到字段 {@code accesslog}。
     */
    public B accesslog(String accesslog) {
        this.accesslog = accesslog;
        return getThis();
    }

    /**
     * 返回路径中使用 {@code getThis()} 作为结果。
     */
    public B accesslog(Boolean accesslog) {
        if (accesslog != null) {
            this.accesslog = accesslog.toString();
        } else {
            this.accesslog = null;
        }
        return getThis();
    }

    /**
     * 添加协议集合。相关处理委托给 {@code this.protocols.addAll}。
     *
     * @param protocols 协议集合
     */
    public B addProtocols(List<ProtocolConfig> protocols) {
        if (this.protocols == null) {
            this.protocols = new ArrayList<>();
        }
        this.protocols.addAll(protocols);
        return getThis();
    }

    /**
     * 添加协议。通过 {@code this.protocols} 追加条目。
     *
     * @param protocol 协议
     */
    public B addProtocol(ProtocolConfig protocol) {
        if (this.protocols == null) {
            this.protocols = new ArrayList<>();
        }
        this.protocols.add(protocol);
        return getThis();
    }

    /**
     * 将 {@code protocolIds} 保存到字段 {@code protocolIds}。
     */
    public B protocolIds(String protocolIds) {
        this.protocolIds = protocolIds;
        return getThis();
    }

    /**
     * 将 {@code executes} 保存到字段 {@code executes}。
     */
    public B executes(Integer executes) {
        this.executes = executes;
        return getThis();
    }

    /**
     * 设置注册。
     *
     * @param register 注册
     */
    public B register(Boolean register) {
        this.register = register;
        return getThis();
    }

    /**
     * 将 {@code warmup} 保存到字段 {@code warmup}。
     */
    public B warmup(Integer warmup) {
        this.warmup = warmup;
        return getThis();
    }

    /**
     * 设置序列化方式。
     *
     * @param serialization 序列化方式
     */
    public B serialization(String serialization) {
        this.serialization = serialization;
        return getThis();
    }

    /**
     * 设置执行器。
     *
     * @param executor 执行器
     */
    public B executor(Executor executor) {
        this.executor = executor;
        return getThis();
    }

    /**
     * 将 {@code preferSerialization} 保存到字段 {@code preferSerialization}。
     *
     * The prefer serialization type
     *
     * @param preferSerialization prefer serialization type
     * @return {@link B}
     */
    public B preferSerialization(String preferSerialization) {
        this.preferSerialization = preferSerialization;
        return getThis();
    }

    /**
     * 相关处理委托给 {@code instance.setVersion}。
     *
     * @param instance 实例
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractInterfaceBuilder#build
     */
    @Override
    public void build(T instance) {
        super.build(instance);

        if (!StringUtils.isEmpty(version)) {
            instance.setVersion(version);
        }
        if (!StringUtils.isEmpty(group)) {
            instance.setGroup(group);
        }
        if (deprecated != null) {
            instance.setDeprecated(deprecated);
        }
        if (delay != null) {
            instance.setDelay(delay);
        }
        if (export != null) {
            instance.setExport(export);
        }
        if (weight != null) {
            instance.setWeight(weight);
        }
        if (!StringUtils.isEmpty(document)) {
            instance.setDocument(document);
        }
        if (dynamic != null) {
            instance.setDynamic(dynamic);
        }
        if (!StringUtils.isEmpty(token)) {
            instance.setToken(token);
        }
        if (!StringUtils.isEmpty(accesslog)) {
            instance.setAccesslog(accesslog);
        }
        if (protocols != null) {
            instance.setProtocols(protocols);
        }
        if (!StringUtils.isEmpty(protocolIds)) {
            instance.setProtocolIds(protocolIds);
        }
        if (executes != null) {
            instance.setExecutes(executes);
        }
        if (register != null) {
            instance.setRegister(register);
        }
        if (warmup != null) {
            instance.setWarmup(warmup);
        }
        if (!StringUtils.isEmpty(serialization)) {
            instance.setSerialization(serialization);
        }
        if (executor != null) {
            instance.setExecutor(executor);
        }
        if (StringUtils.isNotBlank(preferSerialization)) {
            instance.setPreferSerialization(preferSerialization);
        }
    }
}
