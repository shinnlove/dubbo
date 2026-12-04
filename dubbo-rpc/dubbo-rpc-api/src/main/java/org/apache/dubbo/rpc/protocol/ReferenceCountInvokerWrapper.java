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
package org.apache.dubbo.rpc.protocol;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.common.constants.LoggerCodeConstants;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * RPC 协议适配中的包装器。承接 {@link org.apache.dubbo.rpc.Invoker} 的约定。
 */
public class ReferenceCountInvokerWrapper<T> implements Invoker<T> {
    /** 记录 ReferenceCountInvokerWrapper 的运行日志。 */
    private final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(ReferenceCountInvokerWrapper.class);

    /** 调用器。保存 {@link #getInvoker} 返回的值。 */
    private final Invoker<T> invoker;

    /** 锁。 */
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    /** 销毁标志。 */
    private final AtomicBoolean destroyed = new AtomicBoolean(false);

    /**
     * 构造时保存调用器。
     *
     * @param invoker 调用器
     */
    public ReferenceCountInvokerWrapper(Invoker<T> invoker) {
        this.invoker = invoker;
    }

    /**
     * 读取URL。结果取自 {@code invoker.getUrl()}。
     *
     * @see org.apache.dubbo.common.Node#getUrl
     */
    @Override
    public URL getUrl() {
        return invoker.getUrl();
    }

    /**
     * 判断可用状态条件是否成立。判定条件为 {@code !destroyed.get() && invoker.isAvailable()}。
     *
     * @see org.apache.dubbo.common.Node#isAvailable
     */
    @Override
    public boolean isAvailable() {
        return !destroyed.get() && invoker.isAvailable();
    }

    /**
     * 相关处理委托给 {@code lock.writeLock}。
     *
     * @see org.apache.dubbo.common.Node#destroy
     */
    @Override
    public void destroy() {
        try {
            int timeout =
                    ConfigurationUtils.getServerShutdownTimeout(invoker.getUrl().getScopeModel());
            boolean locked = lock.writeLock().tryLock(timeout, TimeUnit.MILLISECONDS);
            if (!locked) {
                logger.warn(
                        LoggerCodeConstants.PROTOCOL_CLOSED_SERVER,
                        "",
                        "",
                        "Failed to wait for invocation end in " + timeout + "ms.");
            }
            destroyed.set(true);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            try {
                lock.writeLock().unlock();
            } catch (IllegalMonitorStateException ignore) {
                // ignore if lock failed, maybe in a long invoke
            } catch (Throwable t) {
                logger.warn(
                        LoggerCodeConstants.PROTOCOL_CLOSED_SERVER,
                        "",
                        "",
                        "Unexpected error occurred when releasing write lock, cause: " + t.getMessage(),
                        t);
            }
        }
        invoker.destroy();
    }

    /**
     * 读取接口。结果取自 {@code invoker.getInterface()}。
     *
     * @see org.apache.dubbo.rpc.Invoker#getInterface
     */
    @Override
    public Class<T> getInterface() {
        return invoker.getInterface();
    }

    /**
     * 通过 {@code invoker} 委托执行调用。
     *
     * @param invocation 本次调用描述
     * @see org.apache.dubbo.rpc.Invoker#invoke
     */
    @Override
    public Result invoke(Invocation invocation) throws RpcException {
        try {
            lock.readLock().lock();
            if (destroyed.get()) {
                logger.warn(
                        LoggerCodeConstants.PROTOCOL_CLOSED_SERVER,
                        "",
                        "",
                        "Remote invoker has been destroyed, and unable to invoke anymore.");
                throw new RpcException("This invoker has been destroyed!");
            }
            return invoker.invoke(invocation);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 读取调用器。
     *
     * @return 用于执行目标调用的 Invoker
     */
    public Invoker<T> getInvoker() {
        return invoker;
    }
}
