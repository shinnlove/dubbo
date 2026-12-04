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
package org.apache.dubbo.common.json.impl;

import org.apache.dubbo.common.extension.Activate;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.json.JsonMapper.Builder;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * 在 Dubbo SPI 配置中以 {@code jackson} 登记到 {@link org.apache.dubbo.common.json.JsonUtil}。
 */
@Activate(order = 400, onClass = "com.fasterxml.jackson.databind.json.JsonMapper")
public class JacksonImpl extends AbstractJsonUtilImpl {

    /** 映射器。保存 {@link #getMapper} 返回的值。 */
    private volatile JsonMapper mapper;

    /** 由 {@link #addModule} 添加元素的列表模块。 */
    private final List<Module> customModules = new ArrayList<>();

    /**
     * 读取名称。该实现固定返回 {@code "jackson"}。
     *
     * @see org.apache.dubbo.common.json.JsonUtil#getName
     */
    @Override
    public String getName() {
        return "jackson";
    }

    /**
     * 判断JSON条件是否成立。其中读取映射器的步骤交给 {@link #getMapper}。
     *
     * @param json JSON
     * @see org.apache.dubbo.common.json.JsonUtil#isJson
     */
    @Override
    public boolean isJson(String json) {
        try {
            JsonNode node = getMapper().readTree(json);
            return node.isObject() || node.isArray();
        } catch (JsonProcessingException e) {
            return false;
        }
    }

    /**
     * 其中读取映射器的步骤交给 {@link #getMapper}。
     *
     * @param json JSON
     * @param type 类型
     * @see org.apache.dubbo.common.json.JsonUtil#toJavaObject
     */
    @Override
    public <T> T toJavaObject(String json, Type type) {
        try {
            JsonMapper mapper = getMapper();
            return mapper.readValue(json, mapper.getTypeFactory().constructType(type));
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new IllegalArgumentException(e);
        }
    }

    /**
     * 其中读取映射器的步骤交给 {@link #getMapper}。
     *
     * @param json JSON
     * @param clazz Java类型
     * @see org.apache.dubbo.common.json.JsonUtil#toJavaList
     */
    @Override
    public <T> List<T> toJavaList(String json, Class<T> clazz) {
        try {
            JsonMapper mapper = getMapper();
            // Use ArrayList.class instead of List.class for JDK 21+ compatibility
            // JDK 21+ introduced SequencedCollection interface which causes type inference issues with List.class
            return mapper.readValue(json, mapper.getTypeFactory().constructCollectionType(ArrayList.class, clazz));
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new IllegalArgumentException(e);
        }
    }

    /**
     * 转换为JSON。其中读取映射器的步骤交给 {@link #getMapper}。
     *
     * @param obj 对象
     * @see org.apache.dubbo.common.json.JsonUtil#toJson
     */
    @Override
    public String toJson(Object obj) {
        try {
            return getMapper().writeValueAsString(obj);
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new IllegalArgumentException(e);
        }
    }

    /**
     * 其中读取映射器的步骤交给 {@link #getMapper}。
     *
     * @param obj 对象
     * @see org.apache.dubbo.common.json.JsonUtil#toPrettyJson
     */
    @Override
    public String toPrettyJson(Object obj) {
        try {
            return getMapper().writerWithDefaultPrettyPrinter().writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(e);
        }
    }

    /**
     * 转换对象。其中读取映射器的步骤交给 {@link #getMapper}。
     *
     * @param obj 对象
     * @param type 类型
     * @see org.apache.dubbo.common.json.JsonUtil#convertObject(Object,java.lang.reflect.Type)
     */
    @Override
    public Object convertObject(Object obj, Type type) {
        JsonMapper mapper = getMapper();
        return mapper.convertValue(obj, mapper.constructType(type));
    }

    /**
     * 转换对象。结果取自 {@code getMapper().convertValue(obj, clazz)}。
     *
     * @param obj 对象
     * @param clazz Java类型
     * @see org.apache.dubbo.common.json.JsonUtil#convertObject(Object,Class)
     */
    @Override
    public Object convertObject(Object obj, Class<?> clazz) {
        return getMapper().convertValue(obj, clazz);
    }

    /**
     * 读取映射器。其中创建构建器的步骤交给 {@link #createBuilder}。
     *
     * @return 映射器
     */
    protected JsonMapper getMapper() {
        JsonMapper mapper = this.mapper;
        if (mapper == null) {
            synchronized (this) {
                mapper = this.mapper;
                if (mapper == null) {
                    this.mapper = mapper = createBuilder().build();
                }
            }
        }
        return mapper;
    }

    /**
     * 创建构建器。相关处理委托给 {@code builder.addModule}。
     */
    protected Builder createBuilder() {
        Builder builder = JsonMapper.builder()
                .configure(MapperFeature.PROPAGATE_TRANSIENT_MARKER, true)
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .serializationInclusion(Include.NON_NULL)
                .addModule(new JavaTimeModule());

        for (Module module : customModules) {
            builder.addModule(module);
        }

        return builder;
    }

    /**
     * 添加模块。通过 {@code customModules} 追加条目。
     *
     * @param module 模块
     */
    public void addModule(Module module) {
        synchronized (this) {
            customModules.add(module);
            // Invalidate the mapper to rebuild it
            this.mapper = null;
        }
    }
}
