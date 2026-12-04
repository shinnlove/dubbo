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
import java.util.Collection;
import java.util.List;

/**
 * 保存Dubbo 的 Maven 构建所需的{@code protocExecutable}、{@code protoSourceDirs}、{@code protoFiles}。
 */
public class ProtocMetaData {

    /** 由 {@link #setProtocExecutable} 更新，{@link #getProtocExecutable} 读取。 */
    private String protocExecutable;

    /** 由 {@link #setProtoSourceDirs} 更新，{@link #getProtoSourceDirs} 读取。 */
    private Collection<File> protoSourceDirs;

    /** 由 {@link #setProtoFiles} 更新，{@link #getProtoFiles} 读取。 */
    private List<File> protoFiles;

    /** 由 {@link #setOutputDir} 更新，{@link #getOutputDir} 读取。 */
    private File outputDir;

    /** 由 {@link #setDubboProtocPlugin} 更新，{@link #getDubboProtocPlugin} 读取。 */
    private DubboProtocPlugin dubboProtocPlugin;

    public ProtocMetaData() {}

    /**
     * 构造时保存{@code protocExecutable}、{@code protoSourceDirs}、{@code protoFiles}。
     */
    public ProtocMetaData(
            String protocExecutable,
            Collection<File> protoSourceDirs,
            List<File> protoFiles,
            File outputDir,
            DubboProtocPlugin dubboProtocPlugin) {
        this.protocExecutable = protocExecutable;
        this.protoSourceDirs = protoSourceDirs;
        this.protoFiles = protoFiles;
        this.outputDir = outputDir;
        this.dubboProtocPlugin = dubboProtocPlugin;
    }

    /**
     * 返回字段 {@code protocExecutable}。
     */
    public String getProtocExecutable() {
        return protocExecutable;
    }

    /**
     * 将 {@code protocExecutable} 保存到字段 {@code protocExecutable}。
     */
    public void setProtocExecutable(String protocExecutable) {
        this.protocExecutable = protocExecutable;
    }

    /**
     * 返回字段 {@code protoSourceDirs}。
     */
    public Collection<File> getProtoSourceDirs() {
        return protoSourceDirs;
    }

    /**
     * 将 {@code protoSourceDirs} 保存到字段 {@code protoSourceDirs}。
     */
    public void setProtoSourceDirs(Collection<File> protoSourceDirs) {
        this.protoSourceDirs = protoSourceDirs;
    }

    /**
     * 返回字段 {@code protoFiles}。
     */
    public List<File> getProtoFiles() {
        return protoFiles;
    }

    /**
     * 将 {@code protoFiles} 保存到字段 {@code protoFiles}。
     */
    public void setProtoFiles(List<File> protoFiles) {
        this.protoFiles = protoFiles;
    }

    /**
     * 返回字段 {@code outputDir}。
     */
    public File getOutputDir() {
        return outputDir;
    }

    /**
     * 将 {@code outputDir} 保存到字段 {@code outputDir}。
     */
    public void setOutputDir(File outputDir) {
        this.outputDir = outputDir;
    }

    /**
     * 返回字段 {@code dubboProtocPlugin}。
     */
    public DubboProtocPlugin getDubboProtocPlugin() {
        return dubboProtocPlugin;
    }

    /**
     * 将 {@code dubboProtocPlugin} 保存到字段 {@code dubboProtocPlugin}。
     */
    public void setDubboProtocPlugin(DubboProtocPlugin dubboProtocPlugin) {
        this.dubboProtocPlugin = dubboProtocPlugin;
    }
}
