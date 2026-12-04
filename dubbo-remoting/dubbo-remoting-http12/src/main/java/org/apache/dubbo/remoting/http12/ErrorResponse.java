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
package org.apache.dubbo.remoting.http12;

import org.apache.dubbo.common.utils.ToStringUtils;

import java.io.Serializable;

/**
 * HTTP 消息与传输中的 {@code ErrorResponse}。承接 {@code Serializable} 的约定。
 */
public class ErrorResponse implements Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 6828386002146790334L;

    /** 状态。由 {@link #setStatus} 更新，{@link #getStatus} 读取。 */
    private String status;

    /** 消息。由 {@link #setMessage} 更新，{@link #getMessage} 读取。 */
    private String message;

    /**
     * 读取状态。
     *
     * @return 状态
     */
    public String getStatus() {
        return status;
    }

    /**
     * 设置状态。
     *
     * @param status 状态
     */
    public void setStatus(String status) {
        this.status = status;
    }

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
     * 转换为字符串。结果取自 {@code ToStringUtils.printToString(this)}。
     */
    @Override
    public String toString() {
        return ToStringUtils.printToString(this);
    }
}
