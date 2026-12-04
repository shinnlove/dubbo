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
package org.apache.dubbo.remoting.exchange.support.header;

import org.apache.dubbo.common.timer.HashedWheelTimer;
import org.apache.dubbo.common.timer.Timeout;
import org.apache.dubbo.common.timer.TimerTask;
import org.apache.dubbo.remoting.Channel;

import java.util.Collection;
import java.util.concurrent.TimeUnit;

/**
 * 请求与应答的关联中的任务。承接 {@link org.apache.dubbo.common.timer.TimerTask} 的约定。
 */
public abstract class AbstractTimerTask implements TimerTask {

    /** 通道提供者。 */
    private final ChannelProvider channelProvider;

    /** 在 {@link #start} 中通过 {@code newTimeout} 访问的 {@code HashedWheelTimer}。 */
    private final HashedWheelTimer hashedWheelTimer;

    private final Long tick;

    /** 由 {@link #cancel} 更新的状态。 */
    protected volatile boolean cancel = false;

    /** 超时时间。由 {@link #start} 更新的状态。 */
    private volatile Timeout timeout;

    /**
     * 构造时保存通道提供者、{@code hashedWheelTimer}、{@code tick}。
     *
     * @param channelProvider 通道提供者
     */
    AbstractTimerTask(ChannelProvider channelProvider, HashedWheelTimer hashedWheelTimer, Long tick) {
        if (channelProvider == null || hashedWheelTimer == null || tick == null) {
            throw new IllegalArgumentException();
        }
        this.channelProvider = channelProvider;
        this.hashedWheelTimer = hashedWheelTimer;
        this.tick = tick;
        // do not start here because inheritor should set additional timeout parameters before doing task.
    }

    /**
     * 相关处理委托给 {@code channel.getAttribute}。
     *
     * @param channel 通道
     */
    static Long lastRead(Channel channel) {
        return (Long) channel.getAttribute(HeartbeatHandler.KEY_READ_TIMESTAMP);
    }

    /**
     * 相关处理委托给 {@code channel.getAttribute}。
     *
     * @param channel 通道
     */
    static Long lastWrite(Channel channel) {
        return (Long) channel.getAttribute(HeartbeatHandler.KEY_WRITE_TIMESTAMP);
    }

    /**
     * 结果取自 {@code System.currentTimeMillis()}。
     */
    static Long now() {
        return System.currentTimeMillis();
    }

    /**
     * 将 {@code hashedWheelTimer.newTimeout(this, tick, TimeUnit.MILLISECONDS)} 保存到字段 {@code timeout}。
     */
    protected void start() {
        this.timeout = hashedWheelTimer.newTimeout(this, tick, TimeUnit.MILLISECONDS);
    }

    /**
     * 将 {@code true} 保存到字段 {@code cancel}。
     */
    public synchronized void cancel() {
        this.cancel = true;
        this.timeout.cancel();
    }

    /**
     * 超时时间为空时抛出 {@code IllegalArgumentException}。
     * 相关处理委托给 {@code hashedWheelTimer.isStop}。
     *
     * @param timeout 超时时间
     */
    private synchronized void reput(Timeout timeout) {
        if (timeout == null) {
            throw new IllegalArgumentException();
        }

        if (cancel) {
            return;
        }

        if (hashedWheelTimer.isStop() || timeout.isCancelled()) {
            return;
        }

        this.timeout = hashedWheelTimer.newTimeout(timeout.task(), tick, TimeUnit.MILLISECONDS);
    }

    /**
     * 内部调用 {@link #doTask}。
     *
     * @param timeout 超时时间
     * @see org.apache.dubbo.common.timer.TimerTask#run
     */
    @Override
    public synchronized void run(Timeout timeout) throws Exception {
        Collection<Channel> channels = channelProvider.getChannels();
        for (Channel channel : channels) {
            if (!channel.isClosed()) {
                doTask(channel);
            }
        }
        reput(timeout);
    }

    /**
     * 实现 {@code doTask} 时以通道为输入。
     *
     * @param channel 通道
     */
    protected abstract void doTask(Channel channel);

    /**
     * 请求与应答的关联的接口。调用方可通过 {@code getChannels} 使用这一契约。
     */
    interface ChannelProvider {
        /**
         * 读取通道集合。
         *
         * @return 通道集合
         */
        Collection<Channel> getChannels();
    }
}
