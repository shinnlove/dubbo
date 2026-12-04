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

import org.apache.dubbo.config.ArgumentConfig;
import org.apache.dubbo.config.MethodConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * Dubbo 启动配置中的构建器。
 * 承接 {@link org.apache.dubbo.config.bootstrap.builders.AbstractMethodBuilder} 的约定。
 *
 * This is a builder for build {@link MethodConfig}.
 *
 * @since 2.7
 */
public class MethodBuilder extends AbstractMethodBuilder<MethodConfig, MethodBuilder> {
    /**
     * 名称。由 {@link #name} 更新的状态。
     *
     * The method name
     */
    private String name;

    /**
     * 由 {@link #stat} 更新的状态。
     *
     * Stat
     */
    private Integer stat;

    /**
     * 重试。由 {@link #retry} 更新的状态。
     *
     * Whether to retry
     */
    private Boolean retry;

    /**
     * 由 {@link #reliable} 更新的状态。
     *
     * If it's reliable
     */
    private Boolean reliable;

    /**
     * 由 {@link #executes} 更新的状态。
     *
     * Thread limits for method invocations
     */
    private Integer executes;

    /**
     * 由 {@link #deprecated} 更新的状态。
     *
     * If it's deprecated
     */
    private Boolean deprecated;

    /**
     * 由 {@link #sticky} 更新的状态。
     *
     * Whether to enable sticky
     */
    private Boolean sticky;

    /**
     * 由 {@link #isReturn} 更新的状态。
     *
     * Whether need to return
     */
    private Boolean isReturn;

    /**
     * 由 {@link #oninvoke} 更新的状态。
     *
     * Callback instance when async-call is invoked
     */
    private Object oninvoke;

    /**
     * 由 {@link #oninvokeMethod} 更新的状态。
     *
     * Callback method when async-call is invoked
     */
    private String oninvokeMethod;

    /**
     * 由 {@link #onreturn} 更新的状态。
     *
     * Callback instance when async-call is returned
     */
    private Object onreturn;

    /**
     * 由 {@link #onreturnMethod} 更新的状态。
     *
     * Callback method when async-call is returned
     */
    private String onreturnMethod;

    /**
     * 由 {@link #onthrow} 更新的状态。
     *
     * Callback instance when async-call has exception thrown
     */
    private Object onthrow;

    /**
     * 由 {@link #onthrowMethod} 更新的状态。
     *
     * Callback method when async-call has exception thrown
     */
    private String onthrowMethod;

    /**
     * 实参数组。
     *
     * The method arguments
     */
    private List<ArgumentConfig> arguments;

    /**
     * 服务。由 {@link #service} 更新的状态。
     *
     * These properties come from MethodConfig's parent Config module, they will neither be collected directly from xml or API nor be delivered to url
     */
    private String service;

    /** 服务标识。由 {@link #serviceId} 更新的状态。 */
    private String serviceId;

    /**
     * 新建并返回 {@code MethodBuilder}。
     */
    public static MethodBuilder newBuilder() {
        return new MethodBuilder();
    }

    /**
     * 设置名称。
     *
     * @param name 名称
     */
    public MethodBuilder name(String name) {
        this.name = name;
        return getThis();
    }

    /**
     * 将 {@code stat} 保存到字段 {@code stat}。
     */
    public MethodBuilder stat(Integer stat) {
        this.stat = stat;
        return getThis();
    }

    /**
     * 设置重试。
     *
     * @param retry 重试
     */
    public MethodBuilder retry(Boolean retry) {
        this.retry = retry;
        return getThis();
    }

    /**
     * 将 {@code reliable} 保存到字段 {@code reliable}。
     */
    public MethodBuilder reliable(Boolean reliable) {
        this.reliable = reliable;
        return getThis();
    }

    /**
     * 将 {@code executes} 保存到字段 {@code executes}。
     */
    public MethodBuilder executes(Integer executes) {
        this.executes = executes;
        return getThis();
    }

    /**
     * 将 {@code deprecated} 保存到字段 {@code deprecated}。
     */
    public MethodBuilder deprecated(Boolean deprecated) {
        this.deprecated = deprecated;
        return getThis();
    }

    /**
     * 将 {@code sticky} 保存到字段 {@code sticky}。
     */
    public MethodBuilder sticky(Boolean sticky) {
        this.sticky = sticky;
        return getThis();
    }

    /**
     * 将 {@code isReturn} 保存到字段 {@code isReturn}。
     */
    public MethodBuilder isReturn(Boolean isReturn) {
        this.isReturn = isReturn;
        return getThis();
    }

    /**
     * 将 {@code oninvoke} 保存到字段 {@code oninvoke}。
     */
    public MethodBuilder oninvoke(Object oninvoke) {
        this.oninvoke = oninvoke;
        return getThis();
    }

    /**
     * 将 {@code oninvokeMethod} 保存到字段 {@code oninvokeMethod}。
     */
    public MethodBuilder oninvokeMethod(String oninvokeMethod) {
        this.oninvokeMethod = oninvokeMethod;
        return getThis();
    }

    /**
     * 将 {@code onreturn} 保存到字段 {@code onreturn}。
     */
    public MethodBuilder onreturn(Object onreturn) {
        this.onreturn = onreturn;
        return getThis();
    }

    /**
     * 将 {@code onreturnMethod} 保存到字段 {@code onreturnMethod}。
     */
    public MethodBuilder onreturnMethod(String onreturnMethod) {
        this.onreturnMethod = onreturnMethod;
        return getThis();
    }

    /**
     * 将 {@code onthrow} 保存到字段 {@code onthrow}。
     */
    public MethodBuilder onthrow(Object onthrow) {
        this.onthrow = onthrow;
        return getThis();
    }

    /**
     * 将 {@code onthrowMethod} 保存到字段 {@code onthrowMethod}。
     */
    public MethodBuilder onthrowMethod(String onthrowMethod) {
        this.onthrowMethod = onthrowMethod;
        return getThis();
    }

    /**
     * 添加实参数组。内部调用 {@link #getThis}。
     *
     * @param arguments 实参数组
     */
    public MethodBuilder addArguments(List<? extends ArgumentConfig> arguments) {
        if (this.arguments == null) {
            this.arguments = new ArrayList<>();
        }
        this.arguments.addAll(arguments);
        return getThis();
    }

    /**
     * 添加实参。内部调用 {@link #getThis}。
     *
     * @param argument 实参
     */
    public MethodBuilder addArgument(ArgumentConfig argument) {
        if (this.arguments == null) {
            this.arguments = new ArrayList<>();
        }
        this.arguments.add(argument);
        return getThis();
    }

    /**
     * 设置服务。
     *
     * @param service 服务
     */
    public MethodBuilder service(String service) {
        this.service = service;
        return getThis();
    }

    /**
     * 设置服务标识。
     *
     * @param serviceId 服务标识
     */
    public MethodBuilder serviceId(String serviceId) {
        this.serviceId = serviceId;
        return getThis();
    }

    /**
     * 相关处理委托给 {@code methodConfig.setArguments}。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#build()
     */
    @Override
    public MethodConfig build() {
        MethodConfig methodConfig = new MethodConfig();
        super.build(methodConfig);

        methodConfig.setArguments(arguments);
        methodConfig.setDeprecated(deprecated);
        methodConfig.setExecutes(executes);
        methodConfig.setName(name);
        methodConfig.setOninvoke(oninvoke);
        methodConfig.setOninvokeMethod(oninvokeMethod);
        methodConfig.setOnreturn(onreturn);
        methodConfig.setOnreturnMethod(onreturnMethod);
        methodConfig.setOnthrow(onthrow);
        methodConfig.setOnthrowMethod(onthrowMethod);
        methodConfig.setReturn(isReturn);
        methodConfig.setService(service);
        methodConfig.setServiceId(serviceId);
        methodConfig.setSticky(sticky);
        methodConfig.setReliable(reliable);
        methodConfig.setStat(stat);
        methodConfig.setRetry(retry);

        return methodConfig;
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#getThis
     */
    @Override
    protected MethodBuilder getThis() {
        return this;
    }
}
