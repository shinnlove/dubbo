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
package org.apache.dubbo.common.beanutil;

import org.apache.dubbo.rpc.model.person.FullAddress;
import org.apache.dubbo.rpc.model.person.PersonStatus;
import org.apache.dubbo.rpc.model.person.Phone;

import java.io.Serializable;
import java.util.Collection;
import java.util.Date;
import java.util.Map;

/**
 * 测试使用的 {@code Bean}，以 {@code Serializable} 作为协作契约。
 */
public class Bean implements Serializable {

    /** 由 {@link #setType} 更新，{@link #getType} 读取。 */
    private Class<?> type;

    /** 由 {@link #setStatus} 更新，{@link #getStatus} 读取。 */
    private PersonStatus status;

    /** 由 {@link #setDate} 更新，{@link #getDate} 读取。 */
    private Date date;

    /** 由 {@link #setArray} 更新，{@link #getArray} 读取。 */
    private Phone[] array;

    /** 由 {@link #setCollection} 更新，{@link #getCollection} 读取。 */
    private Collection<Phone> collection;

    /** 由 {@link #setAddresses} 更新，{@link #getAddresses} 读取。 */
    private Map<String, FullAddress> addresses;

    /**
     * 读取类型。
     *
     * @return 类型
     */
    public Class<?> getType() {
        return type;
    }

    /**
     * 设置类型。
     *
     * @param type 类型
     */
    public void setType(Class<?> type) {
        this.type = type;
    }

    /**
     * 读取状态。
     *
     * @return 状态
     */
    public PersonStatus getStatus() {
        return status;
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
     * 返回字段 {@code date}。
     */
    public Date getDate() {
        return date;
    }

    /**
     * 将 {@code date} 保存到字段 {@code date}。
     */
    public void setDate(Date date) {
        this.date = date;
    }

    /**
     * 读取数组。
     *
     * @return 数组
     */
    public Phone[] getArray() {
        return array;
    }

    /**
     * 设置数组。
     *
     * @param array 数组
     */
    public void setArray(Phone[] array) {
        this.array = array;
    }

    /**
     * 读取集合。
     *
     * @return 集合
     */
    public Collection<Phone> getCollection() {
        return collection;
    }

    /**
     * 设置集合。
     *
     * @param collection 集合
     */
    public void setCollection(Collection<Phone> collection) {
        this.collection = collection;
    }

    /**
     * 读取地址集合。
     *
     * @return 地址集合
     */
    public Map<String, FullAddress> getAddresses() {
        return addresses;
    }

    /**
     * 设置地址集合。
     *
     * @param addresses 地址集合
     */
    public void setAddresses(Map<String, FullAddress> addresses) {
        this.addresses = addresses;
    }
}
