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
package org.apache.dubbo.remoting.api;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.remoting.api.pu.ChannelOperator;
import org.apache.dubbo.remoting.api.ssl.ContextOperator;

/**
 * 远程通信中的 {@code AbstractWireProtocol}。
 * 承接 {@link org.apache.dubbo.remoting.api.WireProtocol} 的约定。
 */
public abstract class AbstractWireProtocol implements WireProtocol {

    /** 保存 {@link #detector} 返回的值。 */
    private final ProtocolDetector detector;

    /**
     * 构造时保存{@code detector}。
     */
    public AbstractWireProtocol(ProtocolDetector detector) {
        this.detector = detector;
    }

    /**
     * 返回字段 {@code detector}。
     *
     * @see org.apache.dubbo.remoting.api.WireProtocol#detector
     */
    @Override
    public ProtocolDetector detector() {
        return detector;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.remoting.api.WireProtocol#configClientPipeline
     */
    @Override
    public void configClientPipeline(URL url, ChannelOperator operator, ContextOperator contextOperator) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @see org.apache.dubbo.remoting.api.WireProtocol#close
     */
    @Override
    public void close() {}
}
