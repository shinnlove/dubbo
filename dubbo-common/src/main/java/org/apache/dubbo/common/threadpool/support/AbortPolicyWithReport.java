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
package org.apache.dubbo.common.threadpool.support;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.threadpool.event.ThreadPoolExhaustedEvent;
import org.apache.dubbo.common.threadpool.event.ThreadPoolExhaustedListener;
import org.apache.dubbo.common.utils.ConcurrentHashSet;
import org.apache.dubbo.common.utils.JVMUtil;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.common.utils.SystemPropertyConfigUtils;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadPoolExecutor;

import static java.lang.String.format;
import static org.apache.dubbo.common.constants.CommonConstants.COMMA_SEPARATOR_CHAR;
import static org.apache.dubbo.common.constants.CommonConstants.DUMP_DIRECTORY;
import static org.apache.dubbo.common.constants.CommonConstants.DUMP_ENABLE;
import static org.apache.dubbo.common.constants.CommonConstants.OS_WIN_PREFIX;
import static org.apache.dubbo.common.constants.CommonConstants.SystemProperty.SYSTEM_OS_NAME;
import static org.apache.dubbo.common.constants.CommonConstants.THREAD_POOL_EXHAUSTED_LISTENERS_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_THREAD_POOL_EXHAUSTED;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_UNEXPECTED_CREATE_DUMP;

/**
 * 保存线程池与任务调度所需的线程名、URL、监听器集合。
 *
 * Abort Policy.
 * Log warn info when abort.
 */
public class AbortPolicyWithReport extends ThreadPoolExecutor.AbortPolicy {

    /** 记录 AbortPolicyWithReport 的运行日志。 */
    protected static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(AbortPolicyWithReport.class);

    /** 线程名。 */
    private final String threadName;

    private final URL url;

    protected static volatile long lastPrintTime = 0;

    private static final long TEN_MINUTES_MILLS = 10 * 60 * 1000;

    /** 字符串常量，取值为 {@code "yyyy-MM-dd_HH-mm-ss"}。 */
    private static final String WIN_DATETIME_FORMAT = "yyyy-MM-dd_HH-mm-ss";

    /** 字符串常量，取值为 {@code "yyyy-MM-dd_HH:mm:ss"}。 */
    private static final String DEFAULT_DATETIME_FORMAT = "yyyy-MM-dd_HH:mm:ss";

    /** 在 {@link #dumpJStack} 中通过 {@code tryAcquire} 访问的 {@code Semaphore}。 */
    protected static Semaphore guard = new Semaphore(1);

    private static final String USER_HOME =
            SystemPropertyConfigUtils.getSystemProperty(CommonConstants.SystemProperty.USER_HOME);

    /** 监听器集合。 */
    private final Set<ThreadPoolExhaustedListener> listeners = new ConcurrentHashSet<>();

    /**
     * 构造时保存线程名、URL。
     *
     * @param threadName 线程名
     * @param url 本次操作使用的 URL
     */
    public AbortPolicyWithReport(String threadName, URL url) {
        this.threadName = threadName;
        this.url = url;

        String threadPoolExhaustedListeners = url.getParameter(
                THREAD_POOL_EXHAUSTED_LISTENERS_KEY, (String) url.getAttribute(THREAD_POOL_EXHAUSTED_LISTENERS_KEY));

        Set<String> listenerKeys = StringUtils.splitToSet(threadPoolExhaustedListeners, COMMA_SEPARATOR_CHAR, true);

        FrameworkModel frameworkModel = url.getOrDefaultFrameworkModel();
        ExtensionLoader<ThreadPoolExhaustedListener> extensionLoader =
                frameworkModel.getExtensionLoader(ThreadPoolExhaustedListener.class);
        listenerKeys.forEach(key -> {
            if (extensionLoader.hasExtension(key)) {
                addThreadPoolExhaustedEventListener(extensionLoader.getExtension(key));
            }
        });
    }

    /**
     * 内部调用 {@link #dumpJStack}。
     */
    @Override
    public void rejectedExecution(Runnable r, ThreadPoolExecutor e) {
        String msg = String.format(
                "Thread pool is EXHAUSTED!"
                        + " Thread Name: %s, Pool Size: %d (active: %d, core: %d, max: %d, largest: %d),"
                        + " Task: %d (completed: %d),"
                        + " Executor status:(isShutdown:%s, isTerminated:%s, isTerminating:%s), in %s://%s:%d!",
                threadName,
                e.getPoolSize(),
                e.getActiveCount(),
                e.getCorePoolSize(),
                e.getMaximumPoolSize(),
                e.getLargestPoolSize(),
                e.getTaskCount(),
                e.getCompletedTaskCount(),
                e.isShutdown(),
                e.isTerminated(),
                e.isTerminating(),
                url.getProtocol(),
                url.getIp(),
                url.getPort());

        // 0-1 - Thread pool is EXHAUSTED!
        logger.warn(COMMON_THREAD_POOL_EXHAUSTED, "too much client requesting provider", "", msg);

        if (Boolean.parseBoolean(url.getParameter(DUMP_ENABLE, Boolean.TRUE.toString()))) {
            dumpJStack();
        }

        dispatchThreadPoolExhaustedEvent(msg);

        throw new RejectedExecutionException(msg);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code listeners.add(listener)}。
     *
     * @param listener 监听器
     */
    public void addThreadPoolExhaustedEventListener(ThreadPoolExhaustedListener listener) {
        listeners.add(listener);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code listeners.remove(listener)}。
     *
     * @param listener 监听器
     */
    public void removeThreadPoolExhaustedEventListener(ThreadPoolExhaustedListener listener) {
        listeners.remove(listener);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code listeners.forEach(listener -> listener.onEvent(new ThreadPoolExhaustedEvent(msg)))}。
     *
     * dispatch ThreadPoolExhaustedEvent
     *
     * @param msg
     */
    public void dispatchThreadPoolExhaustedEvent(String msg) {
        listeners.forEach(listener -> listener.onEvent(new ThreadPoolExhaustedEvent(msg)));
    }

    /**
     * {@code now - lastPrintTime < TEN_MINUTES_MILLS} 成立时直接结束处理。
     * 相关处理委托给 {@code pool.execute}。
     */
    private void dumpJStack() {
        long now = System.currentTimeMillis();

        // dump every 10 minutes
        if (now - lastPrintTime < TEN_MINUTES_MILLS) {
            return;
        }

        if (!guard.tryAcquire()) {
            return;
        }
        ExecutorService pool = null;
        try {
            // To avoid multiple dump, check again
            if (System.currentTimeMillis() - lastPrintTime < TEN_MINUTES_MILLS) {
                return;
            }
            pool = Executors.newSingleThreadExecutor();
            pool.execute(() -> {
                String dumpPath = getDumpPath();

                SimpleDateFormat sdf;

                String os = SystemPropertyConfigUtils.getSystemProperty(SYSTEM_OS_NAME)
                        .toLowerCase();

                // window system don't support ":" in file name
                if (os.contains(OS_WIN_PREFIX)) {
                    sdf = new SimpleDateFormat(WIN_DATETIME_FORMAT);
                } else {
                    sdf = new SimpleDateFormat(DEFAULT_DATETIME_FORMAT);
                }

                String dateStr = sdf.format(new Date());
                // try-with-resources
                try (FileOutputStream jStackStream =
                        new FileOutputStream(new File(dumpPath, "Dubbo_JStack.log" + "." + dateStr))) {
                    jstack(jStackStream);
                } catch (Exception t) {
                    logger.error(COMMON_UNEXPECTED_CREATE_DUMP, "", "", "dump jStack error", t);
                }
            });
            lastPrintTime = System.currentTimeMillis();
        } finally {
            guard.release();
            // must shut down thread pool ,if not will lead to OOM
            if (pool != null) {
                pool.shutdown();
            }
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code JVMUtil.jstack(jStackStream)}。
     */
    protected void jstack(FileOutputStream jStackStream) throws Exception {
        JVMUtil.jstack(jStackStream);
    }

    /**
     * {@code StringUtils.isEmpty(dumpPath)} 成立时返回 {@code USER_HOME}。
     * 相关处理委托给 {@code url.getParameter}。
     */
    protected String getDumpPath() {
        final String dumpPath = url.getParameter(DUMP_DIRECTORY);
        if (StringUtils.isEmpty(dumpPath)) {
            return USER_HOME;
        }
        final File dumpDirectory = new File(dumpPath);
        if (!dumpDirectory.exists()) {
            if (dumpDirectory.mkdirs()) {
                logger.info(format("Dubbo dump directory[%s] created", dumpDirectory.getAbsolutePath()));
            } else {
                logger.warn(
                        COMMON_UNEXPECTED_CREATE_DUMP,
                        "",
                        "",
                        format(
                                "Dubbo dump directory[%s] can't be created, use the 'user.home'[%s]",
                                dumpDirectory.getAbsolutePath(), USER_HOME));
                return USER_HOME;
            }
        }
        return dumpPath;
    }
}
