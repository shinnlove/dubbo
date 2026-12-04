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
package org.apache.dubbo.common.diagnostics;

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.attribute.PosixFilePermissions;

/**
 * 调用过程诊断中的 {@code DiagnosticPaths}。可从 {@code processId} 查看具体处理。
 *
 * Locations shared by the default logging output and exported diagnostic reports.
 */
public final class DiagnosticPaths {
    private static final String PROCESS_ID = "process-"
            + ManagementFactory.getRuntimeMXBean().getName().split("@", 2)[0].replaceAll("[^a-zA-Z0-9_-]", "_")
            + "-" + ManagementFactory.getRuntimeMXBean().getStartTime();

    private DiagnosticPaths() {}

    /**
     * 返回字段 {@code PROCESS_ID}。
     */
    public static String processId() {
        return PROCESS_ID;
    }

    /**
     * 相关处理委托给 {@code path.startsWith}。
     *
     * @param path 路径
     */
    public static Path resolve(String path) {
        if (path.equals("~")) {
            path = System.getProperty("user.home");
        } else if (path.startsWith("~/") || path.startsWith("~\\")) {
            path = System.getProperty("user.home") + path.substring(1);
        }
        return Paths.get(path).toAbsolutePath().normalize();
    }

    public static Path defaultRoot() {
        return Paths.get(System.getProperty("user.home"), ".dubbo")
                .toAbsolutePath()
                .normalize();
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code Files.createDirectories(directory, permissions(directory, "rwx------"))}。
     *
     * Restrict newly created artifacts; never change permissions on an existing user directory.
     *
     * @param directory 调用目录
     */
    public static void createPrivateDirectories(Path directory) throws IOException {
        Files.createDirectories(directory, permissions(directory, "rwx------"));
    }

    /**
     * 结果取自 {@code permissions(path, "rw-------")}。
     *
     * @param path 路径
     */
    public static FileAttribute<?>[] privateFilePermissions(Path path) {
        return permissions(path, "rw-------");
    }

    /**
     * 相关处理委托给 {@code path.getFileSystem}。
     *
     * @param path 路径
     */
    private static FileAttribute<?>[] permissions(Path path, String permissions) {
        return path.getFileSystem().supportedFileAttributeViews().contains("posix")
                ? new FileAttribute<?>[] {
                    PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString(permissions))
                }
                : new FileAttribute<?>[0];
    }
}
