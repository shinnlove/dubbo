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
package org.apache.dubbo.metadata.tools;

import java.io.Serializable;

/**
 * 测试使用的 {@code Ancestor}，以 {@code Serializable} 作为协作契约。
 */
public class Ancestor implements Serializable {

    /** 由 {@code setZ} 更新，{@code isZ} 读取。 */
    private boolean z;

    /**
     * 返回字段 {@code z}。
     *
     * @return 条件是否成立
     */
    public boolean isZ() {
        return z;
    }

    /**
     * 将 {@code z} 保存到字段 {@code z}。
     */
    public void setZ(boolean z) {
        this.z = z;
    }
}
