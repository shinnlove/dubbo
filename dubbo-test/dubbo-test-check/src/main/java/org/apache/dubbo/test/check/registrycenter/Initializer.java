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
package org.apache.dubbo.test.check.registrycenter;

import org.apache.dubbo.test.check.exception.DubboTestException;

/**
 * 服务注册与发现的接口。实现者通过 {@code initialize} 参与处理。
 *
 * The purpose of this class is to do initialization when we build {@link RegistryCenter}.
 */
public interface Initializer {

    /**
     * 实现 {@code initialize} 时以上下文为输入。
     *
     * Initialize the global context.
     * @param context the global context to be initialized.
     * @throws DubboTestException when any exception occurred.
     */
    void initialize(Context context) throws DubboTestException;
}
