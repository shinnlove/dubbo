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
package org.apache.dubbo.rpc.cluster.router;

import java.util.List;

/**
 * 保存消费者的候选地址路由所需的{@code needContinueRoute}、结果、消息。
 */
public class RouterResult<T> {
    /** 保存 {@link #isNeedContinueRoute} 返回的值。 */
    private final boolean needContinueRoute;

    /** 结果。保存 {@link #getResult} 返回的值。 */
    private final List<T> result;

    /** 消息。保存 {@link #getMessage} 返回的值。 */
    private final String message;

    /**
     * 构造时保存结果。
     *
     * @param result 结果
     */
    public RouterResult(List<T> result) {
        this.needContinueRoute = true;
        this.result = result;
        this.message = null;
    }

    /**
     * 构造时保存结果、消息。
     *
     * @param result 结果
     * @param message 消息
     */
    public RouterResult(List<T> result, String message) {
        this.needContinueRoute = true;
        this.result = result;
        this.message = message;
    }

    /**
     * 构造时保存{@code needContinueRoute}、结果、消息。
     *
     * @param result 结果
     * @param message 消息
     */
    public RouterResult(boolean needContinueRoute, List<T> result, String message) {
        this.needContinueRoute = needContinueRoute;
        this.result = result;
        this.message = message;
    }

    /**
     * 返回字段 {@code needContinueRoute}。
     *
     * @return 条件是否成立
     */
    public boolean isNeedContinueRoute() {
        return needContinueRoute;
    }

    /**
     * 读取结果。
     *
     * @return 结果
     */
    public List<T> getResult() {
        return result;
    }

    /**
     * 读取消息。
     *
     * @return 消息
     */
    public String getMessage() {
        return message;
    }
}
