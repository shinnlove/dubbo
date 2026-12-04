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
package org.apache.dubbo.qos.command.impl.channel;

import org.apache.dubbo.common.URL;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import io.netty.buffer.ByteBufAllocator;
import io.netty.channel.Channel;
import io.netty.channel.ChannelConfig;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelId;
import io.netty.channel.ChannelMetadata;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.ChannelProgressivePromise;
import io.netty.channel.ChannelPromise;
import io.netty.channel.EventLoop;
import io.netty.util.Attribute;
import io.netty.util.AttributeKey;
import io.netty.util.AttributeMap;
import io.netty.util.DefaultAttributeMap;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;

/**
 * 测试使用的 {@code MockNettyChannel}，以 {@code Channel} 作为协作契约。
 */
public class MockNettyChannel implements Channel {

    /** 测试使用的本地地址。 */
    InetSocketAddress localAddress;

    /** 测试使用的对端地址。 */
    InetSocketAddress remoteAddress;

    /** 测试使用的远端URL。 */
    private URL remoteUrl;

    /** 保存 {@link #getReceivedObjects} 返回的值。 */
    private List<Object> receivedObjects = new LinkedList<>();

    public static final String ERROR_WHEN_SEND = "error_when_send";
    private CountDownLatch latch;

    /** 测试中创建并持有的 {@code AttributeMap} 实例。 */
    private AttributeMap attributeMap = new DefaultAttributeMap();

    /**
     * 构造时保存远端URL、{@code latch}。
     *
     * @param remoteUrl 远端URL
     */
    public MockNettyChannel(URL remoteUrl, CountDownLatch latch) {
        this.remoteUrl = remoteUrl;
        this.latch = latch;
    }

    /**
     * 其中新建异步写入凭据的步骤交给 {@link #newPromise}。
     *
     * @param msg 消息
     */
    @Override
    public ChannelFuture writeAndFlush(Object msg) {
        receivedObjects.add(msg);
        if (latch != null) {
            latch.countDown();
        }
        return newPromise();
    }

    /**
     * 新建异步写入凭据。
     */
    @Override
    public ChannelPromise newPromise() {
        return new ChannelPromise() {
            @Override
            public Channel channel() {
                return null;
            }

            @Override
            public ChannelPromise setSuccess(Void result) {
                return null;
            }

            @Override
            public ChannelPromise setSuccess() {
                return null;
            }

            @Override
            public boolean trySuccess() {
                return false;
            }

            @Override
            public ChannelPromise setFailure(Throwable cause) {
                return null;
            }

            @Override
            public ChannelPromise addListener(GenericFutureListener<? extends Future<? super Void>> listener) {
                return null;
            }

            @Override
            public ChannelPromise addListeners(GenericFutureListener<? extends Future<? super Void>>... listeners) {
                return null;
            }

            @Override
            public ChannelPromise removeListener(GenericFutureListener<? extends Future<? super Void>> listener) {
                return null;
            }

            @Override
            public ChannelPromise removeListeners(GenericFutureListener<? extends Future<? super Void>>... listeners) {
                return null;
            }

            @Override
            public ChannelPromise sync() throws InterruptedException {
                return null;
            }

            @Override
            public ChannelPromise syncUninterruptibly() {
                return null;
            }

            @Override
            public ChannelPromise await() throws InterruptedException {
                return this;
            }

            @Override
            public ChannelPromise awaitUninterruptibly() {
                return null;
            }

            @Override
            public ChannelPromise unvoid() {
                return null;
            }

            @Override
            public boolean isVoid() {
                return false;
            }

            @Override
            public boolean trySuccess(Void result) {
                return false;
            }

            @Override
            public boolean tryFailure(Throwable cause) {
                return false;
            }

            @Override
            public boolean setUncancellable() {
                return false;
            }

            @Override
            public boolean isSuccess() {
                return false;
            }

            @Override
            public boolean isCancellable() {
                return false;
            }

            @Override
            public Throwable cause() {
                return null;
            }

            @Override
            public boolean await(long timeout, TimeUnit unit) throws InterruptedException {
                return true;
            }

            @Override
            public boolean await(long timeoutMillis) throws InterruptedException {
                return true;
            }

            @Override
            public boolean awaitUninterruptibly(long timeout, TimeUnit unit) {
                return true;
            }

            @Override
            public boolean awaitUninterruptibly(long timeoutMillis) {
                return false;
            }

            @Override
            public Void getNow() {
                return null;
            }

            @Override
            public boolean cancel(boolean mayInterruptIfRunning) {
                return false;
            }

            @Override
            public boolean isCancelled() {
                return false;
            }

            @Override
            public boolean isDone() {
                return false;
            }

            @Override
            public Void get() throws InterruptedException, ExecutionException {
                return null;
            }

            @Override
            public Void get(long timeout, TimeUnit unit)
                    throws InterruptedException, ExecutionException, TimeoutException {
                return null;
            }
        };
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public ChannelProgressivePromise newProgressivePromise() {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public ChannelFuture newSucceededFuture() {
        return null;
    }

    /**
     * 新建失败异步结果。该实现固定返回 {@code null}。
     *
     * @param cause 异常原因
     */
    @Override
    public ChannelFuture newFailedFuture(Throwable cause) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public ChannelPromise voidPromise() {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public ChannelId id() {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public EventLoop eventLoop() {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public Channel parent() {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public ChannelConfig config() {
        return null;
    }

    /**
     * 判断打开条件是否成立。该实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isOpen() {
        return false;
    }

    /**
     * 判断已注册条件是否成立。该实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isRegistered() {
        return false;
    }

    /**
     * 判断活跃状态条件是否成立。该实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isActive() {
        return false;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public ChannelMetadata metadata() {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public SocketAddress localAddress() {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public SocketAddress remoteAddress() {
        return null;
    }

    /**
     * 关闭异步结果。该实现固定返回 {@code null}。
     */
    @Override
    public ChannelFuture closeFuture() {
        return null;
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isWritable() {
        return false;
    }

    /**
     * 该实现固定返回 {@code 0}。
     */
    @Override
    public long bytesBeforeUnwritable() {
        return 0;
    }

    /**
     * 该实现固定返回 {@code 0}。
     */
    @Override
    public long bytesBeforeWritable() {
        return 0;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public Unsafe unsafe() {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public ChannelPipeline pipeline() {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public ByteBufAllocator alloc() {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param localAddress 本地地址
     */
    @Override
    public ChannelFuture bind(SocketAddress localAddress) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param remoteAddress 对端地址
     */
    @Override
    public ChannelFuture connect(SocketAddress remoteAddress) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param remoteAddress 对端地址
     * @param localAddress 本地地址
     */
    @Override
    public ChannelFuture connect(SocketAddress remoteAddress, SocketAddress localAddress) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public ChannelFuture disconnect() {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public ChannelFuture close() {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public ChannelFuture deregister() {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param localAddress 本地地址
     * @param promise 异步写入凭据
     */
    @Override
    public ChannelFuture bind(SocketAddress localAddress, ChannelPromise promise) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param remoteAddress 对端地址
     * @param promise 异步写入凭据
     */
    @Override
    public ChannelFuture connect(SocketAddress remoteAddress, ChannelPromise promise) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param remoteAddress 对端地址
     * @param localAddress 本地地址
     * @param promise 异步写入凭据
     */
    @Override
    public ChannelFuture connect(SocketAddress remoteAddress, SocketAddress localAddress, ChannelPromise promise) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param promise 异步写入凭据
     */
    @Override
    public ChannelFuture disconnect(ChannelPromise promise) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param promise 异步写入凭据
     */
    @Override
    public ChannelFuture close(ChannelPromise promise) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param promise 异步写入凭据
     */
    @Override
    public ChannelFuture deregister(ChannelPromise promise) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public Channel read() {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param msg 消息
     */
    @Override
    public ChannelFuture write(Object msg) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param msg 消息
     * @param promise 异步写入凭据
     */
    @Override
    public ChannelFuture write(Object msg, ChannelPromise promise) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public Channel flush() {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param msg 消息
     * @param promise 异步写入凭据
     */
    @Override
    public ChannelFuture writeAndFlush(Object msg, ChannelPromise promise) {
        return null;
    }

    /**
     * 结果取自 {@code attributeMap.attr(key)}。
     *
     * @param key 键
     */
    @Override
    public <T> Attribute<T> attr(AttributeKey<T> key) {
        return attributeMap.attr(key);
    }

    /**
     * 检查当前状态。判定条件为 {@code attributeMap.hasAttr(key)}。
     *
     * @param key 键
     * @return 条件是否成立
     */
    @Override
    public <T> boolean hasAttr(AttributeKey<T> key) {
        return attributeMap.hasAttr(key);
    }

    /**
     * 按本类型的自然顺序与另一对象比较。该实现固定返回 {@code 0}。
     */
    @Override
    public int compareTo(Channel o) {
        return 0;
    }

    /**
     * 返回字段 {@code receivedObjects}。
     */
    public List<Object> getReceivedObjects() {
        return receivedObjects;
    }
}
