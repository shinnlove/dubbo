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
package org.apache.dubbo.rpc.protocol.tri.rest.support.servlet;

import org.apache.dubbo.rpc.protocol.tri.rest.filter.RestExtension;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * Triple 协议调用的接口。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.filter.RestExtension} 的约定。
 */
public interface HttpSessionFactory extends RestExtension {

    /**
     * 实现 {@code getSession} 时以请求、{@code create}为输入，返回 {@code HttpSession} 类型的结果。
     *
     * @param request 请求
     */
    HttpSession getSession(HttpServletRequest request, boolean create);
}
