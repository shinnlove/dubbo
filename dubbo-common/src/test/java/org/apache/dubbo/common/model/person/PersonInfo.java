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
import java.util.List;

/**
 * 测试使用的 {@code PersonInfo}，以 {@code Serializable} 作为协作契约。
 */
public class PersonInfo implements Serializable {
    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 7443011149612231882L;

    /** 由 {@link #setPhones} 更新，{@link #getPhones} 读取。 */
    List<Phone> phones;

    /** 由 {@link #setFax} 更新，{@link #getFax} 读取。 */
    Phone fax;

    /** 由 {@link #setFullAddress} 更新，{@link #getFullAddress} 读取。 */
    FullAddress fullAddress;

    /** 由 {@link #setMobileNo} 更新，{@link #getMobileNo} 读取。 */
    String mobileNo;

    /** 由 {@link #setName} 更新，{@link #getName} 读取。 */
    String name;

    /** 由 {@link #setMale} 更新，{@link #isMale} 读取。 */
    boolean male;

    /** 由 {@link #setFemale} 更新，{@link #isFemale} 读取。 */
    boolean female;

    /** 由 {@link #setDepartment} 更新，{@link #getDepartment} 读取。 */
    String department;

    /** 由 {@link #setJobTitle} 更新，{@link #getJobTitle} 读取。 */
    String jobTitle;

    /** 由 {@link #setHomepageUrl} 更新，{@link #getHomepageUrl} 读取。 */
    String homepageUrl;

    /**
     * 返回字段 {@code phones}。
     */
    public List<Phone> getPhones() {
        return phones;
    }

    /**
     * 将 {@code phones} 保存到字段 {@code phones}。
     */
    public void setPhones(List<Phone> phones) {
        this.phones = phones;
    }

    /**
     * 返回字段 {@code male}。
     *
     * @return 条件是否成立
     */
    public boolean isMale() {
        return male;
    }

    /**
     * 将 {@code male} 保存到字段 {@code male}。
     */
    public void setMale(boolean male) {
        this.male = male;
    }

    /**
     * 返回字段 {@code female}。
     *
     * @return 条件是否成立
     */
    public boolean isFemale() {
        return female;
    }

    /**
     * 将 {@code female} 保存到字段 {@code female}。
     */
    public void setFemale(boolean female) {
        this.female = female;
    }

    /**
     * 返回字段 {@code department}。
     */
    public String getDepartment() {
        return department;
    }

    /**
     * 将 {@code department} 保存到字段 {@code department}。
     */
    public void setDepartment(String department) {
        this.department = department;
    }

    /**
     * 返回字段 {@code fax}。
     */
    public Phone getFax() {
        return fax;
    }

    /**
     * 将 {@code fax} 保存到字段 {@code fax}。
     */
    public void setFax(Phone fax) {
        this.fax = fax;
    }

    /**
     * 读取完整地址。
     *
     * @return 完整地址
     */
    public FullAddress getFullAddress() {
        return fullAddress;
    }

    /**
     * 设置完整地址。
     *
     * @param fullAddress 完整地址
     */
    public void setFullAddress(FullAddress fullAddress) {
        this.fullAddress = fullAddress;
    }

    /**
     * 返回字段 {@code homepageUrl}。
     */
    public String getHomepageUrl() {
        return homepageUrl;
    }

    /**
     * 将 {@code homepageUrl} 保存到字段 {@code homepageUrl}。
     */
    public void setHomepageUrl(String homepageUrl) {
        this.homepageUrl = homepageUrl;
    }

    /**
     * 返回字段 {@code jobTitle}。
     */
    public String getJobTitle() {
        return jobTitle;
    }

    /**
     * 将 {@code jobTitle} 保存到字段 {@code jobTitle}。
     */
    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    /**
     * 返回字段 {@code mobileNo}。
     */
    public String getMobileNo() {
        return mobileNo;
    }

    /**
     * 将 {@code mobileNo} 保存到字段 {@code mobileNo}。
     */
    public void setMobileNo(String mobileNo) {
        this.mobileNo = mobileNo;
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
     * 返回对象的散列值，供哈希集合定位条目。
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((department == null) ? 0 : department.hashCode());
        result = prime * result + ((fax == null) ? 0 : fax.hashCode());
        result = prime * result + (female ? 1231 : 1237);
        result = prime * result + ((fullAddress == null) ? 0 : fullAddress.hashCode());
        result = prime * result + ((homepageUrl == null) ? 0 : homepageUrl.hashCode());
        result = prime * result + ((jobTitle == null) ? 0 : jobTitle.hashCode());
        result = prime * result + (male ? 1231 : 1237);
        result = prime * result + ((mobileNo == null) ? 0 : mobileNo.hashCode());
        result = prime * result + ((name == null) ? 0 : name.hashCode());
        result = prime * result + ((phones == null) ? 0 : phones.hashCode());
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
        PersonInfo other = (PersonInfo) obj;
        if (department == null) {
            if (other.department != null) return false;
        } else if (!department.equals(other.department)) return false;
        if (fax == null) {
            if (other.fax != null) return false;
        } else if (!fax.equals(other.fax)) return false;
        if (female != other.female) return false;
        if (fullAddress == null) {
            if (other.fullAddress != null) return false;
        } else if (!fullAddress.equals(other.fullAddress)) return false;
        if (homepageUrl == null) {
            if (other.homepageUrl != null) return false;
        } else if (!homepageUrl.equals(other.homepageUrl)) return false;
        if (jobTitle == null) {
            if (other.jobTitle != null) return false;
        } else if (!jobTitle.equals(other.jobTitle)) return false;
        if (male != other.male) return false;
        if (mobileNo == null) {
            if (other.mobileNo != null) return false;
        } else if (!mobileNo.equals(other.mobileNo)) return false;
        if (name == null) {
            if (other.name != null) return false;
        } else if (!name.equals(other.name)) return false;
        if (phones == null) {
            if (other.phones != null) return false;
        } else if (!phones.equals(other.phones)) return false;
        return true;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "PersonInfo [phones=" + phones + ", fax=" + fax + ", fullAddress=" + fullAddress
                + ", mobileNo=" + mobileNo + ", name=" + name + ", male=" + male + ", female="
                + female + ", department=" + department + ", jobTitle=" + jobTitle
                + ", homepageUrl=" + homepageUrl + "]";
    }
}
