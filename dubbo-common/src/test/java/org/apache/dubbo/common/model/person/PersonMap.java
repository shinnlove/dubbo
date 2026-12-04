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
package org.apache.dubbo.common.model.person;

import java.util.HashMap;

/**
 * 测试使用的 {@code PersonMap}，以 {@code HashMap} 作为协作契约。
 */
public class PersonMap extends HashMap<String, String> {

    private static final String ID = "1";
    private static final String NAME = "hand";

    /** 由 {@link #setPersonId} 更新的状态。 */
    String personId;

    /** 由 {@link #setPersonName} 更新的状态。 */
    String personName;

    /**
     * 结果取自 {@code get(ID)}。
     */
    public String getPersonId() {
        return get(ID);
    }

    /**
     * 将 {@code personId} 保存到字段 {@code personId}。
     */
    public void setPersonId(String personId) {
        this.personId = personId;
    }

    /**
     * 结果取自 {@code get(NAME)}。
     */
    public String getPersonName() {
        return get(NAME);
    }

    /**
     * 将 {@code personName} 保存到字段 {@code personName}。
     */
    public void setPersonName(String personName) {
        this.personName = personName;
    }
}
