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

import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.rpc.model.DubboStub;

/**
 * xDS 配置与流量管理的接口。实现者通过 {@code collect} 参与处理。
 */
public interface NativeStreams extends DubboStub {

    /** 字符串常量，取值为 {@code "org.apache.dubbo.xds.test.stream.NativeStreams"}。 */
    String JAVA_SERVICE_NAME = "org.apache.dubbo.xds.test.stream.NativeStreams";

    /** 字符串常量，取值为 {@code "xds.native.testing.NativeStreams"}。 */
    String SERVICE_NAME = "xds.native.testing.NativeStreams";

    /**
     * 实现 {@code chat} 时以{@code responseObserver}为输入，返回 {@code StreamObserver<NativeStreamMessage>} 类型的结果。
     */
    StreamObserver<NativeStreamMessage> chat(StreamObserver<NativeStreamMessage> responseObserver);

    /**
     * 实现 {@code collect} 时以{@code responseObserver}为输入，返回 {@code StreamObserver<NativeStreamMessage>} 类型的结果。
     */
    StreamObserver<NativeStreamMessage> collect(StreamObserver<NativeStreamMessage> responseObserver);
}
