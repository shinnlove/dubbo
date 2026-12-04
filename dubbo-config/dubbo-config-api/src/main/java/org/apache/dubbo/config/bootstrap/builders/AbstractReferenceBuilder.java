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
package org.apache.dubbo.config.bootstrap.builders;

import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.AbstractReferenceConfig;

/**
 * Dubbo 启动配置中的构建器。
 * 承接 {@link org.apache.dubbo.config.bootstrap.builders.AbstractInterfaceBuilder} 的约定。
 *
 * AbstractBuilder
 *
 * @since 2.7
 */
public abstract class AbstractReferenceBuilder<
                T extends AbstractReferenceConfig, B extends AbstractReferenceBuilder<T, B>>
        extends AbstractInterfaceBuilder<T, B> {

    /**
     * 由 {@link #check} 更新的状态。
     *
     * Check if service provider exists, if not exists, it will be fast fail
     */
    protected Boolean check;

    /**
     * 初始化。由 {@link #init} 更新的状态。
     *
     * Whether to eagle-init
     */
    protected Boolean init;

    /**
     * 泛化调用标记。由 {@code generic} 更新的状态。
     *
     * Whether to use generic interface
     */
    protected String generic;

    /**
     * 由 {@link #injvm} 更新的状态。
     *
     * Whether to find reference's instance from the current JVM
     */
    protected Boolean injvm;

    /**
     * 由 {@link #lazy} 更新的状态。
     *
     * Lazy create connection
     */
    protected Boolean lazy;

    /** 重连。由 {@link #reconnect} 更新的状态。 */
    protected String reconnect;

    /** 由 {@link #sticky} 更新的状态。 */
    protected Boolean sticky;

    /**
     * 版本。由 {@link #version} 更新的状态。
     *
     * The remote service version the customer side will reference
     */
    protected String version;

    /**
     * 分组。由 {@link #group} 更新的状态。
     *
     * The remote service group the customer side will reference
     */
    protected String group;

    /**
     * 将 {@code check} 保存到字段 {@code check}。
     */
    public B check(Boolean check) {
        this.check = check;
        return getThis();
    }

    /**
     * 设置初始化。
     *
     * @param init 初始化
     */
    public B init(Boolean init) {
        this.init = init;
        return getThis();
    }

    /**
     * 设置泛化调用标记。
     *
     * @param generic 泛化调用标记
     */
    public B generic(String generic) {
        this.generic = generic;
        return getThis();
    }

    /**
     * 返回路径中使用 {@code getThis()} 作为结果。
     *
     * @param generic 泛化调用标记
     */
    public B generic(Boolean generic) {
        if (generic != null) {
            this.generic = generic.toString();
        } else {
            this.generic = null;
        }
        return getThis();
    }

    /**
     * 将 {@code injvm} 保存到字段 {@code injvm}。
     *
     * @param injvm
     * @see AbstractInterfaceBuilder#scope(String)
     * @deprecated instead, use the parameter <b>scope</b> to judge if it's in jvm, scope=local
     */
    @Deprecated
    public B injvm(Boolean injvm) {
        this.injvm = injvm;
        return getThis();
    }

    /**
     * 将 {@code lazy} 保存到字段 {@code lazy}。
     */
    public B lazy(Boolean lazy) {
        this.lazy = lazy;
        return getThis();
    }

    /**
     * 设置重连。
     *
     * @param reconnect 重连
     */
    public B reconnect(String reconnect) {
        this.reconnect = reconnect;
        return getThis();
    }

    /**
     * 将 {@code sticky} 保存到字段 {@code sticky}。
     */
    public B sticky(Boolean sticky) {
        this.sticky = sticky;
        return getThis();
    }

    /**
     * 设置版本。
     *
     * @param version 版本
     */
    public B version(String version) {
        this.version = version;
        return getThis();
    }

    /**
     * 设置分组。
     *
     * @param group 分组
     */
    public B group(String group) {
        this.group = group;
        return getThis();
    }

    /**
     * 相关处理委托给 {@code instance.setCheck}。
     *
     * @param instance 实例
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractInterfaceBuilder#build
     */
    @Override
    public void build(T instance) {
        super.build(instance);

        if (check != null) {
            instance.setCheck(check);
        }
        if (init != null) {
            instance.setInit(init);
        }
        if (!StringUtils.isEmpty(generic)) {
            instance.setGeneric(generic);
        }
        if (injvm != null) {
            instance.setInjvm(injvm);
        }
        if (lazy != null) {
            instance.setLazy(lazy);
        }
        if (!StringUtils.isEmpty(reconnect)) {
            instance.setReconnect(reconnect);
        }
        if (sticky != null) {
            instance.setSticky(sticky);
        }
        if (!StringUtils.isEmpty(version)) {
            instance.setVersion(version);
        }
        if (!StringUtils.isEmpty(group)) {
            instance.setGroup(group);
        }
    }
}
