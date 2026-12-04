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
package org.apache.dubbo.rpc.cluster.support.registry;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.AppResponse;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.cluster.ClusterInvoker;
import org.apache.dubbo.rpc.cluster.Directory;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.apache.dubbo.common.constants.CommonConstants.PREFERRED_KEY;
import static org.apache.dubbo.common.constants.RegistryConstants.REGISTRY_ZONE;
import static org.apache.dubbo.common.constants.RegistryConstants.REGISTRY_ZONE_FORCE;
import static org.apache.dubbo.common.constants.RegistryConstants.ZONE_KEY;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * {@link org.apache.dubbo.rpc.cluster.support.registry.ZoneAwareClusterInvoker} 的测试。
 * 可从 {@code testPreferredStrategy} 查看测试输入和断言。
 */
class ZoneAwareClusterInvokerTest {

    /** 测试替身，用于控制 {@code Directory} 的返回行为或验证调用。 */
    private Directory directory = mock(Directory.class);

    /** 测试替身，用于控制 {@code ClusterInvoker} 的返回行为或验证调用。 */
    private ClusterInvoker firstInvoker = mock(ClusterInvoker.class);

    /** 测试替身，用于控制 {@code ClusterInvoker} 的返回行为或验证调用。 */
    private ClusterInvoker secondInvoker = mock(ClusterInvoker.class);

    /** 测试替身，用于控制 {@code ClusterInvoker} 的返回行为或验证调用。 */
    private ClusterInvoker thirdInvoker = mock(ClusterInvoker.class);

    /** 测试替身，用于控制 {@code Invocation} 的返回行为或验证调用。 */
    private Invocation invocation = mock(Invocation.class);

    /** 由 {@link #testPreferredStrategy} 更新的状态。 */
    private ZoneAwareClusterInvoker<ZoneAwareClusterInvokerTest> zoneAwareClusterInvoker;

    /** 测试场景使用的端点及参数。 */
    private URL url = URL.valueOf("test://test");

    /** 测试场景使用的端点及参数。 */
    private URL registryUrl = URL.valueOf("localhost://test");

    /** 断言中用于比较的预期返回值。 */
    String expectedValue = "expected";

    String unexpectedValue = "unexpected";

    /**
     * 核对 {@code response.getValue()} 的结果，预期为 {@code expectedValue}。
     */
    @Test
    void testPreferredStrategy() {
        given(invocation.getParameterTypes()).willReturn(new Class<?>[] {});
        given(invocation.getArguments()).willReturn(new Object[] {});
        given(invocation.getObjectAttachments()).willReturn(new HashMap<>());

        firstInvoker = newUnexpectedInvoker();
        thirdInvoker = newUnexpectedInvoker();

        secondInvoker = (ClusterInvoker) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[] {ClusterInvoker.class}, (proxy, method, args) -> {
                    if ("getUrl".equals(method.getName())) {
                        return url;
                    }
                    if ("getRegistryUrl".equals(method.getName())) {
                        return registryUrl.addParameter(PREFERRED_KEY, true);
                    }
                    if ("isAvailable".equals(method.getName())) {
                        return true;
                    }
                    if ("invoke".equals(method.getName())) {
                        return new AppResponse(expectedValue);
                    }
                    return null;
                });

        given(directory.list(invocation)).willReturn(new ArrayList() {
            {
                add(firstInvoker);
                add(secondInvoker);
                add(thirdInvoker);
            }
        });

        given(directory.getUrl()).willReturn(url);
        given(directory.getConsumerUrl()).willReturn(url);

        zoneAwareClusterInvoker = new ZoneAwareClusterInvoker<>(directory);
        AppResponse response = (AppResponse) zoneAwareClusterInvoker.invoke(invocation);
        Assertions.assertEquals(expectedValue, response.getValue());
    }

    /**
     * 核对 {@code response.getValue()} 的结果，预期为 {@code expectedValue}。
     */
    @Test
    void testRegistryZoneStrategy() {
        String zoneKey = "zone";

        given(invocation.getParameterTypes()).willReturn(new Class<?>[] {});
        given(invocation.getArguments()).willReturn(new Object[] {});
        given(invocation.getObjectAttachments()).willReturn(new HashMap<>());
        RpcContext.getClientAttachment().setAttachment(REGISTRY_ZONE, zoneKey);

        firstInvoker = newUnexpectedInvoker();
        thirdInvoker = newUnexpectedInvoker();

        secondInvoker = (ClusterInvoker) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[] {ClusterInvoker.class}, (proxy, method, args) -> {
                    if ("getUrl".equals(method.getName())) {
                        return url;
                    }
                    if ("getRegistryUrl".equals(method.getName())) {
                        return registryUrl.addParameter(ZONE_KEY, zoneKey);
                    }
                    if ("isAvailable".equals(method.getName())) {
                        return true;
                    }
                    if ("invoke".equals(method.getName())) {
                        return new AppResponse(expectedValue);
                    }
                    return null;
                });

        given(directory.list(invocation)).willReturn(new ArrayList() {
            {
                add(firstInvoker);
                add(secondInvoker);
                add(thirdInvoker);
            }
        });

        given(directory.getUrl()).willReturn(url);
        given(directory.getConsumerUrl()).willReturn(url);

        zoneAwareClusterInvoker = new ZoneAwareClusterInvoker<>(directory);
        AppResponse response = (AppResponse) zoneAwareClusterInvoker.invoke(invocation);
        Assertions.assertEquals(expectedValue, response.getValue());
    }

    /**
     * 验证该场景会抛出 {@code IllegalStateException.class} 对应的异常。
     */
    @Test
    void testRegistryZoneForceStrategy() {
        String zoneKey = "zone";

        given(invocation.getParameterTypes()).willReturn(new Class<?>[] {});
        given(invocation.getArguments()).willReturn(new Object[] {});
        given(invocation.getObjectAttachments()).willReturn(new HashMap<>());
        RpcContext.getClientAttachment().setAttachment(REGISTRY_ZONE, zoneKey);
        RpcContext.getClientAttachment().setAttachment(REGISTRY_ZONE_FORCE, "true");

        firstInvoker = newUnexpectedInvoker();
        secondInvoker = newUnexpectedInvoker();
        thirdInvoker = newUnexpectedInvoker();

        given(directory.list(invocation)).willReturn(new ArrayList() {
            {
                add(firstInvoker);
                add(secondInvoker);
                add(thirdInvoker);
            }
        });

        given(directory.getUrl()).willReturn(url);
        given(directory.getConsumerUrl()).willReturn(url);

        zoneAwareClusterInvoker = new ZoneAwareClusterInvoker<>(directory);
        Assertions.assertThrows(IllegalStateException.class, () -> zoneAwareClusterInvoker.invoke(invocation));
    }

    /**
     * 验证该场景会抛出 {@code RpcException.class} 对应的异常。
     */
    @Test
    public void testNoAvailableInvoker() {
        given(directory.getUrl()).willReturn(url);
        given(directory.getConsumerUrl()).willReturn(url);
        given(directory.list(invocation)).willReturn(new ArrayList<>(0));
        given(directory.getInterface()).willReturn(ZoneAwareClusterInvokerTest.class);

        zoneAwareClusterInvoker = new ZoneAwareClusterInvoker<>(directory);

        Assertions.assertThrows(RpcException.class, () -> zoneAwareClusterInvoker.invoke(invocation));
    }

    /**
     * 相关处理委托给 {@code Proxy.newProxyInstance}。
     */
    private ClusterInvoker newUnexpectedInvoker() {
        return (ClusterInvoker) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[] {ClusterInvoker.class}, (proxy, method, args) -> {
                    if ("getUrl".equals(method.getName())) {
                        return url;
                    }
                    if ("getRegistryUrl".equals(method.getName())) {
                        return registryUrl;
                    }
                    if ("isAvailable".equals(method.getName())) {
                        return true;
                    }
                    if ("invoke".equals(method.getName())) {
                        return new AppResponse(unexpectedValue);
                    }
                    return null;
                });
    }
}
