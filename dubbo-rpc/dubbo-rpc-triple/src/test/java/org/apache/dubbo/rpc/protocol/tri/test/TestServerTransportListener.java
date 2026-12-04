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
package org.apache.dubbo.rpc.protocol.tri.test;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.remoting.http12.h2.H2StreamChannel;
import org.apache.dubbo.remoting.http12.h2.Http2Header;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.protocol.tri.h12.http2.GenericHttp2ServerTransportListener;

import java.util.concurrent.Executor;

/**
 * 测试使用的 {@code TestServerTransportListener}，以 {@link org.apache.dubbo.rpc.protocol.tri.h12.http2.GenericHttp2ServerTransportListener} 作为协作契约。
 */
public class TestServerTransportListener extends GenericHttp2ServerTransportListener {

    /**
     * 将 {@code h2StreamChannel, url, frameworkModel} 传给父类构造器。
     *
     * @param url 本次操作使用的 URL
     * @param frameworkModel 框架作用域模型
     */
    public TestServerTransportListener(H2StreamChannel h2StreamChannel, URL url, FrameworkModel frameworkModel) {
        super(h2StreamChannel, url, frameworkModel);
    }

    /**
     * 初始化执行器。
     *
     * @param url 本次操作使用的 URL
     * @param metadata 元数据
     */
    @Override
    protected Executor initializeExecutor(URL url, Http2Header metadata) {
        return Runnable::run;
    }
}
