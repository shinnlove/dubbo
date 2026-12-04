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
package org.apache.dubbo.common.utils;

/**
 * 保存框架公共工具所需的值。
 *
 * Helper Class for hold a value.
 */
public class Holder<T> {

    /** 值。由 {@link #set} 更新，{@link #get} 读取。 */
    private volatile T value;

    /**
     * 设置值。
     *
     * @param value 值
     */
    public void set(T value) {
        this.value = value;
    }

    /**
     * 读取值。
     */
    public T get() {
        return value;
    }
}
