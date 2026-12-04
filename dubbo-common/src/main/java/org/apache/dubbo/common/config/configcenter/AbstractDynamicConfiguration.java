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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.NamedThreadFactory;
import org.apache.dubbo.common.utils.StringUtils;

import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.apache.dubbo.common.constants.CommonConstants.GROUP_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.TIMEOUT_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_UNEXPECTED_EXCEPTION;

/**
 * Dubbo 配置中的 {@code AbstractDynamicConfiguration}。
 * 承接 {@link org.apache.dubbo.common.config.configcenter.DynamicConfiguration} 的约定。
 * 主要处理入口为 {@code execute}。
 *
 * The abstract implementation of {@link DynamicConfiguration}
 *
 * @since 2.7.5
 */
public abstract class AbstractDynamicConfiguration implements DynamicConfiguration {

    /** 字符串常量，取值为 {@code "dubbo.config-center."}。 */
    public static final String PARAM_NAME_PREFIX = "dubbo.config-center.";

    public static final String THREAD_POOL_PREFIX_PARAM_NAME = PARAM_NAME_PREFIX + "thread-pool.prefix";

    public static final String DEFAULT_THREAD_POOL_PREFIX = PARAM_NAME_PREFIX + "workers";

    public static final String THREAD_POOL_SIZE_PARAM_NAME = PARAM_NAME_PREFIX + "thread-pool.size";

    /**
     * The keep alive time in milliseconds for threads in {@link ThreadPoolExecutor}
     */
    public static final String THREAD_POOL_KEEP_ALIVE_TIME_PARAM_NAME =
            PARAM_NAME_PREFIX + "thread-pool.keep-alive-time";

    /**
     * The parameter name of group for config-center
     *
     * @since 2.7.8
     */
    public static final String GROUP_PARAM_NAME = PARAM_NAME_PREFIX + GROUP_KEY;

    /**
     * The parameter name of timeout for config-center
     *
     * @since 2.7.8
     */
    public static final String TIMEOUT_PARAM_NAME = PARAM_NAME_PREFIX + TIMEOUT_KEY;

    /** 默认线程池大小的取值为 {@code 1}。 */
    public static final int DEFAULT_THREAD_POOL_SIZE = 1;

    /**
     * Default keep alive time in milliseconds for threads in {@link ThreadPoolExecutor} is 1 minute( 60 * 1000 ms)
     */
    public static final long DEFAULT_THREAD_POOL_KEEP_ALIVE_TIME = TimeUnit.MINUTES.toMillis(1);

    /**
     * 记录 AbstractDynamicConfiguration 的运行日志。
     *
     * Logger
     */
    protected final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(getClass());

    /**
     * 保存 {@link #getWorkersThreadPool} 返回的值。
     *
     * The thread pool for workers who execute the tasks
     */
    private final ThreadPoolExecutor workersThreadPool;

    /** 分组。保存 {@code getGroup} 返回的值。 */
    private final String group;

    /** 超时时间。保存 {@code getTimeout} 返回的值。 */
    private final long timeout;

    /**
     * 将初始化委托给另一构造重载。
     *
     * @param url 本次操作使用的 URL
     */
    protected AbstractDynamicConfiguration(URL url) {
        this(
                getThreadPoolPrefixName(url),
                getThreadPoolSize(url),
                getThreadPoolKeepAliveTime(url),
                getGroup(url),
                getTimeout(url));
    }

    /**
     * 构造时保存分组、超时时间。
     *
     * @param threadPoolPrefixName 线程池前缀名称
     * @param threadPoolSize 线程池大小
     * @param group 分组
     * @param timeout 超时时间
     */
    protected AbstractDynamicConfiguration(
            String threadPoolPrefixName, int threadPoolSize, long keepAliveTime, String group, long timeout) {
        this.workersThreadPool = initWorkersThreadPool(threadPoolPrefixName, threadPoolSize, keepAliveTime);
        this.group = group;
        this.timeout = timeout;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param key 键
     * @param group 分组
     * @param listener 监听器
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#addListener(String,String,org.apache.dubbo.common.config.configcenter.ConfigurationListener)
     */
    @Override
    public void addListener(String key, String group, ConfigurationListener listener) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param key 键
     * @param group 分组
     * @param listener 监听器
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#removeListener(String,String,org.apache.dubbo.common.config.configcenter.ConfigurationListener)
     */
    @Override
    public void removeListener(String key, String group, ConfigurationListener listener) {}

    /**
     * 读取配置。结果取自 {@code execute(() -> doGetConfig(key, group), timeout)}。
     *
     * @param key 键
     * @param group 分组
     * @param timeout 超时时间
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#getConfig(String,String,long)
     */
    @Override
    public final String getConfig(String key, String group, long timeout) throws IllegalStateException {
        return execute(() -> doGetConfig(key, group), timeout);
    }

    /**
     * 读取内部属性。该实现固定返回 {@code null}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.config.Configuration#getInternalProperty
     */
    @Override
    public Object getInternalProperty(String key) {
        return null;
    }

    /**
     * 内部调用 {@link #doClose}。
     *
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#close
     */
    @Override
    public final void close() throws Exception {
        try {
            doClose();
        } finally {
            doFinally();
        }
    }

    /**
     * 移除配置。
     * 判定条件为 {@code Boolean.TRUE.equals(execute(() -> doRemoveConfig(key, group), -1L))}。
     *
     * @param key 键
     * @param group 分组
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#removeConfig
     */
    @Override
    public boolean removeConfig(String key, String group) {
        return Boolean.TRUE.equals(execute(() -> doRemoveConfig(key, group), -1L));
    }

    /**
     * 读取默认分组。结果取自 {@code getGroup()}。
     *
     * @return the default group
     * @since 2.7.8
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#getDefaultGroup
     */
    @Override
    public String getDefaultGroup() {
        return getGroup();
    }

    /**
     * 读取默认超时时间。结果取自 {@code getTimeout()}。
     *
     * @return the default timeout
     * @since 2.7.8
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#getDefaultTimeout
     */
    @Override
    public long getDefaultTimeout() {
        return getTimeout();
    }

    /**
     * 读取配置。
     *
     * Get the content of configuration in the specified key and group
     *
     * @param key   the key
     * @param group the group
     * @return if found, return the content of configuration
     * @throws Exception If met with some problems
     */
    protected abstract String doGetConfig(String key, String group) throws Exception;

    /**
     * Close the resources if necessary
     *
     * @throws Exception If met with some problems
     */
    protected abstract void doClose() throws Exception;

    /**
     * 移除配置。
     *
     * Remove the config in the specified key and group
     *
     * @param key   the key
     * @param group the group
     * @return If successful, return <code>true</code>, or <code>false</code>
     * @throws Exception
     * @since 2.7.8
     */
    protected abstract boolean doRemoveConfig(String key, String group) throws Exception;

    /**
     * Executes the {@link Runnable} with the specified timeout
     *
     * @param task    the {@link Runnable task}
     * @param timeout timeout in milliseconds
     */
    protected final void execute(Runnable task, long timeout) {
        execute(
                () -> {
                    task.run();
                    return null;
                },
                timeout);
    }

    /**
     * 相关处理委托给 {@code task.call}。
     *
     * Executes the {@link Callable} with the specified timeout
     *
     * @param task    the {@link Callable task}
     * @param timeout timeout in milliseconds
     * @param <V>     the type of computing result
     * @return the computing result
     */
    protected final <V> V execute(Callable<V> task, long timeout) {
        V value = null;
        try {

            if (timeout < 1) { // less or equal 0
                value = task.call();
            } else {
                Future<V> future = workersThreadPool.submit(task);
                value = future.get(timeout, TimeUnit.MILLISECONDS);
            }
        } catch (Exception e) {
            if (logger.isErrorEnabled()) {
                logger.error(COMMON_UNEXPECTED_EXCEPTION, "", "", e.getMessage(), e);
            }
        }
        return value;
    }

    /**
     * 返回字段 {@code workersThreadPool}。
     */
    protected ThreadPoolExecutor getWorkersThreadPool() {
        return workersThreadPool;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code shutdownWorkersThreadPool()}。
     */
    private void doFinally() {
        shutdownWorkersThreadPool();
    }

    /**
     * 相关处理委托给 {@code workersThreadPool.isShutdown}。
     */
    private void shutdownWorkersThreadPool() {
        if (!workersThreadPool.isShutdown()) {
            workersThreadPool.shutdown();
        }
    }

    /**
     * 构造 {@code ThreadPoolExecutor} 并返回给调用方。
     *
     * @param threadPoolPrefixName 线程池前缀名称
     * @param threadPoolSize 线程池大小
     */
    protected ThreadPoolExecutor initWorkersThreadPool(
            String threadPoolPrefixName, int threadPoolSize, long keepAliveTime) {
        return new ThreadPoolExecutor(
                threadPoolSize,
                threadPoolSize,
                keepAliveTime,
                TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(),
                new NamedThreadFactory(threadPoolPrefixName, true));
    }

    /**
     * 读取线程池前缀名称。
     * 结果取自 {@code getParameter(url, THREAD_POOL_PREFIX_PARAM_NAME, DEFAULT_THREAD_POOL_PREFIX)}。
     *
     * @param url 本次操作使用的 URL
     * @return 线程池前缀名称
     */
    protected static String getThreadPoolPrefixName(URL url) {
        return getParameter(url, THREAD_POOL_PREFIX_PARAM_NAME, DEFAULT_THREAD_POOL_PREFIX);
    }

    /**
     * 读取线程池大小。
     * 结果取自 {@code getParameter(url, THREAD_POOL_SIZE_PARAM_NAME, DEFAULT_THREAD_POOL_SIZE)}。
     *
     * @param url 本次操作使用的 URL
     * @return 线程池大小
     */
    protected static int getThreadPoolSize(URL url) {
        return getParameter(url, THREAD_POOL_SIZE_PARAM_NAME, DEFAULT_THREAD_POOL_SIZE);
    }

    /**
     * 其中读取参数的步骤交给 {@code getParameter}。
     *
     * @param url 本次操作使用的 URL
     */
    protected static long getThreadPoolKeepAliveTime(URL url) {
        return getParameter(url, THREAD_POOL_KEEP_ALIVE_TIME_PARAM_NAME, DEFAULT_THREAD_POOL_KEEP_ALIVE_TIME);
    }

    /**
     * 读取参数。URL有值时返回 {@code url.getParameter(name, defaultValue)}。
     *
     * @param url 本次操作使用的 URL
     * @param name 名称
     * @param defaultValue 缺省值
     * @return 参数
     */
    protected static String getParameter(URL url, String name, String defaultValue) {
        if (url != null) {
            return url.getParameter(name, defaultValue);
        }
        return defaultValue;
    }

    /**
     * 读取参数。URL有值时返回 {@code url.getParameter(name, defaultValue)}。
     *
     * @param url 本次操作使用的 URL
     * @param name 名称
     * @param defaultValue 缺省值
     * @return 参数
     */
    protected static int getParameter(URL url, String name, int defaultValue) {
        if (url != null) {
            return url.getParameter(name, defaultValue);
        }
        return defaultValue;
    }

    /**
     * 读取参数。URL有值时返回 {@code url.getParameter(name, defaultValue)}。
     *
     * @param url 本次操作使用的 URL
     * @param name 名称
     * @param defaultValue 缺省值
     * @return 参数
     */
    protected static long getParameter(URL url, String name, long defaultValue) {
        if (url != null) {
            return url.getParameter(name, defaultValue);
        }
        return defaultValue;
    }

    /**
     * 读取分组。
     *
     * @return 分组
     */
    protected String getGroup() {
        return group;
    }

    /**
     * 读取超时时间。
     *
     * @return 超时时间
     */
    protected long getTimeout() {
        return timeout;
    }

    /**
     * 读取分组。其中读取参数的步骤交给 {@code getParameter}。
     *
     * Get the group from {@link URL the specified connection URL}
     *
     * @param url {@link URL the specified connection URL}
     * @return non-null
     * @since 2.7.8
     */
    protected static String getGroup(URL url) {
        String group = getParameter(url, GROUP_PARAM_NAME, null);
        return StringUtils.isBlank(group) ? getParameter(url, GROUP_KEY, DEFAULT_GROUP) : group;
    }

    /**
     * 读取超时时间。结果取自 {@code getParameter(url, TIMEOUT_PARAM_NAME, -1L)}。
     *
     * Get the timeout from {@link URL the specified connection URL}
     *
     * @param url {@link URL the specified connection URL}
     * @return non-null
     * @since 2.7.8
     */
    protected static long getTimeout(URL url) {
        return getParameter(url, TIMEOUT_PARAM_NAME, -1L);
    }
}
