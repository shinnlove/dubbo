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
package org.apache.dubbo.config.spring6.utils;

import java.io.Serializable;

/**
 * 测试使用的 {@code HelloRequest}，以 {@link org.apache.dubbo.config.spring6.utils.HelloRequestSuper} 作为协作契约。
 */
public class HelloRequest extends HelloRequestSuper implements Serializable {
    /** 由 {@link #setPerson} 更新，{@link #getPerson} 读取。 */
    private Person person;

    /**
     * 构造时保存{@code person}。
     */
    public HelloRequest(Person person) {
        this.person = person;
    }

    /**
     * 返回字段 {@code person}。
     */
    public Person getPerson() {
        return person;
    }

    /**
     * 将 {@code person} 保存到字段 {@code person}。
     */
    public void setPerson(Person person) {
        this.person = person;
    }
}
