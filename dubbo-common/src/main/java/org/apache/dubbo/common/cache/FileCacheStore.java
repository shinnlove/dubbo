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
package org.apache.dubbo.common.cache;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_CACHE_MAX_ENTRY_COUNT_LIMIT_EXCEED;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_CACHE_MAX_FILE_SIZE_LIMIT_EXCEED;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_CACHE_PATH_INACCESSIBLE;

/**
 * 保存调用结果缓存所需的缓存文件路径、缓存文件、锁文件。相关操作从 {@code loadCache} 进入。
 *
 * Local file interaction class that can back different caches.
 * <p>
 * All items in local file are of human friendly format.
 */
public class FileCacheStore {
    /** 记录 FileCacheStore 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(FileCacheStore.class);

    /** 缓存文件路径。 */
    private final String cacheFilePath;

    /** 缓存文件。 */
    private final File cacheFile;

    /** 锁文件。 */
    private final File lockFile;

    /** 调用目录锁。 */
    private final FileLock directoryLock;

    /**
     * 构造时保存缓存文件路径、缓存文件、锁文件。
     *
     * @param cacheFilePath 缓存文件路径
     * @param cacheFile 缓存文件
     * @param lockFile 锁文件
     * @param directoryLock 调用目录锁
     */
    private FileCacheStore(String cacheFilePath, File cacheFile, File lockFile, FileLock directoryLock) {
        this.cacheFilePath = cacheFilePath;
        this.cacheFile = cacheFile;
        this.lockFile = lockFile;
        this.directoryLock = directoryLock;
    }

    /**
     * 加载缓存。通过 {@code properties} 记录键值映射。
     *
     * @param entrySize 条目大小
     */
    public synchronized Map<String, String> loadCache(int entrySize) throws IOException {
        Map<String, String> properties = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(cacheFile))) {
            int count = 1;
            String line = reader.readLine();
            while (line != null && count <= entrySize) {
                // content has '=' need to be encoded before write
                if (!line.startsWith("#") && line.contains("=")) {
                    String[] pairs = line.split("=");
                    properties.put(pairs[0], pairs[1]);
                    count++;
                }
                line = reader.readLine();
            }

            if (count > entrySize) {
                logger.warn(
                        COMMON_CACHE_MAX_FILE_SIZE_LIMIT_EXCEED,
                        "mis-configuration of system properties",
                        "Check Java system property 'dubbo.mapping.cache.entrySize' and 'dubbo.meta.cache.entrySize'.",
                        "Cache file was truncated for exceeding the maximum entry size: " + entrySize);
            }
        } catch (IOException e) {
            logger.warn(COMMON_CACHE_PATH_INACCESSIBLE, "inaccessible of cache path", "", "Load cache failed ", e);

            throw e;
        }
        return properties;
    }

    /**
     * 其中删除文件的步骤交给 {@link #deleteFile}。
     */
    private void unlock() {
        if (directoryLock != null && directoryLock.isValid()) {
            try {
                directoryLock.release();
                directoryLock.channel().close();
                deleteFile(lockFile);
            } catch (IOException e) {
                logger.error(
                        COMMON_CACHE_PATH_INACCESSIBLE,
                        "inaccessible of cache path",
                        "",
                        "Failed to release cache path's lock file:" + lockFile,
                        e);

                throw new RuntimeException("Failed to release cache path's lock file:" + lockFile, e);
            }
        }
    }

    /**
     * 刷新缓存。{@code CollectionUtils.isEmptyMap(properties)} 成立时直接结束处理。
     *
     * @param properties 属性集合
     * @param maxFileSize 最大值文件大小
     */
    public synchronized void refreshCache(Map<String, String> properties, String comment, long maxFileSize) {
        if (CollectionUtils.isEmptyMap(properties)) {
            return;
        }

        try (LimitedLengthBufferedWriter bw = new LimitedLengthBufferedWriter(
                new OutputStreamWriter(new FileOutputStream(cacheFile, false), StandardCharsets.UTF_8), maxFileSize)) {

            bw.write("#" + comment);
            bw.newLine();
            bw.write("#" + new Date());
            bw.newLine();

            for (Map.Entry<String, String> e : properties.entrySet()) {
                String key = e.getKey();
                String val = e.getValue();
                bw.write(key + "=" + val);
                bw.newLine();
            }

            bw.flush();

            long remainSize = bw.getRemainSize();
            if (remainSize < 0) {
                logger.warn(
                        COMMON_CACHE_MAX_ENTRY_COUNT_LIMIT_EXCEED,
                        "mis-configuration of system properties",
                        "Check Java system property 'dubbo.mapping.cache.maxFileSize' and 'dubbo.meta.cache.maxFileSize'.",
                        "Cache file was truncated for exceeding the maximum file size " + maxFileSize
                                + " byte. Exceeded by " + (-remainSize) + " byte.");
            }
        } catch (IOException e) {
            logger.warn(COMMON_CACHE_PATH_INACCESSIBLE, "inaccessible of cache path", "", "Update cache error.", e);
        }
    }

    /**
     * 删除文件。相关处理委托给 {@code f.toPath}。
     */
    private static void deleteFile(File f) {

        Path pathOfFile = f.toPath();

        try {
            Files.delete(pathOfFile);
        } catch (IOException ioException) {
            logger.debug("Failed to delete file " + f.getAbsolutePath(), ioException);
        }
    }

    /**
     * 内部调用 {@link #unlock}。
     */
    public synchronized void destroy() {
        unlock();
        FileCacheStoreFactory.removeCache(cacheFilePath);
    }

    /**
     * 新建并返回 {@code Builder}。
     */
    public static Builder newBuilder() {
        return new Builder();
    }

    /**
     * 调用结果缓存中的构建器。处理入口为 {@code build}。
     */
    public static class Builder {
        /** 缓存文件路径。由 {@link #cacheFilePath} 更新的状态。 */
        private String cacheFilePath;

        /** 缓存文件。由 {@link #cacheFile} 更新的状态。 */
        private File cacheFile;

        /** 锁文件。由 {@link #lockFile} 更新的状态。 */
        private File lockFile;

        /** 调用目录锁。由 {@link #directoryLock} 更新的状态。 */
        private FileLock directoryLock;

        private Builder() {}

        /**
         * 设置缓存文件路径。返回当前对象以便连续配置。
         *
         * @param cacheFilePath 缓存文件路径
         */
        public Builder cacheFilePath(String cacheFilePath) {
            this.cacheFilePath = cacheFilePath;
            return this;
        }

        /**
         * 设置缓存文件。返回当前对象以便连续配置。
         *
         * @param cacheFile 缓存文件
         */
        public Builder cacheFile(File cacheFile) {
            this.cacheFile = cacheFile;
            return this;
        }

        /**
         * 设置锁文件。返回当前对象以便连续配置。
         *
         * @param lockFile 锁文件
         */
        public Builder lockFile(File lockFile) {
            this.lockFile = lockFile;
            return this;
        }

        /**
         * 设置调用目录锁。返回当前对象以便连续配置。
         *
         * @param directoryLock 调用目录锁
         */
        public Builder directoryLock(FileLock directoryLock) {
            this.directoryLock = directoryLock;
            return this;
        }

        /**
         * 新建并返回 {@code FileCacheStore}。
         */
        public FileCacheStore build() {
            return new FileCacheStore(cacheFilePath, cacheFile, lockFile, directoryLock);
        }
    }

    /**
     * 调用结果缓存中的 {@code Empty}。
     * 承接 {@link org.apache.dubbo.common.cache.FileCacheStore} 的约定。
     * 主要处理入口为 {@code loadCache}。
     *
     * An empty (or fallback) implementation of FileCacheStore. Used when cache file creation failed.
     */
    protected static class Empty extends FileCacheStore {

        /**
         * 将 {@code cacheFilePath, null, null, null} 传给父类构造器。
         *
         * @param cacheFilePath 缓存文件路径
         */
        private Empty(String cacheFilePath) {
            super(cacheFilePath, null, null, null);
        }

        /**
         * 新建并返回 {@code Empty}。读取实例。
         *
         * @param cacheFilePath 缓存文件路径
         * @return 实例
         */
        public static Empty getInstance(String cacheFilePath) {
            return new Empty(cacheFilePath);
        }

        /**
         * 加载缓存。结果取自 {@code Collections.emptyMap()}。
         *
         * @param entrySize 条目大小
         * @see org.apache.dubbo.common.cache.FileCacheStore#loadCache
         */
        @Override
        public synchronized Map<String, String> loadCache(int entrySize) throws IOException {
            return Collections.emptyMap();
        }

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param properties 属性集合
         * @param maxFileSize 最大值文件大小
         * @see org.apache.dubbo.common.cache.FileCacheStore#refreshCache
         */
        @Override
        public synchronized void refreshCache(Map<String, String> properties, String comment, long maxFileSize) {
            // No-op.
        }
    }

    /**
     * 调用结果缓存中的 {@code LimitedLengthBufferedWriter}。
     * 承接 {@code BufferedWriter} 的约定。主要处理入口为 {@code write}。
     *
     * A BufferedWriter which limits the length (in bytes). When limit exceed, this writer stops writing.
     */
    private static class LimitedLengthBufferedWriter extends BufferedWriter {

        /** 保存 {@link #getRemainSize} 返回的值。 */
        private long remainSize;

        /**
         * 使用{@code out}、最大值大小 创建 {@code LimitedLengthBufferedWriter}。
         *
         * @param maxSize 最大值大小
         */
        public LimitedLengthBufferedWriter(Writer out, long maxSize) {
            super(out);
            this.remainSize = maxSize == 0 ? Long.MAX_VALUE : maxSize;
        }

        /**
         * {@code remainSize < 0} 成立时直接结束处理。相关处理委托给 {@code super.write}。
         */
        @Override
        public void write(String str) throws IOException {
            remainSize -= str.getBytes(StandardCharsets.UTF_8).length;
            if (remainSize < 0) {
                return;
            }
            super.write(str);
        }

        /**
         * 返回字段 {@code remainSize}。
         */
        public long getRemainSize() {
            return remainSize;
        }
    }
}
