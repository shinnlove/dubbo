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
package org.apache.dubbo.common.serialize.fastjson2;

import org.apache.dubbo.common.aot.NativeDetector;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ScopeClassLoaderListener;

import java.util.concurrent.ConcurrentHashMap;

import com.alibaba.fastjson2.JSONFactory;
import com.alibaba.fastjson2.reader.ObjectReaderCreator;
import com.alibaba.fastjson2.reader.ObjectReaderCreatorASM;
import com.alibaba.fastjson2.writer.ObjectWriterCreator;
import com.alibaba.fastjson2.writer.ObjectWriterCreatorASM;

/**
 * 对象序列化中的管理器。
 * 承接 {@link org.apache.dubbo.rpc.model.ScopeClassLoaderListener} 的约定。
 */
public class Fastjson2CreatorManager implements ScopeClassLoaderListener<FrameworkModel> {

    /**
     * An empty classLoader used when classLoader is system classLoader. Prevent the NPE.
     */
    private static final ClassLoader SYSTEM_CLASSLOADER_KEY = new ClassLoader() {};

    /** 读取器映射表的索引，映射类型为 {@code ConcurrentHashMap<ClassLoader, ObjectReaderCreator>}。 */
    private final ConcurrentHashMap<ClassLoader, ObjectReaderCreator> readerMap = new ConcurrentHashMap<>();

    /** 写入器映射表的索引，映射类型为 {@code ConcurrentHashMap<ClassLoader, ObjectWriterCreator>}。 */
    private final ConcurrentHashMap<ClassLoader, ObjectWriterCreator> writerMap = new ConcurrentHashMap<>();

    /**
     * 使用框架作用域模型 创建 {@code Fastjson2CreatorManager}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public Fastjson2CreatorManager(FrameworkModel frameworkModel) {
        frameworkModel.addClassLoaderListener(this);
    }

    /**
     * 相关处理委托给 {@code JSONFactory.setContextReaderCreator}。
     *
     * @param classLoader 类加载器
     */
    public void setCreator(ClassLoader classLoader) {
        if (classLoader == null) {
            classLoader = SYSTEM_CLASSLOADER_KEY;
        }
        if (NativeDetector.inNativeImage()) {
            JSONFactory.setContextReaderCreator(readerMap.putIfAbsent(classLoader, ObjectReaderCreator.INSTANCE));
            JSONFactory.setContextWriterCreator(writerMap.putIfAbsent(classLoader, ObjectWriterCreator.INSTANCE));
        } else {
            JSONFactory.setContextReaderCreator(
                    ConcurrentHashMapUtils.computeIfAbsent(readerMap, classLoader, ObjectReaderCreatorASM::new));
            JSONFactory.setContextWriterCreator(
                    ConcurrentHashMapUtils.computeIfAbsent(writerMap, classLoader, ObjectWriterCreatorASM::new));
        }
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param scopeModel 当前作用域模型
     * @param classLoader 类加载器
     * @see org.apache.dubbo.rpc.model.ScopeClassLoaderListener#onAddClassLoader
     */
    @Override
    public void onAddClassLoader(FrameworkModel scopeModel, ClassLoader classLoader) {
        // nop
    }

    /**
     * 通过 {@code readerMap} 移除相应条目。
     *
     * @param scopeModel 当前作用域模型
     * @param classLoader 类加载器
     * @see org.apache.dubbo.rpc.model.ScopeClassLoaderListener#onRemoveClassLoader
     */
    @Override
    public void onRemoveClassLoader(FrameworkModel scopeModel, ClassLoader classLoader) {
        readerMap.remove(classLoader);
        writerMap.remove(classLoader);
    }
}
