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
package org.apache.dubbo.config;

import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.common.utils.SystemPropertyConfigUtils;
import org.apache.dubbo.config.support.Parameter;
import org.apache.dubbo.rpc.model.ModuleModel;

import static org.apache.dubbo.common.constants.CommonConstants.MESH_ENABLE;
import static org.apache.dubbo.common.constants.CommonConstants.REFER_BACKGROUND_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.REFER_THREAD_NUM_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.SystemProperty.SYSTEM_TCP_RESPONSE_TIMEOUT;
import static org.apache.dubbo.common.constants.CommonConstants.URL_MERGE_PROCESSOR_KEY;

/**
 * Dubbo 配置中的 {@code ConsumerConfig}。
 * 承接 {@link org.apache.dubbo.config.AbstractReferenceConfig} 的约定。
 *
 * The service consumer default configuration
 *
 * @export
 */
public class ConsumerConfig extends AbstractReferenceConfig {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 2827274711143680600L;

    /**
     * 由 {@link #setThreadpool} 更新，{@link #getThreadpool} 读取。
     *
     * Consumer thread pool type: cached, fixed, limit, eager
     */
    private String threadpool;

    /**
     * 由 {@link #setCorethreads} 更新，{@link #getCorethreads} 读取。
     *
     * Consumer threadpool core thread size
     */
    private Integer corethreads;

    /**
     * 由 {@link #setThreads} 更新，{@link #getThreads} 读取。
     *
     * Consumer threadpool thread size
     */
    private Integer threads;

    /**
     * 由 {@link #setQueues} 更新，{@link #getQueues} 读取。
     *
     * Consumer threadpool queue size
     */
    private Integer queues;

    /**
     * 由 {@link #setShareconnections} 更新，{@link #getShareconnections} 读取。
     *
     * By default, a TCP long-connection communication is shared between the consumer process and the provider process.
     * This property can be set to share multiple TCP long-connection communications. Note that only the dubbo protocol takes effect.
     */
    private Integer shareconnections;

    /**
     * 由 {@link #setUrlMergeProcessor} 更新，{@link #getUrlMergeProcessor} 读取。
     *
     * Url Merge Processor
     * Used to customize the URL merge of consumer and provider
     */
    private String urlMergeProcessor;

    /**
     * 由 {@link #setReferThreadNum} 更新，{@link #getReferThreadNum} 读取。
     *
     * Thread num for asynchronous refer pool size
     */
    private Integer referThreadNum;

    /**
     * 由 {@link #setReferBackground} 更新，{@link #getReferBackground} 读取。
     *
     * Whether refer should run in background or not.
     *
     * @see ModuleConfig#setBackground(Boolean)
     * @deprecated replace with {@link ModuleConfig#setBackground(Boolean)}
     */
    private Boolean referBackground;

    /**
     * 由 {@link #setMeshEnable} 更新，{@link #getMeshEnable} 读取。
     *
     * enable mesh mode
     *
     * @since 3.1.0
     */
    private Boolean meshEnable;

    public ConsumerConfig() {}

    /**
     * 将 {@code moduleModel} 传给父类构造器。
     *
     * @param moduleModel 模块作用域模型
     */
    public ConsumerConfig(ModuleModel moduleModel) {
        super(moduleModel);
    }

    /**
     * 设置超时时间。相关处理委托给 {@code super.setTimeout}。
     *
     * @param timeout 超时时间
     * @see org.apache.dubbo.config.AbstractMethodConfig#setTimeout
     */
    @Override
    public void setTimeout(Integer timeout) {
        super.setTimeout(timeout);
        String rmiTimeout = SystemPropertyConfigUtils.getSystemProperty(SYSTEM_TCP_RESPONSE_TIMEOUT);
        if (timeout != null && timeout > 0 && (StringUtils.isEmpty(rmiTimeout))) {
            SystemPropertyConfigUtils.setSystemProperty(SYSTEM_TCP_RESPONSE_TIMEOUT, String.valueOf(timeout));
        }
    }

    /**
     * 返回字段 {@code threadpool}。
     */
    public String getThreadpool() {
        return threadpool;
    }

    /**
     * 将 {@code threadpool} 保存到字段 {@code threadpool}。
     */
    public void setThreadpool(String threadpool) {
        this.threadpool = threadpool;
    }

    /**
     * 返回字段 {@code corethreads}。
     */
    public Integer getCorethreads() {
        return corethreads;
    }

    /**
     * 将 {@code corethreads} 保存到字段 {@code corethreads}。
     */
    public void setCorethreads(Integer corethreads) {
        this.corethreads = corethreads;
    }

    /**
     * 返回字段 {@code threads}。
     */
    public Integer getThreads() {
        return threads;
    }

    /**
     * 将 {@code threads} 保存到字段 {@code threads}。
     */
    public void setThreads(Integer threads) {
        this.threads = threads;
    }

    /**
     * 返回字段 {@code queues}。
     */
    public Integer getQueues() {
        return queues;
    }

    /**
     * 将 {@code queues} 保存到字段 {@code queues}。
     */
    public void setQueues(Integer queues) {
        this.queues = queues;
    }

    /**
     * 返回字段 {@code shareconnections}。
     */
    public Integer getShareconnections() {
        return shareconnections;
    }

    /**
     * 将 {@code shareconnections} 保存到字段 {@code shareconnections}。
     */
    public void setShareconnections(Integer shareconnections) {
        this.shareconnections = shareconnections;
    }

    /**
     * 返回字段 {@code urlMergeProcessor}。
     */
    @Parameter(key = URL_MERGE_PROCESSOR_KEY)
    public String getUrlMergeProcessor() {
        return urlMergeProcessor;
    }

    /**
     * 将 {@code urlMergeProcessor} 保存到字段 {@code urlMergeProcessor}。
     */
    public void setUrlMergeProcessor(String urlMergeProcessor) {
        this.urlMergeProcessor = urlMergeProcessor;
    }

    /**
     * 返回字段 {@code referThreadNum}。
     */
    @Parameter(key = REFER_THREAD_NUM_KEY, excluded = true)
    public Integer getReferThreadNum() {
        return referThreadNum;
    }

    /**
     * 将 {@code referThreadNum} 保存到字段 {@code referThreadNum}。
     */
    public void setReferThreadNum(Integer referThreadNum) {
        this.referThreadNum = referThreadNum;
    }

    /**
     * 返回字段 {@code referBackground}。
     *
     * @return 布尔结果
     */
    @Deprecated
    @Parameter(key = REFER_BACKGROUND_KEY, excluded = true)
    public Boolean getReferBackground() {
        return referBackground;
    }

    /**
     * 将 {@code referBackground} 保存到字段 {@code referBackground}。
     *
     * Whether refer should run in background or not.
     *
     * @see ModuleConfig#setBackground(Boolean)
     * @deprecated replace with {@link ModuleConfig#setBackground(Boolean)}
     */
    @Deprecated
    public void setReferBackground(Boolean referBackground) {
        this.referBackground = referBackground;
    }

    /**
     * 返回字段 {@code meshEnable}。
     *
     * @return 布尔结果
     */
    @Parameter(key = MESH_ENABLE)
    public Boolean getMeshEnable() {
        return meshEnable;
    }

    /**
     * 将 {@code meshEnable} 保存到字段 {@code meshEnable}。
     */
    public void setMeshEnable(Boolean meshEnable) {
        this.meshEnable = meshEnable;
    }
}
