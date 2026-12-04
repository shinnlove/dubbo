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
package org.apache.dubbo.common.config.configcenter;

import java.util.EventObject;
import java.util.Objects;

/**
 * Dubbo 配置中的 {@code ConfigChangedEvent}。承接 {@code EventObject} 的约定。
 *
 * An event raised when the config changed, immutable.
 *
 * @see ConfigChangeType
 */
public class ConfigChangedEvent extends EventObject {

    /** 键。保存 {@link #getKey} 返回的值。 */
    private final String key;

    /** 分组。保存 {@link #getGroup} 返回的值。 */
    private final String group;

    /** 内容。保存 {@link #getContent} 返回的值。 */
    private final String content;

    /** 变更类型。保存 {@link #getChangeType} 返回的值。 */
    private final ConfigChangeType changeType;

    /**
     * 沿用本类的构造流程，以 {@code key, group, content, ConfigChangeType.MODIFIED} 作为委托参数。
     *
     * @param key 键
     * @param group 分组
     * @param content 内容
     */
    public ConfigChangedEvent(String key, String group, String content) {
        this(key, group, content, ConfigChangeType.MODIFIED);
    }

    /**
     * 构造时保存键、分组、内容。
     *
     * @param key 键
     * @param group 分组
     * @param content 内容
     * @param changeType 变更类型
     */
    public ConfigChangedEvent(String key, String group, String content, ConfigChangeType changeType) {
        super(key + "," + group);
        this.key = key;
        this.group = group;
        this.content = content;
        this.changeType = changeType;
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
     * 读取分组。
     *
     * @return 分组
     */
    public String getGroup() {
        return group;
    }

    /**
     * 读取内容。
     *
     * @return 内容
     */
    public String getContent() {
        return content;
    }

    /**
     * 读取变更类型。
     *
     * @return 变更类型
     */
    public ConfigChangeType getChangeType() {
        return changeType;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "ConfigChangedEvent{" + "key='"
                + key + '\'' + ", group='"
                + group + '\'' + ", content='"
                + content + '\'' + ", changeType="
                + changeType + "} "
                + super.toString();
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ConfigChangedEvent)) {
            return false;
        }
        ConfigChangedEvent that = (ConfigChangedEvent) o;
        return Objects.equals(getKey(), that.getKey())
                && Objects.equals(getGroup(), that.getGroup())
                && Objects.equals(getContent(), that.getContent())
                && getChangeType() == that.getChangeType();
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(getKey(), getGroup(), getContent(), getChangeType())}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(getKey(), getGroup(), getContent(), getChangeType());
    }
}
