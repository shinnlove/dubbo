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
package org.apache.dubbo.remoting.transport.netty4;

import java.io.Serializable;

/**
 * 测试使用的 {@code MockResult}，以 {@code Serializable} 作为协作契约。
 *
 * AppResponse.
 */
public class MockResult implements Serializable {
    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -3630485157441794463L;

    /** 保存 {@link #getResult} 返回的值。 */
    private final Object mResult;

    /**
     * 构造时保存{@code mResult}。
     *
     * @param result 结果
     */
    public MockResult(Object result) {
        mResult = result;
    }

    /**
     * 返回字段 {@code mResult}。
     *
     * @return 结果
     */
    public Object getResult() {
        return mResult;
    }
}
