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

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.JsonUtils;
import org.apache.dubbo.common.utils.NamedThreadFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.LongAdder;

/**
 * 保存调用过程诊断所需的调用目录、完成状态、{@code dropped}。相关操作从 {@code write} 进入。
 *
 * A process-wide, bounded writer for automatic timeout evidence.
 */
final class DiagnosticTimeoutArchive {
    private static final int MAX_FILES = 20;
    private static final int MAX_FILE_BYTES = 2 * 1024 * 1024;

    /** 记录 DiagnosticTimeoutArchive 的运行日志。 */
    private static final ErrorTypeAwareLogger LOGGER =
            LoggerFactory.getErrorTypeAwareLogger(DiagnosticTimeoutArchive.class);

    private static final ThreadPoolExecutor WRITER = new ThreadPoolExecutor(
            0,
            1,
            30,
            TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(16),
            new NamedThreadFactory("dubbo-diagnostic-archive", true));

    /** 调用目录。 */
    private final Path directory;

    /** 完成状态。 */
    private final LongAdder completed = new LongAdder();

    /** 在 {@link #enqueue} 中通过 {@code increment} 访问的 {@code LongAdder}。 */
    private final LongAdder dropped = new LongAdder();

    /** 失败。 */
    private final LongAdder failed = new LongAdder();

    /**
     * 使用调用目录 创建 {@code DiagnosticTimeoutArchive}。
     *
     * @param directory 调用目录
     */
    DiagnosticTimeoutArchive(Path directory) {
        this.directory = directory.resolve(DiagnosticPaths.processId());
    }

    /**
     * 相关处理委托给 {@code WRITER.execute}。
     */
    void enqueue(String callId, Map<String, Object> evidence) {
        try {
            WRITER.execute(() -> {
                try {
                    write(callId, evidence);
                    completed.increment();
                } catch (IOException | RuntimeException error) {
                    failed.increment();
                    if (LOGGER.isDebugEnabled()) {
                        LOGGER.debug("Could not write a timeout diagnostic archive", error);
                    }
                }
            });
        } catch (RejectedExecutionException full) {
            dropped.increment();
        }
    }

    /**
     * 结果取自 {@code completed.sum()}。
     */
    long completed() {
        return completed.sum();
    }

    /**
     * 结果取自 {@code dropped.sum()}。
     */
    long dropped() {
        return dropped.sum();
    }

    /**
     * 结果取自 {@code failed.sum()}。
     */
    long failed() {
        return failed.sum();
    }

    /**
     * {@code json.length > MAX_FILE_BYTES} 成立时抛出 {@code IOException}。
     * 内部调用 {@link #prune}。
     */
    private void write(String callId, Map<String, Object> evidence) throws IOException {
        byte[] json = JsonUtils.toJson(evidence).getBytes(StandardCharsets.UTF_8);
        if (json.length > MAX_FILE_BYTES) {
            throw new IOException("Timeout archive exceeds its byte budget");
        }
        DiagnosticPaths.createPrivateDirectories(directory);
        Path target = directory.resolve("timeout-" + callId + ".json");
        Path temporary = target.resolveSibling(target.getFileName() + ".part");
        prune();
        try {
            Files.createFile(temporary, DiagnosticPaths.privateFilePermissions(temporary));
            Files.write(temporary, json, StandardOpenOption.WRITE);
            try {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(temporary, target);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    /**
     * 内部调用 {@link #modified}。
     */
    private void prune() throws IOException {
        List<Path> files = new ArrayList<>();
        try (DirectoryStream<Path> entries = Files.newDirectoryStream(directory, "timeout-call-*.json")) {
            for (Path entry : entries) {
                if (Files.isRegularFile(entry, LinkOption.NOFOLLOW_LINKS)) {
                    files.add(entry);
                }
            }
        }
        files.sort(Comparator.comparingLong(DiagnosticTimeoutArchive::modified));
        long oldest = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7);
        for (int index = 0; index < files.size(); index++) {
            Path file = files.get(index);
            if (index < files.size() - MAX_FILES + 1 || modified(file) < oldest) {
                Files.deleteIfExists(file);
            }
        }
    }

    /**
     * 相关处理委托给 {@code Files.getLastModifiedTime}。
     *
     * @param path 路径
     */
    private static long modified(Path path) {
        try {
            return Files.getLastModifiedTime(path, LinkOption.NOFOLLOW_LINKS).toMillis();
        } catch (IOException ignored) {
            return Long.MAX_VALUE;
        }
    }
}
