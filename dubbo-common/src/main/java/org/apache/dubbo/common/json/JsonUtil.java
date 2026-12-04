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
package org.apache.dubbo.common.json;

import org.apache.dubbo.common.extension.ExtensionScope;
import org.apache.dubbo.common.extension.SPI;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

/**
 * Dubbo 公共组件的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 */
@SPI(scope = ExtensionScope.FRAMEWORK)
public interface JsonUtil {

    /**
     * 读取名称。
     *
     * @return 名称
     */
    String getName();

    /**
     * 判断支持工具条件是否成立。
     *
     * @return 条件是否成立
     */
    boolean isSupport();

    /**
     * 判断JSON条件是否成立。
     *
     * @param json JSON
     * @return 条件是否成立
     */
    boolean isJson(String json);

    /**
     * 实现 {@code toJavaObject} 时以JSON、类型为输入，返回 {@code T} 类型的结果。
     *
     * @param json JSON
     * @param type 类型
     */
    <T> T toJavaObject(String json, Type type);

    /**
     * 实现 {@code toJavaList} 时以JSON、Java类型为输入，返回 {@code List<T>} 类型的结果。
     *
     * @param json JSON
     * @param clazz Java类型
     */
    <T> List<T> toJavaList(String json, Class<T> clazz);

    /**
     * 转换为JSON。
     *
     * @param obj 对象
     */
    String toJson(Object obj);

    /**
     * 实现 {@code toPrettyJson} 时以对象为输入，返回 {@code String} 类型的结果。
     *
     * @param obj 对象
     */
    String toPrettyJson(Object obj);

    /**
     * 读取列表。
     *
     * @param obj 对象
     * @param key 键
     * @return 列表
     */
    List<?> getList(Map<String, ?> obj, String key);

    /**
     * 实现 {@code getListOfObjects} 时以对象、键为输入，返回 {@code List<Map<String, ?>>} 类型的结果。
     *
     * @param obj 对象
     * @param key 键
     */
    List<Map<String, ?>> getListOfObjects(Map<String, ?> obj, String key);

    /**
     * 实现 {@code getListOfStrings} 时以对象、键为输入，返回 {@code List<String>} 类型的结果。
     *
     * @param obj 对象
     * @param key 键
     */
    List<String> getListOfStrings(Map<String, ?> obj, String key);

    /**
     * 读取对象。
     *
     * @param obj 对象
     * @param key 键
     * @return Spring 暴露给使用方的对象
     */
    Map<String, ?> getObject(Map<String, ?> obj, String key);

    /**
     * 转换对象。
     *
     * @param obj 对象
     * @param type 类型
     */
    Object convertObject(Object obj, Type type);

    /**
     * 转换对象。
     *
     * @param obj 对象
     * @param clazz Java类型
     */
    Object convertObject(Object obj, Class<?> clazz);

    /**
     * 实现 {@code getNumberAsDouble} 时以对象、键为输入，返回 {@code Double} 类型的结果。
     *
     * @param obj 对象
     * @param key 键
     */
    Double getNumberAsDouble(Map<String, ?> obj, String key);

    /**
     * 实现 {@code getNumberAsInteger} 时以对象、键为输入，返回 {@code Integer} 类型的结果。
     *
     * @param obj 对象
     * @param key 键
     */
    Integer getNumberAsInteger(Map<String, ?> obj, String key);

    /**
     * 实现 {@code getNumberAsLong} 时以对象、键为输入，返回 {@code Long} 类型的结果。
     *
     * @param obj 对象
     * @param key 键
     */
    Long getNumberAsLong(Map<String, ?> obj, String key);

    /**
     * 读取字符串。
     *
     * @param obj 对象
     * @param key 键
     * @return 字符串
     */
    String getString(Map<String, ?> obj, String key);

    /**
     * 检查对象列表。
     *
     * @param rawList 原始内容列表
     */
    List<Map<String, ?>> checkObjectList(List<?> rawList);

    /**
     * 检查字符串列表。
     *
     * @param rawList 原始内容列表
     */
    List<String> checkStringList(List<?> rawList);
}
