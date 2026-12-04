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

import org.apache.dubbo.common.logger.Level;
import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;

import java.util.Iterator;
import java.util.List;

/**
 * 框架公共工具中的 {@code LogUtil}。可从 {@code start} 查看具体处理。
 */
public class LogUtil {

    /** 记录 LogUtil 的运行日志。 */
    private static final Logger Log = LoggerFactory.getLogger(LogUtil.class);

    /**
     * 将处理委托给下层对象。具体调用 {@code DubboAppender.doStart()}。
     */
    public static void start() {
        DubboAppender.doStart();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code DubboAppender.doStop()}。
     */
    public static void stop() {
        DubboAppender.doStop();
    }

    /**
     * {@code findLevel(Level.ERROR) == 0} 成立时返回 {@code true}。
     * 其中查找级别的步骤交给 {@link #findLevel}。
     *
     * @return 条件是否成立
     */
    public static boolean checkNoError() {
        if (findLevel(Level.ERROR) == 0) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * 查找名称。相关处理委托给 {@code logName.contains}。
     */
    public static int findName(String expectedLogName) {
        int count = 0;
        List<Log> logList = DubboAppender.logList;
        for (int i = 0; i < logList.size(); i++) {
            String logName = logList.get(i).getLogName();
            if (logName.contains(expectedLogName)) {
                count++;
            }
        }
        return count;
    }

    /**
     * 查找级别。
     *
     * @param expectedLevel 期望值级别
     */
    public static int findLevel(Level expectedLevel) {
        int count = 0;
        List<Log> logList = DubboAppender.logList;
        for (int i = 0; i < logList.size(); i++) {
            Level logLevel = logList.get(i).getLogLevel();
            if (logLevel.equals(expectedLevel)) {
                count++;
            }
        }
        return count;
    }

    /**
     * 返回路径中使用 {@code count} 作为结果。
     *
     * @param expectedLevel 期望值级别
     * @param threadName 线程名
     */
    public static int findLevelWithThreadName(Level expectedLevel, String threadName) {
        int count = 0;
        List<Log> logList = DubboAppender.logList;
        for (int i = 0; i < logList.size(); i++) {
            Log log = logList.get(i);
            if (log.getLogLevel().equals(expectedLevel) && log.getLogThread().equals(threadName)) {
                count++;
            }
        }
        return count;
    }

    /**
     * 查找线程。相关处理委托给 {@code logThread.contains}。
     *
     * @param expectedThread 期望值线程
     */
    public static int findThread(String expectedThread) {
        int count = 0;
        List<Log> logList = DubboAppender.logList;
        for (int i = 0; i < logList.size(); i++) {
            String logThread = logList.get(i).getLogThread();
            if (logThread.contains(expectedThread)) {
                count++;
            }
        }
        return count;
    }

    /**
     * 查找消息。相关处理委托给 {@code logMessage.contains}。
     *
     * @param expectedMessage 期望值消息
     */
    public static int findMessage(String expectedMessage) {
        int count = 0;
        List<Log> logList = DubboAppender.logList;
        for (int i = 0; i < logList.size(); i++) {
            String logMessage = logList.get(i).getLogMessage();
            if (logMessage.contains(expectedMessage)) {
                count++;
            }
        }
        return count;
    }

    /**
     * 查找消息。相关处理委托给 {@code logMessage.contains}。
     *
     * @param expectedLevel 期望值级别
     * @param expectedMessage 期望值消息
     */
    public static int findMessage(Level expectedLevel, String expectedMessage) {
        int count = 0;
        List<Log> logList = DubboAppender.logList;
        for (int i = 0; i < logList.size(); i++) {
            Level logLevel = logList.get(i).getLogLevel();
            if (logLevel.equals(expectedLevel)) {
                String logMessage = logList.get(i).getLogMessage();
                if (logMessage.contains(expectedMessage)) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * 相关处理委托给 {@code Log.info}。
     *
     * @param list 列表
     */
    public static <T> void printList(List<T> list) {
        Log.info("PrintList:");
        Iterator<T> it = list.iterator();
        while (it.hasNext()) {
            Log.info(it.next().toString());
        }
    }
}
