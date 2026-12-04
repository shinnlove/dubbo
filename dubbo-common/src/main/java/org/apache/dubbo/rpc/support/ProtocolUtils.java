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
package org.apache.dubbo.rpc.support;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.StringUtils;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.apache.dubbo.common.constants.CommonConstants.GENERIC_RAW_RETURN;
import static org.apache.dubbo.common.constants.CommonConstants.GENERIC_SERIALIZATION_BEAN;
import static org.apache.dubbo.common.constants.CommonConstants.GENERIC_SERIALIZATION_DEFAULT;
import static org.apache.dubbo.common.constants.CommonConstants.GENERIC_SERIALIZATION_GSON;
import static org.apache.dubbo.common.constants.CommonConstants.GENERIC_SERIALIZATION_NATIVE_JAVA;
import static org.apache.dubbo.common.constants.CommonConstants.GENERIC_SERIALIZATION_PROTOBUF;

/**
 * RPC 调用中的 {@code ProtocolUtils}。可从 {@code serviceKey} 查看具体处理。
 */
public class ProtocolUtils {

    /** 分组服务键缓存映射表的索引，映射类型为 {@code ConcurrentMap<String, GroupServiceKeyCache>}。 */
    private static final ConcurrentMap<String, GroupServiceKeyCache> groupServiceKeyCacheMap =
            new ConcurrentHashMap<>();

    private ProtocolUtils() {}

    /**
     * 结果取自 {@code serviceKey(url.getPort(), url.getPath(), url.getVersion(), url.getGroup())}。
     *
     * @param url 本次操作使用的 URL
     */
    public static String serviceKey(URL url) {
        return serviceKey(url.getPort(), url.getPath(), url.getVersion(), url.getGroup());
    }

    /**
     * 通过 {@code groupServiceKeyCacheMap} 保留先前已登记的值。
     *
     * @param port 端口
     * @param serviceName 服务名
     * @param serviceVersion 服务版本
     * @param serviceGroup 服务分组
     */
    public static String serviceKey(int port, String serviceName, String serviceVersion, String serviceGroup) {
        serviceGroup = serviceGroup == null ? "" : serviceGroup;
        GroupServiceKeyCache groupServiceKeyCache = groupServiceKeyCacheMap.get(serviceGroup);
        if (groupServiceKeyCache == null) {
            groupServiceKeyCacheMap.putIfAbsent(serviceGroup, new GroupServiceKeyCache(serviceGroup));
            groupServiceKeyCache = groupServiceKeyCacheMap.get(serviceGroup);
        }
        return groupServiceKeyCache.getServiceKey(serviceName, serviceVersion, port);
    }

    /**
     * 判断泛化调用标记条件是否成立。
     * 相关处理委托给 {@code GENERIC_SERIALIZATION_DEFAULT.equalsIgnoreCase}。
     *
     * @param generic 泛化调用标记
     * @return 条件是否成立
     */
    public static boolean isGeneric(String generic) {
        return StringUtils.isNotEmpty(generic)
                && (GENERIC_SERIALIZATION_DEFAULT.equalsIgnoreCase(generic) /* Normal generalization cal */
                        || GENERIC_SERIALIZATION_NATIVE_JAVA.equalsIgnoreCase(
                                generic) /* Streaming generalization call supporting jdk serialization */
                        || GENERIC_SERIALIZATION_BEAN.equalsIgnoreCase(generic)
                        || GENERIC_SERIALIZATION_PROTOBUF.equalsIgnoreCase(generic)
                        || GENERIC_SERIALIZATION_GSON.equalsIgnoreCase(generic)
                        || GENERIC_RAW_RETURN.equalsIgnoreCase(generic));
    }

    /**
     * 判断有效泛化调用标记值条件是否成立。
     * 判定条件为 {@code isGeneric(generic) || Boolean.FALSE.toString().equalsIgnoreCase(generic)}。
     *
     * @param generic 泛化调用标记
     * @return 条件是否成立
     */
    public static boolean isValidGenericValue(String generic) {
        return isGeneric(generic) || Boolean.FALSE.toString().equalsIgnoreCase(generic);
    }

    /**
     * 判断默认泛化调用标记序列化方式条件是否成立。
     * 判定条件为 {@code isGeneric(generic) && GENERIC_SERIALIZATION_DEFAULT.equalsIgnoreCase(generic)}。
     *
     * @param generic 泛化调用标记
     * @return 条件是否成立
     */
    public static boolean isDefaultGenericSerialization(String generic) {
        return isGeneric(generic) && GENERIC_SERIALIZATION_DEFAULT.equalsIgnoreCase(generic);
    }

    /**
     * 其中判断泛化调用标记条件是否成立的步骤交给 {@link #isGeneric}。
     *
     * @param generic 泛化调用标记
     * @return 条件是否成立
     */
    public static boolean isJavaGenericSerialization(String generic) {
        return isGeneric(generic) && GENERIC_SERIALIZATION_NATIVE_JAVA.equalsIgnoreCase(generic);
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code isGeneric(generic) && GENERIC_SERIALIZATION_GSON.equalsIgnoreCase(generic)}。
     *
     * @param generic 泛化调用标记
     * @return 条件是否成立
     */
    public static boolean isGsonGenericSerialization(String generic) {
        return isGeneric(generic) && GENERIC_SERIALIZATION_GSON.equalsIgnoreCase(generic);
    }

    /**
     * 判断Bean对象泛化调用标记序列化方式条件是否成立。
     * 判定条件为 {@code isGeneric(generic) && GENERIC_SERIALIZATION_BEAN.equals(generic)}。
     *
     * @param generic 泛化调用标记
     * @return 条件是否成立
     */
    public static boolean isBeanGenericSerialization(String generic) {
        return isGeneric(generic) && GENERIC_SERIALIZATION_BEAN.equals(generic);
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code isGeneric(generic) && GENERIC_SERIALIZATION_PROTOBUF.equals(generic)}。
     *
     * @param generic 泛化调用标记
     * @return 条件是否成立
     */
    public static boolean isProtobufGenericSerialization(String generic) {
        return isGeneric(generic) && GENERIC_SERIALIZATION_PROTOBUF.equals(generic);
    }

    /**
     * 检查当前状态。判定条件为 {@code GENERIC_RAW_RETURN.equals(generic)}。
     *
     * @param generic 泛化调用标记
     * @return 条件是否成立
     */
    public static boolean isGenericReturnRawResult(String generic) {
        return GENERIC_RAW_RETURN.equals(generic);
    }
}
