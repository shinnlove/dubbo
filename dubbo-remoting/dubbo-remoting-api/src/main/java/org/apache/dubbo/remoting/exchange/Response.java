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
package org.apache.dubbo.remoting.exchange;

import org.apache.dubbo.common.diagnostics.DiagnosticSpan;

import static org.apache.dubbo.common.constants.CommonConstants.HEARTBEAT_EVENT;

/**
 * 交换层应答，保留与请求一致的 ID、状态码和结果或错误信息。消费端据此完成对应的 DefaultFuture。
 */
public class Response {

    /**
     * ok.
     */
    public static final byte OK = 20;

    /**
     * serialization error
     */
    public static final byte SERIALIZATION_ERROR = 25;

    /**
     * 客户端超时时间的取值为 {@code 30}。
     *
     * client side timeout.
     */
    public static final byte CLIENT_TIMEOUT = 30;

    /**
     * 服务端超时时间的取值为 {@code 31}。
     *
     * server side timeout.
     */
    public static final byte SERVER_TIMEOUT = 31;

    /**
     * channel inactive, directly return the unfinished requests.
     */
    public static final byte CHANNEL_INACTIVE = 35;

    /**
     * request format error.
     */
    public static final byte BAD_REQUEST = 40;

    /**
     * response format error.
     */
    public static final byte BAD_RESPONSE = 50;

    /**
     * service not found.
     */
    public static final byte SERVICE_NOT_FOUND = 60;

    /**
     * service error.
     */
    public static final byte SERVICE_ERROR = 70;

    /**
     * internal server error.
     */
    public static final byte SERVER_ERROR = 80;

    /**
     * internal server error.
     */
    public static final byte CLIENT_ERROR = 90;

    /**
     * server side threadpool exhausted and quick return.
     */
    public static final byte SERVER_THREADPOOL_EXHAUSTED_ERROR = 100;

    /** 由 {@link #setId} 更新，{@link #getId} 读取。 */
    private long mId = 0;

    /** 由 {@link #setDiagnosticSpan} 更新，{@link #getDiagnosticSpan} 读取。 */
    private transient DiagnosticSpan diagnosticSpan;

    /**
     * 将 {@code span} 保存到字段 {@code diagnosticSpan}。
     *
     * @param span 跨度
     */
    public void setDiagnosticSpan(DiagnosticSpan span) {
        diagnosticSpan = span;
    }

    /**
     * 返回字段 {@code diagnosticSpan}。
     */
    public DiagnosticSpan getDiagnosticSpan() {
        return diagnosticSpan;
    }

    /** 由 {@link #setVersion} 更新，{@link #getVersion} 读取。 */
    private String mVersion;

    /** 由 {@link #setStatus} 更新，{@link #getStatus} 读取。 */
    private byte mStatus = OK;

    /** 由 {@code setEvent} 更新，{@link #isEvent} 读取。 */
    private boolean mEvent = false;

    /** 由 {@link #setErrorMessage} 更新，{@link #getErrorMessage} 读取。 */
    private String mErrorMsg;

    /** 由 {@code setEvent} 更新，{@link #getResult} 读取。 */
    private Object mResult;

    public Response() {}

    /**
     * 构造时保存{@code mId}。
     *
     * @param id 标识
     */
    public Response(long id) {
        mId = id;
    }

    /**
     * 构造时保存{@code mId}、{@code mVersion}。
     *
     * @param id 标识
     * @param version 版本
     */
    public Response(long id, String version) {
        mId = id;
        mVersion = version;
    }

    /**
     * 返回字段 {@code mId}。
     *
     * @return 标识
     */
    public long getId() {
        return mId;
    }

    /**
     * 将 {@code id} 保存到字段 {@code mId}。
     *
     * @param id 标识
     */
    public void setId(long id) {
        mId = id;
    }

    /**
     * 返回字段 {@code mVersion}。
     *
     * @return 版本
     */
    public String getVersion() {
        return mVersion;
    }

    /**
     * 将 {@code version} 保存到字段 {@code mVersion}。
     *
     * @param version 版本
     */
    public void setVersion(String version) {
        mVersion = version;
    }

    /**
     * 返回字段 {@code mStatus}。
     *
     * @return 状态
     */
    public byte getStatus() {
        return mStatus;
    }

    /**
     * 将 {@code status} 保存到字段 {@code mStatus}。
     *
     * @param status 状态
     */
    public void setStatus(byte status) {
        mStatus = status;
    }

    /**
     * 返回字段 {@code mEvent}。
     *
     * @return 条件是否成立
     */
    public boolean isEvent() {
        return mEvent;
    }

    /**
     * 设置事件。
     *
     * @param event 事件
     */
    public void setEvent(String event) {
        mEvent = true;
        mResult = event;
    }

    /**
     * 将 {@code mEvent} 保存到字段 {@code mEvent}。
     */
    public void setEvent(boolean mEvent) {
        this.mEvent = mEvent;
    }

    /**
     * 判断心跳间隔条件是否成立。判定条件为 {@code mEvent && HEARTBEAT_EVENT == mResult}。
     *
     * @return 条件是否成立
     */
    public boolean isHeartbeat() {
        return mEvent && HEARTBEAT_EVENT == mResult;
    }

    /**
     * 设置心跳间隔。其中设置事件的步骤交给 {@code setEvent}。
     */
    @Deprecated
    public void setHeartbeat(boolean isHeartbeat) {
        if (isHeartbeat) {
            setEvent(HEARTBEAT_EVENT);
        }
    }

    /**
     * 返回字段 {@code mResult}。
     *
     * @return 结果
     */
    public Object getResult() {
        return mResult;
    }

    /**
     * 将 {@code msg} 保存到字段 {@code mResult}。
     *
     * @param msg 消息
     */
    public void setResult(Object msg) {
        mResult = msg;
    }

    /**
     * 返回字段 {@code mErrorMsg}。
     *
     * @return 错误消息
     */
    public String getErrorMessage() {
        return mErrorMsg;
    }

    /**
     * 将 {@code msg} 保存到字段 {@code mErrorMsg}。
     *
     * @param msg 消息
     */
    public void setErrorMessage(String msg) {
        mErrorMsg = msg;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "Response [id=" + mId + ", version=" + mVersion + ", status=" + mStatus + ", event=" + mEvent
                + ", error=" + mErrorMsg + ", result=" + (mResult == this ? "this" : mResult) + "]";
    }
}
