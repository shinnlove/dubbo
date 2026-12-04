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
package org.apache.dubbo.maven.plugin.protoc.command;

import org.apache.dubbo.maven.plugin.protoc.ProtocMetaData;

import java.util.List;

/**
 * Dubbo 的 Maven 构建的接口。实现者通过 {@code buildProtocCommandArgs} 参与处理。
 */
public interface ProtocCommandArgsBuilder {

    /**
     * 实现 {@code buildProtocCommandArgs} 时以{@code protocMetaData}为输入，返回 {@code List<String>} 类型的结果。
     */
    List<String> buildProtocCommandArgs(ProtocMetaData protocMetaData) throws RuntimeException;
}
