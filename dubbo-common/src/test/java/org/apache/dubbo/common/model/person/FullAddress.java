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
 * 测试使用的 {@code FullAddress}，以 {@code Serializable} 作为协作契约。
 */
public class FullAddress implements Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 5163979984269419831L;

    /** 由 {@link #setCountryId} 更新，{@link #getCountryId} 读取。 */
    private String countryId;

    /** 由 {@link #setCountryName} 更新，{@link #getCountryName} 读取。 */
    private String countryName;

    /** 由 {@link #setProvinceName} 更新，{@link #getProvinceName} 读取。 */
    private String provinceName;

    /** 由 {@link #setCityId} 更新，{@link #getCityId} 读取。 */
    private String cityId;

    /** 由 {@link #setCityName} 更新，{@link #getCityName} 读取。 */
    private String cityName;

    /** 由 {@link #setStreetAddress} 更新，{@link #getStreetAddress} 读取。 */
    private String streetAddress;

    /** 由 {@link #setZipCode} 更新，{@link #getZipCode} 读取。 */
    private String zipCode;

    public FullAddress() {}

    /**
     * 构造时保存{@code countryId}、{@code countryName}、{@code provinceName}。
     */
    public FullAddress(String countryId, String provinceName, String cityId, String streetAddress, String zipCode) {
        this.countryId = countryId;
        this.countryName = countryId;
        this.provinceName = provinceName;
        this.cityId = cityId;
        this.cityName = cityId;
        this.streetAddress = streetAddress;
        this.zipCode = zipCode;
    }

    /**
     * 构造时保存{@code countryId}、{@code countryName}、{@code provinceName}。
     */
    public FullAddress(
            String countryId,
            String countryName,
            String provinceName,
            String cityId,
            String cityName,
            String streetAddress,
            String zipCode) {
        this.countryId = countryId;
        this.countryName = countryName;
        this.provinceName = provinceName;
        this.cityId = cityId;
        this.cityName = cityName;
        this.streetAddress = streetAddress;
        this.zipCode = zipCode;
    }

    /**
     * 返回字段 {@code countryId}。
     */
    public String getCountryId() {
        return countryId;
    }

    /**
     * 将 {@code countryId} 保存到字段 {@code countryId}。
     */
    public void setCountryId(String countryId) {
        this.countryId = countryId;
    }

    /**
     * 返回字段 {@code countryName}。
     */
    public String getCountryName() {
        return countryName;
    }

    /**
     * 将 {@code countryName} 保存到字段 {@code countryName}。
     */
    public void setCountryName(String countryName) {
        this.countryName = countryName;
    }

    /**
     * 返回字段 {@code provinceName}。
     */
    public String getProvinceName() {
        return provinceName;
    }

    /**
     * 将 {@code provinceName} 保存到字段 {@code provinceName}。
     */
    public void setProvinceName(String provinceName) {
        this.provinceName = provinceName;
    }

    /**
     * 返回字段 {@code cityId}。
     */
    public String getCityId() {
        return cityId;
    }

    /**
     * 将 {@code cityId} 保存到字段 {@code cityId}。
     */
    public void setCityId(String cityId) {
        this.cityId = cityId;
    }

    /**
     * 返回字段 {@code cityName}。
     */
    public String getCityName() {
        return cityName;
    }

    /**
     * 将 {@code cityName} 保存到字段 {@code cityName}。
     */
    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    /**
     * 返回字段 {@code streetAddress}。
     */
    public String getStreetAddress() {
        return streetAddress;
    }

    /**
     * 将 {@code streetAddress} 保存到字段 {@code streetAddress}。
     */
    public void setStreetAddress(String streetAddress) {
        this.streetAddress = streetAddress;
    }

    /**
     * 返回字段 {@code zipCode}。
     */
    public String getZipCode() {
        return zipCode;
    }

    /**
     * 将 {@code zipCode} 保存到字段 {@code zipCode}。
     */
    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((cityId == null) ? 0 : cityId.hashCode());
        result = prime * result + ((cityName == null) ? 0 : cityName.hashCode());
        result = prime * result + ((countryId == null) ? 0 : countryId.hashCode());
        result = prime * result + ((countryName == null) ? 0 : countryName.hashCode());
        result = prime * result + ((provinceName == null) ? 0 : provinceName.hashCode());
        result = prime * result + ((streetAddress == null) ? 0 : streetAddress.hashCode());
        result = prime * result + ((zipCode == null) ? 0 : zipCode.hashCode());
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
        FullAddress other = (FullAddress) obj;
        if (cityId == null) {
            if (other.cityId != null) return false;
        } else if (!cityId.equals(other.cityId)) return false;
        if (cityName == null) {
            if (other.cityName != null) return false;
        } else if (!cityName.equals(other.cityName)) return false;
        if (countryId == null) {
            if (other.countryId != null) return false;
        } else if (!countryId.equals(other.countryId)) return false;
        if (countryName == null) {
            if (other.countryName != null) return false;
        } else if (!countryName.equals(other.countryName)) return false;
        if (provinceName == null) {
            if (other.provinceName != null) return false;
        } else if (!provinceName.equals(other.provinceName)) return false;
        if (streetAddress == null) {
            if (other.streetAddress != null) return false;
        } else if (!streetAddress.equals(other.streetAddress)) return false;
        if (zipCode == null) {
            if (other.zipCode != null) return false;
        } else if (!zipCode.equals(other.zipCode)) return false;
        return true;
    }

    /**
     * 转换为字符串。相关处理委托给 {@code countryName.length}。
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (countryName != null && countryName.length() > 0) {
            sb.append(countryName);
        }
        if (provinceName != null && provinceName.length() > 0) {
            sb.append(' ');
            sb.append(provinceName);
        }
        if (cityName != null && cityName.length() > 0) {
            sb.append(' ');
            sb.append(cityName);
        }
        if (streetAddress != null && streetAddress.length() > 0) {
            sb.append(' ');
            sb.append(streetAddress);
        }
        return sb.toString();
    }
}
