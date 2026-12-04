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
package org.apache.dubbo.configcenter.support.zookeeper;

import org.apache.dubbo.common.config.configcenter.ConfigChangeType;
import org.apache.dubbo.common.config.configcenter.ConfigChangedEvent;
import org.apache.dubbo.common.config.configcenter.ConfigurationListener;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.metrics.config.event.ConfigCenterEvent;
import org.apache.dubbo.metrics.event.MetricsEventBus;
import org.apache.dubbo.remoting.zookeeper.curator5.DataListener;
import org.apache.dubbo.remoting.zookeeper.curator5.EventType;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

import static org.apache.dubbo.metrics.MetricsConstants.SELF_INCREMENT_SIZE;

/**
 * Dubbo 配置中的监听器。
 * 承接 {@link org.apache.dubbo.remoting.zookeeper.curator5.DataListener} 的约定。
 *
 * one path has multi configurationListeners
 */
public class ZookeeperDataListener implements DataListener {

    /** 路径。 */
    private String path;

    /** 键。 */
    private String key;

    /** 分组。 */
    private String group;

    /** 监听器集合。保存 {@link #getListeners} 返回的值。 */
    private Set<ConfigurationListener> listeners;

    /** 应用作用域模型。 */
    private ApplicationModel applicationModel;

    /**
     * 构造时保存路径、键、分组。
     *
     * @param path 路径
     * @param key 键
     * @param group 分组
     * @param applicationModel 应用作用域模型
     */
    public ZookeeperDataListener(String path, String key, String group, ApplicationModel applicationModel) {
        this.path = path;
        this.key = key;
        this.group = group;
        this.listeners = new CopyOnWriteArraySet<>();
        this.applicationModel = applicationModel;
    }

    /**
     * 添加监听器。具体调用 {@code listeners.add(configurationListener)}。
     *
     * @param configurationListener 配置监听器
     */
    public void addListener(ConfigurationListener configurationListener) {
        listeners.add(configurationListener);
    }

    /**
     * 移除监听器。具体调用 {@code listeners.remove(configurationListener)}。
     *
     * @param configurationListener 配置监听器
     */
    public void removeListener(ConfigurationListener configurationListener) {
        listeners.remove(configurationListener);
    }

    /**
     * 读取监听器集合。
     *
     * @return 监听器集合
     */
    public Set<ConfigurationListener> getListeners() {
        return listeners;
    }

    /**
     * {@code !this.path.equals(path)} 成立时直接结束处理。
     * 相关处理委托给 {@code MetricsEventBus.publish}。
     *
     * @param path 路径
     * @param value 值
     * @param eventType 事件类型
     * @see org.apache.dubbo.remoting.zookeeper.curator5.DataListener#dataChanged
     */
    @Override
    public void dataChanged(String path, Object value, EventType eventType) {
        if (!this.path.equals(path)) {
            return;
        }
        ConfigChangeType changeType;
        if (EventType.NodeCreated.equals(eventType)) {
            changeType = ConfigChangeType.ADDED;
        } else if (value == null) {
            changeType = ConfigChangeType.DELETED;
        } else {
            changeType = ConfigChangeType.MODIFIED;
        }
        ConfigChangedEvent configChangeEvent = new ConfigChangedEvent(key, group, (String) value, changeType);
        if (CollectionUtils.isNotEmpty(listeners)) {
            listeners.forEach(listener -> listener.process(configChangeEvent));
        }

        MetricsEventBus.publish(ConfigCenterEvent.toChangeEvent(
                applicationModel,
                configChangeEvent.getKey(),
                configChangeEvent.getGroup(),
                ConfigCenterEvent.ZK_PROTOCOL,
                ConfigChangeType.ADDED.name(),
                SELF_INCREMENT_SIZE));
    }
}
