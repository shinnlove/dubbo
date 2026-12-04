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

import org.apache.dubbo.common.aot.NativeDetector;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.serialization.ClassHolder;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Set;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_UNTRUSTED_SERIALIZE_CLASS;

/**
 * 框架公共工具中的 {@code DefaultSerializeClassChecker}。
 * 承接 {@link org.apache.dubbo.common.utils.AllowClassNotifyListener} 的约定。
 * 主要处理入口为 {@code loadPrefix}。
 *
 * Inspired by Fastjson2
 * see com.alibaba.fastjson2.filter.ContextAutoTypeBeforeHandler#apply(java.lang.String, java.lang.Class, long)
 */
public class DefaultSerializeClassChecker implements AllowClassNotifyListener {

    private static final long MAGIC_HASH_CODE = 0xcbf29ce484222325L;
    private static final long MAGIC_PRIME = 0x100000001b3L;

    /** 记录 DefaultSerializeClassChecker 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(DefaultSerializeClassChecker.class);

    /** 由 {@link #notifyCheckStatus} 更新的状态。 */
    private volatile SerializeCheckStatus checkStatus = AllowClassNotifyListener.DEFAULT_STATUS;

    /** 由 {@link #notifyCheckSerializable} 更新，{@link #isCheckSerializable} 读取。 */
    private volatile boolean checkSerializable = true;

    /** 在 构造函数 中通过 {@code registerListener} 访问的 {@code SerializeSecurityManager}。 */
    private final SerializeSecurityManager serializeSecurityManager;

    /** 类持有者。 */
    private final ClassHolder classHolder;

    /** 由 {@link #notifyPrefix} 更新的状态。 */
    private volatile long[] allowPrefixes = new long[0];

    /** 由 {@link #notifyPrefix} 更新的状态。 */
    private volatile long[] disAllowPrefixes = new long[0];

    /**
     * 使用框架作用域模型 创建 {@code DefaultSerializeClassChecker}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public DefaultSerializeClassChecker(FrameworkModel frameworkModel) {
        serializeSecurityManager = frameworkModel.getBeanFactory().getOrRegisterBean(SerializeSecurityManager.class);
        serializeSecurityManager.registerListener(this);
        classHolder =
                NativeDetector.inNativeImage() ? frameworkModel.getBeanFactory().getBean(ClassHolder.class) : null;
    }

    /**
     * 通知前缀。其中加载前缀的步骤交给 {@link #loadPrefix}。
     *
     * @see org.apache.dubbo.common.utils.AllowClassNotifyListener#notifyPrefix
     */
    @Override
    public synchronized void notifyPrefix(Set<String> allowedList, Set<String> disAllowedList) {
        this.allowPrefixes = loadPrefix(allowedList);
        this.disAllowPrefixes = loadPrefix(disAllowedList);
    }

    /**
     * 将 {@code status} 保存到字段 {@code checkStatus}。
     *
     * @param status 状态
     * @see org.apache.dubbo.common.utils.AllowClassNotifyListener#notifyCheckStatus
     */
    @Override
    public synchronized void notifyCheckStatus(SerializeCheckStatus status) {
        this.checkStatus = status;
    }

    /**
     * 将 {@code checkSerializable} 保存到字段 {@code checkSerializable}。
     *
     * @see org.apache.dubbo.common.utils.AllowClassNotifyListener#notifyCheckSerializable
     */
    @Override
    public synchronized void notifyCheckSerializable(boolean checkSerializable) {
        this.checkSerializable = checkSerializable;
    }

    /**
     * 加载前缀。相关处理委托给 {@code name.length}。
     */
    private static long[] loadPrefix(Set<String> allowedList) {
        long[] array = new long[allowedList.size()];

        int index = 0;
        for (String name : allowedList) {
            if (name == null || name.isEmpty()) {
                continue;
            }

            long hashCode = MAGIC_HASH_CODE;
            for (int j = 0; j < name.length(); ++j) {
                char ch = name.charAt(j);
                if (ch == '$') {
                    ch = '.';
                }
                hashCode ^= ch;
                hashCode *= MAGIC_PRIME;
            }

            array[index++] = hashCode;
        }

        if (index != array.length) {
            array = Arrays.copyOf(array, index);
        }
        Arrays.sort(array);
        return array;
    }

    /**
     * 加载类。内部调用 {@link #loadClass0}。
     *
     * Try load class
     *
     * @param className class name
     * @throws IllegalArgumentException if class is blocked
     * @param classLoader 类加载器
     * @return 对应的 Java 类型
     */
    public Class<?> loadClass(ClassLoader classLoader, String className) throws ClassNotFoundException {
        Class<?> aClass = loadClass0(classLoader, className);
        if (!aClass.isPrimitive() && !Serializable.class.isAssignableFrom(aClass)) {
            String msg = "[Serialization Security] Serialized class " + className
                    + " has not implement Serializable interface. "
                    + "Current mode is strict check, will disallow to deserialize it by default. ";
            if (serializeSecurityManager.getWarnedClasses().add(className)) {
                logger.error(PROTOCOL_UNTRUSTED_SERIALIZE_CLASS, "", "", msg);
            }

            if (checkSerializable) {
                throw new IllegalArgumentException(msg);
            }
        }

        serializeSecurityManager.notifyClassResolved(aClass);
        return aClass;
    }

    /**
     * {@code checkStatus == SerializeCheckStatus.DISABLE} 成立时返回 {@code classForName(classLoader, className)}。
     * 内部调用 {@link #classForName}。
     *
     * @param classLoader 类加载器
     * @param className 类名
     * @return 对应的 Java 类型
     */
    private Class<?> loadClass0(ClassLoader classLoader, String className) throws ClassNotFoundException {
        if (checkStatus == SerializeCheckStatus.DISABLE) {
            return classForName(classLoader, className);
        }

        long hash = MAGIC_HASH_CODE;
        for (int i = 0, typeNameLength = className.length(); i < typeNameLength; ++i) {
            char ch = className.charAt(i);
            if (ch == '$') {
                ch = '.';
            }
            hash ^= ch;
            hash *= MAGIC_PRIME;

            if (Arrays.binarySearch(allowPrefixes, hash) >= 0) {
                return classForName(classLoader, className);
            }
        }

        if (checkStatus == SerializeCheckStatus.STRICT) {
            String msg = "[Serialization Security] Serialized class " + className + " is not in allow list. "
                    + "Current mode is `STRICT`, will disallow to deserialize it by default. "
                    + "Please add it into security/serialize.allowlist or follow FAQ to configure it.";
            if (serializeSecurityManager.getWarnedClasses().add(className)) {
                logger.error(PROTOCOL_UNTRUSTED_SERIALIZE_CLASS, "", "", msg);
            }

            throw new IllegalArgumentException(msg);
        }

        hash = MAGIC_HASH_CODE;
        for (int i = 0, typeNameLength = className.length(); i < typeNameLength; ++i) {
            char ch = className.charAt(i);
            if (ch == '$') {
                ch = '.';
            }
            hash ^= ch;
            hash *= MAGIC_PRIME;

            if (Arrays.binarySearch(disAllowPrefixes, hash) >= 0) {
                String msg = "[Serialization Security] Serialized class " + className + " is in disallow list. "
                        + "Current mode is `WARN`, will disallow to deserialize it by default. "
                        + "Please add it into security/serialize.allowlist or follow FAQ to configure it.";
                if (serializeSecurityManager.getWarnedClasses().add(className)) {
                    logger.warn(PROTOCOL_UNTRUSTED_SERIALIZE_CLASS, "", "", msg);
                }

                throw new IllegalArgumentException(msg);
            }
        }

        hash = MAGIC_HASH_CODE;
        for (int i = 0, typeNameLength = className.length(); i < typeNameLength; ++i) {
            char ch = Character.toLowerCase(className.charAt(i));
            if (ch == '$') {
                ch = '.';
            }
            hash ^= ch;
            hash *= MAGIC_PRIME;

            if (Arrays.binarySearch(disAllowPrefixes, hash) >= 0) {
                String msg = "[Serialization Security] Serialized class " + className + " is in disallow list. "
                        + "Current mode is `WARN`, will disallow to deserialize it by default. "
                        + "Please add it into security/serialize.allowlist or follow FAQ to configure it.";
                if (serializeSecurityManager.getWarnedClasses().add(className)) {
                    logger.warn(PROTOCOL_UNTRUSTED_SERIALIZE_CLASS, "", "", msg);
                }

                throw new IllegalArgumentException(msg);
            }
        }

        Class<?> clazz = classForName(classLoader, className);
        if (serializeSecurityManager.getWarnedClasses().add(className)) {
            logger.warn(
                    PROTOCOL_UNTRUSTED_SERIALIZE_CLASS,
                    "",
                    "",
                    "[Serialization Security] Serialized class " + className + " is not in allow list. "
                            + "Current mode is `WARN`, will allow to deserialize it by default. "
                            + "Dubbo will set to `STRICT` mode by default in the future. "
                            + "Please add it into security/serialize.allowlist or follow FAQ to configure it.");
        }
        return clazz;
    }

    /**
     * 相关处理委托给 {@code classHolder.loadClass}。
     *
     * @param classLoader 类加载器
     * @param className 类名
     * @return 对应的 Java 类型
     */
    private Class<?> classForName(ClassLoader classLoader, String className) throws ClassNotFoundException {
        if (classHolder != null) {
            Class<?> aClass = classHolder.loadClass(className, classLoader);
            if (aClass != null) {
                return aClass;
            }
        }
        return ClassUtils.forName(className, classLoader);
    }

    /**
     * 读取实例。相关处理委托给 {@code FrameworkModel.defaultModel}。
     *
     * @return 实例
     */
    public static DefaultSerializeClassChecker getInstance() {
        return FrameworkModel.defaultModel().getBeanFactory().getBean(DefaultSerializeClassChecker.class);
    }

    /**
     * 返回字段 {@code checkSerializable}。
     *
     * @return 条件是否成立
     */
    public boolean isCheckSerializable() {
        return checkSerializable;
    }
}
