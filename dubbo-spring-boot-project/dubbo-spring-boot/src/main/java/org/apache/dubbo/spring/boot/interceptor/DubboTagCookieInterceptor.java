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
package org.apache.dubbo.spring.boot.interceptor;

import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.rpc.RpcContext;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Spring Boot 集成中的 {@code DubboTagCookieInterceptor}。
 * 承接 {@code HandlerInterceptor} 的约定。
 */
public class DubboTagCookieInterceptor implements HandlerInterceptor {

    /**
     * 内部调用 {@link #getSingleCookieValue}。
     *
     * @param request 请求
     * @param response 响应
     * @param handler 处理器
     * @return 条件是否成立
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String tag = getSingleCookieValue(request.getCookies(), CommonConstants.TAG_KEY);
        RpcContext.getClientAttachment().setAttachment(CommonConstants.TAG_KEY, tag);
        return true;
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code RpcContext.getClientAttachment().removeAttachment(CommonConstants.TAG_KEY)}。
     *
     * @param request 请求
     * @param response 响应
     * @param handler 处理器
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex)
            throws Exception {
        RpcContext.getClientAttachment().removeAttachment(CommonConstants.TAG_KEY);
    }

    /**
     * {@code cookies == null || cookies.length == 0} 成立时返回 {@code null}。
     * 相关处理委托给 {@code cookie.getValue}。
     *
     * @param name 名称
     */
    private static String getSingleCookieValue(Cookie[] cookies, String name) {
        if (cookies == null || cookies.length == 0) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
