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
package org.apache.dubbo.rpc.cluster.router.script.config.model;

import org.apache.dubbo.rpc.cluster.router.AbstractRouterRule;

import java.util.Map;

import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

/**
 * 消费者的候选地址路由中的 {@code ScriptRule}。
 * 承接 {@link org.apache.dubbo.rpc.cluster.router.AbstractRouterRule} 的约定。
 * 主要处理入口为 {@code parse}。
 */
public class ScriptRule extends AbstractRouterRule {
    /** 参数键，取值为 {@code "type"}。 */
    private static final String TYPE_KEY = "type";

    /** 参数键，取值为 {@code "script"}。 */
    private static final String SCRIPT_KEY = "script";

    /** 类型。由 {@link #setType} 更新，{@link #getType} 读取。 */
    private String type;

    /** 由 {@link #setScript} 更新，{@link #getScript} 读取。 */
    private String script;

    /**
     * 相关处理委托给 {@code rule.setRawRule}。
     *
     * @param rawRule 原始内容规则
     */
    public static ScriptRule parse(String rawRule) {
        Yaml yaml = new Yaml(new SafeConstructor(new LoaderOptions()));
        Map<String, Object> map = yaml.load(rawRule);

        ScriptRule rule = new ScriptRule();
        rule.parseFromMap0(map);
        rule.setRawRule(rawRule);

        Object rawType = map.get(TYPE_KEY);
        if (rawType != null) {
            rule.setType((String) rawType);
        }

        Object rawScript = map.get(SCRIPT_KEY);
        if (rawScript != null) {
            rule.setScript((String) rawScript);
        } else {
            rule.setValid(false);
        }

        return rule;
    }

    /**
     * 读取类型。
     *
     * @return 类型
     */
    public String getType() {
        return type;
    }

    /**
     * 设置类型。
     *
     * @param type 类型
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * 返回字段 {@code script}。
     */
    public String getScript() {
        return script;
    }

    /**
     * 将 {@code script} 保存到字段 {@code script}。
     */
    public void setScript(String script) {
        this.script = script;
    }
}
