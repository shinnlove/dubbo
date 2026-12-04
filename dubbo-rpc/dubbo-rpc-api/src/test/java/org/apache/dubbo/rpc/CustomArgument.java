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
package org.apache.dubbo.rpc;

import org.apache.dubbo.rpc.support.Type;

import java.io.Serializable;

/**
 * 测试使用的 {@code CustomArgument}，以 {@code Serializable} 作为协作契约。
 */
@SuppressWarnings("serial")
public class CustomArgument implements Serializable {

    /** 由 {@link #setType} 更新，{@link #getType} 读取。 */
    Type type;

    /** 由 {@link #setName} 更新，{@link #getName} 读取。 */
    String name;

    public CustomArgument() {}

    /**
     * 构造时保存类型、名称。
     *
     * @param type 类型
     * @param name 名称
     */
    public CustomArgument(Type type, String name) {
        super();
        this.type = type;
        this.name = name;
    }

    /**
     * 读取类型。
     *
     * @return 类型
     */
    public Type getType() {
        return type;
    }

    /**
     * 设置类型。
     *
     * @param type 类型
     */
    public void setType(Type type) {
        this.type = type;
    }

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
