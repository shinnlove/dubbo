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
package org.apache.dubbo.common.compiler.support;

import org.apache.dubbo.common.bytecode.DubboLoaderClassPath;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javassist.CannotCompileException;
import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtField;
import javassist.CtNewConstructor;
import javassist.CtNewMethod;
import javassist.LoaderClassPath;
import javassist.NotFoundException;

/**
 * 自适应扩展的运行时编译中的构建器。处理入口为 {@code build}。
 *
 * CtClassBuilder is builder for CtClass
 * <p>
 * contains all the information, including:
 * <p>
 * class name, imported packages, super class name, implemented interfaces, constructors, fields, methods.
 */
public class CtClassBuilder {

    /** 类名。由 {@link #setClassName} 更新，{@link #getClassName} 读取。 */
    private String className;

    /** 由 {@link #setSuperClassName} 更新，{@link #getSuperClassName} 读取。 */
    private String superClassName = "java.lang.Object";

    /** 保存 {@link #getImports} 返回的值。 */
    private final List<String> imports = new ArrayList<>();

    /** 完整名称集合的索引，映射类型为 {@code Map<String, String>}。 */
    private final Map<String, String> fullNames = new HashMap<>();

    /** 保存 {@link #getInterfaces} 返回的值。 */
    private final List<String> ifaces = new ArrayList<>();

    /** 保存 {@link #getConstructors} 返回的值。 */
    private final List<String> constructors = new ArrayList<>();

    /** 字段集合。保存 {@link #getFields} 返回的值。 */
    private final List<String> fields = new ArrayList<>();

    /** 方法集合。保存 {@link #getMethods} 返回的值。 */
    private final List<String> methods = new ArrayList<>();

    /**
     * 读取类名。
     *
     * @return 类名
     */
    public String getClassName() {
        return className;
    }

    /**
     * 设置类名。
     *
     * @param className 类名
     */
    public void setClassName(String className) {
        this.className = className;
    }

    /**
     * 返回字段 {@code superClassName}。
     */
    public String getSuperClassName() {
        return superClassName;
    }

    /**
     * 将 {@code getQualifiedClassName(superClassName)} 保存到字段 {@code superClassName}。
     */
    public void setSuperClassName(String superClassName) {
        this.superClassName = getQualifiedClassName(superClassName);
    }

    /**
     * 返回字段 {@code imports}。
     */
    public List<String> getImports() {
        return imports;
    }

    /**
     * 通过 {@code this.imports} 追加条目。
     */
    public void addImports(String pkg) {
        int pi = pkg.lastIndexOf('.');
        if (pi > 0) {
            String pkgName = pkg.substring(0, pi);
            this.imports.add(pkgName);
            if (!pkg.endsWith(".*")) {
                fullNames.put(pkg.substring(pi + 1), pkg);
            }
        }
    }

    /**
     * 返回字段 {@code ifaces}。
     */
    public List<String> getInterfaces() {
        return ifaces;
    }

    /**
     * 添加接口。具体调用 {@code this.ifaces.add(getQualifiedClassName(iface))}。
     */
    public void addInterface(String iface) {
        this.ifaces.add(getQualifiedClassName(iface));
    }

    /**
     * 返回字段 {@code constructors}。
     */
    public List<String> getConstructors() {
        return constructors;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code this.constructors.add(constructor)}。
     */
    public void addConstructor(String constructor) {
        this.constructors.add(constructor);
    }

    /**
     * 读取字段集合。
     *
     * @return 字段集合
     */
    public List<String> getFields() {
        return fields;
    }

    /**
     * 添加字段。具体调用 {@code this.fields.add(field)}。
     *
     * @param field 字段
     */
    public void addField(String field) {
        this.fields.add(field);
    }

    /**
     * 读取方法集合。
     *
     * @return 方法集合
     */
    public List<String> getMethods() {
        return methods;
    }

    /**
     * 添加方法。具体调用 {@code this.methods.add(method)}。
     *
     * @param method 方法
     */
    public void addMethod(String method) {
        this.methods.add(method);
    }

    /**
     * 读取全限定类名称。{@code className.contains(".")} 成立时返回 {@code className}。
     *
     * get full qualified class name
     *
     * @param className super class name, maybe qualified or not
     * @return 全限定类名称
     */
    protected String getQualifiedClassName(String className) {
        if (className.contains(".")) {
            return className;
        }

        if (fullNames.containsKey(className)) {
            return fullNames.get(className);
        }

        return ClassUtils.forName(imports.toArray(new String[0]), className).getName();
    }

    /**
     * 相关处理委托给 {@code ctClass.addInterface}。
     *
     * build CtClass object
     *
     * @param classLoader 类加载器
     */
    public CtClass build(ClassLoader classLoader) throws NotFoundException, CannotCompileException {
        ClassPool pool = new ClassPool(true);
        pool.insertClassPath(new LoaderClassPath(classLoader));
        pool.insertClassPath(new DubboLoaderClassPath());

        // create class
        CtClass ctClass = pool.makeClass(className, pool.get(superClassName));

        // add imported packages
        imports.forEach(pool::importPackage);

        // add implemented interfaces
        for (String iface : ifaces) {
            ctClass.addInterface(pool.get(iface));
        }

        // add constructors
        for (String constructor : constructors) {
            ctClass.addConstructor(CtNewConstructor.make(constructor, ctClass));
        }

        // add fields
        for (String field : fields) {
            ctClass.addField(CtField.make(field, ctClass));
        }

        // add methods
        for (String method : methods) {
            ctClass.addMethod(CtNewMethod.make(method, ctClass));
        }

        return ctClass;
    }
}
