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
package org.apache.dubbo.common.logger.jdk;

import org.apache.dubbo.common.logger.Logger;

import java.util.logging.Level;

import org.slf4j.helpers.FormattingTuple;
import org.slf4j.helpers.MessageFormatter;

/**
 * 框架日志中的 {@code JdkLogger}。
 * 承接 {@link org.apache.dubbo.common.logger.Logger} 的约定。
 */
public class JdkLogger implements Logger {

    /** 记录 JdkLogger 的运行日志。 */
    private final java.util.logging.Logger logger;

    /**
     * 构造时保存日志记录器。
     *
     * @param logger 日志记录器
     */
    public JdkLogger(java.util.logging.Logger logger) {
        this.logger = logger;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(Level.FINER, msg)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#trace(String)
     */
    @Override
    public void trace(String msg) {
        logger.log(Level.FINER, msg);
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
        logger.log(Level.FINER, ft.getMessage(), ft.getThrowable());
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(Level.FINER, e.getMessage(), e)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#trace(Throwable)
     */
    @Override
    public void trace(Throwable e) {
        logger.log(Level.FINER, e.getMessage(), e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(Level.FINER, msg, e)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#trace(String,Throwable)
     */
    @Override
    public void trace(String msg, Throwable e) {
        logger.log(Level.FINER, msg, e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(Level.FINE, msg)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#debug(String)
     */
    @Override
    public void debug(String msg) {
        logger.log(Level.FINE, msg);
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
        logger.log(Level.FINE, ft.getMessage(), ft.getThrowable());
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(Level.FINE, e.getMessage(), e)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#debug(Throwable)
     */
    @Override
    public void debug(Throwable e) {
        logger.log(Level.FINE, e.getMessage(), e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(Level.FINE, msg, e)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#debug(String,Throwable)
     */
    @Override
    public void debug(String msg, Throwable e) {
        logger.log(Level.FINE, msg, e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(Level.INFO, msg)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#info(String)
     */
    @Override
    public void info(String msg) {
        logger.log(Level.INFO, msg);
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
        logger.log(Level.INFO, ft.getMessage(), ft.getThrowable());
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(Level.INFO, msg, e)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#info(String,Throwable)
     */
    @Override
    public void info(String msg, Throwable e) {
        logger.log(Level.INFO, msg, e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(Level.WARNING, msg)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#warn(String)
     */
    @Override
    public void warn(String msg) {
        logger.log(Level.WARNING, msg);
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
        logger.log(Level.WARNING, ft.getMessage(), ft.getThrowable());
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(Level.WARNING, msg, e)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#warn(String,Throwable)
     */
    @Override
    public void warn(String msg, Throwable e) {
        logger.log(Level.WARNING, msg, e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(Level.SEVERE, msg)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#error(String)
     */
    @Override
    public void error(String msg) {
        logger.log(Level.SEVERE, msg);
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
        logger.log(Level.SEVERE, ft.getMessage(), ft.getThrowable());
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(Level.SEVERE, msg, e)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#error(String,Throwable)
     */
    @Override
    public void error(String msg, Throwable e) {
        logger.log(Level.SEVERE, msg, e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(Level.SEVERE, e.getMessage(), e)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#error(Throwable)
     */
    @Override
    public void error(Throwable e) {
        logger.log(Level.SEVERE, e.getMessage(), e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(Level.INFO, e.getMessage(), e)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#info(Throwable)
     */
    @Override
    public void info(Throwable e) {
        logger.log(Level.INFO, e.getMessage(), e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.log(Level.WARNING, e.getMessage(), e)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#warn(Throwable)
     */
    @Override
    public void warn(Throwable e) {
        logger.log(Level.WARNING, e.getMessage(), e);
    }

    /**
     * 判断跟踪启用条件是否成立。判定条件为 {@code logger.isLoggable(Level.FINER)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#isTraceEnabled
     */
    @Override
    public boolean isTraceEnabled() {
        return logger.isLoggable(Level.FINER);
    }

    /**
     * 检查当前状态。判定条件为 {@code logger.isLoggable(Level.FINE)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#isDebugEnabled
     */
    @Override
    public boolean isDebugEnabled() {
        return logger.isLoggable(Level.FINE);
    }

    /**
     * 判断信息启用条件是否成立。判定条件为 {@code logger.isLoggable(Level.INFO)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#isInfoEnabled
     */
    @Override
    public boolean isInfoEnabled() {
        return logger.isLoggable(Level.INFO);
    }

    /**
     * 检查当前状态。判定条件为 {@code logger.isLoggable(Level.WARNING)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#isWarnEnabled
     */
    @Override
    public boolean isWarnEnabled() {
        return logger.isLoggable(Level.WARNING);
    }

    /**
     * 判断错误启用条件是否成立。判定条件为 {@code logger.isLoggable(Level.SEVERE)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#isErrorEnabled
     */
    @Override
    public boolean isErrorEnabled() {
        return logger.isLoggable(Level.SEVERE);
    }
}
