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
package org.apache.dubbo.rpc.cluster.router;

import java.util.Map;

import static org.apache.dubbo.rpc.cluster.Constants.CONFIG_VERSION_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.DYNAMIC_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.ENABLED_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.FORCE_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.KEY_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.PRIORITY_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.RAW_RULE_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.RUNTIME_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.SCOPE_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.VALID_KEY;

/**
 * 保存消费者的候选地址路由所需的原始内容规则、运行时、{@code force}。相关操作从 {@code parseFromMap0} 进入。
 *
 * TODO Extract more code here if necessary
 */
public abstract class AbstractRouterRule {
    /** 原始内容规则。由 {@link #setRawRule} 更新，{@link #getRawRule} 读取。 */
    private String rawRule;

    /** 运行时。由 {@link #setRuntime} 更新，{@link #isRuntime} 读取。 */
    private boolean runtime = true;

    /** 由 {@link #setForce} 更新，{@link #isForce} 读取。 */
    private boolean force = false;

    /** 有效。由 {@link #setValid} 更新，{@link #isValid} 读取。 */
    private boolean valid = true;

    /** 启用标志。由 {@link #setEnabled} 更新，{@link #isEnabled} 读取。 */
    private boolean enabled = true;

    /** 优先级。由 {@link #setPriority} 更新，{@link #getPriority} 读取。 */
    private int priority;

    /** 动态。由 {@link #setDynamic} 更新，{@link #isDynamic} 读取。 */
    private boolean dynamic = false;

    /** 版本。由 {@link #setVersion} 更新，{@link #getVersion} 读取。 */
    private String version;

    /** 作用域。由 {@link #setScope} 更新，{@link #getScope} 读取。 */
    private String scope;

    /** 键。由 {@link #setKey} 更新，{@link #getKey} 读取。 */
    private String key;

    /**
     * 其中设置原始内容规则的步骤交给 {@link #setRawRule}。
     *
     * @param map 映射表
     */
    protected void parseFromMap0(Map<String, Object> map) {
        setRawRule((String) map.get(RAW_RULE_KEY));

        Object runtime = map.get(RUNTIME_KEY);
        if (runtime != null) {
            setRuntime(Boolean.parseBoolean(runtime.toString()));
        }

        Object force = map.get(FORCE_KEY);
        if (force != null) {
            setForce(Boolean.parseBoolean(force.toString()));
        }

        Object valid = map.get(VALID_KEY);
        if (valid != null) {
            setValid(Boolean.parseBoolean(valid.toString()));
        }

        Object enabled = map.get(ENABLED_KEY);
        if (enabled != null) {
            setEnabled(Boolean.parseBoolean(enabled.toString()));
        }

        Object priority = map.get(PRIORITY_KEY);
        if (priority != null) {
            setPriority(Integer.parseInt(priority.toString()));
        }

        Object dynamic = map.get(DYNAMIC_KEY);
        if (dynamic != null) {
            setDynamic(Boolean.parseBoolean(dynamic.toString()));
        }

        setScope((String) map.get(SCOPE_KEY));
        setKey((String) map.get(KEY_KEY));
        setVersion((String) map.get(CONFIG_VERSION_KEY));
    }

    /**
     * 读取原始内容规则。
     *
     * @return 原始内容规则
     */
    public String getRawRule() {
        return rawRule;
    }

    /**
     * 设置原始内容规则。
     *
     * @param rawRule 原始内容规则
     */
    public void setRawRule(String rawRule) {
        this.rawRule = rawRule;
    }

    /**
     * 读取运行时。
     *
     * @return 条件是否成立
     */
    public boolean isRuntime() {
        return runtime;
    }

    /**
     * 设置运行时。
     *
     * @param runtime 运行时
     */
    public void setRuntime(boolean runtime) {
        this.runtime = runtime;
    }

    /**
     * 返回字段 {@code force}。
     *
     * @return 条件是否成立
     */
    public boolean isForce() {
        return force;
    }

    /**
     * 将 {@code force} 保存到字段 {@code force}。
     */
    public void setForce(boolean force) {
        this.force = force;
    }

    /**
     * 读取有效。
     *
     * @return 条件是否成立
     */
    public boolean isValid() {
        return valid;
    }

    /**
     * 设置有效。
     *
     * @param valid 有效
     */
    public void setValid(boolean valid) {
        this.valid = valid;
    }

    /**
     * 读取启用标志。
     *
     * @return 条件是否成立
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * 设置启用标志。
     *
     * @param enabled 启用标志
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 读取优先级。
     *
     * @return 优先级
     */
    public int getPriority() {
        return priority;
    }

    /**
     * 设置优先级。
     *
     * @param priority 优先级
     */
    public void setPriority(int priority) {
        this.priority = priority;
    }

    /**
     * 读取动态。
     *
     * @return 条件是否成立
     */
    public boolean isDynamic() {
        return dynamic;
    }

    /**
     * 设置动态。
     *
     * @param dynamic 动态
     */
    public void setDynamic(boolean dynamic) {
        this.dynamic = dynamic;
    }

    /**
     * 读取作用域。
     *
     * @return 作用域
     */
    public String getScope() {
        return scope;
    }

    /**
     * 设置作用域。
     *
     * @param scope 作用域
     */
    public void setScope(String scope) {
        this.scope = scope;
    }

    /**
     * 读取键。
     *
     * @return 键
     */
    public String getKey() {
        return key;
    }

    /**
     * 设置键。
     *
     * @param key 键
     */
    public void setKey(String key) {
        this.key = key;
    }

    /**
     * 读取版本。
     *
     * @return 版本
     */
    public String getVersion() {
        return version;
    }

    /**
     * 设置版本。
     *
     * @param version 版本
     */
    public void setVersion(String version) {
        this.version = version;
    }
}
