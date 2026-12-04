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

import org.apache.dubbo.common.logger.Logger;

import org.apache.commons.logging.Log;
import org.slf4j.helpers.FormattingTuple;
import org.slf4j.helpers.MessageFormatter;

/**
 * 框架日志中的 {@code JclLogger}。
 * 承接 {@link org.apache.dubbo.common.logger.Logger} 的约定。
 *
 * Adaptor to commons logging, depends on commons-logging.jar. For more information about commons logging, pls. refer to
 * <a target="_blank" href="http://www.apache.org/">http://www.apache.org/</a>
 */
public class JclLogger implements Logger {

    /** 日志记录器。 */
    private final Log logger;

    /**
     * 构造时保存日志记录器。
     *
     * @param logger 日志记录器
     */
    public JclLogger(Log logger) {
        this.logger = logger;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.trace(msg)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#trace(String)
     */
    @Override
    public void trace(String msg) {
        logger.trace(msg);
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
        logger.trace(ft.getMessage(), ft.getThrowable());
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.trace(e)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#trace(Throwable)
     */
    @Override
    public void trace(Throwable e) {
        logger.trace(e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.trace(msg, e)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#trace(String,Throwable)
     */
    @Override
    public void trace(String msg, Throwable e) {
        logger.trace(msg, e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.debug(msg)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#debug(String)
     */
    @Override
    public void debug(String msg) {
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
        FormattingTuple ft = MessageFormatter.arrayFormat(msg, arguments);
        logger.debug(ft.getMessage(), ft.getThrowable());
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.debug(e)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#debug(Throwable)
     */
    @Override
    public void debug(Throwable e) {
        logger.debug(e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.debug(msg, e)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#debug(String,Throwable)
     */
    @Override
    public void debug(String msg, Throwable e) {
        logger.debug(msg, e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.info(msg)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#info(String)
     */
    @Override
    public void info(String msg) {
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
        FormattingTuple ft = MessageFormatter.arrayFormat(msg, arguments);
        logger.info(ft.getMessage(), ft.getThrowable());
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.info(e)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#info(Throwable)
     */
    @Override
    public void info(Throwable e) {
        logger.info(e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.info(msg, e)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#info(String,Throwable)
     */
    @Override
    public void info(String msg, Throwable e) {
        logger.info(msg, e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.warn(msg)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#warn(String)
     */
    @Override
    public void warn(String msg) {
        logger.warn(msg);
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
        logger.warn(ft.getMessage(), ft.getThrowable());
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.warn(e)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#warn(Throwable)
     */
    @Override
    public void warn(Throwable e) {
        logger.warn(e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.warn(msg, e)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#warn(String,Throwable)
     */
    @Override
    public void warn(String msg, Throwable e) {
        logger.warn(msg, e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.error(msg)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#error(String)
     */
    @Override
    public void error(String msg) {
        logger.error(msg);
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
        logger.error(ft.getMessage(), ft.getThrowable());
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.error(e)}。
     *
     * @see org.apache.dubbo.common.logger.Logger#error(Throwable)
     */
    @Override
    public void error(Throwable e) {
        logger.error(e);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code logger.error(msg, e)}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#error(String,Throwable)
     */
    @Override
    public void error(String msg, Throwable e) {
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
}
