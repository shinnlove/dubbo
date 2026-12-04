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

import java.io.Serializable;

/**
 * 测试使用的 {@code BigPerson}，以 {@code Serializable} 作为协作契约。
 */
public class BigPerson implements Serializable {
    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 1L;

    /** 由 {@link #setPersonId} 更新，{@link #getPersonId} 读取。 */
    String personId;

    /** 由 {@link #setLoginName} 更新，{@link #getLoginName} 读取。 */
    String loginName;

    /** 由 {@link #setStatus} 更新，{@link #getStatus} 读取。 */
    PersonStatus status;

    /** 由 {@link #setEmail} 更新，{@link #getEmail} 读取。 */
    String email;

    /** 由 {@link #setPersonName} 更新，{@link #getPersonName} 读取。 */
    String personName;

    /** 由 {@link #setInfoProfile} 更新，{@link #getInfoProfile} 读取。 */
    PersonInfo infoProfile;

    public BigPerson() {}

    /**
     * 构造时保存{@code personId}。
     *
     * @param id 标识
     */
    public BigPerson(String id) {
        this.personId = id;
    }

    /**
     * 返回字段 {@code personId}。
     */
    public String getPersonId() {
        return personId;
    }

    /**
     * 将 {@code personId} 保存到字段 {@code personId}。
     */
    public void setPersonId(String personId) {
        this.personId = personId;
    }

    /**
     * 返回字段 {@code infoProfile}。
     */
    public PersonInfo getInfoProfile() {
        return infoProfile;
    }

    /**
     * 将 {@code infoProfile} 保存到字段 {@code infoProfile}。
     */
    public void setInfoProfile(PersonInfo infoProfile) {
        this.infoProfile = infoProfile;
    }

    /**
     * 返回字段 {@code email}。
     */
    public String getEmail() {
        return this.email;
    }

    /**
     * 将 {@code email} 保存到字段 {@code email}。
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * 返回字段 {@code loginName}。
     */
    public String getLoginName() {
        return this.loginName;
    }

    /**
     * 将 {@code loginName} 保存到字段 {@code loginName}。
     */
    public void setLoginName(String loginName) {
        this.loginName = loginName;
    }

    /**
     * 读取状态。
     *
     * @return 状态
     */
    public PersonStatus getStatus() {
        return this.status;
    }

    /**
     * 设置状态。
     *
     * @param status 状态
     */
    public void setStatus(PersonStatus status) {
        this.status = status;
    }

    /**
     * 返回字段 {@code personName}。
     */
    public String getPersonName() {
        return personName;
    }

    /**
     * 将 {@code personName} 保存到字段 {@code personName}。
     */
    public void setPersonName(String personName) {
        this.personName = personName;
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((email == null) ? 0 : email.hashCode());
        result = prime * result + ((infoProfile == null) ? 0 : infoProfile.hashCode());
        result = prime * result + ((loginName == null) ? 0 : loginName.hashCode());
        result = prime * result + ((personName == null) ? 0 : personName.hashCode());
        result = prime * result + ((personId == null) ? 0 : personId.hashCode());
        result = prime * result + ((status == null) ? 0 : status.hashCode());
        return result;
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == obj} 成立时返回 {@code true}。
     *
     * @param obj 对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (getClass() != obj.getClass()) return false;
        BigPerson other = (BigPerson) obj;
        if (email == null) {
            if (other.email != null) return false;
        } else if (!email.equals(other.email)) return false;
        if (infoProfile == null) {
            if (other.infoProfile != null) return false;
        } else if (!infoProfile.equals(other.infoProfile)) return false;
        if (loginName == null) {
            if (other.loginName != null) return false;
        } else if (!loginName.equals(other.loginName)) return false;
        if (personName == null) {
            if (other.personName != null) return false;
        } else if (!personName.equals(other.personName)) return false;
        if (personId == null) {
            if (other.personId != null) return false;
        } else if (!personId.equals(other.personId)) return false;
        if (status != other.status) return false;
        return true;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "BigPerson [personId=" + personId + ", loginName=" + loginName + ", status="
                + status + ", email=" + email + ", personName=" + personName + ", infoProfile="
                + infoProfile + "]";
    }
}
