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
package org.apache.dubbo.common.config.configcenter.file;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.configcenter.ConfigChangeType;
import org.apache.dubbo.common.config.configcenter.ConfigChangedEvent;
import org.apache.dubbo.common.config.configcenter.ConfigurationListener;
import org.apache.dubbo.common.config.configcenter.DynamicConfiguration;
import org.apache.dubbo.common.config.configcenter.TreePathDynamicConfiguration;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.function.ThrowableConsumer;
import org.apache.dubbo.common.function.ThrowableFunction;
import org.apache.dubbo.common.lang.ShutdownHookCallbacks;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.NamedThreadFactory;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.common.utils.SystemPropertyConfigUtils;
import org.apache.dubbo.rpc.model.ScopeModel;
import org.apache.dubbo.rpc.model.ScopeModelUtil;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.Callable;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.io.FileUtils;

import static java.lang.String.format;
import static java.nio.file.StandardWatchEventKinds.ENTRY_CREATE;
import static java.nio.file.StandardWatchEventKinds.ENTRY_DELETE;
import static java.nio.file.StandardWatchEventKinds.ENTRY_MODIFY;
import static java.util.Collections.emptySet;
import static java.util.Collections.unmodifiableMap;
import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.apache.commons.io.FileUtils.readFileToString;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.CONFIG_ERROR_PROCESS_LISTENER;

/**
 * Dubbo 配置中的 {@code FileSystemDynamicConfiguration}。
 * 承接 {@link org.apache.dubbo.common.config.configcenter.TreePathDynamicConfiguration} 的约定。
 * 主要处理入口为 {@code processWatchEvents}。
 *
 * File-System based {@link DynamicConfiguration} implementation
 *
 * @since 2.7.5
 */
public class FileSystemDynamicConfiguration extends TreePathDynamicConfiguration {

    public static final String CONFIG_CENTER_DIR_PARAM_NAME = PARAM_NAME_PREFIX + "dir";

    public static final String CONFIG_CENTER_ENCODING_PARAM_NAME = PARAM_NAME_PREFIX + "encoding";

    public static final String DEFAULT_CONFIG_CENTER_DIR_PATH =
            SystemPropertyConfigUtils.getSystemProperty(CommonConstants.SystemProperty.USER_HOME) + File.separator
                    + ".dubbo" + File.separator + "config-center";

    /** 默认线程池大小的取值为 {@code 1}。 */
    public static final int DEFAULT_THREAD_POOL_SIZE = 1;

    /** 字符串常量，取值为 {@code "UTF-8"}。 */
    public static final String DEFAULT_CONFIG_CENTER_ENCODING = "UTF-8";

    private static final WatchEvent.Kind[] INTEREST_PATH_KINDS = of(ENTRY_CREATE, ENTRY_DELETE, ENTRY_MODIFY);

    /**
     * 字符串常量，取值为 {@code "sun.nio.fs.PollingWatchService"}。
     *
     * The class name of {@linkplain sun.nio.fs.PollingWatchService}
     */
    private static final String POLLING_WATCH_SERVICE_CLASS_NAME = "sun.nio.fs.PollingWatchService";

    /** 线程池大小的取值为 {@code 1}。 */
    private static final int THREAD_POOL_SIZE = 1;

    /**
     * 记录 FileSystemDynamicConfiguration 的运行日志。
     *
     * Logger
     */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(FileSystemDynamicConfiguration.class);

    /**
     * The unmodifiable map for {@link ConfigChangeType} whose key is the {@link WatchEvent.Kind#name() name} of
     * {@link WatchEvent.Kind WatchEvent's Kind}
     */
    private static final Map<String, ConfigChangeType> CONFIG_CHANGE_TYPES_MAP =
            unmodifiableMap(new HashMap<String, ConfigChangeType>() {
                // Initializes the elements that is mapping ConfigChangeType
                {
                    put(ENTRY_CREATE.name(), ConfigChangeType.ADDED);
                    put(ENTRY_DELETE.name(), ConfigChangeType.DELETED);
                    put(ENTRY_MODIFY.name(), ConfigChangeType.MODIFIED);
                }
            });

    /** 保存 {@link #newWatchService} 返回的值。 */
    private static final Optional<WatchService> watchService;

    /**
     * Is Pooling Based Watch Service
     *
     * @see #detectPoolingBasedWatchService(Optional)
     */
    private static final boolean BASED_POOLING_WATCH_SERVICE;

    private static final WatchEvent.Modifier[] MODIFIERS;

    /**
     * the delay to action in seconds. If null, execute indirectly
     */
    private static final Integer DELAY;

    /**
     * The thread pool for {@link WatchEvent WatchEvents} loop
     * It's optional if there is not any {@link ConfigurationListener} registration
     *
     * @see ThreadPoolExecutor
     */
    private static final ThreadPoolExecutor WATCH_EVENTS_LOOP_THREAD_POOL;

    // static initialization
    static {
        watchService = newWatchService();
        BASED_POOLING_WATCH_SERVICE = detectPoolingBasedWatchService(watchService);
        MODIFIERS = initWatchEventModifiers();
        DELAY = initDelay(MODIFIERS);
        WATCH_EVENTS_LOOP_THREAD_POOL = newWatchEventsLoopThreadPool();
    }

    /**
     * 根节点调用目录。保存 {@link #getRootDirectory} 返回的值。
     *
     * The Root Directory for config center
     */
    private final File rootDirectory;

    /** 编码方式。保存 {@code getEncoding} 返回的值。 */
    private final String encoding;

    /**
     * 由 {@link #removeProcessingDirectory} 移除条目的集合文件。
     *
     * The {@link Set} of {@link #groupDirectory(String) directories} that may be processing,
     * <p>
     * if {@link #isBasedPoolingWatchService()} is <code>false</code>, this properties will be
     * {@link Collections#emptySet() empty}
     *
     * @see #initProcessingDirectories()
     */
    private final Set<File> processingDirectories;

    /** 监听器集合仓库的索引，映射类型为 {@code Map<File, List<ConfigurationListener>>}。 */
    private final Map<File, List<ConfigurationListener>> listenersRepository;

    /** 当前作用域模型。 */
    private ScopeModel scopeModel;

    /** 由 {@link #registerDubboShutdownHook} 原子更新的{@code AtomicBoolean}。 */
    private AtomicBoolean hasRegisteredShutdownHook = new AtomicBoolean();

    /**
     * 沿用本类的构造流程，以 {@code new File(DEFAULT_CONFIG_CENTER_DIR_PATH)} 作为委托参数。
     */
    public FileSystemDynamicConfiguration() {
        this(new File(DEFAULT_CONFIG_CENTER_DIR_PATH));
    }

    /**
     * 沿用本类的构造流程，以 {@code rootDirectory, DEFAULT_CONFIG_CENTER_ENCODING} 作为委托参数。
     *
     * @param rootDirectory 根节点调用目录
     */
    public FileSystemDynamicConfiguration(File rootDirectory) {
        this(rootDirectory, DEFAULT_CONFIG_CENTER_ENCODING);
    }

    /**
     * 沿用本类的构造流程，以 {@code rootDirectory, encoding, DEFAULT_THREAD_POOL_PREFIX} 作为委托参数。
     *
     * @param rootDirectory 根节点调用目录
     * @param encoding 编码方式
     */
    public FileSystemDynamicConfiguration(File rootDirectory, String encoding) {
        this(rootDirectory, encoding, DEFAULT_THREAD_POOL_PREFIX);
    }

    /**
     * 沿用本类的构造流程，以 {@code rootDirectory, encoding, threadPoolPrefixName, DEFAULT_THREAD_POOL_SIZE} 作为委托参数。
     *
     * @param rootDirectory 根节点调用目录
     * @param encoding 编码方式
     * @param threadPoolPrefixName 线程池前缀名称
     */
    public FileSystemDynamicConfiguration(File rootDirectory, String encoding, String threadPoolPrefixName) {
        this(rootDirectory, encoding, threadPoolPrefixName, DEFAULT_THREAD_POOL_SIZE);
    }

    /**
     * 将初始化委托给另一构造重载。
     *
     * @param rootDirectory 根节点调用目录
     * @param encoding 编码方式
     * @param threadPoolPrefixName 线程池前缀名称
     * @param threadPoolSize 线程池大小
     */
    public FileSystemDynamicConfiguration(
            File rootDirectory, String encoding, String threadPoolPrefixName, int threadPoolSize) {
        this(rootDirectory, encoding, threadPoolPrefixName, threadPoolSize, DEFAULT_THREAD_POOL_KEEP_ALIVE_TIME);
    }

    /**
     * 构造时保存根节点调用目录、编码方式。
     *
     * @param rootDirectory 根节点调用目录
     * @param encoding 编码方式
     * @param threadPoolPrefixName 线程池前缀名称
     * @param threadPoolSize 线程池大小
     */
    public FileSystemDynamicConfiguration(
            File rootDirectory, String encoding, String threadPoolPrefixName, int threadPoolSize, long keepAliveTime) {
        super(rootDirectory.getAbsolutePath(), threadPoolPrefixName, threadPoolSize, keepAliveTime, DEFAULT_GROUP, -1L);
        this.rootDirectory = rootDirectory;
        this.encoding = encoding;
        this.processingDirectories = initProcessingDirectories();
        this.listenersRepository = new HashMap<>();
        registerDubboShutdownHook();
    }

    /**
     * 构造时保存根节点调用目录、编码方式、当前作用域模型。
     */
    public FileSystemDynamicConfiguration(
            File rootDirectory,
            String encoding,
            String threadPoolPrefixName,
            int threadPoolSize,
            long keepAliveTime,
            ScopeModel scopeModel) {
        super(rootDirectory.getAbsolutePath(), threadPoolPrefixName, threadPoolSize, keepAliveTime, DEFAULT_GROUP, -1L);
        this.rootDirectory = rootDirectory;
        this.encoding = encoding;
        this.processingDirectories = initProcessingDirectories();
        this.listenersRepository = new HashMap<>();
        this.scopeModel = scopeModel;
        registerDubboShutdownHook();
    }

    /**
     * 将初始化委托给另一构造重载。
     *
     * @param url 本次操作使用的 URL
     */
    public FileSystemDynamicConfiguration(URL url) {
        this(
                initDirectory(url),
                getEncoding(url),
                getThreadPoolPrefixName(url),
                getThreadPoolSize(url),
                getThreadPoolKeepAliveTime(url),
                url.getScopeModel());
    }

    /**
     * 结果取自 {@code isBasedPoolingWatchService() ? new LinkedHashSet<>() : emptySet()}。
     */
    private Set<File> initProcessingDirectories() {
        return isBasedPoolingWatchService() ? new LinkedHashSet<>() : emptySet();
    }

    /**
     * 新建并返回 {@code File}。
     *
     * @param key 键
     * @param group 分组
     */
    public File configFile(String key, String group) {
        return new File(buildPathKey(group, key));
    }

    /**
     * 相关处理委托给 {@code watchService.ifPresent}。
     *
     * @param configFilePath 配置文件路径
     * @param consumer 消费者
     */
    private void doInListener(String configFilePath, BiConsumer<File, List<ConfigurationListener>> consumer) {
        watchService.ifPresent(watchService -> {
            File configFile = new File(configFilePath);
            executeMutually(configFile.getParentFile(), () -> {
                // process the WatchEvents if not start
                if (!isProcessingWatchEvents()) {
                    processWatchEvents(watchService);
                }

                List<ConfigurationListener> listeners = getListeners(configFile);
                consumer.accept(configFile, listeners);

                // Nothing to return
                return null;
            });
        });
    }

    /**
     * {@code !hasRegisteredShutdownHook.compareAndSet(false, true)} 成立时直接结束处理。
     * 相关处理委托给 {@code shutdownHookCallbacks.addCallback}。
     *
     * Register the Dubbo ShutdownHook
     *
     * @since 2.7.8
     */
    private void registerDubboShutdownHook() {
        if (!hasRegisteredShutdownHook.compareAndSet(false, true)) {
            return;
        }
        ShutdownHookCallbacks shutdownHookCallbacks =
                ScopeModelUtil.getApplicationModel(scopeModel).getBeanFactory().getBean(ShutdownHookCallbacks.class);
        shutdownHookCallbacks.addCallback(() -> {
            watchService.ifPresent(w -> {
                try {
                    w.close();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
            getWatchEventsLoopThreadPool().shutdown();
        });
    }

    /**
     * 检查当前状态。判定条件为 {@code getWatchEventsLoopThreadPool().getActiveCount() > 0}。
     *
     * @return 条件是否成立
     */
    private static boolean isProcessingWatchEvents() {
        return getWatchEventsLoopThreadPool().getActiveCount() > 0;
    }

    /**
     * 内部调用 {@link #getWatchEventsLoopThreadPool}。
     *
     * Process the {@link WatchEvent WatchEvents} loop in async execution
     *
     * @param watchService {@link WatchService}
     */
    private void processWatchEvents(WatchService watchService) {
        getWatchEventsLoopThreadPool()
                .execute(
                        () -> { // WatchEvents Loop
                            while (true) {
                                WatchKey watchKey = null;
                                try {
                                    watchKey = watchService.take();

                                    if (!watchKey.isValid()) {
                                        continue;
                                    }

                                    for (WatchEvent event : watchKey.pollEvents()) {
                                        WatchEvent.Kind kind = event.kind();
                                        // configChangeType's key to match WatchEvent's Kind
                                        ConfigChangeType configChangeType = CONFIG_CHANGE_TYPES_MAP.get(kind.name());

                                        if (configChangeType == null) {
                                            continue;
                                        }

                                        Path configDirectoryPath = (Path) watchKey.watchable();
                                        Path currentPath = (Path) event.context();
                                        Path configFilePath = configDirectoryPath.resolve(currentPath);
                                        File configDirectory = configDirectoryPath.toFile();

                                        executeMutually(configDirectory, () -> {
                                            fireConfigChangeEvent(
                                                    configDirectory, configFilePath.toFile(), configChangeType);
                                            signalConfigDirectory(configDirectory);
                                            return null;
                                        });
                                    }

                                } catch (Exception e) {
                                    return;
                                } finally {
                                    if (watchKey != null) {
                                        // reset
                                        watchKey.reset();
                                    }
                                }
                            }
                        });
    }

    /**
     * 内部调用 {@link #isBasedPoolingWatchService}。
     *
     * @param configDirectory 配置调用目录
     */
    private void signalConfigDirectory(File configDirectory) {
        if (isBasedPoolingWatchService()) {
            // remove configDirectory from processing set because it's done
            removeProcessingDirectory(configDirectory);
            // notify configDirectory
            notifyProcessingDirectory(configDirectory);
            if (logger.isDebugEnabled()) {
                logger.debug(format("The config rootDirectory[%s] is signalled...", configDirectory.getName()));
            }
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code processingDirectories.remove(configDirectory)}。
     *
     * @param configDirectory 配置调用目录
     */
    private void removeProcessingDirectory(File configDirectory) {
        processingDirectories.remove(configDirectory);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code configDirectory.notifyAll()}。
     *
     * @param configDirectory 配置调用目录
     */
    private void notifyProcessingDirectory(File configDirectory) {
        configDirectory.notifyAll();
    }

    /**
     * 读取监听器集合。
     * 结果取自 {@code listenersRepository.computeIfAbsent(configFile, p -> new LinkedList<>())}。
     *
     * @param configFile 配置文件
     * @return 监听器集合
     */
    private List<ConfigurationListener> getListeners(File configFile) {
        return listenersRepository.computeIfAbsent(configFile, p -> new LinkedList<>());
    }

    /**
     * 其中读取配置的步骤交给 {@link #getConfig}。
     *
     * @param configDirectory 配置调用目录
     * @param configFile 配置文件
     * @param configChangeType 配置变更类型
     */
    private void fireConfigChangeEvent(File configDirectory, File configFile, ConfigChangeType configChangeType) {
        String key = configFile.getName();
        String value = getConfig(configFile);
        // fire ConfigChangeEvent one by one
        getListeners(configFile).forEach(listener -> {
            try {
                listener.process(new ConfigChangedEvent(key, configDirectory.getName(), value, configChangeType));
            } catch (Throwable e) {
                if (logger.isErrorEnabled()) {
                    logger.error(CONFIG_ERROR_PROCESS_LISTENER, "", "", e.getMessage(), e);
                }
            }
        });
    }

    /**
     * 判断能否读。判定条件为 {@code file.exists() && file.canRead()}。
     *
     * @param file 文件
     * @return 条件是否成立
     */
    private boolean canRead(File file) {
        return file.exists() && file.canRead();
    }

    /**
     * 读取内部属性。该实现固定返回 {@code null}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.config.configcenter.AbstractDynamicConfiguration#getInternalProperty
     */
    @Override
    public Object getInternalProperty(String key) {
        return null;
    }

    /**
     * 发布配置。内部调用 {@link #delay}。
     *
     * @param pathKey 路径键
     * @param content 内容
     * @see org.apache.dubbo.common.config.configcenter.TreePathDynamicConfiguration#doPublishConfig
     */
    @Override
    protected boolean doPublishConfig(String pathKey, String content) throws Exception {
        return delay(pathKey, configFile -> {
            FileUtils.write(configFile, content, getEncoding());
            return true;
        });
    }

    /**
     * 读取配置。其中读取配置的步骤交给 {@link #getConfig}。
     *
     * @param pathKey 路径键
     * @see org.apache.dubbo.common.config.configcenter.TreePathDynamicConfiguration#doGetConfig(String)
     */
    @Override
    protected String doGetConfig(String pathKey) throws Exception {
        File configFile = new File(pathKey);
        return getConfig(configFile);
    }

    /**
     * 移除配置。内部调用 {@link #delay}。
     *
     * @param pathKey 路径键
     * @see org.apache.dubbo.common.config.configcenter.TreePathDynamicConfiguration#doRemoveConfig(String)
     */
    @Override
    protected boolean doRemoveConfig(String pathKey) throws Exception {
        delay(pathKey, configFile -> {
            String content = getConfig(configFile);
            FileUtils.deleteQuietly(configFile);
            return content;
        });
        return true;
    }

    /**
     * 读取配置键集合。{@code files}为空时返回 {@code new TreeSet<>()}。
     *
     * @param groupPath 分组路径
     * @see org.apache.dubbo.common.config.configcenter.TreePathDynamicConfiguration#doGetConfigKeys
     */
    @Override
    protected Collection<String> doGetConfigKeys(String groupPath) {
        File[] files = new File(groupPath).listFiles(File::isFile);
        if (files == null) {
            return new TreeSet<>();
        } else {
            return Stream.of(files).map(File::getName).collect(Collectors.toList());
        }
    }

    /**
     * 添加监听器。内部调用 {@link #doInListener}。
     *
     * @param pathKey 路径键
     * @param listener 监听器
     * @param key 键
     * @param group 分组
     * @see org.apache.dubbo.common.config.configcenter.TreePathDynamicConfiguration#doAddListener
     */
    @Override
    protected void doAddListener(String pathKey, ConfigurationListener listener, String key, String group) {
        doInListener(pathKey, (configFilePath, listeners) -> {
            if (listeners.isEmpty()) { // If no element, it indicates watchService was registered before
                ThrowableConsumer.execute(configFilePath, configFile -> {
                    FileUtils.forceMkdirParent(configFile);
                    // A rootDirectory to be watched
                    File configDirectory = configFile.getParentFile();
                    if (configDirectory != null) {
                        // Register the configDirectory
                        configDirectory.toPath().register(watchService.get(), INTEREST_PATH_KINDS, MODIFIERS);
                    }
                });
            }
            // Add into cache
            listeners.add(listener);
        });
    }

    /**
     * 移除监听器。内部调用 {@link #doInListener}。
     *
     * @param pathKey 路径键
     * @param listener 监听器
     * @see org.apache.dubbo.common.config.configcenter.TreePathDynamicConfiguration#doRemoveListener
     */
    @Override
    protected void doRemoveListener(String pathKey, ConfigurationListener listener) {
        doInListener(pathKey, (file, listeners) -> {
            // Remove into cache
            listeners.remove(listener);
        });
    }

    /**
     * 内部调用 {@link #isBasedPoolingWatchService}。
     *
     * Delay action for {@link #configFile(String, String) config file}
     *
     * @param configFilePath the key to represent a configuration
     * @param function       the customized {@link Function function} with {@link File}
     * @param <V>            the computed value
     * @return
     */
    protected <V> V delay(String configFilePath, ThrowableFunction<File, V> function) {
        File configFile = new File(configFilePath);
        // Must be based on PoolingWatchService and has listeners under config file
        if (isBasedPoolingWatchService()) {
            File configDirectory = configFile.getParentFile();
            executeMutually(configDirectory, () -> {
                if (hasListeners(configFile) && isProcessing(configDirectory)) {
                    Integer delay = getDelay();
                    if (delay != null) {
                        // wait for delay in seconds
                        long timeout = SECONDS.toMillis(delay);
                        if (logger.isDebugEnabled()) {
                            logger.debug(format(
                                    "The config[path : %s] is about to delay in %d ms.", configFilePath, timeout));
                        }
                        configDirectory.wait(timeout);
                    }
                }
                addProcessing(configDirectory);
                return null;
            });
        }

        V value = null;

        try {
            value = function.apply(configFile);
        } catch (Throwable e) {
            if (logger.isErrorEnabled()) {
                logger.error(CONFIG_ERROR_PROCESS_LISTENER, "", "", e.getMessage(), e);
            }
        }

        return value;
    }

    /**
     * 检查当前对象是否包含监听器集合。判定条件为 {@code getListeners(configFile).size() > 0}。
     *
     * @param configFile 配置文件
     * @return 条件是否成立
     */
    private boolean hasListeners(File configFile) {
        return getListeners(configFile).size() > 0;
    }

    /**
     * 检查当前状态。判定条件为 {@code processingDirectories.contains(configDirectory)}。
     *
     * Is processing on {@link #buildGroupPath(String) config rootDirectory}
     *
     * @param configDirectory {@link #buildGroupPath(String) config rootDirectory}
     * @return if processing , return <code>true</code>, or <code>false</code>
     */
    private boolean isProcessing(File configDirectory) {
        return processingDirectories.contains(configDirectory);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code processingDirectories.add(configDirectory)}。
     *
     * @param configDirectory 配置调用目录
     */
    private void addProcessing(File configDirectory) {
        processingDirectories.add(configDirectory);
    }

    /**
     * 其中读取根节点调用目录的步骤交给 {@link #getRootDirectory}。
     */
    public Set<String> getConfigGroups() {
        return Stream.of(getRootDirectory().listFiles())
                .filter(File::isDirectory)
                .map(File::getName)
                .collect(Collectors.toSet());
    }

    /**
     * 读取配置。相关处理委托给 {@code ThrowableFunction.execute}。
     *
     * @param configFile 配置文件
     * @return 配置
     */
    protected String getConfig(File configFile) {
        return ThrowableFunction.execute(
                configFile, file -> canRead(configFile) ? readFileToString(configFile, getEncoding()) : null);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @see org.apache.dubbo.common.config.configcenter.AbstractDynamicConfiguration#doClose
     */
    @Override
    protected void doClose() throws Exception {}

    /**
     * 读取根节点调用目录。
     *
     * @return 根节点调用目录
     */
    public File getRootDirectory() {
        return rootDirectory;
    }

    /**
     * 读取编码方式。
     *
     * @return 编码方式
     */
    public String getEncoding() {
        return encoding;
    }

    /**
     * 读取延迟。
     *
     * @return 延迟
     */
    protected Integer getDelay() {
        return DELAY;
    }

    /**
     * 返回字段 {@code BASED_POOLING_WATCH_SERVICE}。
     *
     * It's whether the implementation of {@link WatchService} is based on {@linkplain sun.nio.fs.PollingWatchService}
     * or not.
     * <p>
     *
     * @return if based, return <code>true</code>, or <code>false</code>
     * @see #detectPoolingBasedWatchService(Optional)
     */
    protected static boolean isBasedPoolingWatchService() {
        return BASED_POOLING_WATCH_SERVICE;
    }

    /**
     * 返回字段 {@code WATCH_EVENTS_LOOP_THREAD_POOL}。
     */
    protected static ThreadPoolExecutor getWatchEventsLoopThreadPool() {
        return WATCH_EVENTS_LOOP_THREAD_POOL;
    }

    /**
     * 结果取自 {@code super.getWorkersThreadPool()}。
     */
    protected ThreadPoolExecutor getWorkersThreadPool() {
        return super.getWorkersThreadPool();
    }

    /**
     * 相关处理委托给 {@code callable.call}。
     */
    private <V> V executeMutually(final Object mutex, Callable<V> callable) {
        V value = null;
        synchronized (mutex) {
            try {
                value = callable.call();
            } catch (Exception e) {
                if (logger.isErrorEnabled()) {
                    logger.error(CONFIG_ERROR_PROCESS_LISTENER, "", "", e.getMessage(), e);
                }
            }
        }
        return value;
    }

    /**
     * 返回路径中使用 {@code values} 作为结果。
     *
     * @param values 多个值
     */
    private static <T> T[] of(T... values) {
        return values;
    }

    /**
     * 初始化延迟。{@code isBasedPoolingWatchService()} 成立时返回 {@code 2}。
     */
    private static Integer initDelay(WatchEvent.Modifier[] modifiers) {
        if (isBasedPoolingWatchService()) {
            return 2;
        } else {
            return null;
        }
    }

    /**
     * 结果取自 {@code of()}。
     */
    private static WatchEvent.Modifier[] initWatchEventModifiers() {
        return of();
    }

    /**
     * 相关处理委托给 {@code watchService.map}。
     *
     * Detect the argument of {@link WatchService} is based on {@linkplain sun.nio.fs.PollingWatchService}
     * or not.
     * <p>
     * Some platforms do not provide the native implementation of {@link WatchService}, just use
     * {@linkplain sun.nio.fs.PollingWatchService} in periodic poll file modifications.
     *
     * @param watchService the instance of {@link WatchService}
     * @return if based, return <code>true</code>, or <code>false</code>
     */
    private static boolean detectPoolingBasedWatchService(Optional<WatchService> watchService) {
        String className =
                watchService.map(Object::getClass).map(Class::getName).orElse(null);
        return POLLING_WATCH_SERVICE_CLASS_NAME.equals(className);
    }

    /**
     * 相关处理委托给 {@code FileSystems.getDefault}。
     */
    private static Optional<WatchService> newWatchService() {
        Optional<WatchService> watchService = null;
        FileSystem fileSystem = FileSystems.getDefault();
        try {
            watchService = Optional.of(fileSystem.newWatchService());
        } catch (IOException e) {
            if (logger.isErrorEnabled()) {
                logger.error(CONFIG_ERROR_PROCESS_LISTENER, "", "", e.getMessage(), e);
            }
            watchService = Optional.empty();
        }
        return watchService;
    }

    /**
     * 初始化调用目录。
     * {@code !rootDirectory.exists() && !rootDirectory.mkdirs()} 成立时抛出 {@code IllegalStateException}。
     *
     * @param url 本次操作使用的 URL
     */
    protected static File initDirectory(URL url) {
        String directoryPath = getParameter(url, CONFIG_CENTER_DIR_PARAM_NAME, url == null ? null : url.getPath());
        File rootDirectory = null;
        if (!StringUtils.isBlank(directoryPath)) {
            rootDirectory = new File("/" + directoryPath);
        }

        if (directoryPath == null || !rootDirectory.exists()) { // If the directory does not exist
            rootDirectory = new File(DEFAULT_CONFIG_CENTER_DIR_PATH);
        }

        if (!rootDirectory.exists() && !rootDirectory.mkdirs()) {
            throw new IllegalStateException(
                    format("Dubbo config center rootDirectory[%s] can't be created!", rootDirectory.getAbsolutePath()));
        }
        return rootDirectory;
    }

    /**
     * 读取编码方式。
     *
     * @param url 本次操作使用的 URL
     * @return 编码方式
     */
    protected static String getEncoding(URL url) {
        return getParameter(url, CONFIG_CENTER_ENCODING_PARAM_NAME, DEFAULT_CONFIG_CENTER_ENCODING);
    }

    /**
     * 构造 {@code ThreadPoolExecutor} 并返回给调用方。
     */
    private static ThreadPoolExecutor newWatchEventsLoopThreadPool() {
        return new ThreadPoolExecutor(
                THREAD_POOL_SIZE,
                THREAD_POOL_SIZE,
                0L,
                MILLISECONDS,
                new SynchronousQueue(),
                new NamedThreadFactory("dubbo-config-center-watch-events-loop", true));
    }
}
