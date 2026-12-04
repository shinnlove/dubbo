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
package org.apache.dubbo.common.serialize.hessian2;

import org.apache.dubbo.common.utils.DefaultSerializeClassChecker;

import java.io.InputStream;
import java.io.Serializable;

import com.alibaba.com.caucho.hessian.io.CalendarHandle;
import com.alibaba.com.caucho.hessian.io.Deserializer;
import com.alibaba.com.caucho.hessian.io.InputStreamDeserializer;
import com.alibaba.com.caucho.hessian.io.JavaDeserializer;
import com.alibaba.com.caucho.hessian.io.JavaSerializer;
import com.alibaba.com.caucho.hessian.io.LocaleHandle;
import com.alibaba.com.caucho.hessian.io.RecordDeserializer;
import com.alibaba.com.caucho.hessian.io.RecordUtil;
import com.alibaba.com.caucho.hessian.io.Serializer;
import com.alibaba.com.caucho.hessian.io.SerializerFactory;
import com.alibaba.com.caucho.hessian.io.UnsafeDeserializer;
import com.alibaba.com.caucho.hessian.io.UnsafeSerializer;

/**
 * 对象序列化中的工厂。承接 {@code SerializerFactory} 的约定。
 */
public class Hessian2SerializerFactory extends SerializerFactory {

    /** 在 {@link #loadSerializedClass} 中通过 {@code loadClass} 访问的 {@code DefaultSerializeClassChecker}。 */
    private final DefaultSerializeClassChecker defaultSerializeClassChecker;

    /**
     * 构造时保存{@code defaultSerializeClassChecker}。
     *
     * @param classLoader 类加载器
     */
    public Hessian2SerializerFactory(
            ClassLoader classLoader, DefaultSerializeClassChecker defaultSerializeClassChecker) {
        super(classLoader);
        this.defaultSerializeClassChecker = defaultSerializeClassChecker;
    }

    /**
     * 相关处理委托给 {@code defaultSerializeClassChecker.loadClass}。
     *
     * @param className 类名
     * @return 对应的 Java 类型
     */
    @Override
    public Class<?> loadSerializedClass(String className) throws ClassNotFoundException {
        try {
            return defaultSerializeClassChecker.loadClass(getClassLoader(), className);
        } catch (ClassNotFoundException e) {
            // These JDK value types use Hessian handles that an isolated application may not see.
            if (LocaleHandle.class.getName().equals(className)
                    || CalendarHandle.class.getName().equals(className)) {
                return defaultSerializeClassChecker.loadClass(SerializerFactory.class.getClassLoader(), className);
            }
            throw e;
        }
    }

    /**
     * 读取默认序列化器。默认序列化器有值时返回 {@code _defaultSerializer}。
     *
     * @return 默认序列化器
     */
    @Override
    protected Serializer getDefaultSerializer(Class cl) {
        if (_defaultSerializer != null) return _defaultSerializer;

        try {
            // pre-check if class is allow
            defaultSerializeClassChecker.loadClass(getClassLoader(), cl.getName());
        } catch (ClassNotFoundException e) {
            // ignore
        }

        checkSerializable(cl);

        if (isEnableUnsafeSerializer() && JavaSerializer.getWriteReplace(cl) == null) {
            return UnsafeSerializer.create(cl);
        } else return JavaSerializer.create(cl);
    }

    /**
     * 读取默认反序列化器。
     * {@code InputStream.class.equals(cl)} 成立时返回 {@code InputStreamDeserializer.DESER}。
     *
     * @return 默认反序列化器
     */
    @Override
    protected Deserializer getDefaultDeserializer(Class cl) {
        if (InputStream.class.equals(cl)) {
            return InputStreamDeserializer.DESER;
        }

        try {
            // pre-check if class is allow
            defaultSerializeClassChecker.loadClass(getClassLoader(), cl.getName());
        } catch (ClassNotFoundException e) {
            // ignore
        }

        checkSerializable(cl);

        if (RecordUtil.isRecord(cl)) {
            return new RecordDeserializer(cl, getFieldDeserializerFactory());
        } else {
            if (isEnableUnsafeSerializer()) {
                return new UnsafeDeserializer(cl, getFieldDeserializerFactory());
            } else return new JavaDeserializer(cl, getFieldDeserializerFactory());
        }
    }

    /**
     * 相关处理委托给 {@code Serializable.class.isAssignableFrom}。
     */
    private void checkSerializable(Class<?> cl) {
        // If class is Serializable => ok
        // If class has not implement Serializable
        //      If hessian check serializable => fail
        //      If dubbo class checker check serializable => fail
        //      If both hessian and dubbo class checker allow non-serializable => ok
        if (!Serializable.class.isAssignableFrom(cl)
                && (!isAllowNonSerializable() || defaultSerializeClassChecker.isCheckSerializable())) {
            throw new IllegalStateException(
                    "Serialized class " + cl.getName() + " must implement java.io.Serializable");
        }
    }
}
