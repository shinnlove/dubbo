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
package org.apache.dubbo.config.bootstrap.builders;

import org.apache.dubbo.config.ArgumentConfig;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.config.bootstrap.builders.ArgumentBuilder} 的测试。
 * 可从 {@code index} 查看测试输入和断言。
 */
class ArgumentBuilderTest {

    /**
     * 核对 {@code builder.build().getIndex()} 的结果，预期为 {@code 1}。
     */
    @Test
    void index() {
        ArgumentBuilder builder = ArgumentBuilder.newBuilder();
        builder.index(1);
        Assertions.assertEquals(1, builder.build().getIndex());
    }

    /**
     * 核对 {@code builder.build().getType()} 的结果，预期为 {@code "int"}。
     */
    @Test
    void type() {
        ArgumentBuilder builder = ArgumentBuilder.newBuilder();
        builder.type("int");
        Assertions.assertEquals("int", builder.build().getType());
    }

    /**
     * 验证 {@code builder.build().isCallback()} 为假。
     */
    @Test
    void callback() {
        ArgumentBuilder builder = ArgumentBuilder.newBuilder();
        builder.callback(true);
        Assertions.assertTrue(builder.build().isCallback());
        builder.callback(false);
        Assertions.assertFalse(builder.build().isCallback());
    }

    /**
     * 核对 {@code argument1.getIndex()} 的结果，预期为 {@code 1}。
     */
    @Test
    void build() {
        ArgumentBuilder builder = ArgumentBuilder.newBuilder();
        builder.index(1).type("int").callback(true);

        ArgumentConfig argument1 = builder.build();
        ArgumentConfig argument2 = builder.build();

        Assertions.assertTrue(argument1.isCallback());
        Assertions.assertEquals("int", argument1.getType());
        Assertions.assertEquals(1, argument1.getIndex());

        Assertions.assertNotSame(argument1, argument2);
    }
}
