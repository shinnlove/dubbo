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
package org.apache.dubbo.common.lang;

/**
 * 测试使用的 {@code DefaultShutdownHookCallback}，以 {@link org.apache.dubbo.common.lang.ShutdownHookCallback} 作为协作契约。
 *
 * Default {@link ShutdownHookCallback}
 *
 * @since 2.7.5
 */
public class DefaultShutdownHookCallback implements ShutdownHookCallback {

    /** 由 {@link #callback} 更新，{@link #isExecuted} 读取。 */
    private boolean executed = false;

    /**
     * 将 {@code true} 保存到字段 {@code executed}。
     */
    @Override
    public void callback() throws Throwable {
        executed = true;
    }

    /**
     * 返回字段 {@code executed}。
     *
     * @return 条件是否成立
     */
    public boolean isExecuted() {
        return executed;
    }
}
