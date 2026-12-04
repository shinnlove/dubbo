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
package org.apache.dubbo.config.spring6.utils;

import java.io.Serializable;

/**
 * 测试使用的 {@code HelloResponse}，以 {@code Serializable} 作为协作契约。
 */
public class HelloResponse implements Serializable {
    /** 由 {@link #setResponse} 更新，{@link #getResponse} 读取。 */
    private String response;

    /**
     * 构造时保存响应。
     *
     * @param response 响应
     */
    public HelloResponse(String response) {
        this.response = response;
    }

    /**
     * 读取响应。
     *
     * @return 响应
     */
    public String getResponse() {
        return response;
    }

    /**
     * 设置响应。
     *
     * @param response 响应
     */
    public void setResponse(String response) {
        this.response = response;
    }
}
