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
package org.apache.dubbo.rpc.cluster.filter.support;

import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.rpc.Filter;
import org.apache.dubbo.rpc.model.ApplicationModel;

import static org.apache.dubbo.common.constants.CommonConstants.CALLBACK;

/**
 * 在 Dubbo SPI 配置中以 {@code callback-consumer-context} 登记到 {@link org.apache.dubbo.rpc.Filter}。
 * 所在模块负责过滤器链组装。
 *
 * CallbackConsumerContextFilter set current RpcContext with invoker,invocation, local host, remote host and port
 * for consumer callback invoker.It does it to make the requires info available to execution thread's RpcContext.
 * @see ConsumerContextFilter
 */
@Activate(group = CALLBACK, order = Integer.MIN_VALUE)
public class CallbackConsumerContextFilter extends ConsumerContextFilter implements Filter {

    /**
     * 将 {@code applicationModel} 传给父类构造器。
     *
     * @param applicationModel 应用作用域模型
     */
    public CallbackConsumerContextFilter(ApplicationModel applicationModel) {
        super(applicationModel);
    }
}
