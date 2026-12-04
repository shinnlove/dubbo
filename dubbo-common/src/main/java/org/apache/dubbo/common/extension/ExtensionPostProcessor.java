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
 * Dubbo SPI 扩展加载的接口。调用方可通过 {@code postProcessBeforeInitialization} 使用这一契约。
 *
 * A Post-processor called before or after extension initialization.
 */
public interface ExtensionPostProcessor {

    /**
     * 返回路径中使用 {@code instance} 作为结果。
     *
     * @param instance 实例
     * @param name 名称
     */
    default Object postProcessBeforeInitialization(Object instance, String name) throws Exception {
        return instance;
    }

    /**
     * 返回路径中使用 {@code instance} 作为结果。
     *
     * @param instance 实例
     * @param name 名称
     */
    default Object postProcessAfterInitialization(Object instance, String name) throws Exception {
        return instance;
    }
}
