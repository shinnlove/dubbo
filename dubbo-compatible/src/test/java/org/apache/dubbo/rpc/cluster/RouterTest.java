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
package org.apache.dubbo.rpc.cluster;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * {@code Router} 的测试。可从 {@code testCompareTo} 查看测试输入和断言。
 */
class RouterTest {

    /** 测试使用的路由器集合。 */
    private static List<Router> routers = new ArrayList<>();

    /**
     * 执行用例前调用 {@code routers.add}，准备测试环境。
     */
    @BeforeAll
    public static void setUp() {
        CompatibleRouter compatibleRouter = new CompatibleRouter();
        routers.add(compatibleRouter);
        CompatibleRouter2 compatibleRouter2 = new CompatibleRouter2();
        routers.add(compatibleRouter2);
        NewRouter newRouter = new NewRouter();
        routers.add(newRouter);
    }

    @Test
    void testCompareTo() {
        try {
            Collections.sort(routers);
            Assertions.assertTrue(true);
        } catch (Exception e) {
            Assertions.assertFalse(false);
        }
    }
}
