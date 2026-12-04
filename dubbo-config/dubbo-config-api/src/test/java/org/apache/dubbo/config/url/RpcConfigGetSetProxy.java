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
package org.apache.dubbo.config.url;

import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.config.AbstractConfig;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class RpcConfigGetSetProxy {

    private static final String RPC_CONFIG_BASECLASS = AbstractConfig.class.getName();

    /** 记录 RpcConfigGetSetProxy 的运行日志。 */
    private static final Logger log = LoggerFactory.getLogger(RpcConfigGetSetProxy.class);

    private Object proxiee = null;
    private Class<?> proxieeClass = null;

    /** 保存 {@link #isOk} 返回的值。 */
    private Boolean isOk = false;

    /**
     * 构造时保存{@code proxiee}。
     */
    public RpcConfigGetSetProxy(Object p) {

        if (p == null) {
            return;
        }

        if (!isKindOf(p.getClass(), RPC_CONFIG_BASECLASS)) {
            return;
        }

        proxiee = p;
        // proxieeClass = c;
        proxieeClass = p.getClass();
        isOk = true;
    }

    /**
     * 相关处理委托给 {@code Class.forName}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    public static boolean isKindOf(Class<?> c, String type) {

        // get the class def for obj and type

        Class<?> tClass;
        try {
            tClass = Class.forName(type);
        } catch (ClassNotFoundException e) {
            return false;
        }

        // check against type and superclasses
        while (c != null) {
            if (c == tClass) return true;
            c = c.getSuperclass();
        }

        return false;
    }

    /**
     * 返回字段 {@code isOk}。
     *
     * @return 条件是否成立
     */
    public boolean isOk() {
        return isOk;
    }

    /**
     * 设置值。{@code !isOk()} 成立时返回 {@code null}。
     *
     * @param key 键
     * @param value 值
     */
    public Object setValue(String key, Object value) {

        if (!isOk()) {
            return null;
        }

        Method m = findSetMethod(key, value, proxieeClass);
        return invoke(m, value);
    }

    /**
     * 读取值。{@code !isOk()} 成立时返回 {@code null}。
     *
     * @param key 键
     * @return 值
     */
    public Object getValue(String key) {

        if (!isOk()) {
            return null;
        }

        Method m = findGetMethod(key, proxieeClass);
        return invoke(m, null);
    }

    /**
     * {@code m}为空时返回 {@code null}。通过 {@code m} 委托执行调用。
     *
     * @param value 值
     */
    private Object invoke(Method m, Object value) {

        if (m == null) {
            return null;
        }

        try {
            if (value == null) {
                return m.invoke(proxiee, (Object[]) null);
            } else {
                return m.invoke(proxiee, value);
            }
        } catch (IllegalArgumentException e) {
            log.error("IllegalArgumentException", e);
            return null;
        } catch (IllegalAccessException e) {
            log.error("IllegalAccessException", e);
            return null;
        } catch (InvocationTargetException e) {
            log.error("InvocationTargetException", e);
            return null;
        }
    }

    /**
     * {@code m}有值时返回 {@code m}。其中查找方法的步骤交给 {@link #findMethod}。
     *
     * @param key 键
     * @param clazz Java类型
     */
    private Method findGetMethod(String key, Class<?> clazz) {

        Method m = findMethod(key, null, "get", clazz);
        if (m != null) {
            return m;
        }

        return findMethod(key, null, "is", clazz);
    }

    /**
     * 查找集合方法。结果取自 {@code findMethod(key, value, "set", clazz)}。
     *
     * @param key 键
     * @param value 值
     * @param clazz Java类型
     */
    private Method findSetMethod(String key, Object value, Class<?> clazz) {

        return findMethod(key, value, "set", clazz);
    }

    /**
     * 读取方法。相关处理委托给 {@code clazz.getMethod}。
     *
     * @param methodName 方法名
     * @param value 值
     * @param clazz Java类型
     * @return 方法
     */
    private Method getMethod(String methodName, Object value, Class<?> clazz) {

        try {
            if (value == null) {
                return clazz.getMethod(methodName, (Class<?>[]) null);
            } else {
                return clazz.getMethod(methodName, value.getClass());
            }
        } catch (SecurityException e) {
            log.error("SecurityException: " + e.getMessage());
            return null;
        } catch (NoSuchMethodException e) {
            log.error("NoSuchMethodException: " + e.getMessage());
            return null;
        }
    }

    /**
     * 查找方法。{@code key.length() < 2} 成立时返回 {@code null}。
     *
     * @param key 键
     * @param value 值
     * @param prefix 前缀
     * @param clazz Java类型
     */
    private Method findMethod(String key, Object value, String prefix, Class<?> clazz) {

        if (key.length() < 2) {
            return null;
        }

        key = key.substring(0, 1).toUpperCase() + key.substring(1);
        String methodName = prefix + key;

        return getMethod(methodName, value, clazz);
    }
}
