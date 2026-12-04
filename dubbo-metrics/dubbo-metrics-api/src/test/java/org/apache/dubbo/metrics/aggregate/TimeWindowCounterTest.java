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
package org.apache.dubbo.metrics.aggregate;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.metrics.aggregate.TimeWindowCounter} 的测试。
 * 可从 {@code test} 查看测试输入和断言。
 */
class TimeWindowCounterTest {

    /**
     * 验证 {@code counter.bucketLivedSeconds() <= 1} 为真。
     */
    @Test
    void test() {
        TimeWindowCounter counter = new TimeWindowCounter(10, 1);
        counter.increment();
        Assertions.assertEquals(1, counter.get());
        counter.decrement();
        Assertions.assertEquals(0, counter.get());
        counter.increment();
        counter.increment();
        Assertions.assertEquals(2, counter.get());
        Assertions.assertTrue(counter.bucketLivedSeconds() <= 1);
    }
}
