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
package org.apache.dubbo.metadata.definition.common;

import java.util.HashMap;

/**
 * 测试使用的 {@code ClassExtendsMap}，以 {@code HashMap} 作为协作契约。
 */
public class ClassExtendsMap extends HashMap<String, Object> {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 5108356684263812575L;

    /** 保存 {@link #getResultMap} 返回的值。 */
    private ClassExtendsMap resultMap;

    public ClassExtendsMap() {}

    /**
     * 读取结果映射表。
     *
     * @return 结果映射表
     */
    public ClassExtendsMap getResultMap() {
        return resultMap;
    }
}
