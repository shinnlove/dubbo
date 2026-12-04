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
package com.alibaba.dubbo.rpc.service;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.rpc.service.GenericService}。
 */
@Deprecated
public interface GenericService extends org.apache.dubbo.rpc.service.GenericService {

    /**
     * 实现 {@code $invoke} 时以方法、方法的形参类型数组为输入，返回 {@code Object} 类型的结果。
     *
     * @param method 方法
     * @param parameterTypes 方法的形参类型数组
     * @param args 实参数组
     * @see org.apache.dubbo.rpc.service.GenericService#$invoke
     */
    @Override
    Object $invoke(String method, String[] parameterTypes, Object[] args) throws GenericException;
}
