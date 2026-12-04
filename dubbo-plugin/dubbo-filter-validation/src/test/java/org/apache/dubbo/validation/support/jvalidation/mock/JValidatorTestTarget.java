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
package org.apache.dubbo.validation.support.jvalidation.mock;

import org.apache.dubbo.validation.MethodValidated;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

import org.hibernate.validator.constraints.NotBlank;

public interface JValidatorTestTarget {
    /**
     * 测试服务的 {@code someMethod1} 契约。
     */
    @MethodValidated
    void someMethod1(String anything);

    /**
     * 测试服务的 {@code someMethod2} 契约。
     */
    @MethodValidated(Test2.class)
    void someMethod2(@NotNull ValidationParameter validationParameter);

    /**
     * 测试服务的 {@code someMethod3} 契约。
     *
     * @param parameters 参数集合
     */
    void someMethod3(ValidationParameter[] parameters);

    /**
     * 测试服务的 {@code someMethod4} 契约。
     *
     * @param strings 字符串集合
     */
    void someMethod4(List<String> strings);

    /**
     * 测试服务的 {@code someMethod5} 契约。
     *
     * @param map 映射表
     */
    void someMethod5(Map<String, String> map);

    /**
     * 测试服务的 {@code someMethod6} 契约。
     *
     * @param intValue 整数值
     * @param string 字符串
     * @param longValue 长整型值
     */
    void someMethod6(
            Integer intValue,
            @NotBlank(message = "string must not be blank") String string,
            @NotNull(message = "longValue must not be null") Long longValue);

    /**
     * 测试服务的 {@code someMethod7} 契约。
     *
     * @param baseParam 基础参数
     */
    void someMethod7(@NotNull BaseParam<Param> baseParam);

    @interface Test2 {}

    class BaseParam<T> {

        /** 由 {@link #setBody} 更新，{@link #getBody} 读取。 */
        @Valid
        @NotNull(message = "body must not be null")
        private T body;

        /**
         * 读取消息体。
         *
         * @return 消息体
         */
        public T getBody() {
            return body;
        }

        /**
         * 设置消息体。
         *
         * @param body 消息体
         */
        public void setBody(T body) {
            this.body = body;
        }
    }

    class Param {

        /** 由 {@link #setName} 更新，{@link #getName} 读取。 */
        @NotNull(message = "name must not be null")
        private String name;

        /**
         * 读取名称。
         *
         * @return 名称
         */
        public String getName() {
            return name;
        }

        /**
         * 设置名称。
         *
         * @param name 名称
         */
        public void setName(String name) {
            this.name = name;
        }
    }
}
