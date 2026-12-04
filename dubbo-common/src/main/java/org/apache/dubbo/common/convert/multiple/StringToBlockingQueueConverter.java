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
package org.apache.dubbo.common.convert.multiple;

import org.apache.dubbo.rpc.model.FrameworkModel;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.BlockingQueue;

/**
 * 在 Dubbo SPI 配置中以 {@code string-to-blocking-queue} 登记到 {@link org.apache.dubbo.common.convert.multiple.MultiValueConverter}。
 * 所在模块负责配置值类型转换。
 *
 * The class to convert {@link String} to {@link BlockingDeque}-based value
 *
 * @since 2.7.6
 */
public class StringToBlockingQueueConverter extends StringToIterableConverter<BlockingQueue> {
    /**
     * 将 {@code frameworkModel} 传给父类构造器。
     *
     * @param frameworkModel 框架作用域模型
     */
    public StringToBlockingQueueConverter(FrameworkModel frameworkModel) {
        super(frameworkModel);
    }

    /**
     * 新建并返回 {@code ArrayBlockingQueue}。
     *
     * @param size 大小
     * @see org.apache.dubbo.common.convert.multiple.StringToIterableConverter#createMultiValue
     */
    @Override
    protected BlockingQueue createMultiValue(int size, Class<?> multiValueType) {
        return new ArrayBlockingQueue(size);
    }
}
