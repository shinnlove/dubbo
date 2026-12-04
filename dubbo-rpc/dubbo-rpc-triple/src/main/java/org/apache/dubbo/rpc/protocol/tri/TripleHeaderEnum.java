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
package org.apache.dubbo.rpc.protocol.tri;

import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.remoting.http12.HttpHeaderNames;
import org.apache.dubbo.rpc.protocol.tri.rest.RestConstants;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import io.netty.handler.codec.http2.Http2Headers.PseudoHeaderName;
import io.netty.util.AsciiString;

/**
 * Triple 协议调用使用的枚举。
 * 可选值包括 {@code HTTP_STATUS_KEY}、{@code STATUS_KEY}、{@code MESSAGE_KEY}、{@code STATUS_DETAIL_KEY}。
 */
public enum TripleHeaderEnum {
    HTTP_STATUS_KEY("http-status"),
    STATUS_KEY("grpc-status"),
    MESSAGE_KEY("grpc-message"),
    STATUS_DETAIL_KEY("grpc-status-details-bin"),
    TIMEOUT("grpc-timeout"),
    GRPC_ENCODING("grpc-encoding"),
    GRPC_ACCEPT_ENCODING("grpc-accept-encoding"),
    CONSUMER_APP_NAME_KEY("tri-consumer-appname"),
    SERVICE_VERSION("tri-service-version"),
    SERVICE_GROUP("tri-service-group"),
    /** 服务超时时间的取值为 {@code ("tri-service-timeout")}。 */
    SERVICE_TIMEOUT("tri-service-timeout"),
    TRI_HEADER_CONVERT("tri-header-convert"),
    TRI_EXCEPTION_CODE("tri-exception-code");

    /** 枚举映射表的索引，映射类型为 {@code Map<String, TripleHeaderEnum>}。 */
    static final Map<String, TripleHeaderEnum> enumMap = new HashMap<>();

    /** 在 {@link #containsExcludeAttachments} 中通过 {@code contains} 访问的 {@code Set}。 */
    static final Set<String> excludeAttachmentsSet = new HashSet<>();

    static {
        for (TripleHeaderEnum item : values()) {
            enumMap.put(item.getName(), item);
        }

        for (PseudoHeaderName value : PseudoHeaderName.values()) {
            excludeAttachmentsSet.add(value.value().toString());
        }

        String[] internalHttpHeaders = new String[] {
            CommonConstants.GROUP_KEY,
            CommonConstants.INTERFACE_KEY,
            CommonConstants.PATH_KEY,
            CommonConstants.REMOTE_APPLICATION_KEY,
            CommonConstants.APPLICATION_KEY,
            TripleConstants.SERIALIZATION_KEY,
            RestConstants.HEADER_SERVICE_VERSION,
            RestConstants.HEADER_SERVICE_GROUP
        };
        Collections.addAll(excludeAttachmentsSet, internalHttpHeaders);
    }

    /** 名称。保存 {@link #getName} 返回的值。 */
    private final String name;

    /** 键。保存 {@link #getKey} 返回的值。 */
    private final CharSequence key;

    /**
     * 构造时保存名称。
     *
     * @param name 名称
     */
    TripleHeaderEnum(String name) {
        this.name = name;
        this.key = AsciiString.cached(name);
    }

    /**
     * 相关处理委托给 {@code excludeAttachmentsSet.contains}。
     *
     * @param key 键
     * @return 条件是否成立
     */
    public static boolean containsExcludeAttachments(String key) {
        return excludeAttachmentsSet.contains(key)
                || enumMap.containsKey(key)
                || HttpHeaderNames.CONTENT_LENGTH.getName().equalsIgnoreCase(key);
    }

    /**
     * 读取名称。
     *
     * @return 名称
     */
    public String getName() {
        return name;
    }

    /**
     * 读取键。
     *
     * @return 键
     */
    public CharSequence getKey() {
        return key;
    }
}
