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
package org.apache.dubbo.xds.registry;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.metadata.MetadataInfo;
import org.apache.dubbo.metadata.MetadataService;
import org.apache.dubbo.registry.client.ServiceDiscoveryRegistryDirectory;
import org.apache.dubbo.rpc.CancellationContext;
import org.apache.dubbo.rpc.Exporter;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Protocol;
import org.apache.dubbo.rpc.ProxyFactory;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.TimeoutCountDown;
import org.apache.dubbo.rpc.TriRpcStatus;
import org.apache.dubbo.rpc.cluster.Cluster;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ServiceDescriptor;
import org.apache.dubbo.xds.client.XdsResourceType;
import org.apache.dubbo.xds.registry.XdsServiceDiscoveryTest.Ads;
import org.apache.dubbo.xds.security.NativeTlsAdapter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

import com.google.protobuf.Duration;
import io.grpc.xds.shaded.io.envoyproxy.envoy.config.route.v3.Route;
import io.grpc.xds.shaded.io.envoyproxy.envoy.config.route.v3.RouteAction;
import io.grpc.xds.shaded.io.envoyproxy.envoy.config.route.v3.RouteConfiguration;
import io.grpc.xds.shaded.io.envoyproxy.envoy.config.route.v3.RouteMatch;
import io.grpc.xds.shaded.io.envoyproxy.envoy.config.route.v3.VirtualHost;
import org.junit.jupiter.api.Test;

import static org.apache.dubbo.common.constants.CommonConstants.TIMEOUT_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.TIME_COUNTDOWN_KEY;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * {@code XdsDeadline} 的测试。
 * 可从 {@code realUnaryAsyncAndStreamingCallsRespectTheSameRouteDeadline} 查看测试输入和断言。
 */
class XdsDeadlineTest {
    private static final String CLUSTER = "outbound|7070||echo.test.svc.cluster.local";

    public interface Business {
        /**
         * 测试服务的 {@code slow} 契约。调用方接收 {@code String} 类型的结果。
         *
         * @param millis 毫秒
         */
        String slow(long millis);

        /**
         * 测试服务的 {@code observedTimeout} 契约。调用方接收 {@code long} 类型的结果。
         */
        long observedTimeout();

        /**
         * 测试服务的 {@code slowAsync} 契约。调用方接收 {@code CompletableFuture<String>} 类型的结果。
         *
         * @param millis 毫秒
         * @return 表示后续完成结果的 Future
         */
        CompletableFuture<String> slowAsync(long millis);

        /**
         * 测试服务的 {@code watch} 契约。
         *
         * @param value 值
         */
        void watch(String value, StreamObserver<String> observer);

        /**
         * 测试服务的 {@code chat} 契约。调用方接收 {@code StreamObserver<String>} 类型的结果。
         */
        StreamObserver<String> chat(StreamObserver<String> observer);
    }

    /**
     * 本例涉及 {@code immediate.events.poll}，并用 {@code assertThrows} 检查异常约定。
     */
    @Test
    void realUnaryAsyncAndStreamingCallsRespectTheSameRouteDeadline() throws Exception {
        try (Fixture fixture = new Fixture()) {
            fixture.routes(limit(150));
            assertEquals("ok", fixture.remote.slow(0));
            long wire = fixture.remote.observedTimeout();
            assertTrue(wire > 0 && wire <= 150);
            long started = System.nanoTime();
            RpcException sync = assertThrows(RpcException.class, () -> fixture.remote.slow(450));
            assertEquals(TriRpcStatus.Code.DEADLINE_EXCEEDED, TriRpcStatus.getStatus(sync).code);
            assertTrue(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started) < 380);
            CompletableFuture<String> async = fixture.remote.slowAsync(450);
            ExecutionException failed = assertThrows(ExecutionException.class, () -> async.get(1, TimeUnit.SECONDS));
            assertEquals(TriRpcStatus.Code.DEADLINE_EXCEEDED, TriRpcStatus.getStatus(failed.getCause()).code);
            RecordingObserver watching = new RecordingObserver();
            fixture.remote.watch("first", watching);
            assertEquals("first", watching.events.poll(1, TimeUnit.SECONDS));
            assertTrue(fixture.implementation.streamTimeout > 0 && fixture.implementation.streamTimeout <= 150);
            Object expired = watching.events.poll(1, TimeUnit.SECONDS);
            assertInstanceOf(Throwable.class, expired);
            assertEquals(TriRpcStatus.Code.DEADLINE_EXCEEDED, TriRpcStatus.getStatus((Throwable) expired).code);
            RecordingObserver chat = new RecordingObserver();
            StreamObserver<String> requests = fixture.remote.chat(chat);
            Object noHeaders = chat.events.poll(1, TimeUnit.SECONDS);
            assertInstanceOf(Throwable.class, noHeaders);
            assertEquals(TriRpcStatus.Code.DEADLINE_EXCEEDED, TriRpcStatus.getStatus((Throwable) noHeaders).code);
            assertThrows(IllegalStateException.class, () -> requests.onNext("late"));
            RouteAction.Builder immediatelyExpired = RouteAction.newBuilder()
                    .setCluster(CLUSTER)
                    .setMaxStreamDuration(RouteAction.MaxStreamDuration.newBuilder()
                            .setMaxStreamDuration(Duration.newBuilder().setNanos(1)));
            fixture.routes(immediatelyExpired);
            RecordingObserver immediate = new RecordingObserver();
            fixture.remote.watch("never-sent", immediate);
            Object beforeDispatch = immediate.events.poll(1, TimeUnit.SECONDS);
            assertInstanceOf(Throwable.class, beforeDispatch);
            assertEquals(TriRpcStatus.Code.DEADLINE_EXCEEDED, TriRpcStatus.getStatus((Throwable) beforeDispatch).code);
        }
    }

    /**
     * 本例涉及 {@code fixture.directory.getAllInvokers}，并用 {@code assertThrows} 检查异常约定。
     */
    @Test
    void explicitBudgetsZeroOverridesAndHcmDefaultsAreAppliedOnLiveInvokers() throws Exception {
        try (Fixture fixture = new Fixture()) {
            fixture.routes(limit(1000));
            assertEquals("ok", fixture.remote.slow(0));
            RpcContext.getClientAttachment().setObjectAttachment(TIMEOUT_KEY, 80);
            assertThrows(RpcException.class, () -> fixture.remote.slow(450));
            RpcContext.getClientAttachment()
                    .setObjectAttachment(TIME_COUNTDOWN_KEY, TimeoutCountDown.newCountDown(80, TimeUnit.MILLISECONDS));
            assertThrows(RpcException.class, () -> fixture.remote.slow(450));
            fixture.ads.listenerTimeout = duration(80);
            RouteAction.Builder zero = limit(80);
            zero.getMaxStreamDurationBuilder().setGrpcTimeoutHeaderMax(Duration.getDefaultInstance());
            fixture.routes(zero);
            assertEquals("ok", fixture.remote.slow(180));
            fixture.routes(RouteAction.newBuilder().setCluster(CLUSTER));
            assertThrows(RpcException.class, () -> fixture.remote.slow(450));
            // An invalid update is NACKed; the already accepted 80 ms default remains active.
            int rejected = fixture.ads.rejected.get();
            fixture.ads.listenerTimeout = Duration.newBuilder().setSeconds(-1).build();
            fixture.ads.send(XdsResourceType.LDS.getTypeUrl());
            await(() -> fixture.ads.rejected.get() > rejected);
            assertEquals(
                    TimeUnit.MILLISECONDS.toNanos(80),
                    NativeTlsAdapter.endpoint(
                                    fixture.directory.getAllInvokers().get(0).getUrl())
                            .getSnapshot()
                            .getDefaultTimeoutNanos());
            assertThrows(RpcException.class, () -> fixture.remote.slow(450));
            assertEquals(1, fixture.directory.getAllInvokers().size());
        }
    }

    /**
     * 本用例执行 {@code fixture.implementation.cancelled.await}。
     * 同时涉及 {@code fixture.routes}。
     */
    @Test
    void cancellingAnAsyncFutureResetsTheRealProviderCallBeforeItsDeadline() throws Exception {
        try (Fixture fixture = new Fixture()) {
            fixture.routes(limit(1500));
            assertEquals("ok", fixture.remote.slow(0));
            CompletableFuture<String> future = fixture.remote.slowAsync(900);
            assertTrue(fixture.implementation.asyncStarted.await(1, TimeUnit.SECONDS));
            assertTrue(future.cancel(true));
            assertTrue(
                    fixture.implementation.cancelled.await(400, TimeUnit.MILLISECONDS),
                    "Future cancellation did not reset the provider stream");
        }
    }

    /**
     * 内部调用 {@link #duration}。
     *
     * @param millis 毫秒
     */
    private static RouteAction.Builder limit(long millis) {
        return RouteAction.newBuilder()
                .setCluster(CLUSTER)
                .setMaxStreamDuration(
                        RouteAction.MaxStreamDuration.newBuilder().setMaxStreamDuration(duration(millis)));
    }

    /**
     * 相关处理委托给 {@code Duration.newBuilder}。
     *
     * @param millis 毫秒
     */
    private static Duration duration(long millis) {
        return Duration.newBuilder()
                .setSeconds(millis / 1000)
                .setNanos((int) (millis % 1000) * 1000000)
                .build();
    }

    /**
     * 测试使用的 {@code Fixture}，以 {@code AutoCloseable} 作为协作契约。
     */
    private static final class Fixture implements AutoCloseable {
        /** 测试中创建并持有的 {@code FrameworkModel} 实例。 */
        final FrameworkModel framework = new FrameworkModel();

        /** 测试中创建并持有的 {@code FrameworkModel} 实例。 */
        final FrameworkModel providerFramework = new FrameworkModel();

        /** 测试使用的应用。 */
        final ApplicationModel application = framework.newApplication();

        /** 测试使用的提供者。 */
        final ApplicationModel provider = providerFramework.newApplication();

        final List<Exporter<?>> exporters = new ArrayList<>();

        /** 测试中创建并持有的 {@code Ads} 实例。 */
        final Ads ads = new Ads();

        /** 测试使用的协议。 */
        final Protocol protocol;

        /** 测试使用的提供者协议。 */
        final Protocol providerProtocol;

        /** 测试使用的注册中心。 */
        final XdsRegistry registry;

        /** 测试使用的调用目录。 */
        final ServiceDiscoveryRegistryDirectory<Business> directory;

        /** 测试使用的消费者。 */
        final Invoker<Business> consumer;

        /** 测试使用的远端。 */
        final Business remote;

        /** 测试中创建并持有的 {@code Implementation} 实例。 */
        final Implementation implementation = new Implementation();

        /**
         * 初始化 {@code Fixture}。通过 {@code exporters} 追加条目。
         */
        Fixture() throws Exception {
            application.getApplicationConfigManager().setApplication(new ApplicationConfig("deadline-test"));
            provider.getApplicationConfigManager().setApplication(new ApplicationConfig("provider-app"));
            protocol = application.getExtensionLoader(Protocol.class).getExtension("tri");
            providerProtocol = provider.getExtensionLoader(Protocol.class).getExtension("tri");
            ProxyFactory providerProxy =
                    provider.getExtensionLoader(ProxyFactory.class).getAdaptiveExtension();
            int port = NetUtils.getAvailablePort();
            ads.workloadPort = port;
            MetadataInfo metadata = new MetadataInfo("provider-app");
            MetadataInfo.ServiceInfo info = new MetadataInfo.ServiceInfo(
                    Business.class.getName(),
                    null,
                    null,
                    "tri",
                    port,
                    Business.class.getName(),
                    Collections.emptyMap());
            metadata.getServices().put(info.getMatchKey(), info);
            MetadataService metadataService = mock(MetadataService.class);
            when(metadataService.getMetadataInfos()).thenReturn(Collections.singletonList(metadata));
            exporters.add(XdsRoutingTest.export(
                    provider,
                    providerProtocol,
                    providerProxy,
                    MetadataService.class,
                    metadataService,
                    URL.valueOf("tri://127.0.0.1:" + port + "/" + MetadataService.class.getName()
                            + "?filter=-default&group=provider-app&version=1.0.0")));
            exporters.add(XdsRoutingTest.export(
                    provider,
                    providerProtocol,
                    providerProxy,
                    Business.class,
                    implementation,
                    URL.valueOf("tri://127.0.0.1:" + port + "/" + Business.class.getName())));
            registry = new XdsRegistry(ads.registry(application), application);
            URL reference = URL.valueOf(
                            "tri://localhost/" + Business.class.getName()
                                    + "?provided-by=echo&provider-port=7070&provider-namespace=test&protocol=tri&xds.metadata.application=provider-app&timeout=2000")
                    .setScopeModel(application.getInternalModule())
                    .addParameter("interface", Business.class.getName());
            ServiceDescriptor descriptor =
                    application.getInternalModule().getServiceRepository().registerService(Business.class);
            reference = reference.setServiceModel(
                    application.getInternalModule().registerInternalConsumer(Business.class, reference, descriptor));
            URL directoryUrl = ads.registry(application)
                    .setPath(Business.class.getName())
                    .setScopeModel(application.getInternalModule())
                    .setServiceModel(reference.getServiceModel())
                    .addParameterAndEncoded("refer", reference.toParameterString());
            directory = new ServiceDiscoveryRegistryDirectory<>(Business.class, directoryUrl);
            directory.setRegistry(registry);
            directory.setProtocol(protocol);
            directory.buildRouterChain(reference);
            directory.subscribe(reference);
            ads.endpoints("127.0.0.1");
            await(() -> directory.getAllInvokers().size() == 1);
            consumer = application
                    .getExtensionLoader(Cluster.class)
                    .getAdaptiveExtension()
                    .join(directory, true);
            remote = application
                    .getExtensionLoader(ProxyFactory.class)
                    .getAdaptiveExtension()
                    .getProxy(consumer);
        }

        /**
         * 通过 {@code ads} 发送消息。
         *
         * @param action 操作
         */
        void routes(RouteAction.Builder action) throws Exception {
            RouteConfiguration route = RouteConfiguration.newBuilder()
                    .setName("routes")
                    .addVirtualHosts(VirtualHost.newBuilder()
                            .addDomains("echo.test.svc.cluster.local:7070")
                            .addRoutes(Route.newBuilder()
                                    .setMatch(RouteMatch.newBuilder().setPrefix("/"))
                                    .setRoute(action)))
                    .build();
            ads.routeOverride = route;
            ads.send(XdsResourceType.LDS.getTypeUrl());
            await(() -> NativeTlsAdapter.endpoint(
                            directory.getAllInvokers().get(0).getUrl())
                    .getSnapshot()
                    .getRoutes()
                    .get("routes")
                    .equals(route));
        }

        /**
         * 执行期间释放 {@code consumer}。
         */
        @Override
        public void close() throws Exception {
            consumer.destroy();
            registry.destroy();
            exporters.forEach(Exporter::unexport);
            providerProtocol.destroy();
            protocol.destroy();
            providerFramework.destroy();
            framework.destroy();
            ads.close();
            RpcContext.removeClientAttachment();
        }
    }

    /**
     * 测试使用的 {@code Implementation}，以 {@link org.apache.dubbo.xds.registry.XdsDeadlineTest.Business} 作为协作契约。
     */
    private static final class Implementation implements Business {
        /** 由 {@link #watch} 更新的状态。 */
        volatile long streamTimeout;

        /** 测试中创建并持有的 {@code CountDownLatch} 实例。 */
        final CountDownLatch asyncStarted = new CountDownLatch(1);

        /** 测试中创建并持有的 {@code CountDownLatch} 实例。 */
        final CountDownLatch cancelled = new CountDownLatch(1);

        /**
         * 相关处理委托给 {@code RpcContext.getServiceContext}。
         */
        public long observedTimeout() {
            return (Long) RpcContext.getServiceContext().getInvocation().get(TIMEOUT_KEY);
        }

        /**
         * 相关处理委托给 {@code Thread.sleep}。
         *
         * @param millis 毫秒
         */
        public String slow(long millis) {
            try {
                Thread.sleep(millis);
                return "ok";
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(error);
            }
        }

        /**
         * 相关处理委托给 {@code cancellation.addListener}。
         *
         * @param millis 毫秒
         * @return 表示后续完成结果的 Future
         */
        public CompletableFuture<String> slowAsync(long millis) {
            CancellationContext cancellation = RpcContext.getCancellationContext();
            cancellation.addListener(ignored -> {
                if (cancellation.getCancellationCause() != null) {
                    cancelled.countDown();
                }
            });
            asyncStarted.countDown();
            return CompletableFuture.supplyAsync(() -> slow(millis));
        }

        /**
         * 将 {@code observedTimeout()} 保存到字段 {@code streamTimeout}。
         *
         * @param value 值
         */
        public void watch(String value, StreamObserver<String> observer) {
            streamTimeout = observedTimeout();
            observer.onNext(value);
        }

        /**
         * 构造 {@code StreamObserver} 并返回给调用方。
         */
        public StreamObserver<String> chat(StreamObserver<String> observer) {
            return new StreamObserver<String>() {
                public void onNext(String value) {
                    observer.onNext(value);
                }

                public void onError(Throwable error) {}

                public void onCompleted() {
                    observer.onCompleted();
                }
            };
        }
    }

    /**
     * 测试使用的 {@code RecordingObserver}，以 {@link org.apache.dubbo.common.stream.StreamObserver} 作为协作契约。
     */
    private static final class RecordingObserver implements StreamObserver<String> {
        /** 测试使用的事件集合。 */
        final BlockingQueue<Object> events = new LinkedBlockingQueue<>();

        /**
         * 处理下一项。具体调用 {@code events.add(value)}。
         *
         * @param value 值
         */
        public void onNext(String value) {
            events.add(value);
        }

        /**
         * 处理错误。具体调用 {@code events.add(error)}。
         *
         * @param error 错误
         */
        public void onError(Throwable error) {
            events.add(error);
        }

        /**
         * 处理完成状态。具体调用 {@code events.add("completed")}。
         */
        public void onCompleted() {
            events.add("completed");
        }
    }

    /**
     * 相关处理委托给 {@code TimeUnit.SECONDS.toNanos}。
     */
    private static void await(BooleanSupplier condition) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (!condition.getAsBoolean() && System.nanoTime() < deadline) {
            Thread.sleep(10);
        }
        assertTrue(condition.getAsBoolean(), "Timed out waiting for deadline policy");
    }
}
