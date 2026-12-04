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
package org.apache.dubbo.config.bootstrap.builders;

import org.apache.dubbo.config.ConsumerConfig;

/**
 * Dubbo 启动配置中的构建器。
 * 承接 {@link org.apache.dubbo.config.bootstrap.builders.AbstractReferenceBuilder} 的约定。
 *
 * This is a builder for build {@link ConsumerConfig}.
 *
 * @since 2.7
 */
public class ConsumerBuilder extends AbstractReferenceBuilder<ConsumerConfig, ConsumerBuilder> {

    /**
     * 由 {@link #isDefault} 更新的状态。
     *
     * Whether to use the default protocol
     */
    private Boolean isDefault;

    /**
     * 客户端。由 {@link #client} 更新的状态。
     *
     * Networking framework client uses: netty, mina, etc.
     */
    private String client;

    /**
     * 由 {@link #threadPool} 更新的状态。
     *
     * Consumer thread pool type: cached, fixed, limit, eager
     */
    private String threadpool;

    /**
     * 由 {@link #coreThreads} 更新的状态。
     *
     * Consumer threadpool core thread size
     */
    private Integer corethreads;

    /**
     * 由 {@link #threads} 更新的状态。
     *
     * Consumer threadpool thread size
     */
    private Integer threads;

    /**
     * 由 {@link #queues} 更新的状态。
     *
     * Consumer threadpool queue size
     */
    private Integer queues;

    /**
     * 由 {@link #shareConnections} 更新的状态。
     *
     * By default, a TCP long-connection communication is shared between the consumer process and the provider process.
     * This property can be set to share multiple TCP long-connection communications. Note that only the dubbo protocol takes effect.
     */
    private Integer shareconnections;

    /**
     * 由 {@link #urlMergeProcessor} 更新的状态。
     *
     *  Url Merge Processor
     *  Used to customize the URL merge of consumer and provider
     */
    private String urlMergeProcessor;

    /**
     * 新建并返回 {@code ConsumerBuilder}。
     */
    public static ConsumerBuilder newBuilder() {
        return new ConsumerBuilder();
    }

    /**
     * 将 {@code isDefault} 保存到字段 {@code isDefault}。
     */
    public ConsumerBuilder isDefault(Boolean isDefault) {
        this.isDefault = isDefault;
        return getThis();
    }

    /**
     * 设置客户端。
     *
     * @param client 客户端
     */
    public ConsumerBuilder client(String client) {
        this.client = client;
        return getThis();
    }

    /**
     * 将 {@code threadPool} 保存到字段 {@code threadpool}。
     *
     * @param threadPool 线程池
     */
    public ConsumerBuilder threadPool(String threadPool) {
        this.threadpool = threadPool;
        return getThis();
    }

    /**
     * 将 {@code coreThreads} 保存到字段 {@code corethreads}。
     */
    public ConsumerBuilder coreThreads(Integer coreThreads) {
        this.corethreads = coreThreads;
        return getThis();
    }

    /**
     * 将 {@code threads} 保存到字段 {@code threads}。
     */
    public ConsumerBuilder threads(Integer threads) {
        this.threads = threads;
        return getThis();
    }

    /**
     * 将 {@code queues} 保存到字段 {@code queues}。
     */
    public ConsumerBuilder queues(Integer queues) {
        this.queues = queues;
        return getThis();
    }

    /**
     * 将 {@code shareConnections} 保存到字段 {@code shareconnections}。
     */
    public ConsumerBuilder shareConnections(Integer shareConnections) {
        this.shareconnections = shareConnections;
        return getThis();
    }

    /**
     * 将 {@code urlMergeProcessor} 保存到字段 {@code urlMergeProcessor}。
     */
    public ConsumerBuilder urlMergeProcessor(String urlMergeProcessor) {
        this.urlMergeProcessor = urlMergeProcessor;
        return getThis();
    }

    /**
     * 相关处理委托给 {@code consumer.setDefault}。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#build()
     */
    @Override
    public ConsumerConfig build() {
        ConsumerConfig consumer = new ConsumerConfig();
        super.build(consumer);

        consumer.setDefault(isDefault);
        consumer.setClient(client);
        consumer.setThreadpool(threadpool);
        consumer.setCorethreads(corethreads);
        consumer.setThreads(threads);
        consumer.setQueues(queues);
        consumer.setShareconnections(shareconnections);
        consumer.setUrlMergeProcessor(urlMergeProcessor);

        return consumer;
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#getThis
     */
    @Override
    protected ConsumerBuilder getThis() {
        return this;
    }
}
