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
package org.apache.dubbo.remoting.zookeeper.curator5;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.configcenter.ConfigItem;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.common.utils.ConcurrentHashSet;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.Executor;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.REGISTRY_ZOOKEEPER_EXCEPTION;

/**
 * ZooKeeper 客户端适配中的 {@code AbstractZookeeperClient}。
 * 承接 {@link org.apache.dubbo.remoting.zookeeper.curator5.ZookeeperClient} 的约定。
 * 主要处理入口为 {@code create}。
 */
public abstract class AbstractZookeeperClient<TargetDataListener, TargetChildListener> implements ZookeeperClient {

    /** 记录 AbstractZookeeperClient 的运行日志。 */
    protected static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(AbstractZookeeperClient.class);

    // may hang up to wait name resolution up to 10s
    protected int DEFAULT_CONNECTION_TIMEOUT_MS = 30 * 1000;
    protected int DEFAULT_SESSION_TIMEOUT_MS = 60 * 1000;
    protected boolean DEFAULT_ENSEMBLE_TRACKER = true;

    /** URL。保存 {@link #getUrl} 返回的值。 */
    private final URL url;

    /** 状态监听器集合。保存 {@link #getSessionListeners} 返回的值。 */
    private final Set<StateListener> stateListeners = new CopyOnWriteArraySet<>();

    /** 子级监听器集合的索引，映射类型为 {@code ConcurrentMap<String, ConcurrentMap<ChildListener, TargetChildListener>>}。 */
    private final ConcurrentMap<String, ConcurrentMap<ChildListener, TargetChildListener>> childListeners =
            new ConcurrentHashMap<>();

    /** 监听器集合的索引，映射类型为 {@code ConcurrentMap<String, ConcurrentMap<DataListener, TargetDataListener>>}。 */
    private final ConcurrentMap<String, ConcurrentMap<DataListener, TargetDataListener>> listeners =
            new ConcurrentHashMap<>();

    /** 关闭标志。由 {@link #close} 更新的状态。 */
    private volatile boolean closed = false;

    /** 由 {@link #delete} 移除条目的集合字符串。 */
    private final Set<String> persistentExistNodePath = new ConcurrentHashSet<>();

    /**
     * 构造时保存URL。
     *
     * @param url 本次操作使用的 URL
     */
    public AbstractZookeeperClient(URL url) {
        this.url = url;
    }

    /**
     * 读取URL。
     *
     * @see org.apache.dubbo.remoting.zookeeper.curator5.ZookeeperClient#getUrl
     */
    @Override
    public URL getUrl() {
        return url;
    }

    /**
     * 其中删除路径的步骤交给 {@link #deletePath}。
     *
     * @param path 路径
     * @see org.apache.dubbo.remoting.zookeeper.curator5.ZookeeperClient#delete
     */
    @Override
    public void delete(String path) {
        // never mind if ephemeral
        persistentExistNodePath.remove(path);
        deletePath(path);
    }

    /**
     * 内部调用 {@link #checkExists}。
     *
     * @param path 路径
     * @see org.apache.dubbo.remoting.zookeeper.curator5.ZookeeperClient#create
     */
    @Override
    public void create(String path, boolean ephemeral, boolean faultTolerant) {
        if (!ephemeral) {
            if (persistentExistNodePath.contains(path)) {
                return;
            }
            if (checkExists(path)) {
                persistentExistNodePath.add(path);
                return;
            }
        }
        int i = path.lastIndexOf('/');
        if (i > 0) {
            create(path.substring(0, i), false, true);
        }
        if (ephemeral) {
            createEphemeral(path, faultTolerant);
        } else {
            createPersistent(path, faultTolerant);
            persistentExistNodePath.add(path);
        }
    }

    /**
     * 添加状态监听器。具体调用 {@code stateListeners.add(listener)}。
     *
     * @param listener 监听器
     * @see org.apache.dubbo.remoting.zookeeper.curator5.ZookeeperClient#addStateListener
     */
    @Override
    public void addStateListener(StateListener listener) {
        stateListeners.add(listener);
    }

    /**
     * 移除状态监听器。具体调用 {@code stateListeners.remove(listener)}。
     *
     * @param listener 监听器
     * @see org.apache.dubbo.remoting.zookeeper.curator5.ZookeeperClient#removeStateListener
     */
    @Override
    public void removeStateListener(StateListener listener) {
        stateListeners.remove(listener);
    }

    /**
     * 读取状态监听器集合。
     */
    public Set<StateListener> getSessionListeners() {
        return stateListeners;
    }

    /**
     * 添加子级监听器。其中添加目标子级监听器的步骤交给 {@link #addTargetChildListener}。
     *
     * @param path 路径
     * @param listener 监听器
     * @see org.apache.dubbo.remoting.zookeeper.curator5.ZookeeperClient#addChildListener
     */
    @Override
    public List<String> addChildListener(String path, final ChildListener listener) {
        ConcurrentMap<ChildListener, TargetChildListener> listeners =
                ConcurrentHashMapUtils.computeIfAbsent(childListeners, path, k -> new ConcurrentHashMap<>());
        TargetChildListener targetListener =
                ConcurrentHashMapUtils.computeIfAbsent(listeners, listener, k -> createTargetChildListener(path, k));
        return addTargetChildListener(path, targetListener);
    }

    /**
     * 添加数据监听器。具体调用 {@code this.addDataListener(path, listener, null)}。
     *
     * @param path 路径
     * @param listener 监听器
     * @see org.apache.dubbo.remoting.zookeeper.curator5.ZookeeperClient#addDataListener(String,org.apache.dubbo.remoting.zookeeper.curator5.DataListener)
     */
    @Override
    public void addDataListener(String path, DataListener listener) {
        this.addDataListener(path, listener, null);
    }

    /**
     * 添加数据监听器。其中添加目标数据监听器的步骤交给 {@code addTargetDataListener}。
     *
     * @param path 路径
     * @param listener 监听器
     * @param executor 执行器
     * @see org.apache.dubbo.remoting.zookeeper.curator5.ZookeeperClient#addDataListener(String,org.apache.dubbo.remoting.zookeeper.curator5.DataListener,java.util.concurrent.Executor)
     */
    @Override
    public void addDataListener(String path, DataListener listener, Executor executor) {
        ConcurrentMap<DataListener, TargetDataListener> dataListenerMap =
                ConcurrentHashMapUtils.computeIfAbsent(listeners, path, k -> new ConcurrentHashMap<>());
        TargetDataListener targetListener = ConcurrentHashMapUtils.computeIfAbsent(
                dataListenerMap, listener, k -> createTargetDataListener(path, k));
        addTargetDataListener(path, targetListener, executor);
    }

    /**
     * 移除数据监听器。其中移除目标数据监听器的步骤交给 {@link #removeTargetDataListener}。
     *
     * @param path 路径
     * @param listener 监听器
     * @see org.apache.dubbo.remoting.zookeeper.curator5.ZookeeperClient#removeDataListener
     */
    @Override
    public void removeDataListener(String path, DataListener listener) {
        ConcurrentMap<DataListener, TargetDataListener> dataListenerMap = listeners.get(path);
        if (dataListenerMap != null) {
            TargetDataListener targetListener = dataListenerMap.remove(listener);
            if (targetListener != null) {
                removeTargetDataListener(path, targetListener);
            }
        }
    }

    /**
     * 移除子级监听器。其中移除目标子级监听器的步骤交给 {@link #removeTargetChildListener}。
     *
     * @param path 路径
     * @param listener 监听器
     * @see org.apache.dubbo.remoting.zookeeper.curator5.ZookeeperClient#removeChildListener
     */
    @Override
    public void removeChildListener(String path, ChildListener listener) {
        ConcurrentMap<ChildListener, TargetChildListener> listeners = childListeners.get(path);
        if (listeners != null) {
            TargetChildListener targetListener = listeners.remove(listener);
            if (targetListener != null) {
                removeTargetChildListener(path, targetListener);
            }
        }
    }

    /**
     * 内部调用 {@link #getSessionListeners}。
     *
     * @param state 状态
     */
    protected void stateChanged(int state) {
        for (StateListener sessionListener : getSessionListeners()) {
            sessionListener.stateChanged(state);
        }
    }

    /**
     * {@code closed} 成立时直接结束处理。内部调用 {@link #doClose}。
     *
     * @see org.apache.dubbo.remoting.zookeeper.curator5.ZookeeperClient#close
     */
    @Override
    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        try {
            doClose();
        } catch (Exception e) {
            logger.warn(REGISTRY_ZOOKEEPER_EXCEPTION, "", "", e.getMessage(), e);
        }
    }

    /**
     * 内部调用 {@link #create}。
     *
     * @param path 路径
     * @param content 内容
     * @see org.apache.dubbo.remoting.zookeeper.curator5.ZookeeperClient#createOrUpdate(String,String,boolean)
     */
    @Override
    public void createOrUpdate(String path, String content, boolean ephemeral) {
        int i = path.lastIndexOf('/');
        if (i > 0) {
            create(path.substring(0, i), false, true);
        }
        if (ephemeral) {
            createOrUpdateEphemeral(path, content);
        } else {
            createOrUpdatePersistent(path, content);
        }
    }

    /**
     * 内部调用 {@link #create}。
     *
     * @param path 路径
     * @param content 内容
     * @param version 版本
     * @see org.apache.dubbo.remoting.zookeeper.curator5.ZookeeperClient
     */
    @Override
    public void createOrUpdate(String path, String content, boolean ephemeral, Integer version) {
        int i = path.lastIndexOf('/');
        if (i > 0) {
            create(path.substring(0, i), false, true);
        }
        if (ephemeral) {
            createOrUpdateEphemeral(path, content, version);
        } else {
            createOrUpdatePersistent(path, content, version);
        }
    }

    /**
     * 读取内容。{@code !checkExists(path)} 成立时返回 {@code null}。
     *
     * @param path 路径
     * @see org.apache.dubbo.remoting.zookeeper.curator5.ZookeeperClient#getContent
     */
    @Override
    public String getContent(String path) {
        if (!checkExists(path)) {
            return null;
        }
        return doGetContent(path);
    }

    /**
     * 结果取自 {@code doGetConfigItem(path)}。
     *
     * @param path 路径
     * @see org.apache.dubbo.remoting.zookeeper.curator5.ZookeeperClient#getConfigItem
     */
    @Override
    public ConfigItem getConfigItem(String path) {
        return doGetConfigItem(path);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code stateListeners.clear()}。
     */
    protected void doClose() {
        // Break circular reference of zk client
        stateListeners.clear();
    }

    /**
     * 实现 {@code createPersistent} 时以路径、{@code faultTolerant}为输入。
     *
     * @param path 路径
     */
    protected abstract void createPersistent(String path, boolean faultTolerant);

    /**
     * 实现 {@code createEphemeral} 时以路径、{@code faultTolerant}为输入。
     *
     * @param path 路径
     */
    protected abstract void createEphemeral(String path, boolean faultTolerant);

    /**
     * 实现 {@code createPersistent} 时以路径、数据为输入。
     *
     * @param path 路径
     * @param data 数据
     */
    protected abstract void createPersistent(String path, String data, boolean faultTolerant);

    /**
     * 实现 {@code createEphemeral} 时以路径、数据为输入。
     *
     * @param path 路径
     * @param data 数据
     */
    protected abstract void createEphemeral(String path, String data, boolean faultTolerant);

    /**
     * 实现 {@code update} 时以路径、数据为输入。
     *
     * @param path 路径
     * @param data 数据
     * @param version 版本
     */
    protected abstract void update(String path, String data, int version);

    /**
     * 实现 {@code update} 时以路径、数据为输入。
     *
     * @param path 路径
     * @param data 数据
     */
    protected abstract void update(String path, String data);

    /**
     * 实现 {@code createOrUpdatePersistent} 时以路径、数据为输入。
     *
     * @param path 路径
     * @param data 数据
     */
    protected abstract void createOrUpdatePersistent(String path, String data);

    /**
     * 实现 {@code createOrUpdateEphemeral} 时以路径、数据为输入。
     *
     * @param path 路径
     * @param data 数据
     */
    protected abstract void createOrUpdateEphemeral(String path, String data);

    /**
     * 实现 {@code createOrUpdatePersistent} 时以路径、数据为输入。
     *
     * @param path 路径
     * @param data 数据
     * @param version 版本
     */
    protected abstract void createOrUpdatePersistent(String path, String data, Integer version);

    /**
     * 实现 {@code createOrUpdateEphemeral} 时以路径、数据为输入。
     *
     * @param path 路径
     * @param data 数据
     * @param version 版本
     */
    protected abstract void createOrUpdateEphemeral(String path, String data, Integer version);

    /**
     * 实现 {@code checkExists} 时以路径为输入，返回 {@code boolean} 类型的结果。
     *
     * @param path 路径
     * @see org.apache.dubbo.remoting.zookeeper.curator5.ZookeeperClient#checkExists
     */
    @Override
    public abstract boolean checkExists(String path);

    /**
     * 创建目标子级监听器。
     *
     * @param path 路径
     * @param listener 监听器
     */
    protected abstract TargetChildListener createTargetChildListener(String path, ChildListener listener);

    /**
     * 添加目标子级监听器。
     *
     * @param path 路径
     * @param listener 监听器
     */
    protected abstract List<String> addTargetChildListener(String path, TargetChildListener listener);

    /**
     * 创建目标数据监听器。
     *
     * @param path 路径
     * @param listener 监听器
     */
    protected abstract TargetDataListener createTargetDataListener(String path, DataListener listener);

    /**
     * 添加目标数据监听器。
     *
     * @param path 路径
     * @param listener 监听器
     */
    protected abstract void addTargetDataListener(String path, TargetDataListener listener);

    /**
     * 添加目标数据监听器。
     *
     * @param path 路径
     * @param listener 监听器
     * @param executor 执行器
     */
    protected abstract void addTargetDataListener(String path, TargetDataListener listener, Executor executor);

    /**
     * 移除目标数据监听器。
     *
     * @param path 路径
     * @param listener 监听器
     */
    protected abstract void removeTargetDataListener(String path, TargetDataListener listener);

    /**
     * 移除目标子级监听器。
     *
     * @param path 路径
     * @param listener 监听器
     */
    protected abstract void removeTargetChildListener(String path, TargetChildListener listener);

    /**
     * 读取内容。
     *
     * @param path 路径
     */
    protected abstract String doGetContent(String path);

    /**
     * 实现 {@code doGetConfigItem} 时以路径为输入，返回 {@code ConfigItem} 类型的结果。
     *
     * @param path 路径
     */
    protected abstract ConfigItem doGetConfigItem(String path);

    /**
     * 删除路径。
     *
     * we invoke the zookeeper client to delete the node
     *
     * @param path the node path
     */
    protected abstract void deletePath(String path);
}
