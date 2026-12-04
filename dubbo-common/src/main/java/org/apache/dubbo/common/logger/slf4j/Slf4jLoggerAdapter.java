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
package org.apache.dubbo.common.logger.slf4j;

import org.apache.dubbo.common.logger.Level;
import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerAdapter;
import org.apache.dubbo.common.utils.ClassUtils;

import java.io.File;

import org.slf4j.LoggerFactory;

/**
 * 在 Dubbo SPI 配置中以 {@code slf4j} 登记到 {@link org.apache.dubbo.common.logger.LoggerAdapter}。
 * 所在模块负责框架日志。
 */
public class Slf4jLoggerAdapter implements LoggerAdapter {
    /** 字符串常量，取值为 {@code "slf4j"}。 */
    public static final String NAME = "slf4j";

    /** 级别。由 {@link #setLevel} 更新，{@link #getLevel} 读取。 */
    private Level level;

    /** 文件。由 {@link #setFile} 更新，{@link #getFile} 读取。 */
    private File file;

    private static final org.slf4j.Logger ROOT_LOGGER = LoggerFactory.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME);

    /**
     * 初始化 {@code Slf4jLoggerAdapter}。相关处理委托给 {@code Slf4jLogger.getLevel}。
     */
    public Slf4jLoggerAdapter() {
        this.level = Slf4jLogger.getLevel(ROOT_LOGGER);
    }

    /**
     * 新建并返回 {@code Slf4jLogger}。读取日志记录器。
     *
     * @param key 键
     * @see org.apache.dubbo.common.logger.LoggerAdapter#getLogger(String)
     */
    @Override
    public Logger getLogger(String key) {
        return new Slf4jLogger(org.slf4j.LoggerFactory.getLogger(key));
    }

    /**
     * 新建并返回 {@code Slf4jLogger}。读取日志记录器。
     *
     * @param key 键
     * @see org.apache.dubbo.common.logger.LoggerAdapter#getLogger(Class)
     */
    @Override
    public Logger getLogger(Class<?> key) {
        return new Slf4jLogger(org.slf4j.LoggerFactory.getLogger(key));
    }

    /**
     * 新建并返回 {@code Slf4jLogger}。读取日志记录器。
     *
     * @param key 键
     * @see org.apache.dubbo.common.logger.LoggerAdapter#getLogger(String,Class)
     */
    @Override
    public Logger getLogger(String fqcn, Class<?> key) {
        return new Slf4jLogger(fqcn, org.slf4j.LoggerFactory.getLogger(key));
    }

    /**
     * 新建并返回 {@code Slf4jLogger}。读取日志记录器。
     *
     * @param key 键
     * @see org.apache.dubbo.common.logger.LoggerAdapter#getLogger(String,String)
     */
    @Override
    public Logger getLogger(String fqcn, String key) {
        return new Slf4jLogger(fqcn, org.slf4j.LoggerFactory.getLogger(key));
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
        System.err.printf(
                "The level of slf4j logger current can not be set, using the default level: %s \n",
                Slf4jLogger.getLevel(ROOT_LOGGER));
        this.level = level;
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
     * 设置文件。
     *
     * @param file 文件
     * @see org.apache.dubbo.common.logger.LoggerAdapter#setFile
     */
    @Override
    public void setFile(File file) {
        this.file = file;
    }

    /**
     * 相关处理委托给 {@code ClassUtils.forName}。
     *
     * @see org.apache.dubbo.common.logger.LoggerAdapter#isConfigured
     */
    @Override
    public boolean isConfigured() {
        try {
            ClassUtils.forName("org.slf4j.impl.StaticLoggerBinder");
            return true;
        } catch (ClassNotFoundException ignore) {
            // ignore
        }
        return false;
    }
}
