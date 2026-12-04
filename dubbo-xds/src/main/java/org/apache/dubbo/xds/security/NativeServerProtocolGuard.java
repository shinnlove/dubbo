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
package org.apache.dubbo.xds.security;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.remoting.api.ProtocolDetector;
import org.apache.dubbo.remoting.api.ServerProtocolGuard;
import org.apache.dubbo.remoting.http12.HttpVersion;
import org.apache.dubbo.rpc.protocol.tri.h12.TripleProtocolDetector;

/**
 * 在 Dubbo SPI 配置中以 {@code xds-security} 登记到 {@link org.apache.dubbo.remoting.api.ServerProtocolGuard}。
 * 所在模块负责xDS 配置与流量管理。
 *
 * Managed Triple ports admit only the HTTP/2 path on which xDS request policies are enforced.
 */
@Activate(order = -10000)
public final class NativeServerProtocolGuard implements ServerProtocolGuard {
    /**
     * 相关处理委托给 {@code url.getParameter}。
     *
     * @param url 本次操作使用的 URL
     * @param result 结果
     * @see org.apache.dubbo.remoting.api.ServerProtocolGuard#check
     */
    @Override
    public void check(URL url, ProtocolDetector.Result result) {
        int port = url.getParameter("bind.port", url.getPort());
        if (XdsServerBindings.isManaged(port)
                && !HttpVersion.HTTP2.getVersion().equals(result.getAttribute(TripleProtocolDetector.HTTP_VERSION))) {
            throw new IllegalStateException("Native xDS managed Triple ports require HTTP/2");
        }
    }
}
