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
package org.apache.dubbo.common.utils;

import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.common.json.JsonUtil;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.TreeMap;

import static org.apache.dubbo.common.constants.CommonConstants.DubboProperty.DUBBO_PREFER_JSON_FRAMEWORK_NAME;

/**
 * 框架公共工具中的 {@code JsonUtils}。可从 {@code createJsonUtil} 查看具体处理。
 */
public class JsonUtils {

    /** JSON工具。由 {@link #setJson} 更新，{@link #getJson} 读取。 */
    private static volatile JsonUtil jsonUtil;

    /**
     * 读取JSON。其中创建JSON工具的步骤交给 {@link #createJsonUtil}。
     *
     * @return JSON
     */
    public static JsonUtil getJson() {
        if (jsonUtil == null) {
            synchronized (JsonUtils.class) {
                if (jsonUtil == null) {
                    jsonUtil = createJsonUtil();
                }
            }
        }
        return jsonUtil;
    }

    /**
     * 创建JSON工具。JSON工具有值时返回 {@code jsonUtil}。
     */
    private static JsonUtil createJsonUtil() {
        Map<String, JsonUtil> extensions = new HashMap<>();
        String preferName = SystemPropertyConfigUtils.getSystemProperty(DUBBO_PREFER_JSON_FRAMEWORK_NAME);

        ClassLoader classLoader = JsonUtil.class.getClassLoader();
        JsonUtil jsonUtil = loadExtensions(preferName, classLoader, extensions);
        if (jsonUtil != null) {
            return jsonUtil;
        }

        ClassLoader tccl = Thread.currentThread().getContextClassLoader();
        if (tccl != null && tccl != classLoader) {
            jsonUtil = loadExtensions(preferName, classLoader, extensions);
            if (jsonUtil != null) {
                return jsonUtil;
            }
        }

        TreeMap<Integer, JsonUtil> sortedExtensions = new TreeMap<>();
        for (JsonUtil extension : extensions.values()) {
            Activate activate = extension.getClass().getAnnotation(Activate.class);
            sortedExtensions.put(activate == null ? 0 : activate.order(), extension);
        }

        if (sortedExtensions.isEmpty()) {
            throw new IllegalStateException("Dubbo unable to find out any json framework (e.g. fastjson2, "
                    + "fastjson, gson, jackson) from jvm env. Please import at least one json framework.");
        }

        return sortedExtensions.firstEntry().getValue();
    }

    /**
     * 加载扩展集合。通过 {@code extensions} 记录键值映射。
     *
     * @param name 名称
     * @param classLoader 类加载器
     * @param extensions 扩展集合
     */
    private static JsonUtil loadExtensions(String name, ClassLoader classLoader, Map<String, JsonUtil> extensions) {
        ServiceLoader<JsonUtil> loader = ServiceLoader.load(JsonUtil.class, classLoader);
        Iterator<JsonUtil> it = loader.iterator();
        // In JDK 21+, ServiceLoader.hasNext() may throw NoClassDefFoundError
        // when checking class dependencies, so we need to catch it here
        while (true) {
            try {
                if (!it.hasNext()) {
                    break;
                }
                JsonUtil extension = it.next();
                if (extension.isSupport()) {
                    if (name != null && name.equals(extension.getName())) {
                        return extension;
                    }
                    extensions.put(extension.getName(), extension);
                }
            } catch (Throwable ignored) {
                // Ignore loading failures (e.g., NoClassDefFoundError in JDK 25)
                // and continue with the next extension
            }
        }
        return null;
    }

    /**
     * 将 {@code json} 保存到字段 {@code jsonUtil}。
     *
     * @deprecated for unit test only
     * @param json JSON
     */
    @Deprecated
    @SuppressWarnings("DeprecatedIsStillUsed")
    protected static void setJson(JsonUtil json) {
        jsonUtil = json;
    }

    /**
     * 结果取自 {@code getJson().toJavaObject(json, type)}。
     *
     * @param json JSON
     * @param type 类型
     */
    public static <T> T toJavaObject(String json, Type type) {
        return getJson().toJavaObject(json, type);
    }

    /**
     * 结果取自 {@code getJson().toJavaList(json, clazz)}。
     *
     * @param json JSON
     * @param clazz Java类型
     */
    public static <T> List<T> toJavaList(String json, Class<T> clazz) {
        return getJson().toJavaList(json, clazz);
    }

    /**
     * 转换为JSON。结果取自 {@code getJson().toJson(obj)}。
     *
     * @param obj 对象
     */
    public static String toJson(Object obj) {
        return getJson().toJson(obj);
    }

    /**
     * 结果取自 {@code getJson().toPrettyJson(obj)}。
     *
     * @param obj 对象
     */
    public static String toPrettyJson(Object obj) {
        return getJson().toPrettyJson(obj);
    }

    /**
     * 读取列表。结果取自 {@code getJson().getList(obj, key)}。
     *
     * @param obj 对象
     * @param key 键
     * @return 列表
     */
    public static List<?> getList(Map<String, ?> obj, String key) {
        return getJson().getList(obj, key);
    }

    /**
     * 结果取自 {@code getJson().getListOfObjects(obj, key)}。
     *
     * @param obj 对象
     * @param key 键
     */
    public static List<Map<String, ?>> getListOfObjects(Map<String, ?> obj, String key) {
        return getJson().getListOfObjects(obj, key);
    }

    /**
     * 结果取自 {@code getJson().getListOfStrings(obj, key)}。
     *
     * @param obj 对象
     * @param key 键
     */
    public static List<String> getListOfStrings(Map<String, ?> obj, String key) {
        return getJson().getListOfStrings(obj, key);
    }

    /**
     * 读取对象。结果取自 {@code getJson().getObject(obj, key)}。
     *
     * @param obj 对象
     * @param key 键
     * @return Spring 暴露给使用方的对象
     */
    public static Map<String, ?> getObject(Map<String, ?> obj, String key) {
        return getJson().getObject(obj, key);
    }

    /**
     * 转换对象。结果取自 {@code getJson().convertObject(obj, targetType)}。
     *
     * @param obj 对象
     * @param targetType 目标类型
     */
    public static Object convertObject(Object obj, Type targetType) {
        return getJson().convertObject(obj, targetType);
    }

    /**
     * 转换对象。结果取自 {@code getJson().convertObject(obj, targetType)}。
     *
     * @param obj 对象
     * @param targetType 目标类型
     */
    public static Object convertObject(Object obj, Class<?> targetType) {
        return getJson().convertObject(obj, targetType);
    }

    /**
     * 结果取自 {@code getJson().getNumberAsDouble(obj, key)}。
     *
     * @param obj 对象
     * @param key 键
     */
    public static Double getNumberAsDouble(Map<String, ?> obj, String key) {
        return getJson().getNumberAsDouble(obj, key);
    }

    /**
     * 结果取自 {@code getJson().getNumberAsInteger(obj, key)}。
     *
     * @param obj 对象
     * @param key 键
     */
    public static Integer getNumberAsInteger(Map<String, ?> obj, String key) {
        return getJson().getNumberAsInteger(obj, key);
    }

    /**
     * 结果取自 {@code getJson().getNumberAsLong(obj, key)}。
     *
     * @param obj 对象
     * @param key 键
     */
    public static Long getNumberAsLong(Map<String, ?> obj, String key) {
        return getJson().getNumberAsLong(obj, key);
    }

    /**
     * 读取字符串。结果取自 {@code getJson().getString(obj, key)}。
     *
     * @param obj 对象
     * @param key 键
     * @return 字符串
     */
    public static String getString(Map<String, ?> obj, String key) {
        return getJson().getString(obj, key);
    }

    /**
     * 检查对象列表。结果取自 {@code getJson().checkObjectList(rawList)}。
     *
     * @param rawList 原始内容列表
     */
    public static List<Map<String, ?>> checkObjectList(List<?> rawList) {
        return getJson().checkObjectList(rawList);
    }

    /**
     * 检查字符串列表。结果取自 {@code getJson().checkStringList(rawList)}。
     *
     * @param rawList 原始内容列表
     */
    public static List<String> checkStringList(List<?> rawList) {
        return getJson().checkStringList(rawList);
    }

    /**
     * 检查JSON。判定条件为 {@code getJson().isJson(json)}。
     *
     * @param json JSON
     * @return 条件是否成立
     */
    public static boolean checkJson(String json) {
        return getJson().isJson(json);
    }
}
