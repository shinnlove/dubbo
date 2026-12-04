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
package org.apache.dubbo.common.url.component;

import java.io.Serializable;
import java.util.BitSet;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Dubbo URL 参数模型中的 {@code URLPlainParam}。
 * 承接 {@link org.apache.dubbo.common.url.component.URLParam} 的约定。
 *
 * Act like URLParam, will not use DynamicParamTable to compress parameters,
 * which can support serializer serialization and deserialization.
 * DynamicParamTable is environment hard related.
 */
public class URLPlainParam extends URLParam implements Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 4722019979665434393L;

    /**
     * 使用键、值、{@code extraParams} 创建 {@code URLPlainParam}。
     *
     * @param key 键
     * @param value 值
     * @param methodParameters 方法参数集合
     * @param rawParam 原始内容参数
     */
    protected URLPlainParam(
            BitSet key,
            int[] value,
            Map<String, String> extraParams,
            Map<String, Map<String, String>> methodParameters,
            String rawParam) {
        super(key, value, extraParams, methodParameters, rawParam);
        this.enableCompressed = false;
    }

    /**
     * 相关处理委托给 {@code urlParam.getParameters}。
     *
     * @param urlParam URL参数
     */
    public static URLPlainParam toURLPlainParam(URLParam urlParam) {
        Map<String, String> params = Collections.unmodifiableMap(new HashMap<>(urlParam.getParameters()));
        return new URLPlainParam(
                new BitSet(), new int[0], params, urlParam.getMethodParameters(), urlParam.getRawParam());
    }
}
