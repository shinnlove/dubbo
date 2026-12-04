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
package org.apache.dubbo.common.serialize.fastjson2;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.AllowClassNotifyListener;
import org.apache.dubbo.common.utils.ConcurrentHashSet;
import org.apache.dubbo.common.utils.SerializeCheckStatus;
import org.apache.dubbo.common.utils.SerializeSecurityManager;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.alibaba.fastjson2.filter.ContextAutoTypeBeforeHandler;
import com.alibaba.fastjson2.util.TypeUtils;

import static com.alibaba.fastjson2.util.TypeUtils.loadClass;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_UNTRUSTED_SERIALIZE_CLASS;
import static org.apache.dubbo.common.utils.SerializeCheckStatus.STRICT;

/**
 * 对象序列化中的管理器。
 * 承接 {@link org.apache.dubbo.common.utils.AllowClassNotifyListener} 的约定。
 */
public class Fastjson2SecurityManager implements AllowClassNotifyListener {
    /** 保存 {@link #getSecurityFilter} 返回的值。 */
    private volatile Handler securityFilter;

    /** 记录 Fastjson2SecurityManager 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(Fastjson2SecurityManager.class);

    /** 在 构造函数 中通过 {@code registerListener} 访问的 {@code SerializeSecurityManager}。 */
    private final SerializeSecurityManager securityManager;

    /** 状态。由 {@link #notifyCheckStatus} 更新的状态。 */
    private volatile SerializeCheckStatus status = AllowClassNotifyListener.DEFAULT_STATUS;

    /** 由 {@link #notifyCheckSerializable} 更新的状态。 */
    private volatile boolean checkSerializable = true;

    /** 由 {@link #notifyPrefix} 更新的状态。 */
    private volatile Set<String> allowedList = new ConcurrentHashSet<>(1);

    /** 由 {@link #notifyPrefix} 更新的状态。 */
    private volatile Set<String> disAllowedList = new ConcurrentHashSet<>(1);

    /**
     * 使用框架作用域模型 创建 {@code Fastjson2SecurityManager}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public Fastjson2SecurityManager(FrameworkModel frameworkModel) {
        securityManager = frameworkModel.getBeanFactory().getOrRegisterBean(SerializeSecurityManager.class);
        securityManager.registerListener(this);
        securityFilter = new Handler(
                AllowClassNotifyListener.DEFAULT_STATUS,
                securityManager,
                true,
                new String[0],
                new ConcurrentHashSet<>());
    }

    /**
     * 通知前缀。相关处理委托给 {@code this.allowedList.toArray}。
     *
     * @see org.apache.dubbo.common.utils.AllowClassNotifyListener#notifyPrefix
     */
    @Override
    public synchronized void notifyPrefix(Set<String> allowedList, Set<String> disAllowedList) {
        this.allowedList = allowedList;
        this.disAllowedList = disAllowedList;
        this.securityFilter = new Handler(
                this.status,
                this.securityManager,
                this.checkSerializable,
                this.allowedList.toArray(new String[0]),
                this.disAllowedList);
    }

    /**
     * 设置状态。
     *
     * @param status 状态
     * @see org.apache.dubbo.common.utils.AllowClassNotifyListener#notifyCheckStatus
     */
    @Override
    public synchronized void notifyCheckStatus(SerializeCheckStatus status) {
        this.status = status;
        this.securityFilter = new Handler(
                this.status,
                this.securityManager,
                this.checkSerializable,
                this.allowedList.toArray(new String[0]),
                this.disAllowedList);
    }

    /**
     * 将 {@code checkSerializable} 保存到字段 {@code checkSerializable}。
     *
     * @see org.apache.dubbo.common.utils.AllowClassNotifyListener#notifyCheckSerializable
     */
    @Override
    public synchronized void notifyCheckSerializable(boolean checkSerializable) {
        this.checkSerializable = checkSerializable;
        this.securityFilter = new Handler(
                this.status,
                this.securityManager,
                this.checkSerializable,
                this.allowedList.toArray(new String[0]),
                this.disAllowedList);
    }

    /**
     * 返回字段 {@code securityFilter}。
     */
    public Handler getSecurityFilter() {
        return securityFilter;
    }

    /**
     * 对象序列化中的处理器。承接 {@code ContextAutoTypeBeforeHandler} 的约定。
     */
    public static class Handler extends ContextAutoTypeBeforeHandler {
        /** 状态。 */
        final SerializeCheckStatus status;

        /** 在 {@link #apply} 中通过 {@code getWarnedClasses} 访问的 {@code SerializeSecurityManager}。 */
        final SerializeSecurityManager serializeSecurityManager;

        /** 类缓存的索引，映射类型为 {@code Map<String, Class<?>>}。 */
        final Map<String, Class<?>> classCache = new ConcurrentHashMap<>(16, 0.75f, 1);

        /** 在 {@link #checkIfDisAllow} 中通过 {@code stream} 访问的 {@code Set}。 */
        final Set<String> disAllowedList;

        /** 保存 {@link #isCheckSerializable} 返回的值。 */
        final boolean checkSerializable;

        /**
         * 构造时保存状态、{@code serializeSecurityManager}、{@code checkSerializable}。
         *
         * @param status 状态
         */
        public Handler(
                SerializeCheckStatus status,
                SerializeSecurityManager serializeSecurityManager,
                boolean checkSerializable,
                String[] acceptNames,
                Set<String> disAllowedList) {
            super(true, acceptNames);
            this.status = status;
            this.serializeSecurityManager = serializeSecurityManager;
            this.checkSerializable = checkSerializable;
            this.disAllowedList = disAllowedList;
        }

        /**
         * {@code tryLoad}有值时返回 {@code tryLoad}。内部调用 {@link #loadClassDirectly}。
         *
         * @param typeName 类型名称
         * @return 对应的 Java 类型
         */
        @Override
        public Class<?> apply(String typeName, Class<?> expectClass, long features) {
            Class<?> tryLoad = super.apply(typeName, expectClass, features);

            // 1. in allow list, return
            if (tryLoad != null) {
                return tryLoad;
            }

            // 2. check if in strict mode
            if (status == STRICT) {
                String msg = "[Serialization Security] Serialized class " + typeName + " is not in allow list. "
                        + "Current mode is `STRICT`, will disallow to deserialize it by default. "
                        + "Please add it into security/serialize.allowlist or follow FAQ to configure it.";
                if (serializeSecurityManager.getWarnedClasses().add(typeName)) {
                    logger.error(PROTOCOL_UNTRUSTED_SERIALIZE_CLASS, "", "", msg);
                }

                throw new IllegalArgumentException(msg);
            }

            // 3. try load
            Class<?> localClass = loadClassDirectly(typeName);
            if (localClass != null) {
                if (status == SerializeCheckStatus.WARN
                        && serializeSecurityManager.getWarnedClasses().add(typeName)) {
                    logger.warn(
                            PROTOCOL_UNTRUSTED_SERIALIZE_CLASS,
                            "",
                            "",
                            "[Serialization Security] Serialized class " + localClass.getName()
                                    + " is not in allow list. "
                                    + "Current mode is `WARN`, will allow to deserialize it by default. "
                                    + "Dubbo will set to `STRICT` mode by default in the future. "
                                    + "Please add it into security/serialize.allowlist or follow FAQ to configure it.");
                }
                return localClass;
            }

            // 4. class not found
            return null;
        }

        /**
         * 检查当前状态。
         * 判定条件为 {@code disAllowedList.stream().anyMatch(typeName::startsWith)}。
         *
         * @param typeName 类型名称
         * @return 条件是否成立
         */
        public boolean checkIfDisAllow(String typeName) {
            return disAllowedList.stream().anyMatch(typeName::startsWith);
        }

        /**
         * 返回字段 {@code checkSerializable}。
         *
         * @return 条件是否成立
         */
        public boolean isCheckSerializable() {
            return checkSerializable;
        }

        /**
         * {@code clazz == DenyClass.class} 成立时返回 {@code null}。
         * 内部调用 {@link #checkIfDisAllow}。
         *
         * @param typeName 类型名称
         * @return 对应的 Java 类型
         */
        public Class<?> loadClassDirectly(String typeName) {
            Class<?> clazz = classCache.get(typeName);

            if (clazz == null && checkIfDisAllow(typeName)) {
                clazz = DenyClass.class;
                String msg = "[Serialization Security] Serialized class " + typeName + " is in disAllow list. "
                        + "Current mode is `WARN`, will disallow to deserialize it by default. "
                        + "Please add it into security/serialize.allowlist or follow FAQ to configure it.";
                if (serializeSecurityManager.getWarnedClasses().add(typeName)) {
                    logger.warn(PROTOCOL_UNTRUSTED_SERIALIZE_CLASS, "", "", msg);
                }
            }

            if (clazz == null) {
                clazz = TypeUtils.getMapping(typeName);
            }

            if (clazz == null) {
                clazz = loadClass(typeName);
            }

            if (clazz != null) {
                Class<?> origin = classCache.putIfAbsent(typeName, clazz);
                if (origin != null) {
                    clazz = origin;
                }
            }

            if (clazz == DenyClass.class) {
                return null;
            }

            return clazz;
        }
    }

    /**
     * 对象序列化中的 {@code DenyClass}。
     */
    private static class DenyClass {
        // To indicate that the target class has been reject
    }
}
