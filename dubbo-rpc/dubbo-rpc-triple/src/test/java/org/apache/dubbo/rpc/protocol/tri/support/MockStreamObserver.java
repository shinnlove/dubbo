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
package org.apache.dubbo.rpc.protocol.tri.support;

import org.apache.dubbo.common.stream.StreamObserver;

import java.util.concurrent.CountDownLatch;

/**
 * 测试使用的 {@code MockStreamObserver}，以 {@link org.apache.dubbo.common.stream.StreamObserver} 作为协作契约。
 *
 * Usually use it to simulate a outboundMessageSubscriber
 */
public class MockStreamObserver implements StreamObserver<String> {
    /** 由 {@link #onNext} 更新，{@link #getOnNextData} 读取。 */
    private String onNextData;

    /** 由 {@link #onError} 更新，{@link #getOnErrorThrowable} 读取。 */
    private Throwable onErrorThrowable;

    /** 由 {@link #onCompleted} 更新，{@link #isOnCompleted} 读取。 */
    private boolean onCompleted;

    /** 保存 {@link #getLatch} 返回的值。 */
    private CountDownLatch latch = new CountDownLatch(1);

    /**
     * 将 {@code data} 保存到字段 {@code onNextData}。
     *
     * @param data 数据
     */
    @Override
    public void onNext(String data) {
        onNextData = data;
    }

    /**
     * 将 {@code throwable} 保存到字段 {@code onErrorThrowable}。
     *
     * @param throwable 异常对象
     */
    @Override
    public void onError(Throwable throwable) {
        onErrorThrowable = throwable;
    }

    /**
     * 将 {@code true} 保存到字段 {@code onCompleted}。
     */
    @Override
    public void onCompleted() {
        onCompleted = true;
        latch.countDown();
    }

    /**
     * 返回字段 {@code onNextData}。
     */
    public String getOnNextData() {
        return onNextData;
    }

    /**
     * 返回字段 {@code onErrorThrowable}。
     */
    public Throwable getOnErrorThrowable() {
        return onErrorThrowable;
    }

    /**
     * 返回字段 {@code onCompleted}。
     *
     * @return 条件是否成立
     */
    public boolean isOnCompleted() {
        return onCompleted;
    }

    /**
     * 返回字段 {@code latch}。
     */
    public CountDownLatch getLatch() {
        return latch;
    }
}
