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

import org.apache.dubbo.common.diagnostics.DiagnosticCarrier;
import org.apache.dubbo.common.diagnostics.DiagnosticSpan;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.common.utils.SystemPropertyConfigUtils;

import java.security.SecureRandom;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

import static org.apache.dubbo.common.constants.CommonConstants.DubboProperty.DUBBO_USE_SECURE_RANDOM_ID;
import static org.apache.dubbo.common.constants.CommonConstants.HEARTBEAT_EVENT;

/**
 * 交换层的请求信封。请求 ID 关联应答，twoWay 决定是否期待响应，data 承载业务调用或事件。
 *
 * Request.
 */
public class Request {

    private static final AtomicLong INVOKE_ID;

    /** 保存 {@link #getId} 返回的值。 */
    private final long mId;

    /** 由 {@link #setDiagnosticSpan} 更新，{@link #getDiagnosticSpan} 读取。 */
    private transient DiagnosticSpan diagnosticSpan;

    /** 保存 {@link #getReceivedNanos} 返回的值。 */
    private final transient long receivedNanos = System.nanoTime();

    /**
     * 返回字段 {@code receivedNanos}。
     */
    public long getReceivedNanos() {
        return receivedNanos;
    }

    /**
     * 将 {@code span} 保存到字段 {@code diagnosticSpan}。
     *
     * @param span 跨度
     */
    public void setDiagnosticSpan(DiagnosticSpan span) {
        diagnosticSpan = span;
    }

    /**
     * {@code diagnosticSpan == null && mData instanceof DiagnosticCarrier} 成立时返回 {@code ((DiagnosticCarrier) mData).getDiagnosticSpan()}。
     */
    public DiagnosticSpan getDiagnosticSpan() {
        if (diagnosticSpan == null && mData instanceof DiagnosticCarrier) {
            return ((DiagnosticCarrier) mData).getDiagnosticSpan();
        }

        return diagnosticSpan;
    }

    /** 由 {@link #setVersion} 更新，{@link #getVersion} 读取。 */
    private String mVersion;

    /** 由 {@link #setTwoWay} 更新，{@link #isTwoWay} 读取。 */
    private boolean mTwoWay = true;

    /** 由 {@code setEvent} 更新，{@link #isEvent} 读取。 */
    private boolean mEvent = false;

    /** 由 {@link #setBroken} 更新，{@link #isBroken} 读取。 */
    private boolean mBroken = false;

    /** 由 {@link #setPayload} 更新，{@link #getPayload} 读取。 */
    private int mPayload;

    /** 由 {@code setEvent} 更新，{@link #getData} 读取。 */
    private Object mData;

    /**
     * 初始化 {@code Request}。其中新建标识的步骤交给 {@link #newId}。
     */
    public Request() {
        mId = newId();
    }

    /**
     * 构造时保存{@code mId}。
     *
     * @param id 标识
     */
    public Request(long id) {
        mId = id;
    }

    static {
        long startID = ThreadLocalRandom.current().nextLong();
        if (Boolean.parseBoolean(SystemPropertyConfigUtils.getSystemProperty(DUBBO_USE_SECURE_RANDOM_ID, "false"))) {
            try {
                SecureRandom rand = new SecureRandom(SecureRandom.getSeed(20));
                startID = rand.nextLong();
            } catch (Throwable ignore) {
            }
        }
        INVOKE_ID = new AtomicLong(startID);
    }

    /**
     * 新建标识。结果取自 {@code INVOKE_ID.getAndIncrement()}。
     */
    private static long newId() {
        // getAndIncrement() When it grows to MAX_VALUE, it will grow to MIN_VALUE, and the negative can be used as ID
        return INVOKE_ID.getAndIncrement();
    }

    /**
     * 数据为空时返回 {@code null}。
     *
     * @param data 数据
     */
    private static String safeToString(Object data) {
        if (data == null) {
            return null;
        }

        try {
            return data.toString();
        } catch (Exception e) {
            return "<Fail toString of " + data.getClass() + ", cause: " + StringUtils.toString(e) + ">";
        }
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
     * 返回字段 {@code mTwoWay}。
     *
     * @return 条件是否成立
     */
    public boolean isTwoWay() {
        return mTwoWay;
    }

    /**
     * 将 {@code twoWay} 保存到字段 {@code mTwoWay}。
     */
    public void setTwoWay(boolean twoWay) {
        mTwoWay = twoWay;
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
        this.mEvent = true;
        this.mData = event;
    }

    /**
     * 将 {@code mEvent} 保存到字段 {@code mEvent}。
     */
    public void setEvent(boolean mEvent) {
        this.mEvent = mEvent;
    }

    /**
     * 返回字段 {@code mBroken}。
     *
     * @return 条件是否成立
     */
    public boolean isBroken() {
        return mBroken;
    }

    /**
     * 将 {@code mBroken} 保存到字段 {@code mBroken}。
     */
    public void setBroken(boolean mBroken) {
        this.mBroken = mBroken;
    }

    /**
     * 返回字段 {@code mPayload}。
     */
    public int getPayload() {
        return mPayload;
    }

    /**
     * 将 {@code mPayload} 保存到字段 {@code mPayload}。
     */
    public void setPayload(int mPayload) {
        this.mPayload = mPayload;
    }

    /**
     * 返回字段 {@code mData}。
     *
     * @return 数据
     */
    public Object getData() {
        return mData;
    }

    /**
     * 将 {@code msg} 保存到字段 {@code mData}。
     *
     * @param msg 消息
     */
    public void setData(Object msg) {
        mData = msg;
    }

    /**
     * 判断心跳间隔条件是否成立。判定条件为 {@code mEvent && HEARTBEAT_EVENT == mData}。
     *
     * @return 条件是否成立
     */
    public boolean isHeartbeat() {
        return mEvent && HEARTBEAT_EVENT == mData;
    }

    /**
     * 设置心跳间隔。其中设置事件的步骤交给 {@code setEvent}。
     */
    public void setHeartbeat(boolean isHeartbeat) {
        if (isHeartbeat) {
            setEvent(HEARTBEAT_EVENT);
        }
    }

    /**
     * 返回路径中使用 {@code copy} 作为结果。
     */
    public Request copy() {
        Request copy = new Request(mId);
        copy.mVersion = this.mVersion;
        copy.mTwoWay = this.mTwoWay;
        copy.mEvent = this.mEvent;
        copy.mBroken = this.mBroken;
        copy.mPayload = this.mPayload;
        copy.mData = this.mData;
        return copy;
    }

    /**
     * 返回路径中使用 {@code copy} 作为结果。
     */
    public Request copyWithoutData() {
        Request copy = new Request(mId);
        copy.mVersion = this.mVersion;
        copy.mTwoWay = this.mTwoWay;
        copy.mEvent = this.mEvent;
        copy.mBroken = this.mBroken;
        copy.mPayload = this.mPayload;
        return copy;
    }

    /**
     * 转换为字符串。内部调用 {@link #safeToString}。
     */
    @Override
    public String toString() {
        return "Request [id=" + mId + ", version=" + mVersion + ", twoWay=" + mTwoWay + ", event=" + mEvent
                + ", broken=" + mBroken + ", mPayload=" + mPayload + ", data="
                + (mData == this ? "this" : safeToString(mData)) + "]";
    }
}
