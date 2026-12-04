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

import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.remoting.http12.HttpCookie;
import org.apache.dubbo.remoting.http12.HttpRequest.FileUpload;

import javax.servlet.http.Part;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Triple 协议调用中的 {@code Helper}。可从 {@code convertCookies} 查看具体处理。
 */
final class Helper {

    private Helper() {}

    /**
     * 内部调用 {@code convert}。
     */
    static javax.servlet.http.Cookie[] convertCookies(Collection<HttpCookie> hCookies) {
        javax.servlet.http.Cookie[] cookies = new javax.servlet.http.Cookie[hCookies.size()];
        int i = 0;
        for (HttpCookie cookie : hCookies) {
            cookies[i++] = convert(cookie);
        }
        return cookies;
    }

    /**
     * 相关处理委托给 {@code cookie.setDomain}。
     */
    static javax.servlet.http.Cookie convert(HttpCookie hCookie) {
        javax.servlet.http.Cookie cookie = new javax.servlet.http.Cookie(hCookie.name(), hCookie.value());
        if (hCookie.domain() != null) {
            cookie.setDomain(hCookie.domain());
        }
        cookie.setMaxAge((int) hCookie.maxAge());
        cookie.setHttpOnly(hCookie.httpOnly());
        cookie.setPath(hCookie.path());
        cookie.setSecure(hCookie.secure());
        return cookie;
    }

    /**
     * 相关处理委托给 {@code cookie.setDomain}。
     */
    static HttpCookie convert(javax.servlet.http.Cookie sCookie) {
        HttpCookie cookie = new HttpCookie(sCookie.getName(), sCookie.getValue());
        cookie.setDomain(sCookie.getDomain());
        cookie.setMaxAge(sCookie.getMaxAge());
        cookie.setHttpOnly(sCookie.isHttpOnly());
        cookie.setPath(sCookie.getPath());
        cookie.setSecure(sCookie.getSecure());
        return cookie;
    }

    /**
     * 新建并返回 {@code FileUploadPart}。
     */
    public static FileUploadPart convert(FileUpload part) {
        return new FileUploadPart(part);
    }

    /**
     * {@code CollectionUtils.isEmpty(parts)} 成立时返回 {@code Collections.emptyList()}。
     * 内部调用 {@code convert}。
     */
    public static Collection<Part> convertParts(Collection<FileUpload> parts) {
        if (CollectionUtils.isEmpty(parts)) {
            return Collections.emptyList();
        }
        List<Part> result = new ArrayList<>(parts.size());
        for (FileUpload part : parts) {
            result.add(convert(part));
        }
        return result;
    }
}
