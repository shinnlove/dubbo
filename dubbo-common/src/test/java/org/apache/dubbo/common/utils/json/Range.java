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
package org.apache.dubbo.common.utils.json;

// public record Range(Integer left, Integer right) {
//    public Integer sum() {
//        return left + right;
//    }
// }

public class Range {
    /** 测试使用的左侧值。 */
    private Integer left;

    /** 测试使用的右侧值。 */
    private Integer right;

    /**
     * 构造时保存左侧值、右侧值。
     *
     * @param left 左侧值
     * @param right 右侧值
     */
    public Range(Integer left, Integer right) {
        this.left = left;
        this.right = right;
    }

    /**
     * 返回路径中使用 {@code left + right} 作为结果。
     */
    public Integer sum() {
        return left + right;
    }
}
