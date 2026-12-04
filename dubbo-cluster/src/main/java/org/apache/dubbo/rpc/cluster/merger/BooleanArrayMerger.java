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
package org.apache.dubbo.rpc.cluster.merger;

import org.apache.dubbo.common.utils.ArrayUtils;
import org.apache.dubbo.rpc.cluster.Merger;

/**
 * 在 Dubbo SPI 配置中以 {@code boolean} 登记到 {@link org.apache.dubbo.rpc.cluster.Merger}。
 * 所在模块负责多个调用结果的合并。
 */
public class BooleanArrayMerger implements Merger<boolean[]> {

    /**
     * {@code ArrayUtils.isEmpty(items)} 成立时返回 {@code new boolean[0]}。
     *
     * @see org.apache.dubbo.rpc.cluster.Merger#merge
     */
    @Override
    public boolean[] merge(boolean[]... items) {
        if (ArrayUtils.isEmpty(items)) {
            return new boolean[0];
        }
        int totalLen = 0;
        for (boolean[] array : items) {
            if (array != null) {
                totalLen += array.length;
            }
        }
        boolean[] result = new boolean[totalLen];
        int index = 0;
        for (boolean[] array : items) {
            if (array != null) {
                System.arraycopy(array, 0, result, index, array.length);
                index += array.length;
            }
        }
        return result;
    }
}
