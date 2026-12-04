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
package org.apache.dubbo.metadata.tools;

import java.util.EventListener;

import com.alibaba.dubbo.config.annotation.Service;

/**
 * 测试使用的 {@code GenericTestService}，以 {@link org.apache.dubbo.metadata.tools.DefaultTestService} 作为协作契约。
 *
 * {@link TestService} Implementation
 *
 * @since 2.7.6
 */
@Service(version = "2.0.0", group = "generic")
public class GenericTestService extends DefaultTestService implements TestService, EventListener {
    /**
     * 返回路径中使用 {@code "[ECHO] " + message} 作为结果。
     *
     * @param message 消息
     */
    @Override
    public String echo(String message) {
        return "[ECHO] " + message;
    }
}
