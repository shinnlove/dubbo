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
package org.apache.dubbo.common.utils;

import org.apache.dubbo.common.logger.Logger;

/**
 * 框架公共工具中的 {@code LogHelper}。可从 {@code trace} 查看具体处理。
 */
public class LogHelper {

    private LogHelper() {}

    /**
     * 日志记录器为空时直接结束处理。
     *
     * @param logger 日志记录器
     * @param msg 消息
     */
    public static void trace(Logger logger, String msg) {
        if (logger == null) {
            return;
        }

        if (logger.isTraceEnabled()) {
            logger.trace(msg);
        }
    }

    /**
     * 日志记录器为空时直接结束处理。
     *
     * @param logger 日志记录器
     * @param throwable 异常对象
     */
    public static void trace(Logger logger, Throwable throwable) {
        if (logger == null) {
            return;
        }

        if (logger.isTraceEnabled()) {
            logger.trace(throwable);
        }
    }

    /**
     * 日志记录器为空时直接结束处理。
     *
     * @param logger 日志记录器
     * @param msg 消息
     */
    public static void trace(Logger logger, String msg, Throwable e) {
        if (logger == null) {
            return;
        }

        if (logger.isTraceEnabled()) {
            logger.trace(msg, e);
        }
    }

    /**
     * 日志记录器为空时直接结束处理。
     *
     * @param logger 日志记录器
     * @param msg 消息
     */
    public static void debug(Logger logger, String msg) {
        if (logger == null) {
            return;
        }

        if (logger.isDebugEnabled()) {
            logger.debug(msg);
        }
    }

    /**
     * 日志记录器为空时直接结束处理。
     *
     * @param logger 日志记录器
     */
    public static void debug(Logger logger, Throwable e) {
        if (logger == null) {
            return;
        }

        if (logger.isDebugEnabled()) {
            logger.debug(e);
        }
    }

    /**
     * 日志记录器为空时直接结束处理。
     *
     * @param logger 日志记录器
     * @param msg 消息
     */
    public static void debug(Logger logger, String msg, Throwable e) {
        if (logger == null) {
            return;
        }

        if (logger.isDebugEnabled()) {
            logger.debug(msg, e);
        }
    }

    /**
     * 日志记录器为空时直接结束处理。
     *
     * @param logger 日志记录器
     * @param msg 消息
     */
    public static void info(Logger logger, String msg) {
        if (logger == null) {
            return;
        }

        if (logger.isInfoEnabled()) {
            logger.info(msg);
        }
    }

    /**
     * 日志记录器为空时直接结束处理。
     *
     * @param logger 日志记录器
     */
    public static void info(Logger logger, Throwable e) {
        if (logger == null) {
            return;
        }

        if (logger.isInfoEnabled()) {
            logger.info(e);
        }
    }

    /**
     * 日志记录器为空时直接结束处理。
     *
     * @param logger 日志记录器
     * @param msg 消息
     */
    public static void info(Logger logger, String msg, Throwable e) {
        if (logger == null) {
            return;
        }

        if (logger.isInfoEnabled()) {
            logger.info(msg, e);
        }
    }

    /**
     * 日志记录器为空时直接结束处理。
     *
     * @param logger 日志记录器
     * @param msg 消息
     */
    public static void warn(Logger logger, String msg, Throwable e) {
        if (logger == null) {
            return;
        }

        if (logger.isWarnEnabled()) {
            logger.warn(msg, e);
        }
    }

    /**
     * 日志记录器为空时直接结束处理。
     *
     * @param logger 日志记录器
     * @param msg 消息
     */
    public static void warn(Logger logger, String msg) {
        if (logger == null) {
            return;
        }

        if (logger.isWarnEnabled()) {
            logger.warn(msg);
        }
    }

    /**
     * 日志记录器为空时直接结束处理。
     *
     * @param logger 日志记录器
     */
    public static void warn(Logger logger, Throwable e) {
        if (logger == null) {
            return;
        }

        if (logger.isWarnEnabled()) {
            logger.warn(e);
        }
    }

    /**
     * 日志记录器为空时直接结束处理。
     *
     * @param logger 日志记录器
     */
    public static void error(Logger logger, Throwable e) {
        if (logger == null) {
            return;
        }

        if (logger.isErrorEnabled()) {
            logger.error(e);
        }
    }

    /**
     * 日志记录器为空时直接结束处理。
     *
     * @param logger 日志记录器
     * @param msg 消息
     */
    public static void error(Logger logger, String msg) {
        if (logger == null) {
            return;
        }

        if (logger.isErrorEnabled()) {
            logger.error(msg);
        }
    }

    /**
     * 日志记录器为空时直接结束处理。
     *
     * @param logger 日志记录器
     * @param msg 消息
     */
    public static void error(Logger logger, String msg, Throwable e) {
        if (logger == null) {
            return;
        }

        if (logger.isErrorEnabled()) {
            logger.error(msg, e);
        }
    }
}
