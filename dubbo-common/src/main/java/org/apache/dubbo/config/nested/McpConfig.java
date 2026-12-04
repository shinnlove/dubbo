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
package org.apache.dubbo.config.nested;

import org.apache.dubbo.config.support.Nested;

import java.io.Serializable;

/**
 * Dubbo 配置中的 {@code McpConfig}。承接 {@code Serializable} 的约定。
 */
public class McpConfig implements Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 6943417856234001947L;

    /**
     * 启用标志。由 {@link #setEnabled} 更新，{@link #getEnabled} 读取。
     *
     * Whether to enable MCP Server support
     * <p>The default value is 'true'.
     */
    private Boolean enabled;

    /**
     * 端口。由 {@link #setPort} 更新，{@link #getPort} 读取。
     *
     * The port of MCP Server
     * <p>The default value is '0'.
     */
    private Integer port;

    /**
     * 路径。由 {@link #setPath} 更新，{@link #getPath} 读取。
     *
     * the path of mcp
     */
    @Nested
    private MCPPath path;

    /**
     * 协议。由 {@link #setProtocol} 更新，{@link #getProtocol} 读取。
     *
     * streamable or sse
     */
    private String protocol;

    /**
     * 由 {@link #setSessionTimeout} 更新，{@link #getSessionTimeout} 读取。
     *
     * Session timeout in milliseconds for long connection
     * unit: seconds
     */
    private Integer sessionTimeout;

    /**
     * 读取启用标志。
     *
     * @return 启用标志
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置启用标志。
     *
     * @param enabled 启用标志
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 读取端口。
     *
     * @return 端口
     */
    public Integer getPort() {
        return port;
    }

    /**
     * 设置端口。
     *
     * @param port 端口
     */
    public void setPort(Integer port) {
        this.port = port;
    }

    /**
     * 读取路径。
     *
     * @return 路径
     */
    public MCPPath getPath() {
        return path;
    }

    /**
     * 设置路径。
     *
     * @param path 路径
     */
    public void setPath(MCPPath path) {
        this.path = path;
    }

    /**
     * 读取协议。
     *
     * @return 协议
     */
    public String getProtocol() {
        return protocol;
    }

    /**
     * 设置协议。
     *
     * @param protocol 协议
     */
    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    /**
     * 返回字段 {@code sessionTimeout}。
     */
    public Integer getSessionTimeout() {
        return sessionTimeout;
    }

    /**
     * 将 {@code sessionTimeout} 保存到字段 {@code sessionTimeout}。
     */
    public void setSessionTimeout(Integer sessionTimeout) {
        this.sessionTimeout = sessionTimeout;
    }

    /**
     * Dubbo 配置中的 {@code MCPPath}。承接 {@code Serializable} 的约定。
     */
    public static class MCPPath implements Serializable {

        /** Java 序列化使用的类版本标识。 */
        private static final long serialVersionUID = 6943417856234837947L;

        /**
         * 消息。由 {@link #setMessage} 更新，{@link #getMessage} 读取。
         *
         * The path of mcp message
         * <p>The default value is '/mcp/message'.
         */
        private String message;

        /**
         * 由 {@link #setSse} 更新，{@link #getSse} 读取。
         *
         * The path of mcp sse
         * <p>The default value is '/mcp/sse'.
         */
        private String sse;

        /**
         * 读取消息。
         *
         * @return 消息
         */
        public String getMessage() {
            return message;
        }

        /**
         * 设置消息。
         *
         * @param message 消息
         */
        public void setMessage(String message) {
            this.message = message;
        }

        /**
         * 返回字段 {@code sse}。
         */
        public String getSse() {
            return sse;
        }

        /**
         * 将 {@code sse} 保存到字段 {@code sse}。
         */
        public void setSse(String sse) {
            this.sse = sse;
        }
    }
}
