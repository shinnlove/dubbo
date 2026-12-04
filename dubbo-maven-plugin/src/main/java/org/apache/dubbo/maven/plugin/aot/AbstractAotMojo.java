/*
 * Copyright 2012-2022 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.dubbo.maven.plugin.aot;


import org.apache.maven.execution.MavenSession;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Component;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.shared.artifact.filter.collection.ArtifactsFilter;
import org.apache.maven.toolchain.ToolchainManager;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticListener;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 预编译元数据中的 {@code AbstractAotMojo}。
 * 承接 {@link org.apache.dubbo.maven.plugin.aot.AbstractDependencyFilterMojo} 的约定。
 * 主要处理入口为 {@code execute}。
 *
 * Abstract base class for AOT processing MOJOs.
 */
public abstract class AbstractAotMojo extends AbstractDependencyFilterMojo {

    /**
     * The current Maven session. This is used for toolchain manager API calls.
     */
    @Parameter(defaultValue = "${session}", readonly = true)
    private MavenSession session;

    /**
     * The toolchain manager to use to locate a custom JDK.
     */
    @Component
    private ToolchainManager toolchainManager;

    /**
     * Skip the execution.
     */
    @Parameter(property = "dubbo.aot.skip", defaultValue = "false")
    private boolean skip;

    /**
     * {@code systemPropertyVariables}的索引，映射类型为 {@code Map<String, String>}。
     *
     * List of JVM system properties to pass to the AOT process.
     */
    @Parameter
    private Map<String, String> systemPropertyVariables;

    /**
     * JVM arguments that should be associated with the AOT process. On command line, make
     * sure to wrap multiple values between quotes.
     */
    @Parameter(property = "dubbo.aot.jvmArguments")
    private String jvmArguments;


    /**
     * Arguments that should be provided to the AOT compile process. On command line, make
     * sure to wrap multiple values between quotes.
     */
    @Parameter(property = "dubbo.aot.compilerArguments")
    private String compilerArguments;

    /**
     * 内部调用 {@link #executeAot}。
     */
    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        if (this.skip) {
            getLog().debug("Skipping AOT execution as per configuration");
            return;
        }
        try {
            executeAot();
        } catch (Exception ex) {
            throw new MojoExecutionException(ex.getMessage(), ex);
        }
    }

    protected abstract void executeAot() throws Exception;

    /**
     * 相关处理委托给 {@code CommandLineBuilder.forMainClass}。
     *
     * @param classPath 类路径
     * @param processorClassName 处理器类名称
     * @param arguments 实参数组
     */
    protected void generateAotAssets(URL[] classPath, String processorClassName, String... arguments) throws Exception {
        List<String> command = CommandLineBuilder.forMainClass(processorClassName)
            .withSystemProperties(this.systemPropertyVariables)
            .withJvmArguments(new RunArguments(this.jvmArguments).asArray()).withClasspath(classPath)
            .withArguments(arguments).build();
        if (getLog().isDebugEnabled()) {
            getLog().debug("Generating AOT assets using command: " + command);
        }
        JavaProcessExecutor processExecutor = new JavaProcessExecutor(this.session, this.toolchainManager);
        getLog().info("dir: " + this.project.getBasedir());
        processExecutor.run(this.project.getBasedir(), command, Collections.emptyMap());
    }

    /**
     * {@code sourceFiles.isEmpty()} 成立时直接结束处理。通过 {@code options} 追加条目。
     *
     * @param classPath 类路径
     * @param outputDirectory 输出调用目录
     */
    protected final void compileSourceFiles(URL[] classPath, File sourcesDirectory, File outputDirectory)
        throws Exception {
        List<File> sourceFiles;
        try (Stream<Path> pathStream = Files.walk(sourcesDirectory.toPath())) {
            sourceFiles = pathStream.filter(Files::isRegularFile).map(Path::toFile).collect(Collectors.toList());
        }
        if (sourceFiles.isEmpty()) {
            return;
        }
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        try (StandardJavaFileManager fileManager = compiler.getStandardFileManager(null, null, null)) {
            JavaCompilerPluginConfiguration compilerConfiguration = new JavaCompilerPluginConfiguration(this.project);
            List<String> options = new ArrayList<>();
            options.add("-cp");
            options.add(CommandLineBuilder.ClasspathBuilder.build(Arrays.asList(classPath)));
            options.add("-d");
            options.add(outputDirectory.toPath().toAbsolutePath().toString());
            String releaseVersion = compilerConfiguration.getReleaseVersion();
            if (releaseVersion != null) {
                options.add("--release");
                options.add(releaseVersion);
            }
            else {
                options.add("--source");
                options.add(compilerConfiguration.getSourceMajorVersion());
                options.add("--target");
                options.add(compilerConfiguration.getTargetMajorVersion());
            }
            options.addAll(new RunArguments(this.compilerArguments).getArgs());
            Iterable<? extends JavaFileObject> compilationUnits = fileManager.getJavaFileObjectsFromFiles(sourceFiles);
            Errors errors = new Errors();
            JavaCompiler.CompilationTask task = compiler.getTask(null, fileManager, errors, options, null, compilationUnits);
            boolean result = task.call();
            if (!result || errors.hasReportedErrors()) {
                throw new IllegalStateException("Unable to compile generated source" + errors);
            }
        }
    }

    /**
     * 读取类路径。相关处理委托给 {@code urls.addAll}。
     *
     * @return 类路径
     */
    protected final List<URL> getClassPath(File[] directories, ArtifactsFilter... artifactFilters)
        throws MojoExecutionException {
        List<URL> urls = new ArrayList<>();
        Arrays.stream(directories).map(this::toURL).forEach(urls::add);
        urls.addAll(getDependencyURLs(artifactFilters));
        return urls;
    }

    /**
     * {@code !Files.exists(from)} 成立时直接结束处理。相关处理委托给 {@code Files.exists}。
     */
    protected final void copyAll(Path from, Path to) throws IOException {
        if (!Files.exists(from)) {
            return;
        }
        List<Path> files;
        try (Stream<Path> pathStream = Files.walk(from)) {
            files = pathStream.filter(Files::isRegularFile).collect(Collectors.toList());
        }
        for (Path file : files) {
            String relativeFileName = file.subpath(from.getNameCount(), file.getNameCount()).toString();
            getLog().debug("Copying '" + relativeFileName + "' to " + to);
            Path target = to.resolve(relativeFileName);
            Files.createDirectories(target.getParent());
            Files.copy(file, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /**
     * 预编译元数据中的 {@code Errors}。承接 {@code DiagnosticListener} 的约定。
     *
     * {@link DiagnosticListener} used to collect errors.
     */
    protected static class Errors implements DiagnosticListener<JavaFileObject> {

        /** 消息。 */
        private final StringBuilder message = new StringBuilder();

        /**
         * 相关处理委托给 {@code diagnostic.getKind}。
         */
        @Override
        public void report(Diagnostic<? extends JavaFileObject> diagnostic) {
            if (diagnostic.getKind() == Diagnostic.Kind.ERROR) {
                this.message.append("\n");
                this.message.append(diagnostic.getMessage(Locale.getDefault()));
                if (diagnostic.getSource() != null) {
                    this.message.append(" ");
                    this.message.append(diagnostic.getSource().getName());
                    this.message.append(" ");
                    this.message.append(diagnostic.getLineNumber()).append(":").append(diagnostic.getColumnNumber());
                }
            }
        }

        /**
         * 检查当前状态。判定条件为 {@code this.message.length() > 0}。
         *
         * @return 条件是否成立
         */
        boolean hasReportedErrors() {
            return this.message.length() > 0;
        }

        /**
         * 转换为字符串。结果取自 {@code this.message.toString()}。
         */
        @Override
        public String toString() {
            return this.message.toString();
        }

    }

}
