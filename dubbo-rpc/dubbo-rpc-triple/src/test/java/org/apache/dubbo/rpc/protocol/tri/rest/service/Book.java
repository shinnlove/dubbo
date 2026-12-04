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
package org.apache.dubbo.rpc.protocol.tri.rest.service;

import java.util.Date;
import java.util.Objects;

public class Book {

    /** 由 {@link #setName} 更新，{@link #getName} 读取。 */
    private String name;

    /** 由 {@link #setPrice} 更新，{@link #getPrice} 读取。 */
    private int price;

    /** 由 {@link #setPublishDate} 更新，{@link #getPublishDate} 读取。 */
    private Date publishDate;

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
     * 返回字段 {@code price}。
     */
    public int getPrice() {
        return price;
    }

    /**
     * 将 {@code price} 保存到字段 {@code price}。
     */
    public void setPrice(int price) {
        this.price = price;
    }

    /**
     * 返回字段 {@code publishDate}。
     */
    public Date getPublishDate() {
        return publishDate;
    }

    /**
     * 将 {@code publishDate} 保存到字段 {@code publishDate}。
     */
    public void setPublishDate(Date publishDate) {
        this.publishDate = publishDate;
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == o} 成立时返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o instanceof Book) {
            Book book = (Book) o;
            return price == book.price
                    && Objects.equals(name, book.name)
                    && Objects.equals(publishDate, book.publishDate);
        }
        return false;
    }
}
