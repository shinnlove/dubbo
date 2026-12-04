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

import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.support.FailsafeLogger;

import org.apache.log4j.Level;
import org.slf4j.helpers.FormattingTuple;
import org.slf4j.helpers.MessageFormatter;

/**
 * 框架日志中的 {@code Log4jLogger}。
 * 承接 {@link org.apache.dubbo.common.logger.Logger} 的约定。
 */
public class Log4jLogger implements Logger {

    private final String fqcn;

    /** 记录 Log4jLogger 的运行日志。 */
    private final org.apache.log4j.Logger logger;

    /**
     * 构造时保存日志记录器。
     *
     * @param logger 日志记录器
     */
    public Log4jLogger(org.apache.log4j.Logger logger) {
        this.fqcn = FailsafeLogger.class.getName();
        this.logger = logger;
    }

    /**
     * 构造时保存{@code fqcn}、日志记录器。
     *
     * @param logger 日志记录器
     */
    public Log4jLogger(String fqcn, org.apache.log4j.Logger logger) {
        this.fqcn = fqcn;
        this.logger = logger;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(fqcn, Level.TRACE, msg, null)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#trace(String)
     */
    @Override
    public void trace(String msg) {
        logger.log(fqcn, Level.TRACE, msg, null);
    }

    /**
     * 相关处理委托给 {@code MessageFormatter.arrayFormat}。
     *
     * @param msg 消息
     * @param arguments 实参数组
     * @see org.apache.dubbo.common.logger.Logger#trace(String,Object[])
     */
    @Override
    public void trace(String msg, Object... arguments) {
        FormattingTuple ft = MessageFormatter.arrayFormat(msg, arguments);
        logger.log(fqcn, Level.TRACE, ft.getMessage(), ft.getThrowable());
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code logger.log(fqcn, Level.TRACE, e == null ? null : e.getMessage(), e)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#trace(Throwable)
     */
    @Override
    public void trace(Throwable e) {
        logger.log(fqcn, Level.TRACE, e == null ? null : e.getMessage(), e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(fqcn, Level.TRACE, msg, e)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#trace(String,Throwable)
     */
    @Override
    public void trace(String msg, Throwable e) {
        logger.log(fqcn, Level.TRACE, msg, e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(fqcn, Level.DEBUG, msg, null)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#debug(String)
     */
    @Override
    public void debug(String msg) {
        logger.log(fqcn, Level.DEBUG, msg, null);
    }

    /**
     * 相关处理委托给 {@code MessageFormatter.arrayFormat}。
     *
     * @param msg 消息
     * @param arguments 实参数组
     * @see org.apache.dubbo.common.logger.Logger#debug(String,Object[])
     */
    @Override
    public void debug(String msg, Object... arguments) {
        FormattingTuple ft = MessageFormatter.arrayFormat(msg, arguments);
        logger.log(fqcn, Level.DEBUG, ft.getMessage(), ft.getThrowable());
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code logger.log(fqcn, Level.DEBUG, e == null ? null : e.getMessage(), e)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#debug(Throwable)
     */
    @Override
    public void debug(Throwable e) {
        logger.log(fqcn, Level.DEBUG, e == null ? null : e.getMessage(), e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(fqcn, Level.DEBUG, msg, e)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#debug(String,Throwable)
     */
    @Override
    public void debug(String msg, Throwable e) {
        logger.log(fqcn, Level.DEBUG, msg, e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(fqcn, Level.INFO, msg, null)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#info(String)
     */
    @Override
    public void info(String msg) {
        logger.log(fqcn, Level.INFO, msg, null);
    }

    /**
     * 相关处理委托给 {@code MessageFormatter.arrayFormat}。
     *
     * @param msg 消息
     * @param arguments 实参数组
     * @see org.apache.dubbo.common.logger.Logger#info(String,Object[])
     */
    @Override
    public void info(String msg, Object... arguments) {
        FormattingTuple ft = MessageFormatter.arrayFormat(msg, arguments);
        logger.log(fqcn, Level.INFO, ft.getMessage(), ft.getThrowable());
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code logger.log(fqcn, Level.INFO, e == null ? null : e.getMessage(), e)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#info(Throwable)
     */
    @Override
    public void info(Throwable e) {
        logger.log(fqcn, Level.INFO, e == null ? null : e.getMessage(), e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(fqcn, Level.INFO, msg, e)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#info(String,Throwable)
     */
    @Override
    public void info(String msg, Throwable e) {
        logger.log(fqcn, Level.INFO, msg, e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(fqcn, Level.WARN, msg, null)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#warn(String)
     */
    @Override
    public void warn(String msg) {
        logger.log(fqcn, Level.WARN, msg, null);
    }

    /**
     * 相关处理委托给 {@code MessageFormatter.arrayFormat}。
     *
     * @param msg 消息
     * @param arguments 实参数组
     * @see org.apache.dubbo.common.logger.Logger#warn(String,Object[])
     */
    @Override
    public void warn(String msg, Object... arguments) {
        FormattingTuple ft = MessageFormatter.arrayFormat(msg, arguments);
        logger.log(fqcn, Level.WARN, ft.getMessage(), ft.getThrowable());
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code logger.log(fqcn, Level.WARN, e == null ? null : e.getMessage(), e)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#warn(Throwable)
     */
    @Override
    public void warn(Throwable e) {
        logger.log(fqcn, Level.WARN, e == null ? null : e.getMessage(), e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(fqcn, Level.WARN, msg, e)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#warn(String,Throwable)
     */
    @Override
    public void warn(String msg, Throwable e) {
        logger.log(fqcn, Level.WARN, msg, e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(fqcn, Level.ERROR, msg, null)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#error(String)
     */
    @Override
    public void error(String msg) {
        logger.log(fqcn, Level.ERROR, msg, null);
    }

    /**
     * 相关处理委托给 {@code MessageFormatter.arrayFormat}。
     *
     * @param msg 消息
     * @param arguments 实参数组
     * @see org.apache.dubbo.common.logger.Logger#error(String,Object[])
     */
    @Override
    public void error(String msg, Object... arguments) {
        FormattingTuple ft = MessageFormatter.arrayFormat(msg, arguments);
        logger.log(fqcn, Level.ERROR, ft.getMessage(), ft.getThrowable());
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code logger.log(fqcn, Level.ERROR, e == null ? null : e.getMessage(), e)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#error(Throwable)
     */
    @Override
    public void error(Throwable e) {
        logger.log(fqcn, Level.ERROR, e == null ? null : e.getMessage(), e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(fqcn, Level.ERROR, msg, e)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#error(String,Throwable)
     */
    @Override
    public void error(String msg, Throwable e) {
        logger.log(fqcn, Level.ERROR, msg, e);
    }

    /**
     * 判断跟踪启用条件是否成立。判定条件为 {@code logger.isTraceEnabled()}。
     *
     * @see org.apache.dubbo.common.logger.Logger#isTraceEnabled
     */
    @Override
    public boolean isTraceEnabled() {
        return logger.isTraceEnabled();
    }

    /**
     * 检查当前状态。判定条件为 {@code logger.isDebugEnabled()}。
     *
     * @see org.apache.dubbo.common.logger.Logger#isDebugEnabled
     */
    @Override
    public boolean isDebugEnabled() {
        return logger.isDebugEnabled();
    }

    /**
     * 判断信息启用条件是否成立。判定条件为 {@code logger.isInfoEnabled()}。
     *
     * @see org.apache.dubbo.common.logger.Logger#isInfoEnabled
     */
    @Override
    public boolean isInfoEnabled() {
        return logger.isInfoEnabled();
    }

    /**
     * 检查当前状态。判定条件为 {@code logger.isEnabledFor(Level.WARN)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#isWarnEnabled
     */
    @Override
    public boolean isWarnEnabled() {
        return logger.isEnabledFor(Level.WARN);
    }

    /**
     * 判断错误启用条件是否成立。判定条件为 {@code logger.isEnabledFor(Level.ERROR)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#isErrorEnabled
     */
    @Override
    public boolean isErrorEnabled() {
        return logger.isEnabledFor(Level.ERROR);
    }
}
