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

import org.apache.dubbo.config.spring.api.Box;
import org.apache.dubbo.config.spring.api.DemoServiceSon;

/**
 * 测试使用的 {@code DemoServiceSonImpl}，以 {@link org.apache.dubbo.config.spring.api.DemoServiceSon} 作为协作契约。
 */
public class DemoServiceSonImpl implements DemoServiceSon {

    /** 由 {@link #setPrefix} 更新，{@link #getPrefix} 读取。 */
    private String prefix = "say:";

    /**
     * 返回路径中使用 {@code prefix + name} 作为结果。
     *
     * @param name 名称
     */
    public String sayName(String name) {
        return prefix + name;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    public Box getBox() {
        return null;
    }

    /**
     * 读取前缀。
     *
     * @return 前缀
     */
    public String getPrefix() {
        return prefix;
    }

    /**
     * 设置前缀。
     *
     * @param prefix 前缀
     */
    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }
}
