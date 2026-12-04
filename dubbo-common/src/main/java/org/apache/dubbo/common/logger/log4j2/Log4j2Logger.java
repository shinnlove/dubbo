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

import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.support.FailsafeLogger;

import org.apache.logging.log4j.Level;

/**
 * 框架日志中的 {@code Log4j2Logger}。
 * 承接 {@link org.apache.dubbo.common.logger.Logger} 的约定。
 */
public class Log4j2Logger implements Logger {

    private final String fqcn;

    /** 记录 Log4j2Logger 的运行日志。 */
    private final org.apache.logging.log4j.spi.ExtendedLogger logger;

    /**
     * 构造时保存日志记录器。
     *
     * @param logger 日志记录器
     */
    public Log4j2Logger(org.apache.logging.log4j.spi.ExtendedLogger logger) {
        this.fqcn = FailsafeLogger.class.getName();
        this.logger = logger;
    }

    /**
     * 构造时保存{@code fqcn}、日志记录器。
     *
     * @param logger 日志记录器
     */
    public Log4j2Logger(String fqcn, org.apache.logging.log4j.spi.ExtendedLogger logger) {
        this.fqcn = fqcn;
        this.logger = logger;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.logIfEnabled(fqcn, Level.TRACE, null, msg)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#trace(String)
     */
    @Override
    public void trace(String msg) {
        logger.logIfEnabled(fqcn, Level.TRACE, null, msg);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code logger.logIfEnabled(fqcn, Level.TRACE, null, msg, arguments)}。
     *
     * @param msg 消息
     * @param arguments 实参数组
     * @see org.apache.dubbo.common.logger.Logger#trace(String,Object[])
     */
    @Override
    public void trace(String msg, Object... arguments) {
        logger.logIfEnabled(fqcn, Level.TRACE, null, msg, arguments);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code logger.logIfEnabled(fqcn, Level.TRACE, null, e == null ? null : e.getMessage(), e)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#trace(Throwable)
     */
    @Override
    public void trace(Throwable e) {
        logger.logIfEnabled(fqcn, Level.TRACE, null, e == null ? null : e.getMessage(), e);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code logger.logIfEnabled(fqcn, Level.TRACE, null, msg, e)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#trace(String,Throwable)
     */
    @Override
    public void trace(String msg, Throwable e) {
        logger.logIfEnabled(fqcn, Level.TRACE, null, msg, e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.logIfEnabled(fqcn, Level.DEBUG, null, msg)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#debug(String)
     */
    @Override
    public void debug(String msg) {
        logger.logIfEnabled(fqcn, Level.DEBUG, null, msg);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code logger.logIfEnabled(fqcn, Level.DEBUG, null, msg, arguments)}。
     *
     * @param msg 消息
     * @param arguments 实参数组
     * @see org.apache.dubbo.common.logger.Logger#debug(String,Object[])
     */
    @Override
    public void debug(String msg, Object... arguments) {
        logger.logIfEnabled(fqcn, Level.DEBUG, null, msg, arguments);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code logger.logIfEnabled(fqcn, Level.DEBUG, null, e == null ? null : e.getMessage(), e)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#debug(Throwable)
     */
    @Override
    public void debug(Throwable e) {
        logger.logIfEnabled(fqcn, Level.DEBUG, null, e == null ? null : e.getMessage(), e);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code logger.logIfEnabled(fqcn, Level.DEBUG, null, msg, e)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#debug(String,Throwable)
     */
    @Override
    public void debug(String msg, Throwable e) {
        logger.logIfEnabled(fqcn, Level.DEBUG, null, msg, e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.logIfEnabled(fqcn, Level.INFO, null, msg)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#info(String)
     */
    @Override
    public void info(String msg) {
        logger.logIfEnabled(fqcn, Level.INFO, null, msg);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code logger.logIfEnabled(fqcn, Level.INFO, null, msg, arguments)}。
     *
     * @param msg 消息
     * @param arguments 实参数组
     * @see org.apache.dubbo.common.logger.Logger#info(String,Object[])
     */
    @Override
    public void info(String msg, Object... arguments) {
        logger.logIfEnabled(fqcn, Level.INFO, null, msg, arguments);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code logger.logIfEnabled(fqcn, Level.INFO, null, e == null ? null : e.getMessage(), e)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#info(Throwable)
     */
    @Override
    public void info(Throwable e) {
        logger.logIfEnabled(fqcn, Level.INFO, null, e == null ? null : e.getMessage(), e);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code logger.logIfEnabled(fqcn, Level.INFO, null, msg, e)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#info(String,Throwable)
     */
    @Override
    public void info(String msg, Throwable e) {
        logger.logIfEnabled(fqcn, Level.INFO, null, msg, e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.logIfEnabled(fqcn, Level.WARN, null, msg)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#warn(String)
     */
    @Override
    public void warn(String msg) {
        logger.logIfEnabled(fqcn, Level.WARN, null, msg);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code logger.logIfEnabled(fqcn, Level.WARN, null, msg, arguments)}。
     *
     * @param msg 消息
     * @param arguments 实参数组
     * @see org.apache.dubbo.common.logger.Logger#warn(String,Object[])
     */
    @Override
    public void warn(String msg, Object... arguments) {
        logger.logIfEnabled(fqcn, Level.WARN, null, msg, arguments);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code logger.logIfEnabled(fqcn, Level.WARN, null, e == null ? null : e.getMessage(), e)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#warn(Throwable)
     */
    @Override
    public void warn(Throwable e) {
        logger.logIfEnabled(fqcn, Level.WARN, null, e == null ? null : e.getMessage(), e);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code logger.logIfEnabled(fqcn, Level.WARN, null, msg, e)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#warn(String,Throwable)
     */
    @Override
    public void warn(String msg, Throwable e) {
        logger.logIfEnabled(fqcn, Level.WARN, null, msg, e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.logIfEnabled(fqcn, Level.ERROR, null, msg)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#error(String)
     */
    @Override
    public void error(String msg) {
        logger.logIfEnabled(fqcn, Level.ERROR, null, msg);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code logger.logIfEnabled(fqcn, Level.ERROR, null, msg, arguments)}。
     *
     * @param msg 消息
     * @param arguments 实参数组
     * @see org.apache.dubbo.common.logger.Logger#error(String,Object[])
     */
    @Override
    public void error(String msg, Object... arguments) {
        logger.logIfEnabled(fqcn, Level.ERROR, null, msg, arguments);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code logger.logIfEnabled(fqcn, Level.ERROR, null, e == null ? null : e.getMessage(), e)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#error(Throwable)
     */
    @Override
    public void error(Throwable e) {
        logger.logIfEnabled(fqcn, Level.ERROR, null, e == null ? null : e.getMessage(), e);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code logger.logIfEnabled(fqcn, Level.ERROR, null, msg, e)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#error(String,Throwable)
     */
    @Override
    public void error(String msg, Throwable e) {
        logger.logIfEnabled(fqcn, Level.ERROR, null, msg, e);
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
     * 检查当前状态。判定条件为 {@code logger.isWarnEnabled()}。
     *
     * @see org.apache.dubbo.common.logger.Logger#isWarnEnabled
     */
    @Override
    public boolean isWarnEnabled() {
        return logger.isWarnEnabled();
    }

    /**
     * 判断错误启用条件是否成立。判定条件为 {@code logger.isErrorEnabled()}。
     *
     * @see org.apache.dubbo.common.logger.Logger#isErrorEnabled
     */
    @Override
    public boolean isErrorEnabled() {
        return logger.isErrorEnabled();
    }

    // test purpose only
    /**
     * 读取日志记录器。
     *
     * @return 日志记录器
     */
    public org.apache.logging.log4j.Logger getLogger() {
        return logger;
    }
}
