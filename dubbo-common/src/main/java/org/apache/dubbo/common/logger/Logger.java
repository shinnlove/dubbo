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

/**
 * 框架日志的接口。调用方可通过 {@code trace} 使用这一契约。
 *
 * Logger interface
 * <p>
 * This interface is referred from commons-logging
 */
public interface Logger {

    /**
     * 实现 {@code trace} 时以消息为输入。
     *
     * Logs a message with trace log level.
     *
     * @param msg log this message
     */
    void trace(String msg);

    /**
     * 实现 {@code trace} 时以消息、实参数组为输入。
     *
     * Logs a message with trace log level.
     *
     * @param msg log this message
     * @param arguments a list of arguments
     */
    void trace(String msg, Object... arguments);

    /**
     * 实现 {@code trace} 时以{@code e}为输入。
     *
     * Logs an error with trace log level.
     *
     * @param e log this cause
     */
    void trace(Throwable e);

    /**
     * 实现 {@code trace} 时以消息、{@code e}为输入。
     *
     * Logs an error with trace log level.
     *
     * @param msg log this message
     * @param e   log this cause
     */
    void trace(String msg, Throwable e);

    /**
     * 实现 {@code debug} 时以消息为输入。
     *
     * Logs a message with debug log level.
     *
     * @param msg log this message
     */
    void debug(String msg);

    /**
     * 实现 {@code debug} 时以消息、实参数组为输入。
     *
     * Logs a message with debug log level.
     *
     * @param msg log this message
     * @param arguments a list of arguments
     */
    void debug(String msg, Object... arguments);

    /**
     * 实现 {@code debug} 时以{@code e}为输入。
     *
     * Logs an error with debug log level.
     *
     * @param e log this cause
     */
    void debug(Throwable e);

    /**
     * 实现 {@code debug} 时以消息、{@code e}为输入。
     *
     * Logs an error with debug log level.
     *
     * @param msg log this message
     * @param e   log this cause
     */
    void debug(String msg, Throwable e);

    /**
     * 实现 {@code info} 时以消息为输入。
     *
     * Logs a message with info log level.
     *
     * @param msg log this message
     */
    void info(String msg);

    /**
     * 实现 {@code info} 时以消息、实参数组为输入。
     *
     * Logs a message with info log level.
     *
     * @param msg log this message
     * @param arguments a list of arguments
     */
    void info(String msg, Object... arguments);

    /**
     * 实现 {@code info} 时以{@code e}为输入。
     *
     * Logs an error with info log level.
     *
     * @param e log this cause
     */
    void info(Throwable e);

    /**
     * 实现 {@code info} 时以消息、{@code e}为输入。
     *
     * Logs an error with info log level.
     *
     * @param msg log this message
     * @param e   log this cause
     */
    void info(String msg, Throwable e);

    /**
     * 实现 {@code warn} 时以消息为输入。
     *
     * Logs a message with warn log level.
     *
     * @param msg log this message
     */
    void warn(String msg);

    /**
     * 实现 {@code warn} 时以消息、实参数组为输入。
     *
     * Logs a message with warn log level.
     *
     * @param msg log this message
     * @param arguments a list of arguments
     */
    void warn(String msg, Object... arguments);

    /**
     * 实现 {@code warn} 时以{@code e}为输入。
     *
     * Logs a message with warn log level.
     *
     * @param e log this message
     */
    void warn(Throwable e);

    /**
     * 实现 {@code warn} 时以消息、{@code e}为输入。
     *
     * Logs a message with warn log level.
     *
     * @param msg log this message
     * @param e   log this cause
     */
    void warn(String msg, Throwable e);

    /**
     * 实现 {@code error} 时以消息为输入。
     *
     * Logs a message with error log level.
     *
     * @param msg log this message
     */
    void error(String msg);

    /**
     * 实现 {@code error} 时以消息、实参数组为输入。
     *
     * Logs a message with error log level.
     *
     * @param msg log this message
     * @param arguments a list of arguments
     */
    void error(String msg, Object... arguments);

    /**
     * 实现 {@code error} 时以{@code e}为输入。
     *
     * Logs an error with error log level.
     *
     * @param e log this cause
     */
    void error(Throwable e);

    /**
     * 实现 {@code error} 时以消息、{@code e}为输入。
     *
     * Logs an error with error log level.
     *
     * @param msg log this message
     * @param e   log this cause
     */
    void error(String msg, Throwable e);

    /**
     * 判断跟踪启用条件是否成立。
     *
     * Is trace logging currently enabled?
     *
     * @return true if trace is enabled
     */
    boolean isTraceEnabled();

    /**
     * 实现 {@code isDebugEnabled} 时返回 {@code boolean} 类型的结果。
     *
     * Is debug logging currently enabled?
     *
     * @return true if debug is enabled
     */
    boolean isDebugEnabled();

    /**
     * 判断信息启用条件是否成立。
     *
     * Is info logging currently enabled?
     *
     * @return true if info is enabled
     */
    boolean isInfoEnabled();

    /**
     * 实现 {@code isWarnEnabled} 时返回 {@code boolean} 类型的结果。
     *
     * Is warn logging currently enabled?
     *
     * @return true if warn is enabled
     */
    boolean isWarnEnabled();

    /**
     * 判断错误启用条件是否成立。
     *
     * Is error logging currently enabled?
     *
     * @return true if error is enabled
     */
    boolean isErrorEnabled();
}
