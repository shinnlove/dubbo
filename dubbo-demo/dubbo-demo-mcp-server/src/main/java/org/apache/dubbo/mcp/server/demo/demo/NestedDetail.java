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
package org.apache.dubbo.mcp.server.demo.demo;

/**
 * 保存MCP 服务适配所需的{@code detailInfo}、值。
 */
public class NestedDetail {
    /** 由 {@link #setDetailInfo} 更新，{@link #getDetailInfo} 读取。 */
    private String detailInfo;

    /** 值。由 {@link #setValue} 更新，{@link #getValue} 读取。 */
    private Double value;

    // Default constructor
    public NestedDetail() {}

    // Getters and Setters
    /**
     * 返回字段 {@code detailInfo}。
     */
    public String getDetailInfo() {
        return detailInfo;
    }

    /**
     * 将 {@code detailInfo} 保存到字段 {@code detailInfo}。
     */
    public void setDetailInfo(String detailInfo) {
        this.detailInfo = detailInfo;
    }

    /**
     * 读取值。
     *
     * @return 值
     */
    public Double getValue() {
        return value;
    }

    /**
     * 设置值。
     *
     * @param value 值
     */
    public void setValue(Double value) {
        this.value = value;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "NestedDetail{" + "detailInfo='" + detailInfo + '\'' + ", value=" + value + '}';
    }
}
