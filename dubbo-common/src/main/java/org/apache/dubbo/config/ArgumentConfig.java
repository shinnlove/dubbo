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
package org.apache.dubbo.config;

import org.apache.dubbo.config.annotation.Argument;
import org.apache.dubbo.config.support.Parameter;

import java.io.Serializable;

/**
 * Dubbo 配置中的 {@code ArgumentConfig}。承接 {@code Serializable} 的约定。
 *
 * The method arguments configuration
 *
 * @export
 */
public class ArgumentConfig implements Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -2165482463925213595L;

    /**
     * 下标。由 {@link #setIndex} 更新，{@link #getIndex} 读取。
     *
     * The argument index: index -1 represents not set
     */
    private Integer index = -1;

    /**
     * 类型。由 {@link #setType} 更新，{@link #getType} 读取。
     *
     * Argument type
     */
    private String type;

    /**
     * 回调。由 {@link #setCallback} 更新，{@link #isCallback} 读取。
     *
     * Whether the argument is the callback interface
     */
    private Boolean callback;

    public ArgumentConfig() {}

    /**
     * 使用实参 创建 {@code ArgumentConfig}。
     *
     * @param argument 实参
     */
    public ArgumentConfig(Argument argument) {
        this.index = argument.index();
        this.type = argument.type();
        this.callback = argument.callback();
    }

    /**
     * 读取下标。
     *
     * @return 下标
     */
    @Parameter(excluded = true)
    public Integer getIndex() {
        return index;
    }

    /**
     * 设置下标。
     *
     * @param index 下标
     */
    public void setIndex(Integer index) {
        this.index = index;
    }

    /**
     * 读取类型。
     *
     * @return 类型
     */
    @Parameter(excluded = true)
    public String getType() {
        return type;
    }

    /**
     * 设置类型。
     *
     * @param type 类型
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * 设置回调。
     *
     * @param callback 回调
     */
    public void setCallback(Boolean callback) {
        this.callback = callback;
    }

    /**
     * 读取回调。
     *
     * @return 布尔结果
     */
    public Boolean isCallback() {
        return callback;
    }
}
