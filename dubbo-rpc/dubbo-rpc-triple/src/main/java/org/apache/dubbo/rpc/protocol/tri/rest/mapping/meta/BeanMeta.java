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
package org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta;

import org.apache.dubbo.common.utils.ClassUtils;
import org.apache.dubbo.remoting.http12.rest.Param;
import org.apache.dubbo.rpc.protocol.tri.ExceptionUtils;
import org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit;
import org.apache.dubbo.rpc.protocol.tri.rest.util.TypeUtils;

import javax.annotation.Nullable;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.google.protobuf.Descriptors.Descriptor;
import com.google.protobuf.Descriptors.FieldDescriptor;
import com.google.protobuf.Message;

/**
 * REST 请求到处理方法的映射中的 {@code BeanMeta}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta} 的约定。
 * 主要处理入口为 {@code resolveConstructor}。
 */
public final class BeanMeta extends ParameterMeta {

    private static final boolean HAS_PB = ClassUtils.hasProtobuf();

    /** 类型。保存 {@link #getType} 返回的值。 */
    private final Class<?> type;

    private final boolean flatten;

    /** 保存 {@link #getConstructor} 返回的值。 */
    private ConstructorMeta constructor;

    /** 属性映射表的索引，映射类型为 {@code Map<String, PropertyMeta>}。 */
    private Map<String, PropertyMeta> propertyMap;

    /**
     * 构造时保存类型、{@code flatten}。
     *
     * @param prefix 前缀
     * @param type 类型
     */
    public BeanMeta(RestToolKit toolKit, String prefix, Class<?> type, boolean flatten) {
        super(toolKit, prefix, null);
        this.type = type;
        this.flatten = flatten;
    }

    /**
     * 沿用本类的构造流程，以 {@code toolKit, null, type, flatten} 作为委托参数。
     *
     * @param type 类型
     */
    public BeanMeta(RestToolKit toolKit, Class<?> type, boolean flatten) {
        this(toolKit, null, type, flatten);
    }

    /**
     * 沿用本类的构造流程，以 {@code toolKit, prefix, type, true} 作为委托参数。
     *
     * @param prefix 前缀
     * @param type 类型
     */
    public BeanMeta(RestToolKit toolKit, String prefix, Class<?> type) {
        this(toolKit, prefix, type, true);
    }

    /**
     * 沿用本类的构造流程，以 {@code toolKit, null, type, true} 作为委托参数。
     *
     * @param type 类型
     */
    public BeanMeta(RestToolKit toolKit, Class<?> type) {
        this(toolKit, null, type, true);
    }

    /**
     * 读取类型。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getType
     */
    @Override
    public Class<?> getType() {
        return type;
    }

    /**
     * 读取类型。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getGenericType
     */
    @Override
    public Type getGenericType() {
        return type;
    }

    /**
     * 读取类型。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationSupport#getAnnotatedElement
     */
    @Override
    protected AnnotatedElement getAnnotatedElement() {
        return type;
    }

    /**
     * 内部调用 {@link #resolveConstructor}。
     */
    public ConstructorMeta getConstructor() {
        if (constructor == null) {
            constructor = resolveConstructor(getToolKit(), getPrefix(), type);
        }
        return constructor;
    }

    /**
     * 读取属性集合。结果取自 {@code getPropertiesMap().values()}。
     *
     * @return 属性集合
     */
    public Collection<PropertyMeta> getProperties() {
        return getPropertiesMap().values();
    }

    /**
     * 读取属性。结果取自 {@code getPropertiesMap().get(name)}。
     *
     * @param name 名称
     * @return 属性
     */
    public PropertyMeta getProperty(String name) {
        return getPropertiesMap().get(name);
    }

    /**
     * 读取属性集合映射表。其中解析属性映射表的步骤交给 {@link #resolvePropertyMap}。
     *
     * @return 属性集合映射表
     */
    private Map<String, PropertyMeta> getPropertiesMap() {
        Map<String, PropertyMeta> propertyMap = this.propertyMap;
        if (propertyMap == null) {
            propertyMap = new LinkedHashMap<>();
            resolvePropertyMap(getToolKit(), getPrefix(), type, flatten, propertyMap);
            this.propertyMap = propertyMap;
        }
        return propertyMap;
    }

    /**
     * 新建实例。结果取自 {@code getConstructor().newInstance()}。
     */
    public Object newInstance() {
        return getConstructor().newInstance();
    }

    /**
     * {@code ct}为空时抛出 {@code IllegalArgumentException}。
     * 相关处理委托给 {@code type.getConstructors}。
     *
     * @param prefix 前缀
     * @param type 类型
     */
    public static ConstructorMeta resolveConstructor(RestToolKit toolKit, String prefix, Class<?> type) {
        Constructor<?>[] constructors = type.getConstructors();
        Constructor<?> ct = null;
        if (constructors.length == 1) {
            ct = constructors[0];
        } else {
            try {
                ct = type.getDeclaredConstructor();
            } catch (NoSuchMethodException ignored) {
            }
        }
        if (ct == null) {
            throw new IllegalArgumentException("No available default constructor found in " + type);
        }
        return new ConstructorMeta(toolKit, prefix, ct);
    }

    /**
     * 解析属性映射表。
     * {@code type == null || type == Object.class || TypeUtils.isSystemType(type)} 成立时直接结束处理。
     *
     * @param prefix 前缀
     * @param type 类型
     * @param propertyMap 属性映射表
     */
    public static void resolvePropertyMap(
            RestToolKit toolKit, String prefix, Class<?> type, boolean flatten, Map<String, PropertyMeta> propertyMap) {
        if (type == null || type == Object.class || TypeUtils.isSystemType(type)) {
            return;
        }

        Set<String> pbFields = null;
        if (HAS_PB && Message.class.isAssignableFrom(type)) {
            try {
                Descriptor descriptor =
                        (Descriptor) type.getMethod("getDescriptor").invoke(null);
                pbFields = descriptor.getFields().stream()
                        .map(FieldDescriptor::getName)
                        .collect(Collectors.toSet());
            } catch (Exception ignored) {
            }
        }

        Set<String> allNames = new LinkedHashSet<>();
        Map<String, Field> fieldMap = new LinkedHashMap<>();
        if (pbFields == null) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())
                        || Modifier.isTransient(field.getModifiers())
                        || field.isSynthetic()) {
                    continue;
                }
                if (!field.isAccessible()) {
                    field.setAccessible(true);
                }
                fieldMap.put(field.getName(), field);
                allNames.add(field.getName());
            }
        }

        Map<String, Method> getMethodMap = new LinkedHashMap<>();
        Map<String, Method> setMethodMap = new LinkedHashMap<>();
        for (Method method : type.getDeclaredMethods()) {
            int modifiers = method.getModifiers();
            if ((modifiers & (Modifier.PUBLIC | Modifier.ABSTRACT | Modifier.STATIC)) == Modifier.PUBLIC) {
                String name = method.getName();
                int count = method.getParameterCount();
                if (count == 0) {
                    Class<?> returnType = method.getReturnType();
                    if (returnType == Void.TYPE) {
                        continue;
                    }
                    if (name.length() > 3 && name.startsWith("get")) {
                        name = toName(name, 3);
                        if (pbFields == null || pbFields.contains(name)) {
                            getMethodMap.put(name, method);
                            allNames.add(name);
                        }
                    } else if (name.length() > 2 && name.startsWith("is") && returnType == Boolean.TYPE) {
                        if (pbFields == null || pbFields.contains(name)) {
                            name = toName(name, 2);
                            getMethodMap.put(name, method);
                            allNames.add(name);
                        }
                    } else if (fieldMap.containsKey(name)) {
                        // For record class
                        getMethodMap.put(name, method);
                        allNames.add(name);
                    }
                } else if (count == 1) {
                    if (name.length() > 3 && name.startsWith("set")) {
                        name = toName(name, 3);
                        setMethodMap.put(name, method);
                        allNames.add(name);
                    }
                }
            }
        }

        for (String name : allNames) {
            Field field = fieldMap.get(name);
            Method getMethod = getMethodMap.get(name);
            Method setMethod = setMethodMap.get(name);
            int visibility = pbFields == null
                    ? (setMethod == null ? 0 : 1) << 2 | (getMethod == null ? 0 : 1) << 1 | (field == null ? 0 : 1)
                    : 0b011;
            PropertyMeta meta = new PropertyMeta(toolKit, field, getMethod, setMethod, prefix, name, visibility);
            propertyMap.put(meta.getName(), meta);
        }

        if (flatten) {
            resolvePropertyMap(toolKit, prefix, type.getSuperclass(), true, propertyMap);
        }
    }

    /**
     * 转换为名称。
     * 结果取自 {@code Character.toLowerCase(name.charAt(index)) + name.substring(index + 1)}。
     *
     * @param name 名称
     * @param index 下标
     */
    private static String toName(String name, int index) {
        return Character.toLowerCase(name.charAt(index)) + name.substring(index + 1);
    }

    /**
     * 保存REST 请求到处理方法的映射所需的{@code constructor}、参数集合。
     */
    public static final class ConstructorMeta {

        /** 在 {@link #newInstance} 中通过 {@code newInstance} 访问的 {@code Constructor}。 */
        private final Constructor<?> constructor;

        /** 参数集合。保存 {@link #getParameters} 返回的值。 */
        private final ConstructorParameterMeta[] parameters;

        /**
         * 构造时保存{@code constructor}。
         *
         * @param prefix 前缀
         */
        ConstructorMeta(RestToolKit toolKit, String prefix, Constructor<?> constructor) {
            this.constructor = constructor;
            parameters = initParameters(toolKit, prefix, constructor);
        }

        /**
         * 读取参数集合。
         *
         * @return 参数集合
         */
        public ConstructorParameterMeta[] getParameters() {
            return parameters;
        }

        /**
         * 初始化参数集合。{@code len == 0} 成立时返回 {@code new ConstructorParameterMeta[0]}。
         *
         * @param prefix 前缀
         */
        private ConstructorParameterMeta[] initParameters(RestToolKit toolKit, String prefix, Constructor<?> ct) {
            Parameter[] cps = ct.getParameters();
            int len = cps.length;
            if (len == 0) {
                return new ConstructorParameterMeta[0];
            }
            String[] parameterNames = toolKit == null ? null : toolKit.getParameterNames(ct);
            ConstructorParameterMeta[] parameters = new ConstructorParameterMeta[len];
            for (int i = 0; i < len; i++) {
                String parameterName = parameterNames == null ? null : parameterNames[i];
                parameters[i] = new ConstructorParameterMeta(toolKit, cps[i], prefix, parameterName);
            }
            return parameters;
        }

        /**
         * 新建实例。相关处理委托给 {@code constructor.newInstance}。
         *
         * @param args 实参数组
         */
        public Object newInstance(Object... args) {
            try {
                return constructor.newInstance(args);
            } catch (Throwable t) {
                throw ExceptionUtils.wrap(t);
            }
        }
    }

    /**
     * REST 请求到处理方法的映射中的 {@code ConstructorParameterMeta}。
     * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta} 的约定。
     */
    public static final class ConstructorParameterMeta extends ParameterMeta {

        /** 参数。保存 {@link #getAnnotatedElement} 返回的值。 */
        private final Parameter parameter;

        /**
         * 构造时保存参数。
         *
         * @param parameter 参数
         * @param prefix 前缀
         * @param name 名称
         */
        ConstructorParameterMeta(RestToolKit toolKit, Parameter parameter, String prefix, String name) {
            super(toolKit, prefix, name == null && parameter.isNamePresent() ? parameter.getName() : name);
            this.parameter = parameter;
        }

        /**
         * 读取参数。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationSupport#getAnnotatedElement
         */
        @Override
        protected AnnotatedElement getAnnotatedElement() {
            return parameter;
        }

        /**
         * 读取类型。结果取自 {@code parameter.getType()}。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getType
         */
        @Override
        public Class<?> getType() {
            return parameter.getType();
        }

        /**
         * 读取泛化调用标记类型。结果取自 {@code parameter.getParameterizedType()}。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getGenericType
         */
        @Override
        public Type getGenericType() {
            return parameter.getParameterizedType();
        }

        /**
         * 读取描述。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getDescription
         */
        @Override
        public String getDescription() {
            return "ConstructorParameter{" + parameter + '}';
        }
    }

    /**
     * REST 请求到处理方法的映射中的 {@code NestableParameterMeta}。
     * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta} 的约定。
     */
    public abstract static class NestableParameterMeta extends ParameterMeta {

        /** 保存 {@link #getNestedMeta} 返回的值。 */
        private NestableParameterMeta nestedMeta;

        private String finalName;

        /**
         * 将 {@code toolKit, prefix, name} 传给父类构造器。
         *
         * @param prefix 前缀
         * @param name 名称
         */
        public NestableParameterMeta(RestToolKit toolKit, String prefix, String name) {
            super(toolKit, prefix, name);
        }

        /**
         * 读取名称。相关处理委托给 {@code param.getValue}。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getName
         */
        @Nullable
        @Override
        public final String getName() {
            String name = finalName;
            if (name == null) {
                AnnotationMeta<Param> param = findAnnotation(Param.class);
                if (param != null) {
                    name = param.getValue();
                }
                if (name == null || name.isEmpty()) {
                    name = super.getName();
                }
                finalName = name;
            }
            return name;
        }

        /**
         * 读取值。该实现固定返回 {@code null}。
         *
         * @param bean Bean对象
         * @return 值
         */
        public Object getValue(Object bean) {
            return null;
        }

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param bean Bean对象
         * @param value 值
         */
        public void setValue(Object bean, Object value) {}

        /**
         * 返回字段 {@code nestedMeta}。
         */
        public final NestableParameterMeta getNestedMeta() {
            return nestedMeta;
        }

        /**
         * 相关处理委托给 {@code Map.class.isAssignableFrom}。
         */
        protected final void initNestedMeta() {
            Type nestedType = null;
            Class<?> type = getType();
            if (Map.class.isAssignableFrom(type)) {
                nestedType = TypeUtils.getNestedGenericType(getGenericType(), 1);
            } else if (Collection.class.isAssignableFrom(type)) {
                nestedType = TypeUtils.getNestedGenericType(getGenericType(), 0);
            } else if (type.isArray()) {
                Type genericType = getGenericType();
                if (genericType instanceof GenericArrayType) {
                    nestedType = ((GenericArrayType) genericType).getGenericComponentType();
                } else {
                    nestedType = type.getComponentType();
                }
            }
            nestedMeta = nestedType == null ? null : new NestedMeta(getToolKit(), nestedType);
        }
    }

    /**
     * REST 请求到处理方法的映射中的 {@code PropertyMeta}。
     * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.BeanMeta.NestableParameterMeta} 的约定。
     */
    public static final class PropertyMeta extends NestableParameterMeta {

        /** 字段。保存 {@link #getField} 返回的值。 */
        private final Field field;

        /** 保存 {@link #getGetMethod} 返回的值。 */
        private final Method getMethod;

        /** 集合方法。保存 {@link #getSetMethod} 返回的值。 */
        private final Method setMethod;

        /** 参数。保存 {@link #getParameter} 返回的值。 */
        private final Parameter parameter;

        /** 保存 {@link #getVisibility} 返回的值。 */
        private final int visibility;

        /**
         * 构造时保存{@code visibility}、字段、{@code getMethod}。
         */
        PropertyMeta(RestToolKit toolKit, Field f, Method gm, Method sm, String prefix, String name, int visibility) {
            super(toolKit, prefix, name);
            this.visibility = visibility;
            field = f;
            getMethod = gm;
            setMethod = sm;
            parameter = setMethod == null ? null : setMethod.getParameters()[0];
            initNestedMeta();
        }

        /**
         * 返回字段 {@code visibility}。
         */
        public int getVisibility() {
            return visibility;
        }

        /**
         * 读取字段。
         *
         * @return 字段
         */
        public Field getField() {
            return field;
        }

        /**
         * 返回字段 {@code getMethod}。
         */
        public Method getGetMethod() {
            return getMethod;
        }

        /**
         * 读取集合方法。
         *
         * @return 集合方法
         */
        public Method getSetMethod() {
            return setMethod;
        }

        /**
         * 读取参数。
         *
         * @return 参数
         */
        public Parameter getParameter() {
            return parameter;
        }

        /**
         * 读取类型。字段有值时返回 {@code field.getType()}。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getType
         */
        @Override
        public Class<?> getType() {
            if (field != null) {
                return field.getType();
            }
            if (parameter != null) {
                return parameter.getType();
            }
            return getMethod.getReturnType();
        }

        /**
         * 读取泛化调用标记类型。字段有值时返回 {@code field.getGenericType()}。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getGenericType
         */
        @Override
        public Type getGenericType() {
            if (field != null) {
                return field.getGenericType();
            }
            if (parameter != null) {
                return parameter.getParameterizedType();
            }
            return getMethod.getGenericReturnType();
        }

        /**
         * 字段有值时返回 {@code field}。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationSupport#getAnnotatedElement
         */
        @Override
        protected AnnotatedElement getAnnotatedElement() {
            if (field != null) {
                return field;
            }
            if (parameter != null) {
                return parameter;
            }
            return getMethod;
        }

        /**
         * 通过 {@code elements} 追加条目。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationSupport#getAnnotatedElements
         */
        @Override
        public List<? extends AnnotatedElement> getAnnotatedElements() {
            List<AnnotatedElement> elements = new ArrayList<>(3);
            if (field != null) {
                elements.add(field);
            }
            if (parameter != null) {
                elements.add(parameter);
            }
            if (getMethod != null) {
                elements.add(getMethod);
            }
            return elements;
        }

        /**
         * 读取值。通过 {@code getMethod} 委托执行调用。
         *
         * @param bean Bean对象
         * @return 值
         */
        public Object getValue(Object bean) {
            if (getMethod != null) {
                try {
                    return getMethod.invoke(bean);
                } catch (Throwable t) {
                    throw ExceptionUtils.wrap(t);
                }
            } else if (field != null) {
                try {
                    return field.get(bean);
                } catch (Throwable t) {
                    throw ExceptionUtils.wrap(t);
                }
            }
            return null;
        }

        /**
         * 设置值。通过 {@code setMethod} 委托执行调用。
         *
         * @param bean Bean对象
         * @param value 值
         */
        public void setValue(Object bean, Object value) {
            if (setMethod != null) {
                try {
                    setMethod.invoke(bean, value);
                } catch (Throwable t) {
                    throw ExceptionUtils.wrap(t);
                }
            } else if (field != null) {
                try {
                    field.set(bean, value);
                } catch (Throwable t) {
                    throw ExceptionUtils.wrap(t);
                }
            }
        }

        /**
         * 读取描述。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getDescription
         */
        @Override
        public String getDescription() {
            return "PropertyMeta{" + (field == null ? (parameter == null ? getMethod : parameter) : field) + '}';
        }

        /**
         * 判断能否集合值。判定条件为 {@code setMethod != null || field != null}。
         *
         * @return 条件是否成立
         */
        public boolean canSetValue() {
            return setMethod != null || field != null;
        }
    }

    /**
     * REST 请求到处理方法的映射中的 {@code NestedMeta}。
     * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.BeanMeta.NestableParameterMeta} 的约定。
     */
    private static final class NestedMeta extends NestableParameterMeta {

        /** 类型。保存 {@link #getType} 返回的值。 */
        private final Class<?> type;

        /** 泛化调用标记类型。保存 {@link #getGenericType} 返回的值。 */
        private final Type genericType;

        /**
         * 构造时保存泛化调用标记类型。
         *
         * @param genericType 泛化调用标记类型
         */
        NestedMeta(RestToolKit toolKit, Type genericType) {
            super(toolKit, null, null);
            type = TypeUtils.getActualType(genericType);
            this.genericType = genericType;
            initNestedMeta();
        }

        /**
         * 读取类型。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getType
         */
        @Override
        public Class<?> getType() {
            return type;
        }

        /**
         * 读取泛化调用标记类型。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getGenericType
         */
        @Override
        public Type getGenericType() {
            return genericType;
        }

        /**
         * 读取类型。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationSupport#getAnnotatedElement
         */
        @Override
        protected AnnotatedElement getAnnotatedElement() {
            return type;
        }

        /**
         * 读取描述。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta#getDescription
         */
        @Override
        public String getDescription() {
            return "NestedParameter{" + (genericType == null ? type : genericType) + '}';
        }
    }
}
