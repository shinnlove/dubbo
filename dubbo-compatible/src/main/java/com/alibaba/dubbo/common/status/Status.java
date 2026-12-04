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
package com.alibaba.dubbo.common.status;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.common.status.Status}。
 */
@Deprecated
public class Status extends org.apache.dubbo.common.status.Status {

    /**
     * 将 {@code level} 传给父类构造器。
     *
     * @param level 级别
     */
    public Status(Level level) {
        super(level);
    }

    /**
     * 将 {@code level, message} 传给父类构造器。
     *
     * @param level 级别
     * @param message 消息
     */
    public Status(Level level, String message) {
        super(level, message);
    }

    /**
     * 将 {@code level, message, description} 传给父类构造器。
     *
     * @param level 级别
     * @param message 消息
     * @param description 描述
     */
    public Status(Level level, String message, String description) {
        super(level, message, description);
    }
}
