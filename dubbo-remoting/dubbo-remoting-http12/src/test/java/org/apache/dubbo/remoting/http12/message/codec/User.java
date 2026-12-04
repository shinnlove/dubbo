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
package org.apache.dubbo.remoting.http12.message.codec;

import javax.xml.bind.annotation.XmlRootElement;

import java.io.Serializable;

/**
 * 测试使用的 {@code User}，以 {@code Serializable} 作为协作契约。
 */
@XmlRootElement
public class User implements Serializable {

    /** 由 {@link #setUsername} 更新，{@link #getUsername} 读取。 */
    private String username;

    /** 由 {@link #setLocation} 更新，{@link #getLocation} 读取。 */
    private String location;

    public User() {}

    /**
     * 构造时保存{@code username}、{@code location}。
     */
    public User(String username, String location) {
        this.username = username;
        this.location = location;
    }

    /**
     * 返回字段 {@code username}。
     */
    public String getUsername() {
        return username;
    }

    /**
     * 将 {@code username} 保存到字段 {@code username}。
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * 返回字段 {@code location}。
     */
    public String getLocation() {
        return location;
    }

    /**
     * 将 {@code location} 保存到字段 {@code location}。
     */
    public void setLocation(String location) {
        this.location = location;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "User{" + "username='" + username + '\'' + ", location='" + location + '\'' + '}';
    }
}
