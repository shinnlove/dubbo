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
package org.apache.dubbo.config.mock;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.Exporter;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Protocol;
import org.apache.dubbo.rpc.RpcException;

/**
 * 测试使用的 {@code MockProtocol2}，以 {@link org.apache.dubbo.rpc.Protocol} 作为协作契约。
 */
public class MockProtocol2 implements Protocol {
    /** 测试使用的委托对象。 */
    public static Protocol delegate;

    /**
     * 读取默认端口。结果取自 {@code delegate.getDefaultPort()}。
     *
     * @return 默认端口
     */
    @Override
    public int getDefaultPort() {
        return delegate.getDefaultPort();
    }

    /**
     * 结果取自 {@code delegate.export(invoker)}。
     *
     * @param invoker 调用器
     * @return 对应协议端点的导出句柄
     */
    @Override
    public <T> Exporter<T> export(Invoker<T> invoker) throws RpcException {
        return delegate.export(invoker);
    }

    /**
     * 结果取自 {@code delegate.refer(type, url)}。
     *
     * @param type 类型
     * @param url 本次操作使用的 URL
     * @return 供上层发起调用的 Invoker
     */
    @Override
    public <T> Invoker<T> refer(Class<T> type, URL url) throws RpcException {
        return delegate.refer(type, url);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code delegate.destroy()}。
     */
    @Override
    public void destroy() {
        delegate.destroy();
    }
}
