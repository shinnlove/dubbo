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
package org.apache.dubbo.common.convert;

import static java.lang.Integer.valueOf;
import static org.apache.dubbo.common.utils.StringUtils.isNotEmpty;

/**
 * 在 Dubbo SPI 配置中以 {@code string-to-integer} 登记到 {@link org.apache.dubbo.common.convert.Converter}。
 * 所在模块负责配置值类型转换。
 *
 * The class to convert {@link String} to {@link Integer}
 *
 * @since 2.7.6
 */
public class StringToIntegerConverter implements StringConverter<Integer> {

    /**
     * 返回路径中使用 {@code isNotEmpty(source) ? valueOf(source) : null} 作为结果。
     *
     * @param source 来源
     * @see org.apache.dubbo.common.convert.Converter#convert
     */
    @Override
    public Integer convert(String source) {
        return isNotEmpty(source) ? valueOf(source) : null;
    }

    /**
     * 读取优先级。
     *
     * @see org.apache.dubbo.common.lang.Prioritized#getPriority
     */
    @Override
    public int getPriority() {
        return NORMAL_PRIORITY;
    }
}
