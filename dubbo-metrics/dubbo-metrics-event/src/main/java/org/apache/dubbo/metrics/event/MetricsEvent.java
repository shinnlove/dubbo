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
package org.apache.dubbo.metrics.event;

import org.apache.dubbo.common.beans.factory.ScopeBeanFactory;
import org.apache.dubbo.metrics.exception.MetricsNeverHappenException;
import org.apache.dubbo.metrics.model.key.TypeWrapper;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * 保存运行指标采集所需的来源、可用状态、类型包装器。
 *
 * BaseMetricsEvent.
 */
public abstract class MetricsEvent {

    /**
     * 来源。保存 {@link #getSource} 返回的值。
     *
     * Metric object. (eg. MethodMetric)
     */
    protected final transient ApplicationModel source;

    /** 可用状态。由 {@link #setAvailable} 更新，{@link #isAvailable} 读取。 */
    private boolean available = true;

    /** 类型包装器。保存 {@link #getTypeWrapper} 返回的值。 */
    private final TypeWrapper typeWrapper;

    /** 应用名称。保存 {@link #appName} 返回的值。 */
    private final String appName;

    /** 保存 {@link #getMetricsEventMulticaster} 返回的值。 */
    private final MetricsEventMulticaster metricsEventMulticaster;

    /** 调用附加信息的索引，映射类型为 {@code Map<String, Object>}。 */
    private final Map<String, Object> attachments = new IdentityHashMap<>(8);

    /**
     * 沿用本类的构造流程，以 {@code source, null, null, typeWrapper} 作为委托参数。
     *
     * @param source 来源
     * @param typeWrapper 类型包装器
     */
    public MetricsEvent(ApplicationModel source, TypeWrapper typeWrapper) {
        this(source, null, null, typeWrapper);
    }

    /**
     * 构造时保存类型包装器。
     *
     * @param source 来源
     * @param appName 应用名称
     * @param typeWrapper 类型包装器
     */
    public MetricsEvent(
            ApplicationModel source,
            String appName,
            MetricsEventMulticaster metricsEventMulticaster,
            TypeWrapper typeWrapper) {
        this.typeWrapper = typeWrapper;
        if (source == null) {
            this.source = ApplicationModel.defaultModel();
            // Appears only in unit tests
            this.available = false;
        } else {
            this.source = source;
        }
        if (metricsEventMulticaster == null) {
            if (this.source.isDestroyed()) {
                this.metricsEventMulticaster = null;
            } else {
                ScopeBeanFactory beanFactory = this.source.getBeanFactory();
                if (beanFactory.isDestroyed()) {
                    this.metricsEventMulticaster = null;
                } else {
                    MetricsEventMulticaster dispatcher = beanFactory.getBean(MetricsEventMulticaster.class);
                    this.metricsEventMulticaster = dispatcher;
                }
            }
        } else {
            this.metricsEventMulticaster = metricsEventMulticaster;
        }
        if (appName == null) {
            this.appName = this.source.tryGetApplicationName();
        } else {
            this.appName = appName;
        }
    }

    /**
     * 读取调用附加项值。键为空时抛出 {@code MetricsNeverHappenException}。
     *
     * @param key 键
     * @return 调用附加项值
     */
    @SuppressWarnings("unchecked")
    public <T> T getAttachmentValue(String key) {
        if (key == null) {
            throw new MetricsNeverHappenException("Attachment key is null");
        }
        return (T) attachments.get(key);
    }

    /**
     * 读取调用附加信息。结果取自 {@code Collections.unmodifiableMap(attachments)}。
     *
     * @return 调用附加信息
     */
    public Map<String, Object> getAttachments() {
        return Collections.unmodifiableMap(attachments);
    }

    /**
     * 写入调用附加项。具体调用 {@code attachments.put(key, value)}。
     *
     * @param key 键
     * @param value 值
     */
    public void putAttachment(String key, Object value) {
        attachments.put(key, value);
    }

    /**
     * 写入调用附加信息。具体调用 {@code this.attachments.putAll(attachments)}。
     *
     * @param attachments 调用附加信息
     */
    public void putAttachments(Map<String, String> attachments) {
        this.attachments.putAll(attachments);
    }

    /**
     * 设置可用状态。
     *
     * @param available 可用状态
     */
    public void setAvailable(boolean available) {
        this.available = available;
    }

    /**
     * 读取可用状态。
     *
     * @return 条件是否成立
     */
    public boolean isAvailable() {
        return available;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    public void customAfterPost(Object postResult) {}

    /**
     * 读取来源。
     *
     * @return 来源
     */
    public ApplicationModel getSource() {
        return source;
    }

    /**
     * 返回字段 {@code metricsEventMulticaster}。
     */
    public MetricsEventMulticaster getMetricsEventMulticaster() {
        return metricsEventMulticaster;
    }

    /**
     * 读取应用名称。
     */
    public String appName() {
        return appName;
    }

    /**
     * 读取类型包装器。
     *
     * @return 类型包装器
     */
    public TypeWrapper getTypeWrapper() {
        return typeWrapper;
    }

    /**
     * 检查当前状态。判定条件为 {@code typeWrapper.isAssignableFrom(type)}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    public boolean isAssignableFrom(Object type) {
        return typeWrapper.isAssignableFrom(type);
    }

    /**
     * 转换为字符串。
     */
    public String toString() {
        return getClass().getName() + "[source=" + source + "]";
    }

    /**
     * 运行指标采集使用的枚举。
     * 可选值包括 {@code TOTAL}、{@code SUCCEED}、{@code BUSINESS_FAILED}、{@code REQUEST_TIMEOUT}。
     */
    public enum Type {
        TOTAL("TOTAL_%s"),
        SUCCEED("SUCCEED_%s"),
        BUSINESS_FAILED("BUSINESS_FAILED_%s"),
        /** 请求超时时间的取值为 {@code ("REQUEST_TIMEOUT_%s")}。 */
        REQUEST_TIMEOUT("REQUEST_TIMEOUT_%s"),
        /** 请求上限的取值为 {@code ("REQUEST_LIMIT_%s")}。 */
        REQUEST_LIMIT("REQUEST_LIMIT_%s"),
        PROCESSING("PROCESSING_%s"),
        UNKNOWN_FAILED("UNKNOWN_FAILED_%s"),
        TOTAL_FAILED("TOTAL_FAILED_%s"),
        APPLICATION_INFO("APPLICATION_INFO_%s"),
        NETWORK_EXCEPTION("NETWORK_EXCEPTION_%s"),
        SERVICE_UNAVAILABLE("SERVICE_UNAVAILABLE_%s"),
        CODEC_EXCEPTION("CODEC_EXCEPTION_%s"),
        NO_INVOKER_AVAILABLE("NO_INVOKER_AVAILABLE_%s"),
        ;

        /** 名称。保存 {@link #getName} 返回的值。 */
        private final String name;

        /**
         * 读取名称。
         *
         * @return 名称
         */
        public final String getName() {
            return this.name;
        }

        /**
         * 结果取自 {@code String.format(name, type)}。
         *
         * @param type 类型
         */
        public final String getNameByType(String type) {
            return String.format(name, type);
        }

        /**
         * 构造时保存名称。
         *
         * @param name 名称
         */
        Type(String name) {
            this.name = name;
        }
    }
}
