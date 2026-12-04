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
package org.apache.dubbo.rpc.filter;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.LogUtil;
import org.apache.dubbo.rpc.Filter;
import org.apache.dubbo.rpc.support.DemoService;
import org.apache.dubbo.rpc.support.MockInvocation;
import org.apache.dubbo.rpc.support.MyInvoker;

import org.junit.jupiter.api.Test;

import static org.apache.dubbo.rpc.Constants.DEPRECATED_KEY;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@link org.apache.dubbo.rpc.filter.DeprecatedFilter} 的测试。
 * 可从 {@code testDeprecatedFilter} 查看测试输入和断言。
 *
 * DeprecatedFilterTest.java
 */
class DeprecatedFilterTest {

    /** 测试中创建并持有的 {@code Filter} 实例。 */
    Filter deprecatedFilter = new DeprecatedFilter();

    /**
     * 本用例执行 {@code LogUtil.start}。
     */
    @Test
    void testDeprecatedFilter() {
        URL url = URL.valueOf("test://test:11/test?group=dubbo&version=1.1&echo." + DEPRECATED_KEY + "=true");
        LogUtil.start();
        deprecatedFilter.invoke(new MyInvoker<DemoService>(url), new MockInvocation());
        assertEquals(
                1,
                LogUtil.findMessage(
                        "The service method org.apache.dubbo.rpc.support.DemoService.echo(String) is DEPRECATED"));
        LogUtil.stop();
    }
}
