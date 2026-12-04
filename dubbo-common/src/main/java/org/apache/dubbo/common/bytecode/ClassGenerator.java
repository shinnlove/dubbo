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
package org.apache.dubbo.common.bytecode;

import org.apache.dubbo.common.utils.ArrayUtils;
import org.apache.dubbo.common.utils.ReflectUtils;
import org.apache.dubbo.common.utils.StringUtils;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.security.ProtectionDomain;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import javassist.CannotCompileException;
import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtConstructor;
import javassist.CtField;
import javassist.CtMethod;
import javassist.CtNewConstructor;
import javassist.CtNewMethod;
import javassist.LoaderClassPath;
import javassist.NotFoundException;

/**
 * 保存代理与字节码生成所需的{@code mPool}、{@code mCtc}、{@code mClassName}。
 */
public final class ClassGenerator {

    private static final AtomicLong CLASS_NAME_COUNTER = new AtomicLong(0);
    private static final String SIMPLE_NAME_TAG = "<init>";
    private static final Map<ClassLoader, ClassPool> POOL_MAP = new ConcurrentHashMap<>(); // ClassLoader - ClassPool
    /** 保存 {@code getClassPool} 返回的值。 */
    private ClassPool mPool;

    /** 在 {@code toClass} 中通过 {@code detach} 访问的 {@code CtClass}。 */
    private CtClass mCtc;

    /** 由 {@link #setClassName} 更新，{@link #getClassName} 读取。 */
    private String mClassName;

    /** 由 {@code setSuperClass} 更新的状态。 */
    private String mSuperClass;

    /** 由 {@code addInterface} 添加元素的集合字符串。 */
    private Set<String> mInterfaces;

    /** 由 {@code addField} 添加元素的列表字符串。 */
    private List<String> mFields;

    /** 由 {@code addConstructor} 添加元素的列表字符串。 */
    private List<String> mConstructors;

    /** 由 {@code addMethod} 添加元素的列表字符串。 */
    private List<String> mMethods;

    private ClassLoader mClassLoader;

    /** {@code mCopyMethods}的索引，映射类型为 {@code Map<String, Method>}。 */
    private Map<String, Method> mCopyMethods; // <method desc,method instance>
    /** {@code mCopyConstructors}的索引，映射类型为 {@code Map<String, Constructor<?>>}。 */
    private Map<String, Constructor<?>> mCopyConstructors; // <constructor desc,constructor instance>
    /** 由 {@link #addDefaultConstructor} 更新的状态。 */
    private boolean mDefaultConstructor = false;

    private ClassGenerator() {}

    /**
     * 构造时保存{@code mClassLoader}、{@code mPool}。
     *
     * @param classLoader 类加载器
     * @param pool 池
     */
    private ClassGenerator(ClassLoader classLoader, ClassPool pool) {
        mClassLoader = classLoader;
        mPool = pool;
    }

    /**
     * 新建并返回 {@code ClassGenerator}。
     */
    public static ClassGenerator newInstance() {
        return new ClassGenerator(
                Thread.currentThread().getContextClassLoader(),
                getClassPool(Thread.currentThread().getContextClassLoader()));
    }

    /**
     * 新建并返回 {@code ClassGenerator}。
     *
     * @param loader 加载器
     */
    public static ClassGenerator newInstance(ClassLoader loader) {
        return new ClassGenerator(loader, getClassPool(loader));
    }

    /**
     * 判断动态类条件是否成立。判定条件为 {@code ClassGenerator.DC.class.isAssignableFrom(cl)}。
     *
     * @return 条件是否成立
     */
    public static boolean isDynamicClass(Class<?> cl) {
        return ClassGenerator.DC.class.isAssignableFrom(cl);
    }

    /**
     * 读取类池。加载器为空时返回 {@code ClassPool.getDefault()}。
     *
     * @param loader 加载器
     * @return 类池
     */
    public static ClassPool getClassPool(ClassLoader loader) {
        if (loader == null) {
            return ClassPool.getDefault();
        }

        ClassPool pool = POOL_MAP.get(loader);
        if (pool == null) {
            synchronized (POOL_MAP) {
                pool = POOL_MAP.get(loader);
                if (pool == null) {
                    pool = new ClassPool(true);
                    pool.insertClassPath(new LoaderClassPath(loader));
                    pool.insertClassPath(new DubboLoaderClassPath());
                    POOL_MAP.put(loader, pool);
                }
            }
        }
        return pool;
    }

    /**
     * 相关处理委托给 {@code Modifier.isPublic}。
     */
    private static String modifier(int mod) {
        StringBuilder modifier = new StringBuilder();
        if (Modifier.isPublic(mod)) {
            modifier.append("public");
        } else if (Modifier.isProtected(mod)) {
            modifier.append("protected");
        } else if (Modifier.isPrivate(mod)) {
            modifier.append("private");
        }

        if (Modifier.isStatic(mod)) {
            modifier.append(" static");
        }
        if (Modifier.isVolatile(mod)) {
            modifier.append(" volatile");
        }

        return modifier.toString();
    }

    /**
     * 返回字段 {@code mClassName}。
     *
     * @return 类名
     */
    public String getClassName() {
        return mClassName;
    }

    /**
     * 将 {@code name} 保存到字段 {@code mClassName}。返回当前对象以便连续配置。
     *
     * @param name 名称
     */
    public ClassGenerator setClassName(String name) {
        mClassName = name;
        return this;
    }

    /**
     * 添加接口。通过 {@code mInterfaces} 追加条目。
     */
    public ClassGenerator addInterface(String cn) {
        if (mInterfaces == null) {
            mInterfaces = new HashSet<>();
        }
        mInterfaces.add(cn);
        return this;
    }

    /**
     * 添加接口。结果取自 {@code addInterface(cl.getName())}。
     */
    public ClassGenerator addInterface(Class<?> cl) {
        return addInterface(cl.getName());
    }

    /**
     * 将 {@code cn} 保存到字段 {@code mSuperClass}。返回当前对象以便连续配置。
     */
    public ClassGenerator setSuperClass(String cn) {
        mSuperClass = cn;
        return this;
    }

    /**
     * 将 {@code cl.getName()} 保存到字段 {@code mSuperClass}。返回当前对象以便连续配置。
     */
    public ClassGenerator setSuperClass(Class<?> cl) {
        mSuperClass = cl.getName();
        return this;
    }

    /**
     * 添加字段。通过 {@code mFields} 追加条目。
     *
     * @param code 代码
     */
    public ClassGenerator addField(String code) {
        if (mFields == null) {
            mFields = new ArrayList<>();
        }
        mFields.add(code);
        return this;
    }

    /**
     * 添加字段。结果取自 {@code addField(name, mod, type, null)}。
     *
     * @param name 名称
     * @param type 类型
     */
    public ClassGenerator addField(String name, int mod, Class<?> type) {
        return addField(name, mod, type, null);
    }

    /**
     * 添加字段。内部调用 {@link #modifier}。
     *
     * @param name 名称
     * @param type 类型
     */
    public ClassGenerator addField(String name, int mod, Class<?> type, String def) {
        StringBuilder sb = new StringBuilder();
        sb.append(modifier(mod)).append(' ').append(ReflectUtils.getName(type)).append(' ');
        sb.append(name);
        if (StringUtils.isNotEmpty(def)) {
            sb.append('=');
            sb.append(def);
        }
        sb.append(';');
        return addField(sb.toString());
    }

    /**
     * 添加方法。通过 {@code mMethods} 追加条目。
     *
     * @param code 代码
     */
    public ClassGenerator addMethod(String code) {
        if (mMethods == null) {
            mMethods = new ArrayList<>();
        }
        mMethods.add(code);
        return this;
    }

    /**
     * 添加方法。结果取自 {@code addMethod(name, mod, rt, pts, null, body)}。
     *
     * @param name 名称
     * @param body 消息体
     */
    public ClassGenerator addMethod(String name, int mod, Class<?> rt, Class<?>[] pts, String body) {
        return addMethod(name, mod, rt, pts, null, body);
    }

    /**
     * 添加方法。内部调用 {@link #modifier}。
     */
    public ClassGenerator addMethod(String name, int mod, Class<?> rt, Class<?>[] pts, Class<?>[] ets, String body) {
        StringBuilder sb = new StringBuilder();
        sb.append(modifier(mod))
                .append(' ')
                .append(ReflectUtils.getName(rt))
                .append(' ')
                .append(name);
        sb.append('(');
        if (ArrayUtils.isNotEmpty(pts)) {
            for (int i = 0; i < pts.length; i++) {
                if (i > 0) {
                    sb.append(',');
                }
                sb.append(ReflectUtils.getName(pts[i]));
                sb.append(" arg").append(i);
            }
        }
        sb.append(')');
        if (ArrayUtils.isNotEmpty(ets)) {
            sb.append(" throws ");
            for (int i = 0; i < ets.length; i++) {
                if (i > 0) {
                    sb.append(',');
                }
                sb.append(ReflectUtils.getName(ets[i]));
            }
        }
        sb.append('{').append(body).append('}');
        return addMethod(sb.toString());
    }

    /**
     * 添加方法。
     */
    public ClassGenerator addMethod(Method m) {
        addMethod(m.getName(), m);
        return this;
    }

    /**
     * 添加方法。通过 {@code mCopyMethods} 记录键值映射。
     *
     * @param name 名称
     */
    public ClassGenerator addMethod(String name, Method m) {
        String desc = name + ReflectUtils.getDescWithoutMethodName(m);
        addMethod(':' + desc);
        if (mCopyMethods == null) {
            mCopyMethods = new ConcurrentHashMap<>(8);
        }
        mCopyMethods.put(desc, m);
        return this;
    }

    /**
     * 通过 {@code mConstructors} 追加条目。
     *
     * @param code 代码
     */
    public ClassGenerator addConstructor(String code) {
        if (mConstructors == null) {
            mConstructors = new LinkedList<>();
        }
        mConstructors.add(code);
        return this;
    }

    /**
     * 结果取自 {@code addConstructor(mod, pts, null, body)}。
     *
     * @param body 消息体
     */
    public ClassGenerator addConstructor(int mod, Class<?>[] pts, String body) {
        return addConstructor(mod, pts, null, body);
    }

    /**
     * 内部调用 {@link #modifier}。
     *
     * @param body 消息体
     */
    public ClassGenerator addConstructor(int mod, Class<?>[] pts, Class<?>[] ets, String body) {
        StringBuilder sb = new StringBuilder();
        sb.append(modifier(mod)).append(' ').append(SIMPLE_NAME_TAG);
        sb.append('(');
        for (int i = 0; i < pts.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(ReflectUtils.getName(pts[i]));
            sb.append(" arg").append(i);
        }
        sb.append(')');
        if (ArrayUtils.isNotEmpty(ets)) {
            sb.append(" throws ");
            for (int i = 0; i < ets.length; i++) {
                if (i > 0) {
                    sb.append(',');
                }
                sb.append(ReflectUtils.getName(ets[i]));
            }
        }
        sb.append('{').append(body).append('}');
        return addConstructor(sb.toString());
    }

    /**
     * 通过 {@code mCopyConstructors} 记录键值映射。
     */
    public ClassGenerator addConstructor(Constructor<?> c) {
        String desc = ReflectUtils.getDesc(c);
        addConstructor(":" + desc);
        if (mCopyConstructors == null) {
            mCopyConstructors = new ConcurrentHashMap<>(4);
        }
        mCopyConstructors.put(desc, c);
        return this;
    }

    /**
     * 将 {@code true} 保存到字段 {@code mDefaultConstructor}。返回当前对象以便连续配置。
     */
    public ClassGenerator addDefaultConstructor() {
        mDefaultConstructor = true;
        return this;
    }

    /**
     * 返回字段 {@code mPool}。
     *
     * @return 类池
     */
    public ClassPool getClassPool() {
        return mPool;
    }

    /**
     * 转换为类。
     * 结果取自 {@code toClass(neighbor, mClassLoader, getClass().getProtectionDomain())}。
     *
     * @param neighbor    A class belonging to the same package that this
     *                    class belongs to.  It is used to load the class.
     * @return 对应的 Java 类型
     */
    public Class<?> toClass(Class<?> neighbor) {
        return toClass(neighbor, mClassLoader, getClass().getProtectionDomain());
    }

    /**
     * 转换为类。内部调用 {@link #getCtMethod}。
     *
     * @param loader 加载器
     * @return 对应的 Java 类型
     */
    public Class<?> toClass(Class<?> neighborClass, ClassLoader loader, ProtectionDomain pd) {
        if (mCtc != null) {
            mCtc.detach();
        }
        long id = CLASS_NAME_COUNTER.getAndIncrement();
        try {
            CtClass ctcs = mSuperClass == null ? null : mPool.get(mSuperClass);
            if (mClassName == null) {
                mClassName = (mSuperClass == null || javassist.Modifier.isPublic(ctcs.getModifiers())
                                ? ClassGenerator.class.getName()
                                : mSuperClass + "$sc")
                        + id;
            }
            mCtc = mPool.makeClass(mClassName);
            if (mSuperClass != null) {
                mCtc.setSuperclass(ctcs);
            }
            mCtc.addInterface(mPool.get(DC.class.getName())); // add dynamic class tag.
            if (mInterfaces != null) {
                for (String cl : mInterfaces) {
                    mCtc.addInterface(mPool.get(cl));
                }
            }
            if (mFields != null) {
                for (String code : mFields) {
                    mCtc.addField(CtField.make(code, mCtc));
                }
            }
            if (mMethods != null) {
                for (String code : mMethods) {
                    if (code.charAt(0) == ':') {
                        mCtc.addMethod(CtNewMethod.copy(
                                getCtMethod(mCopyMethods.get(code.substring(1))),
                                code.substring(1, code.indexOf('(')),
                                mCtc,
                                null));
                    } else {
                        mCtc.addMethod(CtNewMethod.make(code, mCtc));
                    }
                }
            }
            if (mDefaultConstructor) {
                mCtc.addConstructor(CtNewConstructor.defaultConstructor(mCtc));
            }
            if (mConstructors != null) {
                for (String code : mConstructors) {
                    if (code.charAt(0) == ':') {
                        mCtc.addConstructor(CtNewConstructor.copy(
                                getCtConstructor(mCopyConstructors.get(code.substring(1))), mCtc, null));
                    } else {
                        String[] sn = mCtc.getSimpleName().split("\\$+"); // inner class name include $.
                        mCtc.addConstructor(
                                CtNewConstructor.make(code.replaceFirst(SIMPLE_NAME_TAG, sn[sn.length - 1]), mCtc));
                    }
                }
            }

            try {
                return mPool.toClass(mCtc, neighborClass, loader, pd);
            } catch (Throwable t) {
                if (!(t instanceof CannotCompileException)) {
                    return mPool.toClass(mCtc, loader, pd);
                }
                throw t;
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (NotFoundException | CannotCompileException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    /**
     * 执行期间清空 {@code mInterfaces}。
     */
    public void release() {
        if (mCtc != null) {
            mCtc.detach();
        }
        if (mInterfaces != null) {
            mInterfaces.clear();
        }
        if (mFields != null) {
            mFields.clear();
        }
        if (mMethods != null) {
            mMethods.clear();
        }
        if (mConstructors != null) {
            mConstructors.clear();
        }
        if (mCopyMethods != null) {
            mCopyMethods.clear();
        }
        if (mCopyConstructors != null) {
            mCopyConstructors.clear();
        }
    }

    /**
     * 结果取自 {@code mPool.get(c.getName())}。
     */
    private CtClass getCtClass(Class<?> c) throws NotFoundException {
        return mPool.get(c.getName());
    }

    /**
     * 内部调用 {@link #getCtClass}。
     */
    private CtMethod getCtMethod(Method m) throws NotFoundException {
        return getCtClass(m.getDeclaringClass()).getMethod(m.getName(), ReflectUtils.getDescWithoutMethodName(m));
    }

    /**
     * 结果取自 {@code getCtClass(c.getDeclaringClass()).getConstructor(ReflectUtils.getDesc(c))}。
     */
    private CtConstructor getCtConstructor(Constructor<?> c) throws NotFoundException {
        return getCtClass(c.getDeclaringClass()).getConstructor(ReflectUtils.getDesc(c));
    }

    /**
     * 代理与字节码生成的接口。用于标记具备这一角色的对象。
     */
    public static interface DC {} // dynamic class tag interface.
}
