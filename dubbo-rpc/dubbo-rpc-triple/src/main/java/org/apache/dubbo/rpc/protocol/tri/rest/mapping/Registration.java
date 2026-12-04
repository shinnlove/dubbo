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
package org.apache.dubbo.rpc.protocol.tri.rest.mapping;

import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.HandlerMeta;

import java.util.Collections;
import java.util.Objects;

/**
 * 保存REST 请求到处理方法的映射所需的映射、{@code meta}。
 */
public final class Registration {

    /** 映射。保存 {@link #getMapping} 返回的值。 */
    private final RequestMapping mapping;

    /** 保存 {@link #getMeta} 返回的值。 */
    private final HandlerMeta meta;

    /**
     * 构造时保存映射、{@code meta}。
     *
     * @param mapping 映射
     */
    public Registration(RequestMapping mapping, HandlerMeta meta) {
        this.mapping = mapping;
        this.meta = meta;
    }

    /**
     * 读取映射。
     *
     * @return 映射
     */
    public RequestMapping getMapping() {
        return mapping;
    }

    /**
     * 返回字段 {@code meta}。
     */
    public HandlerMeta getMeta() {
        return meta;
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
        if (obj == null || obj.getClass() != Registration.class) {
            return false;
        }
        return mapping.equals(((Registration) obj).mapping);
    }

    /**
     * {@code mapping == otherMapping} 成立时返回 {@code true}。
     * 相关处理委托给 {@code other.getMapping}。
     *
     * @param other 比较对象
     * @return 条件是否成立
     */
    public boolean isMappingOverlap(Registration other) {
        RequestMapping otherMapping = other.getMapping();
        if (mapping == otherMapping) {
            return true;
        }
        return (mapping.getMethodsCondition() == null
                        || otherMapping.getMethodsCondition() == null
                        || !Collections.disjoint(
                                mapping.getMethodsCondition().getMethods(),
                                otherMapping.getMethodsCondition().getMethods()))
                && Objects.equals(mapping.getParamsCondition(), otherMapping.getParamsCondition())
                && Objects.equals(mapping.getHeadersCondition(), otherMapping.getHeadersCondition())
                && Objects.equals(mapping.getConsumesCondition(), otherMapping.getConsumesCondition())
                && Objects.equals(mapping.getProducesCondition(), otherMapping.getProducesCondition())
                && Objects.equals(mapping.getCustomCondition(), otherMapping.getCustomCondition())
                && Objects.equals(mapping.getSig(), otherMapping.getSig());
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code mapping.hashCode()}。
     */
    @Override
    public int hashCode() {
        return mapping.hashCode();
    }

    /**
     * 转换为字符串。相关处理委托给 {@code meta.getMethod}。
     */
    @Override
    public String toString() {
        return "Registration{mapping=" + mapping + ", method=" + meta.getMethod() + '}';
    }
}
