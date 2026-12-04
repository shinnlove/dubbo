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
package org.apache.dubbo.registry;

import org.apache.dubbo.common.logger.Logger;

import java.util.HashSet;
import java.util.Set;

/**
 * 测试使用的 {@code MockLogger}，以 {@link org.apache.dubbo.common.logger.Logger} 作为协作契约。
 */
public class MockLogger implements Logger {
    public Set<String> printedLogs = new HashSet<>();

    /**
     * 相关处理委托给 {@code printedLog.contains}。
     *
     * @param msgPrefix 消息前缀
     * @return 条件是否成立
     */
    public boolean checkLogHappened(String msgPrefix) {
        for (String printedLog : printedLogs) {
            if (printedLog.contains(msgPrefix)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param msg 消息
     */
    @Override
    public void trace(String msg) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param msg 消息
     * @param arguments 实参数组
     */
    @Override
    public void trace(String msg, Object... arguments) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void trace(Throwable e) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param msg 消息
     */
    @Override
    public void trace(String msg, Throwable e) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param msg 消息
     */
    @Override
    public void debug(String msg) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param msg 消息
     * @param arguments 实参数组
     */
    @Override
    public void debug(String msg, Object... arguments) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void debug(Throwable e) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param msg 消息
     */
    @Override
    public void debug(String msg, Throwable e) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param msg 消息
     */
    @Override
    public void info(String msg) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param msg 消息
     * @param arguments 实参数组
     */
    @Override
    public void info(String msg, Object... arguments) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void info(Throwable e) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param msg 消息
     */
    @Override
    public void info(String msg, Throwable e) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param msg 消息
     */
    @Override
    public void warn(String msg) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param msg 消息
     * @param arguments 实参数组
     */
    @Override
    public void warn(String msg, Object... arguments) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void warn(Throwable e) {}

    /**
     * 将处理委托给下层对象。具体调用 {@code printedLogs.add(msg)}。
     *
     * @param msg 消息
     */
    @Override
    public void warn(String msg, Throwable e) {
        printedLogs.add(msg);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param msg 消息
     */
    @Override
    public void error(String msg) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param msg 消息
     * @param arguments 实参数组
     */
    @Override
    public void error(String msg, Object... arguments) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void error(Throwable e) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param msg 消息
     */
    @Override
    public void error(String msg, Throwable e) {}

    /**
     * 判断跟踪启用条件是否成立。该实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isTraceEnabled() {
        return false;
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isDebugEnabled() {
        return false;
    }

    /**
     * 判断信息启用条件是否成立。该实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isInfoEnabled() {
        return false;
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isWarnEnabled() {
        return false;
    }

    /**
     * 判断错误启用条件是否成立。该实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isErrorEnabled() {
        return false;
    }
}
