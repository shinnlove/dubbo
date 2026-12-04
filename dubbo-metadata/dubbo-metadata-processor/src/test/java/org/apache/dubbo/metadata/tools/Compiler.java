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
package org.apache.dubbo.metadata.tools;

import javax.annotation.processing.Processor;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.StandardLocation;
import javax.tools.ToolProvider;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import static java.util.Arrays.asList;

/**
 * The Java Compiler
 */
public class Compiler {

    /** 测试使用的来源调用目录。 */
    private final File sourceDirectory;

    /** 保存 {@code getJavaCompiler} 返回的值。 */
    private final JavaCompiler javaCompiler;

    private final StandardJavaFileManager javaFileManager;

    private final Set<Processor> processors = new LinkedHashSet<>();

    /**
     * 沿用本类的构造流程，以 {@code defaultTargetDirectory()} 作为委托参数。
     */
    public Compiler() throws IOException {
        this(defaultTargetDirectory());
    }

    /**
     * 沿用本类的构造流程，以 {@code defaultSourceDirectory(), targetDirectory} 作为委托参数。
     *
     * @param targetDirectory 目标调用目录
     */
    public Compiler(File targetDirectory) throws IOException {
        this(defaultSourceDirectory(), targetDirectory);
    }

    /**
     * 构造时保存来源调用目录。
     *
     * @param sourceDirectory 来源调用目录
     * @param targetDirectory 目标调用目录
     */
    public Compiler(File sourceDirectory, File targetDirectory) throws IOException {
        this.sourceDirectory = sourceDirectory;
        this.javaCompiler = ToolProvider.getSystemJavaCompiler();
        this.javaFileManager = javaCompiler.getStandardFileManager(null, null, null);
        this.javaFileManager.setLocation(StandardLocation.CLASS_OUTPUT, Collections.singleton(targetDirectory));
        this.javaFileManager.setLocation(StandardLocation.SOURCE_OUTPUT, Collections.singleton(targetDirectory));
    }

    /**
     * 新建并返回 {@code File}。
     */
    private static File defaultSourceDirectory() {
        return new File(defaultRootDirectory(), "src/test/java");
    }

    /**
     * 结果取自 {@code detectClassPath(Compiler.class).getParentFile().getParentFile()}。
     */
    private static File defaultRootDirectory() {
        return detectClassPath(Compiler.class).getParentFile().getParentFile();
    }

    /**
     * 内部调用 {@code defaultRootDirectory}。
     */
    private static File defaultTargetDirectory() {
        File dir = new File(defaultRootDirectory(), "target/generated-classes");
        dir.mkdirs();
        return dir;
    }

    /**
     * {@code "file".equals(classFileURL.getProtocol())} 成立时返回 {@code new File(classFileURL.getPath())}。
     * 相关处理委托给 {@code targetClass.getProtectionDomain}。
     *
     * @param targetClass 目标类
     */
    private static File detectClassPath(Class<?> targetClass) {
        URL classFileURL = targetClass.getProtectionDomain().getCodeSource().getLocation();
        if ("file".equals(classFileURL.getProtocol())) {
            return new File(classFileURL.getPath());
        } else {
            throw new RuntimeException("No support");
        }
    }

    /**
     * 相关处理委托给 {@code this.processors.addAll}。
     */
    public Compiler processors(Processor... processors) {
        this.processors.addAll(asList(processors));
        return this;
    }

    /**
     * 内部调用 {@code javaSourceFile}。
     */
    private Iterable<? extends JavaFileObject> getJavaFileObjects(Class<?>... sourceClasses) {
        int size = sourceClasses == null ? 0 : sourceClasses.length;
        File[] javaSourceFiles = new File[size];
        for (int i = 0; i < size; i++) {
            File javaSourceFile = javaSourceFile(sourceClasses[i].getName());
            javaSourceFiles[i] = javaSourceFile;
        }
        return javaFileManager.getJavaFileObjects(javaSourceFiles);
    }

    /**
     * 相关处理委托给 {@code sourceClassName.replace}。
     *
     * @param sourceClassName 来源类名称
     */
    private File javaSourceFile(String sourceClassName) {
        String javaSourceFilePath = sourceClassName.replace('.', '/').concat(".java");
        return new File(sourceDirectory, javaSourceFilePath);
    }

    /**
     * 内部调用 {@code getJavaFileObjects}。
     *
     * @return 条件是否成立
     */
    public boolean compile(Class<?>... sourceClasses) {
        JavaCompiler.CompilationTask task = javaCompiler.getTask(
                null,
                this.javaFileManager,
                null,
                asList("-parameters", "-Xlint:unchecked", "-nowarn", "-Xlint:deprecation"),
                //                null,
                null,
                getJavaFileObjects(sourceClasses));
        if (!processors.isEmpty()) {
            task.setProcessors(processors);
        }
        return task.call();
    }

    /**
     * 返回字段 {@code javaCompiler}。
     */
    public JavaCompiler getJavaCompiler() {
        return javaCompiler;
    }
}
