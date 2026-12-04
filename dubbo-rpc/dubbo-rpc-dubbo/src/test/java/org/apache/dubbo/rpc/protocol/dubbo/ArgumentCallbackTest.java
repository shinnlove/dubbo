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
package org.apache.dubbo.rpc.protocol.dubbo;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.ClassUtils;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.rpc.Exporter;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.ConsumerModel;
import org.apache.dubbo.rpc.model.ModuleServiceRepository;
import org.apache.dubbo.rpc.protocol.dubbo.support.ProtocolUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.apache.dubbo.common.constants.CommonConstants.CALLBACK_INSTANCES_LIMIT_KEY;

/**
 * {@code ArgumentCallback} 的测试。
 * 可从 {@code TestCallbackNormalWithBindPort} 查看测试输入和断言。
 */
class ArgumentCallbackTest {

    /** 记录 ArgumentCallbackTest 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(ArgumentCallbackTest.class);

    /** 测试使用的导出句柄。 */
    protected Exporter<IDemoService> exporter = null;

    protected Exporter<IHelloService> hello_exporter = null;

    /** 测试使用的服务引用。 */
    protected Invoker<IDemoService> reference = null;

    /** 由 {@link #exportService} 更新的状态。 */
    protected URL serviceURL = null;

    /** 由 {@link #TestCallbackNormalWithBindPort} 更新的状态。 */
    protected URL consumerUrl = null;
    // ============================A gorgeous line of segmentation================================================
    /** 由 {@link #destroyService} 更新的状态。 */
    IDemoService demoProxy = null;

    /**
     * 用例结束后调用 {@code destroyService}，完成测试清理。
     */
    @AfterEach
    public void tearDown() {
        destroyService();
        ProtocolUtils.closeAll();
    }

    /**
     * 导出服务。相关处理委托给 {@code serviceURL.addParameter}。
     */
    public void exportService() {
        // export one service first, to test connection sharing
        serviceURL = serviceURL.addParameter("connections", 1);
        URL hellourl = serviceURL.setPath(IHelloService.class.getName());
        ModuleServiceRepository serviceRepository =
                ApplicationModel.defaultModel().getDefaultModule().getServiceRepository();
        serviceRepository.registerService(IDemoService.class);
        serviceRepository.registerService(IHelloService.class);
        hello_exporter = ProtocolUtils.export(new HelloServiceImpl(), IHelloService.class, hellourl);
        exporter = ProtocolUtils.export(new DemoServiceImpl(), IDemoService.class, serviceURL);
    }

    /**
     * 引用服务。相关处理委托给 {@code ApplicationModel.defaultModel}。
     */
    void referService() {
        ApplicationModel.defaultModel()
                .getDefaultModule()
                .getServiceRepository()
                .registerService(IDemoService.class);
        demoProxy = (IDemoService) ProtocolUtils.refer(IDemoService.class, consumerUrl);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @BeforeEach
    public void setUp() {}

    /**
     * 相关处理委托给 {@code NetUtils.getAvailablePort}。
     *
     * @param timeout 超时时间
     */
    public void initOrResetUrl(int callbacks, int timeout) {
        int port = NetUtils.getAvailablePort();
        consumerUrl = serviceURL = URL.valueOf(
                        "dubbo://127.0.0.1:" + port + "/" + IDemoService.class.getName() + "?group=test"
                                + "&xxx.0.callback=true"
                                + "&xxx2.0.callback=true"
                                + "&unxxx2.0.callback=false"
                                + "&timeout=" + timeout
                                + "&retries=0"
                                + "&" + CALLBACK_INSTANCES_LIMIT_KEY + "=" + callbacks)
                .setScopeModel(ApplicationModel.defaultModel().getDefaultModule())
                .setServiceModel(new ConsumerModel(
                        IDemoService.class.getName(),
                        null,
                        null,
                        ApplicationModel.defaultModel().getDefaultModule(),
                        null,
                        null,
                        ClassUtils.getClassLoader(IDemoService.class)));

        //      uncomment is unblock invoking
        //        serviceURL = serviceURL.addParameter("yyy."+Constants.ASYNC_KEY,String.valueOf(true));
        //        consumerUrl = consumerUrl.addParameter("yyy."+Constants.ASYNC_KEY,String.valueOf(true));
    }

    /**
     * 其中销毁服务的步骤交给 {@link #destroyService}。
     */
    public void initOrResetService() {
        destroyService();
        exportService();
        referService();
    }

    /**
     * 销毁服务。执行期间释放 {@code reference}。
     */
    public void destroyService() {
        ApplicationModel.defaultModel().getApplicationServiceRepository().destroy();
        demoProxy = null;
        try {
            if (exporter != null) exporter.unexport();
            if (hello_exporter != null) hello_exporter.unexport();
            if (reference != null) reference.destroy();
        } catch (Exception e) {
        }
    }

    /**
     * 本用例执行 {@code demoProxy.xxx}。同时涉及 {@code serviceURL.addParameter}。
     */
    @Test
    void TestCallbackNormalWithBindPort() throws Exception {
        initOrResetUrl(1, 10000000);
        consumerUrl = serviceURL.addParameter(Constants.BIND_PORT_KEY, "7653");
        initOrResetService();

        final AtomicInteger count = new AtomicInteger(0);

        demoProxy.xxx(
                new IDemoCallback() {
                    public String yyy(String msg) {
                        logger.info("Received callback: {}", msg);
                        count.incrementAndGet();
                        return "ok";
                    }
                },
                "other custom args",
                10,
                100);
        assertCallbackCount(10, 100, count);
        destroyService();
    }

    /**
     * 本用例执行 {@code demoProxy.xxx}。
     */
    @Test
    void TestCallbackNormal() throws Exception {

        initOrResetUrl(1, 10000000);
        initOrResetService();
        final AtomicInteger count = new AtomicInteger(0);

        demoProxy.xxx(
                new IDemoCallback() {
                    public String yyy(String msg) {
                        logger.info("Received callback: {}", msg);
                        count.incrementAndGet();
                        return "ok";
                    }
                },
                "other custom args",
                10,
                100);
        //        Thread.sleep(10000000);
        assertCallbackCount(10, 100, count);
        destroyService();
    }

    /**
     * 本用例执行 {@code demoProxy.unxxx2}。同时涉及 {@code demoProxy.xxx2}。
     */
    @Test
    void TestCallbackMultiInstans() throws Exception {
        initOrResetUrl(2, 3000);
        initOrResetService();
        IDemoCallback callback = new IDemoCallback() {
            public String yyy(String msg) {
                logger.info("callback1: {}", msg);
                return "callback1 onChanged ," + msg;
            }
        };

        IDemoCallback callback2 = new IDemoCallback() {
            public String yyy(String msg) {
                logger.info("callback2: {}", msg);
                return "callback2 onChanged ," + msg;
            }
        };
        {
            demoProxy.xxx2(callback);
            Assertions.assertEquals(1, demoProxy.getCallbackCount());
            Thread.sleep(500);
            demoProxy.unxxx2(callback);
            Assertions.assertEquals(0, demoProxy.getCallbackCount());

            demoProxy.xxx2(callback2);
            Assertions.assertEquals(1, demoProxy.getCallbackCount());
            Thread.sleep(500);
            demoProxy.unxxx2(callback2);
            Assertions.assertEquals(0, demoProxy.getCallbackCount());

            demoProxy.xxx2(callback);
            Thread.sleep(500);
            Assertions.assertEquals(1, demoProxy.getCallbackCount());
            demoProxy.unxxx2(callback);
            Assertions.assertEquals(0, demoProxy.getCallbackCount());
        }
        {
            demoProxy.xxx2(callback);
            Assertions.assertEquals(1, demoProxy.getCallbackCount());

            demoProxy.xxx2(callback);
            Assertions.assertEquals(1, demoProxy.getCallbackCount());

            demoProxy.xxx2(callback2);
            Assertions.assertEquals(2, demoProxy.getCallbackCount());
        }
        destroyService();
    }

    /**
     * 验证该场景会抛出 {@code RpcException.class} 对应的异常。
     */
    @Test
    void TestCallbackConsumerLimit() {
        Assertions.assertThrows(RpcException.class, () -> {
            initOrResetUrl(1, 1000);
            // URL cannot be transferred automatically from the server side to the client side by using API, instead,
            // it needs manually specified.
            initOrResetService();
            final AtomicInteger count = new AtomicInteger(0);
            demoProxy.xxx(
                    new IDemoCallback() {
                        public String yyy(String msg) {
                            logger.info("Received callback: {}", msg);
                            count.incrementAndGet();
                            return "ok";
                        }
                    },
                    "other custom args",
                    10,
                    100);

            demoProxy.xxx(
                    new IDemoCallback() {
                        public String yyy(String msg) {
                            logger.info("Received callback: {}", msg);
                            count.incrementAndGet();
                            return "ok";
                        }
                    },
                    "other custom args",
                    10,
                    100);
            destroyService();
        });
    }

    /**
     * 验证该场景会抛出 {@code RpcException.class} 对应的异常。
     */
    @Test
    void TestCallbackProviderLimit() {
        Assertions.assertThrows(RpcException.class, () -> {
            initOrResetUrl(1, 1000);
            // URL cannot be transferred automatically from the server side to the client side by using API, instead,
            // it needs manually specified.
            serviceURL = serviceURL.addParameter(CALLBACK_INSTANCES_LIMIT_KEY, 1 + "");
            initOrResetService();
            final AtomicInteger count = new AtomicInteger(0);
            demoProxy.xxx(
                    new IDemoCallback() {
                        public String yyy(String msg) {
                            logger.info("Received callback: {}", msg);
                            count.incrementAndGet();
                            return "ok";
                        }
                    },
                    "other custom args",
                    10,
                    100);

            demoProxy.xxx(
                    new IDemoCallback() {
                        public String yyy(String msg) {
                            logger.info("Received callback: {}", msg);
                            count.incrementAndGet();
                            return "ok";
                        }
                    },
                    "other custom args",
                    10,
                    100);
            destroyService();
        });
    }

    /**
     * 相关处理委托给 {@code Thread.sleep}。
     *
     * @param count 数量
     */
    private void assertCallbackCount(int runs, int sleep, AtomicInteger count) throws InterruptedException {
        int last = count.get();
        for (int i = 0; i < runs; i++) {
            if (last > runs) break;
            Thread.sleep(sleep * 2);
            logger.info("{} {}", count.get(), last);
            Assertions.assertTrue(count.get() > last);
            last = count.get();
        }
        // has one sync callback
        Assertions.assertEquals(runs + 1, count.get());
    }

    /**
     * 本用例执行 {@code ArgumentCallbackTest.class.wait}。
     */
    @Disabled("need start with separate process")
    @Test
    void startProvider() throws Exception {
        exportService();
        synchronized (ArgumentCallbackTest.class) {
            ArgumentCallbackTest.class.wait();
        }
    }

    interface IDemoCallback {
        /**
         * 测试服务的 {@code yyy} 契约。调用方接收 {@code String} 类型的结果。
         *
         * @param msg 消息
         */
        String yyy(String msg);
    }

    /**
     * 供经典 Dubbo 协议调用测试使用的 {@code IHelloService}。可从 {@code sayHello} 访问这个对象。
     */
    interface IHelloService {
        /**
         * 测试服务的 {@code sayHello} 契约。调用方接收 {@code String} 类型的结果。
         */
        String sayHello();
    }

    /**
     * 供经典 Dubbo 协议调用测试使用的 {@code IDemoService}。可从 {@code get} 访问这个对象。
     */
    interface IDemoService {
        /**
         * 测试服务的 {@code get} 契约。调用方接收 {@code String} 类型的结果。
         */
        String get();

        /**
         * 测试服务的 {@code getCallbackCount} 契约。调用方接收 {@code int} 类型的结果。
         *
         * @return 回调数量
         */
        int getCallbackCount();

        /**
         * 测试服务的 {@code xxx} 契约。
         *
         * @param callback 回调
         */
        void xxx(IDemoCallback callback, String arg1, int runs, int sleep);

        /**
         * 测试服务的 {@code xxx2} 契约。
         *
         * @param callback 回调
         */
        void xxx2(IDemoCallback callback);

        /**
         * 测试服务的 {@code unxxx2} 契约。
         *
         * @param callback 回调
         */
        void unxxx2(IDemoCallback callback);
    }

    /**
     * 测试使用的 {@code HelloServiceImpl}，以 {@link org.apache.dubbo.rpc.protocol.dubbo.ArgumentCallbackTest.IHelloService} 作为协作契约。
     */
    class HelloServiceImpl implements IHelloService {
        /**
         * 该实现固定返回 {@code "hello"}。
         */
        public String sayHello() {
            return "hello";
        }
    }

    /**
     * 测试使用的 {@code DemoServiceImpl}，以 {@link org.apache.dubbo.rpc.protocol.dubbo.ArgumentCallbackTest.IDemoService} 作为协作契约。
     */
    class DemoServiceImpl implements IDemoService {
        private List<IDemoCallback> callbacks = new ArrayList<IDemoCallback>();
        private volatile Thread t = null;

        /** 测试中创建并持有的 {@code Lock} 实例。 */
        private volatile Lock lock = new ReentrantLock();

        /**
         * 该实现固定返回 {@code "ok"}。
         */
        public String get() {
            return "ok";
        }

        /**
         * 相关处理委托给 {@code t.setDaemon}。
         *
         * @param callback 回调
         */
        public void xxx(final IDemoCallback callback, String arg1, final int runs, final int sleep) {
            callback.yyy("Sync callback msg .This is callback data. arg1:" + arg1);
            Thread t = new Thread(new Runnable() {
                public void run() {
                    for (int i = 0; i < runs; i++) {
                        String ret = callback.yyy("server invoke callback : arg:" + System.currentTimeMillis());
                        logger.info("callback result is :{}", ret);
                        try {
                            Thread.sleep(sleep);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                }
            });
            t.setDaemon(true);
            t.start();
            logger.info("xxx invoke complete");
        }

        /**
         * 读取回调数量。结果取自 {@code callbacks.size()}。
         *
         * @return 回调数量
         */
        public int getCallbackCount() {
            return callbacks.size();
        }

        /**
         * 其中启动线程的步骤交给 {@link #startThread}。
         *
         * @param callback 回调
         */
        public void xxx2(IDemoCallback callback) {
            if (!callbacks.contains(callback)) {
                callbacks.add(callback);
            }
            startThread();
        }

        /**
         * 启动线程。相关处理委托给 {@code t.setDaemon}。
         */
        private void startThread() {
            if (t == null || callbacks.size() == 0) {
                try {
                    lock.lock();
                    t = new Thread(new Runnable() {
                        public void run() {
                            while (callbacks.size() > 0) {
                                try {
                                    List<IDemoCallback> callbacksCopy = new ArrayList<IDemoCallback>(callbacks);
                                    for (IDemoCallback callback : callbacksCopy) {
                                        try {
                                            callback.yyy("this is callback msg,current time is :"
                                                    + System.currentTimeMillis());
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                            callbacks.remove(callback);
                                        }
                                    }
                                    Thread.sleep(100);
                                } catch (InterruptedException e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                    });
                    t.setDaemon(true);
                    t.start();
                } finally {
                    lock.unlock();
                }
            }
        }

        /**
         * {@code !callbacks.contains(callback)} 成立时抛出 {@code IllegalStateException}。
         * 通过 {@code callbacks} 移除相应条目。
         *
         * @param callback 回调
         */
        public void unxxx2(IDemoCallback callback) {
            if (!callbacks.contains(callback)) {
                throw new IllegalStateException("callback instance not found");
            }
            callbacks.remove(callback);
        }
    }
}
