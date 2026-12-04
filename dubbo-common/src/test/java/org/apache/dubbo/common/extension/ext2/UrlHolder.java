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
package org.apache.dubbo.common.extension.ext2;

import org.apache.dubbo.common.URL;

public class UrlHolder {
    /** 由 {@link #setNum} 更新，{@link #getNum} 读取。 */
    private Double Num;

    /** 由 {@link #setUrl} 更新，{@link #getUrl} 读取。 */
    private URL url;

    /** 由 {@link #setName} 更新，{@link #getName} 读取。 */
    private String name;

    /** 由 {@link #setAge} 更新，{@link #getAge} 读取。 */
    private int age;

    /**
     * 读取数量。
     *
     * @return 数量
     */
    public Double getNum() {
        return Num;
    }

    /**
     * 将 {@code num} 保存到字段 {@code Num}。
     *
     * @param num 数量
     */
    public void setNum(Double num) {
        Num = num;
    }

    /**
     * 读取URL。
     *
     * @return URL
     */
    public URL getUrl() {
        return url;
    }

    /**
     * 设置URL。
     *
     * @param url 本次操作使用的 URL
     */
    public void setUrl(URL url) {
        this.url = url;
    }

    /**
     * 读取名称。
     *
     * @return 名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置名称。
     *
     * @param name 名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 返回字段 {@code age}。
     */
    public int getAge() {
        return age;
    }

    /**
     * 将 {@code age} 保存到字段 {@code age}。
     */
    public void setAge(int age) {
        this.age = age;
    }
}
