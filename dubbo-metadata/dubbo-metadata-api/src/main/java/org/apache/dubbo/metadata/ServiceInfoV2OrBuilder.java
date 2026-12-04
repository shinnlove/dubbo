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
public interface ServiceInfoV2OrBuilder
        extends
        // @@protoc_insertion_point(interface_extends:org.apache.dubbo.metadata.ServiceInfoV2)
        com.google.protobuf.MessageOrBuilder {

    /**
     * 读取名称。
     *
     * <pre>
     * The service name.
     * </pre>
     *
     * <code>string name = 1;</code>
     * @return The name.
     */
    String getName();

    /**
     * 读取名称字节数据。
     *
     * <pre>
     * The service name.
     * </pre>
     *
     * <code>string name = 1;</code>
     * @return The bytes for name.
     */
    com.google.protobuf.ByteString getNameBytes();

    /**
     * 读取分组。
     *
     * <pre>
     * The service group.
     * </pre>
     *
     * <code>string group = 2;</code>
     * @return The group.
     */
    String getGroup();

    /**
     * 读取分组字节数据。
     *
     * <pre>
     * The service group.
     * </pre>
     *
     * <code>string group = 2;</code>
     * @return The bytes for group.
     */
    com.google.protobuf.ByteString getGroupBytes();

    /**
     * 读取版本。
     *
     * <pre>
     * The service version.
     * </pre>
     *
     * <code>string version = 3;</code>
     * @return The version.
     */
    String getVersion();

    /**
     * 读取版本字节数据。
     *
     * <pre>
     * The service version.
     * </pre>
     *
     * <code>string version = 3;</code>
     * @return The bytes for version.
     */
    com.google.protobuf.ByteString getVersionBytes();

    /**
     * 读取协议。
     *
     * <pre>
     * The service protocol.
     * </pre>
     *
     * <code>string protocol = 4;</code>
     * @return The protocol.
     */
    String getProtocol();

    /**
     * 读取协议字节数据。
     *
     * <pre>
     * The service protocol.
     * </pre>
     *
     * <code>string protocol = 4;</code>
     * @return The bytes for protocol.
     */
    com.google.protobuf.ByteString getProtocolBytes();

    /**
     * 读取端口。
     *
     * <pre>
     * The service port.
     * </pre>
     *
     * <code>int32 port = 5;</code>
     * @return The port.
     */
    int getPort();

    /**
     * 读取路径。
     *
     * <pre>
     * The service path.
     * </pre>
     *
     * <code>string path = 6;</code>
     * @return The path.
     */
    String getPath();

    /**
     * 读取路径字节数据。
     *
     * <pre>
     * The service path.
     * </pre>
     *
     * <code>string path = 6;</code>
     * @return The bytes for path.
     */
    com.google.protobuf.ByteString getPathBytes();

    /**
     * 读取参数集合数量。
     *
     * <pre>
     * A map of service parameters.
     * </pre>
     *
     * <code>map&lt;string, string&gt; params = 7;</code>
     *
     * @return 参数集合数量
     */
    int getParamsCount();

    /**
     * 检查是否包含参数集合。
     *
     * <pre>
     * A map of service parameters.
     * </pre>
     *
     * <code>map&lt;string, string&gt; params = 7;</code>
     *
     * @param key 键
     * @return 条件是否成立
     */
    boolean containsParams(String key);

    /**
     * 读取参数集合。
     *
     * Use {@link #getParamsMap()} instead.
     *
     * @return 参数集合
     */
    @Deprecated
    java.util.Map<String, String> getParams();

    /**
     * 读取参数集合映射表。
     *
     * <pre>
     * A map of service parameters.
     * </pre>
     *
     * <code>map&lt;string, string&gt; params = 7;</code>
     *
     * @return 参数集合映射表
     */
    java.util.Map<String, String> getParamsMap();

    /**
     * <pre>
     * A map of service parameters.
     * </pre>
     *
     * <code>map&lt;string, string&gt; params = 7;</code>
     */
    /* nullable */
    /**
     * 实现 {@code getParamsOrDefault} 时以键、缺省值为输入，返回 {@code String} 类型的结果。
     *
     * @param key 键
     * @param defaultValue 缺省值
     */
    String getParamsOrDefault(
            String key,
            /* nullable */
            String defaultValue);

    /**
     * 实现 {@code getParamsOrThrow} 时以键为输入，返回 {@code String} 类型的结果。
     *
     * <pre>
     * A map of service parameters.
     * </pre>
     *
     * <code>map&lt;string, string&gt; params = 7;</code>
     *
     * @param key 键
     */
    String getParamsOrThrow(String key);
}
