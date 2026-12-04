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
package org.apache.dubbo.common.url.component.param;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Dubbo URL 参数模型中的 {@code FixedParamValue}。
 * 承接 {@link org.apache.dubbo.common.url.component.param.ParamValue} 的约定。
 *
 * In lower case
 */
public class FixedParamValue implements ParamValue {
    /** 多个值。 */
    private final String[] values;

    /** {@code val2Index}的索引，映射类型为 {@code Map<String, Integer>}。 */
    private final Map<String, Integer> val2Index;

    /**
     * 构造时保存多个值。
     *
     * @param values 多个值
     */
    public FixedParamValue(String... values) {
        if (values.length == 0) {
            throw new IllegalArgumentException("the array size of values should be larger than 0");
        }
        this.values = values;
        Map<String, Integer> valueMap = new HashMap<>(values.length);
        for (int i = 0; i < values.length; i++) {
            if (values[i] != null) {
                valueMap.put(values[i].toLowerCase(Locale.ROOT), i);
            }
        }
        val2Index = Collections.unmodifiableMap(valueMap);
    }

    /**
     * 返回路径中使用 {@code values[n]} 作为结果。
     *
     * DEFAULT value will be returned if n = 0
     * @param n
     * @see org.apache.dubbo.common.url.component.param.ParamValue#getN
     */
    @Override
    public String getN(int n) {
        return values[n];
    }

    /**
     * 读取下标。偏移量为空时抛出 {@code IllegalArgumentException}。
     *
     * @param value 值
     * @see org.apache.dubbo.common.url.component.param.ParamValue#getIndex
     */
    @Override
    public int getIndex(String value) {
        Integer offset = val2Index.get(value.toLowerCase(Locale.ROOT));
        if (offset == null) {
            throw new IllegalArgumentException("unrecognized value " + value
                    + " , please check if value is illegal. " + "Permitted values: "
                    + Arrays.asList(values));
        }
        return offset;
    }
}
