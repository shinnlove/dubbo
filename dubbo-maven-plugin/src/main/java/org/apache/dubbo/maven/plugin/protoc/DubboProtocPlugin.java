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
package org.apache.dubbo.maven.plugin.protoc;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 保存Dubbo 的 Maven 构建所需的标识、主入口类、Dubbo版本。
 */
public class DubboProtocPlugin {

    /** 标识。由 {@link #setId} 更新，{@link #getId} 读取。 */
    private String id;

    /** 主入口类。由 {@link #setMainClass} 更新，{@link #getMainClass} 读取。 */
    private String mainClass;

    /** Dubbo版本。由 {@link #setDubboVersion} 更新，{@link #getDubboVersion} 读取。 */
    private String dubboVersion;

    /** 由 {@link #setJavaHome} 更新，{@link #getJavaHome} 读取。 */
    private String javaHome;

    /** 由 {@link #setPluginDirectory} 更新，{@link #getPluginDirectory} 读取。 */
    private File pluginDirectory;

    /** 由 {@link #setResolvedJars} 更新，{@link #getResolvedJars} 读取。 */
    private List<File> resolvedJars = new ArrayList<>();

    /** 实参数组。由 {@link #setArgs} 更新，{@link #getArgs} 读取。 */
    private List<String> args = new ArrayList<>();

    /** 由 {@link #setJvmArgs} 更新，{@link #getJvmArgs} 读取。 */
    private List<String> jvmArgs = new ArrayList<>();

    /** 由 {@link #setProtocPlugin} 更新，{@link #getProtocPlugin} 读取。 */
    private File protocPlugin = null;

    public DubboProtocPlugin() {}

    /**
     * 读取标识。
     *
     * @return 标识
     */
    public String getId() {
        return id;
    }

    /**
     * 设置标识。
     *
     * @param id 标识
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * 读取主入口类。
     *
     * @return 主入口类
     */
    public String getMainClass() {
        return mainClass;
    }

    /**
     * 设置主入口类。
     *
     * @param mainClass 主入口类
     */
    public void setMainClass(String mainClass) {
        this.mainClass = mainClass;
    }

    /**
     * 读取Dubbo版本。
     *
     * @return Dubbo版本
     */
    public String getDubboVersion() {
        return dubboVersion;
    }

    /**
     * 设置Dubbo版本。
     *
     * @param dubboVersion Dubbo版本
     */
    public void setDubboVersion(String dubboVersion) {
        this.dubboVersion = dubboVersion;
    }

    /**
     * 返回字段 {@code javaHome}。
     */
    public String getJavaHome() {
        return javaHome;
    }

    /**
     * 将 {@code javaHome} 保存到字段 {@code javaHome}。
     */
    public void setJavaHome(String javaHome) {
        this.javaHome = javaHome;
    }

    /**
     * 返回字段 {@code pluginDirectory}。
     */
    public File getPluginDirectory() {
        return pluginDirectory;
    }

    /**
     * 将 {@code pluginDirectory} 保存到字段 {@code pluginDirectory}。
     */
    public void setPluginDirectory(File pluginDirectory) {
        this.pluginDirectory = pluginDirectory;
    }

    /**
     * 返回字段 {@code resolvedJars}。
     */
    public List<File> getResolvedJars() {
        return resolvedJars;
    }

    /**
     * 将 {@code resolvedJars} 保存到字段 {@code resolvedJars}。
     */
    public void setResolvedJars(List<File> resolvedJars) {
        this.resolvedJars = resolvedJars;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code resolvedJars.add(jar)}。
     */
    public void addResolvedJar(File jar) {
        resolvedJars.add(jar);
    }

    /**
     * 读取实参数组。
     *
     * @return 实参数组
     */
    public List<String> getArgs() {
        return args;
    }

    /**
     * 设置实参数组。
     *
     * @param args 实参数组
     */
    public void setArgs(List<String> args) {
        this.args = args;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code args.add(arg)}。
     */
    public void addArg(String arg) {
        args.add(arg);
    }

    /**
     * 返回字段 {@code jvmArgs}。
     */
    public List<String> getJvmArgs() {
        return jvmArgs;
    }

    /**
     * 将 {@code jvmArgs} 保存到字段 {@code jvmArgs}。
     */
    public void setJvmArgs(List<String> jvmArgs) {
        this.jvmArgs = jvmArgs;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code jvmArgs.add(jvmArg)}。
     */
    public void addJvmArg(String jvmArg) {
        jvmArgs.add(jvmArg);
    }

    /**
     * 返回路径中使用 {@code "protoc-gen-" + id} 作为结果。
     */
    public String getPluginName() {
        return "protoc-gen-" + id;
    }

    /**
     * 返回字段 {@code protocPlugin}。
     */
    public File getProtocPlugin() {
        return protocPlugin;
    }

    /**
     * 将 {@code protocPlugin} 保存到字段 {@code protocPlugin}。
     */
    public void setProtocPlugin(File protocPlugin) {
        this.protocPlugin = protocPlugin;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "DubboProtocPlugin{" + "id='"
                + id + '\'' + ", mainClass='"
                + mainClass + '\'' + ", dubboVersion='"
                + dubboVersion + '\'' + ", javaHome='"
                + javaHome + '\'' + ", pluginDirectory="
                + pluginDirectory + ", resolvedJars="
                + resolvedJars + ", args="
                + args + ", jvmArgs="
                + jvmArgs + ", protocPlugin="
                + protocPlugin + '}';
    }
}
