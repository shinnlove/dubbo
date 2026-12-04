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
package com.alibaba.dubbo.container.page;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 保存com.alibaba.dubbo.container.page所需的{@code navigation}、{@code title}、{@code columns}。
 */
public class Page {

    /** 保存 {@link #getNavigation} 返回的值。 */
    private final String navigation;

    /** 保存 {@link #getTitle} 返回的值。 */
    private final String title;

    /** 保存 {@link #getColumns} 返回的值。 */
    private final List<String> columns;

    /** 保存 {@link #stringToList} 返回的值。 */
    private final List<List<String>> rows;

    /**
     * 沿用本类的构造流程，以 {@code navigation, (String) null, (String[]) null, (List<List<String>>) null} 作为委托参数。
     */
    public Page(String navigation) {
        this(navigation, (String) null, (String[]) null, (List<List<String>>) null);
    }

    /**
     * 将初始化委托给另一构造重载。
     */
    public Page(String navigation, String title, String column, String row) {
        this(
                navigation,
                title,
                column == null ? null : Arrays.asList(new String[] {column}),
                row == null ? null : stringToList(row));
    }

    /**
     * 沿用本类的构造流程，以 {@code navigation, title, columns == null ? null : Arrays.asList(columns), rows} 作为委托参数。
     */
    public Page(String navigation, String title, String[] columns, List<List<String>> rows) {
        this(navigation, title, columns == null ? null : Arrays.asList(columns), rows);
    }

    /**
     * 构造时保存{@code navigation}、{@code title}、{@code columns}。
     */
    public Page(String navigation, String title, List<String> columns, List<List<String>> rows) {
        this.navigation = navigation;
        this.title = title;
        this.columns = columns;
        this.rows = rows;
    }

    /**
     * 通过 {@code row} 追加条目。
     */
    private static List<List<String>> stringToList(String str) {
        List<List<String>> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        row.add(str);
        rows.add(row);
        return rows;
    }

    /**
     * 返回字段 {@code navigation}。
     */
    public String getNavigation() {
        return navigation;
    }

    /**
     * 返回字段 {@code title}。
     */
    public String getTitle() {
        return title;
    }

    /**
     * 返回字段 {@code columns}。
     */
    public List<String> getColumns() {
        return columns;
    }

    /**
     * 返回字段 {@code rows}。
     */
    public List<List<String>> getRows() {
        return rows;
    }
}
