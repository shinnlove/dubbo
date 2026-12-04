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

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONValidator;
import com.alibaba.fastjson2.JSONWriter.Feature;
import com.alibaba.fastjson2.util.TypeUtils;

/**
 * 在 Dubbo SPI 配置中以 {@code fastjson2} 登记到 {@link org.apache.dubbo.common.json.JsonUtil}。
 */
@Activate(order = 100, onClass = "com.alibaba.fastjson2.JSON")
public class FastJson2Impl extends AbstractJsonUtilImpl {

    /**
     * 读取名称。该实现固定返回 {@code "fastjson2"}。
     *
     * @see org.apache.dubbo.common.json.JsonUtil#getName
     */
    @Override
    public String getName() {
        return "fastjson2";
    }

    /**
     * 判断JSON条件是否成立。判定条件为 {@code JSONValidator.from(json).validate()}。
     *
     * @param json JSON
     * @see org.apache.dubbo.common.json.JsonUtil#isJson
     */
    @Override
    public boolean isJson(String json) {
        return JSONValidator.from(json).validate();
    }

    /**
     * 结果取自 {@code JSON.parseObject(json, type)}。
     *
     * @param json JSON
     * @param type 类型
     * @see org.apache.dubbo.common.json.JsonUtil#toJavaObject
     */
    @Override
    public <T> T toJavaObject(String json, Type type) {
        return JSON.parseObject(json, type);
    }

    /**
     * 结果取自 {@code JSON.parseArray(json, clazz)}。
     *
     * @param json JSON
     * @param clazz Java类型
     * @see org.apache.dubbo.common.json.JsonUtil#toJavaList
     */
    @Override
    public <T> List<T> toJavaList(String json, Class<T> clazz) {
        return JSON.parseArray(json, clazz);
    }

    /**
     * 转换为JSON。结果取自 {@code JSON.toJSONString(obj, Feature.WriteEnumsUsingName)}。
     *
     * @param obj 对象
     * @see org.apache.dubbo.common.json.JsonUtil#toJson
     */
    @Override
    public String toJson(Object obj) {
        return JSON.toJSONString(obj, Feature.WriteEnumsUsingName);
    }

    /**
     * 结果取自 {@code JSON.toJSONString(obj, Feature.WriteEnumsUsingName, Feature.PrettyFormat)}。
     *
     * @param obj 对象
     * @see org.apache.dubbo.common.json.JsonUtil#toPrettyJson
     */
    @Override
    public String toPrettyJson(Object obj) {
        return JSON.toJSONString(obj, Feature.WriteEnumsUsingName, Feature.PrettyFormat);
    }

    /**
     * 转换对象。结果取自 {@code TypeUtils.cast(obj, type)}。
     *
     * @param obj 对象
     * @param type 类型
     * @see org.apache.dubbo.common.json.JsonUtil#convertObject(Object,java.lang.reflect.Type)
     */
    @Override
    public Object convertObject(Object obj, Type type) {
        return TypeUtils.cast(obj, type);
    }

    /**
     * 转换对象。结果取自 {@code TypeUtils.cast(obj, clazz)}。
     *
     * @param obj 对象
     * @param clazz Java类型
     * @see org.apache.dubbo.common.json.JsonUtil#convertObject(Object,Class)
     */
    @Override
    public Object convertObject(Object obj, Class<?> clazz) {
        return TypeUtils.cast(obj, clazz);
    }
}
