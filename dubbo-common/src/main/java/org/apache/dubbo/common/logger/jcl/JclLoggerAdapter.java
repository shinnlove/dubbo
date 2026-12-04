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
package org.apache.dubbo.common.logger.jcl;

import org.apache.dubbo.common.logger.Level;
import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerAdapter;

import java.io.File;

import org.apache.commons.logging.LogFactory;

/**
 * 在 Dubbo SPI 配置中以 {@code jcl} 登记到 {@link org.apache.dubbo.common.logger.LoggerAdapter}。
 * 所在模块负责框架日志。
 */
public class JclLoggerAdapter implements LoggerAdapter {
    /** 字符串常量，取值为 {@code "jcl"}。 */
    public static final String NAME = "jcl";

    /** 级别。由 {@link #setLevel} 更新，{@link #getLevel} 读取。 */
    private Level level;

    /** 文件。由 {@link #setFile} 更新，{@link #getFile} 读取。 */
    private File file;

    /**
     * 新建并返回 {@code JclLogger}。读取日志记录器。
     *
     * @param key 键
     * @see org.apache.dubbo.common.logger.LoggerAdapter#getLogger(String)
     */
    @Override
    public Logger getLogger(String key) {
        return new JclLogger(LogFactory.getLog(key));
    }

    /**
     * 新建并返回 {@code JclLogger}。读取日志记录器。
     *
     * @param key 键
     * @see org.apache.dubbo.common.logger.LoggerAdapter#getLogger(Class)
     */
    @Override
    public Logger getLogger(Class<?> key) {
        return new JclLogger(LogFactory.getLog(key));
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
}
