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
package org.apache.dubbo.common.utils;

import org.apache.dubbo.common.URL;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.emptyArray;
import static org.hamcrest.Matchers.equalTo;

/**
 * {@link org.apache.dubbo.common.utils.JavassistParameterNameReader} 的测试。
 * 可从 {@code readFromConstructor} 查看测试输入和断言。
 */
class JavassistParameterNameReaderTest {

    /** 测试中创建并持有的 {@code ParameterNameReader} 实例。 */
    private final ParameterNameReader reader = new JavassistParameterNameReader();

    /**
     * 本用例执行 {@code reader.readParameterNames}。
     * 同时涉及 {@code clazz.getConstructors}。
     */
    @Test
    void readFromConstructor() {
        Class<?> clazz = URL.class;
        for (Constructor<?> ctor : clazz.getConstructors()) {
            String[] names = reader.readParameterNames(ctor);
            if (names.length == 7) {
                assertThat(names[0], equalTo("protocol"));
            }
        }
    }

    /**
     * 本用例执行 {@code method.getName}。同时涉及 {@code clazz.getMethods}。
     */
    @Test
    void readFromMethod() {
        Class<?> clazz = URL.class;
        for (Method method : clazz.getMethods()) {
            String[] names = reader.readParameterNames(method);
            switch (method.getName()) {
                case "getAddress":
                    assertThat(names, emptyArray());
                    break;
                case "setAddress":
                    assertThat(names[0], equalTo("address"));
                    break;
                case "buildKey":
                    assertThat(names[0], equalTo("path"));
                    break;
                default:
            }
        }
    }
}
