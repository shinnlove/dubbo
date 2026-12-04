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
package org.apache.dubbo.remoting.transport.netty;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;

import org.jboss.netty.logging.AbstractInternalLogger;
import org.jboss.netty.logging.InternalLogger;
import org.jboss.netty.logging.InternalLoggerFactory;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.INTERNAL_ERROR;

/**
 * 网络传输与通道事件中的 {@code NettyHelper}。可从 {@code setNettyLoggerFactory} 查看具体处理。
 */
final class NettyHelper {

    /**
     * 设置Netty日志记录器工厂。相关处理委托给 {@code InternalLoggerFactory.setDefaultFactory}。
     */
    public static void setNettyLoggerFactory() {
        InternalLoggerFactory factory = InternalLoggerFactory.getDefaultFactory();
        if (!(factory instanceof DubboLoggerFactory)) {
            InternalLoggerFactory.setDefaultFactory(new DubboLoggerFactory());
        }
    }

    /**
     * 网络传输与通道事件中的工厂。承接 {@code InternalLoggerFactory} 的约定。
     */
    static class DubboLoggerFactory extends InternalLoggerFactory {

        /**
         * 新建并返回 {@code DubboLogger}。
         *
         * @param name 名称
         */
        @Override
        public InternalLogger newInstance(String name) {
            return new DubboLogger(LoggerFactory.getErrorTypeAwareLogger(name));
        }
    }

    /**
     * 网络传输与通道事件中的 {@code DubboLogger}。承接 {@code AbstractInternalLogger} 的约定。
     */
    static class DubboLogger extends AbstractInternalLogger {

        /** 字符串常量，取值为 {@code "unknown error in remoting-netty module"}。 */
        public static final String LOGGER_CAUSE_STRING = "unknown error in remoting-netty module";

        /** 记录 DubboLogger 的运行日志。 */
        private ErrorTypeAwareLogger logger;

        /**
         * 构造时保存日志记录器。
         *
         * @param logger 日志记录器
         */
        DubboLogger(ErrorTypeAwareLogger logger) {
            this.logger = logger;
        }

        /**
         * 检查当前状态。判定条件为 {@code logger.isDebugEnabled()}。
         *
         * @return 条件是否成立
         */
        @Override
        public boolean isDebugEnabled() {
            return logger.isDebugEnabled();
        }

        /**
         * 判断信息启用条件是否成立。判定条件为 {@code logger.isInfoEnabled()}。
         *
         * @return 条件是否成立
         */
        @Override
        public boolean isInfoEnabled() {
            return logger.isInfoEnabled();
        }

        /**
         * 检查当前状态。判定条件为 {@code logger.isWarnEnabled()}。
         *
         * @return 条件是否成立
         */
        @Override
        public boolean isWarnEnabled() {
            return logger.isWarnEnabled();
        }

        /**
         * 判断错误启用条件是否成立。判定条件为 {@code logger.isErrorEnabled()}。
         *
         * @return 条件是否成立
         */
        @Override
        public boolean isErrorEnabled() {
            return logger.isErrorEnabled();
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code logger.debug(msg)}。
         *
         * @param msg 消息
         */
        @Override
        public void debug(String msg) {
            logger.debug(msg);
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code logger.debug(msg, cause)}。
         *
         * @param msg 消息
         * @param cause 异常原因
         */
        @Override
        public void debug(String msg, Throwable cause) {
            logger.debug(msg, cause);
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code logger.info(msg)}。
         *
         * @param msg 消息
         */
        @Override
        public void info(String msg) {
            logger.info(msg);
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code logger.info(msg, cause)}。
         *
         * @param msg 消息
         * @param cause 异常原因
         */
        @Override
        public void info(String msg, Throwable cause) {
            logger.info(msg, cause);
        }

        /**
         * 将处理委托给下层对象。
         * 具体调用 {@code logger.warn(INTERNAL_ERROR, LOGGER_CAUSE_STRING, "", msg)}。
         *
         * @param msg 消息
         */
        @Override
        public void warn(String msg) {
            logger.warn(INTERNAL_ERROR, LOGGER_CAUSE_STRING, "", msg);
        }

        /**
         * 将处理委托给下层对象。
         * 具体调用 {@code logger.warn(INTERNAL_ERROR, LOGGER_CAUSE_STRING, "", msg, cause)}。
         *
         * @param msg 消息
         * @param cause 异常原因
         */
        @Override
        public void warn(String msg, Throwable cause) {
            logger.warn(INTERNAL_ERROR, LOGGER_CAUSE_STRING, "", msg, cause);
        }

        /**
         * 将处理委托给下层对象。
         * 具体调用 {@code logger.error(INTERNAL_ERROR, LOGGER_CAUSE_STRING, "", msg)}。
         *
         * @param msg 消息
         */
        @Override
        public void error(String msg) {
            logger.error(INTERNAL_ERROR, LOGGER_CAUSE_STRING, "", msg);
        }

        /**
         * 将处理委托给下层对象。
         * 具体调用 {@code logger.error(INTERNAL_ERROR, LOGGER_CAUSE_STRING, "", msg, cause)}。
         *
         * @param msg 消息
         * @param cause 异常原因
         */
        @Override
        public void error(String msg, Throwable cause) {
            logger.error(INTERNAL_ERROR, LOGGER_CAUSE_STRING, "", msg, cause);
        }

        /**
         * 转换为字符串。结果取自 {@code logger.toString()}。
         */
        @Override
        public String toString() {
            return logger.toString();
        }
    }
}
