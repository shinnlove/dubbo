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
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Path;
import java.util.function.Consumer;

/**
 * 保存预编译元数据所需的基础路径、分组标识、{@code artifactId}。相关操作从 {@code writeTo} 进入。
 *
 * Write Write configuration metadata information in
 * {@link ResourceConfigMetadataRepository} and {@link ReflectConfigMetadataRepository}
 * as GraalVM native configuration.
 *
 * @see <a href="https://www.graalvm.org/latest/reference-manual/native-image/overview/BuildConfiguration/">Native Image Build Configuration</a>
 */
public class NativeConfigurationWriter {

    /** 基础路径。 */
    private final Path basePath;

    /** 分组标识。 */
    private final String groupId;

    private final String artifactId;

    /**
     * 构造时保存基础路径、分组标识、{@code artifactId}。
     *
     * @param basePath 基础路径
     * @param groupId 分组标识
     */
    public NativeConfigurationWriter(Path basePath, String groupId, String artifactId) {
        this.basePath = basePath;
        this.groupId = groupId;
        this.artifactId = artifactId;
    }

    /**
     * 内部调用 {@link #createIfNecessary}。
     *
     * @param fileName 文件名称
     * @param writer 写入器
     */
    protected void writeTo(String fileName, Consumer<BasicJsonWriter> writer) {
        try {
            File file = createIfNecessary(fileName);
            try (FileWriter out = new FileWriter(file)) {
                writer.accept(createJsonWriter(out));
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to write native configuration for " + fileName, ex);
        }
    }

    /**
     * 相关处理委托给 {@code this.basePath.resolve}。
     */
    private File createIfNecessary(String filename) throws IOException {
        Path outputDirectory = this.basePath.resolve("META-INF").resolve("native-image");
        if (this.groupId != null && this.artifactId != null) {
            outputDirectory = outputDirectory
                    .resolve(this.groupId)
                    .resolve(this.artifactId)
                    .resolve("dubbo");
        }
        outputDirectory.toFile().mkdirs();
        File file = outputDirectory.resolve(filename).toFile();
        file.createNewFile();
        return file;
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code writeTo("reflect-config.json", writer -> ReflectionConfigWriter.INSTANCE.write(writer, repository))}。
     *
     * @param repository 仓库
     */
    public void writeReflectionConfig(ReflectConfigMetadataRepository repository) {
        writeTo("reflect-config.json", writer -> ReflectionConfigWriter.INSTANCE.write(writer, repository));
    }

    /**
     * 写入资源配置。
     * 具体调用 {@code writeTo("resource-config.json", writer -> ResourceConfigWriter.INSTANCE.write(writer, repository))}。
     *
     * @param repository 仓库
     */
    public void writeResourceConfig(ResourceConfigMetadataRepository repository) {
        writeTo("resource-config.json", writer -> ResourceConfigWriter.INSTANCE.write(writer, repository));
    }

    /**
     * 写入代理对象配置。
     * 具体调用 {@code writeTo("proxy-config.json", writer -> ProxyConfigWriter.INSTANCE.write(writer, repository))}。
     *
     * @param repository 仓库
     */
    public void writeProxyConfig(ProxyConfigMetadataRepository repository) {
        writeTo("proxy-config.json", writer -> ProxyConfigWriter.INSTANCE.write(writer, repository));
    }

    /**
     * 新建并返回 {@code BasicJsonWriter}。
     */
    private BasicJsonWriter createJsonWriter(Writer out) {
        return new BasicJsonWriter(out);
    }
}
