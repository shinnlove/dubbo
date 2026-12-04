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
package org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.service;

import javax.ws.rs.BeanParam;
import javax.ws.rs.PathParam;
import javax.ws.rs.QueryParam;

public class User {

    /** 由 {@link #setId} 更新，{@link #getId} 读取。 */
    @PathParam("id")
    private Long id;

    /** 由 {@link #setName} 更新，{@link #getName} 读取。 */
    @QueryParam("name")
    private String name;

    /** 由 {@link #setOwner} 更新，{@link #getOwner} 读取。 */
    @BeanParam
    private User owner;

    /** 由 {@link #setForm} 更新，{@link #getForm} 读取。 */
    @BeanParam
    private UserForm form;

    /**
     * 读取标识。
     *
     * @return 标识
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置标识。
     *
     * @param id 标识
     */
    public void setId(Long id) {
        this.id = id;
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

    /**
     * 返回字段 {@code owner}。
     */
    public User getOwner() {
        return owner;
    }

    /**
     * 将 {@code owner} 保存到字段 {@code owner}。
     */
    public void setOwner(User owner) {
        this.owner = owner;
    }

    /**
     * 返回字段 {@code form}。
     */
    public UserForm getForm() {
        return form;
    }

    /**
     * 将 {@code form} 保存到字段 {@code form}。
     */
    public void setForm(UserForm form) {
        this.form = form;
    }
}
