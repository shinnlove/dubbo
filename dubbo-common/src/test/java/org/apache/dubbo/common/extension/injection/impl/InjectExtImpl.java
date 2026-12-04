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
package org.apache.dubbo.common.extension.injection.impl;

import org.apache.dubbo.common.extension.DisableInject;
import org.apache.dubbo.common.extension.ext1.SimpleExt;
import org.apache.dubbo.common.extension.injection.InjectExt;
import org.apache.dubbo.common.extension.wrapper.Demo;

/**
 * 测试使用的 {@code InjectExtImpl}，以 {@link org.apache.dubbo.common.extension.injection.InjectExt} 作为协作契约。
 */
public class InjectExtImpl implements InjectExt {

    /** 由 {@link #setSimpleExt} 更新，{@link #getSimpleExt} 读取。 */
    private SimpleExt simpleExt;

    /** 由 {@link #setSimpleExt1} 更新，{@link #getSimpleExt1} 读取。 */
    private SimpleExt simpleExt1;

    /** 由 {@link #setGenericType} 更新，{@link #getGenericType} 读取。 */
    private Object genericType;

    /** 由 {@link #setDemo} 更新，{@link #getDemo} 读取。 */
    private Demo demo;

    /**
     * 将 {@code simpleExt} 保存到字段 {@code simpleExt}。
     */
    public void setSimpleExt(SimpleExt simpleExt) {
        this.simpleExt = simpleExt;
    }

    /**
     * 将 {@code simpleExt1} 保存到字段 {@code simpleExt1}。
     */
    @DisableInject
    public void setSimpleExt1(SimpleExt simpleExt1) {
        this.simpleExt1 = simpleExt1;
    }

    /**
     * 设置泛化调用标记类型。
     *
     * @param genericType 泛化调用标记类型
     */
    public void setGenericType(Object genericType) {
        this.genericType = genericType;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param msg 消息
     */
    @Override
    public String echo(String msg) {
        return null;
    }

    /**
     * 返回字段 {@code simpleExt}。
     */
    public SimpleExt getSimpleExt() {
        return simpleExt;
    }

    /**
     * 返回字段 {@code simpleExt1}。
     */
    public SimpleExt getSimpleExt1() {
        return simpleExt1;
    }

    /**
     * 读取泛化调用标记类型。
     *
     * @return 泛化调用标记类型
     */
    public Object getGenericType() {
        return genericType;
    }

    /**
     * 返回字段 {@code demo}。
     */
    public Demo getDemo() {
        return demo;
    }

    /**
     * 将 {@code demo} 保存到字段 {@code demo}。
     */
    public void setDemo(Demo demo) {
        this.demo = demo;
    }
}
