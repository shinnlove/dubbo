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
 * 测试使用的 {@code Phone}，以 {@code Serializable} 作为协作契约。
 */
public class Phone implements Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 4399060521859707703L;

    /** 由 {@link #setCountry} 更新，{@link #getCountry} 读取。 */
    private String country;

    /** 由 {@link #setArea} 更新，{@link #getArea} 读取。 */
    private String area;

    /** 由 {@link #setNumber} 更新，{@link #getNumber} 读取。 */
    private String number;

    /** 由 {@link #setExtensionNumber} 更新，{@link #getExtensionNumber} 读取。 */
    private String extensionNumber;

    public Phone() {}

    /**
     * 构造时保存{@code country}、{@code area}、数值。
     *
     * @param number 数值
     * @param extensionNumber 扩展数值
     */
    public Phone(String country, String area, String number, String extensionNumber) {
        this.country = country;
        this.area = area;
        this.number = number;
        this.extensionNumber = extensionNumber;
    }

    /**
     * 返回字段 {@code country}。
     */
    public String getCountry() {
        return country;
    }

    /**
     * 将 {@code country} 保存到字段 {@code country}。
     */
    public void setCountry(String country) {
        this.country = country;
    }

    /**
     * 返回字段 {@code area}。
     */
    public String getArea() {
        return area;
    }

    /**
     * 将 {@code area} 保存到字段 {@code area}。
     */
    public void setArea(String area) {
        this.area = area;
    }

    /**
     * 读取数值。
     *
     * @return 数值
     */
    public String getNumber() {
        return number;
    }

    /**
     * 设置数值。
     *
     * @param number 数值
     */
    public void setNumber(String number) {
        this.number = number;
    }

    /**
     * 读取扩展数值。
     *
     * @return 扩展数值
     */
    public String getExtensionNumber() {
        return extensionNumber;
    }

    /**
     * 设置扩展数值。
     *
     * @param extensionNumber 扩展数值
     */
    public void setExtensionNumber(String extensionNumber) {
        this.extensionNumber = extensionNumber;
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((area == null) ? 0 : area.hashCode());
        result = prime * result + ((country == null) ? 0 : country.hashCode());
        result = prime * result + ((extensionNumber == null) ? 0 : extensionNumber.hashCode());
        result = prime * result + ((number == null) ? 0 : number.hashCode());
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
        Phone other = (Phone) obj;
        if (area == null) {
            if (other.area != null) return false;
        } else if (!area.equals(other.area)) return false;
        if (country == null) {
            if (other.country != null) return false;
        } else if (!country.equals(other.country)) return false;
        if (extensionNumber == null) {
            if (other.extensionNumber != null) return false;
        } else if (!extensionNumber.equals(other.extensionNumber)) return false;
        if (number == null) {
            if (other.number != null) return false;
        } else if (!number.equals(other.number)) return false;
        return true;
    }

    /**
     * 转换为字符串。相关处理委托给 {@code country.length}。
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (country != null && country.length() > 0) {
            sb.append(country);
            sb.append('-');
        }
        if (area != null && area.length() > 0) {
            sb.append(area);
            sb.append('-');
        }
        if (number != null && number.length() > 0) {
            sb.append(number);
        }
        if (extensionNumber != null && extensionNumber.length() > 0) {
            sb.append('-');
            sb.append(extensionNumber);
        }
        return sb.toString();
    }
}
