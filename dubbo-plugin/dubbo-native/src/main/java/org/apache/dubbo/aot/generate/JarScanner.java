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
package org.apache.dubbo.aot.generate;

import java.io.File;
import java.net.JarURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * 保存预编译元数据所需的类名称缓存、{@code classesCache}、资源路径缓存。
 *
 * A scanner that scan the dependent jar packages
 * to obtain the classes source and resources in them.
 */
public class JarScanner {

    /** 字符串常量，取值为 {@code "org/apache/dubbo"}。 */
    private static final String PACKAGE_NAME_PREFIX = "org/apache/dubbo";

    /** 类名称缓存的索引，映射类型为 {@code Map<String, String>}。 */
    private final Map<String, String> classNameCache;

    /** {@code classesCache}的索引，映射类型为 {@code Map<String, Class<?>>}。 */
    private Map<String, Class<?>> classesCache;

    /** 资源路径缓存。保存 {@link #getResourcePath} 返回的值。 */
    private final List<String> resourcePathCache;

    /**
     * 内部调用 {@link #forNames}。
     */
    protected Map<String, Class<?>> getClasses() {
        if (classesCache == null || classesCache.size() == 0) {
            this.classesCache = forNames(classNameCache.values());
        }
        return classesCache;
    }

    /**
     * 初始化 {@code JarScanner}。内部调用 {@link #scanURL}。
     */
    public JarScanner() {
        classNameCache = new HashMap<>();
        resourcePathCache = new ArrayList<>();
        scanURL(PACKAGE_NAME_PREFIX);
    }

    /**
     * 相关处理委托给 {@code classNames.forEach}。
     *
     * @param classNames 类名称集合
     */
    protected Map<String, Class<?>> forNames(Collection<String> classNames) {
        Map<String, Class<?>> classes = new HashMap<>();
        classNames.forEach((it) -> {
            try {
                Class<?> c = Class.forName(it);
                classes.put(it, c);
            } catch (Throwable ignored) {
            }
        });
        return classes;
    }

    /**
     * 内部调用 {@link #scanFile}。
     *
     * @param prefixName 前缀名称
     */
    private void scanURL(String prefixName) {
        try {
            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            Enumeration<URL> resources = classLoader.getResources(prefixName);
            while (resources.hasMoreElements()) {
                URL resource = resources.nextElement();
                String protocol = resource.getProtocol();
                if ("file".equals(protocol)) {
                    scanFile(resource.getPath());
                } else if ("jar".equals(protocol)) {
                    try (JarFile jar = ((JarURLConnection) resource.openConnection()).getJarFile()) {
                        scanJar(jar);
                    }
                }
            }
        } catch (Throwable ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * 内部调用 {@link #matchedDubboClasses}。
     *
     * @param resource 资源
     */
    private void scanFile(String resource) {
        File directory = new File(resource);
        File[] listFiles = directory.listFiles();
        if (listFiles != null) {
            for (File file : listFiles) {
                if (file.isDirectory()) {
                    scanFile(file.getPath());
                } else {
                    String path = file.getPath();
                    if (matchedDubboClasses(path)) {
                        classNameCache.put(path, toClassName(path));
                    }
                }
            }
        }
    }

    /**
     * 内部调用 {@link #matchedDubboClasses}。
     */
    private void scanJar(JarFile jar) {
        Enumeration<JarEntry> entry = jar.entries();
        JarEntry jarEntry;
        String name;
        while (entry.hasMoreElements()) {
            jarEntry = entry.nextElement();
            name = jarEntry.getName();

            if (name.charAt(0) == '/') {
                name = name.substring(1);
            }

            if (jarEntry.isDirectory()) {
                continue;
            }

            if (matchedDubboClasses(name)) {
                classNameCache.put(name, toClassName(name));
            } else {
                resourcePathCache.add(name);
            }
        }
    }

    /**
     * 读取资源路径缓存。
     *
     * @return 资源路径
     */
    protected List<String> getResourcePath() {
        return resourcePathCache;
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code path.startsWith(PACKAGE_NAME_PREFIX) && path.endsWith(".class")}。
     *
     * @param path 路径
     * @return 条件是否成立
     */
    private boolean matchedDubboClasses(String path) {
        return path.startsWith(PACKAGE_NAME_PREFIX) && path.endsWith(".class");
    }

    /**
     * 转换为类名。相关处理委托给 {@code path.contains}。
     *
     * @param path 路径
     */
    private String toClassName(String path) {
        return path.contains(File.separator)
                ? path.substring(0, path.length() - 6).replace(File.separator, ".")
                : path.substring(0, path.length() - 6).replace("/", ".");
    }
}
