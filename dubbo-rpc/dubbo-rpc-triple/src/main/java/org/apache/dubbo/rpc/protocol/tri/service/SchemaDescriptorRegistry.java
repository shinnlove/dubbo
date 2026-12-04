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
package org.apache.dubbo.rpc.protocol.tri.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.google.protobuf.Descriptors.Descriptor;
import com.google.protobuf.Descriptors.FieldDescriptor;
import com.google.protobuf.Descriptors.FileDescriptor;

/**
 * Triple 协议调用中的注册中心。
 */
public class SchemaDescriptorRegistry {

    private static final Map<String, FileDescriptor> DESCRIPTORS_BY_SYMBOL = new ConcurrentHashMap<>();

    private static final Map<String, Map<Integer, FileDescriptor>> EXTENSIONS = new ConcurrentHashMap<>();

    private static final Set<String> SERVICES = new HashSet<>();

    /**
     * 添加模式定义描述符。其中添加类型的步骤交给 {@link #addType}。
     *
     * @param serviceName 服务名
     */
    public static void addSchemaDescriptor(String serviceName, FileDescriptor fd) {
        SERVICES.add(serviceName);
        DESCRIPTORS_BY_SYMBOL.put(serviceName, fd);
        for (Descriptor messageType : fd.getMessageTypes()) {
            addType(messageType);
        }
        for (FieldDescriptor extension : fd.getExtensions()) {
            addExtension(extension, fd);
        }
    }

    /**
     * 添加类型。通过 {@code DESCRIPTORS_BY_SYMBOL} 记录键值映射。
     *
     * @param descriptor 描述符
     */
    private static void addType(Descriptor descriptor) {
        DESCRIPTORS_BY_SYMBOL.put(descriptor.getFullName(), descriptor.getFile());
        for (Descriptor nestedType : descriptor.getNestedTypes()) {
            addType(nestedType);
        }
    }

    /**
     * 添加扩展。通过 {@code EXTENSIONS} 记录键值映射。
     *
     * @param extension 扩展
     */
    private static void addExtension(FieldDescriptor extension, FileDescriptor fd) {
        String name = extension.getContainingType().getFullName();
        int number = extension.getNumber();
        if (!EXTENSIONS.containsKey(name)) {
            EXTENSIONS.put(name, new HashMap<>());
        }
        Map<Integer, FileDescriptor> fdMap = EXTENSIONS.get(name);
        fdMap.put(number, fd);
    }

    /**
     * 结果取自 {@code EXTENSIONS.getOrDefault(extension, Collections.emptyMap()).get(number)}。
     *
     * @param extension 扩展
     * @param number 数值
     */
    public static FileDescriptor getFileDescriptorByExtensionAndNumber(String extension, int number) {
        return EXTENSIONS.getOrDefault(extension, Collections.emptyMap()).get(number);
    }

    /**
     * {@code ret}为空时返回 {@code null}。相关处理委托给 {@code ret.keySet}。
     *
     * @param extension 扩展
     */
    public static Set<Integer> getExtensionNumbers(String extension) {
        Map<Integer, FileDescriptor> ret = EXTENSIONS.get(extension);
        if (ret == null) {
            return null;
        } else {
            return ret.keySet();
        }
    }

    /**
     * 读取模式定义描述符。结果取自 {@code DESCRIPTORS_BY_SYMBOL.get(serviceName)}。
     *
     * @param serviceName 服务名
     * @return 模式定义描述符
     */
    public static FileDescriptor getSchemaDescriptor(String serviceName) {
        return DESCRIPTORS_BY_SYMBOL.get(serviceName);
    }

    /**
     * 新建并返回 {@code ArrayList}。列出应用服务名集合。
     */
    public static List<String> listServiceNames() {
        return new ArrayList<>(SERVICES);
    }
}
