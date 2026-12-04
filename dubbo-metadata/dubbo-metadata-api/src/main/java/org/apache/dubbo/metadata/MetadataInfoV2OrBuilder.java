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
package org.apache.dubbo.metadata;

/**
 * 服务元数据的接口。承接 {@code com.google.protobuf.MessageOrBuilder} 的约定。
 */
public interface MetadataInfoV2OrBuilder
        extends
        // @@protoc_insertion_point(interface_extends:org.apache.dubbo.metadata.MetadataInfoV2)
        com.google.protobuf.MessageOrBuilder {

    /**
     * 读取应用。
     *
     * <pre>
     * The application name.
     * </pre>
     *
     * <code>string app = 1;</code>
     * @return The app.
     */
    String getApp();

    /**
     * 读取应用字节数据。
     *
     * <pre>
     * The application name.
     * </pre>
     *
     * <code>string app = 1;</code>
     * @return The bytes for app.
     */
    com.google.protobuf.ByteString getAppBytes();

    /**
     * 读取版本。
     *
     * <pre>
     * The application version.
     * </pre>
     *
     * <code>string version = 2;</code>
     * @return The version.
     */
    String getVersion();

    /**
     * 读取版本字节数据。
     *
     * <pre>
     * The application version.
     * </pre>
     *
     * <code>string version = 2;</code>
     * @return The bytes for version.
     */
    com.google.protobuf.ByteString getVersionBytes();

    /**
     * 读取服务集合数量。
     *
     * <pre>
     * A map of service information.
     * </pre>
     *
     * <code>map&lt;string, .org.apache.dubbo.metadata.ServiceInfoV2&gt; services = 3;</code>
     *
     * @return 服务集合数量
     */
    int getServicesCount();

    /**
     * 检查是否包含服务集合。
     *
     * <pre>
     * A map of service information.
     * </pre>
     *
     * <code>map&lt;string, .org.apache.dubbo.metadata.ServiceInfoV2&gt; services = 3;</code>
     *
     * @param key 键
     * @return 条件是否成立
     */
    boolean containsServices(String key);

    /**
     * 读取服务集合。
     *
     * Use {@link #getServicesMap()} instead.
     *
     * @return 服务集合
     */
    @Deprecated
    java.util.Map<String, ServiceInfoV2> getServices();

    /**
     * 读取服务集合映射表。
     *
     * <pre>
     * A map of service information.
     * </pre>
     *
     * <code>map&lt;string, .org.apache.dubbo.metadata.ServiceInfoV2&gt; services = 3;</code>
     *
     * @return 服务集合映射表
     */
    java.util.Map<String, ServiceInfoV2> getServicesMap();

    /**
     * <pre>
     * A map of service information.
     * </pre>
     *
     * <code>map&lt;string, .org.apache.dubbo.metadata.ServiceInfoV2&gt; services = 3;</code>
     */
    /* nullable */
    /**
     * 实现 {@code getServicesOrDefault} 时以键、缺省值为输入，返回 {@code ServiceInfoV2} 类型的结果。
     *
     * @param key 键
     * @param defaultValue 缺省值
     */
    ServiceInfoV2 getServicesOrDefault(
            String key,
            /* nullable */
            ServiceInfoV2 defaultValue);

    /**
     * 实现 {@code getServicesOrThrow} 时以键为输入，返回 {@code ServiceInfoV2} 类型的结果。
     *
     * <pre>
     * A map of service information.
     * </pre>
     *
     * <code>map&lt;string, .org.apache.dubbo.metadata.ServiceInfoV2&gt; services = 3;</code>
     *
     * @param key 键
     */
    ServiceInfoV2 getServicesOrThrow(String key);
}
