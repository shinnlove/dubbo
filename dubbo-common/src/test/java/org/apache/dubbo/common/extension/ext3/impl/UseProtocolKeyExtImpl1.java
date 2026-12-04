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
package org.apache.dubbo.common.extension.ext3.impl;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.ext3.UseProtocolKeyExt;

/**
 * 测试使用的 {@code UseProtocolKeyExtImpl1}，以 {@link org.apache.dubbo.common.extension.ext3.UseProtocolKeyExt} 作为协作契约。
 */
public class UseProtocolKeyExtImpl1 implements UseProtocolKeyExt {
    /**
     * 该实现固定返回 {@code "Ext3Impl1-echo"}。
     *
     * @param url 本次操作使用的 URL
     */
    public String echo(URL url, String s) {
        return "Ext3Impl1-echo";
    }

    /**
     * 该实现固定返回 {@code "Ext3Impl1-yell"}。
     *
     * @param url 本次操作使用的 URL
     */
    public String yell(URL url, String s) {
        return "Ext3Impl1-yell";
    }
}
