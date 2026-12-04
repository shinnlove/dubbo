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
package org.apache.dubbo.rpc.model;

import java.lang.reflect.Method;

/**
 * 保存服务运行时模型所需的{@code oninvokeInstance}、{@code oninvokeMethod}、{@code onreturnInstance}。
 */
public class AsyncMethodInfo {
    // callback instance when async-call is invoked
    /** 由 {@link #setOninvokeInstance} 更新，{@link #getOninvokeInstance} 读取。 */
    private Object oninvokeInstance;

    // callback method when async-call is invoked
    /** 由 {@link #setOninvokeMethod} 更新，{@link #getOninvokeMethod} 读取。 */
    private Method oninvokeMethod;

    // callback instance when async-call is returned
    /** 由 {@link #setOnreturnInstance} 更新，{@link #getOnreturnInstance} 读取。 */
    private Object onreturnInstance;

    // callback method when async-call is returned
    /** 由 {@link #setOnreturnMethod} 更新，{@link #getOnreturnMethod} 读取。 */
    private Method onreturnMethod;

    // callback instance when async-call has exception thrown
    /** 由 {@link #setOnthrowInstance} 更新，{@link #getOnthrowInstance} 读取。 */
    private Object onthrowInstance;

    // callback method when async-call has exception thrown
    /** 由 {@link #setOnthrowMethod} 更新，{@link #getOnthrowMethod} 读取。 */
    private Method onthrowMethod;

    /**
     * 返回字段 {@code oninvokeInstance}。
     */
    public Object getOninvokeInstance() {
        return oninvokeInstance;
    }

    /**
     * 将 {@code oninvokeInstance} 保存到字段 {@code oninvokeInstance}。
     */
    public void setOninvokeInstance(Object oninvokeInstance) {
        this.oninvokeInstance = oninvokeInstance;
    }

    /**
     * 返回字段 {@code oninvokeMethod}。
     */
    public Method getOninvokeMethod() {
        return oninvokeMethod;
    }

    /**
     * 将 {@code oninvokeMethod} 保存到字段 {@code oninvokeMethod}。
     */
    public void setOninvokeMethod(Method oninvokeMethod) {
        this.oninvokeMethod = oninvokeMethod;
    }

    /**
     * 返回字段 {@code onreturnInstance}。
     */
    public Object getOnreturnInstance() {
        return onreturnInstance;
    }

    /**
     * 将 {@code onreturnInstance} 保存到字段 {@code onreturnInstance}。
     */
    public void setOnreturnInstance(Object onreturnInstance) {
        this.onreturnInstance = onreturnInstance;
    }

    /**
     * 返回字段 {@code onreturnMethod}。
     */
    public Method getOnreturnMethod() {
        return onreturnMethod;
    }

    /**
     * 将 {@code onreturnMethod} 保存到字段 {@code onreturnMethod}。
     */
    public void setOnreturnMethod(Method onreturnMethod) {
        this.onreturnMethod = onreturnMethod;
    }

    /**
     * 返回字段 {@code onthrowInstance}。
     */
    public Object getOnthrowInstance() {
        return onthrowInstance;
    }

    /**
     * 将 {@code onthrowInstance} 保存到字段 {@code onthrowInstance}。
     */
    public void setOnthrowInstance(Object onthrowInstance) {
        this.onthrowInstance = onthrowInstance;
    }

    /**
     * 返回字段 {@code onthrowMethod}。
     */
    public Method getOnthrowMethod() {
        return onthrowMethod;
    }

    /**
     * 将 {@code onthrowMethod} 保存到字段 {@code onthrowMethod}。
     */
    public void setOnthrowMethod(Method onthrowMethod) {
        this.onthrowMethod = onthrowMethod;
    }
}
