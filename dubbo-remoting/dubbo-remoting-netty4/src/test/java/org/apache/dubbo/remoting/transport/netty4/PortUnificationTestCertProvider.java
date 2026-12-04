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
package org.apache.dubbo.remoting.transport.netty4;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.common.ssl.AuthPolicy;
import org.apache.dubbo.common.ssl.Cert;
import org.apache.dubbo.common.ssl.CertProvider;
import org.apache.dubbo.common.ssl.ProviderCert;

/**
 * 测试使用的 {@code PortUnificationTestCertProvider}，以 {@link org.apache.dubbo.common.ssl.CertProvider} 作为协作契约。
 */
@Activate(order = -10000)
public class PortUnificationTestCertProvider implements CertProvider {

    /**
     * 判断支持工具条件是否成立。判定条件为 {@code address.getParameter("pu.test.cert", false)}。
     *
     * @param address 地址
     * @return 条件是否成立
     */
    @Override
    public boolean isSupport(URL address) {
        return address.getParameter("pu.test.cert", false);
    }

    /**
     * 新建并返回 {@code ProviderCert}。读取提供者连接配置。
     *
     * @param localAddress 本地地址
     * @return 提供者连接配置
     */
    @Override
    public ProviderCert getProviderConnectionConfig(URL localAddress) {
        return new ProviderCert(new byte[0], new byte[0], null, AuthPolicy.NONE);
    }

    /**
     * 读取消费者连接配置。该实现固定返回 {@code null}。
     *
     * @param remoteAddress 对端地址
     * @return 消费者连接配置
     */
    @Override
    public Cert getConsumerConnectionConfig(URL remoteAddress) {
        return null;
    }
}
