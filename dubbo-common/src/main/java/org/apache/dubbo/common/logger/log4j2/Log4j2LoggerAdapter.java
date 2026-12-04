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
package org.apache.dubbo.common.logger.log4j2;

import org.apache.dubbo.common.logger.Level;
import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerAdapter;

import java.io.File;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.config.Configurator;
import org.apache.logging.log4j.spi.ExtendedLogger;

/**
 * 在 Dubbo SPI 配置中以 {@code log4j2} 登记到 {@link org.apache.dubbo.common.logger.LoggerAdapter}。
 * 所在模块负责框架日志。
 */
public class Log4j2LoggerAdapter implements LoggerAdapter {
    /** 字符串常量，取值为 {@code "log4j2"}。 */
    public static final String NAME = "log4j2";

    /** 级别。由 {@link #setLevel} 更新，{@link #getLevel} 读取。 */
    private Level level;

    /**
     * 初始化 {@code Log4j2LoggerAdapter}。内部调用 {@link #fromLog4j2Level}。
     */
    public Log4j2LoggerAdapter() {
        try {
            org.apache.logging.log4j.Logger logger = LogManager.getRootLogger();
            this.level = fromLog4j2Level(logger.getLevel());
        } catch (Exception t) {
            // ignore
        }
    }

    /**
     * {@code level == Level.ALL} 成立时返回 {@code org.apache.logging.log4j.Level.ALL}。
     *
     * @param level 级别
     */
    private static org.apache.logging.log4j.Level toLog4j2Level(Level level) {
        if (level == Level.ALL) {
            return org.apache.logging.log4j.Level.ALL;
        }
        if (level == Level.TRACE) {
            return org.apache.logging.log4j.Level.TRACE;
        }
        if (level == Level.DEBUG) {
            return org.apache.logging.log4j.Level.DEBUG;
        }
        if (level == Level.INFO) {
            return org.apache.logging.log4j.Level.INFO;
        }
        if (level == Level.WARN) {
            return org.apache.logging.log4j.Level.WARN;
        }
        if (level == Level.ERROR) {
            return org.apache.logging.log4j.Level.ERROR;
        }
        return org.apache.logging.log4j.Level.OFF;
    }

    /**
     * {@code level == org.apache.logging.log4j.Level.ALL} 成立时返回 {@code Level.ALL}。
     *
     * @param level 级别
     */
    private static Level fromLog4j2Level(org.apache.logging.log4j.Level level) {
        if (level == org.apache.logging.log4j.Level.ALL) {
            return Level.ALL;
        }
        if (level == org.apache.logging.log4j.Level.TRACE) {
            return Level.TRACE;
        }
        if (level == org.apache.logging.log4j.Level.DEBUG) {
            return Level.DEBUG;
        }
        if (level == org.apache.logging.log4j.Level.INFO) {
            return Level.INFO;
        }
        if (level == org.apache.logging.log4j.Level.WARN) {
            return Level.WARN;
        }
        if (level == org.apache.logging.log4j.Level.ERROR) {
            return Level.ERROR;
        }
        return Level.OFF;
    }

    /**
     * 新建并返回 {@code Log4j2Logger}。读取日志记录器。
     *
     * @param key 键
     * @see org.apache.dubbo.common.logger.LoggerAdapter#getLogger(Class)
     */
    @Override
    public Logger getLogger(Class<?> key) {
        return new Log4j2Logger((ExtendedLogger) LogManager.getLogger(key));
    }

    /**
     * 新建并返回 {@code Log4j2Logger}。读取日志记录器。
     *
     * @param key 键
     * @see org.apache.dubbo.common.logger.LoggerAdapter#getLogger(String)
     */
    @Override
    public Logger getLogger(String key) {
        return new Log4j2Logger((ExtendedLogger) LogManager.getLogger(key));
    }

    /**
     * 新建并返回 {@code Log4j2Logger}。读取日志记录器。
     *
     * @param key 键
     * @see org.apache.dubbo.common.logger.LoggerAdapter#getLogger(String,Class)
     */
    @Override
    public Logger getLogger(String fqcn, Class<?> key) {
        return new Log4j2Logger(fqcn, (ExtendedLogger) LogManager.getLogger(key));
    }

    /**
     * 新建并返回 {@code Log4j2Logger}。读取日志记录器。
     *
     * @param key 键
     * @see org.apache.dubbo.common.logger.LoggerAdapter#getLogger(String,String)
     */
    @Override
    public Logger getLogger(String fqcn, String key) {
        return new Log4j2Logger(fqcn, (ExtendedLogger) LogManager.getLogger(key));
    }

    /**
     * 读取级别。
     *
     * @see org.apache.dubbo.common.logger.LoggerAdapter#getLevel
     */
    @Override
    public Level getLevel() {
        return level;
    }

    /**
     * 设置级别。
     *
     * @param level 级别
     * @see org.apache.dubbo.common.logger.LoggerAdapter#setLevel
     */
    @Override
    public void setLevel(Level level) {
        this.level = level;
        Configurator.setLevel(LogManager.getRootLogger(), toLog4j2Level(level));
    }

    /**
     * 读取文件。该实现固定返回 {@code null}。
     *
     * @see org.apache.dubbo.common.logger.LoggerAdapter#getFile
     */
    @Override
    public File getFile() {
        return null;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param file 文件
     * @see org.apache.dubbo.common.logger.LoggerAdapter#setFile
     */
    @Override
    public void setFile(File file) {
        // ignore
    }

    /**
     * 此实现固定返回 {@code true}。
     *
     * @see org.apache.dubbo.common.logger.LoggerAdapter#isConfigured
     */
    @Override
    public boolean isConfigured() {
        return true;
    }
}
