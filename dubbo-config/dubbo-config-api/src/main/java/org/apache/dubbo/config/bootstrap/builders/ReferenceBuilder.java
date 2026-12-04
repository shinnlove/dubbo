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

import org.apache.dubbo.config.ConsumerConfig;
import org.apache.dubbo.config.MethodConfig;
import org.apache.dubbo.config.ReferenceConfig;
import org.apache.dubbo.config.ReferenceConfigBase;

import java.util.ArrayList;
import java.util.List;

import static org.apache.dubbo.common.utils.StringUtils.toCommaDelimitedString;

/**
 * Dubbo 启动配置中的构建器。
 * 承接 {@link org.apache.dubbo.config.bootstrap.builders.AbstractReferenceBuilder} 的约定。
 *
 * This is a builder for build {@link ReferenceConfigBase}.
 *
 * @since 2.7
 */
public class ReferenceBuilder<T> extends AbstractReferenceBuilder<ReferenceConfig<T>, ReferenceBuilder<T>> {
    /**
     * 接口全名。由 {@link #interfaceName} 更新的状态。
     *
     * The interface name of the reference service
     */
    private String interfaceName;

    /**
     * 服务接口类型。由 {@link #interfaceClass} 更新的状态。
     *
     * The interface class of the reference service
     */
    private Class<?> interfaceClass;

    /**
     * 客户端。由 {@link #client} 更新的状态。
     *
     * client type
     */
    private String client;

    /**
     * URL。由 {@link #url} 更新的状态。
     *
     * The url for peer-to-peer invocation
     */
    private String url;

    /**
     * 方法集合。
     *
     * The method configs
     */
    private List<MethodConfig> methods;

    /**
     * 消费者。由 {@link #consumer} 更新的状态。
     *
     * The consumer config (default)
     */
    private ConsumerConfig consumer;

    /**
     * 协议。由 {@link #protocol} 更新的状态。
     *
     * Only the service provider of the specified protocol is invoked, and other protocols are ignored.
     */
    private String protocol;

    /**
     * 服务集合。由 {@link #services} 更新的状态。
     *
     * The string presenting the service names that the Dubbo interface subscribed
     *
     * @since 2.7.8
     */
    private String services;

    /**
     * 新建并返回 {@code ReferenceBuilder}。
     */
    public static <T> ReferenceBuilder<T> newBuilder() {
        return new ReferenceBuilder<>();
    }

    /**
     * 结果取自 {@code super.id(id)}。
     *
     * @param id 标识
     */
    public ReferenceBuilder<T> id(String id) {
        return super.id(id);
    }

    /**
     * 设置接口全名。
     *
     * @param interfaceName 接口全名
     */
    public ReferenceBuilder<T> interfaceName(String interfaceName) {
        this.interfaceName = interfaceName;
        return getThis();
    }

    /**
     * 设置服务接口类型。
     *
     * @param interfaceClass 服务接口类型
     */
    public ReferenceBuilder<T> interfaceClass(Class<?> interfaceClass) {
        this.interfaceClass = interfaceClass;
        return getThis();
    }

    /**
     * 设置客户端。
     *
     * @param client 客户端
     */
    public ReferenceBuilder<T> client(String client) {
        this.client = client;
        return getThis();
    }

    /**
     * 设置URL。
     *
     * @param url 本次操作使用的 URL
     */
    public ReferenceBuilder<T> url(String url) {
        this.url = url;
        return getThis();
    }

    /**
     * 添加方法集合。内部调用 {@link #getThis}。
     *
     * @param methods 方法集合
     */
    public ReferenceBuilder<T> addMethods(List<MethodConfig> methods) {
        if (this.methods == null) {
            this.methods = new ArrayList<>();
        }
        this.methods.addAll(methods);
        return getThis();
    }

    /**
     * 添加方法。内部调用 {@link #getThis}。
     *
     * @param method 方法
     */
    public ReferenceBuilder<T> addMethod(MethodConfig method) {
        if (this.methods == null) {
            this.methods = new ArrayList<>();
        }
        this.methods.add(method);
        return getThis();
    }

    /**
     * 设置消费者。
     *
     * @param consumer 消费者
     */
    public ReferenceBuilder<T> consumer(ConsumerConfig consumer) {
        this.consumer = consumer;
        return getThis();
    }

    /**
     * 设置协议。
     *
     * @param protocol 协议
     */
    public ReferenceBuilder<T> protocol(String protocol) {
        this.protocol = protocol;
        return getThis();
    }

    /**
     * 将 {@code toCommaDelimitedString(service, otherServices)} 保存到字段 {@code services}。
     *
     * @param service       one service name
     * @param otherServices other service names
     * @return {@link ReferenceBuilder}
     * @since 2.7.8
     */
    public ReferenceBuilder<T> services(String service, String... otherServices) {
        this.services = toCommaDelimitedString(service, otherServices);
        return getThis();
    }

    /**
     * 相关处理委托给 {@code reference.setInterface}。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#build()
     */
    @Override
    public ReferenceConfig<T> build() {
        ReferenceConfig<T> reference = new ReferenceConfig<>();
        super.build(reference);

        reference.setInterface(interfaceName);
        if (interfaceClass != null) {
            reference.setInterface(interfaceClass);
        }
        reference.setClient(client);
        reference.setUrl(url);
        reference.setMethods(methods);
        reference.setConsumer(consumer);
        reference.setProtocol(protocol);
        // @since 2.7.8
        reference.setServices(services);

        return reference;
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#getThis
     */
    @Override
    protected ReferenceBuilder<T> getThis() {
        return this;
    }
}
