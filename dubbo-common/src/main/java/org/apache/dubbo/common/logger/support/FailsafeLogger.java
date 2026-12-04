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
package org.apache.dubbo.common.logger.support;

import org.apache.dubbo.common.Version;
import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.utils.NetUtils;

/**
 * 框架日志中的 {@code FailsafeLogger}。
 * 承接 {@link org.apache.dubbo.common.logger.Logger} 的约定。
 */
public class FailsafeLogger implements Logger {

    /** 记录 FailsafeLogger 的运行日志。 */
    private Logger logger;

    /** 已禁用。保存 {@link #getDisabled} 返回的值。 */
    private static boolean disabled = false;

    /**
     * 构造时保存日志记录器。
     *
     * @param logger 日志记录器
     */
    public FailsafeLogger(Logger logger) {
        this.logger = logger;
    }

    /**
     * 设置已禁用。
     *
     * @param disabled 已禁用
     */
    public static void setDisabled(boolean disabled) {
        FailsafeLogger.disabled = disabled;
    }

    /**
     * 读取已禁用。
     *
     * @return 已禁用
     */
    static boolean getDisabled() {
        return disabled;
    }

    /**
     * 读取日志记录器。
     *
     * @return 日志记录器
     */
    public Logger getLogger() {
        return logger;
    }

    /**
     * 设置日志记录器。
     *
     * @param logger 日志记录器
     */
    public void setLogger(Logger logger) {
        this.logger = logger;
    }

    /**
     * 追加上下文消息。相关处理委托给 {@code Version.getVersion}。
     *
     * @param msg 消息
     */
    private String appendContextMessage(String msg) {
        return " [DUBBO] " + msg + ", dubbo version: " + Version.getVersion() + ", current host: "
                + NetUtils.getLocalHost();
    }

    /**
     * {@code disabled || !logger.isTraceEnabled()} 成立时直接结束处理。
     * 其中追加上下文消息的步骤交给 {@link #appendContextMessage}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#trace(String,Throwable)
     */
    @Override
    public void trace(String msg, Throwable e) {
        if (disabled || !logger.isTraceEnabled()) {
            return;
        }
        try {
            logger.trace(appendContextMessage(msg), e);
        } catch (Throwable ignored) {
        }
    }

    /**
     * {@code disabled || !logger.isTraceEnabled()} 成立时直接结束处理。
     *
     * @see org.apache.dubbo.common.logger.Logger#trace(Throwable)
     */
    @Override
    public void trace(Throwable e) {
        if (disabled || !logger.isTraceEnabled()) {
            return;
        }
        try {
            logger.trace(e);
        } catch (Throwable ignored) {
        }
    }

    /**
     * {@code disabled || !logger.isTraceEnabled()} 成立时直接结束处理。
     * 其中追加上下文消息的步骤交给 {@link #appendContextMessage}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#trace(String)
     */
    @Override
    public void trace(String msg) {
        if (disabled || !logger.isTraceEnabled()) {
            return;
        }
        try {
            logger.trace(appendContextMessage(msg));
        } catch (Throwable ignored) {
        }
    }

    /**
     * {@code disabled || !logger.isTraceEnabled()} 成立时直接结束处理。
     * 其中追加上下文消息的步骤交给 {@link #appendContextMessage}。
     *
     * @param msg 消息
     * @param arguments 实参数组
     * @see org.apache.dubbo.common.logger.Logger#trace(String,Object[])
     */
    @Override
    public void trace(String msg, Object... arguments) {
        if (disabled || !logger.isTraceEnabled()) {
            return;
        }
        try {
            logger.trace(appendContextMessage(msg), arguments);
        } catch (Throwable ignored) {
        }
    }

    /**
     * {@code disabled || !logger.isDebugEnabled()} 成立时直接结束处理。
     * 其中追加上下文消息的步骤交给 {@link #appendContextMessage}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#debug(String,Throwable)
     */
    @Override
    public void debug(String msg, Throwable e) {
        if (disabled || !logger.isDebugEnabled()) {
            return;
        }
        try {
            logger.debug(appendContextMessage(msg), e);
        } catch (Throwable ignored) {
        }
    }

    /**
     * {@code disabled || !logger.isDebugEnabled()} 成立时直接结束处理。
     *
     * @see org.apache.dubbo.common.logger.Logger#debug(Throwable)
     */
    @Override
    public void debug(Throwable e) {
        if (disabled || !logger.isDebugEnabled()) {
            return;
        }
        try {
            logger.debug(e);
        } catch (Throwable ignored) {
        }
    }

    /**
     * {@code disabled || !logger.isDebugEnabled()} 成立时直接结束处理。
     * 其中追加上下文消息的步骤交给 {@link #appendContextMessage}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#debug(String)
     */
    @Override
    public void debug(String msg) {
        if (disabled || !logger.isDebugEnabled()) {
            return;
        }
        try {
            logger.debug(appendContextMessage(msg));
        } catch (Throwable ignored) {
        }
    }

    /**
     * {@code disabled || !logger.isDebugEnabled()} 成立时直接结束处理。
     * 其中追加上下文消息的步骤交给 {@link #appendContextMessage}。
     *
     * @param msg 消息
     * @param arguments 实参数组
     * @see org.apache.dubbo.common.logger.Logger#debug(String,Object[])
     */
    @Override
    public void debug(String msg, Object... arguments) {
        if (disabled || !logger.isDebugEnabled()) {
            return;
        }
        try {
            logger.debug(appendContextMessage(msg), arguments);
        } catch (Throwable ignored) {
        }
    }

    /**
     * {@code disabled || !logger.isInfoEnabled()} 成立时直接结束处理。
     * 其中追加上下文消息的步骤交给 {@link #appendContextMessage}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#info(String,Throwable)
     */
    @Override
    public void info(String msg, Throwable e) {
        if (disabled || !logger.isInfoEnabled()) {
            return;
        }
        try {
            logger.info(appendContextMessage(msg), e);
        } catch (Throwable ignored) {
        }
    }

    /**
     * {@code disabled || !logger.isInfoEnabled()} 成立时直接结束处理。
     * 其中追加上下文消息的步骤交给 {@link #appendContextMessage}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#info(String)
     */
    @Override
    public void info(String msg) {
        if (disabled || !logger.isInfoEnabled()) {
            return;
        }
        try {
            logger.info(appendContextMessage(msg));
        } catch (Throwable ignored) {
        }
    }

    /**
     * {@code disabled || !logger.isInfoEnabled()} 成立时直接结束处理。
     * 其中追加上下文消息的步骤交给 {@link #appendContextMessage}。
     *
     * @param msg 消息
     * @param arguments 实参数组
     * @see org.apache.dubbo.common.logger.Logger#info(String,Object[])
     */
    @Override
    public void info(String msg, Object... arguments) {
        if (disabled || !logger.isInfoEnabled()) {
            return;
        }
        try {
            logger.info(appendContextMessage(msg), arguments);
        } catch (Throwable ignored) {
        }
    }

    /**
     * {@code disabled || !logger.isWarnEnabled()} 成立时直接结束处理。
     * 其中追加上下文消息的步骤交给 {@link #appendContextMessage}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#warn(String,Throwable)
     */
    @Override
    public void warn(String msg, Throwable e) {
        if (disabled || !logger.isWarnEnabled()) {
            return;
        }
        try {
            logger.warn(appendContextMessage(msg), e);
        } catch (Throwable ignored) {
        }
    }

    /**
     * {@code disabled || !logger.isWarnEnabled()} 成立时直接结束处理。
     * 其中追加上下文消息的步骤交给 {@link #appendContextMessage}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#warn(String)
     */
    @Override
    public void warn(String msg) {
        if (disabled || !logger.isWarnEnabled()) {
            return;
        }
        try {
            logger.warn(appendContextMessage(msg));
        } catch (Throwable ignored) {
        }
    }

    /**
     * {@code disabled || !logger.isWarnEnabled()} 成立时直接结束处理。
     * 其中追加上下文消息的步骤交给 {@link #appendContextMessage}。
     *
     * @param msg 消息
     * @param arguments 实参数组
     * @see org.apache.dubbo.common.logger.Logger#warn(String,Object[])
     */
    @Override
    public void warn(String msg, Object... arguments) {
        if (disabled || !logger.isWarnEnabled()) {
            return;
        }
        try {
            logger.warn(appendContextMessage(msg), arguments);
        } catch (Throwable ignored) {
        }
    }

    /**
     * {@code disabled || !logger.isErrorEnabled()} 成立时直接结束处理。
     * 其中追加上下文消息的步骤交给 {@link #appendContextMessage}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#error(String,Throwable)
     */
    @Override
    public void error(String msg, Throwable e) {
        if (disabled || !logger.isErrorEnabled()) {
            return;
        }
        try {
            logger.error(appendContextMessage(msg), e);
        } catch (Throwable ignored) {
        }
    }

    /**
     * {@code disabled || !logger.isErrorEnabled()} 成立时直接结束处理。
     * 其中追加上下文消息的步骤交给 {@link #appendContextMessage}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.Logger#error(String)
     */
    @Override
    public void error(String msg) {
        if (disabled || !logger.isErrorEnabled()) {
            return;
        }
        try {
            logger.error(appendContextMessage(msg));
        } catch (Throwable ignored) {
        }
    }

    /**
     * {@code disabled || !logger.isErrorEnabled()} 成立时直接结束处理。
     * 其中追加上下文消息的步骤交给 {@link #appendContextMessage}。
     *
     * @param msg 消息
     * @param arguments 实参数组
     * @see org.apache.dubbo.common.logger.Logger#error(String,Object[])
     */
    @Override
    public void error(String msg, Object... arguments) {
        if (disabled || !logger.isErrorEnabled()) {
            return;
        }
        try {
            logger.error(appendContextMessage(msg), arguments);
        } catch (Throwable ignored) {
        }
    }

    /**
     * {@code disabled || !logger.isErrorEnabled()} 成立时直接结束处理。
     *
     * @see org.apache.dubbo.common.logger.Logger#error(Throwable)
     */
    @Override
    public void error(Throwable e) {
        if (disabled || !logger.isErrorEnabled()) {
            return;
        }
        try {
            logger.error(e);
        } catch (Throwable ignored) {
        }
    }

    /**
     * {@code disabled || !logger.isInfoEnabled()} 成立时直接结束处理。
     *
     * @see org.apache.dubbo.common.logger.Logger#info(Throwable)
     */
    @Override
    public void info(Throwable e) {
        if (disabled || !logger.isInfoEnabled()) {
            return;
        }
        try {
            logger.info(e);
        } catch (Throwable ignored) {
        }
    }

    /**
     * {@code disabled || !logger.isWarnEnabled()} 成立时直接结束处理。
     *
     * @see org.apache.dubbo.common.logger.Logger#warn(Throwable)
     */
    @Override
    public void warn(Throwable e) {
        if (disabled || !logger.isWarnEnabled()) {
            return;
        }
        try {
            logger.warn(e);
        } catch (Throwable ignored) {
        }
    }

    /**
     * 判断跟踪启用条件是否成立。{@code disabled} 成立时返回 {@code false}。
     *
     * @see org.apache.dubbo.common.logger.Logger#isTraceEnabled
     */
    @Override
    public boolean isTraceEnabled() {
        if (disabled) {
            return false;
        }
        try {
            return logger.isTraceEnabled();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * {@code disabled} 成立时返回 {@code false}。
     *
     * @see org.apache.dubbo.common.logger.Logger#isDebugEnabled
     */
    @Override
    public boolean isDebugEnabled() {
        if (disabled) {
            return false;
        }
        try {
            return logger.isDebugEnabled();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * 判断信息启用条件是否成立。{@code disabled} 成立时返回 {@code false}。
     *
     * @see org.apache.dubbo.common.logger.Logger#isInfoEnabled
     */
    @Override
    public boolean isInfoEnabled() {
        if (disabled) {
            return false;
        }
        try {
            return logger.isInfoEnabled();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * {@code disabled} 成立时返回 {@code false}。
     *
     * @see org.apache.dubbo.common.logger.Logger#isWarnEnabled
     */
    @Override
    public boolean isWarnEnabled() {
        if (disabled) {
            return false;
        }
        try {
            return logger.isWarnEnabled();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * 判断错误启用条件是否成立。{@code disabled} 成立时返回 {@code false}。
     *
     * @see org.apache.dubbo.common.logger.Logger#isErrorEnabled
     */
    @Override
    public boolean isErrorEnabled() {
        if (disabled) {
            return false;
        }
        try {
            return logger.isErrorEnabled();
        } catch (Throwable ignored) {
            return false;
        }
    }
}
