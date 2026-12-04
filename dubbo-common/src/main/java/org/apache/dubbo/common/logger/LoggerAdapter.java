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
package org.apache.dubbo.common.logger;

import org.apache.dubbo.common.extension.ExtensionScope;
import org.apache.dubbo.common.extension.SPI;

import java.io.File;

/**
 * 框架日志的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 *
 * Logger provider
 */
@SPI(scope = ExtensionScope.FRAMEWORK)
public interface LoggerAdapter {

    /**
     * 读取日志记录器。
     *
     * Get a logger
     *
     * @param key the returned logger will be named after clazz
     * @return logger
     */
    Logger getLogger(Class<?> key);

    /**
     * 读取日志记录器。
     *
     * Get a logger
     *
     * @param key the returned logger will be named after key
     * @return logger
     */
    Logger getLogger(String key);

    /**
     * 读取日志记录器。结果取自 {@code getLogger(key)}。
     *
     * Get a logger
     *
     * @param fqcn the full qualified class name of caller
     * @param key the returned logger will be named after clazz
     * @return logger
     */
    default Logger getLogger(String fqcn, Class<?> key) {
        return getLogger(key);
    }

    /**
     * 读取日志记录器。结果取自 {@code getLogger(key)}。
     *
     * Get a logger
     *
     * @param fqcn the full qualified class name of caller
     * @param key the returned logger will be named after key
     * @return logger
     */
    default Logger getLogger(String fqcn, String key) {
        return getLogger(key);
    }

    /**
     * 读取级别。
     *
     * Get the current logging level
     *
     * @return current logging level
     */
    Level getLevel();

    /**
     * 设置级别。
     *
     * Set the current logging level
     *
     * @param level logging level
     */
    void setLevel(Level level);

    /**
     * 读取文件。
     *
     * Get the current logging file
     *
     * @return current logging file
     */
    File getFile();

    /**
     * 设置文件。
     *
     * Set the current logging file
     *
     * @param file logging file
     */
    void setFile(File file);

    /**
     * 此实现固定返回 {@code true}。
     *
     * Return is the current logger has been configured.
     * Used to check if logger is available to use.
     *
     * @return true if the current logger has been configured
     */
    default boolean isConfigured() {
        return true;
    }
}
