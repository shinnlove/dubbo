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
package org.apache.dubbo.tracing.tracer;

import org.apache.dubbo.common.utils.Assert;
import org.apache.dubbo.tracing.tracer.otel.OTelPropagatorProvider;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@link org.apache.dubbo.tracing.tracer.PropagatorProviderFactory} 的测试。
 * 可从 {@code testPropagatorProviderFactory} 查看测试输入和断言。
 */
class PropagatorProviderFactoryTest {

    /**
     * 核对 {@code propagatorProvider.getClass()} 的结果，预期为 {@code OTelPropagatorProvider.class}。
     */
    @Test
    void testPropagatorProviderFactory() {
        PropagatorProvider propagatorProvider = PropagatorProviderFactory.getPropagatorProvider();
        Assert.notNull(propagatorProvider, "PropagatorProvider should not be null");
        assertEquals(OTelPropagatorProvider.class, propagatorProvider.getClass());
    }
}
