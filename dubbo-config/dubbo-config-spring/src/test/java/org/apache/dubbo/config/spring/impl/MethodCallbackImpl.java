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
package org.apache.dubbo.config.spring.impl;

import org.apache.dubbo.config.spring.api.MethodCallback;

import javax.annotation.PostConstruct;

import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * 测试使用的 {@code MethodCallbackImpl}，以 {@link org.apache.dubbo.config.spring.api.MethodCallback} 作为协作契约。
 */
public class MethodCallbackImpl implements MethodCallback {
    /** 保存 {@link #getOnInvoke1} 返回的值。 */
    private String onInvoke1 = "";

    /** 测试中创建并持有的 {@code Object} 实例。 */
    private final Object lock = new Object();

    /** 保存 {@link #getOnReturn1} 返回的值。 */
    private String onReturn1 = "";

    /** 保存 {@link #getOnThrow1} 返回的值。 */
    private String onThrow1 = "";

    /** 保存 {@link #getOnInvoke2} 返回的值。 */
    private String onInvoke2 = "";

    /** 保存 {@link #getOnReturn2} 返回的值。 */
    private String onReturn2 = "";

    /** 保存 {@link #getOnThrow2} 返回的值。 */
    private String onThrow2 = "";

    /** 从测试用 Spring 容器注入的 {@code Environment}。 */
    @Autowired
    private Environment environment;

    /** 从测试用 Spring 容器注入的 {@code ApplicationContext}。 */
    @Autowired
    private ApplicationContext context;

    /** 测试中创建并持有的 {@code AtomicInteger} 实例。 */
    public static AtomicInteger cnt = new AtomicInteger();

    /**
     * 将处理委托给下层对象。具体调用 {@code checkInjection()}。
     */
    @PostConstruct
    protected void init() {
        checkInjection();
    }

    /**
     * 内部调用 {@link #checkInjection}。
     *
     * @param request 请求
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void oninvoke1(String request) {
        try {
            checkInjection();
            checkTranscation();
            synchronized (lock) {
                this.onInvoke1 += "dubbo invoke success!";
            }
        } catch (Exception e) {
            synchronized (lock) {
                this.onInvoke1 += e.toString();
            }
            throw e;
        }
    }

    /**
     * 内部调用 {@link #checkInjection}。
     *
     * @param request 请求
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void oninvoke2(String request) {
        try {
            checkInjection();
            checkTranscation();
            synchronized (lock) {
                this.onInvoke2 += "dubbo invoke success(2)!";
            }
        } catch (Exception e) {
            synchronized (lock) {
                this.onInvoke2 += e.toString();
            }
            throw e;
        }
    }

    /**
     * 内部调用 {@link #checkInjection}。
     *
     * @param response 响应
     * @param request 请求
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onreturn1(String response, String request) {
        try {
            checkInjection();
            checkTranscation();
            synchronized (lock) {
                this.onReturn1 += "dubbo return success!";
            }
        } catch (Exception e) {
            synchronized (lock) {
                this.onReturn1 += e.toString();
            }
            throw e;
        } finally {
            cnt.incrementAndGet();
        }
    }

    /**
     * 内部调用 {@link #checkInjection}。
     *
     * @param response 响应
     * @param request 请求
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onreturn2(String response, String request) {
        try {
            checkInjection();
            checkTranscation();
            synchronized (lock) {
                this.onReturn2 += "dubbo return success(2)!";
            }
        } catch (Exception e) {
            synchronized (lock) {
                this.onReturn2 += e.toString();
            }
            throw e;
        } finally {
            cnt.incrementAndGet();
        }
    }

    /**
     * 内部调用 {@link #checkInjection}。
     *
     * @param request 请求
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onthrow1(Throwable ex, String request) {
        try {
            checkInjection();
            checkTranscation();
            synchronized (lock) {
                this.onThrow1 += "dubbo throw exception!";
            }
        } catch (Exception e) {
            synchronized (lock) {
                this.onThrow1 += e.toString();
            }
            throw e;
        }
    }

    /**
     * 内部调用 {@link #checkInjection}。
     *
     * @param request 请求
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onthrow2(Throwable ex, String request) {
        try {
            checkInjection();
            checkTranscation();
            synchronized (lock) {
                this.onThrow2 += "dubbo throw exception(2)!";
            }
        } catch (Exception e) {
            synchronized (lock) {
                this.onThrow2 += e.toString();
            }
            throw e;
        }
    }

    /**
     * 返回字段 {@code onInvoke1}。
     */
    public String getOnInvoke1() {
        return this.onInvoke1;
    }

    /**
     * 返回字段 {@code onReturn1}。
     */
    public String getOnReturn1() {
        return this.onReturn1;
    }

    /**
     * 返回字段 {@code onThrow1}。
     */
    public String getOnThrow1() {
        return this.onThrow1;
    }

    /**
     * 返回字段 {@code onInvoke2}。
     */
    public String getOnInvoke2() {
        return this.onInvoke2;
    }

    /**
     * 返回字段 {@code onReturn2}。
     */
    public String getOnReturn2() {
        return this.onReturn2;
    }

    /**
     * 返回字段 {@code onThrow2}。
     */
    public String getOnThrow2() {
        return this.onThrow2;
    }

    /**
     * 配置环境为空时抛出 {@code IllegalStateException}。
     */
    private void checkInjection() {
        if (environment == null) {
            throw new IllegalStateException("environment is null");
        }
        if (context == null) {
            throw new IllegalStateException("application context is null");
        }
    }

    /**
     * {@code !TransactionSynchronizationManager.isActualTransactionActive()} 成立时抛出 {@code IllegalStateException}。
     * 相关处理委托给 {@code TransactionSynchronizationManager.isActualTransactionActive}。
     */
    private void checkTranscation() {
        if (!TransactionSynchronizationManager.isActualTransactionActive()) {
            throw new IllegalStateException("No active transaction");
        }
    }
}
