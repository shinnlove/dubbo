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
package org.apache.dubbo.common.extension.support;

import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.common.extension.support.ActivateComparator} 的测试。
 * 可从 {@code testActivateComparator} 查看测试输入和断言。
 */
class ActivateComparatorTest {

    private ActivateComparator activateComparator;

    /**
     * 执行用例前调用 {@code ApplicationModel.defaultModel}，准备测试环境。
     */
    @BeforeEach
    public void setup() {
        activateComparator =
                new ActivateComparator(ApplicationModel.defaultModel().getExtensionDirector());
    }

    /**
     * 核对 {@code filters.get(4)} 的结果，预期为 {@code f1.getClass()}。
     */
    @Test
    void testActivateComparator() {
        Filter1 f1 = new Filter1();
        Filter2 f2 = new Filter2();
        Filter3 f3 = new Filter3();
        Filter4 f4 = new Filter4();
        OldFilter5 f5 = new OldFilter5();
        List<Class<?>> filters = new ArrayList<>();
        filters.add(f1.getClass());
        filters.add(f2.getClass());
        filters.add(f3.getClass());
        filters.add(f4.getClass());
        filters.add(f5.getClass());

        Collections.sort(filters, activateComparator);

        Assertions.assertEquals(f4.getClass(), filters.get(0));
        Assertions.assertEquals(f5.getClass(), filters.get(1));
        Assertions.assertEquals(f3.getClass(), filters.get(2));
        Assertions.assertEquals(f2.getClass(), filters.get(3));
        Assertions.assertEquals(f1.getClass(), filters.get(4));
    }
}
