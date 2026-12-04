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

import javax.tools.DiagnosticCollector;
import javax.tools.FileObject;
import javax.tools.ForwardingJavaFileManager;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileManager;
import javax.tools.JavaFileObject;
import javax.tools.JavaFileObject.Kind;
import javax.tools.SimpleJavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.StandardLocation;
import javax.tools.ToolProvider;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.AccessController;
import java.security.PrivilegedAction;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 在 Dubbo SPI 配置中以 {@code jdk} 登记到 {@link org.apache.dubbo.common.compiler.Compiler}。
 * 所在模块负责自适应扩展的运行时编译。
 *
 * JdkCompiler. (SPI, Singleton, ThreadSafe)
 */
public class JdkCompiler extends AbstractCompiler {

    /** 在 构造函数 中通过 {@code getStandardFileManager} 访问的 {@code JavaCompiler}。 */
    private final JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();

    /** 在 {@link #doCompile} 中通过 {@code getDiagnostics} 访问的 {@code DiagnosticCollector}。 */
    private final DiagnosticCollector<JavaFileObject> diagnosticCollector = new DiagnosticCollector<>();

    /** 类加载器。 */
    private final ClassLoaderImpl classLoader;

    /** 在 {@link #doCompile} 中通过 {@code putFileForInput} 访问的 {@code JavaFileManagerImpl}。 */
    private final JavaFileManagerImpl javaFileManager;

    /** 选项。 */
    private final List<String> options;

    private static final String DEFAULT_JAVA_VERSION = "1.8";

    /**
     * 构造默认选项。
     * 结果取自 {@code Arrays.asList("-source", javaVersion, "-target", javaVersion)}。
     */
    private static List<String> buildDefaultOptions(String javaVersion) {
        return Arrays.asList("-source", javaVersion, "-target", javaVersion);
    }

    /**
     * 构造默认选项。结果取自 {@code buildDefaultOptions(DEFAULT_JAVA_VERSION)}。
     */
    private static List<String> buildDefaultOptions() {
        return buildDefaultOptions(DEFAULT_JAVA_VERSION);
    }

    /**
     * 使用选项 创建 {@code JdkCompiler}。
     *
     * @param options 选项
     */
    public JdkCompiler(List<String> options) {
        this.options = new ArrayList<>(options);
        StandardJavaFileManager manager = compiler.getStandardFileManager(diagnosticCollector, null, null);
        final ClassLoader loader = Thread.currentThread().getContextClassLoader();
        if (loader instanceof URLClassLoader
                && (!"sun.misc.Launcher$AppClassLoader".equals(loader.getClass().getName()))) {
            try {
                URLClassLoader urlClassLoader = (URLClassLoader) loader;
                List<File> files = new ArrayList<>();
                for (URL url : urlClassLoader.getURLs()) {
                    files.add(new File(url.getFile()));
                }
                manager.setLocation(StandardLocation.CLASS_PATH, files);
            } catch (IOException e) {
                throw new IllegalStateException(e.getMessage(), e);
            }
        }
        classLoader = AccessController.doPrivileged(new PrivilegedAction<ClassLoaderImpl>() {
            @Override
            public ClassLoaderImpl run() {
                return new ClassLoaderImpl(loader);
            }
        });
        javaFileManager = new JavaFileManagerImpl(manager, classLoader);
    }

    /**
     * 沿用本类的构造流程，以 {@code buildDefaultOptions()} 作为委托参数。
     */
    public JdkCompiler() {
        this(buildDefaultOptions());
    }

    /**
     * 沿用本类的构造流程，以 {@code buildDefaultOptions(javaVersion)} 作为委托参数。
     */
    public JdkCompiler(String javaVersion) {
        this(buildDefaultOptions(javaVersion));
    }

    /**
     * {@code result == null || !result} 成立时抛出 {@code IllegalStateException}。
     * 相关处理委托给 {@code javaFileManager.putFileForInput}。
     *
     * @param name 名称
     * @param sourceCode 来源代码
     * @see org.apache.dubbo.common.compiler.support.AbstractCompiler
     */
    @Override
    public Class<?> doCompile(ClassLoader ignored, String name, String sourceCode) throws Throwable {
        int i = name.lastIndexOf('.');
        String packageName = i < 0 ? "" : name.substring(0, i);
        String className = i < 0 ? name : name.substring(i + 1);
        JavaFileObjectImpl javaFileObject = new JavaFileObjectImpl(className, sourceCode);
        javaFileManager.putFileForInput(
                StandardLocation.SOURCE_PATH, packageName, className + ClassUtils.JAVA_EXTENSION, javaFileObject);
        Boolean result = compiler.getTask(
                        null,
                        javaFileManager,
                        diagnosticCollector,
                        options,
                        null,
                        Collections.singletonList(javaFileObject))
                .call();
        if (result == null || !result) {
            throw new IllegalStateException(
                    "Compilation failed. class: " + name + ", diagnostics: " + diagnosticCollector.getDiagnostics());
        }
        return classLoader.loadClass(name);
    }

    /**
     * 自适应扩展的运行时编译中的 {@code JavaFileObjectImpl}。
     * 承接 {@code SimpleJavaFileObject} 的约定。
     */
    private static final class JavaFileObjectImpl extends SimpleJavaFileObject {

        /** 来源。保存 {@link #getCharContent} 返回的值。 */
        private final CharSequence source;

        /** 在 {@link #getByteCode} 中通过 {@code toByteArray} 访问的 {@code ByteArrayOutputStream}。 */
        private ByteArrayOutputStream bytecode;

        /**
         * 构造时保存来源。
         *
         * @param baseName 基础名称
         * @param source 来源
         */
        public JavaFileObjectImpl(final String baseName, final CharSequence source) {
            super(ClassUtils.toURI(baseName + ClassUtils.JAVA_EXTENSION), Kind.SOURCE);
            this.source = source;
        }

        /**
         * 使用名称、{@code kind} 创建 {@code JavaFileObjectImpl}。
         *
         * @param name 名称
         */
        JavaFileObjectImpl(final String name, final Kind kind) {
            super(ClassUtils.toURI(name), kind);
            source = null;
        }

        /**
         * 使用{@code uri}、{@code kind} 创建 {@code JavaFileObjectImpl}。
         */
        public JavaFileObjectImpl(URI uri, Kind kind) {
            super(uri, kind);
            source = null;
        }

        /**
         * 读取字符内容。来源为空时抛出 {@code UnsupportedOperationException}。
         *
         * @return 字符内容
         */
        @Override
        public CharSequence getCharContent(final boolean ignoreEncodingErrors) throws UnsupportedOperationException {
            if (source == null) {
                throw new UnsupportedOperationException("source == null");
            }
            return source;
        }

        /**
         * 新建并返回 {@code ByteArrayInputStream}。打开输入流。
         */
        @Override
        public InputStream openInputStream() {
            return new ByteArrayInputStream(getByteCode());
        }

        /**
         * 打开输出流。
         */
        @Override
        public OutputStream openOutputStream() {
            return bytecode = new ByteArrayOutputStream();
        }

        /**
         * 读取字节代码。结果取自 {@code bytecode.toByteArray()}。
         *
         * @return 字节代码
         */
        public byte[] getByteCode() {
            return bytecode.toByteArray();
        }
    }

    /**
     * 自适应扩展的运行时编译中的 {@code JavaFileManagerImpl}。
     * 承接 {@code ForwardingJavaFileManager} 的约定。
     */
    private static final class JavaFileManagerImpl extends ForwardingJavaFileManager<JavaFileManager> {

        /** 类加载器。保存 {@link #getClassLoader} 返回的值。 */
        private final ClassLoaderImpl classLoader;

        /** {@code fileObjects}的索引，映射类型为 {@code Map<URI, JavaFileObject>}。 */
        private final Map<URI, JavaFileObject> fileObjects = new HashMap<>();

        /**
         * 构造时保存类加载器。
         *
         * @param fileManager 文件管理器
         * @param classLoader 类加载器
         */
        public JavaFileManagerImpl(JavaFileManager fileManager, ClassLoaderImpl classLoader) {
            super(fileManager);
            this.classLoader = classLoader;
        }

        /**
         * {@code o}有值时返回 {@code o}。内部调用 {@link #uri}。
         */
        @Override
        public FileObject getFileForInput(Location location, String packageName, String relativeName)
                throws IOException {
            FileObject o = fileObjects.get(uri(location, packageName, relativeName));
            if (o != null) {
                return o;
            }
            return super.getFileForInput(location, packageName, relativeName);
        }

        /**
         * 将处理委托给下层对象。
         * 具体调用 {@code fileObjects.put(uri(location, packageName, relativeName), file)}。
         *
         * @param file 文件
         */
        public void putFileForInput(
                StandardLocation location, String packageName, String relativeName, JavaFileObject file) {
            fileObjects.put(uri(location, packageName, relativeName), file);
        }

        /**
         * 结果取自 {@code ClassUtils.toURI(location.getName() + '/' + packageName + '/' + relativeName)}。
         */
        private URI uri(Location location, String packageName, String relativeName) {
            return ClassUtils.toURI(location.getName() + '/' + packageName + '/' + relativeName);
        }

        /**
         * 通过 {@code classLoader} 追加条目。
         *
         * @param qualifiedName 全限定名称
         * @param outputFile 输出文件
         */
        @Override
        public JavaFileObject getJavaFileForOutput(
                Location location, String qualifiedName, Kind kind, FileObject outputFile) throws IOException {
            JavaFileObject file = new JavaFileObjectImpl(qualifiedName, kind);
            classLoader.add(qualifiedName, file);
            return file;
        }

        /**
         * 读取类加载器。
         *
         * @return 类加载器
         */
        @Override
        public ClassLoader getClassLoader(JavaFileManager.Location location) {
            return classLoader;
        }

        /**
         * {@code file instanceof JavaFileObjectImpl} 成立时返回 {@code file.getName()}。
         * 相关处理委托给 {@code super.inferBinaryName}。
         *
         * @param file 文件
         */
        @Override
        public String inferBinaryName(Location loc, JavaFileObject file) {
            if (file instanceof JavaFileObjectImpl) {
                return file.getName();
            }
            return super.inferBinaryName(loc, file);
        }

        /**
         * 通过 {@code files} 追加条目。
         */
        @Override
        public Iterable<JavaFileObject> list(Location location, String packageName, Set<Kind> kinds, boolean recurse)
                throws IOException {
            Iterable<JavaFileObject> result = super.list(location, packageName, kinds, recurse);

            ClassLoader contextClassLoader = Thread.currentThread().getContextClassLoader();

            ArrayList<JavaFileObject> files = new ArrayList<>();

            if (location == StandardLocation.CLASS_PATH && kinds.contains(JavaFileObject.Kind.CLASS)) {
                for (JavaFileObject file : fileObjects.values()) {
                    if (file.getKind() == Kind.CLASS && file.getName().startsWith(packageName)) {
                        files.add(file);
                    }
                }

                files.addAll(classLoader.files());
            } else if (location == StandardLocation.SOURCE_PATH && kinds.contains(JavaFileObject.Kind.SOURCE)) {
                for (JavaFileObject file : fileObjects.values()) {
                    if (file.getKind() == Kind.SOURCE && file.getName().startsWith(packageName)) {
                        files.add(file);
                    }
                }
            }

            for (JavaFileObject file : result) {
                files.add(file);
            }

            return files;
        }
    }

    /**
     * 保存自适应扩展的运行时编译所需的{@code classes}。相关操作从 {@code loadClass} 进入。
     */
    private static final class ClassLoaderImpl extends ClassLoader {

        /** {@code classes}的索引，映射类型为 {@code Map<String, JavaFileObject>}。 */
        private final Map<String, JavaFileObject> classes = new HashMap<>();

        /**
         * 将 {@code parentClassLoader} 传给父类构造器。
         *
         * @param parentClassLoader 父级类加载器
         */
        ClassLoaderImpl(final ClassLoader parentClassLoader) {
            super(parentClassLoader);
        }

        /**
         * 结果取自 {@code Collections.unmodifiableCollection(classes.values())}。
         */
        Collection<JavaFileObject> files() {
            return Collections.unmodifiableCollection(classes.values());
        }

        /**
         * 查找类。
         * 相关处理委托给 {@code org.apache.dubbo.common.utils.ClassUtils.forNameWithCallerClassLoader}。
         *
         * @param qualifiedClassName 全限定类名称
         * @return 对应的 Java 类型
         */
        @Override
        protected Class<?> findClass(final String qualifiedClassName) throws ClassNotFoundException {
            JavaFileObject file = classes.get(qualifiedClassName);
            if (file != null) {
                byte[] bytes = ((JavaFileObjectImpl) file).getByteCode();
                return defineClass(qualifiedClassName, bytes, 0, bytes.length);
            }
            try {
                return org.apache.dubbo.common.utils.ClassUtils.forNameWithCallerClassLoader(
                        qualifiedClassName, getClass());
            } catch (ClassNotFoundException nf) {
                return super.findClass(qualifiedClassName);
            }
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code classes.put(qualifiedClassName, javaFile)}。
         *
         * @param qualifiedClassName 全限定类名称
         */
        void add(final String qualifiedClassName, final JavaFileObject javaFile) {
            classes.put(qualifiedClassName, javaFile);
        }

        /**
         * 加载类。结果取自 {@code super.loadClass(name, resolve)}。
         *
         * @param name 名称
         * @return 对应的 Java 类型
         */
        @Override
        protected synchronized Class<?> loadClass(final String name, final boolean resolve)
                throws ClassNotFoundException {
            return super.loadClass(name, resolve);
        }

        /**
         * 相关处理委托给 {@code name.endsWith}。
         *
         * @param name 名称
         */
        @Override
        public InputStream getResourceAsStream(final String name) {
            if (name.endsWith(ClassUtils.CLASS_EXTENSION)) {
                String qualifiedClassName = name.substring(0, name.length() - ClassUtils.CLASS_EXTENSION.length())
                        .replace('/', '.');
                JavaFileObjectImpl file = (JavaFileObjectImpl) classes.get(qualifiedClassName);
                if (file != null) {
                    return new ByteArrayInputStream(file.getByteCode());
                }
            }
            return super.getResourceAsStream(name);
        }
    }
}
