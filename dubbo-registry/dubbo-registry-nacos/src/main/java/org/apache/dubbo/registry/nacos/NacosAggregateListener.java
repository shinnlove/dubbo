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
package org.apache.dubbo.registry.nacos;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.ConcurrentHashSet;
import org.apache.dubbo.registry.NotifyListener;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.alibaba.nacos.api.naming.pojo.Instance;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.REGISTRY_NACOS_SUB_LEGACY;

/**
 * Nacos 注册与订阅中的监听器。内部持有 {@code notifyListener}。
 */
public class NacosAggregateListener {
    /** 记录 NacosAggregateListener 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(NacosAggregateListener.class);

    /** 地址通知监听器。保存 {@link #getNotifyListener} 返回的值。 */
    private final NotifyListener notifyListener;

    /** 应用服务名集合。保存 {@link #getServiceNames} 返回的值。 */
    private final Set<String> serviceNames = new ConcurrentHashSet<>();

    /** 服务实例集合的索引，映射类型为 {@code Map<String, List<Instance>>}。 */
    private final Map<String, List<Instance>> serviceInstances = new ConcurrentHashMap<>();

    /** 由 {@link #saveAndAggregateAllInstances} 原子更新的{@code AtomicBoolean}。 */
    private final AtomicBoolean warned = new AtomicBoolean(false);

    private static final Pattern SPLITTED_PATTERN = Pattern.compile(".*:.*:.*:.*");

    /**
     * 构造时保存地址通知监听器。
     *
     * @param notifyListener 地址通知监听器
     */
    public NacosAggregateListener(NotifyListener notifyListener) {
        this.notifyListener = notifyListener;
    }

    /**
     * 内部调用 {@link #isLegacyName}。
     *
     * @param serviceName 服务名
     * @param instances 实例集合
     */
    public List<Instance> saveAndAggregateAllInstances(String serviceName, List<Instance> instances) {
        serviceNames.add(serviceName);
        if (instances == null) {
            serviceInstances.remove(serviceName);
        } else {
            serviceInstances.put(serviceName, instances);
        }
        if (isLegacyName(serviceName)
                && instances != null
                && !instances.isEmpty()
                && warned.compareAndSet(false, true)) {
            logger.error(
                    REGISTRY_NACOS_SUB_LEGACY,
                    "",
                    "",
                    "Received not empty notification for legacy service name: " + serviceName + ", " + "instances: ["
                            + instances.stream().map(Instance::getIp).collect(Collectors.joining(" ,")) + "]. "
                            + "Please upgrade these Dubbo client(lower than 2.7.3) to the latest version. "
                            + "Dubbo will remove the support for legacy service name in the future.");
        }
        return serviceInstances.values().stream().flatMap(List::stream).collect(Collectors.toList());
    }

    /**
     * 检查当前状态。判定条件为 {@code !SPLITTED_PATTERN.matcher(serviceName).matches()}。
     *
     * @param serviceName 服务名
     * @return 条件是否成立
     */
    private static boolean isLegacyName(String serviceName) {
        return !SPLITTED_PATTERN.matcher(serviceName).matches();
    }

    /**
     * 读取地址通知监听器。
     *
     * @return 地址通知监听器
     */
    public NotifyListener getNotifyListener() {
        return notifyListener;
    }

    /**
     * 读取应用服务名集合。
     *
     * @return 应用服务名集合
     */
    public Set<String> getServiceNames() {
        return serviceNames;
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == o} 成立时返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        NacosAggregateListener that = (NacosAggregateListener) o;
        return Objects.equals(notifyListener, that.notifyListener)
                && Objects.equals(serviceNames, that.serviceNames)
                && Objects.equals(serviceInstances, that.serviceInstances);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Objects.hash(notifyListener)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(notifyListener);
    }
}
