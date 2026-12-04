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
package org.apache.dubbo.config.bootstrap.builders;

import org.apache.dubbo.config.ArgumentConfig;

/**
 * Dubbo 启动配置中的构建器。处理入口为 {@code build}。
 *
 * This is a builder for build {@link ArgumentConfig}.
 * @since 2.7
 */
public class ArgumentBuilder {
    /**
     * 下标。由 {@link #index} 更新的状态。
     *
     * The argument index: index -1 represents not set
     */
    private Integer index = -1;

    /**
     * 类型。由 {@link #type} 更新的状态。
     *
     * Argument type
     */
    private String type;

    /**
     * 回调。由 {@link #callback} 更新的状态。
     *
     * Whether the argument is the callback interface
     */
    private Boolean callback;

    /**
     * 新建并返回 {@code ArgumentBuilder}。
     */
    public static ArgumentBuilder newBuilder() {
        return new ArgumentBuilder();
    }

    /**
     * 设置下标。返回当前对象以便连续配置。
     *
     * @param index 下标
     */
    public ArgumentBuilder index(Integer index) {
        this.index = index;
        return this;
    }

    /**
     * 设置类型。返回当前对象以便连续配置。
     *
     * @param type 类型
     */
    public ArgumentBuilder type(String type) {
        this.type = type;
        return this;
    }

    /**
     * 设置回调。返回当前对象以便连续配置。
     *
     * @param callback 回调
     */
    public ArgumentBuilder callback(Boolean callback) {
        this.callback = callback;
        return this;
    }

    /**
     * 相关处理委托给 {@code argumentConfig.setIndex}。
     */
    public ArgumentConfig build() {
        ArgumentConfig argumentConfig = new ArgumentConfig();
        argumentConfig.setIndex(index);
        argumentConfig.setType(type);
        argumentConfig.setCallback(callback);
        return argumentConfig;
    }
}
