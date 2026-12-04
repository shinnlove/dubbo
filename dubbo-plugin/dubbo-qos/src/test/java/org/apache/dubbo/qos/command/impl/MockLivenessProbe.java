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
package org.apache.dubbo.qos.command.impl;

import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.qos.probe.LivenessProbe;

/**
 * 测试使用的 {@code MockLivenessProbe}，以 {@link org.apache.dubbo.qos.probe.LivenessProbe} 作为协作契约。
 */
@Activate
public class MockLivenessProbe implements LivenessProbe {
    /** 保存 {@link #check} 返回的值。 */
    private static boolean checkReturnValue = false;

    /**
     * 返回字段 {@code checkReturnValue}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean check() {
        return checkReturnValue;
    }

    public static void setCheckReturnValue(boolean checkReturnValue) {
        MockLivenessProbe.checkReturnValue = checkReturnValue;
    }
}
