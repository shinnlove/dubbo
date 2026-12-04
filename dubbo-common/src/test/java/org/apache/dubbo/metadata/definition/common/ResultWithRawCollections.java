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
package org.apache.dubbo.metadata.definition.common;

import java.util.List;
import java.util.Map;

@SuppressWarnings("rawtypes")
public class ResultWithRawCollections {

    /** 由 {@link #setMap} 更新，{@link #getMap} 读取。 */
    private Map map;

    /** 由 {@link #setList} 更新，{@link #getList} 读取。 */
    private List list;

    public ResultWithRawCollections() {}

    /**
     * 构造时保存映射表、列表。
     *
     * @param map 映射表
     * @param list 列表
     */
    public ResultWithRawCollections(Map map, List list) {
        this.map = map;
        this.list = list;
    }

    /**
     * 读取列表。
     *
     * @return 列表
     */
    public List getList() {
        return list;
    }

    /**
     * 设置列表。
     *
     * @param list 列表
     */
    public void setList(List list) {
        this.list = list;
    }

    /**
     * 读取映射表。
     *
     * @return 映射表
     */
    public Map getMap() {
        return map;
    }

    /**
     * 设置映射表。
     *
     * @param map 映射表
     */
    public void setMap(Map map) {
        this.map = map;
    }
}
