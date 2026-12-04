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
package org.apache.dubbo.maven.plugin.protoc;

import java.io.File;

import org.apache.maven.plugin.logging.Log;

/**
 * Dubbo 的 Maven 构建的接口。实现者通过 {@code createProtocPlugin} 参与处理。
 */
public interface DubboProtocPluginWrapper {

    /**
     * 实现 {@code createProtocPlugin} 时以{@code dubboProtocPlugin}、{@code log}为输入，返回 {@code File} 类型的结果。
     */
    File createProtocPlugin(DubboProtocPlugin dubboProtocPlugin, Log log);
}
