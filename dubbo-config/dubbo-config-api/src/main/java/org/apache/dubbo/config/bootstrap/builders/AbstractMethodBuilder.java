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
import org.apache.dubbo.config.AbstractMethodConfig;

import java.util.Map;

/**
 * Dubbo 启动配置中的构建器。
 * 承接 {@link org.apache.dubbo.config.bootstrap.builders.AbstractBuilder} 的约定。
 *
 * AbstractBuilder
 *
 * @since 2.7
 */
public abstract class AbstractMethodBuilder<T extends AbstractMethodConfig, B extends AbstractMethodBuilder<T, B>>
        extends AbstractBuilder<T, B> {
    /**
     * 超时时间。由 {@link #timeout} 更新的状态。
     *
     * The timeout for remote invocation in milliseconds
     */
    protected Integer timeout;

    /**
     * 重试次数。由 {@link #retries} 更新的状态。
     *
     * The retry times
     */
    protected Integer retries;

    /**
     * 由 {@link #actives} 更新的状态。
     *
     * max concurrent invocations
     */
    protected Integer actives;

    /**
     * 负载均衡策略。由 {@link #loadbalance} 更新的状态。
     *
     * The load balance
     */
    protected String loadbalance;

    /**
     * 异步。由 {@link #async} 更新的状态。
     *
     * Whether to async
     * note that: it is an unreliable asynchronism that ignores return values and does not block threads.
     */
    protected Boolean async;

    /**
     * 由 {@link #sent} 更新的状态。
     *
     * Whether to ack async-sent
     */
    protected Boolean sent;

    /**
     * 降级模拟。由 {@code mock} 更新的状态。
     *
     * The name of mock class which gets called when a service fails to execute
     *
     * note that: the mock doesn't support on the provider side，and the mock is executed when a non-business exception
     * occurs after a remote service call
     */
    protected String mock;

    /**
     * 由 {@link #merger} 更新的状态。
     *
     * Merger
     */
    protected String merger;

    /**
     * 缓存。由 {@link #cache} 更新的状态。
     *
     * Cache the return result with the call parameter as key, the following options are available: lru, threadlocal,
     * jcache, etc.
     */
    protected String cache;

    /**
     * 由 {@link #validation} 更新的状态。
     *
     * Whether JSR303 standard annotation validation is enabled or not, if enabled, annotations on method parameters will
     * be validated
     */
    protected String validation;

    /**
     * 参数集合的索引，映射类型为 {@code Map<String, String>}。
     *
     * The customized parameters
     */
    protected Map<String, String> parameters;

    /**
     * 由 {@link #forks} 更新的状态。
     *
     * Forks for forking cluster
     */
    protected Integer forks;

    /**
     * 设置超时时间。
     *
     * @param timeout 超时时间
     */
    public B timeout(Integer timeout) {
        this.timeout = timeout;
        return getThis();
    }

    /**
     * 设置重试次数。
     *
     * @param retries 重试次数
     */
    public B retries(Integer retries) {
        this.retries = retries;
        return getThis();
    }

    /**
     * 将 {@code actives} 保存到字段 {@code actives}。
     */
    public B actives(Integer actives) {
        this.actives = actives;
        return getThis();
    }

    /**
     * 设置负载均衡策略。
     *
     * @param loadbalance 负载均衡策略
     */
    public B loadbalance(String loadbalance) {
        this.loadbalance = loadbalance;
        return getThis();
    }

    /**
     * 设置异步。
     *
     * @param async 异步
     */
    public B async(Boolean async) {
        this.async = async;
        return getThis();
    }

    /**
     * 将 {@code sent} 保存到字段 {@code sent}。
     */
    public B sent(Boolean sent) {
        this.sent = sent;
        return getThis();
    }

    /**
     * 设置降级模拟。
     *
     * @param mock 降级模拟
     */
    public B mock(String mock) {
        this.mock = mock;
        return getThis();
    }

    /**
     * 返回路径中使用 {@code getThis()} 作为结果。
     *
     * @param mock 降级模拟
     */
    public B mock(Boolean mock) {
        if (mock != null) {
            this.mock = mock.toString();
        } else {
            this.mock = null;
        }
        return getThis();
    }

    /**
     * 将 {@code merger} 保存到字段 {@code merger}。
     */
    public B merger(String merger) {
        this.merger = merger;
        return getThis();
    }

    /**
     * 设置缓存。
     *
     * @param cache 缓存
     */
    public B cache(String cache) {
        this.cache = cache;
        return getThis();
    }

    /**
     * 将 {@code validation} 保存到字段 {@code validation}。
     */
    public B validation(String validation) {
        this.validation = validation;
        return getThis();
    }

    /**
     * 将 {@code appendParameters(parameters, appendParameters)} 保存到字段 {@code parameters}。
     */
    public B appendParameters(Map<String, String> appendParameters) {
        this.parameters = appendParameters(parameters, appendParameters);
        return getThis();
    }

    /**
     * 将 {@code appendParameter(parameters, key, value)} 保存到字段 {@code parameters}。
     *
     * @param key 键
     * @param value 值
     */
    public B appendParameter(String key, String value) {
        this.parameters = appendParameter(parameters, key, value);
        return getThis();
    }

    /**
     * 将 {@code forks} 保存到字段 {@code forks}。
     */
    public B forks(Integer forks) {
        this.forks = forks;
        return getThis();
    }

    /**
     * 相关处理委托给 {@code instance.setActives}。
     *
     * @param instance 实例
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder
     */
    @Override
    @SuppressWarnings("unchecked")
    public void build(T instance) {
        super.build(instance);

        if (actives != null) {
            instance.setActives(actives);
        }
        if (async != null) {
            instance.setAsync(async);
        }
        if (!StringUtils.isEmpty(cache)) {
            instance.setCache(cache);
        }
        if (forks != null) {
            instance.setForks(forks);
        }
        if (!StringUtils.isEmpty(loadbalance)) {
            instance.setLoadbalance(loadbalance);
        }
        if (!StringUtils.isEmpty(merger)) {
            instance.setMerger(merger);
        }
        if (!StringUtils.isEmpty(mock)) {
            instance.setMock(mock);
        }
        if (retries != null) {
            instance.setRetries(retries);
        }
        if (sent != null) {
            instance.setSent(sent);
        }
        if (timeout != null) {
            instance.setTimeout(timeout);
        }
        if (!StringUtils.isEmpty(validation)) {
            instance.setValidation(validation);
        }
        if (parameters != null) {
            instance.setParameters(parameters);
        }
    }
}
