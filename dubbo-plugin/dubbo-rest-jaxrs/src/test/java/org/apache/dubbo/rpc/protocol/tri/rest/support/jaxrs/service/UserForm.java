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

import javax.ws.rs.FormParam;
import javax.ws.rs.HeaderParam;

public class UserForm {

    /** 由 {@link #setFirstName} 更新，{@link #getFirstName} 读取。 */
    @FormParam("first")
    String firstName;

    /** 由 {@link #setLastName} 更新，{@link #getLastName} 读取。 */
    @FormParam("last")
    String lastName;

    /** 由 {@link #setContentType} 更新，{@link #getContentType} 读取。 */
    @HeaderParam("Content-Type")
    String contentType;

    /**
     * 读取首项名称。
     *
     * @return 首项名称
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * 设置首项名称。
     *
     * @param firstName 首项名称
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * 读取末项名称。
     *
     * @return 末项名称
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * 设置末项名称。
     *
     * @param lastName 末项名称
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * 读取内容类型。
     *
     * @return 内容类型
     */
    public String getContentType() {
        return contentType;
    }

    /**
     * 设置内容类型。
     *
     * @param contentType 内容类型
     */
    public void setContentType(String contentType) {
        this.contentType = contentType;
    }
}
