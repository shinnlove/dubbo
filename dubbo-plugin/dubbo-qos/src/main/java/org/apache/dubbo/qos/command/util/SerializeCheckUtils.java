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
package org.apache.dubbo.qos.command.util;

import org.apache.dubbo.common.utils.AllowClassNotifyListener;
import org.apache.dubbo.common.utils.SerializeCheckStatus;
import org.apache.dubbo.common.utils.SerializeSecurityManager;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.util.Collections;
import java.util.Set;

/**
 * QoS 管理命令中的 {@code SerializeCheckUtils}。
 * 承接 {@link org.apache.dubbo.common.utils.AllowClassNotifyListener} 的约定。
 */
public class SerializeCheckUtils implements AllowClassNotifyListener {
    /** 管理器。 */
    private final SerializeSecurityManager manager;

    /** 由 {@link #notifyPrefix} 更新，{@link #getAllowedList} 读取。 */
    private volatile Set<String> allowedList = Collections.emptySet();

    /** 由 {@link #notifyPrefix} 更新，{@link #getDisAllowedList} 读取。 */
    private volatile Set<String> disAllowedList = Collections.emptySet();

    /** 状态。由 {@link #notifyCheckStatus} 更新，{@link #getStatus} 读取。 */
    private volatile SerializeCheckStatus status = AllowClassNotifyListener.DEFAULT_STATUS;

    /** 由 {@link #notifyCheckSerializable} 更新，{@link #isCheckSerializable} 读取。 */
    private volatile boolean checkSerializable = true;

    /**
     * 使用框架作用域模型 创建 {@code SerializeCheckUtils}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public SerializeCheckUtils(FrameworkModel frameworkModel) {
        manager = frameworkModel.getBeanFactory().getOrRegisterBean(SerializeSecurityManager.class);
        manager.registerListener(this);
    }

    /**
     * 通知前缀。
     *
     * @see org.apache.dubbo.common.utils.AllowClassNotifyListener#notifyPrefix
     */
    @Override
    public void notifyPrefix(Set<String> allowedList, Set<String> disAllowedList) {
        this.allowedList = allowedList;
        this.disAllowedList = disAllowedList;
    }

    /**
     * 设置状态。
     *
     * @param status 状态
     * @see org.apache.dubbo.common.utils.AllowClassNotifyListener#notifyCheckStatus
     */
    @Override
    public void notifyCheckStatus(SerializeCheckStatus status) {
        this.status = status;
    }

    /**
     * 将 {@code checkSerializable} 保存到字段 {@code checkSerializable}。
     *
     * @see org.apache.dubbo.common.utils.AllowClassNotifyListener#notifyCheckSerializable
     */
    @Override
    public void notifyCheckSerializable(boolean checkSerializable) {
        this.checkSerializable = checkSerializable;
    }

    /**
     * 返回字段 {@code allowedList}。
     */
    public Set<String> getAllowedList() {
        return allowedList;
    }

    /**
     * 返回字段 {@code disAllowedList}。
     */
    public Set<String> getDisAllowedList() {
        return disAllowedList;
    }

    /**
     * 读取状态。
     *
     * @return 状态
     */
    public SerializeCheckStatus getStatus() {
        return status;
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
     * 结果取自 {@code manager.getWarnedClasses()}。
     */
    public Set<String> getWarnedClasses() {
        return manager.getWarnedClasses();
    }
}
