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
package org.apache.dubbo.rpc.protocol.dubbo;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.exchange.Request;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.executor.AbstractIsolationExecutorSupport;
import org.apache.dubbo.rpc.model.FrameworkServiceRepository;
import org.apache.dubbo.rpc.model.ProviderModel;
import org.apache.dubbo.rpc.model.ServiceModel;

/**
 * 经典 Dubbo 协议调用中的 {@code DubboIsolationExecutorSupport}。
 * 承接 {@link org.apache.dubbo.rpc.executor.AbstractIsolationExecutorSupport} 的约定。
 */
public class DubboIsolationExecutorSupport extends AbstractIsolationExecutorSupport {
    /** 记录 DubboIsolationExecutorSupport 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(DubboIsolationExecutorSupport.class);

    /** 框架服务仓库。 */
    private final FrameworkServiceRepository frameworkServiceRepository;

    /** Dubbo协议。 */
    private final DubboProtocol dubboProtocol;

    /**
     * 使用URL 创建 {@code DubboIsolationExecutorSupport}。
     *
     * @param url 本次操作使用的 URL
     */
    public DubboIsolationExecutorSupport(URL url) {
        super(url);
        frameworkServiceRepository = url.getOrDefaultFrameworkModel().getServiceRepository();
        dubboProtocol = DubboProtocol.getDubboProtocol(url.getOrDefaultFrameworkModel());
    }

    /**
     * 读取提供者模型。{@code !(data instanceof Request)} 成立时返回 {@code null}。
     *
     * @param data 数据
     * @see org.apache.dubbo.rpc.executor.AbstractIsolationExecutorSupport#getProviderModel
     */
    @Override
    protected ProviderModel getProviderModel(Object data) {
        if (!(data instanceof Request)) {
            return null;
        }

        Request request = (Request) data;
        if (!(request.getData() instanceof DecodeableRpcInvocation)) {
            return null;
        }

        try {
            ((DecodeableRpcInvocation) request.getData()).fillInvoker(dubboProtocol);
        } catch (RemotingException e) {
            // ignore here, and this exception will being rethrow in DubboProtocol
        }

        ServiceModel serviceModel = ((Invocation) request.getData()).getServiceModel();
        if (serviceModel instanceof ProviderModel) {
            return (ProviderModel) serviceModel;
        }

        String targetServiceUniqueName = ((Invocation) request.getData()).getTargetServiceUniqueName();
        if (StringUtils.isNotEmpty(targetServiceUniqueName)) {
            return frameworkServiceRepository.lookupExportedService(targetServiceUniqueName);
        }

        return null;
    }
}
