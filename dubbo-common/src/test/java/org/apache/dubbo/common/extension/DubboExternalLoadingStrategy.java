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
 * 测试使用的 {@code DubboExternalLoadingStrategy}，以 {@link org.apache.dubbo.common.extension.LoadingStrategy} 作为协作契约。
 *
 * Dubbo external {@link LoadingStrategy} for testing
 *
 * @since 2.7.7
 */
public class DubboExternalLoadingStrategy implements LoadingStrategy {

    /**
     * 该实现固定返回 {@code "META-INF/dubbo/external/"}。
     */
    @Override
    public String directory() {
        return "META-INF/dubbo/external/";
    }

    /**
     * 此实现固定返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean overridden() {
        return true;
    }

    /**
     * 读取优先级。
     *
     * @return 优先级
     */
    @Override
    public int getPriority() {
        return MAX_PRIORITY + 1;
    }
}
