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
package org.apache.dubbo.xds.fixture;

/**
 * 测试使用的 {@code WireEchoOuterClass}，以 {@code com.google.protobuf.GeneratedFile} 作为协作契约。
 */
@com.google.protobuf.Generated
public final class WireEchoOuterClass extends com.google.protobuf.GeneratedFile {
    private WireEchoOuterClass() {}

    static {
        com.google.protobuf.RuntimeVersion.validateProtobufGencodeVersion(
                com.google.protobuf.RuntimeVersion.RuntimeDomain.PUBLIC,
                /* major= */ 4,
                /* minor= */ 33,
                /* patch= */ 4,
                /* suffix= */ "",
                "WireEchoOuterClass");
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param registry 注册中心
     */
    public static void registerAllExtensions(com.google.protobuf.ExtensionRegistryLite registry) {}

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code registerAllExtensions((com.google.protobuf.ExtensionRegistryLite) registry)}。
     *
     * @param registry 注册中心
     */
    public static void registerAllExtensions(com.google.protobuf.ExtensionRegistry registry) {
        registerAllExtensions((com.google.protobuf.ExtensionRegistryLite) registry);
    }

    static final com.google.protobuf.Descriptors.Descriptor internal_static_xds_testing_WireMessage_descriptor;
    static final com.google.protobuf.GeneratedMessage.FieldAccessorTable
            internal_static_xds_testing_WireMessage_fieldAccessorTable;

    /**
     * 读取描述符。
     *
     * @return 描述符
     */
    public static com.google.protobuf.Descriptors.FileDescriptor getDescriptor() {
        return descriptor;
    }

    /** 保存 {@link #getDescriptor} 返回的值。 */
    private static com.google.protobuf.Descriptors.FileDescriptor descriptor;

    static {
        java.lang.String[] descriptorData = {
            "\n\017wire_echo.proto\022\013xds.testing\"\034\n\013WireMe"
                    + "ssage\022\r\n\005value\030\001 \001(\t2\213\001\n\010WireEcho\022>\n\010Say"
                    + "Hello\022\030.xds.testing.WireMessage\032\030.xds.te"
                    + "sting.WireMessage\022?\n\007Collect\022\030.xds.testi"
                    + "ng.WireMessage\032\030.xds.testing.WireMessage"
                    + "(\001B \n\034org.apache.dubbo.xds.fixtureP\001b\006pr"
                    + "oto3"
        };
        descriptor = com.google.protobuf.Descriptors.FileDescriptor.internalBuildGeneratedFileFrom(
                descriptorData, new com.google.protobuf.Descriptors.FileDescriptor[] {});
        internal_static_xds_testing_WireMessage_descriptor = getDescriptor().getMessageType(0);
        internal_static_xds_testing_WireMessage_fieldAccessorTable =
                new com.google.protobuf.GeneratedMessage.FieldAccessorTable(
                        internal_static_xds_testing_WireMessage_descriptor, new java.lang.String[] {
                            "Value",
                        });
        descriptor.resolveAllFeaturesImmutable();
    }

    // @@protoc_insertion_point(outer_class_scope)
}
