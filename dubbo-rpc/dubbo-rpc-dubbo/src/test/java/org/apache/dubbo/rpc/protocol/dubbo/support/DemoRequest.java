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
package org.apache.dubbo.rpc.protocol.dubbo.support;

import java.io.Serializable;

/**
 * 测试使用的 {@code DemoRequest}，以 {@code Serializable} 作为协作契约。
 *
 * TestRequest.
 */
class DemoRequest implements Serializable {
    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -2579095288792344869L;

    /** 保存 {@link #getServiceName} 返回的值。 */
    private String mServiceName;

    /** 保存 {@link #getMethodName} 返回的值。 */
    private String mMethodName;

    /** 保存 {@link #getParameterTypes} 返回的值。 */
    private Class<?>[] mParameterTypes;

    /** 保存 {@link #getArguments} 返回的值。 */
    private Object[] mArguments;

    /**
     * 构造时保存{@code mServiceName}、{@code mMethodName}、{@code mParameterTypes}。
     *
     * @param serviceName 服务名
     * @param methodName 方法名
     * @param parameterTypes 方法的形参类型数组
     * @param args 实参数组
     */
    public DemoRequest(String serviceName, String methodName, Class<?>[] parameterTypes, Object[] args) {
        mServiceName = serviceName;
        mMethodName = methodName;
        mParameterTypes = parameterTypes;
        mArguments = args;
    }

    /**
     * 返回字段 {@code mServiceName}。
     *
     * @return 服务名
     */
    public String getServiceName() {
        return mServiceName;
    }

    /**
     * 返回字段 {@code mMethodName}。
     *
     * @return 方法名
     */
    public String getMethodName() {
        return mMethodName;
    }

    /**
     * 返回字段 {@code mParameterTypes}。
     *
     * @return 方法的形参类型数组
     */
    public Class<?>[] getParameterTypes() {
        return mParameterTypes;
    }

    /**
     * 返回字段 {@code mArguments}。
     *
     * @return 实参数组
     */
    public Object[] getArguments() {
        return mArguments;
    }
}
