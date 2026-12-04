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
package org.apache.dubbo.common.config.configcenter;

/**
 * 保存Dubbo 配置所需的内容、{@code ticket}。
 *
 * Hold content and version information
 */
public class ConfigItem {

    /**
     * 内容。由 {@link #setContent} 更新，{@link #getContent} 读取。
     *
     * configure item content.
     */
    private String content;

    /**
     * 由 {@link #setTicket} 更新，{@link #getTicket} 读取。
     *
     * version information corresponding to the current configure item.
     */
    private Object ticket;

    /**
     * 读取内容。
     *
     * @return 内容
     */
    public String getContent() {
        return content;
    }

    /**
     * 设置内容。
     *
     * @param content 内容
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * 返回字段 {@code ticket}。
     */
    public Object getTicket() {
        return ticket;
    }

    /**
     * 将 {@code ticket} 保存到字段 {@code ticket}。
     */
    public void setTicket(Object ticket) {
        this.ticket = ticket;
    }

    /**
     * 构造时保存内容、{@code ticket}。
     *
     * @param content 内容
     */
    public ConfigItem(String content, Object ticket) {
        this.content = content;
        this.ticket = ticket;
    }

    public ConfigItem() {}
}
