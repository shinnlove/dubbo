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

import java.util.function.Supplier;

/**
 * 框架日志的接口。调用方可通过 {@code cause} 使用这一契约。
 */
public interface FluentLogger {

    /**
     * 实现 {@code cause} 时以异常原因为输入，返回 {@code FluentLogger} 类型的结果。
     *
     * @param cause 异常原因
     */
    FluentLogger cause(String cause);

    /**
     * 实现 {@code more} 时以{@code extendedInformation}为输入，返回 {@code FluentLogger} 类型的结果。
     */
    FluentLogger more(String extendedInformation);

    /**
     * 实现 {@code msg} 时以消息为输入，返回 {@code FluentLogger} 类型的结果。
     *
     * @param msg 消息
     */
    FluentLogger msg(String msg);

    /**
     * 实现 {@code msg} 时以消息、实参数组为输入，返回 {@code FluentLogger} 类型的结果。
     *
     * @param msg 消息
     * @param args 实参数组
     */
    FluentLogger msg(String msg, Object... args);

    /**
     * 实现 {@code msg} 时以{@code supplier}为输入，返回 {@code FluentLogger} 类型的结果。
     */
    FluentLogger msg(Supplier<String> supplier);

    void trace();

    /**
     * 实现 {@code trace} 时以{@code t}为输入。
     */
    void trace(Throwable t);

    /**
     * 实现 {@code trace} 时以消息为输入。
     *
     * @param msg 消息
     */
    void trace(String msg);

    /**
     * 实现 {@code trace} 时以消息、实参数组为输入。
     *
     * @param msg 消息
     * @param args 实参数组
     */
    void trace(String msg, Object... args);

    /**
     * 实现 {@code trace} 时以消息、{@code t}为输入。
     *
     * @param msg 消息
     */
    void trace(String msg, Throwable t);

    void debug();

    /**
     * 实现 {@code debug} 时以{@code t}为输入。
     */
    void debug(Throwable t);

    /**
     * 实现 {@code debug} 时以消息为输入。
     *
     * @param msg 消息
     */
    void debug(String msg);

    /**
     * 实现 {@code debug} 时以消息、实参数组为输入。
     *
     * @param msg 消息
     * @param args 实参数组
     */
    void debug(String msg, Object... args);

    /**
     * 实现 {@code debug} 时以消息、{@code t}为输入。
     *
     * @param msg 消息
     */
    void debug(String msg, Throwable t);

    void info();

    /**
     * 实现 {@code info} 时以{@code t}为输入。
     */
    void info(Throwable t);

    /**
     * 实现 {@code info} 时以消息、实参数组为输入。
     *
     * @param msg 消息
     * @param args 实参数组
     */
    void info(String msg, Object... args);

    /**
     * 实现 {@code info} 时以消息为输入。
     *
     * @param msg 消息
     */
    void info(String msg);

    /**
     * 实现 {@code info} 时以消息、{@code t}为输入。
     *
     * @param msg 消息
     */
    void info(String msg, Throwable t);

    void internalWarn();

    /**
     * 实现 {@code internalWarn} 时以{@code t}为输入。
     */
    void internalWarn(Throwable t);

    /**
     * 实现 {@code internalWarn} 时以消息为输入。
     *
     * @param msg 消息
     */
    void internalWarn(String msg);

    /**
     * 实现 {@code internalWarn} 时以消息、实参数组为输入。
     *
     * @param msg 消息
     * @param args 实参数组
     */
    void internalWarn(String msg, Object... args);

    /**
     * 实现 {@code internalWarn} 时以消息、{@code t}为输入。
     *
     * @param msg 消息
     */
    void internalWarn(String msg, Throwable t);

    /**
     * 实现 {@code warn} 时以代码为输入。
     *
     * @param code 代码
     */
    void warn(String code);

    /**
     * 实现 {@code warn} 时以代码、{@code t}为输入。
     *
     * @param code 代码
     */
    void warn(String code, Throwable t);

    /**
     * 实现 {@code warn} 时以代码、消息为输入。
     *
     * @param code 代码
     * @param msg 消息
     * @param args 实参数组
     */
    void warn(String code, String msg, Object... args);

    /**
     * 实现 {@code warn} 时以代码、消息为输入。
     *
     * @param code 代码
     * @param msg 消息
     */
    void warn(String code, String msg, Throwable t);

    void internalError();

    /**
     * 实现 {@code internalError} 时以{@code t}为输入。
     */
    void internalError(Throwable t);

    /**
     * 实现 {@code internalError} 时以消息为输入。
     *
     * @param msg 消息
     */
    void internalError(String msg);

    /**
     * 实现 {@code internalError} 时以消息、实参数组为输入。
     *
     * @param msg 消息
     * @param args 实参数组
     */
    void internalError(String msg, Object... args);

    /**
     * 实现 {@code internalError} 时以消息、{@code t}为输入。
     *
     * @param msg 消息
     */
    void internalError(String msg, Throwable t);

    /**
     * 实现 {@code error} 时以代码为输入。
     *
     * @param code 代码
     */
    void error(String code);

    /**
     * 实现 {@code error} 时以代码、{@code t}为输入。
     *
     * @param code 代码
     */
    void error(String code, Throwable t);

    /**
     * 实现 {@code error} 时以代码、消息为输入。
     *
     * @param code 代码
     * @param msg 消息
     * @param args 实参数组
     */
    void error(String code, String msg, Object... args);

    /**
     * 实现 {@code error} 时以代码、消息为输入。
     *
     * @param code 代码
     * @param msg 消息
     */
    void error(String code, String msg, Throwable t);

    /**
     * 实现 {@code log} 时以级别为输入。
     *
     * @param level 级别
     */
    void log(Level level);

    /**
     * 实现 {@code log} 时以级别、{@code t}为输入。
     *
     * @param level 级别
     */
    void log(Level level, Throwable t);

    /**
     * 实现 {@code log} 时以级别、消息为输入。
     *
     * @param level 级别
     * @param msg 消息
     */
    void log(Level level, String msg);

    /**
     * 实现 {@code log} 时以级别、消息为输入。
     *
     * @param level 级别
     * @param msg 消息
     * @param args 实参数组
     */
    void log(Level level, String msg, Object... args);

    /**
     * 实现 {@code log} 时以级别、消息为输入。
     *
     * @param level 级别
     * @param msg 消息
     */
    void log(Level level, String msg, Throwable t);

    /**
     * 实现 {@code log} 时以代码、级别为输入。
     *
     * @param code 代码
     * @param level 级别
     */
    void log(String code, Level level);

    /**
     * 实现 {@code log} 时以代码、级别为输入。
     *
     * @param code 代码
     * @param level 级别
     * @param msg 消息
     * @param args 实参数组
     */
    void log(String code, Level level, String msg, Object... args);

    /**
     * 实现 {@code log} 时以代码、级别为输入。
     *
     * @param code 代码
     * @param level 级别
     * @param msg 消息
     */
    void log(String code, Level level, String msg, Throwable t);

    /**
     * 判断跟踪启用条件是否成立。
     *
     * @return 条件是否成立
     */
    boolean isTraceEnabled();

    /**
     * 实现 {@code isDebugEnabled} 时返回 {@code boolean} 类型的结果。
     *
     * @return 条件是否成立
     */
    boolean isDebugEnabled();

    /**
     * 判断信息启用条件是否成立。
     *
     * @return 条件是否成立
     */
    boolean isInfoEnabled();

    /**
     * 实现 {@code isWarnEnabled} 时返回 {@code boolean} 类型的结果。
     *
     * @return 条件是否成立
     */
    boolean isWarnEnabled();

    /**
     * 判断错误启用条件是否成立。
     *
     * @return 条件是否成立
     */
    boolean isErrorEnabled();

    /**
     * 新建并返回 {@code FluentLoggerImpl}。
     *
     * @param key 键
     */
    static FluentLogger of(Class<?> key) {
        return new FluentLoggerImpl(key);
    }

    /**
     * 新建并返回 {@code FluentLoggerImpl}。
     *
     * @param key 键
     */
    static FluentLogger of(String key) {
        return new FluentLoggerImpl(key);
    }

    /**
     * 框架日志的接口。承接 {@code Supplier} 的约定。
     */
    interface S extends Supplier<String> {}
}
