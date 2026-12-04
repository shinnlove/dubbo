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
 * 服务元数据中的 {@code ServiceInfoV2}。
 * 承接 {@code com.google.protobuf.GeneratedMessageV3} 的约定。
 * 主要处理入口为 {@code writeTo}。
 *
 * <pre>
 * Service information message.
 * </pre>
 *
 * Protobuf type {@code org.apache.dubbo.metadata.ServiceInfoV2}
 */
public final class ServiceInfoV2 extends com.google.protobuf.GeneratedMessageV3
        implements
        // @@protoc_insertion_point(message_implements:org.apache.dubbo.metadata.ServiceInfoV2)
        ServiceInfoV2OrBuilder {
    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 0L;

    // Use ServiceInfoV2.newBuilder() to construct.
    /**
     * 将 {@code builder} 传给父类构造器。
     *
     * @param builder 构建器
     */
    private ServiceInfoV2(com.google.protobuf.GeneratedMessageV3.Builder<?> builder) {
        super(builder);
    }

    /**
     * 初始化 {@code ServiceInfoV2}。
     */
    private ServiceInfoV2() {
        name_ = "";
        group_ = "";
        version_ = "";
        protocol_ = "";
        path_ = "";
    }

    /**
     * 新建并返回 {@code ServiceInfoV2}。
     */
    @Override
    @SuppressWarnings({"unused"})
    protected Object newInstance(UnusedPrivateParameter unused) {
        return new ServiceInfoV2();
    }

    /**
     * 读取描述符。
     *
     * @return 描述符
     */
    public static final com.google.protobuf.Descriptors.Descriptor getDescriptor() {
        return MetadataServiceV2OuterClass.internal_static_org_apache_dubbo_metadata_ServiceInfoV2_descriptor;
    }

    /**
     * 内部调用 {@link #internalGetParams}。
     *
     * @param number 数值
     */
    @SuppressWarnings({"rawtypes"})
    @Override
    protected com.google.protobuf.MapField internalGetMapField(int number) {
        switch (number) {
            case 7:
                return internalGetParams();
            default:
                throw new RuntimeException("Invalid map field number: " + number);
        }
    }

    @Override
    protected FieldAccessorTable internalGetFieldAccessorTable() {
        return MetadataServiceV2OuterClass.internal_static_org_apache_dubbo_metadata_ServiceInfoV2_fieldAccessorTable
                .ensureFieldAccessorsInitialized(ServiceInfoV2.class, Builder.class);
    }

    public static final int NAME_FIELD_NUMBER = 1;

    /** 名称。 */
    @SuppressWarnings("serial")
    private volatile Object name_ = "";

    /**
     * 读取名称。{@code ref instanceof String} 成立时返回 {@code (String) ref}。
     *
     * <pre>
     * The service name.
     * </pre>
     *
     * <code>string name = 1;</code>
     * @return The name.
     * @see org.apache.dubbo.metadata.ServiceInfoV2OrBuilder#getName
     */
    @Override
    public String getName() {
        Object ref = name_;
        if (ref instanceof String) {
            return (String) ref;
        } else {
            com.google.protobuf.ByteString bs = (com.google.protobuf.ByteString) ref;
            String s = bs.toStringUtf8();
            name_ = s;
            return s;
        }
    }

    /**
     * 读取名称字节数据。相关处理委托给 {@code com.google.protobuf.ByteString.copyFromUtf8}。
     *
     * <pre>
     * The service name.
     * </pre>
     *
     * <code>string name = 1;</code>
     * @return The bytes for name.
     * @see org.apache.dubbo.metadata.ServiceInfoV2OrBuilder#getNameBytes
     */
    @Override
    public com.google.protobuf.ByteString getNameBytes() {
        Object ref = name_;
        if (ref instanceof String) {
            com.google.protobuf.ByteString b = com.google.protobuf.ByteString.copyFromUtf8((String) ref);
            name_ = b;
            return b;
        } else {
            return (com.google.protobuf.ByteString) ref;
        }
    }

    public static final int GROUP_FIELD_NUMBER = 2;

    /** 分组。 */
    @SuppressWarnings("serial")
    private volatile Object group_ = "";

    /**
     * 读取分组。{@code ref instanceof String} 成立时返回 {@code (String) ref}。
     *
     * <pre>
     * The service group.
     * </pre>
     *
     * <code>string group = 2;</code>
     * @return The group.
     * @see org.apache.dubbo.metadata.ServiceInfoV2OrBuilder#getGroup
     */
    @Override
    public String getGroup() {
        Object ref = group_;
        if (ref instanceof String) {
            return (String) ref;
        } else {
            com.google.protobuf.ByteString bs = (com.google.protobuf.ByteString) ref;
            String s = bs.toStringUtf8();
            group_ = s;
            return s;
        }
    }

    /**
     * 读取分组字节数据。相关处理委托给 {@code com.google.protobuf.ByteString.copyFromUtf8}。
     *
     * <pre>
     * The service group.
     * </pre>
     *
     * <code>string group = 2;</code>
     * @return The bytes for group.
     * @see org.apache.dubbo.metadata.ServiceInfoV2OrBuilder#getGroupBytes
     */
    @Override
    public com.google.protobuf.ByteString getGroupBytes() {
        Object ref = group_;
        if (ref instanceof String) {
            com.google.protobuf.ByteString b = com.google.protobuf.ByteString.copyFromUtf8((String) ref);
            group_ = b;
            return b;
        } else {
            return (com.google.protobuf.ByteString) ref;
        }
    }

    public static final int VERSION_FIELD_NUMBER = 3;

    /** 版本。 */
    @SuppressWarnings("serial")
    private volatile Object version_ = "";

    /**
     * 读取版本。{@code ref instanceof String} 成立时返回 {@code (String) ref}。
     *
     * <pre>
     * The service version.
     * </pre>
     *
     * <code>string version = 3;</code>
     * @return The version.
     * @see org.apache.dubbo.metadata.ServiceInfoV2OrBuilder#getVersion
     */
    @Override
    public String getVersion() {
        Object ref = version_;
        if (ref instanceof String) {
            return (String) ref;
        } else {
            com.google.protobuf.ByteString bs = (com.google.protobuf.ByteString) ref;
            String s = bs.toStringUtf8();
            version_ = s;
            return s;
        }
    }

    /**
     * 读取版本字节数据。相关处理委托给 {@code com.google.protobuf.ByteString.copyFromUtf8}。
     *
     * <pre>
     * The service version.
     * </pre>
     *
     * <code>string version = 3;</code>
     * @return The bytes for version.
     * @see org.apache.dubbo.metadata.ServiceInfoV2OrBuilder#getVersionBytes
     */
    @Override
    public com.google.protobuf.ByteString getVersionBytes() {
        Object ref = version_;
        if (ref instanceof String) {
            com.google.protobuf.ByteString b = com.google.protobuf.ByteString.copyFromUtf8((String) ref);
            version_ = b;
            return b;
        } else {
            return (com.google.protobuf.ByteString) ref;
        }
    }

    public static final int PROTOCOL_FIELD_NUMBER = 4;

    /** 协议。 */
    @SuppressWarnings("serial")
    private volatile Object protocol_ = "";

    /**
     * 读取协议。{@code ref instanceof String} 成立时返回 {@code (String) ref}。
     *
     * <pre>
     * The service protocol.
     * </pre>
     *
     * <code>string protocol = 4;</code>
     * @return The protocol.
     * @see org.apache.dubbo.metadata.ServiceInfoV2OrBuilder#getProtocol
     */
    @Override
    public String getProtocol() {
        Object ref = protocol_;
        if (ref instanceof String) {
            return (String) ref;
        } else {
            com.google.protobuf.ByteString bs = (com.google.protobuf.ByteString) ref;
            String s = bs.toStringUtf8();
            protocol_ = s;
            return s;
        }
    }

    /**
     * 读取协议字节数据。相关处理委托给 {@code com.google.protobuf.ByteString.copyFromUtf8}。
     *
     * <pre>
     * The service protocol.
     * </pre>
     *
     * <code>string protocol = 4;</code>
     * @return The bytes for protocol.
     * @see org.apache.dubbo.metadata.ServiceInfoV2OrBuilder#getProtocolBytes
     */
    @Override
    public com.google.protobuf.ByteString getProtocolBytes() {
        Object ref = protocol_;
        if (ref instanceof String) {
            com.google.protobuf.ByteString b = com.google.protobuf.ByteString.copyFromUtf8((String) ref);
            protocol_ = b;
            return b;
        } else {
            return (com.google.protobuf.ByteString) ref;
        }
    }

    public static final int PORT_FIELD_NUMBER = 5;

    /** 端口。保存 {@link #getPort} 返回的值。 */
    private int port_ = 0;

    /**
     * 读取端口。
     *
     * <pre>
     * The service port.
     * </pre>
     *
     * <code>int32 port = 5;</code>
     * @return The port.
     * @see org.apache.dubbo.metadata.ServiceInfoV2OrBuilder#getPort
     */
    @Override
    public int getPort() {
        return port_;
    }

    public static final int PATH_FIELD_NUMBER = 6;

    /** 路径。 */
    @SuppressWarnings("serial")
    private volatile Object path_ = "";

    /**
     * 读取路径。{@code ref instanceof String} 成立时返回 {@code (String) ref}。
     *
     * <pre>
     * The service path.
     * </pre>
     *
     * <code>string path = 6;</code>
     * @return The path.
     * @see org.apache.dubbo.metadata.ServiceInfoV2OrBuilder#getPath
     */
    @Override
    public String getPath() {
        Object ref = path_;
        if (ref instanceof String) {
            return (String) ref;
        } else {
            com.google.protobuf.ByteString bs = (com.google.protobuf.ByteString) ref;
            String s = bs.toStringUtf8();
            path_ = s;
            return s;
        }
    }

    /**
     * 读取路径字节数据。相关处理委托给 {@code com.google.protobuf.ByteString.copyFromUtf8}。
     *
     * <pre>
     * The service path.
     * </pre>
     *
     * <code>string path = 6;</code>
     * @return The bytes for path.
     * @see org.apache.dubbo.metadata.ServiceInfoV2OrBuilder#getPathBytes
     */
    @Override
    public com.google.protobuf.ByteString getPathBytes() {
        Object ref = path_;
        if (ref instanceof String) {
            com.google.protobuf.ByteString b = com.google.protobuf.ByteString.copyFromUtf8((String) ref);
            path_ = b;
            return b;
        } else {
            return (com.google.protobuf.ByteString) ref;
        }
    }

    public static final int PARAMS_FIELD_NUMBER = 7;

    /**
     * 服务元数据中的 {@code ParamsDefaultEntryHolder}。
     */
    private static final class ParamsDefaultEntryHolder {
        /** 默认条目。 */
        static final com.google.protobuf.MapEntry<String, String> defaultEntry =
                com.google.protobuf.MapEntry.<String, String>newDefaultInstance(
                        MetadataServiceV2OuterClass
                                .internal_static_org_apache_dubbo_metadata_ServiceInfoV2_ParamsEntry_descriptor,
                        com.google.protobuf.WireFormat.FieldType.STRING,
                        "",
                        com.google.protobuf.WireFormat.FieldType.STRING,
                        "");
    }

    /** 参数集合。保存 {@link #internalGetParams} 返回的值。 */
    @SuppressWarnings("serial")
    private com.google.protobuf.MapField<String, String> params_;

    /**
     * 相关处理委托给 {@code com.google.protobuf.MapField.emptyMapField}。
     */
    private com.google.protobuf.MapField<String, String> internalGetParams() {
        if (params_ == null) {
            return com.google.protobuf.MapField.emptyMapField(ParamsDefaultEntryHolder.defaultEntry);
        }
        return params_;
    }

    /**
     * 读取参数集合数量。结果取自 {@code internalGetParams().getMap().size()}。
     *
     * @return 参数集合数量
     */
    public int getParamsCount() {
        return internalGetParams().getMap().size();
    }

    /**
     * 检查是否包含参数集合。键为空时抛出 {@code NullPointerException}。
     *
     * <pre>
     * A map of service parameters.
     * </pre>
     *
     * <code>map&lt;string, string&gt; params = 7;</code>
     *
     * @param key 键
     * @see org.apache.dubbo.metadata.ServiceInfoV2OrBuilder#containsParams
     */
    @Override
    public boolean containsParams(String key) {
        if (key == null) {
            throw new NullPointerException("map key");
        }
        return internalGetParams().getMap().containsKey(key);
    }

    /**
     * 读取参数集合。结果取自 {@code getParamsMap()}。
     *
     * Use {@link #getParamsMap()} instead.
     *
     * @see org.apache.dubbo.metadata.ServiceInfoV2OrBuilder#getParams
     */
    @Override
    @Deprecated
    public java.util.Map<String, String> getParams() {
        return getParamsMap();
    }

    /**
     * 读取参数集合映射表。结果取自 {@code internalGetParams().getMap()}。
     *
     * <pre>
     * A map of service parameters.
     * </pre>
     *
     * <code>map&lt;string, string&gt; params = 7;</code>
     *
     * @see org.apache.dubbo.metadata.ServiceInfoV2OrBuilder#getParamsMap
     */
    @Override
    public java.util.Map<String, String> getParamsMap() {
        return internalGetParams().getMap();
    }

    /**
     * 键为空时抛出 {@code NullPointerException}。内部调用 {@link #internalGetParams}。
     *
     * <pre>
     * A map of service parameters.
     * </pre>
     *
     * <code>map&lt;string, string&gt; params = 7;</code>
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.metadata.ServiceInfoV2OrBuilder#getParamsOrDefault
     */
    @Override
    public /* nullable */ String getParamsOrDefault(
            String key,
            /* nullable */
            String defaultValue) {
        if (key == null) {
            throw new NullPointerException("map key");
        }
        java.util.Map<String, String> map = internalGetParams().getMap();
        return map.containsKey(key) ? map.get(key) : defaultValue;
    }

    /**
     * 键为空时抛出 {@code NullPointerException}。内部调用 {@link #internalGetParams}。
     *
     * <pre>
     * A map of service parameters.
     * </pre>
     *
     * <code>map&lt;string, string&gt; params = 7;</code>
     *
     * @param key 键
     * @see org.apache.dubbo.metadata.ServiceInfoV2OrBuilder#getParamsOrThrow
     */
    @Override
    public String getParamsOrThrow(String key) {
        if (key == null) {
            throw new NullPointerException("map key");
        }
        java.util.Map<String, String> map = internalGetParams().getMap();
        if (!map.containsKey(key)) {
            throw new IllegalArgumentException();
        }
        return map.get(key);
    }

    /** 由 {@link #isInitialized} 更新的状态。 */
    private byte memoizedIsInitialized = -1;

    /**
     * 判断初始化条件是否成立。{@code isInitialized == 1} 成立时返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public final boolean isInitialized() {
        byte isInitialized = memoizedIsInitialized;
        if (isInitialized == 1) {
            return true;
        }
        if (isInitialized == 0) {
            return false;
        }

        memoizedIsInitialized = 1;
        return true;
    }

    /**
     * 内部调用 {@link #internalGetParams}。
     *
     * @param output 输出
     */
    @Override
    public void writeTo(com.google.protobuf.CodedOutputStream output) throws java.io.IOException {
        if (!com.google.protobuf.GeneratedMessageV3.isStringEmpty(name_)) {
            com.google.protobuf.GeneratedMessageV3.writeString(output, 1, name_);
        }
        if (!com.google.protobuf.GeneratedMessageV3.isStringEmpty(group_)) {
            com.google.protobuf.GeneratedMessageV3.writeString(output, 2, group_);
        }
        if (!com.google.protobuf.GeneratedMessageV3.isStringEmpty(version_)) {
            com.google.protobuf.GeneratedMessageV3.writeString(output, 3, version_);
        }
        if (!com.google.protobuf.GeneratedMessageV3.isStringEmpty(protocol_)) {
            com.google.protobuf.GeneratedMessageV3.writeString(output, 4, protocol_);
        }
        if (port_ != 0) {
            output.writeInt32(5, port_);
        }
        if (!com.google.protobuf.GeneratedMessageV3.isStringEmpty(path_)) {
            com.google.protobuf.GeneratedMessageV3.writeString(output, 6, path_);
        }
        com.google.protobuf.GeneratedMessageV3.serializeStringMapTo(
                output, internalGetParams(), ParamsDefaultEntryHolder.defaultEntry, 7);
        getUnknownFields().writeTo(output);
    }

    /**
     * {@code size != -1} 成立时返回 {@code size}。内部调用 {@link #internalGetParams}。
     */
    @Override
    public int getSerializedSize() {
        int size = memoizedSize;
        if (size != -1) {
            return size;
        }

        size = 0;
        if (!com.google.protobuf.GeneratedMessageV3.isStringEmpty(name_)) {
            size += com.google.protobuf.GeneratedMessageV3.computeStringSize(1, name_);
        }
        if (!com.google.protobuf.GeneratedMessageV3.isStringEmpty(group_)) {
            size += com.google.protobuf.GeneratedMessageV3.computeStringSize(2, group_);
        }
        if (!com.google.protobuf.GeneratedMessageV3.isStringEmpty(version_)) {
            size += com.google.protobuf.GeneratedMessageV3.computeStringSize(3, version_);
        }
        if (!com.google.protobuf.GeneratedMessageV3.isStringEmpty(protocol_)) {
            size += com.google.protobuf.GeneratedMessageV3.computeStringSize(4, protocol_);
        }
        if (port_ != 0) {
            size += com.google.protobuf.CodedOutputStream.computeInt32Size(5, port_);
        }
        if (!com.google.protobuf.GeneratedMessageV3.isStringEmpty(path_)) {
            size += com.google.protobuf.GeneratedMessageV3.computeStringSize(6, path_);
        }
        for (java.util.Map.Entry<String, String> entry :
                internalGetParams().getMap().entrySet()) {
            com.google.protobuf.MapEntry<String, String> params__ = ParamsDefaultEntryHolder.defaultEntry
                    .newBuilderForType()
                    .setKey(entry.getKey())
                    .setValue(entry.getValue())
                    .build();
            size += com.google.protobuf.CodedOutputStream.computeMessageSize(7, params__);
        }
        size += getUnknownFields().getSerializedSize();
        memoizedSize = size;
        return size;
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @param obj 对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(final Object obj) {
        if (obj == this) {
            return true;
        }
        if (!(obj instanceof ServiceInfoV2)) {
            return super.equals(obj);
        }
        ServiceInfoV2 other = (ServiceInfoV2) obj;

        if (!getName().equals(other.getName())) {
            return false;
        }
        if (!getGroup().equals(other.getGroup())) {
            return false;
        }
        if (!getVersion().equals(other.getVersion())) {
            return false;
        }
        if (!getProtocol().equals(other.getProtocol())) {
            return false;
        }
        if (getPort() != other.getPort()) {
            return false;
        }
        if (!getPath().equals(other.getPath())) {
            return false;
        }
        if (!internalGetParams().equals(other.internalGetParams())) {
            return false;
        }
        if (!getUnknownFields().equals(other.getUnknownFields())) {
            return false;
        }
        return true;
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * {@code memoizedHashCode != 0} 成立时返回 {@code memoizedHashCode}。
     */
    @Override
    public int hashCode() {
        if (memoizedHashCode != 0) {
            return memoizedHashCode;
        }
        int hash = 41;
        hash = (19 * hash) + getDescriptor().hashCode();
        hash = (37 * hash) + NAME_FIELD_NUMBER;
        hash = (53 * hash) + getName().hashCode();
        hash = (37 * hash) + GROUP_FIELD_NUMBER;
        hash = (53 * hash) + getGroup().hashCode();
        hash = (37 * hash) + VERSION_FIELD_NUMBER;
        hash = (53 * hash) + getVersion().hashCode();
        hash = (37 * hash) + PROTOCOL_FIELD_NUMBER;
        hash = (53 * hash) + getProtocol().hashCode();
        hash = (37 * hash) + PORT_FIELD_NUMBER;
        hash = (53 * hash) + getPort();
        hash = (37 * hash) + PATH_FIELD_NUMBER;
        hash = (53 * hash) + getPath().hashCode();
        if (!internalGetParams().getMap().isEmpty()) {
            hash = (37 * hash) + PARAMS_FIELD_NUMBER;
            hash = (53 * hash) + internalGetParams().hashCode();
        }
        hash = (29 * hash) + getUnknownFields().hashCode();
        memoizedHashCode = hash;
        return hash;
    }

    /**
     * 结果取自 {@code PARSER.parseFrom(data)}。
     *
     * @param data 数据
     */
    public static ServiceInfoV2 parseFrom(java.nio.ByteBuffer data)
            throws com.google.protobuf.InvalidProtocolBufferException {
        return PARSER.parseFrom(data);
    }

    /**
     * 结果取自 {@code PARSER.parseFrom(data, extensionRegistry)}。
     *
     * @param data 数据
     * @param extensionRegistry 扩展注册中心
     */
    public static ServiceInfoV2 parseFrom(
            java.nio.ByteBuffer data, com.google.protobuf.ExtensionRegistryLite extensionRegistry)
            throws com.google.protobuf.InvalidProtocolBufferException {
        return PARSER.parseFrom(data, extensionRegistry);
    }

    /**
     * 结果取自 {@code PARSER.parseFrom(data)}。
     *
     * @param data 数据
     */
    public static ServiceInfoV2 parseFrom(com.google.protobuf.ByteString data)
            throws com.google.protobuf.InvalidProtocolBufferException {
        return PARSER.parseFrom(data);
    }

    /**
     * 结果取自 {@code PARSER.parseFrom(data, extensionRegistry)}。
     *
     * @param data 数据
     * @param extensionRegistry 扩展注册中心
     */
    public static ServiceInfoV2 parseFrom(
            com.google.protobuf.ByteString data, com.google.protobuf.ExtensionRegistryLite extensionRegistry)
            throws com.google.protobuf.InvalidProtocolBufferException {
        return PARSER.parseFrom(data, extensionRegistry);
    }

    /**
     * 结果取自 {@code PARSER.parseFrom(data)}。
     *
     * @param data 数据
     */
    public static ServiceInfoV2 parseFrom(byte[] data) throws com.google.protobuf.InvalidProtocolBufferException {
        return PARSER.parseFrom(data);
    }

    /**
     * 结果取自 {@code PARSER.parseFrom(data, extensionRegistry)}。
     *
     * @param data 数据
     * @param extensionRegistry 扩展注册中心
     */
    public static ServiceInfoV2 parseFrom(byte[] data, com.google.protobuf.ExtensionRegistryLite extensionRegistry)
            throws com.google.protobuf.InvalidProtocolBufferException {
        return PARSER.parseFrom(data, extensionRegistry);
    }

    /**
     * 结果取自 {@code com.google.protobuf.GeneratedMessageV3.parseWithIOException(PARSER, input)}。
     *
     * @param input 输入
     */
    public static ServiceInfoV2 parseFrom(java.io.InputStream input) throws java.io.IOException {
        return com.google.protobuf.GeneratedMessageV3.parseWithIOException(PARSER, input);
    }

    /**
     * 相关处理委托给 {@code com.google.protobuf.GeneratedMessageV3.parseWithIOException}。
     *
     * @param input 输入
     * @param extensionRegistry 扩展注册中心
     */
    public static ServiceInfoV2 parseFrom(
            java.io.InputStream input, com.google.protobuf.ExtensionRegistryLite extensionRegistry)
            throws java.io.IOException {
        return com.google.protobuf.GeneratedMessageV3.parseWithIOException(PARSER, input, extensionRegistry);
    }

    /**
     * 相关处理委托给 {@code com.google.protobuf.GeneratedMessageV3.parseDelimitedWithIOException}。
     *
     * @param input 输入
     */
    public static ServiceInfoV2 parseDelimitedFrom(java.io.InputStream input) throws java.io.IOException {
        return com.google.protobuf.GeneratedMessageV3.parseDelimitedWithIOException(PARSER, input);
    }

    /**
     * 相关处理委托给 {@code com.google.protobuf.GeneratedMessageV3.parseDelimitedWithIOException}。
     *
     * @param input 输入
     * @param extensionRegistry 扩展注册中心
     */
    public static ServiceInfoV2 parseDelimitedFrom(
            java.io.InputStream input, com.google.protobuf.ExtensionRegistryLite extensionRegistry)
            throws java.io.IOException {
        return com.google.protobuf.GeneratedMessageV3.parseDelimitedWithIOException(PARSER, input, extensionRegistry);
    }

    /**
     * 结果取自 {@code com.google.protobuf.GeneratedMessageV3.parseWithIOException(PARSER, input)}。
     *
     * @param input 输入
     */
    public static ServiceInfoV2 parseFrom(com.google.protobuf.CodedInputStream input) throws java.io.IOException {
        return com.google.protobuf.GeneratedMessageV3.parseWithIOException(PARSER, input);
    }

    /**
     * 相关处理委托给 {@code com.google.protobuf.GeneratedMessageV3.parseWithIOException}。
     *
     * @param input 输入
     * @param extensionRegistry 扩展注册中心
     */
    public static ServiceInfoV2 parseFrom(
            com.google.protobuf.CodedInputStream input, com.google.protobuf.ExtensionRegistryLite extensionRegistry)
            throws java.io.IOException {
        return com.google.protobuf.GeneratedMessageV3.parseWithIOException(PARSER, input, extensionRegistry);
    }

    /**
     * 结果取自 {@code newBuilder()}。
     */
    @Override
    public Builder newBuilderForType() {
        return newBuilder();
    }

    /**
     * 新建构建器。结果取自 {@code DEFAULT_INSTANCE.toBuilder()}。
     */
    public static Builder newBuilder() {
        return DEFAULT_INSTANCE.toBuilder();
    }

    /**
     * 新建构建器。结果取自 {@code DEFAULT_INSTANCE.toBuilder().mergeFrom(prototype)}。
     */
    public static Builder newBuilder(ServiceInfoV2 prototype) {
        return DEFAULT_INSTANCE.toBuilder().mergeFrom(prototype);
    }

    /**
     * 转换为构建器。
     */
    @Override
    public Builder toBuilder() {
        return this == DEFAULT_INSTANCE ? new Builder() : new Builder().mergeFrom(this);
    }

    /**
     * 返回路径中使用 {@code builder} 作为结果。
     *
     * @param parent 父级
     */
    @Override
    protected Builder newBuilderForType(BuilderParent parent) {
        Builder builder = new Builder(parent);
        return builder;
    }

    /**
     * 服务元数据中的构建器。承接 {@code com.google.protobuf.GeneratedMessageV3.Builder} 的约定。
     *
     * <pre>
     * Service information message.
     * </pre>
     *
     * Protobuf type {@code org.apache.dubbo.metadata.ServiceInfoV2}
     */
    public static final class Builder extends com.google.protobuf.GeneratedMessageV3.Builder<Builder>
            implements
            // @@protoc_insertion_point(builder_implements:org.apache.dubbo.metadata.ServiceInfoV2)
            ServiceInfoV2OrBuilder {
        /**
         * 读取描述符。
         *
         * @return 描述符
         */
        public static final com.google.protobuf.Descriptors.Descriptor getDescriptor() {
            return MetadataServiceV2OuterClass.internal_static_org_apache_dubbo_metadata_ServiceInfoV2_descriptor;
        }

        /**
         * 内部调用 {@link #internalGetParams}。
         *
         * @param number 数值
         */
        @SuppressWarnings({"rawtypes"})
        protected com.google.protobuf.MapField internalGetMapField(int number) {
            switch (number) {
                case 7:
                    return internalGetParams();
                default:
                    throw new RuntimeException("Invalid map field number: " + number);
            }
        }

        /**
         * 内部调用 {@link #internalGetMutableParams}。
         *
         * @param number 数值
         */
        @SuppressWarnings({"rawtypes"})
        protected com.google.protobuf.MapField internalGetMutableMapField(int number) {
            switch (number) {
                case 7:
                    return internalGetMutableParams();
                default:
                    throw new RuntimeException("Invalid map field number: " + number);
            }
        }

        @Override
        protected FieldAccessorTable internalGetFieldAccessorTable() {
            return MetadataServiceV2OuterClass
                    .internal_static_org_apache_dubbo_metadata_ServiceInfoV2_fieldAccessorTable
                    .ensureFieldAccessorsInitialized(ServiceInfoV2.class, Builder.class);
        }

        // Construct using org.apache.dubbo.metadata.ServiceInfoV2.newBuilder()
        private Builder() {}

        /**
         * 将 {@code parent} 传给父类构造器。
         *
         * @param parent 父级
         */
        private Builder(BuilderParent parent) {
            super(parent);
        }

        /**
         * 内部调用 {@link #internalGetMutableParams}。
         */
        @Override
        public Builder clear() {
            super.clear();
            bitField0_ = 0;
            name_ = "";
            group_ = "";
            version_ = "";
            protocol_ = "";
            port_ = 0;
            path_ = "";
            internalGetMutableParams().clear();
            return this;
        }

        @Override
        public com.google.protobuf.Descriptors.Descriptor getDescriptorForType() {
            return MetadataServiceV2OuterClass.internal_static_org_apache_dubbo_metadata_ServiceInfoV2_descriptor;
        }

        /**
         * 结果取自 {@code ServiceInfoV2.getDefaultInstance()}。
         */
        @Override
        public ServiceInfoV2 getDefaultInstanceForType() {
            return ServiceInfoV2.getDefaultInstance();
        }

        /**
         * 内部调用 {@link #buildPartial}。
         */
        @Override
        public ServiceInfoV2 build() {
            ServiceInfoV2 result = buildPartial();
            if (!result.isInitialized()) {
                throw newUninitializedMessageException(result);
            }
            return result;
        }

        /**
         * 内部调用 {@link #buildPartial0}。
         */
        @Override
        public ServiceInfoV2 buildPartial() {
            ServiceInfoV2 result = new ServiceInfoV2(this);
            if (bitField0_ != 0) {
                buildPartial0(result);
            }
            onBuilt();
            return result;
        }

        /**
         * 内部调用 {@link #internalGetParams}。
         *
         * @param result 结果
         */
        private void buildPartial0(ServiceInfoV2 result) {
            int from_bitField0_ = bitField0_;
            if (((from_bitField0_ & 0x00000001) != 0)) {
                result.name_ = name_;
            }
            if (((from_bitField0_ & 0x00000002) != 0)) {
                result.group_ = group_;
            }
            if (((from_bitField0_ & 0x00000004) != 0)) {
                result.version_ = version_;
            }
            if (((from_bitField0_ & 0x00000008) != 0)) {
                result.protocol_ = protocol_;
            }
            if (((from_bitField0_ & 0x00000010) != 0)) {
                result.port_ = port_;
            }
            if (((from_bitField0_ & 0x00000020) != 0)) {
                result.path_ = path_;
            }
            if (((from_bitField0_ & 0x00000040) != 0)) {
                result.params_ = internalGetParams();
                result.params_.makeImmutable();
            }
        }

        /**
         * 建立此对象的副本。结果取自 {@code super.clone()}。
         */
        @Override
        public Builder clone() {
            return super.clone();
        }

        /**
         * 设置字段。结果取自 {@code super.setField(field, value)}。
         *
         * @param field 字段
         * @param value 值
         */
        @Override
        public Builder setField(com.google.protobuf.Descriptors.FieldDescriptor field, Object value) {
            return super.setField(field, value);
        }

        /**
         * 清除字段。结果取自 {@code super.clearField(field)}。
         *
         * @param field 字段
         */
        @Override
        public Builder clearField(com.google.protobuf.Descriptors.FieldDescriptor field) {
            return super.clearField(field);
        }

        /**
         * 结果取自 {@code super.clearOneof(oneof)}。
         */
        @Override
        public Builder clearOneof(com.google.protobuf.Descriptors.OneofDescriptor oneof) {
            return super.clearOneof(oneof);
        }

        /**
         * 结果取自 {@code super.setRepeatedField(field, index, value)}。
         *
         * @param field 字段
         * @param index 下标
         * @param value 值
         */
        @Override
        public Builder setRepeatedField(
                com.google.protobuf.Descriptors.FieldDescriptor field, int index, Object value) {
            return super.setRepeatedField(field, index, value);
        }

        /**
         * 结果取自 {@code super.addRepeatedField(field, value)}。
         *
         * @param field 字段
         * @param value 值
         */
        @Override
        public Builder addRepeatedField(com.google.protobuf.Descriptors.FieldDescriptor field, Object value) {
            return super.addRepeatedField(field, value);
        }

        /**
         * {@code other instanceof ServiceInfoV2} 成立时返回 {@code mergeFrom((ServiceInfoV2) other)}。
         * 相关处理委托给 {@code super.mergeFrom}。
         *
         * @param other 比较对象
         */
        @Override
        public Builder mergeFrom(com.google.protobuf.Message other) {
            if (other instanceof ServiceInfoV2) {
                return mergeFrom((ServiceInfoV2) other);
            } else {
                super.mergeFrom(other);
                return this;
            }
        }

        /**
         * {@code other == ServiceInfoV2.getDefaultInstance()} 成立时返回 {@code this}。
         * 其中设置端口的步骤交给 {@link #setPort}。
         *
         * @param other 比较对象
         */
        public Builder mergeFrom(ServiceInfoV2 other) {
            if (other == ServiceInfoV2.getDefaultInstance()) {
                return this;
            }
            if (!other.getName().isEmpty()) {
                name_ = other.name_;
                bitField0_ |= 0x00000001;
                onChanged();
            }
            if (!other.getGroup().isEmpty()) {
                group_ = other.group_;
                bitField0_ |= 0x00000002;
                onChanged();
            }
            if (!other.getVersion().isEmpty()) {
                version_ = other.version_;
                bitField0_ |= 0x00000004;
                onChanged();
            }
            if (!other.getProtocol().isEmpty()) {
                protocol_ = other.protocol_;
                bitField0_ |= 0x00000008;
                onChanged();
            }
            if (other.getPort() != 0) {
                setPort(other.getPort());
            }
            if (!other.getPath().isEmpty()) {
                path_ = other.path_;
                bitField0_ |= 0x00000020;
                onChanged();
            }
            internalGetMutableParams().mergeFrom(other.internalGetParams());
            bitField0_ |= 0x00000040;
            this.mergeUnknownFields(other.getUnknownFields());
            onChanged();
            return this;
        }

        /**
         * 判断初始化条件是否成立。该实现固定返回 {@code true}。
         *
         * @return 条件是否成立
         */
        @Override
        public final boolean isInitialized() {
            return true;
        }

        /**
         * 扩展注册中心为空时抛出 {@code NullPointerException}。
         * 内部调用 {@link #internalGetMutableParams}。
         *
         * @param input 输入
         * @param extensionRegistry 扩展注册中心
         */
        @Override
        public Builder mergeFrom(
                com.google.protobuf.CodedInputStream input, com.google.protobuf.ExtensionRegistryLite extensionRegistry)
                throws java.io.IOException {
            if (extensionRegistry == null) {
                throw new NullPointerException();
            }
            try {
                boolean done = false;
                while (!done) {
                    int tag = input.readTag();
                    switch (tag) {
                        case 0:
                            done = true;
                            break;
                        case 10: {
                            name_ = input.readStringRequireUtf8();
                            bitField0_ |= 0x00000001;
                            break;
                        } // case 10
                        case 18: {
                            group_ = input.readStringRequireUtf8();
                            bitField0_ |= 0x00000002;
                            break;
                        } // case 18
                        case 26: {
                            version_ = input.readStringRequireUtf8();
                            bitField0_ |= 0x00000004;
                            break;
                        } // case 26
                        case 34: {
                            protocol_ = input.readStringRequireUtf8();
                            bitField0_ |= 0x00000008;
                            break;
                        } // case 34
                        case 40: {
                            port_ = input.readInt32();
                            bitField0_ |= 0x00000010;
                            break;
                        } // case 40
                        case 50: {
                            path_ = input.readStringRequireUtf8();
                            bitField0_ |= 0x00000020;
                            break;
                        } // case 50
                        case 58: {
                            com.google.protobuf.MapEntry<String, String> params__ = input.readMessage(
                                    ParamsDefaultEntryHolder.defaultEntry.getParserForType(), extensionRegistry);
                            internalGetMutableParams().getMutableMap().put(params__.getKey(), params__.getValue());
                            bitField0_ |= 0x00000040;
                            break;
                        } // case 58
                        default: {
                            if (!super.parseUnknownField(input, extensionRegistry, tag)) {
                                done = true; // was an endgroup tag
                            }
                            break;
                        } // default:
                    } // switch (tag)
                } // while (!done)
            } catch (com.google.protobuf.InvalidProtocolBufferException e) {
                throw e.unwrapIOException();
            } finally {
                onChanged();
            } // finally
            return this;
        }

        /** 由 {@link #clear} 更新的状态。 */
        private int bitField0_;

        /** 名称。由 {@link #clear} 更新的状态。 */
        private Object name_ = "";

        /**
         * 读取名称。相关处理委托给 {@code bs.toStringUtf8}。
         *
         * <pre>
         * The service name.
         * </pre>
         *
         * <code>string name = 1;</code>
         * @return The name.
         */
        public String getName() {
            Object ref = name_;
            if (!(ref instanceof String)) {
                com.google.protobuf.ByteString bs = (com.google.protobuf.ByteString) ref;
                String s = bs.toStringUtf8();
                name_ = s;
                return s;
            } else {
                return (String) ref;
            }
        }

        /**
         * 读取名称字节数据。相关处理委托给 {@code com.google.protobuf.ByteString.copyFromUtf8}。
         *
         * <pre>
         * The service name.
         * </pre>
         *
         * <code>string name = 1;</code>
         * @return The bytes for name.
         */
        public com.google.protobuf.ByteString getNameBytes() {
            Object ref = name_;
            if (ref instanceof String) {
                com.google.protobuf.ByteString b = com.google.protobuf.ByteString.copyFromUtf8((String) ref);
                name_ = b;
                return b;
            } else {
                return (com.google.protobuf.ByteString) ref;
            }
        }

        /**
         * 设置名称。值为空时抛出 {@code NullPointerException}。
         *
         * <pre>
         * The service name.
         * </pre>
         *
         * <code>string name = 1;</code>
         * @param value The name to set.
         * @return This builder for chaining.
         */
        public Builder setName(String value) {
            if (value == null) {
                throw new NullPointerException();
            }
            name_ = value;
            bitField0_ |= 0x00000001;
            onChanged();
            return this;
        }

        /**
         * 清除名称。
         *
         * <pre>
         * The service name.
         * </pre>
         *
         * <code>string name = 1;</code>
         * @return This builder for chaining.
         */
        public Builder clearName() {
            name_ = getDefaultInstance().getName();
            bitField0_ = (bitField0_ & ~0x00000001);
            onChanged();
            return this;
        }

        /**
         * 设置名称字节数据。值为空时抛出 {@code NullPointerException}。
         *
         * <pre>
         * The service name.
         * </pre>
         *
         * <code>string name = 1;</code>
         * @param value The bytes for name to set.
         * @return This builder for chaining.
         */
        public Builder setNameBytes(com.google.protobuf.ByteString value) {
            if (value == null) {
                throw new NullPointerException();
            }
            checkByteStringIsUtf8(value);
            name_ = value;
            bitField0_ |= 0x00000001;
            onChanged();
            return this;
        }

        /** 分组。由 {@link #clear} 更新的状态。 */
        private Object group_ = "";

        /**
         * 读取分组。相关处理委托给 {@code bs.toStringUtf8}。
         *
         * <pre>
         * The service group.
         * </pre>
         *
         * <code>string group = 2;</code>
         * @return The group.
         */
        public String getGroup() {
            Object ref = group_;
            if (!(ref instanceof String)) {
                com.google.protobuf.ByteString bs = (com.google.protobuf.ByteString) ref;
                String s = bs.toStringUtf8();
                group_ = s;
                return s;
            } else {
                return (String) ref;
            }
        }

        /**
         * 读取分组字节数据。相关处理委托给 {@code com.google.protobuf.ByteString.copyFromUtf8}。
         *
         * <pre>
         * The service group.
         * </pre>
         *
         * <code>string group = 2;</code>
         * @return The bytes for group.
         */
        public com.google.protobuf.ByteString getGroupBytes() {
            Object ref = group_;
            if (ref instanceof String) {
                com.google.protobuf.ByteString b = com.google.protobuf.ByteString.copyFromUtf8((String) ref);
                group_ = b;
                return b;
            } else {
                return (com.google.protobuf.ByteString) ref;
            }
        }

        /**
         * 设置分组。值为空时抛出 {@code NullPointerException}。
         *
         * <pre>
         * The service group.
         * </pre>
         *
         * <code>string group = 2;</code>
         * @param value The group to set.
         * @return This builder for chaining.
         */
        public Builder setGroup(String value) {
            if (value == null) {
                throw new NullPointerException();
            }
            group_ = value;
            bitField0_ |= 0x00000002;
            onChanged();
            return this;
        }

        /**
         * 清除分组。
         *
         * <pre>
         * The service group.
         * </pre>
         *
         * <code>string group = 2;</code>
         * @return This builder for chaining.
         */
        public Builder clearGroup() {
            group_ = getDefaultInstance().getGroup();
            bitField0_ = (bitField0_ & ~0x00000002);
            onChanged();
            return this;
        }

        /**
         * 设置分组字节数据。值为空时抛出 {@code NullPointerException}。
         *
         * <pre>
         * The service group.
         * </pre>
         *
         * <code>string group = 2;</code>
         * @param value The bytes for group to set.
         * @return This builder for chaining.
         */
        public Builder setGroupBytes(com.google.protobuf.ByteString value) {
            if (value == null) {
                throw new NullPointerException();
            }
            checkByteStringIsUtf8(value);
            group_ = value;
            bitField0_ |= 0x00000002;
            onChanged();
            return this;
        }

        /** 版本。由 {@link #clear} 更新的状态。 */
        private Object version_ = "";

        /**
         * 读取版本。相关处理委托给 {@code bs.toStringUtf8}。
         *
         * <pre>
         * The service version.
         * </pre>
         *
         * <code>string version = 3;</code>
         * @return The version.
         */
        public String getVersion() {
            Object ref = version_;
            if (!(ref instanceof String)) {
                com.google.protobuf.ByteString bs = (com.google.protobuf.ByteString) ref;
                String s = bs.toStringUtf8();
                version_ = s;
                return s;
            } else {
                return (String) ref;
            }
        }

        /**
         * 读取版本字节数据。相关处理委托给 {@code com.google.protobuf.ByteString.copyFromUtf8}。
         *
         * <pre>
         * The service version.
         * </pre>
         *
         * <code>string version = 3;</code>
         * @return The bytes for version.
         */
        public com.google.protobuf.ByteString getVersionBytes() {
            Object ref = version_;
            if (ref instanceof String) {
                com.google.protobuf.ByteString b = com.google.protobuf.ByteString.copyFromUtf8((String) ref);
                version_ = b;
                return b;
            } else {
                return (com.google.protobuf.ByteString) ref;
            }
        }

        /**
         * 设置版本。值为空时抛出 {@code NullPointerException}。
         *
         * <pre>
         * The service version.
         * </pre>
         *
         * <code>string version = 3;</code>
         * @param value The version to set.
         * @return This builder for chaining.
         */
        public Builder setVersion(String value) {
            if (value == null) {
                throw new NullPointerException();
            }
            version_ = value;
            bitField0_ |= 0x00000004;
            onChanged();
            return this;
        }

        /**
         * 清除版本。
         *
         * <pre>
         * The service version.
         * </pre>
         *
         * <code>string version = 3;</code>
         * @return This builder for chaining.
         */
        public Builder clearVersion() {
            version_ = getDefaultInstance().getVersion();
            bitField0_ = (bitField0_ & ~0x00000004);
            onChanged();
            return this;
        }

        /**
         * 设置版本字节数据。值为空时抛出 {@code NullPointerException}。
         *
         * <pre>
         * The service version.
         * </pre>
         *
         * <code>string version = 3;</code>
         * @param value The bytes for version to set.
         * @return This builder for chaining.
         */
        public Builder setVersionBytes(com.google.protobuf.ByteString value) {
            if (value == null) {
                throw new NullPointerException();
            }
            checkByteStringIsUtf8(value);
            version_ = value;
            bitField0_ |= 0x00000004;
            onChanged();
            return this;
        }

        /** 协议。由 {@link #clear} 更新的状态。 */
        private Object protocol_ = "";

        /**
         * 读取协议。相关处理委托给 {@code bs.toStringUtf8}。
         *
         * <pre>
         * The service protocol.
         * </pre>
         *
         * <code>string protocol = 4;</code>
         * @return The protocol.
         */
        public String getProtocol() {
            Object ref = protocol_;
            if (!(ref instanceof String)) {
                com.google.protobuf.ByteString bs = (com.google.protobuf.ByteString) ref;
                String s = bs.toStringUtf8();
                protocol_ = s;
                return s;
            } else {
                return (String) ref;
            }
        }

        /**
         * 读取协议字节数据。相关处理委托给 {@code com.google.protobuf.ByteString.copyFromUtf8}。
         *
         * <pre>
         * The service protocol.
         * </pre>
         *
         * <code>string protocol = 4;</code>
         * @return The bytes for protocol.
         */
        public com.google.protobuf.ByteString getProtocolBytes() {
            Object ref = protocol_;
            if (ref instanceof String) {
                com.google.protobuf.ByteString b = com.google.protobuf.ByteString.copyFromUtf8((String) ref);
                protocol_ = b;
                return b;
            } else {
                return (com.google.protobuf.ByteString) ref;
            }
        }

        /**
         * 设置协议。值为空时抛出 {@code NullPointerException}。
         *
         * <pre>
         * The service protocol.
         * </pre>
         *
         * <code>string protocol = 4;</code>
         * @param value The protocol to set.
         * @return This builder for chaining.
         */
        public Builder setProtocol(String value) {
            if (value == null) {
                throw new NullPointerException();
            }
            protocol_ = value;
            bitField0_ |= 0x00000008;
            onChanged();
            return this;
        }

        /**
         * 清除协议。
         *
         * <pre>
         * The service protocol.
         * </pre>
         *
         * <code>string protocol = 4;</code>
         * @return This builder for chaining.
         */
        public Builder clearProtocol() {
            protocol_ = getDefaultInstance().getProtocol();
            bitField0_ = (bitField0_ & ~0x00000008);
            onChanged();
            return this;
        }

        /**
         * 设置协议字节数据。值为空时抛出 {@code NullPointerException}。
         *
         * <pre>
         * The service protocol.
         * </pre>
         *
         * <code>string protocol = 4;</code>
         * @param value The bytes for protocol to set.
         * @return This builder for chaining.
         */
        public Builder setProtocolBytes(com.google.protobuf.ByteString value) {
            if (value == null) {
                throw new NullPointerException();
            }
            checkByteStringIsUtf8(value);
            protocol_ = value;
            bitField0_ |= 0x00000008;
            onChanged();
            return this;
        }

        /** 端口。由 {@link #clear} 更新，{@link #getPort} 读取。 */
        private int port_;

        /**
         * 读取端口。
         *
         * <pre>
         * The service port.
         * </pre>
         *
         * <code>int32 port = 5;</code>
         * @return The port.
         * @see org.apache.dubbo.metadata.ServiceInfoV2OrBuilder#getPort
         */
        @Override
        public int getPort() {
            return port_;
        }

        /**
         * 设置端口。
         *
         * <pre>
         * The service port.
         * </pre>
         *
         * <code>int32 port = 5;</code>
         * @param value The port to set.
         * @return This builder for chaining.
         */
        public Builder setPort(int value) {

            port_ = value;
            bitField0_ |= 0x00000010;
            onChanged();
            return this;
        }

        /**
         * 清除端口。
         *
         * <pre>
         * The service port.
         * </pre>
         *
         * <code>int32 port = 5;</code>
         * @return This builder for chaining.
         */
        public Builder clearPort() {
            bitField0_ = (bitField0_ & ~0x00000010);
            port_ = 0;
            onChanged();
            return this;
        }

        /** 路径。由 {@link #clear} 更新的状态。 */
        private Object path_ = "";

        /**
         * 读取路径。相关处理委托给 {@code bs.toStringUtf8}。
         *
         * <pre>
         * The service path.
         * </pre>
         *
         * <code>string path = 6;</code>
         * @return The path.
         */
        public String getPath() {
            Object ref = path_;
            if (!(ref instanceof String)) {
                com.google.protobuf.ByteString bs = (com.google.protobuf.ByteString) ref;
                String s = bs.toStringUtf8();
                path_ = s;
                return s;
            } else {
                return (String) ref;
            }
        }

        /**
         * 读取路径字节数据。相关处理委托给 {@code com.google.protobuf.ByteString.copyFromUtf8}。
         *
         * <pre>
         * The service path.
         * </pre>
         *
         * <code>string path = 6;</code>
         * @return The bytes for path.
         */
        public com.google.protobuf.ByteString getPathBytes() {
            Object ref = path_;
            if (ref instanceof String) {
                com.google.protobuf.ByteString b = com.google.protobuf.ByteString.copyFromUtf8((String) ref);
                path_ = b;
                return b;
            } else {
                return (com.google.protobuf.ByteString) ref;
            }
        }

        /**
         * 设置路径。值为空时抛出 {@code NullPointerException}。
         *
         * <pre>
         * The service path.
         * </pre>
         *
         * <code>string path = 6;</code>
         * @param value The path to set.
         * @return This builder for chaining.
         */
        public Builder setPath(String value) {
            if (value == null) {
                throw new NullPointerException();
            }
            path_ = value;
            bitField0_ |= 0x00000020;
            onChanged();
            return this;
        }

        /**
         * 清除路径。
         *
         * <pre>
         * The service path.
         * </pre>
         *
         * <code>string path = 6;</code>
         * @return This builder for chaining.
         */
        public Builder clearPath() {
            path_ = getDefaultInstance().getPath();
            bitField0_ = (bitField0_ & ~0x00000020);
            onChanged();
            return this;
        }

        /**
         * 设置路径字节数据。值为空时抛出 {@code NullPointerException}。
         *
         * <pre>
         * The service path.
         * </pre>
         *
         * <code>string path = 6;</code>
         * @param value The bytes for path to set.
         * @return This builder for chaining.
         */
        public Builder setPathBytes(com.google.protobuf.ByteString value) {
            if (value == null) {
                throw new NullPointerException();
            }
            checkByteStringIsUtf8(value);
            path_ = value;
            bitField0_ |= 0x00000020;
            onChanged();
            return this;
        }

        /** 参数集合。保存 {@link #internalGetParams} 返回的值。 */
        private com.google.protobuf.MapField<String, String> params_;

        /**
         * 相关处理委托给 {@code com.google.protobuf.MapField.emptyMapField}。
         */
        private com.google.protobuf.MapField<String, String> internalGetParams() {
            if (params_ == null) {
                return com.google.protobuf.MapField.emptyMapField(ParamsDefaultEntryHolder.defaultEntry);
            }
            return params_;
        }

        /**
         * 相关处理委托给 {@code com.google.protobuf.MapField.newMapField}。
         */
        private com.google.protobuf.MapField<String, String> internalGetMutableParams() {
            if (params_ == null) {
                params_ = com.google.protobuf.MapField.newMapField(ParamsDefaultEntryHolder.defaultEntry);
            }
            if (!params_.isMutable()) {
                params_ = params_.copy();
            }
            bitField0_ |= 0x00000040;
            onChanged();
            return params_;
        }

        /**
         * 读取参数集合数量。结果取自 {@code internalGetParams().getMap().size()}。
         *
         * @return 参数集合数量
         */
        public int getParamsCount() {
            return internalGetParams().getMap().size();
        }

        /**
         * 检查是否包含参数集合。键为空时抛出 {@code NullPointerException}。
         *
         * <pre>
         * A map of service parameters.
         * </pre>
         *
         * <code>map&lt;string, string&gt; params = 7;</code>
         *
         * @param key 键
         * @see org.apache.dubbo.metadata.ServiceInfoV2OrBuilder#containsParams
         */
        @Override
        public boolean containsParams(String key) {
            if (key == null) {
                throw new NullPointerException("map key");
            }
            return internalGetParams().getMap().containsKey(key);
        }

        /**
         * 读取参数集合。结果取自 {@code getParamsMap()}。
         *
         * Use {@link #getParamsMap()} instead.
         *
         * @see org.apache.dubbo.metadata.ServiceInfoV2OrBuilder#getParams
         */
        @Override
        @Deprecated
        public java.util.Map<String, String> getParams() {
            return getParamsMap();
        }

        /**
         * 读取参数集合映射表。结果取自 {@code internalGetParams().getMap()}。
         *
         * <pre>
         * A map of service parameters.
         * </pre>
         *
         * <code>map&lt;string, string&gt; params = 7;</code>
         *
         * @see org.apache.dubbo.metadata.ServiceInfoV2OrBuilder#getParamsMap
         */
        @Override
        public java.util.Map<String, String> getParamsMap() {
            return internalGetParams().getMap();
        }

        /**
         * 键为空时抛出 {@code NullPointerException}。内部调用 {@link #internalGetParams}。
         *
         * <pre>
         * A map of service parameters.
         * </pre>
         *
         * <code>map&lt;string, string&gt; params = 7;</code>
         *
         * @param key 键
         * @param defaultValue 缺省值
         * @see org.apache.dubbo.metadata.ServiceInfoV2OrBuilder#getParamsOrDefault
         */
        @Override
        public /* nullable */ String getParamsOrDefault(
                String key,
                /* nullable */
                String defaultValue) {
            if (key == null) {
                throw new NullPointerException("map key");
            }
            java.util.Map<String, String> map = internalGetParams().getMap();
            return map.containsKey(key) ? map.get(key) : defaultValue;
        }

        /**
         * 键为空时抛出 {@code NullPointerException}。内部调用 {@link #internalGetParams}。
         *
         * <pre>
         * A map of service parameters.
         * </pre>
         *
         * <code>map&lt;string, string&gt; params = 7;</code>
         *
         * @param key 键
         * @see org.apache.dubbo.metadata.ServiceInfoV2OrBuilder#getParamsOrThrow
         */
        @Override
        public String getParamsOrThrow(String key) {
            if (key == null) {
                throw new NullPointerException("map key");
            }
            java.util.Map<String, String> map = internalGetParams().getMap();
            if (!map.containsKey(key)) {
                throw new IllegalArgumentException();
            }
            return map.get(key);
        }

        /**
         * 清除参数集合。内部调用 {@link #internalGetMutableParams}。
         */
        public Builder clearParams() {
            bitField0_ = (bitField0_ & ~0x00000040);
            internalGetMutableParams().getMutableMap().clear();
            return this;
        }

        /**
         * 移除参数集合。键为空时抛出 {@code NullPointerException}。
         *
         * <pre>
         * A map of service parameters.
         * </pre>
         *
         * <code>map&lt;string, string&gt; params = 7;</code>
         *
         * @param key 键
         */
        public Builder removeParams(String key) {
            if (key == null) {
                throw new NullPointerException("map key");
            }
            internalGetMutableParams().getMutableMap().remove(key);
            return this;
        }

        /**
         * 内部调用 {@link #internalGetMutableParams}。
         *
         * Use alternate mutation accessors instead.
         */
        @Deprecated
        public java.util.Map<String, String> getMutableParams() {
            bitField0_ |= 0x00000040;
            return internalGetMutableParams().getMutableMap();
        }

        /**
         * 写入参数集合。键为空时抛出 {@code NullPointerException}。
         *
         * <pre>
         * A map of service parameters.
         * </pre>
         *
         * <code>map&lt;string, string&gt; params = 7;</code>
         *
         * @param key 键
         * @param value 值
         */
        public Builder putParams(String key, String value) {
            if (key == null) {
                throw new NullPointerException("map key");
            }
            if (value == null) {
                throw new NullPointerException("map value");
            }
            internalGetMutableParams().getMutableMap().put(key, value);
            bitField0_ |= 0x00000040;
            return this;
        }

        /**
         * 内部调用 {@link #internalGetMutableParams}。
         *
         * <pre>
         * A map of service parameters.
         * </pre>
         *
         * <code>map&lt;string, string&gt; params = 7;</code>
         *
         * @param values 多个值
         */
        public Builder putAllParams(java.util.Map<String, String> values) {
            internalGetMutableParams().getMutableMap().putAll(values);
            bitField0_ |= 0x00000040;
            return this;
        }

        /**
         * 结果取自 {@code super.setUnknownFields(unknownFields)}。
         */
        @Override
        public final Builder setUnknownFields(final com.google.protobuf.UnknownFieldSet unknownFields) {
            return super.setUnknownFields(unknownFields);
        }

        /**
         * 结果取自 {@code super.mergeUnknownFields(unknownFields)}。
         */
        @Override
        public final Builder mergeUnknownFields(final com.google.protobuf.UnknownFieldSet unknownFields) {
            return super.mergeUnknownFields(unknownFields);
        }

        // @@protoc_insertion_point(builder_scope:org.apache.dubbo.metadata.ServiceInfoV2)
    }

    // @@protoc_insertion_point(class_scope:org.apache.dubbo.metadata.ServiceInfoV2)
    private static final ServiceInfoV2 DEFAULT_INSTANCE;

    static {
        DEFAULT_INSTANCE = new ServiceInfoV2();
    }

    /**
     * 读取默认实例。
     *
     * @return 默认实例
     */
    public static ServiceInfoV2 getDefaultInstance() {
        return DEFAULT_INSTANCE;
    }

    private static final com.google.protobuf.Parser<ServiceInfoV2> PARSER =
            new com.google.protobuf.AbstractParser<ServiceInfoV2>() {
                @Override
                public ServiceInfoV2 parsePartialFrom(
                        com.google.protobuf.CodedInputStream input,
                        com.google.protobuf.ExtensionRegistryLite extensionRegistry)
                        throws com.google.protobuf.InvalidProtocolBufferException {
                    Builder builder = newBuilder();
                    try {
                        builder.mergeFrom(input, extensionRegistry);
                    } catch (com.google.protobuf.InvalidProtocolBufferException e) {
                        throw e.setUnfinishedMessage(builder.buildPartial());
                    } catch (com.google.protobuf.UninitializedMessageException e) {
                        throw e.asInvalidProtocolBufferException().setUnfinishedMessage(builder.buildPartial());
                    } catch (java.io.IOException e) {
                        throw new com.google.protobuf.InvalidProtocolBufferException(e)
                                .setUnfinishedMessage(builder.buildPartial());
                    }
                    return builder.buildPartial();
                }
            };

    /**
     * 返回字段 {@code PARSER}。
     */
    public static com.google.protobuf.Parser<ServiceInfoV2> parser() {
        return PARSER;
    }

    /**
     * 返回字段 {@code PARSER}。
     */
    @Override
    public com.google.protobuf.Parser<ServiceInfoV2> getParserForType() {
        return PARSER;
    }

    /**
     * 读取默认实例。
     */
    @Override
    public ServiceInfoV2 getDefaultInstanceForType() {
        return DEFAULT_INSTANCE;
    }
}
