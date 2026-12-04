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
package org.apache.dubbo.config;

import org.apache.dubbo.config.context.ModuleConfigManager;
import org.apache.dubbo.config.support.Parameter;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.ModuleModel;
import org.apache.dubbo.rpc.model.ScopeModel;

import java.beans.Transient;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Dubbo 配置中的 {@code AbstractMethodConfig}。
 * 承接 {@link org.apache.dubbo.config.AbstractConfig} 的约定。
 *
 * Abstract configuration for the method.
 *
 * @export
 */
public abstract class AbstractMethodConfig extends AbstractConfig {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 5809761483000878437L;

    /**
     * 超时时间。由 {@link #setTimeout} 更新，{@link #getTimeout} 读取。
     *
     * Timeout for remote invocation in milliseconds.
     */
    protected Integer timeout;

    /**
     * 重试次数。由 {@link #setRetries} 更新，{@link #getRetries} 读取。
     *
     * Retry times for failed invocations.
     */
    protected Integer retries;

    /**
     * 由 {@link #setActives} 更新，{@link #getActives} 读取。
     *
     * Maximum concurrent invocations allowed.
     */
    protected Integer actives;

    /**
     * 负载均衡策略。由 {@link #setLoadbalance} 更新，{@link #getLoadbalance} 读取。
     *
     * Load balancing strategy for service invocation.
     */
    protected String loadbalance;

    /**
     * 异步。由 {@link #setAsync} 更新，{@link #isAsync} 读取。
     *
     * Enable asynchronous invocation. Note that it is unreliable asynchronous, ignoring return values and not blocking threads.
     */
    protected Boolean async;

    /**
     * 由 {@link #setSent} 更新，{@link #getSent} 读取。
     *
     * Acknowledge asynchronous-sent invocations.
     */
    protected Boolean sent;

    /**
     * 降级模拟。由 {@code setMock} 更新，{@link #getMock} 读取。
     *
     * Mock class name to be called when a service fails to execute. The mock doesn't support on the provider side,
     * and it is executed when a non-business exception occurs after a remote service call.
     */
    protected String mock;

    /**
     * 由 {@link #setMerger} 更新，{@link #getMerger} 读取。
     *
     * Merger for result data.
     */
    protected String merger;

    /**
     * 缓存。由 {@link #setCache} 更新，{@link #getCache} 读取。
     *
     * Cache provider for caching return results. available options: lru, threadlocal, jcache etc.
     */
    protected String cache;

    /**
     * 由 {@link #setValidation} 更新，{@link #getValidation} 读取。
     *
     * Enable JSR303 standard annotation validation for method parameters.
     */
    protected String validation;

    /**
     * 参数集合的索引，映射类型为 {@code Map<String, String>}。
     *
     * Customized parameters for configuration.
     */
    protected Map<String, String> parameters;

    /**
     * 由 {@link #setForks} 更新，{@link #getForks} 读取。
     *
     * Forks for forking cluster.
     */
    protected Integer forks;

    public AbstractMethodConfig() {}

    /**
     * 将 {@code moduleModel} 传给父类构造器。
     *
     * @param moduleModel 模块作用域模型
     */
    public AbstractMethodConfig(ModuleModel moduleModel) {
        super(moduleModel);
    }

    /**
     * 读取当前作用域模型。相关处理委托给 {@code super.getScopeModel}。
     *
     * @see org.apache.dubbo.config.AbstractConfig#getScopeModel
     */
    @Override
    @Transient
    public ModuleModel getScopeModel() {
        return (ModuleModel) super.getScopeModel();
    }

    /**
     * 读取默认模型。结果取自 {@code ApplicationModel.defaultModel().getDefaultModule()}。
     *
     * @see org.apache.dubbo.config.AbstractConfig#getDefaultModel
     */
    @Override
    @Transient
    protected ScopeModel getDefaultModel() {
        return ApplicationModel.defaultModel().getDefaultModule();
    }

    /**
     * 检查当前作用域模型。
     * {@code !(scopeModel instanceof ModuleModel)} 成立时抛出 {@code IllegalArgumentException}。
     *
     * @param scopeModel 当前作用域模型
     * @see org.apache.dubbo.config.AbstractConfig#checkScopeModel
     */
    @Override
    protected void checkScopeModel(ScopeModel scopeModel) {
        if (!(scopeModel instanceof ModuleModel)) {
            throw new IllegalArgumentException(
                    "Invalid scope model, expect to be a ModuleModel but got: " + scopeModel);
        }
    }

    /**
     * 读取模块配置管理器。结果取自 {@code getScopeModel().getConfigManager()}。
     *
     * @return 模块配置管理器
     */
    @Transient
    protected ModuleConfigManager getModuleConfigManager() {
        return getScopeModel().getConfigManager();
    }

    /**
     * 返回字段 {@code forks}。
     */
    public Integer getForks() {
        return forks;
    }

    /**
     * 将 {@code forks} 保存到字段 {@code forks}。
     */
    public void setForks(Integer forks) {
        this.forks = forks;
    }

    /**
     * 读取超时时间。
     *
     * @return 超时时间
     */
    public Integer getTimeout() {
        return timeout;
    }

    /**
     * 设置超时时间。
     *
     * @param timeout 超时时间
     */
    public void setTimeout(Integer timeout) {
        this.timeout = timeout;
    }

    /**
     * 读取重试次数。
     *
     * @return 重试次数
     */
    public Integer getRetries() {
        return retries;
    }

    /**
     * 设置重试次数。
     *
     * @param retries 重试次数
     */
    public void setRetries(Integer retries) {
        this.retries = retries;
    }

    /**
     * 读取负载均衡策略。
     *
     * @return 负载均衡策略
     */
    public String getLoadbalance() {
        return loadbalance;
    }

    /**
     * 设置负载均衡策略。
     *
     * @param loadbalance 负载均衡策略
     */
    public void setLoadbalance(String loadbalance) {
        this.loadbalance = loadbalance;
    }

    /**
     * 读取异步。
     *
     * @return 布尔结果
     */
    public Boolean isAsync() {
        return async;
    }

    /**
     * 设置异步。
     *
     * @param async 异步
     */
    public void setAsync(Boolean async) {
        this.async = async;
    }

    /**
     * 返回字段 {@code actives}。
     */
    public Integer getActives() {
        return actives;
    }

    /**
     * 将 {@code actives} 保存到字段 {@code actives}。
     */
    public void setActives(Integer actives) {
        this.actives = actives;
    }

    /**
     * 返回字段 {@code sent}。
     *
     * @return 布尔结果
     */
    public Boolean getSent() {
        return sent;
    }

    /**
     * 将 {@code sent} 保存到字段 {@code sent}。
     */
    public void setSent(Boolean sent) {
        this.sent = sent;
    }

    /**
     * 读取降级模拟。
     *
     * @return 降级模拟
     */
    @Parameter(escaped = true)
    public String getMock() {
        return mock;
    }

    /**
     * 设置降级模拟。
     *
     * @param mock 降级模拟
     */
    public void setMock(String mock) {
        this.mock = mock;
    }

    /**
     * 设置降级模拟。降级模拟为空时直接结束处理。
     *
     * Set the property "mock"
     *
     * @param mock the value of mock
     * @since 2.7.6
     * @deprecated use {@link #setMock(String)} instead
     */
    @Deprecated
    public void setMock(Object mock) {
        if (mock == null) {
            return;
        }
        this.setMock(String.valueOf(mock));
    }

    /**
     * 返回字段 {@code merger}。
     */
    public String getMerger() {
        return merger;
    }

    /**
     * 将 {@code merger} 保存到字段 {@code merger}。
     */
    public void setMerger(String merger) {
        this.merger = merger;
    }

    /**
     * 读取缓存。
     *
     * @return 缓存
     */
    public String getCache() {
        return cache;
    }

    /**
     * 设置缓存。
     *
     * @param cache 缓存
     */
    public void setCache(String cache) {
        this.cache = cache;
    }

    /**
     * 返回字段 {@code validation}。
     */
    public String getValidation() {
        return validation;
    }

    /**
     * 将 {@code validation} 保存到字段 {@code validation}。
     */
    public void setValidation(String validation) {
        this.validation = validation;
    }

    /**
     * 将 {@code Optional.ofNullable(this.parameters).orElseGet(HashMap::new)} 保存到字段 {@code parameters}。
     *
     * @return 参数集合
     */
    public Map<String, String> getParameters() {
        this.parameters = Optional.ofNullable(this.parameters).orElseGet(HashMap::new);
        return this.parameters;
    }

    /**
     * 设置参数集合。
     *
     * @param parameters 参数集合
     */
    public void setParameters(Map<String, String> parameters) {
        this.parameters = parameters;
    }
}
