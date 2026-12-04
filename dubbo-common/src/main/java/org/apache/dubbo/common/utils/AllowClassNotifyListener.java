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

import java.util.Set;

/**
 * 框架公共工具的接口。调用方可通过 {@code notifyPrefix} 使用这一契约。
 */
public interface AllowClassNotifyListener {

    SerializeCheckStatus DEFAULT_STATUS = SerializeCheckStatus.STRICT;

    /**
     * 通知前缀。
     */
    void notifyPrefix(Set<String> allowedList, Set<String> disAllowedList);

    /**
     * 实现 {@code notifyCheckStatus} 时以状态为输入。
     *
     * @param status 状态
     */
    void notifyCheckStatus(SerializeCheckStatus status);

    /**
     * 实现 {@code notifyCheckSerializable} 时以{@code checkSerializable}为输入。
     */
    void notifyCheckSerializable(boolean checkSerializable);
}
