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
package org.apache.dubbo.filter;

import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.RpcInvocation;

import com.alibaba.dubbo.rpc.Filter;
import com.alibaba.dubbo.rpc.Invocation;
import com.alibaba.dubbo.rpc.Invoker;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.fail;

/**
 * {@code Filter} 的测试。可从 {@code testInvokeException} 查看测试输入和断言。
 */
class FilterTest {

    /** 测试中创建并持有的 {@code Filter} 实例。 */
    Filter myFilter = new MyFilter();

    /**
     * 本用例执行 {@code myFilter.invoke}。
     */
    @Test
    void testInvokeException() {
        try {
            Invoker<FilterTest> invoker = new LegacyInvoker<FilterTest>(null);
            Invocation invocation = new LegacyInvocation("aa");
            myFilter.invoke(invoker, invocation);
            fail();
        } catch (RpcException e) {
            Assertions.assertTrue(e.getMessage().contains("arg0 illegal"));
        }
    }

    /**
     * 核对 {@code res.recreate()} 的结果，预期为 {@code "alibaba"}。
     */
    @Test
    void testDefault() throws Throwable {
        Invoker<FilterTest> invoker = new LegacyInvoker<FilterTest>(null);
        org.apache.dubbo.rpc.Invocation invocation = new RpcInvocation(
                null, "echo", "DemoService", "DemoService", new Class[] {String.class}, new Object[] {"bbb"});
        org.apache.dubbo.rpc.Result res = myFilter.invoke(invoker, invocation);
        Assertions.assertEquals("alibaba", res.recreate());
    }

    /**
     * 核对 {@code res.recreate()} 的结果，预期为 {@code "123test"}。
     */
    @Test
    void testRecreate() throws Throwable {
        Invoker<FilterTest> invoker = new LegacyInvoker<FilterTest>(null);
        org.apache.dubbo.rpc.Invocation invocation = new RpcInvocation(
                null, "echo", "DemoService", "DemoService", new Class[] {String.class}, new Object[] {"cc"});
        org.apache.dubbo.rpc.Result res = myFilter.invoke(invoker, invocation);
        Assertions.assertEquals("123test", res.recreate());
    }

    /**
     * 用例结束后调用 {@code Assertions.assertEquals}，完成测试清理。
     */
    @AfterAll
    public static void tear() {
        Assertions.assertEquals(3, MyFilter.count);
    }
}
