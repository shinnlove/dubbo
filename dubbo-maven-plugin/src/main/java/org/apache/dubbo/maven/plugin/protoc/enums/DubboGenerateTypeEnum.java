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
package org.apache.dubbo.maven.plugin.protoc.enums;

/**
 * Dubbo 的 Maven 构建使用的枚举。
 */
public enum DubboGenerateTypeEnum {
    Tri("tri", "org.apache.dubbo.gen.tri.Dubbo3TripleGenerator"),
    Tri_reactor("tri_reactor", "org.apache.dubbo.gen.tri.reactive.ReactorDubbo3TripleGenerator"),
    ;

    /** 标识。由 {@link #setId} 更新，{@link #getId} 读取。 */
    private String id;

    /** 主入口类。由 {@link #setMainClass} 更新，{@link #getMainClass} 读取。 */
    private String mainClass;

    /**
     * 构造时保存标识、主入口类。
     *
     * @param id 标识
     * @param mainClass 主入口类
     */
    DubboGenerateTypeEnum(String id, String mainClass) {
        this.id = id;
        this.mainClass = mainClass;
    }

    /**
     * 相关处理委托给 {@code DubboGenerateTypeEnum.values}。
     */
    public static DubboGenerateTypeEnum getByType(String dubboGenerateType) {
        DubboGenerateTypeEnum[] values = DubboGenerateTypeEnum.values();
        for (DubboGenerateTypeEnum value : values) {
            if (value.getId().equals(dubboGenerateType)) {
                return value;
            }
        }
        return null;
    }

    /**
     * 读取标识。
     *
     * @return 标识
     */
    public String getId() {
        return id;
    }

    /**
     * 设置标识。
     *
     * @param id 标识
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * 读取主入口类。
     *
     * @return 主入口类
     */
    public String getMainClass() {
        return mainClass;
    }

    /**
     * 设置主入口类。
     *
     * @param mainClass 主入口类
     */
    public void setMainClass(String mainClass) {
        this.mainClass = mainClass;
    }
}
