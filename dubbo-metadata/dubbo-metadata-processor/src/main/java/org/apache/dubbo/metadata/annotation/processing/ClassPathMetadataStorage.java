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
package org.apache.dubbo.metadata.annotation.processing;

import javax.annotation.processing.Filer;
import javax.annotation.processing.ProcessingEnvironment;
import javax.tools.FileObject;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

import static java.util.Optional.empty;
import static java.util.Optional.ofNullable;
import static javax.tools.StandardLocation.CLASS_OUTPUT;
import static org.apache.dubbo.metadata.annotation.processing.util.LoggerUtils.info;
import static org.apache.dubbo.metadata.annotation.processing.util.LoggerUtils.warn;

/**
 * 保存服务元数据所需的{@code filer}。相关操作从 {@code write} 进入。
 *
 * A storage class for metadata under class path
 */
public class ClassPathMetadataStorage {

    /** 在 {@link #createResource} 中通过 {@code createResource} 访问的 {@code Filer}。 */
    private final Filer filer;

    /**
     * 使用{@code processingEnv} 创建 {@code ClassPathMetadataStorage}。
     */
    public ClassPathMetadataStorage(ProcessingEnvironment processingEnv) {
        this.filer = processingEnv.getFiler();
    }

    /**
     * 其中读取写入器的步骤交给 {@link #getWriter}。
     *
     * @param resourceName 资源名称
     */
    public void write(Supplier<String> contentSupplier, String resourceName) {
        try (Writer writer = getWriter(resourceName)) {
            writer.write(contentSupplier.get());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 内部调用 {@link #exists}。
     *
     * @param resourceName 资源名称
     * @param consumer 消费者
     */
    public <T> Optional<T> read(String resourceName, Function<Reader, T> consumer) {
        if (exists(resourceName)) {
            try (Reader reader = getReader(resourceName)) {
                return ofNullable(consumer.apply(reader));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        return empty();
    }

    /**
     * 其中读取资源的步骤交给 {@link #getResource}。
     *
     * @param resourceName 资源名称
     * @return 条件是否成立
     */
    private boolean exists(String resourceName) {

        return getResource(resourceName)
                .map(FileObject::toUri)
                .map(File::new)
                .map(File::exists)
                .orElse(false);
    }

    /**
     * 读取读取器。其中读取资源的步骤交给 {@link #getResource}。
     *
     * @param resourceName 资源名称
     * @return 读取器
     */
    private Reader getReader(String resourceName) {
        return getResource(resourceName)
                .map(fileObject -> {
                    try {
                        return fileObject.openReader(false);
                    } catch (IOException e) {
                    }
                    return null;
                })
                .orElse(null);
    }

    /**
     * 创建资源。结果取自 {@code filer.createResource(CLASS_OUTPUT, "", resourceName)}。
     *
     * @param resourceName 资源名称
     */
    private FileObject createResource(String resourceName) throws IOException {
        return filer.createResource(CLASS_OUTPUT, "", resourceName);
    }

    /**
     * 读取资源。相关处理委托给 {@code filer.getResource}。
     *
     * @param resourceName 资源名称
     * @return 资源
     */
    private Optional<FileObject> getResource(String resourceName) {
        try {
            FileObject fileObject = filer.getResource(CLASS_OUTPUT, "", resourceName);
            return ofNullable(fileObject);
        } catch (IOException e) {
            warn(e.getMessage());
        }
        return empty();
    }

    /**
     * 读取写入器。其中创建资源的步骤交给 {@link #createResource}。
     *
     * @param resourceName 资源名称
     * @return 写入器
     */
    private Writer getWriter(String resourceName) throws IOException {
        FileObject fileObject = createResource(resourceName);
        info(
                "The resource[path : %s , deleted : %s] will be written",
                fileObject.toUri().getPath(), fileObject.delete());
        return fileObject.openWriter();
    }
}
