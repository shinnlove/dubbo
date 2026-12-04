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
package org.apache.dubbo.test.check.registrycenter.context;

import org.apache.dubbo.test.check.registrycenter.Context;
import org.apache.dubbo.test.check.registrycenter.config.ZookeeperConfig;

import java.nio.file.Path;

/**
 * 服务注册与发现中的 {@code ZookeeperContext}。
 * 承接 {@link org.apache.dubbo.test.check.registrycenter.Context} 的约定。
 *
 * The global context for zookeeper.
 */
public class ZookeeperContext implements Context {

    /**
     * 配置。
     *
     * The config of zookeeper.
     */
    private ZookeeperConfig config = new ZookeeperConfig();

    /**
     * 来源文件。由 {@link #setSourceFile} 更新，{@link #getSourceFile} 读取。
     *
     * The the source file path of downloaded zookeeper binary archive.
     */
    private Path sourceFile;

    /**
     * 由 {@link #setUnpackedDirectory} 更新，{@link #getUnpackedDirectory} 读取。
     *
     * The directory after unpacked zookeeper archive binary file.
     */
    private String unpackedDirectory;

    /**
     * 设置来源文件。
     *
     * Sets the source file path of downloaded zookeeper binary archive.
     *
     * @param sourceFile 来源文件
     */
    public void setSourceFile(Path sourceFile) {
        this.sourceFile = sourceFile;
    }

    /**
     * 读取来源文件。
     *
     * Returns the source file path of downloaded zookeeper binary archive.
     *
     * @return 来源文件
     */
    public Path getSourceFile() {
        return this.sourceFile;
    }

    /**
     * 返回字段 {@code unpackedDirectory}。
     *
     * Returns the directory after unpacked zookeeper archive binary file.
     */
    public String getUnpackedDirectory() {
        return unpackedDirectory;
    }

    /**
     * 将 {@code unpackedDirectory} 保存到字段 {@code unpackedDirectory}。
     *
     * Sets the directory after unpacked zookeeper archive binary file.
     */
    public void setUnpackedDirectory(String unpackedDirectory) {
        this.unpackedDirectory = unpackedDirectory;
    }

    /**
     * 读取版本。结果取自 {@code config.getVersion()}。
     *
     * Returns the zookeeper's version.
     *
     * @return 版本
     */
    public String getVersion() {
        return config.getVersion();
    }

    /**
     * 结果取自 {@code config.getClientPorts()}。
     *
     * Returns the client ports of zookeeper.
     */
    public int[] getClientPorts() {
        return config.getClientPorts();
    }

    /**
     * 结果取自 {@code config.getAdminServerPorts()}。
     *
     * Returns the admin server ports of zookeeper.
     */
    public int[] getAdminServerPorts() {
        return config.getAdminServerPorts();
    }
}
