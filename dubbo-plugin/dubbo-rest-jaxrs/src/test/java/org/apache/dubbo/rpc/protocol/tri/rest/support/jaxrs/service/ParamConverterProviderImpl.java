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
package org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.service;

import org.apache.dubbo.common.utils.StringUtils;

import javax.ws.rs.ext.ParamConverter;
import javax.ws.rs.ext.ParamConverterProvider;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;

/**
 * 测试使用的 {@code ParamConverterProviderImpl}，以 {@code ParamConverterProvider} 作为协作契约。
 */
public class ParamConverterProviderImpl implements ParamConverterProvider {

    /**
     * 读取转换器。
     * {@code rawType.isAssignableFrom(User.class)} 成立时返回 {@code (ParamConverter<T>) new UserParamConverter()}。
     *
     * @param rawType 原始内容类型
     * @param genericType 泛化调用标记类型
     * @param annotations 注解集合
     * @return 转换器
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> ParamConverter<T> getConverter(Class<T> rawType, Type genericType, Annotation[] annotations) {
        if (rawType.isAssignableFrom(User.class)) {
            return (ParamConverter<T>) new UserParamConverter();
        }
        return null;
    }

    /**
     * 测试使用的 {@code UserParamConverter}，以 {@code ParamConverter} 作为协作契约。
     */
    static final class UserParamConverter implements ParamConverter<User> {
        /**
         * 相关处理委托给 {@code user.setId}。
         *
         * @param value 值
         */
        @Override
        public User fromString(String value) {
            String[] arr = StringUtils.tokenize(value, ',');
            User user = new User();
            if (arr.length > 1) {
                user.setId(Long.valueOf(arr[0]));
                user.setName(arr[1]);
            }
            return user;
        }

        /**
         * 转换为字符串。相关处理委托给 {@code user.getId}。
         */
        @Override
        public String toString(User user) {
            return "User{" + "id=" + user.getId() + ", name='" + user.getName() + "\"}";
        }
    }
}
