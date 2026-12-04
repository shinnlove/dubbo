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
package org.apache.dubbo.xds.test;

import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.xds.test.stream.DubboNativeStreamsTriple.NativeStreamsImplBase;
import org.apache.dubbo.xds.test.stream.NativeStreamMessage;

import java.nio.file.Path;

/**
 * xDS 配置与流量管理中的 {@code NativeStreamsProvider}。
 * 承接 {@link org.apache.dubbo.xds.test.stream.DubboNativeStreamsTriple.NativeStreamsImplBase} 的约定。
 * 主要处理入口为 {@code collect}。
 *
 * Optional IDL service with actual client-streaming and bidirectional RPC types.
 */
final class NativeStreamsProvider extends NativeStreamsImplBase {
    /** 在 {@link #collect} 中通过 {@code requests} 访问的 {@code NativeInFlightProbe}。 */
    private final NativeInFlightProbe held;

    /**
     * 使用{@code identity}、运行时 创建 {@code NativeStreamsProvider}。
     *
     * @param runtime 运行时
     */
    NativeStreamsProvider(String identity, Path runtime) {
        held = new NativeInFlightProbe(runtime, identity);
    }

    /**
     * 结果取自 {@code held.requests(observer, false)}。
     *
     * @see org.apache.dubbo.xds.test.stream.DubboNativeStreamsTriple.NativeStreamsImplBase#collect
     */
    @Override
    public StreamObserver<NativeStreamMessage> collect(StreamObserver<NativeStreamMessage> observer) {
        return held.requests(observer, false);
    }

    /**
     * 结果取自 {@code held.requests(observer, true)}。
     *
     * @see org.apache.dubbo.xds.test.stream.DubboNativeStreamsTriple.NativeStreamsImplBase#chat
     */
    @Override
    public StreamObserver<NativeStreamMessage> chat(StreamObserver<NativeStreamMessage> observer) {
        return held.requests(observer, true);
    }
}
