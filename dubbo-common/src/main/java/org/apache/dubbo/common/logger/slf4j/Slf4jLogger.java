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
import org.apache.dubbo.common.logger.support.FailsafeLogger;

import org.slf4j.helpers.FormattingTuple;
import org.slf4j.helpers.MessageFormatter;
import org.slf4j.spi.LocationAwareLogger;

/**
 * 框架日志中的 {@code Slf4jLogger}。
 * 承接 {@link org.apache.dubbo.common.logger.Logger} 的约定。
 */
public class Slf4jLogger implements Logger {

    private final String fqcn;

    /** 记录 Slf4jLogger 的运行日志。 */
    private final org.slf4j.Logger logger;

    /** 在 {@code trace} 中通过 {@code log} 访问的 {@code LocationAwareLogger}。 */
    private final LocationAwareLogger locationAwareLogger;

    /**
     * 构造时保存日志记录器。
     *
     * @param logger 日志记录器
     */
    public Slf4jLogger(org.slf4j.Logger logger) {
        if (logger instanceof LocationAwareLogger) {
            locationAwareLogger = (LocationAwareLogger) logger;
        } else {
            locationAwareLogger = null;
        }
        this.fqcn = FailsafeLogger.class.getName();
        this.logger = logger;
    }

    /**
     * 构造时保存{@code fqcn}、日志记录器。
     *
     * @param logger 日志记录器
     */
    public Slf4jLogger(String fqcn, org.slf4j.Logger logger) {
        if (logger instanceof LocationAwareLogger) {
            locationAwareLogger = (LocationAwareLogger) logger;
        } else {
            locationAwareLogger = null;
        }
        this.fqcn = fqcn;
        this.logger = logger;
    }

    /**
     * 相关处理委托给 {@code locationAwareLogger.log}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#trace(String)
     */
    @Override
    public void trace(String msg) {
        if (locationAwareLogger != null) {
            locationAwareLogger.log(null, fqcn, LocationAwareLogger.TRACE_INT, msg, null, null);
            return;
        }
        logger.trace(msg);
    }

    /**
     * 相关处理委托给 {@code locationAwareLogger.isTraceEnabled}。
     *
     * @param msg 消息
     * @param arguments 实参数组
     * @see org.apache.dubbo.common.logger.Logger#trace(String,Object[])
     */
    @Override
    public void trace(String msg, Object... arguments) {
        if (locationAwareLogger != null && locationAwareLogger.isTraceEnabled()) {
            FormattingTuple ft = MessageFormatter.arrayFormat(msg, arguments);
            locationAwareLogger.log(
                    null, fqcn, LocationAwareLogger.TRACE_INT, msg, ft.getArgArray(), ft.getThrowable());
            return;
        }
        logger.trace(msg, arguments);
    }

    /**
     * 相关处理委托给 {@code locationAwareLogger.log}。
     *
     * @see org.apache.dubbo.common.logger.Logger#trace(Throwable)
     */
    @Override
    public void trace(Throwable e) {
        if (locationAwareLogger != null) {
            locationAwareLogger.log(
                    null, fqcn, LocationAwareLogger.TRACE_INT, e == null ? null : e.getMessage(), null, e);
            return;
        }
        logger.trace(e == null ? null : e.getMessage(), e);
    }

    /**
     * 相关处理委托给 {@code locationAwareLogger.log}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#trace(String,Throwable)
     */
    @Override
    public void trace(String msg, Throwable e) {
        if (locationAwareLogger != null) {
            locationAwareLogger.log(null, fqcn, LocationAwareLogger.TRACE_INT, msg, null, e);
            return;
        }
        logger.trace(msg, e);
    }

    /**
     * 相关处理委托给 {@code locationAwareLogger.log}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#debug(String)
     */
    @Override
    public void debug(String msg) {
        if (locationAwareLogger != null) {
            locationAwareLogger.log(null, fqcn, LocationAwareLogger.DEBUG_INT, msg, null, null);
            return;
        }
        logger.debug(msg);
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
        if (locationAwareLogger != null && locationAwareLogger.isDebugEnabled()) {
            FormattingTuple ft = MessageFormatter.arrayFormat(msg, arguments);
            locationAwareLogger.log(
                    null, fqcn, LocationAwareLogger.DEBUG_INT, msg, ft.getArgArray(), ft.getThrowable());
            return;
        }
        logger.debug(msg, arguments);
    }

    /**
     * 相关处理委托给 {@code locationAwareLogger.log}。
     *
     * @see org.apache.dubbo.common.logger.Logger#debug(Throwable)
     */
    @Override
    public void debug(Throwable e) {
        if (locationAwareLogger != null) {
            locationAwareLogger.log(
                    null, fqcn, LocationAwareLogger.DEBUG_INT, e == null ? null : e.getMessage(), null, e);
            return;
        }
        logger.debug(e == null ? null : e.getMessage(), e);
    }

    /**
     * 相关处理委托给 {@code locationAwareLogger.log}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#debug(String,Throwable)
     */
    @Override
    public void debug(String msg, Throwable e) {
        if (locationAwareLogger != null) {
            locationAwareLogger.log(null, fqcn, LocationAwareLogger.DEBUG_INT, msg, null, e);
            return;
        }
        logger.debug(msg, e);
    }

    /**
     * 相关处理委托给 {@code locationAwareLogger.log}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#info(String)
     */
    @Override
    public void info(String msg) {
        if (locationAwareLogger != null) {
            locationAwareLogger.log(null, fqcn, LocationAwareLogger.INFO_INT, msg, null, null);
            return;
        }
        logger.info(msg);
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
        if (locationAwareLogger != null && locationAwareLogger.isInfoEnabled()) {
            FormattingTuple ft = MessageFormatter.arrayFormat(msg, arguments);
            locationAwareLogger.log(null, fqcn, LocationAwareLogger.INFO_INT, msg, ft.getArgArray(), ft.getThrowable());
            return;
        }
        logger.info(msg, arguments);
    }

    /**
     * 相关处理委托给 {@code locationAwareLogger.log}。
     *
     * @see org.apache.dubbo.common.logger.Logger#info(Throwable)
     */
    @Override
    public void info(Throwable e) {
        if (locationAwareLogger != null) {
            locationAwareLogger.log(
                    null, fqcn, LocationAwareLogger.INFO_INT, e == null ? null : e.getMessage(), null, e);
            return;
        }
        logger.info(e == null ? null : e.getMessage(), e);
    }

    /**
     * 相关处理委托给 {@code locationAwareLogger.log}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#info(String,Throwable)
     */
    @Override
    public void info(String msg, Throwable e) {
        if (locationAwareLogger != null) {
            locationAwareLogger.log(null, fqcn, LocationAwareLogger.INFO_INT, msg, null, e);
            return;
        }
        logger.info(msg, e);
    }

    /**
     * 相关处理委托给 {@code locationAwareLogger.log}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#warn(String)
     */
    @Override
    public void warn(String msg) {
        if (locationAwareLogger != null) {
            locationAwareLogger.log(null, fqcn, LocationAwareLogger.WARN_INT, msg, null, null);
            return;
        }
        logger.warn(msg);
    }

    /**
     * 相关处理委托给 {@code locationAwareLogger.isWarnEnabled}。
     *
     * @param msg 消息
     * @param arguments 实参数组
     * @see org.apache.dubbo.common.logger.Logger#warn(String,Object[])
     */
    @Override
    public void warn(String msg, Object... arguments) {
        if (locationAwareLogger != null && locationAwareLogger.isWarnEnabled()) {
            FormattingTuple ft = MessageFormatter.arrayFormat(msg, arguments);
            locationAwareLogger.log(null, fqcn, LocationAwareLogger.WARN_INT, msg, ft.getArgArray(), ft.getThrowable());
            return;
        }
        logger.warn(msg, arguments);
    }

    /**
     * 相关处理委托给 {@code locationAwareLogger.log}。
     *
     * @see org.apache.dubbo.common.logger.Logger#warn(Throwable)
     */
    @Override
    public void warn(Throwable e) {
        if (locationAwareLogger != null) {
            locationAwareLogger.log(
                    null, fqcn, LocationAwareLogger.WARN_INT, e == null ? null : e.getMessage(), null, e);
            return;
        }
        logger.warn(e == null ? null : e.getMessage(), e);
    }

    /**
     * 相关处理委托给 {@code locationAwareLogger.log}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#warn(String,Throwable)
     */
    @Override
    public void warn(String msg, Throwable e) {
        if (locationAwareLogger != null) {
            locationAwareLogger.log(null, fqcn, LocationAwareLogger.WARN_INT, msg, null, e);
            return;
        }
        logger.warn(msg, e);
    }

    /**
     * 相关处理委托给 {@code locationAwareLogger.log}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#error(String)
     */
    @Override
    public void error(String msg) {
        if (locationAwareLogger != null) {
            locationAwareLogger.log(null, fqcn, LocationAwareLogger.ERROR_INT, msg, null, null);
            return;
        }
        logger.error(msg);
    }

    /**
     * 相关处理委托给 {@code locationAwareLogger.isErrorEnabled}。
     *
     * @param msg 消息
     * @param arguments 实参数组
     * @see org.apache.dubbo.common.logger.Logger#error(String,Object[])
     */
    @Override
    public void error(String msg, Object... arguments) {
        if (locationAwareLogger != null && locationAwareLogger.isErrorEnabled()) {
            FormattingTuple ft = MessageFormatter.arrayFormat(msg, arguments);
            locationAwareLogger.log(
                    null, fqcn, LocationAwareLogger.ERROR_INT, msg, ft.getArgArray(), ft.getThrowable());
            return;
        }
        logger.error(msg, arguments);
    }

    /**
     * 相关处理委托给 {@code locationAwareLogger.log}。
     *
     * @see org.apache.dubbo.common.logger.Logger#error(Throwable)
     */
    @Override
    public void error(Throwable e) {
        if (locationAwareLogger != null) {
            locationAwareLogger.log(
                    null, fqcn, LocationAwareLogger.ERROR_INT, e == null ? null : e.getMessage(), null, e);
            return;
        }
        logger.error(e == null ? null : e.getMessage(), e);
    }

    /**
     * 相关处理委托给 {@code locationAwareLogger.log}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#error(String,Throwable)
     */
    @Override
    public void error(String msg, Throwable e) {
        if (locationAwareLogger != null) {
            locationAwareLogger.log(null, fqcn, LocationAwareLogger.ERROR_INT, msg, null, e);
            return;
        }
        logger.error(msg, e);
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

    /**
     * 读取级别。{@code logger.isTraceEnabled()} 成立时返回 {@code Level.TRACE}。
     *
     * @param logger 日志记录器
     * @return 级别
     */
    public static Level getLevel(org.slf4j.Logger logger) {
        if (logger.isTraceEnabled()) {
            return Level.TRACE;
        }
        if (logger.isDebugEnabled()) {
            return Level.DEBUG;
        }
        if (logger.isInfoEnabled()) {
            return Level.INFO;
        }
        if (logger.isWarnEnabled()) {
            return Level.WARN;
        }
        if (logger.isErrorEnabled()) {
            return Level.ERROR;
        }
        return Level.OFF;
    }

    /**
     * 读取级别。结果取自 {@code getLevel(logger)}。
     *
     * @return 级别
     */
    public Level getLevel() {
        return getLevel(logger);
    }
}
