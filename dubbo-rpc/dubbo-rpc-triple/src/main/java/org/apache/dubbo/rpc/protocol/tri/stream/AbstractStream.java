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
package org.apache.dubbo.rpc.protocol.tri.stream;

import org.apache.dubbo.common.threadpool.serial.SerializingExecutor;
import org.apache.dubbo.common.utils.ClassUtils;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.util.concurrent.Executor;

/**
 * Triple 协议调用中的 {@code AbstractStream}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.stream.Stream} 的约定。
 *
 * An abstract stream implementation.
 */
public abstract class AbstractStream implements Stream {

    /** 执行器。由 {@link #setExecutor} 更新的状态。 */
    protected Executor executor;

    /** 框架作用域模型。 */
    protected final FrameworkModel frameworkModel;

    private static final boolean HAS_PROTOBUF = ClassUtils.hasProtobuf();

    /**
     * 构造时保存框架作用域模型。
     *
     * @param executor 执行器
     * @param frameworkModel 框架作用域模型
     */
    public AbstractStream(Executor executor, FrameworkModel frameworkModel) {
        this.executor = new SerializingExecutor(executor);
        this.frameworkModel = frameworkModel;
    }

    /**
     * 将 {@code new SerializingExecutor(executor)} 保存到字段 {@code executor}。
     *
     * @param executor 执行器
     */
    public void setExecutor(Executor executor) {
        this.executor = new SerializingExecutor(executor);
    }

    /**
     * 返回字段 {@code HAS_PROTOBUF}。
     *
     * @return 条件是否成立
     */
    public static boolean getGrpcStatusDetailEnabled() {
        return HAS_PROTOBUF;
    }
}
