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
package org.apache.dubbo.mcp.tool;

import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * {@link org.apache.dubbo.mcp.tool.DubboMcpGenericCaller} 的测试。
 * 可从 {@code testConstructor_WithValidApplicationModel} 查看测试输入和断言。
 */
class DubboMcpGenericCallerTest {

    /** 测试替身，用于控制 {@code ApplicationModel} 的返回行为或验证调用。 */
    @Mock
    private ApplicationModel applicationModel;

    /** 测试替身，用于控制 {@code ApplicationConfig} 的返回行为或验证调用。 */
    @Mock
    private ApplicationConfig applicationConfig;

    /** 由 {@link #testExecute_WithValidParameters} 更新的状态。 */
    private DubboMcpGenericCaller genericCaller;

    /**
     * 执行用例前调用 {@code MockitoAnnotations.openMocks}，准备测试环境。
     */
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 本例涉及 {@code applicationModel.getCurrentConfig}，并用 {@code assertDoesNotThrow} 检查异常约定。
     */
    @Test
    void testConstructor_WithValidApplicationModel() {
        when(applicationModel.getCurrentConfig()).thenReturn(applicationConfig);

        assertDoesNotThrow(() -> {
            genericCaller = new DubboMcpGenericCaller(applicationModel);
        });
    }

    /**
     * 验证该场景会抛出 {@code IllegalArgumentException.class} 对应的异常。
     */
    @Test
    void testConstructor_WithNullApplicationModel() {
        assertThrows(IllegalArgumentException.class, () -> {
            new DubboMcpGenericCaller(null);
        });
    }

    /**
     * 验证该场景会抛出 {@code IllegalStateException.class} 对应的异常。
     */
    @Test
    void testConstructor_WithNullApplicationConfig() {
        when(applicationModel.getCurrentConfig()).thenReturn(null);
        when(applicationModel.getApplicationName()).thenReturn("TestApp");

        assertThrows(IllegalStateException.class, () -> {
            new DubboMcpGenericCaller(applicationModel);
        });
    }

    /**
     * 验证该场景会抛出 {@code IllegalStateException.class} 对应的异常。
     */
    @Test
    void testConstructor_WithNullApplicationName() {
        when(applicationModel.getCurrentConfig()).thenReturn(null);
        when(applicationModel.getApplicationName()).thenReturn(null);

        assertThrows(IllegalStateException.class, () -> {
            new DubboMcpGenericCaller(applicationModel);
        });
    }

    /**
     * 验证该场景会抛出 {@code RuntimeException.class} 对应的异常。
     */
    @Test
    void testExecute_WithValidParameters() {
        when(applicationModel.getCurrentConfig()).thenReturn(applicationConfig);
        genericCaller = new DubboMcpGenericCaller(applicationModel);

        String interfaceName = "TestInterface";
        String methodName = "testMethod";
        List<String> orderedJavaParameterNames = createParameterNames();
        Class<?>[] parameterJavaTypes = createParameterTypes();
        Map<String, Object> mcpProvidedParameters = createMcpParameters();
        String group = "testGroup";
        String version = "1.0.0";

        assertThrows(RuntimeException.class, () -> {
            genericCaller.execute(
                    interfaceName,
                    methodName,
                    orderedJavaParameterNames,
                    parameterJavaTypes,
                    mcpProvidedParameters,
                    group,
                    version);
        });
    }

    /**
     * 验证该场景会抛出 {@code RuntimeException.class} 对应的异常。
     */
    @Test
    void testExecute_WithNullGroup() {
        when(applicationModel.getCurrentConfig()).thenReturn(applicationConfig);
        genericCaller = new DubboMcpGenericCaller(applicationModel);

        String interfaceName = "TestInterface";
        String methodName = "testMethod";
        List<String> orderedJavaParameterNames = createParameterNames();
        Class<?>[] parameterJavaTypes = createParameterTypes();
        Map<String, Object> mcpProvidedParameters = createMcpParameters();
        String version = "1.0.0";

        assertThrows(RuntimeException.class, () -> {
            genericCaller.execute(
                    interfaceName,
                    methodName,
                    orderedJavaParameterNames,
                    parameterJavaTypes,
                    mcpProvidedParameters,
                    null,
                    version);
        });
    }

    /**
     * 验证该场景会抛出 {@code RuntimeException.class} 对应的异常。
     */
    @Test
    void testExecute_WithNullVersion() {
        when(applicationModel.getCurrentConfig()).thenReturn(applicationConfig);
        genericCaller = new DubboMcpGenericCaller(applicationModel);

        String interfaceName = "TestInterface";
        String methodName = "testMethod";
        List<String> orderedJavaParameterNames = createParameterNames();
        Class<?>[] parameterJavaTypes = createParameterTypes();
        Map<String, Object> mcpProvidedParameters = createMcpParameters();
        String group = "testGroup";

        assertThrows(RuntimeException.class, () -> {
            genericCaller.execute(
                    interfaceName,
                    methodName,
                    orderedJavaParameterNames,
                    parameterJavaTypes,
                    mcpProvidedParameters,
                    group,
                    null);
        });
    }

    /**
     * 验证该场景会抛出 {@code RuntimeException.class} 对应的异常。
     */
    @Test
    void testExecute_WithMissingParameters() {
        when(applicationModel.getCurrentConfig()).thenReturn(applicationConfig);
        genericCaller = new DubboMcpGenericCaller(applicationModel);

        String interfaceName = "TestInterface";
        String methodName = "testMethod";
        List<String> orderedJavaParameterNames = createParameterNames();
        Class<?>[] parameterJavaTypes = createParameterTypes();
        Map<String, Object> mcpProvidedParameters = new HashMap<>();
        String group = "testGroup";
        String version = "1.0.0";

        assertThrows(RuntimeException.class, () -> {
            genericCaller.execute(
                    interfaceName,
                    methodName,
                    orderedJavaParameterNames,
                    parameterJavaTypes,
                    mcpProvidedParameters,
                    group,
                    version);
        });
    }

    /**
     * 验证该场景会抛出 {@code RuntimeException.class} 对应的异常。
     */
    @Test
    void testExecute_WithEmptyStrings() {
        when(applicationModel.getCurrentConfig()).thenReturn(applicationConfig);
        genericCaller = new DubboMcpGenericCaller(applicationModel);

        String interfaceName = "TestInterface";
        String methodName = "testMethod";
        List<String> orderedJavaParameterNames = createParameterNames();
        Class<?>[] parameterJavaTypes = createParameterTypes();
        Map<String, Object> mcpProvidedParameters = createMcpParameters();

        assertThrows(RuntimeException.class, () -> {
            genericCaller.execute(
                    interfaceName,
                    methodName,
                    orderedJavaParameterNames,
                    parameterJavaTypes,
                    mcpProvidedParameters,
                    "",
                    "");
        });
    }

    /**
     * 创建参数名称集合。通过 {@code names} 追加条目。
     */
    private List<String> createParameterNames() {
        List<String> names = new ArrayList<>();
        names.add("param1");
        names.add("param2");
        return names;
    }

    /**
     * 创建方法的形参类型数组。
     *
     * @return 对应的 Java 类型
     */
    private Class<?>[] createParameterTypes() {
        return new Class<?>[] {String.class, Integer.class};
    }

    /**
     * 通过 {@code parameters} 记录键值映射。
     */
    private Map<String, Object> createMcpParameters() {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("param1", "value1");
        parameters.put("param2", 42);
        return parameters;
    }
}
