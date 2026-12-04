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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static org.apache.dubbo.metadata.definition.model.TypeDefinition.formatType;
import static org.apache.dubbo.metadata.definition.model.TypeDefinition.formatTypes;

/**
 * 服务元数据中的 {@code MethodDefinition}。承接 {@code Serializable} 的约定。
 *
 * 2015/1/27.
 */
public class MethodDefinition implements Serializable {

    /** 名称。由 {@link #setName} 更新，{@link #getName} 读取。 */
    private String name;

    /** 方法的形参类型数组。由 {@link #setParameterTypes} 更新，{@link #getParameterTypes} 读取。 */
    private String[] parameterTypes;

    /** 返回类型。由 {@link #setReturnType} 更新，{@link #getReturnType} 读取。 */
    private String returnType;

    /**
     * 参数集合。由 {@link #setParameters} 更新，{@link #getParameters} 读取。
     *
     * @deprecated please use parameterTypes,
     * and find TypeDefinition in org.apache.dubbo.metadata.definition.model.ServiceDefinition#types
     */
    @Deprecated
    private List<TypeDefinition> parameters;

    /** 注解集合。由 {@link #setAnnotations} 更新，{@link #getAnnotations} 读取。 */
    private List<String> annotations;

    /**
     * 读取名称。
     *
     * @return 名称
     */
    public String getName() {
        return name;
    }

    /**
     * 读取参数集合。
     *
     * @return 参数集合
     */
    public List<TypeDefinition> getParameters() {
        if (parameters == null) {
            parameters = new ArrayList<>();
        }
        return parameters;
    }

    /**
     * 读取方法的形参类型数组。
     *
     * @return 方法的形参类型数组
     */
    public String[] getParameterTypes() {
        return parameterTypes;
    }

    /**
     * 读取返回类型。
     *
     * @return 返回类型
     */
    public String getReturnType() {
        return returnType;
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
     * 设置参数集合。
     *
     * @param parameters 参数集合
     */
    public void setParameters(List<TypeDefinition> parameters) {
        this.parameters = parameters;
    }

    /**
     * 将 {@code formatTypes(parameterTypes)} 保存到字段 {@code parameterTypes}。
     *
     * @param parameterTypes 方法的形参类型数组
     */
    public void setParameterTypes(String[] parameterTypes) {
        this.parameterTypes = formatTypes(parameterTypes);
    }

    /**
     * 将 {@code formatType(returnType)} 保存到字段 {@code returnType}。
     *
     * @param returnType 返回类型
     */
    public void setReturnType(String returnType) {
        this.returnType = formatType(returnType);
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
        return "MethodDefinition [name=" + name + ", parameterTypes=" + Arrays.toString(parameterTypes)
                + ", returnType=" + returnType + "]";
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
        if (!(o instanceof MethodDefinition)) {
            return false;
        }
        MethodDefinition that = (MethodDefinition) o;
        return Objects.equals(getName(), that.getName())
                && Arrays.equals(getParameterTypes(), that.getParameterTypes())
                && Objects.equals(getReturnType(), that.getReturnType());
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(getName(), getReturnType(), Arrays.toString(getParameterTypes()))}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(getName(), getReturnType(), Arrays.toString(getParameterTypes()));
    }
}
