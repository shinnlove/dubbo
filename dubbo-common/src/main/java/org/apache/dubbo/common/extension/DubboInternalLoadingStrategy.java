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
package org.apache.dubbo.common.extension;

/**
 * Dubbo SPI 扩展加载中的 {@code DubboInternalLoadingStrategy}。
 * 承接 {@link org.apache.dubbo.common.extension.LoadingStrategy} 的约定。
 *
 * Dubbo internal {@link LoadingStrategy}
 *
 * @since 2.7.7
 */
public class DubboInternalLoadingStrategy implements LoadingStrategy {

    /**
     * 该实现固定返回 {@code "META-INF/dubbo/internal/"}。
     *
     * @see org.apache.dubbo.common.extension.LoadingStrategy#directory
     */
    @Override
    public String directory() {
        return "META-INF/dubbo/internal/";
    }

    /**
     * 读取优先级。
     *
     * @see org.apache.dubbo.common.lang.Prioritized#getPriority
     */
    @Override
    public int getPriority() {
        return MAX_PRIORITY;
    }

    /**
     * 读取名称。该实现固定返回 {@code "DUBBO_INTERNAL"}。
     *
     * @see org.apache.dubbo.common.extension.LoadingStrategy#getName
     */
    @Override
    public String getName() {
        return "DUBBO_INTERNAL";
    }
}
