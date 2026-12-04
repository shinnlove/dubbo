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
package com.pojo;

public class Demo1 {
    /** 由 {@link #setSimple} 更新，{@link #getSimple} 读取。 */
    private Simple simple;

    /**
     * 读取简单。
     *
     * @return 简单
     */
    public Simple getSimple() {
        return simple;
    }

    /**
     * 设置简单。
     *
     * @param simple 简单
     */
    public void setSimple(Simple simple) {
        this.simple = simple;
    }
}
