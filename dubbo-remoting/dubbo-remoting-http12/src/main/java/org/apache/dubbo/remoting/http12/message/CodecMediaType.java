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
package org.apache.dubbo.remoting.http12.message;

/**
 * HTTP 消息与传输的接口。调用方可通过 {@code mediaType} 使用这一契约。
 */
public interface CodecMediaType {

    /**
     * 实现 {@code mediaType} 时返回 {@code MediaType} 类型的结果。
     */
    MediaType mediaType();

    /**
     * 检查当前状态。判定条件为 {@code mediaType.startsWith(mediaType().getName())}。
     *
     * @param mediaType 媒体类型
     * @return 条件是否成立
     */
    default boolean supports(String mediaType) {
        return mediaType.startsWith(mediaType().getName());
    }
}
