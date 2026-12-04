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

public class TestObjectB {
    /** 由 {@link #setInnerA} 更新，{@link #getInnerA} 读取。 */
    private Inner innerA;

    /** 由 {@link #setInnerB} 更新，{@link #getInnerB} 读取。 */
    private Inner innerB;

    /**
     * 返回字段 {@code innerA}。
     */
    public Inner getInnerA() {
        return innerA;
    }

    /**
     * 将 {@code innerA} 保存到字段 {@code innerA}。
     */
    public void setInnerA(Inner innerA) {
        this.innerA = innerA;
    }

    /**
     * 返回字段 {@code innerB}。
     */
    public Inner getInnerB() {
        return innerB;
    }

    /**
     * 将 {@code innerB} 保存到字段 {@code innerB}。
     */
    public void setInnerB(Inner innerB) {
        this.innerB = innerB;
    }

    public static class Inner {
        /** 由 {@link #setName} 更新，{@link #getName} 读取。 */
        private String name;

        /**
         * 读取名称。
         *
         * @return 名称
         */
        public String getName() {
            return name;
        }

        /**
         * 设置名称。
         *
         * @param name 名称
         */
        public void setName(String name) {
            this.name = name;
        }
    }
}
