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
 * 保存MCP 服务适配所需的消息、成功、代码。
 */
public class ComplexResponse {
    /** 消息。由 {@link #setMessage} 更新，{@link #getMessage} 读取。 */
    private String message;

    /** 成功。由 {@link #setSuccess} 更新，{@link #isSuccess} 读取。 */
    private boolean success;

    /** 代码。由 {@link #setCode} 更新，{@link #getCode} 读取。 */
    private int code;

    // Default constructor
    public ComplexResponse() {}

    /**
     * 构造时保存消息、成功、代码。
     *
     * @param message 消息
     * @param success 成功
     * @param code 代码
     */
    public ComplexResponse(String message, boolean success, int code) {
        this.message = message;
        this.success = success;
        this.code = code;
    }

    // Getters and Setters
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
     * 读取成功。
     *
     * @return 条件是否成立
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * 设置成功。
     *
     * @param success 成功
     */
    public void setSuccess(boolean success) {
        this.success = success;
    }

    /**
     * 读取代码。
     *
     * @return 代码
     */
    public int getCode() {
        return code;
    }

    /**
     * 设置代码。
     *
     * @param code 代码
     */
    public void setCode(int code) {
        this.code = code;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "ComplexResponse{" + "message='" + message + '\'' + ", success=" + success + ", code=" + code + '}';
    }
}
