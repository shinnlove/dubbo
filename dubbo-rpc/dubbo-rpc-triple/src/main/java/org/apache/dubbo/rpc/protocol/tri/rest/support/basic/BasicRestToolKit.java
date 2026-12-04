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
package org.apache.dubbo.rpc.protocol.tri.rest.support.basic;

import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.protocol.tri.rest.RestConstants;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.util.AbstractRestToolKit;

/**
 * Triple 协议调用中的 {@code BasicRestToolKit}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.util.AbstractRestToolKit} 的约定。
 */
final class BasicRestToolKit extends AbstractRestToolKit {

    /** 在 {@link #bind} 中通过 {@code bind} 访问的 {@code BeanArgumentBinder}。 */
    private final BeanArgumentBinder binder;

    /**
     * 使用框架作用域模型 创建 {@code BasicRestToolKit}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public BasicRestToolKit(FrameworkModel frameworkModel) {
        super(frameworkModel);
        binder = new BeanArgumentBinder(argumentResolver);
    }

    /**
     * 返回路径中使用 {@code RestConstants.DIALECT_BASIC} 作为结果。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit#getDialect
     */
    @Override
    public int getDialect() {
        return RestConstants.DIALECT_BASIC;
    }

    /**
     * 结果取自 {@code binder.bind(parameter, request, response)}。
     *
     * @param parameter 参数
     * @param request 请求
     * @param response 响应
     * @see org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit#bind
     */
    @Override
    public Object bind(ParameterMeta parameter, HttpRequest request, HttpResponse response) {
        return binder.bind(parameter, request, response);
    }
}
