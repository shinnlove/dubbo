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
package org.apache.dubbo.registry.multicast;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.registry.NotifyListener;

import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.UnknownHostException;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.apache.dubbo.common.constants.RegistryConstants.EMPTY_PROTOCOL;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link org.apache.dubbo.registry.multicast.MulticastRegistry} 的测试。
 * 可从 {@code testUrlError} 查看测试输入和断言。
 */
class MulticastRegistryTest {

    /** 测试使用的服务。 */
    private String service = "org.apache.dubbo.test.injvmServie";

    /** 测试场景使用的端点及参数。 */
    private URL registryUrl = URL.valueOf("multicast://239.239.239.239/");

    /** 测试使用的服务URL。 */
    private URL serviceUrl = URL.valueOf("dubbo://" + NetUtils.getLocalHost() + "/" + service + "?methods=test1,test2");

    private URL adminUrl = URL.valueOf("dubbo://" + NetUtils.getLocalHost() + "/*");

    /** 测试场景使用的端点及参数。 */
    private URL consumerUrl = URL.valueOf("subscribe://" + NetUtils.getLocalHost() + "/" + service + "?arg1=1&arg2=2");

    /** 测试中创建并持有的 {@code MulticastRegistry} 实例。 */
    private MulticastRegistry registry = new MulticastRegistry(registryUrl);

    /**
     * 执行用例前调用 {@code registry.register}，准备测试环境。
     */
    @BeforeEach
    void setUp() {
        registry.register(serviceUrl);
    }

    /**
     * 验证该场景会抛出 {@code UnknownHostException.class} 对应的异常。
     *
     * Test method for {@link org.apache.dubbo.registry.multicast.MulticastRegistry#MulticastRegistry(URL)}.
     */
    @Test
    void testUrlError() {
        Assertions.assertThrows(UnknownHostException.class, () -> {
            try {
                URL errorUrl = URL.valueOf("multicast://mullticast.local/");
                new MulticastRegistry(errorUrl);
            } catch (IllegalStateException e) {
                throw e.getCause();
            }
        });
    }

    /**
     * 验证该场景会抛出 {@code IllegalStateException.class} 对应的异常。
     *
     * Test method for {@link org.apache.dubbo.registry.multicast.MulticastRegistry#MulticastRegistry(URL)}.
     */
    @Test
    void testAnyHost() {
        Assertions.assertThrows(IllegalStateException.class, () -> {
            URL errorUrl = URL.valueOf("multicast://0.0.0.0/");
            new MulticastRegistry(errorUrl);
        });
    }

    /**
     * 本用例执行 {@code multicastRegistry.getUrl}。
     * 同时涉及 {@code NetUtils.getAvailablePort}。
     *
     * Test method for {@link org.apache.dubbo.registry.multicast.MulticastRegistry#MulticastRegistry(URL)}.
     */
    @Test
    void testGetCustomPort() {
        int port = NetUtils.getAvailablePort(20880 + new Random().nextInt(10000));
        URL customPortUrl = URL.valueOf("multicast://239.239.239.239:" + port);
        MulticastRegistry multicastRegistry = new MulticastRegistry(customPortUrl);
        assertThat(multicastRegistry.getUrl().getPort(), is(port));
    }

    /**
     * 核对 {@code registered.size()} 的结果，预期为 {@code 1}。
     *
     * Test method for {@link org.apache.dubbo.registry.multicast.MulticastRegistry#getRegistered()}.
     */
    @Test
    void testRegister() {
        Set<URL> registered;
        // clear first
        registered = registry.getRegistered();
        for (URL url : registered) {
            registry.unregister(url);
        }

        for (int i = 0; i < 2; i++) {
            registry.register(serviceUrl);
            registered = registry.getRegistered();
            assertTrue(registered.contains(serviceUrl));
        }
        // confirm only 1 register success
        registered = registry.getRegistered();
        assertEquals(1, registered.size());
    }

    /**
     * 验证 {@code registered.contains(serviceUrl)} 为假。
     *
     * Test method for {@link org.apache.dubbo.registry.multicast.MulticastRegistry#unregister(URL)}.
     */
    @Test
    void testUnregister() {
        Set<URL> registered;

        // register first
        registry.register(serviceUrl);
        registered = registry.getRegistered();
        assertTrue(registered.contains(serviceUrl));

        // then unregister
        registered = registry.getRegistered();
        registry.unregister(serviceUrl);
        assertFalse(registered.contains(serviceUrl));
    }

    /**
     * 核对 {@code notifyUrl[0].toFullString()} 的结果，预期为 {@code serviceUrl.toFullString()}。
     *
     * Test method for
     * {@link org.apache.dubbo.registry.multicast.MulticastRegistry#subscribe(URL url, org.apache.dubbo.registry.NotifyListener)}
     * .
     */
    @Test
    void testSubscribe() {
        // verify listener
        final URL[] notifyUrl = new URL[1];
        for (int i = 0; i < 10; i++) {
            registry.register(serviceUrl);
            registry.subscribe(consumerUrl, urls -> {
                notifyUrl[0] = urls.get(0);

                Map<URL, Set<NotifyListener>> subscribed = registry.getSubscribed();
                assertEquals(consumerUrl, subscribed.keySet().iterator().next());
            });
            if (!EMPTY_PROTOCOL.equalsIgnoreCase(notifyUrl[0].getProtocol())) {
                break;
            }
        }
        assertEquals(serviceUrl.toFullString(), notifyUrl[0].toFullString());
    }

    /**
     * 本用例执行 {@code registry.subscribe}。
     *
     * Test method for {@link org.apache.dubbo.registry.multicast.MulticastRegistry#unsubscribe(URL, NotifyListener)}
     */
    @Test
    void testUnsubscribe() {
        // subscribe first
        registry.subscribe(consumerUrl, new NotifyListener() {
            @Override
            public void notify(List<URL> urls) {
                // do nothing
            }
        });

        // then unsubscribe
        registry.unsubscribe(consumerUrl, new NotifyListener() {
            @Override
            public void notify(List<URL> urls) {
                Map<URL, Set<NotifyListener>> subscribed = registry.getSubscribed();
                Set<NotifyListener> listeners = subscribed.get(consumerUrl);
                assertTrue(listeners.isEmpty());

                Map<URL, Set<URL>> received = registry.getReceived();
                assertTrue(received.get(consumerUrl).isEmpty());
            }
        });
    }

    /**
     * 验证 {@code registry.isAvailable()} 为真。
     *
     * Test method for {@link MulticastRegistry#isAvailable()}
     */
    @Test
    void testAvailability() {
        int port = NetUtils.getAvailablePort(20880 + new Random().nextInt(10000));
        MulticastRegistry registry = new MulticastRegistry(URL.valueOf("multicast://224.5.6.8:" + port));
        assertTrue(registry.isAvailable());
    }

    /**
     * 验证 {@code socket.isClosed()} 为真。
     *
     * Test method for {@link MulticastRegistry#destroy()}
     */
    @Test
    void testDestroy() {
        MulticastSocket socket = registry.getMulticastSocket();
        assertFalse(socket.isClosed());

        // then destroy, the multicast socket will be closed
        registry.destroy();
        socket = registry.getMulticastSocket();
        assertTrue(socket.isClosed());
    }

    /**
     * 本用例执行 {@code multicastRegistry.destroy}。
     * 同时涉及 {@code multicastRegistry.getMulticastSocket}。
     *
     * Test method for {@link org.apache.dubbo.registry.multicast.MulticastRegistry#MulticastRegistry(URL)}
     */
    @Test
    void testDefaultPort() {
        MulticastRegistry multicastRegistry = new MulticastRegistry(URL.valueOf("multicast://224.5.6.7"));
        try {
            MulticastSocket multicastSocket = multicastRegistry.getMulticastSocket();
            Assertions.assertEquals(1234, multicastSocket.getLocalPort());
        } finally {
            multicastRegistry.destroy();
        }
    }

    /**
     * 本用例执行 {@code multicastRegistry.destroy}。
     * 同时涉及 {@code NetUtils.getAvailablePort}。
     *
     * Test method for {@link org.apache.dubbo.registry.multicast.MulticastRegistry#MulticastRegistry(URL)}
     */
    @Test
    void testCustomedPort() {
        int port = NetUtils.getAvailablePort(20880 + new Random().nextInt(10000));
        MulticastRegistry multicastRegistry = new MulticastRegistry(URL.valueOf("multicast://224.5.6.7:" + port));
        try {
            MulticastSocket multicastSocket = multicastRegistry.getMulticastSocket();
            assertEquals(port, multicastSocket.getLocalPort());
        } finally {
            multicastRegistry.destroy();
        }
    }

    /**
     * 本用例执行 {@code t.printStackTrace}。同时涉及 {@code InetAddress.getByName}。
     */
    @Test
    void testMulticastAddress() {
        InetAddress multicastAddress = null;
        MulticastSocket multicastSocket = null;
        try {
            // ipv4 multicast address
            multicastAddress = InetAddress.getByName("224.55.66.77");
            multicastSocket = new MulticastSocket(2345);
            multicastSocket.setLoopbackMode(false);
            NetUtils.setInterface(multicastSocket, false);
            multicastSocket.joinGroup(multicastAddress);
        } catch (Exception e) {
            Assertions.fail(e);
        } finally {
            if (multicastSocket != null) {
                multicastSocket.close();
            }
        }

        // multicast ipv6 address,
        try {
            multicastAddress = InetAddress.getByName("ff01::1");

            multicastSocket = new MulticastSocket();
            multicastSocket.setLoopbackMode(false);
            NetUtils.setInterface(multicastSocket, true);
            multicastSocket.joinGroup(multicastAddress);
        } catch (Throwable t) {
            t.printStackTrace();
        } finally {
            if (multicastSocket != null) {
                multicastSocket.close();
            }
        }
    }

    /**
     * 验证 {@code elapsedMillis < 20_000} 为真。
     *
     * An unreachable provider must not block the clean thread. TEST-NET-1 (RFC 5737) is reserved and
     * unroutable, so without a bounded connect timeout this call would wait for the OS-level TCP
     * timeout (tens of seconds) before returning.
     */
    @Test
    void testIsExpiredBoundedForUnreachableProvider() {
        URL unreachable = URL.valueOf("dubbo://192.0.2.1:20880/" + service + "?timeout=300");

        long start = System.nanoTime();
        boolean expired = registry.isExpired(unreachable);
        long elapsedMillis = (System.nanoTime() - start) / 1_000_000L;

        assertTrue(expired, "an unreachable provider must be treated as expired");
        assertTrue(elapsedMillis < 20_000, "isExpired must honour the connect timeout, took " + elapsedMillis + "ms");
    }

    /**
     * 本用例执行 {@code registry.isExpired}。同时涉及 {@code serverSocket.getLocalPort}。
     */
    @Test
    void testIsExpiredReturnsFalseForReachablePort() throws Exception {
        try (java.net.ServerSocket serverSocket = new java.net.ServerSocket(0)) {
            URL reachable = URL.valueOf("dubbo://127.0.0.1:" + serverSocket.getLocalPort() + "/" + service);
            assertFalse(registry.isExpired(reachable), "a reachable provider must not be expired");
        }
    }

    /**
     * 验证 {@code registry.isExpired(consumer)} 为假。
     */
    @Test
    void testIsExpiredSkipsNonDynamicAndSpecialProtocols() {
        URL dynamic = URL.valueOf("dubbo://127.0.0.1:20880/" + service + "?dynamic=false");
        assertFalse(registry.isExpired(dynamic), "a non-dynamic provider is never expired");

        URL consumer = URL.valueOf("consumer://127.0.0.1/" + service);
        assertFalse(registry.isExpired(consumer), "consumer urls are never expired");
    }

    /**
     * 本用例执行 {@code registry.isExpired}。
     *
     * The retry sleep is the only intentional wait in the expiry probe; if the calling thread is
     * already interrupted it must still finish the probe and restore the interrupt flag rather
     * than swallowing the InterruptedException.
     */
    @Test
    void testIsExpiredRestoresInterruptDuringRetrySleep() {
        URL unreachable = URL.valueOf("dubbo://192.0.2.1:20880/" + service + "?timeout=200");
        Thread.currentThread().interrupt();
        try {
            boolean expired = registry.isExpired(unreachable);
            assertTrue(expired, "an unreachable provider must be treated as expired");
            assertTrue(
                    Thread.currentThread().isInterrupted(),
                    "the interrupt flag must be restored after the retry sleep");
        } finally {
            // clear the flag so it cannot leak into other tests
            Thread.interrupted();
        }
    }
}
