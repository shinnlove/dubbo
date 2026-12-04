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

import org.apache.dubbo.common.logger.helpers.FormattingTuple;
import org.apache.dubbo.common.logger.helpers.MessageFormatter;
import org.apache.dubbo.common.utils.StringUtils;

import java.util.function.Supplier;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.INTERNAL_ERROR;

/**
 * 框架日志中的 {@code FluentLoggerImpl}。
 * 承接 {@link org.apache.dubbo.common.logger.FluentLogger} 的约定。
 */
final class FluentLoggerImpl implements FluentLogger {

    /** 委托对象。 */
    private final ErrorTypeAwareLogger delegate;

    /** 根节点。 */
    private final FluentLoggerImpl root;

    /** 异常原因。 */
    private String cause = StringUtils.EMPTY_STRING;

    private String extendedInformation = StringUtils.EMPTY_STRING;

    /** 由 {@code trace} 查询的{@code Supplier<String>}。 */
    private Supplier<String> messageSupplier;

    /** 消息。 */
    private String message;

    /** 实参数组。保存 {@link #formatArgs} 返回的值。 */
    private Object[] args;

    /**
     * 使用键 创建 {@code FluentLoggerImpl}。
     *
     * @param key 键
     */
    FluentLoggerImpl(Class<?> key) {
        delegate = LoggerFactory.getErrorTypeAwareLogger(FluentLoggerImpl.class.getName(), key);
        root = this;
    }

    /**
     * 使用键 创建 {@code FluentLoggerImpl}。
     *
     * @param key 键
     */
    FluentLoggerImpl(String key) {
        delegate = LoggerFactory.getErrorTypeAwareLogger(FluentLoggerImpl.class.getName(), key);
        root = this;
    }

    /**
     * 构造时保存根节点。
     *
     * @param logger 日志记录器
     */
    private FluentLoggerImpl(FluentLoggerImpl logger) {
        delegate = logger.delegate;
        root = logger;
    }

    /**
     * 异常原因为空时返回 {@code this}。其中读取日志记录器的步骤交给 {@link #getLogger}。
     *
     * @param cause 异常原因
     * @see org.apache.dubbo.common.logger.FluentLogger#cause
     */
    @Override
    public FluentLogger cause(String cause) {
        if (cause == null) {
            return this;
        }
        FluentLoggerImpl logger = getLogger();
        logger.cause = cause;
        return logger;
    }

    /**
     * {@code extendedInformation}为空时返回 {@code this}。
     * 其中读取日志记录器的步骤交给 {@link #getLogger}。
     *
     * @see org.apache.dubbo.common.logger.FluentLogger#more
     */
    @Override
    public FluentLogger more(String extendedInformation) {
        if (extendedInformation == null) {
            return this;
        }
        FluentLoggerImpl logger = getLogger();
        logger.extendedInformation = extendedInformation;
        return logger;
    }

    /**
     * 其中读取日志记录器的步骤交给 {@link #getLogger}。
     *
     * @param message 消息
     * @see org.apache.dubbo.common.logger.FluentLogger#msg(String)
     */
    @Override
    public FluentLogger msg(String message) {
        FluentLoggerImpl logger = getLogger();
        logger.message = message;
        return logger;
    }

    /**
     * 其中读取日志记录器的步骤交给 {@link #getLogger}。
     *
     * @param message 消息
     * @param args 实参数组
     * @see org.apache.dubbo.common.logger.FluentLogger#msg(String,Object[])
     */
    @Override
    public FluentLogger msg(String message, Object... args) {
        FluentLoggerImpl logger = getLogger();
        logger.message = message;
        logger.args = args;
        return logger;
    }

    /**
     * 其中读取日志记录器的步骤交给 {@link #getLogger}。
     *
     * @see org.apache.dubbo.common.logger.FluentLogger#msg(java.util.function.Supplier)
     */
    @Override
    public FluentLogger msg(Supplier<String> supplier) {
        FluentLoggerImpl logger = getLogger();
        logger.messageSupplier = supplier;
        return logger;
    }

    /**
     * 内部调用 {@link #formatArgs}。
     *
     * @see org.apache.dubbo.common.logger.FluentLogger#trace()
     */
    @Override
    public void trace() {
        if (message != null) {
            if (args != null && args.length > 0) {
                if (delegate.isTraceEnabled()) {
                    delegate.trace(message, formatArgs(args));
                }
            } else {
                delegate.trace(message);
            }
        } else if (messageSupplier != null) {
            if (delegate.isTraceEnabled()) {
                delegate.trace(messageSupplier.get());
            }
        } else {
            warnMessageMissing();
        }
    }

    /**
     * 内部调用 {@link #formatArgs}。
     *
     * @see org.apache.dubbo.common.logger.FluentLogger#trace(Throwable)
     */
    @Override
    public void trace(Throwable t) {
        if (message != null) {
            int len = args == null ? 0 : args.length;
            if (len > 0) {
                if (delegate.isTraceEnabled()) {
                    Object[] arr = new Object[len + 1];
                    System.arraycopy(args, 0, arr, 0, len);
                    arr[len] = t;
                    delegate.trace(message, formatArgs(arr));
                }
            } else {
                delegate.trace(message, t);
            }
        } else if (messageSupplier != null) {
            if (delegate.isTraceEnabled()) {
                delegate.trace(messageSupplier.get(), t);
            }
        } else {
            warnMessageMissing();
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code delegate.trace(message)}。
     *
     * @param message 消息
     * @see org.apache.dubbo.common.logger.FluentLogger#trace(String)
     */
    @Override
    public void trace(String message) {
        delegate.trace(message);
    }

    /**
     * 内部调用 {@link #formatArgs}。
     *
     * @param message 消息
     * @param args 实参数组
     * @see org.apache.dubbo.common.logger.FluentLogger#trace(String,Object[])
     */
    @Override
    public void trace(String message, Object... args) {
        if (args == null || args.length == 0) {
            delegate.trace(message);
        } else if (delegate.isTraceEnabled()) {
            delegate.trace(message, formatArgs(args));
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code delegate.trace(message, t)}。
     *
     * @param message 消息
     * @see org.apache.dubbo.common.logger.FluentLogger#trace(String,Throwable)
     */
    @Override
    public void trace(String message, Throwable t) {
        delegate.trace(message, t);
    }

    /**
     * 内部调用 {@link #formatArgs}。
     *
     * @see org.apache.dubbo.common.logger.FluentLogger#debug()
     */
    @Override
    public void debug() {
        if (message != null) {
            if (args != null && args.length > 0) {
                if (delegate.isDebugEnabled()) {
                    delegate.debug(message, formatArgs(args));
                }
            } else {
                delegate.debug(message);
            }
        } else if (messageSupplier != null) {
            if (delegate.isDebugEnabled()) {
                delegate.debug(messageSupplier.get());
            }
        } else {
            warnMessageMissing();
        }
    }

    /**
     * 内部调用 {@link #formatArgs}。
     *
     * @see org.apache.dubbo.common.logger.FluentLogger#debug(Throwable)
     */
    @Override
    public void debug(Throwable t) {
        if (message != null) {
            int len = args == null ? 0 : args.length;
            if (len > 0) {
                if (delegate.isDebugEnabled()) {
                    Object[] arr = new Object[len + 1];
                    System.arraycopy(args, 0, arr, 0, len);
                    arr[len] = t;
                    delegate.debug(message, formatArgs(arr));
                }
            } else {
                delegate.debug(message, t);
            }
        } else if (messageSupplier != null) {
            if (delegate.isDebugEnabled()) {
                delegate.debug(messageSupplier.get(), t);
            }
        } else {
            warnMessageMissing();
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code delegate.debug(message)}。
     *
     * @param message 消息
     * @see org.apache.dubbo.common.logger.FluentLogger#debug(String)
     */
    @Override
    public void debug(String message) {
        delegate.debug(message);
    }

    /**
     * 内部调用 {@link #formatArgs}。
     *
     * @param message 消息
     * @param args 实参数组
     * @see org.apache.dubbo.common.logger.FluentLogger#debug(String,Object[])
     */
    @Override
    public void debug(String message, Object... args) {
        if (args == null || args.length == 0) {
            delegate.debug(message);
        } else if (delegate.isDebugEnabled()) {
            delegate.debug(message, formatArgs(args));
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code delegate.debug(message, t)}。
     *
     * @param message 消息
     * @see org.apache.dubbo.common.logger.FluentLogger#debug(String,Throwable)
     */
    @Override
    public void debug(String message, Throwable t) {
        delegate.debug(message, t);
    }

    /**
     * 内部调用 {@link #formatArgs}。
     *
     * @see org.apache.dubbo.common.logger.FluentLogger#info()
     */
    @Override
    public void info() {
        if (message != null) {
            if (args != null && args.length > 0) {
                if (delegate.isInfoEnabled()) {
                    delegate.info(message, formatArgs(args));
                }
            } else {
                delegate.info(message);
            }
        } else if (messageSupplier != null) {
            if (delegate.isInfoEnabled()) {
                delegate.info(messageSupplier.get());
            }
        } else {
            warnMessageMissing();
        }
    }

    /**
     * 内部调用 {@link #formatArgs}。
     *
     * @see org.apache.dubbo.common.logger.FluentLogger#info(Throwable)
     */
    @Override
    public void info(Throwable t) {
        if (message != null) {
            int len = args == null ? 0 : args.length;
            if (len > 0) {
                if (delegate.isInfoEnabled()) {
                    Object[] arr = new Object[len + 1];
                    System.arraycopy(args, 0, arr, 0, len);
                    arr[len] = t;
                    delegate.info(message, formatArgs(arr));
                }
            } else {
                delegate.info(message, t);
            }
        } else if (messageSupplier != null) {
            if (delegate.isInfoEnabled()) {
                delegate.info(messageSupplier.get(), t);
            }
        } else {
            warnMessageMissing();
        }
    }

    /**
     * 内部调用 {@link #formatArgs}。
     *
     * @param message 消息
     * @param args 实参数组
     * @see org.apache.dubbo.common.logger.FluentLogger#info(String,Object[])
     */
    @Override
    public void info(String message, Object... args) {
        if (args == null || args.length == 0) {
            delegate.info(message);
        } else if (delegate.isInfoEnabled()) {
            delegate.info(message, formatArgs(args));
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code delegate.info(message)}。
     *
     * @param message 消息
     * @see org.apache.dubbo.common.logger.FluentLogger#info(String)
     */
    @Override
    public void info(String message) {
        delegate.info(message);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code delegate.info(message, t)}。
     *
     * @param message 消息
     * @see org.apache.dubbo.common.logger.FluentLogger#info(String,Throwable)
     */
    @Override
    public void info(String message, Throwable t) {
        delegate.info(message, t);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code warn(INTERNAL_ERROR)}。
     *
     * @see org.apache.dubbo.common.logger.FluentLogger#internalWarn()
     */
    @Override
    public void internalWarn() {
        warn(INTERNAL_ERROR);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code warn(INTERNAL_ERROR, t)}。
     *
     * @see org.apache.dubbo.common.logger.FluentLogger#internalWarn(Throwable)
     */
    @Override
    public void internalWarn(Throwable t) {
        warn(INTERNAL_ERROR, t);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code warn(INTERNAL_ERROR, message)}。
     *
     * @param message 消息
     * @see org.apache.dubbo.common.logger.FluentLogger#internalWarn(String)
     */
    @Override
    public void internalWarn(String message) {
        warn(INTERNAL_ERROR, message);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code warn(INTERNAL_ERROR, message, args)}。
     *
     * @param message 消息
     * @param args 实参数组
     * @see org.apache.dubbo.common.logger.FluentLogger#internalWarn(String,Object[])
     */
    @Override
    public void internalWarn(String message, Object... args) {
        warn(INTERNAL_ERROR, message, args);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code warn(INTERNAL_ERROR, message, t)}。
     *
     * @param message 消息
     * @see org.apache.dubbo.common.logger.FluentLogger#internalWarn(String,Throwable)
     */
    @Override
    public void internalWarn(String message, Throwable t) {
        warn(INTERNAL_ERROR, message, t);
    }

    /**
     * 内部调用 {@link #formatAndWarn}。
     *
     * @param code 代码
     * @see org.apache.dubbo.common.logger.FluentLogger#warn(String)
     */
    @Override
    public void warn(String code) {
        if (message != null) {
            if (args != null && args.length > 0) {
                formatAndWarn(code, message, args);
            } else {
                delegate.warn(code, cause, extendedInformation, message);
            }
        } else if (messageSupplier != null) {
            if (delegate.isWarnEnabled()) {
                delegate.warn(code, cause, extendedInformation, messageSupplier.get());
            }
        } else {
            warnMessageMissing();
        }
    }

    /**
     * 内部调用 {@link #formatArgs}。
     *
     * @param code 代码
     * @see org.apache.dubbo.common.logger.FluentLogger#warn(String,Throwable)
     */
    @Override
    public void warn(String code, Throwable t) {
        if (message != null) {
            if (args != null && args.length > 0) {
                if (delegate.isWarnEnabled()) {
                    FormattingTuple tuple = MessageFormatter.arrayFormat(message, formatArgs(args));
                    delegate.warn(code, cause, extendedInformation, tuple.getMessage(), t);
                }
            } else {
                delegate.warn(code, cause, extendedInformation, message, t);
            }
        } else if (messageSupplier != null && delegate.isWarnEnabled()) {
            delegate.warn(code, cause, extendedInformation, messageSupplier.get(), t);
        }
    }

    /**
     * 内部调用 {@link #formatAndWarn}。
     *
     * @param code 代码
     * @param message 消息
     * @param args 实参数组
     * @see org.apache.dubbo.common.logger.FluentLogger#warn(String,String,Object[])
     */
    @Override
    public void warn(String code, String message, Object... args) {
        if (args == null || args.length == 0) {
            delegate.warn(code, cause, extendedInformation, message);
            return;
        }
        formatAndWarn(code, message, args);
    }

    /**
     * {@code !delegate.isWarnEnabled()} 成立时直接结束处理。内部调用 {@link #formatArgs}。
     *
     * @param code 代码
     * @param message 消息
     * @param args 实参数组
     */
    private void formatAndWarn(String code, String message, Object... args) {
        if (!delegate.isWarnEnabled()) {
            return;
        }
        FormattingTuple tuple = MessageFormatter.arrayFormat(message, formatArgs(args));
        if (tuple.getThrowable() == null) {
            delegate.warn(code, cause, extendedInformation, tuple.getMessage());
        } else {
            delegate.warn(code, cause, extendedInformation, tuple.getMessage(), tuple.getThrowable());
        }
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code delegate.warn(code, cause, extendedInformation, message, t)}。
     *
     * @param code 代码
     * @param message 消息
     * @see org.apache.dubbo.common.logger.FluentLogger#warn(String,String,Throwable)
     */
    @Override
    public void warn(String code, String message, Throwable t) {
        delegate.warn(code, cause, extendedInformation, message, t);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code error(INTERNAL_ERROR)}。
     *
     * @see org.apache.dubbo.common.logger.FluentLogger#internalError()
     */
    @Override
    public void internalError() {
        error(INTERNAL_ERROR);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code error(INTERNAL_ERROR, t)}。
     *
     * @see org.apache.dubbo.common.logger.FluentLogger#internalError(Throwable)
     */
    @Override
    public void internalError(Throwable t) {
        error(INTERNAL_ERROR, t);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code error(INTERNAL_ERROR, message)}。
     *
     * @param message 消息
     * @see org.apache.dubbo.common.logger.FluentLogger#internalError(String)
     */
    @Override
    public void internalError(String message) {
        error(INTERNAL_ERROR, message);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code error(INTERNAL_ERROR, message, args)}。
     *
     * @param message 消息
     * @param args 实参数组
     * @see org.apache.dubbo.common.logger.FluentLogger#internalError(String,Object[])
     */
    @Override
    public void internalError(String message, Object... args) {
        error(INTERNAL_ERROR, message, args);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code error(INTERNAL_ERROR, message, t)}。
     *
     * @param message 消息
     * @see org.apache.dubbo.common.logger.FluentLogger#internalError(String,Throwable)
     */
    @Override
    public void internalError(String message, Throwable t) {
        error(INTERNAL_ERROR, message, t);
    }

    /**
     * 内部调用 {@link #formatAndError}。
     *
     * @param code 代码
     * @see org.apache.dubbo.common.logger.FluentLogger#error(String)
     */
    @Override
    public void error(String code) {
        if (message != null) {
            if (args != null && args.length > 0) {
                formatAndError(code, message, args);
            } else {
                delegate.error(code, cause, extendedInformation, message);
            }
        } else if (messageSupplier != null) {
            if (delegate.isErrorEnabled()) {
                delegate.error(code, cause, extendedInformation, messageSupplier.get());
            }
        } else {
            warnMessageMissing();
        }
    }

    /**
     * 内部调用 {@link #formatArgs}。
     *
     * @param code 代码
     * @see org.apache.dubbo.common.logger.FluentLogger#error(String,Throwable)
     */
    @Override
    public void error(String code, Throwable t) {
        if (message != null) {
            if (args != null && args.length > 0) {
                if (delegate.isErrorEnabled()) {
                    FormattingTuple tuple = MessageFormatter.arrayFormat(message, formatArgs(args));
                    delegate.error(code, cause, extendedInformation, tuple.getMessage(), t);
                }
            } else {
                delegate.error(code, cause, extendedInformation, message, t);
            }
        } else if (messageSupplier != null) {
            if (delegate.isErrorEnabled()) {
                delegate.error(code, cause, extendedInformation, messageSupplier.get(), t);
            }
        } else {
            warnMessageMissing();
        }
    }

    /**
     * 内部调用 {@link #formatAndError}。
     *
     * @param code 代码
     * @param message 消息
     * @param args 实参数组
     * @see org.apache.dubbo.common.logger.FluentLogger#error(String,String,Object[])
     */
    @Override
    public void error(String code, String message, Object... args) {
        if (args == null || args.length == 0) {
            delegate.error(code, cause, extendedInformation, message);
            return;
        }
        formatAndError(code, message, args);
    }

    /**
     * {@code !delegate.isErrorEnabled()} 成立时直接结束处理。内部调用 {@link #formatArgs}。
     *
     * @param code 代码
     * @param message 消息
     * @param args 实参数组
     */
    private void formatAndError(String code, String message, Object... args) {
        if (!delegate.isErrorEnabled()) {
            return;
        }
        FormattingTuple tuple = MessageFormatter.arrayFormat(message, formatArgs(args));
        if (tuple.getThrowable() == null) {
            delegate.error(code, cause, extendedInformation, tuple.getMessage());
        } else {
            delegate.error(code, cause, extendedInformation, tuple.getMessage(), tuple.getThrowable());
        }
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code delegate.error(code, cause, extendedInformation, message, t)}。
     *
     * @param code 代码
     * @param message 消息
     * @see org.apache.dubbo.common.logger.FluentLogger#error(String,String,Throwable)
     */
    @Override
    public void error(String code, String message, Throwable t) {
        delegate.error(code, cause, extendedInformation, message, t);
    }

    /**
     * 内部调用 {@code trace}。
     *
     * @param level 级别
     * @see org.apache.dubbo.common.logger.FluentLogger#log(org.apache.dubbo.common.logger.Level)
     */
    @Override
    public void log(Level level) {
        switch (level) {
            case TRACE:
                trace();
                break;
            case DEBUG:
                debug();
                break;
            case INFO:
                info();
                break;
            case WARN:
                internalWarn();
                break;
            case ERROR:
                internalError();
                break;
            default:
        }
    }

    /**
     * 内部调用 {@code trace}。
     *
     * @param level 级别
     * @see org.apache.dubbo.common.logger.FluentLogger#log(org.apache.dubbo.common.logger.Level,Throwable)
     */
    @Override
    public void log(Level level, Throwable t) {
        switch (level) {
            case TRACE:
                trace(t);
                break;
            case DEBUG:
                debug(t);
                break;
            case INFO:
                info(t);
                break;
            case WARN:
                internalWarn(t);
                break;
            case ERROR:
                internalError(t);
                break;
            default:
        }
    }

    /**
     * 内部调用 {@code trace}。
     *
     * @param level 级别
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.FluentLogger#log(org.apache.dubbo.common.logger.Level,String)
     */
    @Override
    public void log(Level level, String msg) {
        switch (level) {
            case TRACE:
                trace(msg);
                break;
            case DEBUG:
                debug(msg);
                break;
            case INFO:
                info(msg);
                break;
            case WARN:
                internalWarn(msg);
                break;
            case ERROR:
                internalError(msg);
                break;
            default:
        }
    }

    /**
     * 内部调用 {@code trace}。
     *
     * @param level 级别
     * @param msg 消息
     * @param args 实参数组
     * @see org.apache.dubbo.common.logger.FluentLogger#log(org.apache.dubbo.common.logger.Level,String,Object[])
     */
    @Override
    public void log(Level level, String msg, Object... args) {
        switch (level) {
            case TRACE:
                trace(msg, args);
                break;
            case DEBUG:
                debug(msg, args);
                break;
            case INFO:
                info(msg, args);
                break;
            case WARN:
                internalWarn(msg, args);
                break;
            case ERROR:
                internalError(msg, args);
                break;
            default:
        }
    }

    /**
     * 内部调用 {@code trace}。
     *
     * @param level 级别
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.FluentLogger#log(org.apache.dubbo.common.logger.Level,String,Throwable)
     */
    @Override
    public void log(Level level, String msg, Throwable t) {
        switch (level) {
            case TRACE:
                trace(msg, t);
                break;
            case DEBUG:
                debug(msg, t);
                break;
            case INFO:
                info(msg, t);
                break;
            case WARN:
                internalWarn(msg, t);
                break;
            case ERROR:
                internalError(msg, t);
                break;
            default:
        }
    }

    /**
     * 内部调用 {@code trace}。
     *
     * @param code 代码
     * @param level 级别
     * @see org.apache.dubbo.common.logger.FluentLogger#log(String,org.apache.dubbo.common.logger.Level)
     */
    @Override
    public void log(String code, Level level) {
        switch (level) {
            case TRACE:
                trace();
                break;
            case DEBUG:
                debug();
                break;
            case INFO:
                info();
                break;
            case WARN:
                warn(code);
                break;
            case ERROR:
                error(code);
                break;
            default:
        }
    }

    /**
     * 内部调用 {@code trace}。
     *
     * @param code 代码
     * @param level 级别
     * @param msg 消息
     * @param args 实参数组
     * @see org.apache.dubbo.common.logger.FluentLogger#log(String,org.apache.dubbo.common.logger.Level,String,Object[])
     */
    @Override
    public void log(String code, Level level, String msg, Object... args) {
        switch (level) {
            case TRACE:
                trace(msg, args);
                break;
            case DEBUG:
                debug(msg, args);
                break;
            case INFO:
                info(msg, args);
                break;
            case WARN:
                warn(code, msg, args);
                break;
            case ERROR:
                error(code, msg, args);
                break;
            default:
        }
    }

    /**
     * 内部调用 {@code trace}。
     *
     * @param code 代码
     * @param level 级别
     * @param msg 消息
     * @see org.apache.dubbo.common.logger.FluentLogger#log(String,org.apache.dubbo.common.logger.Level,String,Throwable)
     */
    @Override
    public void log(String code, Level level, String msg, Throwable t) {
        switch (level) {
            case TRACE:
                trace(msg, t);
                break;
            case DEBUG:
                debug(msg, t);
                break;
            case INFO:
                info(msg, t);
                break;
            case WARN:
                warn(code, msg, t);
                break;
            case ERROR:
                error(code, msg, t);
                break;
            default:
        }
    }

    /**
     * 判断跟踪启用条件是否成立。判定条件为 {@code delegate.isTraceEnabled()}。
     *
     * @see org.apache.dubbo.common.logger.FluentLogger#isTraceEnabled
     */
    @Override
    public boolean isTraceEnabled() {
        return delegate.isTraceEnabled();
    }

    /**
     * 检查当前状态。判定条件为 {@code delegate.isDebugEnabled()}。
     *
     * @see org.apache.dubbo.common.logger.FluentLogger#isDebugEnabled
     */
    @Override
    public boolean isDebugEnabled() {
        return delegate.isDebugEnabled();
    }

    /**
     * 判断信息启用条件是否成立。判定条件为 {@code delegate.isInfoEnabled()}。
     *
     * @see org.apache.dubbo.common.logger.FluentLogger#isInfoEnabled
     */
    @Override
    public boolean isInfoEnabled() {
        return delegate.isInfoEnabled();
    }

    /**
     * 检查当前状态。判定条件为 {@code delegate.isWarnEnabled()}。
     *
     * @see org.apache.dubbo.common.logger.FluentLogger#isWarnEnabled
     */
    @Override
    public boolean isWarnEnabled() {
        return delegate.isWarnEnabled();
    }

    /**
     * 判断错误启用条件是否成立。判定条件为 {@code delegate.isErrorEnabled()}。
     *
     * @see org.apache.dubbo.common.logger.FluentLogger#isErrorEnabled
     */
    @Override
    public boolean isErrorEnabled() {
        return delegate.isErrorEnabled();
    }

    /**
     * 读取日志记录器。
     *
     * @return 日志记录器
     */
    private FluentLoggerImpl getLogger() {
        return this == root ? new FluentLoggerImpl(this) : this;
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code delegate.warn(INTERNAL_ERROR, cause, extendedInformation, "Message must not be empty")}。
     */
    private void warnMessageMissing() {
        delegate.warn(INTERNAL_ERROR, cause, extendedInformation, "Message must not be empty");
    }

    /**
     * 返回路径中使用 {@code args} 作为结果。
     *
     * @param args 实参数组
     */
    private static Object[] formatArgs(Object[] args) {
        for (int i = 0; i < args.length; i++) {
            if (args[i] instanceof Supplier) {
                args[i] = ((Supplier<?>) args[i]).get();
            }
        }
        return args;
    }
}
