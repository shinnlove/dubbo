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
package org.apache.dubbo.common;

import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_KEY_PREFIX;
import static org.apache.dubbo.common.constants.CommonConstants.HIDE_KEY_PREFIX;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_UNEXPECTED_EXCEPTION;

/**
 * 保存Dubbo 公共组件所需的参数集合。相关操作从 {@code parseParameters} 进入。
 *
 * Parameters for backward compatibility for version prior to 2.0.5
 *
 * @deprecated
 */
@Deprecated
public class Parameters {
    /** 记录 Parameters 的运行日志。 */
    protected static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(Parameters.class);

    /** 参数集合的索引，映射类型为 {@code Map<String, String>}。 */
    private final Map<String, String> parameters;

    /**
     * 沿用本类的构造流程，以 {@code toMap(pairs)} 作为委托参数。
     */
    public Parameters(String... pairs) {
        this(toMap(pairs));
    }

    /**
     * 使用参数集合 创建 {@code Parameters}。
     *
     * @param parameters 参数集合
     */
    public Parameters(Map<String, String> parameters) {
        this.parameters =
                Collections.unmodifiableMap(parameters != null ? new HashMap<>(parameters) : new HashMap<>(0));
    }

    /**
     * 转换为映射表。结果取自 {@code CollectionUtils.toStringMap(pairs)}。
     */
    private static Map<String, String> toMap(String... pairs) {
        return CollectionUtils.toStringMap(pairs);
    }

    /**
     * 新建并返回 {@code Parameters}。解析参数集合。
     *
     * @param query 查询参数
     */
    public static Parameters parseParameters(String query) {
        return new Parameters(StringUtils.parseQueryString(query));
    }

    /**
     * 读取参数集合。
     *
     * @return 参数集合
     */
    public Map<String, String> getParameters() {
        return parameters;
    }

    /**
     * 读取扩展。其中读取参数的步骤交给 {@code getParameter}。
     *
     * @deprecated will be removed in 3.3.0
     * @param type 类型
     * @param key 键
     * @return 扩展
     */
    @Deprecated
    public <T> T getExtension(Class<T> type, String key) {
        String name = getParameter(key);
        return ExtensionLoader.getExtensionLoader(type).getExtension(name);
    }

    /**
     * 读取扩展。其中读取参数的步骤交给 {@code getParameter}。
     *
     * @deprecated will be removed in 3.3.0
     * @param type 类型
     * @param key 键
     * @param defaultValue 缺省值
     * @return 扩展
     */
    @Deprecated
    public <T> T getExtension(Class<T> type, String key, String defaultValue) {
        String name = getParameter(key, defaultValue);
        return ExtensionLoader.getExtensionLoader(type).getExtension(name);
    }

    /**
     * 读取方法扩展。其中读取方法参数的步骤交给 {@code getMethodParameter}。
     *
     * @deprecated will be removed in 3.3.0
     * @param type 类型
     * @param method 方法
     * @param key 键
     * @return 方法扩展
     */
    @Deprecated
    public <T> T getMethodExtension(Class<T> type, String method, String key) {
        String name = getMethodParameter(method, key);
        return ExtensionLoader.getExtensionLoader(type).getExtension(name);
    }

    /**
     * 读取方法扩展。其中读取方法参数的步骤交给 {@code getMethodParameter}。
     *
     * @deprecated will be removed in 3.3.0
     * @param type 类型
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @return 方法扩展
     */
    @Deprecated
    public <T> T getMethodExtension(Class<T> type, String method, String key, String defaultValue) {
        String name = getMethodParameter(method, key, defaultValue);
        return ExtensionLoader.getExtensionLoader(type).getExtension(name);
    }

    /**
     * 结果取自 {@code getDecodedParameter(key, null)}。
     *
     * @param key 键
     */
    public String getDecodedParameter(String key) {
        return getDecodedParameter(key, null);
    }

    /**
     * 其中读取参数的步骤交给 {@code getParameter}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     */
    public String getDecodedParameter(String key, String defaultValue) {
        String value = getParameter(key, defaultValue);
        if (value != null && value.length() > 0) {
            try {
                value = URLDecoder.decode(value, "UTF-8");
            } catch (UnsupportedEncodingException e) {
                logger.error(COMMON_UNEXPECTED_EXCEPTION, "", "", e.getMessage(), e);
            }
        }
        return value;
    }

    /**
     * 读取参数。
     *
     * @param key 键
     * @return 参数
     */
    public String getParameter(String key) {
        String value = parameters.get(key);
        if (StringUtils.isEmpty(value)) {
            value = parameters.get(HIDE_KEY_PREFIX + key);
        }
        if (StringUtils.isEmpty(value)) {
            value = parameters.get(DEFAULT_KEY_PREFIX + key);
        }
        if (StringUtils.isEmpty(value)) {
            value = parameters.get(HIDE_KEY_PREFIX + DEFAULT_KEY_PREFIX + key);
        }
        return value;
    }

    /**
     * 读取参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 参数
     */
    public String getParameter(String key, String defaultValue) {
        String value = getParameter(key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return value;
    }

    /**
     * 读取整数参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code 0}。
     *
     * @param key 键
     * @return 整数参数
     */
    public int getIntParameter(String key) {
        String value = getParameter(key);
        if (StringUtils.isEmpty(value)) {
            return 0;
        }
        return Integer.parseInt(value);
    }

    /**
     * 读取整数参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 整数参数
     */
    public int getIntParameter(String key, int defaultValue) {
        String value = getParameter(key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Integer.parseInt(value);
    }

    /**
     * {@code defaultValue <= 0} 成立时抛出 {@code IllegalArgumentException}。
     * 其中读取参数的步骤交给 {@code getParameter}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     */
    public int getPositiveIntParameter(String key, int defaultValue) {
        if (defaultValue <= 0) {
            throw new IllegalArgumentException("defaultValue <= 0");
        }
        String value = getParameter(key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        int i = Integer.parseInt(value);
        if (i > 0) {
            return i;
        }
        return defaultValue;
    }

    /**
     * 读取布尔值参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code false}。
     *
     * @param key 键
     * @return 布尔值参数
     */
    public boolean getBooleanParameter(String key) {
        String value = getParameter(key);
        if (StringUtils.isEmpty(value)) {
            return false;
        }
        return Boolean.parseBoolean(value);
    }

    /**
     * 读取布尔值参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 布尔值参数
     */
    public boolean getBooleanParameter(String key, boolean defaultValue) {
        String value = getParameter(key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value);
    }

    /**
     * 检查当前对象是否包含参数。其中读取参数的步骤交给 {@code getParameter}。
     *
     * @param key 键
     * @return 条件是否成立
     */
    public boolean hasParameter(String key) {
        String value = getParameter(key);
        return value != null && value.length() > 0;
    }

    /**
     * 读取方法参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code getParameter(key)}。
     *
     * @param method 方法
     * @param key 键
     * @return 方法参数
     */
    public String getMethodParameter(String method, String key) {
        String value = parameters.get(method + "." + key);
        if (StringUtils.isEmpty(value)) {
            value = parameters.get(HIDE_KEY_PREFIX + method + "." + key);
        }
        if (StringUtils.isEmpty(value)) {
            return getParameter(key);
        }
        return value;
    }

    /**
     * 读取方法参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @return 方法参数
     */
    public String getMethodParameter(String method, String key, String defaultValue) {
        String value = getMethodParameter(method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return value;
    }

    /**
     * 读取方法整数参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code 0}。
     *
     * @param method 方法
     * @param key 键
     * @return 方法整数参数
     */
    public int getMethodIntParameter(String method, String key) {
        String value = getMethodParameter(method, key);
        if (StringUtils.isEmpty(value)) {
            return 0;
        }
        return Integer.parseInt(value);
    }

    /**
     * 读取方法整数参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @return 方法整数参数
     */
    public int getMethodIntParameter(String method, String key, int defaultValue) {
        String value = getMethodParameter(method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Integer.parseInt(value);
    }

    /**
     * {@code defaultValue <= 0} 成立时抛出 {@code IllegalArgumentException}。
     * 其中读取方法参数的步骤交给 {@code getMethodParameter}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     */
    public int getMethodPositiveIntParameter(String method, String key, int defaultValue) {
        if (defaultValue <= 0) {
            throw new IllegalArgumentException("defaultValue <= 0");
        }
        String value = getMethodParameter(method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        int i = Integer.parseInt(value);
        if (i > 0) {
            return i;
        }
        return defaultValue;
    }

    /**
     * 读取方法布尔值参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code false}。
     *
     * @param method 方法
     * @param key 键
     * @return 方法布尔值参数
     */
    public boolean getMethodBooleanParameter(String method, String key) {
        String value = getMethodParameter(method, key);
        if (StringUtils.isEmpty(value)) {
            return false;
        }
        return Boolean.parseBoolean(value);
    }

    /**
     * 读取方法布尔值参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @return 方法布尔值参数
     */
    public boolean getMethodBooleanParameter(String method, String key, boolean defaultValue) {
        String value = getMethodParameter(method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value);
    }

    /**
     * 检查当前对象是否包含方法参数。其中读取方法参数的步骤交给 {@code getMethodParameter}。
     *
     * @param method 方法
     * @param key 键
     * @return 条件是否成立
     */
    public boolean hasMethodParameter(String method, String key) {
        String value = getMethodParameter(method, key);
        return value != null && value.length() > 0;
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == o} 成立时返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return parameters.equals(o);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code parameters.hashCode()}。
     */
    @Override
    public int hashCode() {
        return parameters.hashCode();
    }

    /**
     * 转换为字符串。结果取自 {@code StringUtils.toQueryString(getParameters())}。
     */
    @Override
    public String toString() {
        return StringUtils.toQueryString(getParameters());
    }
}
