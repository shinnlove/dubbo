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
package org.apache.dubbo.metadata.definition.model;

import org.apache.dubbo.metadata.definition.util.ClassUtils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 服务元数据中的 {@code ServiceDefinition}。承接 {@code Serializable} 的约定。
 *
 * 2015/1/27.
 */
public class ServiceDefinition implements Serializable {

    /**
     * 由 {@link #setCanonicalName} 更新，{@link #getCanonicalName} 读取。
     *
     * the canonical name of interface
     *
     * @see Class#getCanonicalName()
     */
    private String canonicalName;

    /**
     * 代码来源。由 {@link #setCodeSource} 更新，{@link #getCodeSource} 读取。
     *
     * the location of class file
     *
     * @see ClassUtils#getCodeSource(Class)
     */
    private String codeSource;

    /** 方法集合。由 {@link #setMethods} 更新，{@link #getMethods} 读取。 */
    private List<MethodDefinition> methods;

    /**
     * 类型集合。由 {@link #setTypes} 更新，{@link #getTypes} 读取。
     *
     * the definitions of type
     */
    private List<TypeDefinition> types;

    /**
     * 注解集合。由 {@link #setAnnotations} 更新，{@link #getAnnotations} 读取。
     *
     * the definitions of annotations
     */
    private List<String> annotations;

    /**
     * 返回字段 {@code canonicalName}。
     */
    public String getCanonicalName() {
        return canonicalName;
    }

    /**
     * 读取代码来源。
     *
     * @return 代码来源
     */
    public String getCodeSource() {
        return codeSource;
    }

    /**
     * 读取方法集合。
     *
     * @return 方法集合
     */
    public List<MethodDefinition> getMethods() {
        if (methods == null) {
            methods = new ArrayList<>();
        }
        return methods;
    }

    /**
     * 读取类型集合。
     *
     * @return 类型集合
     */
    public List<TypeDefinition> getTypes() {
        if (types == null) {
            types = new ArrayList<>();
        }
        return types;
    }

    /**
     * 读取唯一标识。
     *
     * @return 唯一标识
     */
    public String getUniqueId() {
        return canonicalName + "@" + codeSource;
    }

    /**
     * 将 {@code canonicalName} 保存到字段 {@code canonicalName}。
     */
    public void setCanonicalName(String canonicalName) {
        this.canonicalName = canonicalName;
    }

    /**
     * 设置代码来源。
     *
     * @param codeSource 代码来源
     */
    public void setCodeSource(String codeSource) {
        this.codeSource = codeSource;
    }

    /**
     * 设置方法集合。
     *
     * @param methods 方法集合
     */
    public void setMethods(List<MethodDefinition> methods) {
        this.methods = methods;
    }

    /**
     * 设置类型集合。
     *
     * @param types 类型集合
     */
    public void setTypes(List<TypeDefinition> types) {
        this.types = types;
    }

    /**
     * 读取注解集合。
     *
     * @return 注解集合
     */
    public List<String> getAnnotations() {
        if (annotations == null) {
            annotations = Collections.emptyList();
        }
        return annotations;
    }

    /**
     * 设置注解集合。
     *
     * @param annotations 注解集合
     */
    public void setAnnotations(List<String> annotations) {
        this.annotations = annotations;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "ServiceDefinition [canonicalName=" + canonicalName + ", codeSource=" + codeSource + ", methods="
                + methods + "]";
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ServiceDefinition)) {
            return false;
        }
        ServiceDefinition that = (ServiceDefinition) o;
        return Objects.equals(getCanonicalName(), that.getCanonicalName())
                && Objects.equals(getCodeSource(), that.getCodeSource())
                && Objects.equals(getMethods(), that.getMethods())
                && Objects.equals(getTypes(), that.getTypes());
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(getCanonicalName(), getCodeSource(), getMethods(), getTypes())}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(getCanonicalName(), getCodeSource(), getMethods(), getTypes());
    }
}
