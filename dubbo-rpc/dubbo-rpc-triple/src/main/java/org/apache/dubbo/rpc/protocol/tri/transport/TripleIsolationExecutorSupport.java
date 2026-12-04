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
package org.apache.dubbo.rpc.protocol.tri.transport;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.remoting.http12.HttpHeaders;
import org.apache.dubbo.remoting.http12.RequestMetadata;
import org.apache.dubbo.rpc.executor.AbstractIsolationExecutorSupport;
import org.apache.dubbo.rpc.protocol.tri.RequestPath;
import org.apache.dubbo.rpc.protocol.tri.TripleHeaderEnum;
import org.apache.dubbo.rpc.protocol.tri.rest.RestConstants;

/**
 * Triple 协议调用中的 {@code TripleIsolationExecutorSupport}。
 * 承接 {@link org.apache.dubbo.rpc.executor.AbstractIsolationExecutorSupport} 的约定。
 */
public class TripleIsolationExecutorSupport extends AbstractIsolationExecutorSupport {

    /** 记录 TripleIsolationExecutorSupport 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(TripleIsolationExecutorSupport.class);

    /**
     * 将 {@code url} 传给父类构造器。
     *
     * @param url 本次操作使用的 URL
     */
    public TripleIsolationExecutorSupport(URL url) {
        super(url);
    }

    /**
     * 读取服务键。
     * {@code data instanceof URL} 成立时返回 {@code ((URL) data).getServiceKey()}。
     *
     * @param data 数据
     * @see org.apache.dubbo.rpc.executor.AbstractIsolationExecutorSupport#getServiceKey
     */
    @Override
    protected String getServiceKey(Object data) {
        if (data instanceof RequestMetadata) {
            RequestMetadata httpMetadata = (RequestMetadata) data;
            RequestPath path = RequestPath.parse(httpMetadata.path());
            if (path == null) {
                return null;
            }
            HttpHeaders headers = httpMetadata.headers();
            return URL.buildKey(
                    path.getServiceInterface(),
                    getHeader(headers, TripleHeaderEnum.SERVICE_GROUP, RestConstants.HEADER_SERVICE_GROUP),
                    getHeader(headers, TripleHeaderEnum.SERVICE_VERSION, RestConstants.HEADER_SERVICE_VERSION));
        }

        if (data instanceof URL) {
            return ((URL) data).getServiceKey();
        }

        return null;
    }

    /**
     * 读取首部。相关处理委托给 {@code headers.getFirst}。
     *
     * @param headers 首部集合
     * @param key 键
     * @return 首部
     */
    private static String getHeader(HttpHeaders headers, TripleHeaderEnum en, String key) {
        String value = headers.getFirst(en.getKey());
        if (value == null) {
            value = headers.getFirst(key);
        }
        return value;
    }
}
