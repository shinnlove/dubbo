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

/**
 * HTTP 消息与传输使用的枚举。
 * 可选值包括 {@code OK}、{@code CREATED}、{@code ACCEPTED}、{@code NO_CONTENT}。
 */
public enum HttpStatus {
    OK(200),
    CREATED(201),
    ACCEPTED(202),
    NO_CONTENT(204),
    MOVED_PERMANENTLY(301),
    FOUND(302),
    BAD_REQUEST(400),
    UNAUTHORIZED(401),
    FORBIDDEN(403),
    NOT_FOUND(404),
    METHOD_NOT_ALLOWED(405),
    NOT_ACCEPTABLE(406),
    /** 请求超时时间的取值为 {@code (408)}。 */
    REQUEST_TIMEOUT(408),
    CONFLICT(409),
    UNSUPPORTED_MEDIA_TYPE(415),
    INTERNAL_SERVER_ERROR(500);

    /** 代码。保存 {@link #getCode} 返回的值。 */
    private final int code;

    /** 状态字符串。保存 {@link #getStatusString} 返回的值。 */
    private final String statusString;

    /**
     * 构造时保存代码。
     *
     * @param code 代码
     */
    HttpStatus(int code) {
        this.code = code;
        this.statusString = String.valueOf(code);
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
     * 读取状态字符串。
     *
     * @return 状态字符串
     */
    public String getStatusString() {
        return statusString;
    }
}
