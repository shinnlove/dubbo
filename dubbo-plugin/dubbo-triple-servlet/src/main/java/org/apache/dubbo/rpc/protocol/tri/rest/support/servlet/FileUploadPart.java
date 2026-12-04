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
package org.apache.dubbo.rpc.protocol.tri.rest.support.servlet;

import org.apache.dubbo.common.io.StreamUtils;
import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.rpc.protocol.tri.rest.RestException;

import javax.servlet.http.Part;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.Collections;

/**
 * Triple 协议调用中的 {@code FileUploadPart}。承接 {@code Part} 的约定。
 * 主要处理入口为 {@code write}。
 */
public final class FileUploadPart implements Part {

    /** 在 {@link #getInputStream} 中通过 {@code inputStream} 访问的 {@code HttpRequest.FileUpload}。 */
    private final HttpRequest.FileUpload fileUpload;

    /**
     * 构造时保存{@code fileUpload}。
     */
    public FileUploadPart(HttpRequest.FileUpload fileUpload) {
        this.fileUpload = fileUpload;
    }

    /**
     * 读取输入流。结果取自 {@code fileUpload.inputStream()}。
     *
     * @return 输入流
     */
    @Override
    public InputStream getInputStream() {
        return fileUpload.inputStream();
    }

    /**
     * 读取内容类型。结果取自 {@code fileUpload.contentType()}。
     *
     * @return 内容类型
     */
    @Override
    public String getContentType() {
        return fileUpload.contentType();
    }

    /**
     * 读取名称。结果取自 {@code fileUpload.name()}。
     *
     * @return 名称
     */
    @Override
    public String getName() {
        return fileUpload.name();
    }

    /**
     * 结果取自 {@code fileUpload.filename()}。
     */
    @Override
    public String getSubmittedFileName() {
        return fileUpload.filename();
    }

    /**
     * 读取大小。结果取自 {@code fileUpload.size()}。
     *
     * @return 大小
     */
    @Override
    public long getSize() {
        return fileUpload.size();
    }

    /**
     * 相关处理委托给 {@code StreamUtils.copy}。
     *
     * @param fileName 文件名称
     */
    @Override
    public void write(String fileName) {
        try (FileOutputStream fos = new FileOutputStream(fileName)) {
            StreamUtils.copy(fileUpload.inputStream(), fos);
        } catch (IOException e) {
            throw new RestException(e);
        }
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void delete() {}

    /**
     * 读取首部。该实现固定返回 {@code null}。
     *
     * @param name 名称
     * @return 首部
     */
    @Override
    public String getHeader(String name) {
        return null;
    }

    /**
     * 读取首部集合。该实现固定返回 {@code null}。
     *
     * @param name 名称
     * @return 首部集合
     */
    @Override
    public Collection<String> getHeaders(String name) {
        return null;
    }

    /**
     * 读取首部名称集合。结果取自 {@code Collections.emptyList()}。
     *
     * @return 首部名称集合
     */
    @Override
    public Collection<String> getHeaderNames() {
        return Collections.emptyList();
    }
}
