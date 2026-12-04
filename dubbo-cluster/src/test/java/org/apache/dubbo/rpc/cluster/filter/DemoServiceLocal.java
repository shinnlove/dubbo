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
package org.apache.dubbo.rpc.cluster.filter;

/**
 * 测试使用的 {@code DemoServiceLocal}，以 {@link org.apache.dubbo.rpc.cluster.filter.DemoService} 作为协作契约。
 */
class DemoServiceLocal implements DemoService {

    /**
     * 使用{@code demoService} 创建 {@code DemoServiceLocal}。
     */
    public DemoServiceLocal(DemoService demoService) {}

    /**
     * 返回路径中使用 {@code name} 作为结果。
     *
     * @param name 名称
     */
    public String sayHello(String name) {
        return name;
    }

    /**
     * 返回路径中使用 {@code a + b} 作为结果。
     */
    public int plus(int a, int b) {
        return a + b;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    public void ondisconnect() {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    public void onconnect() {}
}
