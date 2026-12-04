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
package org.apache.dubbo.xds.security;

import org.apache.dubbo.xds.bootstrap.Bootstrapper.BootstrapInfo;
import org.apache.dubbo.xds.client.XdsClient.ResourceWatcher;
import org.apache.dubbo.xds.client.XdsResourceType;
import org.apache.dubbo.xds.client.XdsRuntimePool;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import io.grpc.xds.shaded.io.envoyproxy.envoy.config.listener.v3.Listener;

/**
 * xDS 配置与流量管理中的 {@code XdsServerBindings}。可从 {@code acquire} 查看具体处理。
 *
 * A reserved native port is fail-closed until LDS arrives, and stays closed after its last owner leaves.
 */
public final class XdsServerBindings {
    private static final Map<Integer, Binding> PORTS = new ConcurrentHashMap<>();

    private XdsServerBindings() {}

    /**
     * {@code port < 1 || port > 65535} 成立时抛出 {@code IllegalArgumentException}。
     * 通过 {@code PORTS} 记录键值映射。
     *
     * @param bootstrap 启动
     * @param address 地址
     * @param port 端口
     */
    public static ServerLease acquire(BootstrapInfo bootstrap, String address, int port) {
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Native xDS requires an explicit provider port");
        }
        String name = bootstrap.serverListenerName(address);
        synchronized (XdsServerBindings.class) {
            Binding binding = PORTS.get(port);
            if (binding == null || binding.closed.get()) {
                binding = new Binding(bootstrap, name, port);
                PORTS.put(port, binding);
            } else if (!binding.listenerName.equals(name) || !binding.fingerprint.equals(bootstrap.getFingerprint())) {
                throw new IllegalStateException("Conflicting xDS inbound ownership for port " + port);
            }
            binding.references++;
            return new ServerLease(binding);
        }
    }

    /**
     * 结果取自 {@code PORTS.get(port)}。
     *
     * @param port 端口
     */
    static Binding binding(int port) {
        return PORTS.get(port);
    }

    /**
     * 检查当前状态。判定条件为 {@code PORTS.containsKey(port)}。
     *
     * @param port 端口
     * @return 条件是否成立
     */
    public static boolean isManaged(int port) {
        return PORTS.containsKey(port);
    }

    // Called only after the owning protocol has closed its servers. Old guarded streams retain their Binding.
    /**
     * 通过 {@code PORTS} 移除相应条目。
     *
     * @param port 端口
     */
    static synchronized void discardRetired(int port) {
        Binding binding = PORTS.get(port);
        if (binding != null && binding.closed.get()) {
            PORTS.remove(port, binding);
        }
    }

    /**
     * 保存xDS 配置与流量管理所需的{@code fingerprint}、监听器名称、端口。
     */
    static final class Binding {
        final String fingerprint;

        /** 监听器名称。 */
        final String listenerName;

        /** 端口。 */
        final int port;

        /** 运行时。 */
        final XdsRuntimePool.Lease runtime;

        /** 初始。 */
        final CompletableFuture<Void> initial = new CompletableFuture<>();

        /** 关闭标志。 */
        final AtomicBoolean closed = new AtomicBoolean();

        /** 由 {@link #close} 关闭的{@code AutoCloseable}。 */
        final AutoCloseable watch;

        volatile InboundPolicy policy;

        /** 末项错误。 */
        volatile String lastError;

        /** 引用集合。 */
        int references;

        /**
         * 构造时保存监听器名称、端口。
         *
         * @param bootstrap 启动
         * @param listenerName 监听器名称
         * @param port 端口
         */
        Binding(BootstrapInfo bootstrap, String listenerName, int port) {
            fingerprint = bootstrap.getFingerprint();
            this.listenerName = listenerName;
            this.port = port;
            runtime = XdsRuntimePool.acquire(bootstrap);
            watch = runtime.getClient().watch(XdsResourceType.LDS, listenerName, new ResourceWatcher<Listener>() {
                @Override
                public void onChanged(Listener listener) {
                    if (closed.get()) {
                        return;
                    }
                    try {
                        InboundPolicy next = InboundPolicy.parse(listener, bootstrap);
                        if (next.getPort() != port) {
                            throw new IllegalArgumentException("Inbound LDS does not match the reserved port");
                        }
                        policy = next;
                        lastError = null;
                        initial.complete(null);
                    } catch (RuntimeException error) {
                        lastError = error.getClass().getSimpleName();
                        // Resource validation ordinarily catches this before ACK; never apply a partial policy.
                    }
                }

                @Override
                public void onAbsent() {
                    policy = null;
                    lastError = "InboundListenerAbsent";
                    initial.completeExceptionally(new IllegalStateException("Inbound LDS listener is absent"));
                }

                @Override
                public void onError(Throwable error) {
                    lastError = error.getClass().getSimpleName();
                }
            });
        }

        /**
         * {@code closed.get() || current == null} 成立时抛出 {@code IllegalStateException}。
         * 相关处理委托给 {@code current.credentials}。
         */
        NativeCertificate credentials() {
            InboundPolicy current = policy;
            if (closed.get() || current == null) {
                throw new IllegalStateException("Native inbound LDS is not ready: " + lastError);
            }
            return current.credentials(runtime.getSecurity());
        }

        /**
         * 通过 {@code initial} 将等待结果以异常结束。
         */
        void close() {
            if (closed.compareAndSet(false, true)) {
                policy = null;
                initial.completeExceptionally(new IllegalStateException("Native inbound binding is closed"));
                try {
                    watch.close();
                } catch (Exception ignored) {
                    /* The pool also closes all watches with its last lease. */
                }
                runtime.close();
            }
        }
    }

    /**
     * 保存xDS 配置与流量管理所需的{@code binding}、关闭标志。
     */
    public static final class ServerLease implements AutoCloseable {
        /** 由 {@link #close} 关闭的{@code Binding}。 */
        private final Binding binding;

        /** 关闭标志。 */
        private final AtomicBoolean closed = new AtomicBoolean();

        /**
         * 构造时保存{@code binding}。
         */
        private ServerLease(Binding binding) {
            this.binding = binding;
        }

        /**
         * 读取端口。
         *
         * @return 端口
         */
        public int getPort() {
            return binding.port;
        }

        /**
         * {@code waitMillis < 1 || waitMillis > 60000} 成立时抛出 {@code IllegalArgumentException}。
         * 相关处理委托给 {@code TimeUnit.MILLISECONDS.toNanos}。
         */
        public void awaitInitial(long waitMillis) {
            if (waitMillis < 1 || waitMillis > 60000) {
                throw new IllegalArgumentException("Inbound LDS wait must be 1..60000 milliseconds");
            }
            try {
                long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(waitMillis);
                if (binding.policy == null) {
                    binding.initial.get(waitMillis, TimeUnit.MILLISECONDS);
                }
                // Wait on the exporting thread, never a transport event loop; agent files may lag the first LDS.
                while (true) {
                    try {
                        binding.credentials();
                        return;
                    } catch (IllegalStateException notReady) {
                        long remaining = deadline - System.nanoTime();
                        if (binding.closed.get() || binding.policy == null || remaining <= 0) {
                            throw notReady;
                        }
                        TimeUnit.NANOSECONDS.sleep(Math.min(remaining, TimeUnit.MILLISECONDS.toNanos(100)));
                    }
                }
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted waiting for inbound LDS", interrupted);
            } catch (Exception error) {
                throw new IllegalStateException("Unable to activate inbound LDS for port " + binding.port, error);
            }
        }

        /**
         * 执行期间关闭 {@code binding}。
         */
        @Override
        public void close() {
            if (closed.compareAndSet(false, true)) {
                synchronized (XdsServerBindings.class) {
                    if (--binding.references == 0) {
                        binding.close();
                    }
                }
            }
        }
    }
}
