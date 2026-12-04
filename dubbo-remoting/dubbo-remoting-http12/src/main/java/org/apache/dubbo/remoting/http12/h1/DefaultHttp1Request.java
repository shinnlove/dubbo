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
package org.apache.dubbo.remoting.http12.h1;

import org.apache.dubbo.remoting.http12.HttpHeaders;
import org.apache.dubbo.remoting.http12.HttpInputMessage;
import org.apache.dubbo.remoting.http12.RequestMetadata;

import java.io.IOException;
import java.io.InputStream;

/**
 * HTTP 消息与传输中的 {@code DefaultHttp1Request}。
 * 承接 {@link org.apache.dubbo.remoting.http12.h1.Http1Request} 的约定。
 */
public final class DefaultHttp1Request implements Http1Request {

    /** HTTP元数据。 */
    private final RequestMetadata httpMetadata;

    /** HTTP输入消息。 */
    private final HttpInputMessage httpInputMessage;

    /**
     * 构造时保存HTTP元数据、HTTP输入消息。
     *
     * @param httpMetadata HTTP元数据
     * @param httpInputMessage HTTP输入消息
     */
    public DefaultHttp1Request(RequestMetadata httpMetadata, HttpInputMessage httpInputMessage) {
        this.httpMetadata = httpMetadata;
        this.httpInputMessage = httpInputMessage;
    }

    /**
     * 读取消息体。结果取自 {@code httpInputMessage.getBody()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpInputMessage#getBody
     */
    @Override
    public InputStream getBody() {
        return httpInputMessage.getBody();
    }

    /**
     * 结果取自 {@code httpMetadata.headers()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpMetadata#headers
     */
    @Override
    public HttpHeaders headers() {
        return httpMetadata.headers();
    }

    /**
     * 结果取自 {@code httpMetadata.method()}。
     *
     * @see org.apache.dubbo.remoting.http12.RequestMetadata#method
     */
    @Override
    public String method() {
        return httpMetadata.method();
    }

    /**
     * 结果取自 {@code httpMetadata.path()}。
     *
     * @see org.apache.dubbo.remoting.http12.RequestMetadata#path
     */
    @Override
    public String path() {
        return httpMetadata.path();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code httpInputMessage.close()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpInputMessage#close
     */
    @Override
    public void close() throws IOException {
        httpInputMessage.close();
    }

    /**
     * 转换为字符串。内部调用 {@link #method}。
     */
    @Override
    public String toString() {
        return "Http1Request{method='" + method() + '\'' + ", path='" + path() + '\'' + ", contentType='"
                + contentType() + "'}";
    }
}
