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
package org.apache.dubbo.rpc.protocol.tri.rest.filter;

import org.apache.dubbo.common.extension.ExtensionScope;
import org.apache.dubbo.common.extension.SPI;

/**
 * Triple 协议调用的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 */
@SPI(scope = ExtensionScope.FRAMEWORK)
public interface RestExtensionAdapter<T> {

    /**
     * 实现 {@code accept} 时以扩展为输入，返回 {@code boolean} 类型的结果。
     *
     * @param extension 扩展
     * @return 条件是否成立
     */
    boolean accept(Object extension);

    /**
     * 实现 {@code adapt} 时以扩展为输入，返回 {@code RestFilter} 类型的结果。
     *
     * @param extension 扩展
     */
    RestFilter adapt(T extension);
}
