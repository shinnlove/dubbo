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
package org.apache.dubbo.remoting.http12;

import org.apache.dubbo.common.config.Configuration;
import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.common.json.JsonUtil;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.rpc.Constants;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 保存HTTP 消息与传输所需的JSON工具。相关操作从 {@code convertObject} 进入。
 */
public final class HttpJsonUtils {

    /** JSON工具。 */
    private final JsonUtil jsonUtil;

    /**
     * 使用框架作用域模型 创建 {@code HttpJsonUtils}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public HttpJsonUtils(FrameworkModel frameworkModel) {
        Configuration configuration = ConfigurationUtils.getGlobalConfiguration(frameworkModel.defaultApplication());
        JsonUtil jsonUtil;
        String name = configuration.getString(Constants.H2_SETTINGS_JSON_FRAMEWORK_NAME, null);
        if (name == null) {
            jsonUtil = CollectionUtils.first(frameworkModel.getActivateExtensions(JsonUtil.class));
        } else {
            try {
                jsonUtil = frameworkModel.getExtension(JsonUtil.class, name);
            } catch (Exception e) {
                throw new IllegalStateException("Failed to load json framework: " + name, e);
            }
        }

        this.jsonUtil = Objects.requireNonNull(jsonUtil, "Dubbo unable to find out any json framework");
    }

    /**
     * 结果取自 {@code jsonUtil.toJavaObject(json, type)}。
     *
     * @param json JSON
     * @param type 类型
     */
    public <T> T toJavaObject(String json, Type type) {
        return jsonUtil.toJavaObject(json, type);
    }

    /**
     * 结果取自 {@code jsonUtil.toJavaList(json, clazz)}。
     *
     * @param json JSON
     * @param clazz Java类型
     */
    public <T> List<T> toJavaList(String json, Class<T> clazz) {
        return jsonUtil.toJavaList(json, clazz);
    }

    /**
     * 转换为JSON。结果取自 {@code jsonUtil.toJson(obj)}。
     *
     * @param obj 对象
     */
    public String toJson(Object obj) {
        return jsonUtil.toJson(obj);
    }

    /**
     * 结果取自 {@code jsonUtil.toPrettyJson(obj)}。
     *
     * @param obj 对象
     */
    public String toPrettyJson(Object obj) {
        return jsonUtil.toPrettyJson(obj);
    }

    /**
     * 转换对象。结果取自 {@code jsonUtil.convertObject(obj, targetType)}。
     *
     * @param obj 对象
     * @param targetType 目标类型
     */
    public Object convertObject(Object obj, Type targetType) {
        return jsonUtil.convertObject(obj, targetType);
    }

    /**
     * 转换对象。结果取自 {@code jsonUtil.convertObject(obj, targetType)}。
     *
     * @param obj 对象
     * @param targetType 目标类型
     */
    public Object convertObject(Object obj, Class<?> targetType) {
        return jsonUtil.convertObject(obj, targetType);
    }

    /**
     * 读取字符串。结果取自 {@code jsonUtil.getString(obj, key)}。
     *
     * @param obj 对象
     * @param key 键
     * @return 字符串
     */
    public String getString(Map<String, ?> obj, String key) {
        return jsonUtil.getString(obj, key);
    }
}
