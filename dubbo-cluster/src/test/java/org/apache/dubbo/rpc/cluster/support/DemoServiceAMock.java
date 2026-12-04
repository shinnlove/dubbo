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
package org.apache.dubbo.rpc.cluster.support;

/**
 * 测试使用的 {@code DemoServiceAMock}，以 {@link org.apache.dubbo.rpc.cluster.support.DemoServiceA} 作为协作契约。
 *
 * default mock service for DemoServiceA
 */
public class DemoServiceAMock implements DemoServiceA {
    /** 保存 {@link #methodA} 返回的值。 */
    public static final String MOCK_VALUE = "mockA";

    /**
     * 读取降级模拟值。
     */
    @Override
    public String methodA() {
        return MOCK_VALUE;
    }
}
