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
package org.apache.dubbo.common.utils;

import org.apache.dubbo.common.logger.Level;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.appender.AbstractOutputStreamAppender;
import org.apache.logging.log4j.core.appender.FileAppender;
import org.apache.logging.log4j.core.config.Property;
import org.apache.logging.log4j.core.config.plugins.Plugin;
import org.apache.logging.log4j.core.config.plugins.PluginBuilderAttribute;
import org.apache.logging.log4j.core.config.plugins.PluginBuilderFactory;

/**
 * 框架公共工具中的 {@code DubboAppender}。承接 {@code AbstractAppender} 的约定。
 * 主要处理入口为 {@code initialize}。
 */
@Plugin(name = "Dubbo", category = "Core", elementType = "appender")
public class DubboAppender extends AbstractAppender {

    /**
     * 框架公共工具中的构建器。承接 {@code org.apache.logging.log4j.core.util.Builder} 的约定。
     */
    public static class Builder extends AbstractOutputStreamAppender.Builder<Builder>
            implements org.apache.logging.log4j.core.util.Builder<DubboAppender> {

        /** 文件名称。由 {@link #setFileName} 更新的状态。 */
        @PluginBuilderAttribute
        private String fileName;

        /** 由 {@link #setAppend} 更新的状态。 */
        @PluginBuilderAttribute
        private boolean append = true;

        /** 由 {@link #setLocking} 更新的状态。 */
        @PluginBuilderAttribute
        private boolean locking;

        /**
         * 设置文件名称。返回当前对象以便连续配置。
         *
         * @param fileName 文件名称
         */
        public Builder setFileName(String fileName) {
            this.fileName = fileName;
            return this;
        }

        /**
         * 将 {@code append} 保存到字段 {@code append}。返回当前对象以便连续配置。
         */
        public Builder setAppend(boolean append) {
            this.append = append;
            return this;
        }

        /**
         * 将 {@code locking} 保存到字段 {@code locking}。返回当前对象以便连续配置。
         */
        public Builder setLocking(boolean locking) {
            this.locking = locking;
            return this;
        }

        /**
         * 新建并返回 {@code DubboAppender}。
         */
        @Override
        public DubboAppender build() {
            return new DubboAppender(getName(), buildFileAppender());
        }

        /**
         * 相关处理委托给 {@code builder.setIgnoreExceptions}。
         */
        private <B extends FileAppender.Builder<B>> FileAppender buildFileAppender() {
            FileAppender.Builder<B> builder = FileAppender.newBuilder();
            builder.setIgnoreExceptions(isIgnoreExceptions());
            builder.setLayout(getLayout());
            builder.setName(getName() + "-File");
            builder.setConfiguration(getConfiguration());
            builder.setBufferedIo(isBufferedIo());
            builder.setBufferSize(getBufferSize());
            builder.setImmediateFlush(isImmediateFlush());
            builder.withFileName(fileName == null || fileName.isEmpty() ? DEFAULT_FILE_NAME : fileName);
            builder.withAppend(append);
            builder.withLocking(locking);
            return builder.build();
        }
    }

    /** 字符串常量，取值为 {@code "dubbo.log"}。 */
    private static final String DEFAULT_FILE_NAME = "dubbo.log";

    /** 可用状态。由 {@link #doStart} 更新的状态。 */
    public static boolean available = false;

    /** 由 {@link #clear} 清空的{@code List<Log>}。 */
    public static List<Log> logList = new ArrayList<>();

    /** 在 {@link #append} 中通过 {@code append} 访问的 {@code FileAppender}。 */
    private final FileAppender fileAppender;

    /**
     * 沿用本类的构造流程，以 {@code "Dubbo", null} 作为委托参数。
     */
    public DubboAppender() {
        this("Dubbo", null);
    }

    /**
     * 构造时保存{@code fileAppender}。
     *
     * @param name 名称
     */
    private DubboAppender(String name, FileAppender fileAppender) {
        super(name, null, null, true, Property.EMPTY_ARRAY);
        this.fileAppender = fileAppender;
    }

    /**
     * 新建构建器。
     */
    @PluginBuilderFactory
    public static Builder newBuilder() {
        return new Builder().asBuilder();
    }

    /**
     * 将 {@code true} 保存到字段 {@code available}。
     */
    public static void doStart() {
        available = true;
    }

    /**
     * 将 {@code false} 保存到字段 {@code available}。
     */
    public static void doStop() {
        available = false;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logList.clear()}。
     */
    public static void clear() {
        logList.clear();
    }

    /**
     * 内部调用 {@link #parseLog}。
     *
     * @param event 事件
     */
    @Override
    public void append(LogEvent event) {
        if (fileAppender != null) {
            fileAppender.append(event);
        }
        if (available) {
            logList.add(parseLog(event));
        }
    }

    /**
     * 相关处理委托给 {@code fileAppender.initialize}。
     */
    @Override
    public void initialize() {
        fileAppender.initialize();
        super.initialize();
    }

    /**
     * 执行期间启动 {@code fileAppender}。
     */
    @Override
    public void start() {
        fileAppender.start();
        super.start();
    }

    /**
     * 执行期间停止 {@code super}。
     */
    @Override
    public void stop() {
        super.stop();
        fileAppender.stop();
    }

    /**
     * 相关处理委托给 {@code event.getLoggerName}。
     *
     * @param event 事件
     */
    private Log parseLog(LogEvent event) {
        Log log = new Log();
        log.setLogName(event.getLoggerName());
        log.setLogLevel(Level.valueOf(event.getLevel().name()));
        log.setLogThread(event.getThreadName());
        log.setLogMessage(event.getMessage().getFormattedMessage());
        return log;
    }
}
