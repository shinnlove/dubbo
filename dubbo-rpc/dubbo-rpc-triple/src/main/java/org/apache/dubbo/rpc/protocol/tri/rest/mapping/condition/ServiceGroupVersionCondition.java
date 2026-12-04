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
package org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition;

import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.rpc.protocol.tri.TripleConstants;
import org.apache.dubbo.rpc.protocol.tri.TripleHeaderEnum;
import org.apache.dubbo.rpc.protocol.tri.TripleProtocol;
import org.apache.dubbo.rpc.protocol.tri.rest.RestConstants;

import java.util.Objects;

/**
 * REST 请求到处理方法的映射中的 {@code ServiceGroupVersionCondition}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition} 的约定。
 */
public final class ServiceGroupVersionCondition implements Condition<ServiceGroupVersionCondition, HttpRequest> {

    /** 分组。 */
    private final String group;

    /** 版本。 */
    private final String version;

    /**
     * 构造时保存分组、版本。
     *
     * @param group 分组
     * @param version 版本
     */
    public ServiceGroupVersionCondition(String group, String version) {
        this.group = group;
        this.version = version;
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     *
     * @param other 比较对象
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition#combine
     */
    @Override
    public ServiceGroupVersionCondition combine(ServiceGroupVersionCondition other) {
        return this;
    }

    /**
     * {@code TripleProtocol.RESOLVE_FALLBACK_TO_DEFAULT} 成立时返回 {@code this}。
     * 其中读取首部的步骤交给 {@link #getHeader}。
     *
     * @param request 请求
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition#match
     */
    @Override
    public ServiceGroupVersionCondition match(HttpRequest request) {
        if (TripleProtocol.RESOLVE_FALLBACK_TO_DEFAULT) {
            return this;
        }

        String group = getHeader(request, TripleHeaderEnum.SERVICE_GROUP, RestConstants.HEADER_SERVICE_GROUP);
        if (!Objects.equals(group, this.group)) {
            return null;
        }

        String version = getHeader(request, TripleHeaderEnum.SERVICE_VERSION, RestConstants.HEADER_SERVICE_VERSION);
        if (!Objects.equals(version, this.version)) {
            return null;
        }

        return this;
    }

    /**
     * 按本类型的自然顺序与另一对象比较。
     * {@code !TripleProtocol.RESOLVE_FALLBACK_TO_DEFAULT} 成立时返回 {@code 0}。
     *
     * @param other 比较对象
     * @param request 请求
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition#compareTo
     */
    @Override
    public int compareTo(ServiceGroupVersionCondition other, HttpRequest request) {
        if (!TripleProtocol.RESOLVE_FALLBACK_TO_DEFAULT) {
            return 0;
        }

        String group = getHeader(request, TripleHeaderEnum.SERVICE_GROUP, RestConstants.HEADER_SERVICE_GROUP);
        String version = getHeader(request, TripleHeaderEnum.SERVICE_VERSION, RestConstants.HEADER_SERVICE_VERSION);
        return getMatchLevel(other, group, version) - getMatchLevel(this, group, version);
    }

    /**
     * 读取首部。相关处理委托给 {@code request.header}。
     *
     * @param request 请求
     * @param key 键
     * @return 首部
     */
    private static String getHeader(HttpRequest request, TripleHeaderEnum en, String key) {
        String value = request.header(en.getKey());
        if (value == null) {
            value = request.header(key);
        }
        return value;
    }

    /**
     * 读取匹配级别。
     *
     * @param group 分组
     * @param version 版本
     * @return 匹配级别
     */
    private static int getMatchLevel(ServiceGroupVersionCondition condition, String group, String version) {
        if (Objects.equals(group, condition.group)) {
            if (Objects.equals(version, condition.version)) {
                return 9;
            }
            if (Objects.equals(TripleConstants.DEFAULT_VERSION, condition.version)) {
                return 8;
            }
            return group == null ? 5 : 7;
        } else {
            if (Objects.equals(version, condition.version)) {
                return 6;
            }
            if (Objects.equals(TripleConstants.DEFAULT_VERSION, condition.version)) {
                return 4;
            }
            return 3;
        }
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Objects.hash(group, version)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(group, version);
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == obj} 成立时返回 {@code true}。
     *
     * @param obj 对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || obj.getClass() != ServiceGroupVersionCondition.class) {
            return false;
        }
        ServiceGroupVersionCondition other = (ServiceGroupVersionCondition) obj;
        return Objects.equals(group, other.group) && Objects.equals(version, other.version);
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "ServiceVersionCondition{group='" + group + "', version='" + version + "'}";
    }
}
