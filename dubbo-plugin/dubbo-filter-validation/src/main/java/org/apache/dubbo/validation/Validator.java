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
package org.apache.dubbo.validation;

/**
 * 方法参数校验的接口。调用方可通过 {@code validate} 使用这一契约。
 *
 * Instance of validator class is an extension to perform validation on method input parameter before the actual method invocation.
 *
 */
public interface Validator {

    /**
     * 实现 {@code validate} 时以方法名、方法的形参类型数组为输入。
     *
     * @param methodName 方法名
     * @param parameterTypes 方法的形参类型数组
     * @param arguments 实参数组
     */
    void validate(String methodName, Class<?>[] parameterTypes, Object[] arguments) throws Exception;

    /**
     * 判断支持工具条件是否成立。
     *
     * @return 条件是否成立
     */
    boolean isSupport();
}
