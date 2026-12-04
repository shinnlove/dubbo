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
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

/**
 * 在 Dubbo SPI 配置中以 {@code gson} 登记到 {@link org.apache.dubbo.common.json.JsonUtil}。
 */
@Activate(order = 300, onClass = "com.google.gson.Gson")
public class GsonImpl extends AbstractJsonUtilImpl {

    /** 保存 {@link #getGson} 返回的值。 */
    private volatile Gson gson;

    /**
     * 读取名称。该实现固定返回 {@code "gson"}。
     *
     * @see org.apache.dubbo.common.json.JsonUtil#getName
     */
    @Override
    public String getName() {
        return "gson";
    }

    /**
     * 判断JSON条件是否成立。相关处理委托给 {@code JsonParser.parseString}。
     *
     * @param json JSON
     * @see org.apache.dubbo.common.json.JsonUtil#isJson
     */
    @Override
    public boolean isJson(String json) {
        try {
            JsonElement jsonElement = JsonParser.parseString(json);
            return jsonElement.isJsonObject() || jsonElement.isJsonArray();
        } catch (JsonSyntaxException e) {
            return false;
        }
    }

    /**
     * 结果取自 {@code getGson().fromJson(json, type)}。
     *
     * @param json JSON
     * @param type 类型
     * @see org.apache.dubbo.common.json.JsonUtil#toJavaObject
     */
    @Override
    public <T> T toJavaObject(String json, Type type) {
        return getGson().fromJson(json, type);
    }

    /**
     * 内部调用 {@link #getGson}。
     *
     * @param json JSON
     * @param clazz Java类型
     * @see org.apache.dubbo.common.json.JsonUtil#toJavaList
     */
    @Override
    public <T> List<T> toJavaList(String json, Class<T> clazz) {
        Type type = TypeToken.getParameterized(List.class, clazz).getType();
        return getGson().fromJson(json, type);
    }

    /**
     * 转换为JSON。结果取自 {@code getGson().toJson(obj)}。
     *
     * @param obj 对象
     * @see org.apache.dubbo.common.json.JsonUtil#toJson
     */
    @Override
    public String toJson(Object obj) {
        return getGson().toJson(obj);
    }

    /**
     * 结果取自 {@code createBuilder().setPrettyPrinting().create().toJson(obj)}。
     *
     * @param obj 对象
     * @see org.apache.dubbo.common.json.JsonUtil#toPrettyJson
     */
    @Override
    public String toPrettyJson(Object obj) {
        return createBuilder().setPrettyPrinting().create().toJson(obj);
    }

    /**
     * 转换对象。内部调用 {@link #getGson}。
     *
     * @param obj 对象
     * @param type 类型
     * @see org.apache.dubbo.common.json.JsonUtil#convertObject(Object,java.lang.reflect.Type)
     */
    @Override
    public Object convertObject(Object obj, Type type) {
        Gson gson = getGson();
        return gson.fromJson(gson.toJsonTree(obj), type);
    }

    /**
     * 转换对象。内部调用 {@link #getGson}。
     *
     * @param obj 对象
     * @param clazz Java类型
     * @see org.apache.dubbo.common.json.JsonUtil#convertObject(Object,Class)
     */
    @Override
    public Object convertObject(Object obj, Class<?> clazz) {
        Gson gson = getGson();
        return gson.fromJson(gson.toJsonTree(obj), clazz);
    }

    /**
     * 其中创建构建器的步骤交给 {@link #createBuilder}。
     */
    protected Gson getGson() {
        Gson gson = this.gson;
        if (gson == null) {
            synchronized (this) {
                gson = this.gson;
                if (gson == null) {
                    this.gson = gson = createBuilder().create();
                }
            }
        }
        return gson;
    }

    /**
     * 新建并返回 {@code GsonBuilder}。
     */
    protected GsonBuilder createBuilder() {
        return new GsonBuilder();
    }
}
