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
package org.apache.dubbo.rpc.cluster.router.tag.model;

import org.apache.dubbo.rpc.cluster.router.mesh.rule.virtualservice.match.StringMatch;

/**
 * 保存消费者的候选地址路由所需的键、值。
 */
public class ParamMatch {
    /** 键。由 {@link #setKey} 更新，{@link #getKey} 读取。 */
    private String key;

    /** 值。由 {@link #setValue} 更新，{@link #getValue} 读取。 */
    private StringMatch value;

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
     * 读取值。
     *
     * @return 值
     */
    public StringMatch getValue() {
        return value;
    }

    /**
     * 设置值。
     *
     * @param value 值
     */
    public void setValue(StringMatch value) {
        this.value = value;
    }

    /**
     * 判断匹配条件是否成立。
     * {@code getValue() != null} 成立时返回 {@code getValue().isMatch(input)}。
     *
     * @param input 输入
     * @return 条件是否成立
     */
    public boolean isMatch(String input) {
        if (getValue() != null) {
            return getValue().isMatch(input);
        }
        return false;
    }
}
