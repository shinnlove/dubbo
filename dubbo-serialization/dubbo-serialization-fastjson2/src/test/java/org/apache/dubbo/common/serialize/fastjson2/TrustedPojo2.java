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
package org.apache.dubbo.common.serialize.fastjson2;

import java.io.Serializable;
import java.util.Objects;

/**
 * 测试使用的 {@code TrustedPojo2}，以 {@code Serializable} 作为协作契约。
 */
public class TrustedPojo2 implements Serializable {

    /** 测试使用的数据。 */
    private final double data;

    /**
     * 构造时保存数据。
     *
     * @param data 数据
     */
    public TrustedPojo2(double data) {
        this.data = data;
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == o} 成立时返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TrustedPojo2 that = (TrustedPojo2) o;
        return Objects.equals(data, that.data);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Objects.hash(data)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(data);
    }
}
