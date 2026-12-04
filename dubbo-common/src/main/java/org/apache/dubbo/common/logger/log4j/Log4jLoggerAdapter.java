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
package org.apache.dubbo.common.logger.log4j;

import org.apache.dubbo.common.logger.Level;
import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerAdapter;

import java.io.File;
import java.util.Enumeration;

import org.apache.log4j.Appender;
import org.apache.log4j.FileAppender;
import org.apache.log4j.LogManager;

/**
 * 在 Dubbo SPI 配置中以 {@code log4j} 登记到 {@link org.apache.dubbo.common.logger.LoggerAdapter}。
 * 所在模块负责框架日志。
 */
public class Log4jLoggerAdapter implements LoggerAdapter {

    /** 字符串常量，取值为 {@code "log4j"}。 */
    public static final String NAME = "log4j";

    /** 文件。保存 {@link #getFile} 返回的值。 */
    private File file;

    /**
     * 初始化 {@code Log4jLoggerAdapter}。相关处理委托给 {@code LogManager.getRootLogger}。
     */
    @SuppressWarnings("unchecked")
    public Log4jLoggerAdapter() {
        try {
            org.apache.log4j.Logger logger = LogManager.getRootLogger();
            if (logger != null) {
                Enumeration<Appender> appenders = logger.getAllAppenders();
                if (appenders != null) {
                    while (appenders.hasMoreElements()) {
                        Appender appender = appenders.nextElement();
                        if (appender instanceof FileAppender) {
                            FileAppender fileAppender = (FileAppender) appender;
                            String filename = fileAppender.getFile();
                            file = new File(filename);
                            break;
                        }
                    }
                }
            }
        } catch (Exception t) {
            // ignore
        }
    }

    /**
     * {@code level == Level.ALL} 成立时返回 {@code org.apache.log4j.Level.ALL}。
     *
     * @param level 级别
     */
    private static org.apache.log4j.Level toLog4jLevel(Level level) {
        if (level == Level.ALL) {
            return org.apache.log4j.Level.ALL;
        }
        if (level == Level.TRACE) {
            return org.apache.log4j.Level.TRACE;
        }
        if (level == Level.DEBUG) {
            return org.apache.log4j.Level.DEBUG;
        }
        if (level == Level.INFO) {
            return org.apache.log4j.Level.INFO;
        }
        if (level == Level.WARN) {
            return org.apache.log4j.Level.WARN;
        }
        if (level == Level.ERROR) {
            return org.apache.log4j.Level.ERROR;
        }
        // if (level == Level.OFF)
        return org.apache.log4j.Level.OFF;
    }

    /**
     * {@code level == org.apache.log4j.Level.ALL} 成立时返回 {@code Level.ALL}。
     *
     * @param level 级别
     */
    private static Level fromLog4jLevel(org.apache.log4j.Level level) {
        if (level == org.apache.log4j.Level.ALL) {
            return Level.ALL;
        }
        if (level == org.apache.log4j.Level.TRACE) {
            return Level.TRACE;
        }
        if (level == org.apache.log4j.Level.DEBUG) {
            return Level.DEBUG;
        }
        if (level == org.apache.log4j.Level.INFO) {
            return Level.INFO;
        }
        if (level == org.apache.log4j.Level.WARN) {
            return Level.WARN;
        }
        if (level == org.apache.log4j.Level.ERROR) {
            return Level.ERROR;
        }
        // if (level == org.apache.log4j.Level.OFF)
        return Level.OFF;
    }

    /**
     * 新建并返回 {@code Log4jLogger}。读取日志记录器。
     *
     * @param key 键
     * @see org.apache.dubbo.common.logger.LoggerAdapter#getLogger(Class)
     */
    @Override
    public Logger getLogger(Class<?> key) {
        return new Log4jLogger(LogManager.getLogger(key));
    }

    /**
     * 新建并返回 {@code Log4jLogger}。读取日志记录器。
     *
     * @param key 键
     * @see org.apache.dubbo.common.logger.LoggerAdapter#getLogger(String)
     */
    @Override
    public Logger getLogger(String key) {
        return new Log4jLogger(LogManager.getLogger(key));
    }

    /**
     * 新建并返回 {@code Log4jLogger}。读取日志记录器。
     *
     * @param key 键
     * @see org.apache.dubbo.common.logger.LoggerAdapter#getLogger(String,Class)
     */
    @Override
    public Logger getLogger(String fqcn, Class<?> key) {
        return new Log4jLogger(fqcn, LogManager.getLogger(key));
    }

    /**
     * 新建并返回 {@code Log4jLogger}。读取日志记录器。
     *
     * @param key 键
     * @see org.apache.dubbo.common.logger.LoggerAdapter#getLogger(String,String)
     */
    @Override
    public Logger getLogger(String fqcn, String key) {
        return new Log4jLogger(fqcn, LogManager.getLogger(key));
    }

    /**
     * 读取级别。结果取自 {@code fromLog4jLevel(LogManager.getRootLogger().getLevel())}。
     *
     * @see org.apache.dubbo.common.logger.LoggerAdapter#getLevel
     */
    @Override
    public Level getLevel() {
        return fromLog4jLevel(LogManager.getRootLogger().getLevel());
    }

    /**
     * 设置级别。
     * 具体调用 {@code LogManager.getRootLogger().setLevel(toLog4jLevel(level))}。
     *
     * @param level 级别
     * @see org.apache.dubbo.common.logger.LoggerAdapter#setLevel
     */
    @Override
    public void setLevel(Level level) {
        LogManager.getRootLogger().setLevel(toLog4jLevel(level));
    }

    /**
     * 读取文件。
     *
     * @see org.apache.dubbo.common.logger.LoggerAdapter#getFile
     */
    @Override
    public File getFile() {
        return file;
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
     * 相关处理委托给 {@code LogManager.getRootLogger}。
     *
     * @see org.apache.dubbo.common.logger.LoggerAdapter#isConfigured
     */
    @Override
    public boolean isConfigured() {
        boolean hasAppender = false;
        try {
            org.apache.log4j.Logger logger = LogManager.getRootLogger();
            if (logger != null) {
                Enumeration<Appender> appenders = logger.getAllAppenders();
                if (appenders != null) {
                    while (appenders.hasMoreElements()) {
                        hasAppender = true;
                        Appender appender = appenders.nextElement();
                        if (appender instanceof FileAppender) {
                            FileAppender fileAppender = (FileAppender) appender;
                            String filename = fileAppender.getFile();
                            file = new File(filename);
                            break;
                        }
                    }
                }
            }
        } catch (Exception t) {
            // ignore
        }
        return hasAppender;
    }
}
