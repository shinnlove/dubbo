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
package org.apache.dubbo.rpc.protocol;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.common.utils.ConcurrentHashSet;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.remoting.transport.CodecSupport;
import org.apache.dubbo.remoting.utils.UrlUtils;

import java.io.IOException;
import java.util.Collection;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.apache.dubbo.common.BaseServiceMetadata.interfaceFromServiceKey;
import static org.apache.dubbo.common.BaseServiceMetadata.versionFromServiceKey;

/**
 * 保存RPC 协议适配所需的{@code serviceToSerializationId}、{@code globalPermittedSerializationIds}。
 */
public class PermittedSerializationKeeper {
    /** {@code serviceToSerializationId}的索引，映射类型为 {@code ConcurrentMap<String, Set<Byte>>}。 */
    private final ConcurrentMap<String, Set<Byte>> serviceToSerializationId = new ConcurrentHashMap<>();

    /** 由 {@link #registerService} 添加元素的集合字节。 */
    private final Set<Byte> globalPermittedSerializationIds = new ConcurrentHashSet<>();

    /**
     * 注册服务。内部调用 {@link #keyWithoutGroup}。
     *
     * @param url 本次操作使用的 URL
     */
    public void registerService(URL url) {
        Set<Byte> set = ConcurrentHashMapUtils.computeIfAbsent(
                serviceToSerializationId, keyWithoutGroup(url.getServiceKey()), k -> new ConcurrentHashSet<>());
        Collection<String> serializations = UrlUtils.allSerializations(url);
        for (String serialization : serializations) {
            Byte id = CodecSupport.getIDByName(serialization);
            if (id != null) {
                set.add(id);
                globalPermittedSerializationIds.add(id);
            }
        }
    }

    /**
     * 集合为空时抛出 {@code IOException}。相关处理委托给 {@code set.contains}。
     *
     * @param id 标识
     * @return 条件是否成立
     */
    public boolean checkSerializationPermitted(String serviceKeyWithoutGroup, Byte id) throws IOException {
        Set<Byte> set = serviceToSerializationId.get(serviceKeyWithoutGroup);
        if (set == null) {
            throw new IOException("Service " + serviceKeyWithoutGroup + " not found, invocation rejected.");
        }
        return set.contains(id);
    }

    /**
     * {@code StringUtils.isEmpty(version)} 成立时返回 {@code interfaceName}。
     *
     * @param serviceKey 服务键
     */
    private static String keyWithoutGroup(String serviceKey) {
        String interfaceName = interfaceFromServiceKey(serviceKey);
        String version = versionFromServiceKey(serviceKey);
        if (StringUtils.isEmpty(version)) {
            return interfaceName;
        }
        return interfaceName + CommonConstants.GROUP_CHAR_SEPARATOR + version;
    }
}
