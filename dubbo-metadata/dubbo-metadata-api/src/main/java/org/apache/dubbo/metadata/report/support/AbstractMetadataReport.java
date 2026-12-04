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
package org.apache.dubbo.metadata.report.support;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.ConfigUtils;
import org.apache.dubbo.common.utils.JsonUtils;
import org.apache.dubbo.common.utils.NamedThreadFactory;
import org.apache.dubbo.common.utils.SystemPropertyConfigUtils;
import org.apache.dubbo.metadata.definition.model.FullServiceDefinition;
import org.apache.dubbo.metadata.definition.model.ServiceDefinition;
import org.apache.dubbo.metadata.report.MetadataReport;
import org.apache.dubbo.metadata.report.identifier.KeyTypeEnum;
import org.apache.dubbo.metadata.report.identifier.MetadataIdentifier;
import org.apache.dubbo.metadata.report.identifier.ServiceMetadataIdentifier;
import org.apache.dubbo.metadata.report.identifier.SubscriberMetadataIdentifier;
import org.apache.dubbo.metrics.event.MetricsEventBus;
import org.apache.dubbo.metrics.metadata.event.MetadataEvent;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.apache.dubbo.common.constants.CommonConstants.CONSUMER_SIDE;
import static org.apache.dubbo.common.constants.CommonConstants.CYCLE_REPORT_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.FILE_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.PROVIDER_SIDE;
import static org.apache.dubbo.common.constants.CommonConstants.REGISTRY_LOCAL_FILE_CACHE_ENABLED;
import static org.apache.dubbo.common.constants.CommonConstants.REPORT_DEFINITION_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.REPORT_METADATA_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.RETRY_PERIOD_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.RETRY_TIMES_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.SYNC_REPORT_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.SystemProperty.USER_HOME;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_UNEXPECTED_EXCEPTION;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROXY_FAILED_EXPORT_SERVICE;
import static org.apache.dubbo.common.utils.StringUtils.replace;
import static org.apache.dubbo.metadata.report.support.Constants.CACHE;
import static org.apache.dubbo.metadata.report.support.Constants.DEFAULT_METADATA_REPORT_CYCLE_REPORT;
import static org.apache.dubbo.metadata.report.support.Constants.DEFAULT_METADATA_REPORT_RETRY_PERIOD;
import static org.apache.dubbo.metadata.report.support.Constants.DEFAULT_METADATA_REPORT_RETRY_TIMES;
import static org.apache.dubbo.metadata.report.support.Constants.DUBBO_METADATA;

/**
 * 服务元数据中的 {@code AbstractMetadataReport}。
 * 承接 {@link org.apache.dubbo.metadata.report.MetadataReport} 的约定。
 * 主要处理入口为 {@code loadProperties}。
 */
public abstract class AbstractMetadataReport implements MetadataReport {

    /** 字符串常量，取值为 {@code "dubbo"}。 */
    protected static final String DEFAULT_ROOT = "dubbo";

    protected static final int ONE_DAY_IN_MILLISECONDS = 60 * 24 * 60 * 1000;
    private static final int FOUR_HOURS_IN_MILLISECONDS = 60 * 4 * 60 * 1000;
    // Log output
    /** 记录 AbstractMetadataReport 的运行日志。 */
    protected final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(getClass());

    // Local disk cache, where the special key value.registries records the list of metadata centers, and the others are
    // the list of notified service providers
    /** 属性集合。 */
    final Properties properties = new Properties();

    /** 保存 {@link #getReportCacheExecutor} 返回的值。 */
    private final ExecutorService reportCacheExecutor =
            Executors.newFixedThreadPool(1, new NamedThreadFactory("DubboSaveMetadataReport", true));

    /** {@code allMetadataReports}的索引，映射类型为 {@code Map<MetadataIdentifier, Object>}。 */
    final Map<MetadataIdentifier, Object> allMetadataReports = new ConcurrentHashMap<>(4);

    /** 末项缓存变化。 */
    private final AtomicLong lastCacheChanged = new AtomicLong();

    /** {@code failedReports}的索引，映射类型为 {@code Map<MetadataIdentifier, Object>}。 */
    final Map<MetadataIdentifier, Object> failedReports = new ConcurrentHashMap<>(4);

    /** 由 {@link #setUrl} 更新，{@link #getUrl} 读取。 */
    private URL reportURL;

    boolean syncReport;
    // Local disk cache file
    /** 文件。 */
    File file;

    /** 初始化标志。 */
    private AtomicBoolean initialized = new AtomicBoolean(false);

    /** 保存 {@link #getMetadataReportRetry} 返回的值。 */
    public MetadataReportRetry metadataReportRetry;

    /** 在 构造函数 中通过 {@code scheduleAtFixedRate} 访问的 {@code ScheduledExecutorService}。 */
    private ScheduledExecutorService reportTimerScheduler;

    /** 保存 {@link #shouldReportMetadata} 返回的值。 */
    private final boolean reportMetadata;

    /** 保存 {@link #shouldReportDefinition} 返回的值。 */
    private final boolean reportDefinition;

    /** 应用作用域模型。 */
    protected ApplicationModel applicationModel;

    /**
     * 使用{@code reportServerURL} 创建 {@code AbstractMetadataReport}。
     */
    public AbstractMetadataReport(URL reportServerURL) {
        setUrl(reportServerURL);
        applicationModel = reportServerURL.getOrDefaultApplicationModel();

        boolean localCacheEnabled = reportServerURL.getParameter(REGISTRY_LOCAL_FILE_CACHE_ENABLED, true);
        // Start file save timer
        String defaultFilename = SystemPropertyConfigUtils.getSystemProperty(USER_HOME) + DUBBO_METADATA
                + reportServerURL.getApplication()
                + "-" + replace(reportServerURL.getAddress(), ":", "-")
                + CACHE;
        String filename = reportServerURL.getParameter(FILE_KEY, defaultFilename);
        File file = null;
        if (localCacheEnabled && ConfigUtils.isNotEmpty(filename)) {
            file = new File(filename);
            if (!file.exists()
                    && file.getParentFile() != null
                    && !file.getParentFile().exists()) {
                if (!file.getParentFile().mkdirs()) {
                    throw new IllegalArgumentException("Invalid service store file " + file
                            + ", cause: Failed to create directory " + file.getParentFile() + "!");
                }
            }
            // if this file exists, firstly delete it.
            if (!initialized.getAndSet(true) && file.exists()) {
                file.delete();
            }
        }
        this.file = file;
        loadProperties();
        syncReport = reportServerURL.getParameter(SYNC_REPORT_KEY, false);
        metadataReportRetry = new MetadataReportRetry(
                reportServerURL.getParameter(RETRY_TIMES_KEY, DEFAULT_METADATA_REPORT_RETRY_TIMES),
                reportServerURL.getParameter(RETRY_PERIOD_KEY, DEFAULT_METADATA_REPORT_RETRY_PERIOD));
        // cycle report the data switch
        if (reportServerURL.getParameter(CYCLE_REPORT_KEY, DEFAULT_METADATA_REPORT_CYCLE_REPORT)) {
            reportTimerScheduler = Executors.newSingleThreadScheduledExecutor(
                    new NamedThreadFactory("DubboMetadataReportTimer", true));
            reportTimerScheduler.scheduleAtFixedRate(
                    this::publishAll, calculateStartTime(), ONE_DAY_IN_MILLISECONDS, TimeUnit.MILLISECONDS);
        }

        this.reportMetadata = reportServerURL.getParameter(REPORT_METADATA_KEY, false);
        this.reportDefinition = reportServerURL.getParameter(REPORT_DEFINITION_KEY, true);
    }

    /**
     * 返回字段 {@code reportURL}。
     *
     * @return URL
     */
    public URL getUrl() {
        return reportURL;
    }

    /**
     * 将 {@code url} 保存到字段 {@code reportURL}。
     *
     * @param url 本次操作使用的 URL
     */
    protected void setUrl(URL url) {
        if (url == null) {
            throw new IllegalArgumentException("metadataReport url == null");
        }
        this.reportURL = url;
    }

    /**
     * 保存属性集合。{@code version < lastCacheChanged.get()} 成立时直接结束处理。
     *
     * @param version 版本
     */
    private void doSaveProperties(long version) {
        if (version < lastCacheChanged.get()) {
            return;
        }
        if (file == null) {
            return;
        }
        // Save
        try {
            File lockfile = new File(file.getAbsolutePath() + ".lock");
            if (!lockfile.exists()) {
                lockfile.createNewFile();
            }
            try (RandomAccessFile raf = new RandomAccessFile(lockfile, "rw");
                    FileChannel channel = raf.getChannel()) {
                FileLock lock = channel.tryLock();
                if (lock == null) {
                    throw new IOException(
                            "Can not lock the metadataReport cache file " + file.getAbsolutePath()
                                    + ", ignore and retry later, maybe multi java process use the file, please config: dubbo.metadata.file=xxx.properties");
                }
                // Save
                try {
                    if (!file.exists()) {
                        file.createNewFile();
                    }

                    Properties tmpProperties;
                    if (!syncReport) {
                        // When syncReport = false, properties.setProperty and properties.store are called from the same
                        // thread(reportCacheExecutor), so deep copy is not required
                        tmpProperties = properties;
                    } else {
                        // Using store method and setProperty method of the this.properties will cause lock contention
                        // under multi-threading, so deep copy a new container
                        tmpProperties = new Properties();
                        Set<Map.Entry<Object, Object>> entries = properties.entrySet();
                        for (Map.Entry<Object, Object> entry : entries) {
                            tmpProperties.setProperty((String) entry.getKey(), (String) entry.getValue());
                        }
                    }

                    try (FileOutputStream outputFile = new FileOutputStream(file)) {
                        tmpProperties.store(outputFile, "Dubbo metadataReport Cache");
                    }
                } finally {
                    lock.release();
                }
            }
        } catch (Throwable e) {
            if (version < lastCacheChanged.get()) {
                return;
            } else {
                reportCacheExecutor.execute(new SaveProperties(lastCacheChanged.incrementAndGet()));
            }
            logger.warn(
                    COMMON_UNEXPECTED_EXCEPTION,
                    "",
                    "",
                    "Failed to save service store file, cause: " + e.getMessage(),
                    e);
        }
    }

    /**
     * 加载属性集合。相关处理委托给 {@code file.exists}。
     */
    void loadProperties() {
        if (file != null && file.exists()) {
            try (InputStream in = new FileInputStream(file)) {
                properties.load(in);
                if (logger.isInfoEnabled()) {
                    logger.info("Load service store file " + file + ", data: " + properties);
                }
            } catch (Throwable e) {
                logger.warn(COMMON_UNEXPECTED_EXCEPTION, "", "", "Failed to load service store file" + file, e);
            }
        }
    }

    /**
     * 保存属性集合。文件为空时直接结束处理。
     *
     * @param value 值
     * @param sync 同步
     */
    private void saveProperties(MetadataIdentifier metadataIdentifier, String value, boolean add, boolean sync) {
        if (file == null) {
            return;
        }

        try {
            if (add) {
                properties.setProperty(metadataIdentifier.getUniqueKey(KeyTypeEnum.UNIQUE_KEY), value);
            } else {
                properties.remove(metadataIdentifier.getUniqueKey(KeyTypeEnum.UNIQUE_KEY));
            }
            long version = lastCacheChanged.incrementAndGet();
            if (sync) {
                new SaveProperties(version).run();
            } else {
                reportCacheExecutor.execute(new SaveProperties(version));
            }

        } catch (Throwable t) {
            logger.warn(COMMON_UNEXPECTED_EXCEPTION, "", "", t.getMessage(), t);
        }
    }

    /**
     * 转换为字符串。结果取自 {@code getUrl().toString()}。
     */
    @Override
    public String toString() {
        return getUrl().toString();
    }

    /**
     * 保存服务元数据所需的版本。
     */
    private class SaveProperties implements Runnable {
        /** 版本。 */
        private long version;

        /**
         * 构造时保存版本。
         *
         * @param version 版本
         */
        private SaveProperties(long version) {
            this.version = version;
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code doSaveProperties(version)}。
         */
        @Override
        public void run() {
            doSaveProperties(version);
        }
    }

    /**
     * 内部调用 {@link #storeProviderMetadataTask}。
     *
     * @param serviceDefinition 服务定义
     * @see org.apache.dubbo.metadata.report.MetadataReport#storeProviderMetadata
     */
    @Override
    public void storeProviderMetadata(
            MetadataIdentifier providerMetadataIdentifier, ServiceDefinition serviceDefinition) {
        if (syncReport) {
            storeProviderMetadataTask(providerMetadataIdentifier, serviceDefinition);
        } else {
            reportCacheExecutor.execute(() -> storeProviderMetadataTask(providerMetadataIdentifier, serviceDefinition));
        }
    }

    /**
     * 相关处理委托给 {@code MetadataEvent.toServiceSubscribeEvent}。
     *
     * @param serviceDefinition 服务定义
     */
    private void storeProviderMetadataTask(
            MetadataIdentifier providerMetadataIdentifier, ServiceDefinition serviceDefinition) {

        MetadataEvent metadataEvent = MetadataEvent.toServiceSubscribeEvent(
                applicationModel, providerMetadataIdentifier.getUniqueServiceName());
        MetricsEventBus.post(
                metadataEvent,
                () -> {
                    boolean result = true;
                    try {
                        if (logger.isInfoEnabled()) {
                            logger.info("[METADATA_REGISTER] store provider metadata. Identifier : "
                                    + providerMetadataIdentifier + "; definition: " + serviceDefinition);
                        }
                        allMetadataReports.put(providerMetadataIdentifier, serviceDefinition);
                        failedReports.remove(providerMetadataIdentifier);
                        String data = JsonUtils.toJson(serviceDefinition);
                        doStoreProviderMetadata(providerMetadataIdentifier, data);
                        saveProperties(providerMetadataIdentifier, data, true, !syncReport);
                    } catch (Exception e) {
                        // retry again. If failed again, throw exception.
                        failedReports.put(providerMetadataIdentifier, serviceDefinition);
                        metadataReportRetry.startRetryTask();
                        logger.error(
                                PROXY_FAILED_EXPORT_SERVICE,
                                "",
                                "",
                                "Failed to put provider metadata " + providerMetadataIdentifier + " in  "
                                        + serviceDefinition + ", cause: " + e.getMessage(),
                                e);
                        result = false;
                    }
                    return result;
                },
                aBoolean -> aBoolean);
    }

    /**
     * 内部调用 {@link #storeConsumerMetadataTask}。
     *
     * @param serviceParameterMap 服务参数映射表
     * @see org.apache.dubbo.metadata.report.MetadataReport#storeConsumerMetadata
     */
    @Override
    public void storeConsumerMetadata(
            MetadataIdentifier consumerMetadataIdentifier, Map<String, String> serviceParameterMap) {
        if (syncReport) {
            storeConsumerMetadataTask(consumerMetadataIdentifier, serviceParameterMap);
        } else {
            reportCacheExecutor.execute(
                    () -> storeConsumerMetadataTask(consumerMetadataIdentifier, serviceParameterMap));
        }
    }

    /**
     * 内部调用 {@link #doStoreConsumerMetadata}。
     *
     * @param serviceParameterMap 服务参数映射表
     */
    protected void storeConsumerMetadataTask(
            MetadataIdentifier consumerMetadataIdentifier, Map<String, String> serviceParameterMap) {
        try {
            if (logger.isInfoEnabled()) {
                logger.info("[METADATA_REGISTER] store consumer metadata. Identifier : " + consumerMetadataIdentifier
                        + "; definition: " + serviceParameterMap);
            }
            allMetadataReports.put(consumerMetadataIdentifier, serviceParameterMap);
            failedReports.remove(consumerMetadataIdentifier);

            String data = JsonUtils.toJson(serviceParameterMap);
            doStoreConsumerMetadata(consumerMetadataIdentifier, data);
            saveProperties(consumerMetadataIdentifier, data, true, !syncReport);
        } catch (Exception e) {
            // retry again. If failed again, throw exception.
            failedReports.put(consumerMetadataIdentifier, serviceParameterMap);
            metadataReportRetry.startRetryTask();
            logger.error(
                    PROXY_FAILED_EXPORT_SERVICE,
                    "",
                    "",
                    "Failed to put consumer metadata " + consumerMetadataIdentifier + ";  " + serviceParameterMap
                            + ", cause: " + e.getMessage(),
                    e);
        }
    }

    /**
     * 执行期间释放 {@code metadataReportRetry}。
     *
     * @see org.apache.dubbo.metadata.report.MetadataReport#destroy
     */
    @Override
    public void destroy() {
        if (reportCacheExecutor != null) {
            reportCacheExecutor.shutdown();
        }
        if (reportTimerScheduler != null) {
            reportTimerScheduler.shutdown();
        }
        if (metadataReportRetry != null) {
            metadataReportRetry.destroy();
            metadataReportRetry = null;
        }
    }

    /**
     * 保存服务元数据。其中保存元数据的步骤交给 {@link #doSaveMetadata}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.metadata.report.MetadataReport#saveServiceMetadata
     */
    @Override
    public void saveServiceMetadata(ServiceMetadataIdentifier metadataIdentifier, URL url) {
        if (syncReport) {
            doSaveMetadata(metadataIdentifier, url);
        } else {
            reportCacheExecutor.execute(() -> doSaveMetadata(metadataIdentifier, url));
        }
    }

    /**
     * 移除服务元数据。其中移除元数据的步骤交给 {@link #doRemoveMetadata}。
     *
     * @see org.apache.dubbo.metadata.report.MetadataReport#removeServiceMetadata
     */
    @Override
    public void removeServiceMetadata(ServiceMetadataIdentifier metadataIdentifier) {
        if (syncReport) {
            doRemoveMetadata(metadataIdentifier);
        } else {
            reportCacheExecutor.execute(() -> doRemoveMetadata(metadataIdentifier));
        }
    }

    /**
     * 结果取自 {@code doGetExportedURLs(metadataIdentifier)}。
     *
     * @see org.apache.dubbo.metadata.report.MetadataReport#getExportedURLs
     */
    @Override
    public List<String> getExportedURLs(ServiceMetadataIdentifier metadataIdentifier) {
        // TODO, fallback to local cache
        return doGetExportedURLs(metadataIdentifier);
    }

    /**
     * 保存已订阅数据。内部调用 {@code doSaveSubscriberData}。
     *
     * @param urls URL集合
     * @see org.apache.dubbo.metadata.report.MetadataReport#saveSubscribedData
     */
    @Override
    public void saveSubscribedData(SubscriberMetadataIdentifier subscriberMetadataIdentifier, Set<String> urls) {
        if (syncReport) {
            doSaveSubscriberData(subscriberMetadataIdentifier, JsonUtils.toJson(urls));
        } else {
            reportCacheExecutor.execute(
                    () -> doSaveSubscriberData(subscriberMetadataIdentifier, JsonUtils.toJson(urls)));
        }
    }

    /**
     * 内部调用 {@link #doGetSubscribedURLs}。
     *
     * @see org.apache.dubbo.metadata.report.MetadataReport#getSubscribedURLs
     */
    @Override
    public List<String> getSubscribedURLs(SubscriberMetadataIdentifier subscriberMetadataIdentifier) {
        String content = doGetSubscribedURLs(subscriberMetadataIdentifier);
        return JsonUtils.toJavaList(content, String.class);
    }

    /**
     * 读取协议。相关处理委托给 {@code url.getSide}。
     *
     * @param url 本次操作使用的 URL
     * @return 协议
     */
    String getProtocol(URL url) {
        String protocol = url.getSide();
        protocol = protocol == null ? url.getProtocol() : protocol;
        return protocol;
    }

    /**
     * 检查当前状态。判定条件为 {@code doHandleMetadataCollection(failedReports)}。
     *
     * @return if need to continue
     */
    public boolean retry() {
        return doHandleMetadataCollection(failedReports);
    }

    /**
     * 返回字段 {@code reportDefinition}。
     *
     * @see org.apache.dubbo.metadata.report.MetadataReport#shouldReportDefinition
     */
    @Override
    public boolean shouldReportDefinition() {
        return reportDefinition;
    }

    /**
     * 返回字段 {@code reportMetadata}。
     *
     * @see org.apache.dubbo.metadata.report.MetadataReport#shouldReportMetadata
     */
    @Override
    public boolean shouldReportMetadata() {
        return reportMetadata;
    }

    /**
     * 处理元数据集合。{@code metadataMap.isEmpty()} 成立时返回 {@code true}。
     *
     * @param metadataMap 元数据映射表
     * @return 条件是否成立
     */
    private boolean doHandleMetadataCollection(Map<MetadataIdentifier, Object> metadataMap) {
        if (metadataMap.isEmpty()) {
            return true;
        }
        Iterator<Map.Entry<MetadataIdentifier, Object>> iterable =
                metadataMap.entrySet().iterator();
        while (iterable.hasNext()) {
            Map.Entry<MetadataIdentifier, Object> item = iterable.next();
            if (PROVIDER_SIDE.equals(item.getKey().getSide())) {
                this.storeProviderMetadata(item.getKey(), (FullServiceDefinition) item.getValue());
            } else if (CONSUMER_SIDE.equals(item.getKey().getSide())) {
                this.storeConsumerMetadata(item.getKey(), (Map) item.getValue());
            }
        }
        return false;
    }

    /**
     * 其中处理元数据集合的步骤交给 {@link #doHandleMetadataCollection}。
     *
     * not private. just for unittest.
     */
    void publishAll() {
        logger.info("start to publish all metadata.");
        this.doHandleMetadataCollection(allMetadataReports);
    }

    /**
     * 计算启动时间。相关处理委托给 {@code calendar.set}。
     *
     * between 2:00 am to 6:00 am, the time is random.
     *
     * @return
     */
    long calculateStartTime() {
        Calendar calendar = Calendar.getInstance();
        long nowMill = calendar.getTimeInMillis();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long subtract = calendar.getTimeInMillis() + ONE_DAY_IN_MILLISECONDS - nowMill;
        return subtract
                + (FOUR_HOURS_IN_MILLISECONDS / 2)
                + ThreadLocalRandom.current().nextInt(FOUR_HOURS_IN_MILLISECONDS);
    }

    /**
     * 保存服务元数据所需的重试执行器、重试定时调度异步结果、{@code retryCounter}。
     * 相关操作从 {@code startRetryTask} 进入。
     */
    class MetadataReportRetry {
        /** 记录 MetadataReportRetry 的运行日志。 */
        protected final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(getClass());

        /** 重试执行器。保存 {@link #getRetryExecutor} 返回的值。 */
        final ScheduledExecutorService retryExecutor =
                Executors.newScheduledThreadPool(0, new NamedThreadFactory("DubboMetadataReportRetryTimer", true));

        /** 重试定时调度异步结果。 */
        volatile ScheduledFuture retryScheduledFuture;

        final AtomicInteger retryCounter = new AtomicInteger(0);
        // retry task schedule period
        long retryPeriod;
        // if no failed report, wait how many times to run retry task.
        int retryTimesIfNonFail = 600;

        /** 重试上限。 */
        int retryLimit;

        /**
         * 构造时保存{@code retryPeriod}、重试上限。
         *
         * @param retryTimes 重试次数
         */
        public MetadataReportRetry(int retryTimes, int retryPeriod) {
            this.retryPeriod = retryPeriod;
            this.retryLimit = retryTimes;
        }

        /**
         * 启动重试任务。相关处理委托给 {@code retryExecutor.scheduleWithFixedDelay}。
         */
        void startRetryTask() {
            if (retryScheduledFuture == null) {
                synchronized (retryCounter) {
                    if (retryScheduledFuture == null) {
                        retryScheduledFuture = retryExecutor.scheduleWithFixedDelay(
                                () -> {
                                    // Check and connect to the metadata
                                    try {
                                        int times = retryCounter.incrementAndGet();
                                        logger.info("start to retry task for metadata report. retry times:" + times);
                                        if (retry() && times > retryTimesIfNonFail) {
                                            cancelRetryTask();
                                        }
                                        if (times > retryLimit) {
                                            cancelRetryTask();
                                        }
                                    } catch (Throwable t) { // Defensive fault tolerance
                                        logger.error(
                                                COMMON_UNEXPECTED_EXCEPTION,
                                                "",
                                                "",
                                                "Unexpected error occur at failed retry, cause: " + t.getMessage(),
                                                t);
                                    }
                                },
                                500,
                                retryPeriod,
                                TimeUnit.MILLISECONDS);
                    }
                }
            }
        }

        /**
         * 取消重试任务。相关处理委托给 {@code retryScheduledFuture.cancel}。
         */
        void cancelRetryTask() {
            if (retryScheduledFuture != null) {
                retryScheduledFuture.cancel(false);
            }
            retryExecutor.shutdown();
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code cancelRetryTask()}。
         */
        void destroy() {
            cancelRetryTask();
        }

        /**
         * 读取重试执行器。
         *
         * @deprecated only for test
         * @return 重试执行器
         */
        @Deprecated
        ScheduledExecutorService getRetryExecutor() {
            return retryExecutor;
        }
    }

    /**
     * {@code CollectionUtils.isEmpty(urls)} 成立时直接结束处理。
     * 通过 {@code encodedUrlList} 追加条目。
     *
     * @param urls URL集合
     */
    private void doSaveSubscriberData(SubscriberMetadataIdentifier subscriberMetadataIdentifier, List<String> urls) {
        if (CollectionUtils.isEmpty(urls)) {
            return;
        }
        List<String> encodedUrlList = new ArrayList<>(urls.size());
        for (String url : urls) {
            encodedUrlList.add(URL.encode(url));
        }
        doSaveSubscriberData(subscriberMetadataIdentifier, encodedUrlList);
    }

    /**
     * 实现 {@code doStoreProviderMetadata} 时以{@code providerMetadataIdentifier}、{@code serviceDefinitions}为输入。
     */
    protected abstract void doStoreProviderMetadata(
            MetadataIdentifier providerMetadataIdentifier, String serviceDefinitions);

    /**
     * 实现 {@code doStoreConsumerMetadata} 时以{@code consumerMetadataIdentifier}、服务参数字符串为输入。
     *
     * @param serviceParameterString 服务参数字符串
     */
    protected abstract void doStoreConsumerMetadata(
            MetadataIdentifier consumerMetadataIdentifier, String serviceParameterString);

    /**
     * 保存元数据。
     *
     * @param url 本次操作使用的 URL
     */
    protected abstract void doSaveMetadata(ServiceMetadataIdentifier metadataIdentifier, URL url);

    /**
     * 移除元数据。
     */
    protected abstract void doRemoveMetadata(ServiceMetadataIdentifier metadataIdentifier);

    /**
     * 实现 {@code doGetExportedURLs} 时以{@code metadataIdentifier}为输入，返回 {@code List<String>} 类型的结果。
     */
    protected abstract List<String> doGetExportedURLs(ServiceMetadataIdentifier metadataIdentifier);

    /**
     * 实现 {@code doSaveSubscriberData} 时以{@code subscriberMetadataIdentifier}、{@code urlListStr}为输入。
     */
    protected abstract void doSaveSubscriberData(
            SubscriberMetadataIdentifier subscriberMetadataIdentifier, String urlListStr);

    /**
     * 实现 {@code doGetSubscribedURLs} 时以{@code subscriberMetadataIdentifier}为输入，返回 {@code String} 类型的结果。
     */
    protected abstract String doGetSubscribedURLs(SubscriberMetadataIdentifier subscriberMetadataIdentifier);

    /**
     * 返回字段 {@code reportCacheExecutor}。
     *
     * @deprecated only for unit test
     */
    @Deprecated
    protected ExecutorService getReportCacheExecutor() {
        return reportCacheExecutor;
    }

    /**
     * 返回字段 {@code metadataReportRetry}。
     *
     * @deprecated only for unit test
     */
    @Deprecated
    protected MetadataReportRetry getMetadataReportRetry() {
        return metadataReportRetry;
    }
}
