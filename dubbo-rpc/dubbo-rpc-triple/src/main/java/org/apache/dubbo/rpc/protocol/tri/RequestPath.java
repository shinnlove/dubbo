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
package org.apache.dubbo.rpc.protocol.tri;

/**
 * 保存Triple 协议调用所需的路径、{@code stubPath}、服务接口。相关操作从 {@code parse} 进入。
 */
public final class RequestPath {

    /** 路径。保存 {@link #getPath} 返回的值。 */
    private final String path;

    /** 保存 {@link #getStubPath} 返回的值。 */
    private final String stubPath;

    /** 服务接口。保存 {@link #getServiceInterface} 返回的值。 */
    private final String serviceInterface;

    /** 方法名。保存 {@link #getMethodName} 返回的值。 */
    private final String methodName;

    /**
     * 构造时保存路径、{@code stubPath}、服务接口。
     *
     * @param path 路径
     * @param serviceInterface 服务接口
     * @param methodName 方法名
     */
    private RequestPath(String path, String stubPath, String serviceInterface, String methodName) {
        this.path = path;
        this.stubPath = stubPath;
        this.serviceInterface = serviceInterface;
        this.methodName = methodName;
    }

    // Request path pattern:
    //     '{interfaceName}/{methodName}' or '{contextPath}/{interfaceName}/{methodName}'
    //      └─── path ────┘ └─ method ─┘      └────────── path ───────────┘ └─ method ─┘
    /**
     * {@code i < 1} 成立时返回 {@code null}。相关处理委托给 {@code fullPath.lastIndexOf}。
     *
     * @param fullPath 完整路径
     */
    public static RequestPath parse(String fullPath) {
        int i = fullPath.lastIndexOf('/');
        if (i < 1) {
            return null;
        }

        String path = fullPath.substring(1, i);
        int j = path.lastIndexOf('/');
        if (j == -1) {
            return new RequestPath(path, fullPath, path, fullPath.substring(i + 1));
        } else {
            return new RequestPath(path, fullPath.substring(j), path.substring(j + 1), fullPath.substring(i + 1));
        }
    }

    /**
     * 转换为完整路径。
     *
     * @param path 路径
     * @param methodName 方法名
     */
    public static String toFullPath(String path, String methodName) {
        return '/' + path + '/' + methodName;
    }

    /**
     * 读取路径。
     *
     * @return 路径
     */
    public String getPath() {
        return path;
    }

    /**
     * 返回字段 {@code stubPath}。
     */
    public String getStubPath() {
        return stubPath;
    }

    /**
     * 读取服务接口。
     *
     * @return 服务接口
     */
    public String getServiceInterface() {
        return serviceInterface;
    }

    /**
     * 读取方法名。
     *
     * @return 方法名
     */
    public String getMethodName() {
        return methodName;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return path + '/' + methodName;
    }
}
