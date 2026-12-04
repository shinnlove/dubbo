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
package org.apache.dubbo.rpc.cluster.configurator.parser.model;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.cluster.router.mesh.rule.virtualservice.match.StringMatch;

/**
 * 保存消费端集群调用所需的键、值。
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
     * 判断匹配条件是否成立。{@code key == null || value == null} 成立时返回 {@code false}。
     *
     * @param url 本次操作使用的 URL
     * @return 条件是否成立
     */
    public boolean isMatch(URL url) {
        if (key == null || value == null) {
            return false;
        }

        String input = url.getParameter(key);
        return value.isMatch(input);
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "ParamMatch{" + "key='" + key + '\'' + ", value='" + value + '\'' + '}';
    }
}
