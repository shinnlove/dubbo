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
package org.apache.dubbo.xds.test.stream;

/**
 * xDS 配置与流量管理中的 {@code NativeStreamMessage}。
 * 承接 {@code com.google.protobuf.GeneratedMessage} 的约定。
 * 主要处理入口为 {@code writeTo}。
 *
 * Protobuf type {@code xds.native.testing.NativeStreamMessage}
 */
@com.google.protobuf.Generated
public final class NativeStreamMessage extends com.google.protobuf.GeneratedMessage
        implements
        // @@protoc_insertion_point(message_implements:xds.native.testing.NativeStreamMessage)
        NativeStreamMessageOrBuilder {
    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 0L;

    static {
        com.google.protobuf.RuntimeVersion.validateProtobufGencodeVersion(
                com.google.protobuf.RuntimeVersion.RuntimeDomain.PUBLIC,
                /* major= */ 4,
                /* minor= */ 33,
                /* patch= */ 4,
                /* suffix= */ "",
                "NativeStreamMessage");
    }
    // Use NativeStreamMessage.newBuilder() to construct.
    /**
     * 将 {@code builder} 传给父类构造器。
     *
     * @param builder 构建器
     */
    private NativeStreamMessage(com.google.protobuf.GeneratedMessage.Builder<?> builder) {
        super(builder);
    }

    /**
     * 初始化 {@code NativeStreamMessage}。
     */
    private NativeStreamMessage() {
        value_ = "";
    }

    /**
     * 读取描述符。
     *
     * @return 描述符
     */
    public static final com.google.protobuf.Descriptors.Descriptor getDescriptor() {
        return org.apache.dubbo.xds.test.stream.NativeStreamsOuterClass
                .internal_static_xds_native_testing_NativeStreamMessage_descriptor;
    }

    @java.lang.Override
    protected com.google.protobuf.GeneratedMessage.FieldAccessorTable internalGetFieldAccessorTable() {
        return org.apache.dubbo.xds.test.stream.NativeStreamsOuterClass
                .internal_static_xds_native_testing_NativeStreamMessage_fieldAccessorTable
                .ensureFieldAccessorsInitialized(
                        org.apache.dubbo.xds.test.stream.NativeStreamMessage.class,
                        org.apache.dubbo.xds.test.stream.NativeStreamMessage.Builder.class);
    }

    public static final int VALUE_FIELD_NUMBER = 1;

    /** 值。 */
    @SuppressWarnings("serial")
    private volatile java.lang.Object value_ = "";
    /**
     * 读取值。
     * {@code ref instanceof java.lang.String} 成立时返回 {@code (java.lang.String) ref}。
     *
     * <code>string value = 1;</code>
     * @return The value.
     * @see org.apache.dubbo.xds.test.stream.NativeStreamMessageOrBuilder#getValue
     */
    @java.lang.Override
    public java.lang.String getValue() {
        java.lang.Object ref = value_;
        if (ref instanceof java.lang.String) {
            return (java.lang.String) ref;
        } else {
            com.google.protobuf.ByteString bs = (com.google.protobuf.ByteString) ref;
            java.lang.String s = bs.toStringUtf8();
            value_ = s;
            return s;
        }
    }
    /**
     * 读取值字节数据。相关处理委托给 {@code com.google.protobuf.ByteString.copyFromUtf8}。
     *
     * <code>string value = 1;</code>
     * @return The bytes for value.
     * @see org.apache.dubbo.xds.test.stream.NativeStreamMessageOrBuilder#getValueBytes
     */
    @java.lang.Override
    public com.google.protobuf.ByteString getValueBytes() {
        java.lang.Object ref = value_;
        if (ref instanceof java.lang.String) {
            com.google.protobuf.ByteString b = com.google.protobuf.ByteString.copyFromUtf8((java.lang.String) ref);
            value_ = b;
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
    @java.lang.Override
    public final boolean isInitialized() {
        byte isInitialized = memoizedIsInitialized;
        if (isInitialized == 1) return true;
        if (isInitialized == 0) return false;

        memoizedIsInitialized = 1;
        return true;
    }

    /**
     * 相关处理委托给 {@code com.google.protobuf.GeneratedMessage.writeString}。
     *
     * @param output 输出
     */
    @java.lang.Override
    public void writeTo(com.google.protobuf.CodedOutputStream output) throws java.io.IOException {
        if (!com.google.protobuf.GeneratedMessage.isStringEmpty(value_)) {
            com.google.protobuf.GeneratedMessage.writeString(output, 1, value_);
        }
        getUnknownFields().writeTo(output);
    }

    /**
     * {@code size != -1} 成立时返回 {@code size}。
     * 相关处理委托给 {@code com.google.protobuf.GeneratedMessage.isStringEmpty}。
     */
    @java.lang.Override
    public int getSerializedSize() {
        int size = memoizedSize;
        if (size != -1) return size;

        size = 0;
        if (!com.google.protobuf.GeneratedMessage.isStringEmpty(value_)) {
            size += com.google.protobuf.GeneratedMessage.computeStringSize(1, value_);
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
    @java.lang.Override
    public boolean equals(final java.lang.Object obj) {
        if (obj == this) {
            return true;
        }
        if (!(obj instanceof org.apache.dubbo.xds.test.stream.NativeStreamMessage)) {
            return super.equals(obj);
        }
        org.apache.dubbo.xds.test.stream.NativeStreamMessage other =
                (org.apache.dubbo.xds.test.stream.NativeStreamMessage) obj;

        if (!getValue().equals(other.getValue())) return false;
        if (!getUnknownFields().equals(other.getUnknownFields())) return false;
        return true;
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * {@code memoizedHashCode != 0} 成立时返回 {@code memoizedHashCode}。
     */
    @java.lang.Override
    public int hashCode() {
        if (memoizedHashCode != 0) {
            return memoizedHashCode;
        }
        int hash = 41;
        hash = (19 * hash) + getDescriptor().hashCode();
        hash = (37 * hash) + VALUE_FIELD_NUMBER;
        hash = (53 * hash) + getValue().hashCode();
        hash = (29 * hash) + getUnknownFields().hashCode();
        memoizedHashCode = hash;
        return hash;
    }

    /**
     * 结果取自 {@code PARSER.parseFrom(data)}。
     *
     * @param data 数据
     */
    public static org.apache.dubbo.xds.test.stream.NativeStreamMessage parseFrom(java.nio.ByteBuffer data)
            throws com.google.protobuf.InvalidProtocolBufferException {
        return PARSER.parseFrom(data);
    }

    /**
     * 结果取自 {@code PARSER.parseFrom(data, extensionRegistry)}。
     *
     * @param data 数据
     * @param extensionRegistry 扩展注册中心
     */
    public static org.apache.dubbo.xds.test.stream.NativeStreamMessage parseFrom(
            java.nio.ByteBuffer data, com.google.protobuf.ExtensionRegistryLite extensionRegistry)
            throws com.google.protobuf.InvalidProtocolBufferException {
        return PARSER.parseFrom(data, extensionRegistry);
    }

    /**
     * 结果取自 {@code PARSER.parseFrom(data)}。
     *
     * @param data 数据
     */
    public static org.apache.dubbo.xds.test.stream.NativeStreamMessage parseFrom(com.google.protobuf.ByteString data)
            throws com.google.protobuf.InvalidProtocolBufferException {
        return PARSER.parseFrom(data);
    }

    /**
     * 结果取自 {@code PARSER.parseFrom(data, extensionRegistry)}。
     *
     * @param data 数据
     * @param extensionRegistry 扩展注册中心
     */
    public static org.apache.dubbo.xds.test.stream.NativeStreamMessage parseFrom(
            com.google.protobuf.ByteString data, com.google.protobuf.ExtensionRegistryLite extensionRegistry)
            throws com.google.protobuf.InvalidProtocolBufferException {
        return PARSER.parseFrom(data, extensionRegistry);
    }

    /**
     * 结果取自 {@code PARSER.parseFrom(data)}。
     *
     * @param data 数据
     */
    public static org.apache.dubbo.xds.test.stream.NativeStreamMessage parseFrom(byte[] data)
            throws com.google.protobuf.InvalidProtocolBufferException {
        return PARSER.parseFrom(data);
    }

    /**
     * 结果取自 {@code PARSER.parseFrom(data, extensionRegistry)}。
     *
     * @param data 数据
     * @param extensionRegistry 扩展注册中心
     */
    public static org.apache.dubbo.xds.test.stream.NativeStreamMessage parseFrom(
            byte[] data, com.google.protobuf.ExtensionRegistryLite extensionRegistry)
            throws com.google.protobuf.InvalidProtocolBufferException {
        return PARSER.parseFrom(data, extensionRegistry);
    }

    /**
     * 结果取自 {@code com.google.protobuf.GeneratedMessage.parseWithIOException(PARSER, input)}。
     *
     * @param input 输入
     */
    public static org.apache.dubbo.xds.test.stream.NativeStreamMessage parseFrom(java.io.InputStream input)
            throws java.io.IOException {
        return com.google.protobuf.GeneratedMessage.parseWithIOException(PARSER, input);
    }

    /**
     * 相关处理委托给 {@code com.google.protobuf.GeneratedMessage.parseWithIOException}。
     *
     * @param input 输入
     * @param extensionRegistry 扩展注册中心
     */
    public static org.apache.dubbo.xds.test.stream.NativeStreamMessage parseFrom(
            java.io.InputStream input, com.google.protobuf.ExtensionRegistryLite extensionRegistry)
            throws java.io.IOException {
        return com.google.protobuf.GeneratedMessage.parseWithIOException(PARSER, input, extensionRegistry);
    }

    /**
     * 相关处理委托给 {@code com.google.protobuf.GeneratedMessage.parseDelimitedWithIOException}。
     *
     * @param input 输入
     */
    public static org.apache.dubbo.xds.test.stream.NativeStreamMessage parseDelimitedFrom(java.io.InputStream input)
            throws java.io.IOException {
        return com.google.protobuf.GeneratedMessage.parseDelimitedWithIOException(PARSER, input);
    }

    /**
     * 相关处理委托给 {@code com.google.protobuf.GeneratedMessage.parseDelimitedWithIOException}。
     *
     * @param input 输入
     * @param extensionRegistry 扩展注册中心
     */
    public static org.apache.dubbo.xds.test.stream.NativeStreamMessage parseDelimitedFrom(
            java.io.InputStream input, com.google.protobuf.ExtensionRegistryLite extensionRegistry)
            throws java.io.IOException {
        return com.google.protobuf.GeneratedMessage.parseDelimitedWithIOException(PARSER, input, extensionRegistry);
    }

    /**
     * 结果取自 {@code com.google.protobuf.GeneratedMessage.parseWithIOException(PARSER, input)}。
     *
     * @param input 输入
     */
    public static org.apache.dubbo.xds.test.stream.NativeStreamMessage parseFrom(
            com.google.protobuf.CodedInputStream input) throws java.io.IOException {
        return com.google.protobuf.GeneratedMessage.parseWithIOException(PARSER, input);
    }

    /**
     * 相关处理委托给 {@code com.google.protobuf.GeneratedMessage.parseWithIOException}。
     *
     * @param input 输入
     * @param extensionRegistry 扩展注册中心
     */
    public static org.apache.dubbo.xds.test.stream.NativeStreamMessage parseFrom(
            com.google.protobuf.CodedInputStream input, com.google.protobuf.ExtensionRegistryLite extensionRegistry)
            throws java.io.IOException {
        return com.google.protobuf.GeneratedMessage.parseWithIOException(PARSER, input, extensionRegistry);
    }

    /**
     * 结果取自 {@code newBuilder()}。
     */
    @java.lang.Override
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
    public static Builder newBuilder(org.apache.dubbo.xds.test.stream.NativeStreamMessage prototype) {
        return DEFAULT_INSTANCE.toBuilder().mergeFrom(prototype);
    }

    /**
     * 转换为构建器。
     */
    @java.lang.Override
    public Builder toBuilder() {
        return this == DEFAULT_INSTANCE ? new Builder() : new Builder().mergeFrom(this);
    }

    /**
     * 返回路径中使用 {@code builder} 作为结果。
     *
     * @param parent 父级
     */
    @java.lang.Override
    protected Builder newBuilderForType(com.google.protobuf.GeneratedMessage.BuilderParent parent) {
        Builder builder = new Builder(parent);
        return builder;
    }
    /**
     * xDS 配置与流量管理中的构建器。
     * 承接 {@code com.google.protobuf.GeneratedMessage.Builder} 的约定。
     *
     * Protobuf type {@code xds.native.testing.NativeStreamMessage}
     */
    public static final class Builder extends com.google.protobuf.GeneratedMessage.Builder<Builder>
            implements
            // @@protoc_insertion_point(builder_implements:xds.native.testing.NativeStreamMessage)
            org.apache.dubbo.xds.test.stream.NativeStreamMessageOrBuilder {
        /**
         * 读取描述符。
         *
         * @return 描述符
         */
        public static final com.google.protobuf.Descriptors.Descriptor getDescriptor() {
            return org.apache.dubbo.xds.test.stream.NativeStreamsOuterClass
                    .internal_static_xds_native_testing_NativeStreamMessage_descriptor;
        }

        @java.lang.Override
        protected com.google.protobuf.GeneratedMessage.FieldAccessorTable internalGetFieldAccessorTable() {
            return org.apache.dubbo.xds.test.stream.NativeStreamsOuterClass
                    .internal_static_xds_native_testing_NativeStreamMessage_fieldAccessorTable
                    .ensureFieldAccessorsInitialized(
                            org.apache.dubbo.xds.test.stream.NativeStreamMessage.class,
                            org.apache.dubbo.xds.test.stream.NativeStreamMessage.Builder.class);
        }

        // Construct using org.apache.dubbo.xds.test.stream.NativeStreamMessage.newBuilder()
        private Builder() {}

        /**
         * 将 {@code parent} 传给父类构造器。
         *
         * @param parent 父级
         */
        private Builder(com.google.protobuf.GeneratedMessage.BuilderParent parent) {
            super(parent);
        }

        /**
         * 执行期间清空 {@code super}。
         */
        @java.lang.Override
        public Builder clear() {
            super.clear();
            bitField0_ = 0;
            value_ = "";
            return this;
        }

        @java.lang.Override
        public com.google.protobuf.Descriptors.Descriptor getDescriptorForType() {
            return org.apache.dubbo.xds.test.stream.NativeStreamsOuterClass
                    .internal_static_xds_native_testing_NativeStreamMessage_descriptor;
        }

        /**
         * 结果取自 {@code org.apache.dubbo.xds.test.stream.NativeStreamMessage.getDefaultInstance()}。
         */
        @java.lang.Override
        public org.apache.dubbo.xds.test.stream.NativeStreamMessage getDefaultInstanceForType() {
            return org.apache.dubbo.xds.test.stream.NativeStreamMessage.getDefaultInstance();
        }

        /**
         * 内部调用 {@link #buildPartial}。
         */
        @java.lang.Override
        public org.apache.dubbo.xds.test.stream.NativeStreamMessage build() {
            org.apache.dubbo.xds.test.stream.NativeStreamMessage result = buildPartial();
            if (!result.isInitialized()) {
                throw newUninitializedMessageException(result);
            }
            return result;
        }

        /**
         * 内部调用 {@link #buildPartial0}。
         */
        @java.lang.Override
        public org.apache.dubbo.xds.test.stream.NativeStreamMessage buildPartial() {
            org.apache.dubbo.xds.test.stream.NativeStreamMessage result =
                    new org.apache.dubbo.xds.test.stream.NativeStreamMessage(this);
            if (bitField0_ != 0) {
                buildPartial0(result);
            }
            onBuilt();
            return result;
        }

        private void buildPartial0(org.apache.dubbo.xds.test.stream.NativeStreamMessage result) {
            int from_bitField0_ = bitField0_;
            if (((from_bitField0_ & 0x00000001) != 0)) {
                result.value_ = value_;
            }
        }

        /**
         * 相关处理委托给 {@code super.mergeFrom}。
         *
         * @param other 比较对象
         */
        @java.lang.Override
        public Builder mergeFrom(com.google.protobuf.Message other) {
            if (other instanceof org.apache.dubbo.xds.test.stream.NativeStreamMessage) {
                return mergeFrom((org.apache.dubbo.xds.test.stream.NativeStreamMessage) other);
            } else {
                super.mergeFrom(other);
                return this;
            }
        }

        /**
         * 相关处理委托给 {@code other.getValue}。
         *
         * @param other 比较对象
         */
        public Builder mergeFrom(org.apache.dubbo.xds.test.stream.NativeStreamMessage other) {
            if (other == org.apache.dubbo.xds.test.stream.NativeStreamMessage.getDefaultInstance()) return this;
            if (!other.getValue().isEmpty()) {
                value_ = other.value_;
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
        @java.lang.Override
        public final boolean isInitialized() {
            return true;
        }

        /**
         * 扩展注册中心为空时抛出 {@code java.lang.NullPointerException}。
         * 相关处理委托给 {@code input.readTag}。
         *
         * @param input 输入
         * @param extensionRegistry 扩展注册中心
         */
        @java.lang.Override
        public Builder mergeFrom(
                com.google.protobuf.CodedInputStream input, com.google.protobuf.ExtensionRegistryLite extensionRegistry)
                throws java.io.IOException {
            if (extensionRegistry == null) {
                throw new java.lang.NullPointerException();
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
                            value_ = input.readStringRequireUtf8();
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

        /** 值。由 {@link #clear} 更新的状态。 */
        private java.lang.Object value_ = "";
        /**
         * 读取值。相关处理委托给 {@code bs.toStringUtf8}。
         *
         * <code>string value = 1;</code>
         * @return The value.
         */
        public java.lang.String getValue() {
            java.lang.Object ref = value_;
            if (!(ref instanceof java.lang.String)) {
                com.google.protobuf.ByteString bs = (com.google.protobuf.ByteString) ref;
                java.lang.String s = bs.toStringUtf8();
                value_ = s;
                return s;
            } else {
                return (java.lang.String) ref;
            }
        }
        /**
         * 读取值字节数据。相关处理委托给 {@code com.google.protobuf.ByteString.copyFromUtf8}。
         *
         * <code>string value = 1;</code>
         * @return The bytes for value.
         */
        public com.google.protobuf.ByteString getValueBytes() {
            java.lang.Object ref = value_;
            if (ref instanceof String) {
                com.google.protobuf.ByteString b = com.google.protobuf.ByteString.copyFromUtf8((java.lang.String) ref);
                value_ = b;
                return b;
            } else {
                return (com.google.protobuf.ByteString) ref;
            }
        }
        /**
         * 设置值。值为空时抛出 {@code NullPointerException}。
         *
         * <code>string value = 1;</code>
         * @param value The value to set.
         * @return This builder for chaining.
         */
        public Builder setValue(java.lang.String value) {
            if (value == null) {
                throw new NullPointerException();
            }
            value_ = value;
            bitField0_ |= 0x00000001;
            onChanged();
            return this;
        }
        /**
         * 清除值。
         *
         * <code>string value = 1;</code>
         * @return This builder for chaining.
         */
        public Builder clearValue() {
            value_ = getDefaultInstance().getValue();
            bitField0_ = (bitField0_ & ~0x00000001);
            onChanged();
            return this;
        }
        /**
         * 设置值字节数据。值为空时抛出 {@code NullPointerException}。
         *
         * <code>string value = 1;</code>
         * @param value The bytes for value to set.
         * @return This builder for chaining.
         */
        public Builder setValueBytes(com.google.protobuf.ByteString value) {
            if (value == null) {
                throw new NullPointerException();
            }
            checkByteStringIsUtf8(value);
            value_ = value;
            bitField0_ |= 0x00000001;
            onChanged();
            return this;
        }

        // @@protoc_insertion_point(builder_scope:xds.native.testing.NativeStreamMessage)
    }

    // @@protoc_insertion_point(class_scope:xds.native.testing.NativeStreamMessage)
    private static final org.apache.dubbo.xds.test.stream.NativeStreamMessage DEFAULT_INSTANCE;

    static {
        DEFAULT_INSTANCE = new org.apache.dubbo.xds.test.stream.NativeStreamMessage();
    }

    /**
     * 读取默认实例。
     *
     * @return 默认实例
     */
    public static org.apache.dubbo.xds.test.stream.NativeStreamMessage getDefaultInstance() {
        return DEFAULT_INSTANCE;
    }

    private static final com.google.protobuf.Parser<NativeStreamMessage> PARSER =
            new com.google.protobuf.AbstractParser<NativeStreamMessage>() {
                @java.lang.Override
                public NativeStreamMessage parsePartialFrom(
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
    public static com.google.protobuf.Parser<NativeStreamMessage> parser() {
        return PARSER;
    }

    /**
     * 返回字段 {@code PARSER}。
     */
    @java.lang.Override
    public com.google.protobuf.Parser<NativeStreamMessage> getParserForType() {
        return PARSER;
    }

    /**
     * 读取默认实例。
     */
    @java.lang.Override
    public org.apache.dubbo.xds.test.stream.NativeStreamMessage getDefaultInstanceForType() {
        return DEFAULT_INSTANCE;
    }
}
