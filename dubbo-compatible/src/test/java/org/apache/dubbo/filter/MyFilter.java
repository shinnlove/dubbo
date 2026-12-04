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

import com.alibaba.dubbo.rpc.Filter;
import com.alibaba.dubbo.rpc.Invocation;
import com.alibaba.dubbo.rpc.Invoker;
import com.alibaba.dubbo.rpc.Result;
import com.alibaba.dubbo.rpc.RpcException;
import com.alibaba.dubbo.rpc.RpcResult;

/**
 * 测试使用的 {@code MyFilter}，以 {@link com.alibaba.dubbo.rpc.Filter} 作为协作契约。
 */
public class MyFilter implements Filter {

    /** 测试使用的数量。 */
    public static int count = 0;

    /**
     * {@code invocation.getArguments()[0].equals("aa")} 成立时抛出 {@code RpcException}。
     * 通过 {@code invoker} 委托执行调用。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     * @return 此次调用的 Dubbo 结果
     */
    @Override
    public Result invoke(Invoker<?> invoker, Invocation invocation) throws RpcException {
        count++;

        if (invocation.getArguments()[0].equals("aa")) {
            throw new RpcException(new IllegalArgumentException("arg0 illegal"));
        }

        if (invocation.getArguments()[0].equals("cc")) {
            return new RpcResult("123test");
        }

        Result tmp = invoker.invoke(invocation);
        return tmp;
    }
}
