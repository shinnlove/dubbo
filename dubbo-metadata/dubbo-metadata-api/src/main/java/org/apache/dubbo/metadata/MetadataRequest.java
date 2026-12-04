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
 * 服务元数据中的 {@code MetadataRequest}。
 * 承接 {@code com.google.protobuf.GeneratedMessageV3} 的约定。
 * 主要处理入口为 {@code writeTo}。
 *
 * <pre>
 * Metadata request message.
 * </pre>
 *
 * Protobuf type {@code org.apache.dubbo.metadata.MetadataRequest}
 */
public final class MetadataRequest extends com.google.protobuf.GeneratedMessageV3
        implements
        // @@protoc_insertion_point(message_implements:org.apache.dubbo.metadata.MetadataRequest)
        MetadataRequestOrBuilder {
    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 0L;

    // Use MetadataRequest.newBuilder() to construct.
    /**
     * 将 {@code builder} 传给父类构造器。
     *
     * @param builder 构建器
     */
    private MetadataRequest(com.google.protobuf.GeneratedMessageV3.Builder<?> builder) {
        super(builder);
    }

    /**
     * 初始化 {@code MetadataRequest}。
     */
    private MetadataRequest() {
        revision_ = "";
    }

    /**
     * 新建并返回 {@code MetadataRequest}。
     */
    @Override
    @SuppressWarnings({"unused"})
    protected Object newInstance(UnusedPrivateParameter unused) {
        return new MetadataRequest();
    }

    /**
     * 读取描述符。
     *
     * @return 描述符
     */
    public static final com.google.protobuf.Descriptors.Descriptor getDescriptor() {
        return MetadataServiceV2OuterClass.internal_static_org_apache_dubbo_metadata_MetadataRequest_descriptor;
    }

    @Override
    protected FieldAccessorTable internalGetFieldAccessorTable() {
        return MetadataServiceV2OuterClass.internal_static_org_apache_dubbo_metadata_MetadataRequest_fieldAccessorTable
                .ensureFieldAccessorsInitialized(MetadataRequest.class, Builder.class);
    }

    public static final int REVISION_FIELD_NUMBER = 1;

    /** 元数据版本标识。 */
    @SuppressWarnings("serial")
    private volatile Object revision_ = "";

    /**
     * 读取元数据版本标识。{@code ref instanceof String} 成立时返回 {@code (String) ref}。
     *
     * <pre>
     * The revision of the metadata.
     * </pre>
     *
     * <code>string revision = 1;</code>
     * @return The revision.
     * @see org.apache.dubbo.metadata.MetadataRequestOrBuilder#getRevision
     */
    @Override
    public String getRevision() {
        Object ref = revision_;
        if (ref instanceof String) {
            return (String) ref;
        } else {
            com.google.protobuf.ByteString bs = (com.google.protobuf.ByteString) ref;
            String s = bs.toStringUtf8();
            revision_ = s;
            return s;
        }
    }

    /**
     * 读取元数据版本标识字节数据。相关处理委托给 {@code com.google.protobuf.ByteString.copyFromUtf8}。
     *
     * <pre>
     * The revision of the metadata.
     * </pre>
     *
     * <code>string revision = 1;</code>
     * @return The bytes for revision.
     * @see org.apache.dubbo.metadata.MetadataRequestOrBuilder#getRevisionBytes
     */
    @Override
    public com.google.protobuf.ByteString getRevisionBytes() {
        Object ref = revision_;
        if (ref instanceof String) {
            com.google.protobuf.ByteString b = com.google.protobuf.ByteString.copyFromUtf8((String) ref);
            revision_ = b;
            return b;
        } else {
            return (com.google.protobuf.ByteString) ref;
        }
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
     * 相关处理委托给 {@code com.google.protobuf.GeneratedMessageV3.writeString}。
     *
     * @param output 输出
     */
    @Override
    public void writeTo(com.google.protobuf.CodedOutputStream output) throws java.io.IOException {
        if (!com.google.protobuf.GeneratedMessageV3.isStringEmpty(revision_)) {
            com.google.protobuf.GeneratedMessageV3.writeString(output, 1, revision_);
        }
        getUnknownFields().writeTo(output);
    }

    /**
     * {@code size != -1} 成立时返回 {@code size}。
     * 相关处理委托给 {@code com.google.protobuf.GeneratedMessageV3.isStringEmpty}。
     */
    @Override
    public int getSerializedSize() {
        int size = memoizedSize;
        if (size != -1) {
            return size;
        }

        size = 0;
        if (!com.google.protobuf.GeneratedMessageV3.isStringEmpty(revision_)) {
            size += com.google.protobuf.GeneratedMessageV3.computeStringSize(1, revision_);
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
        if (!(obj instanceof MetadataRequest)) {
            return super.equals(obj);
        }
        MetadataRequest other = (MetadataRequest) obj;

        if (!getRevision().equals(other.getRevision())) {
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
        hash = (37 * hash) + REVISION_FIELD_NUMBER;
        hash = (53 * hash) + getRevision().hashCode();
        hash = (29 * hash) + getUnknownFields().hashCode();
        memoizedHashCode = hash;
        return hash;
    }

    /**
     * 结果取自 {@code PARSER.parseFrom(data)}。
     *
     * @param data 数据
     */
    public static MetadataRequest parseFrom(java.nio.ByteBuffer data)
            throws com.google.protobuf.InvalidProtocolBufferException {
        return PARSER.parseFrom(data);
    }

    /**
     * 结果取自 {@code PARSER.parseFrom(data, extensionRegistry)}。
     *
     * @param data 数据
     * @param extensionRegistry 扩展注册中心
     */
    public static MetadataRequest parseFrom(
            java.nio.ByteBuffer data, com.google.protobuf.ExtensionRegistryLite extensionRegistry)
            throws com.google.protobuf.InvalidProtocolBufferException {
        return PARSER.parseFrom(data, extensionRegistry);
    }

    /**
     * 结果取自 {@code PARSER.parseFrom(data)}。
     *
     * @param data 数据
     */
    public static MetadataRequest parseFrom(com.google.protobuf.ByteString data)
            throws com.google.protobuf.InvalidProtocolBufferException {
        return PARSER.parseFrom(data);
    }

    /**
     * 结果取自 {@code PARSER.parseFrom(data, extensionRegistry)}。
     *
     * @param data 数据
     * @param extensionRegistry 扩展注册中心
     */
    public static MetadataRequest parseFrom(
            com.google.protobuf.ByteString data, com.google.protobuf.ExtensionRegistryLite extensionRegistry)
            throws com.google.protobuf.InvalidProtocolBufferException {
        return PARSER.parseFrom(data, extensionRegistry);
    }

    /**
     * 结果取自 {@code PARSER.parseFrom(data)}。
     *
     * @param data 数据
     */
    public static MetadataRequest parseFrom(byte[] data) throws com.google.protobuf.InvalidProtocolBufferException {
        return PARSER.parseFrom(data);
    }

    /**
     * 结果取自 {@code PARSER.parseFrom(data, extensionRegistry)}。
     *
     * @param data 数据
     * @param extensionRegistry 扩展注册中心
     */
    public static MetadataRequest parseFrom(byte[] data, com.google.protobuf.ExtensionRegistryLite extensionRegistry)
            throws com.google.protobuf.InvalidProtocolBufferException {
        return PARSER.parseFrom(data, extensionRegistry);
    }

    /**
     * 结果取自 {@code com.google.protobuf.GeneratedMessageV3.parseWithIOException(PARSER, input)}。
     *
     * @param input 输入
     */
    public static MetadataRequest parseFrom(java.io.InputStream input) throws java.io.IOException {
        return com.google.protobuf.GeneratedMessageV3.parseWithIOException(PARSER, input);
    }

    /**
     * 相关处理委托给 {@code com.google.protobuf.GeneratedMessageV3.parseWithIOException}。
     *
     * @param input 输入
     * @param extensionRegistry 扩展注册中心
     */
    public static MetadataRequest parseFrom(
            java.io.InputStream input, com.google.protobuf.ExtensionRegistryLite extensionRegistry)
            throws java.io.IOException {
        return com.google.protobuf.GeneratedMessageV3.parseWithIOException(PARSER, input, extensionRegistry);
    }

    /**
     * 相关处理委托给 {@code com.google.protobuf.GeneratedMessageV3.parseDelimitedWithIOException}。
     *
     * @param input 输入
     */
    public static MetadataRequest parseDelimitedFrom(java.io.InputStream input) throws java.io.IOException {
        return com.google.protobuf.GeneratedMessageV3.parseDelimitedWithIOException(PARSER, input);
    }

    /**
     * 相关处理委托给 {@code com.google.protobuf.GeneratedMessageV3.parseDelimitedWithIOException}。
     *
     * @param input 输入
     * @param extensionRegistry 扩展注册中心
     */
    public static MetadataRequest parseDelimitedFrom(
            java.io.InputStream input, com.google.protobuf.ExtensionRegistryLite extensionRegistry)
            throws java.io.IOException {
        return com.google.protobuf.GeneratedMessageV3.parseDelimitedWithIOException(PARSER, input, extensionRegistry);
    }

    /**
     * 结果取自 {@code com.google.protobuf.GeneratedMessageV3.parseWithIOException(PARSER, input)}。
     *
     * @param input 输入
     */
    public static MetadataRequest parseFrom(com.google.protobuf.CodedInputStream input) throws java.io.IOException {
        return com.google.protobuf.GeneratedMessageV3.parseWithIOException(PARSER, input);
    }

    /**
     * 相关处理委托给 {@code com.google.protobuf.GeneratedMessageV3.parseWithIOException}。
     *
     * @param input 输入
     * @param extensionRegistry 扩展注册中心
     */
    public static MetadataRequest parseFrom(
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
    public static Builder newBuilder(MetadataRequest prototype) {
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
     * Metadata request message.
     * </pre>
     *
     * Protobuf type {@code org.apache.dubbo.metadata.MetadataRequest}
     */
    public static final class Builder extends com.google.protobuf.GeneratedMessageV3.Builder<Builder>
            implements
            // @@protoc_insertion_point(builder_implements:org.apache.dubbo.metadata.MetadataRequest)
            MetadataRequestOrBuilder {
        /**
         * 读取描述符。
         *
         * @return 描述符
         */
        public static final com.google.protobuf.Descriptors.Descriptor getDescriptor() {
            return MetadataServiceV2OuterClass.internal_static_org_apache_dubbo_metadata_MetadataRequest_descriptor;
        }

        @Override
        protected FieldAccessorTable internalGetFieldAccessorTable() {
            return MetadataServiceV2OuterClass
                    .internal_static_org_apache_dubbo_metadata_MetadataRequest_fieldAccessorTable
                    .ensureFieldAccessorsInitialized(MetadataRequest.class, Builder.class);
        }

        // Construct using org.apache.dubbo.metadata.MetadataRequest.newBuilder()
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
         * 执行期间清空 {@code super}。
         */
        @Override
        public Builder clear() {
            super.clear();
            bitField0_ = 0;
            revision_ = "";
            return this;
        }

        @Override
        public com.google.protobuf.Descriptors.Descriptor getDescriptorForType() {
            return MetadataServiceV2OuterClass.internal_static_org_apache_dubbo_metadata_MetadataRequest_descriptor;
        }

        /**
         * 结果取自 {@code MetadataRequest.getDefaultInstance()}。
         */
        @Override
        public MetadataRequest getDefaultInstanceForType() {
            return MetadataRequest.getDefaultInstance();
        }

        /**
         * 内部调用 {@link #buildPartial}。
         */
        @Override
        public MetadataRequest build() {
            MetadataRequest result = buildPartial();
            if (!result.isInitialized()) {
                throw newUninitializedMessageException(result);
            }
            return result;
        }

        /**
         * 内部调用 {@link #buildPartial0}。
         */
        @Override
        public MetadataRequest buildPartial() {
            MetadataRequest result = new MetadataRequest(this);
            if (bitField0_ != 0) {
                buildPartial0(result);
            }
            onBuilt();
            return result;
        }

        private void buildPartial0(MetadataRequest result) {
            int from_bitField0_ = bitField0_;
            if (((from_bitField0_ & 0x00000001) != 0)) {
                result.revision_ = revision_;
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
         * {@code other instanceof MetadataRequest} 成立时返回 {@code mergeFrom((MetadataRequest) other)}。
         * 相关处理委托给 {@code super.mergeFrom}。
         *
         * @param other 比较对象
         */
        @Override
        public Builder mergeFrom(com.google.protobuf.Message other) {
            if (other instanceof MetadataRequest) {
                return mergeFrom((MetadataRequest) other);
            } else {
                super.mergeFrom(other);
                return this;
            }
        }

        /**
         * {@code other == MetadataRequest.getDefaultInstance()} 成立时返回 {@code this}。
         * 内部调用 {@link #mergeUnknownFields}。
         *
         * @param other 比较对象
         */
        public Builder mergeFrom(MetadataRequest other) {
            if (other == MetadataRequest.getDefaultInstance()) {
                return this;
            }
            if (!other.getRevision().isEmpty()) {
                revision_ = other.revision_;
                bitField0_ |= 0x00000001;
                onChanged();
            }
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
         * 扩展注册中心为空时抛出 {@code NullPointerException}。相关处理委托给 {@code input.readTag}。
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
                            revision_ = input.readStringRequireUtf8();
                            bitField0_ |= 0x00000001;
                            break;
                        } // case 10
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

        /** 元数据版本标识。由 {@link #clear} 更新的状态。 */
        private Object revision_ = "";

        /**
         * 读取元数据版本标识。相关处理委托给 {@code bs.toStringUtf8}。
         *
         * <pre>
         * The revision of the metadata.
         * </pre>
         *
         * <code>string revision = 1;</code>
         * @return The revision.
         */
        public String getRevision() {
            Object ref = revision_;
            if (!(ref instanceof String)) {
                com.google.protobuf.ByteString bs = (com.google.protobuf.ByteString) ref;
                String s = bs.toStringUtf8();
                revision_ = s;
                return s;
            } else {
                return (String) ref;
            }
        }

        /**
         * 读取元数据版本标识字节数据。相关处理委托给 {@code com.google.protobuf.ByteString.copyFromUtf8}。
         *
         * <pre>
         * The revision of the metadata.
         * </pre>
         *
         * <code>string revision = 1;</code>
         * @return The bytes for revision.
         */
        public com.google.protobuf.ByteString getRevisionBytes() {
            Object ref = revision_;
            if (ref instanceof String) {
                com.google.protobuf.ByteString b = com.google.protobuf.ByteString.copyFromUtf8((String) ref);
                revision_ = b;
                return b;
            } else {
                return (com.google.protobuf.ByteString) ref;
            }
        }

        /**
         * 设置元数据版本标识。值为空时抛出 {@code NullPointerException}。
         *
         * <pre>
         * The revision of the metadata.
         * </pre>
         *
         * <code>string revision = 1;</code>
         * @param value The revision to set.
         * @return This builder for chaining.
         */
        public Builder setRevision(String value) {
            if (value == null) {
                throw new NullPointerException();
            }
            revision_ = value;
            bitField0_ |= 0x00000001;
            onChanged();
            return this;
        }

        /**
         * 清除元数据版本标识。
         *
         * <pre>
         * The revision of the metadata.
         * </pre>
         *
         * <code>string revision = 1;</code>
         * @return This builder for chaining.
         */
        public Builder clearRevision() {
            revision_ = getDefaultInstance().getRevision();
            bitField0_ = (bitField0_ & ~0x00000001);
            onChanged();
            return this;
        }

        /**
         * 设置元数据版本标识字节数据。值为空时抛出 {@code NullPointerException}。
         *
         * <pre>
         * The revision of the metadata.
         * </pre>
         *
         * <code>string revision = 1;</code>
         * @param value The bytes for revision to set.
         * @return This builder for chaining.
         */
        public Builder setRevisionBytes(com.google.protobuf.ByteString value) {
            if (value == null) {
                throw new NullPointerException();
            }
            checkByteStringIsUtf8(value);
            revision_ = value;
            bitField0_ |= 0x00000001;
            onChanged();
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

        // @@protoc_insertion_point(builder_scope:org.apache.dubbo.metadata.MetadataRequest)
    }

    // @@protoc_insertion_point(class_scope:org.apache.dubbo.metadata.MetadataRequest)
    private static final MetadataRequest DEFAULT_INSTANCE;

    static {
        DEFAULT_INSTANCE = new MetadataRequest();
    }

    /**
     * 读取默认实例。
     *
     * @return 默认实例
     */
    public static MetadataRequest getDefaultInstance() {
        return DEFAULT_INSTANCE;
    }

    private static final com.google.protobuf.Parser<MetadataRequest> PARSER =
            new com.google.protobuf.AbstractParser<MetadataRequest>() {
                @Override
                public MetadataRequest parsePartialFrom(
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
    public static com.google.protobuf.Parser<MetadataRequest> parser() {
        return PARSER;
    }

    /**
     * 返回字段 {@code PARSER}。
     */
    @Override
    public com.google.protobuf.Parser<MetadataRequest> getParserForType() {
        return PARSER;
    }

    /**
     * 读取默认实例。
     */
    @Override
    public MetadataRequest getDefaultInstanceForType() {
        return DEFAULT_INSTANCE;
    }
}
