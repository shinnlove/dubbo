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

import java.io.Serializable;

/**
 * 框架公共工具中的 {@code Log}。承接 {@code Serializable} 的约定。
 */
public class Log implements Serializable {
    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -534113138054377073L;

    /** 由 {@link #setLogName} 更新，{@link #getLogName} 读取。 */
    private String logName;

    /** 由 {@link #setLogLevel} 更新，{@link #getLogLevel} 读取。 */
    private Level logLevel;

    /** 由 {@link #setLogMessage} 更新，{@link #getLogMessage} 读取。 */
    private String logMessage;

    /** 由 {@link #setLogThread} 更新，{@link #getLogThread} 读取。 */
    private String logThread;

    /**
     * 返回字段 {@code logName}。
     */
    public String getLogName() {
        return logName;
    }

    /**
     * 将 {@code logName} 保存到字段 {@code logName}。
     */
    public void setLogName(String logName) {
        this.logName = logName;
    }

    /**
     * 返回字段 {@code logLevel}。
     */
    public Level getLogLevel() {
        return logLevel;
    }

    /**
     * 将 {@code logLevel} 保存到字段 {@code logLevel}。
     */
    public void setLogLevel(Level logLevel) {
        this.logLevel = logLevel;
    }

    /**
     * 返回字段 {@code logMessage}。
     */
    public String getLogMessage() {
        return logMessage;
    }

    /**
     * 将 {@code logMessage} 保存到字段 {@code logMessage}。
     */
    public void setLogMessage(String logMessage) {
        this.logMessage = logMessage;
    }

    /**
     * 返回字段 {@code logThread}。
     */
    public String getLogThread() {
        return logThread;
    }

    /**
     * 将 {@code logThread} 保存到字段 {@code logThread}。
     */
    public void setLogThread(String logThread) {
        this.logThread = logThread;
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((logLevel == null) ? 0 : logLevel.hashCode());
        result = prime * result + ((logMessage == null) ? 0 : logMessage.hashCode());
        result = prime * result + ((logName == null) ? 0 : logName.hashCode());
        result = prime * result + ((logThread == null) ? 0 : logThread.hashCode());
        return result;
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == obj} 成立时返回 {@code true}。
     *
     * @param obj 对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        Log other = (Log) obj;
        if (logLevel == null) {
            if (other.logLevel != null) {
                return false;
            }
        } else if (!logLevel.equals(other.logLevel)) {
            return false;
        }
        if (logMessage == null) {
            if (other.logMessage != null) {
                return false;
            }
        } else if (!logMessage.equals(other.logMessage)) {
            return false;
        }
        if (logName == null) {
            if (other.logName != null) {
                return false;
            }
        } else if (!logName.equals(other.logName)) {
            return false;
        }
        if (logThread == null) {
            if (other.logThread != null) {
                return false;
            }
        } else if (!logThread.equals(other.logThread)) {
            return false;
        }
        return true;
    }
}
