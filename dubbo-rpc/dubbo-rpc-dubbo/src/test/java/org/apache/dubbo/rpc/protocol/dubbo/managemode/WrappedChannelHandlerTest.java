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
package org.apache.dubbo.rpc.protocol.dubbo.managemode;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.common.threadpool.ThreadlessExecutor;
import org.apache.dubbo.common.threadpool.manager.ExecutorRepository;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.exchange.Request;
import org.apache.dubbo.remoting.exchange.Response;
import org.apache.dubbo.remoting.exchange.support.DefaultFuture;
import org.apache.dubbo.remoting.transport.dispatcher.WrappedChannelHandler;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.lang.reflect.Field;
import java.util.concurrent.ExecutorService;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.fail;

/**
 * {@link org.apache.dubbo.remoting.transport.dispatcher.WrappedChannelHandler} 的测试。
 * 可从 {@code test_Execute_Error} 查看测试输入和断言。
 */
class WrappedChannelHandlerTest {
    /** 由 {@link #setUp} 更新的状态。 */
    WrappedChannelHandler handler;

    /** 由 {@link #setUp} 更新的状态。 */
    URL url = URL.valueOf("dubbo://10.20.30.40:1234");

    /**
     * 执行用例前调用 {@code url.setScopeModel}，准备测试环境。
     */
    @BeforeEach
    public void setUp() throws Exception {
        url = url.setScopeModel(ApplicationModel.defaultModel());
        handler = new WrappedChannelHandler(new BizChannelHandler(true), url);
    }

    @Test
    void test_Execute_Error() throws RemotingException {}

    /**
     * 读取字段。相关处理委托给 {@code field.setAccessible}。
     *
     * @param obj 对象
     * @param fieldName 字段名称
     * @return 字段
     */
    protected Object getField(Object obj, String fieldName, int parentdepth) {
        try {
            Class<?> clazz = obj.getClass();
            Field field = null;
            for (int i = 0; i <= parentdepth && field == null; i++) {
                Field[] fields = clazz.getDeclaredFields();
                for (Field f : fields) {
                    if (f.getName().equals(fieldName)) {
                        field = f;
                        break;
                    }
                }
                clazz = clazz.getSuperclass();
            }
            if (field != null) {
                field.setAccessible(true);
                return field.get(obj);
            } else {
                throw new NoSuchFieldException();
            }
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * 相关处理委托给 {@code Thread.sleep}。
     */
    protected void sleep(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 验证该场景会抛出 {@code RemotingException.class} 对应的异常。
     */
    @Test
    void testConnectBizError() throws RemotingException {
        Assertions.assertThrows(RemotingException.class, () -> handler.connected(new MockedChannel()));
    }

    /**
     * 验证该场景会抛出 {@code RemotingException.class} 对应的异常。
     */
    @Test
    void testDisconnectBizError() throws RemotingException {
        Assertions.assertThrows(RemotingException.class, () -> handler.disconnected(new MockedChannel()));
    }

    /**
     * 验证该场景会抛出 {@code RemotingException.class} 对应的异常。
     */
    @Test
    void testMessageReceivedBizError() throws RemotingException {
        Assertions.assertThrows(RemotingException.class, () -> handler.received(new MockedChannel(), ""));
    }

    /**
     * 本用例执行 {@code e.getCause}。同时涉及 {@code handler.caught}。
     */
    @Test
    void testCaughtBizError() throws RemotingException {
        try {
            handler.caught(new MockedChannel(), new BizException());
            fail();
        } catch (Exception e) {
            Assertions.assertEquals(BizException.class, e.getCause().getClass());
        }
    }

    /**
     * 核对 {@code executor} 的结果，预期为 {@code preferredExecutorService}。
     */
    @Test
    void testGetExecutor() {
        ExecutorService sharedExecutorService = handler.getSharedExecutorService();
        Assertions.assertNotNull(sharedExecutorService);
        ExecutorService preferredExecutorService = handler.getPreferredExecutorService(new Object());
        Assertions.assertEquals(preferredExecutorService, sharedExecutorService);

        Response response = new Response(10);
        preferredExecutorService = handler.getPreferredExecutorService(response);
        Assertions.assertEquals(preferredExecutorService, sharedExecutorService);

        Channel channel = new MockedChannel();
        Request request = new Request(10);
        ExecutorService sharedExecutor = ExtensionLoader.getExtensionLoader(ExecutorRepository.class)
                .getDefaultExtension()
                .createExecutorIfAbsent(url);

        DefaultFuture future = DefaultFuture.newFuture(channel, request, 1000, null);
        preferredExecutorService = handler.getPreferredExecutorService(response);
        Assertions.assertEquals(preferredExecutorService, sharedExecutor);
        future.cancel();

        ThreadlessExecutor executor = new ThreadlessExecutor();
        future = DefaultFuture.newFuture(channel, request, 1000, executor);
        preferredExecutorService = handler.getPreferredExecutorService(response);
        Assertions.assertEquals(preferredExecutorService, executor);
        future.cancel();

        FrameworkModel.destroyAll();
    }

    /**
     * 测试使用的 {@code BizChannelHandler}，以 {@link org.apache.dubbo.rpc.protocol.dubbo.managemode.MockedChannelHandler} 作为协作契约。
     */
    class BizChannelHandler extends MockedChannelHandler {
        private boolean invokeWithBizError;

        /**
         * 构造时保存{@code invokeWithBizError}。
         */
        public BizChannelHandler(boolean invokeWithBizError) {
            super();
            this.invokeWithBizError = invokeWithBizError;
        }

        /**
         * 初始化 {@code BizChannelHandler}。
         */
        public BizChannelHandler() {
            super();
        }

        /**
         * {@code invokeWithBizError} 成立时抛出 {@code RemotingException}。
         *
         * @param channel 通道
         */
        @Override
        public void connected(Channel channel) throws RemotingException {
            if (invokeWithBizError) {
                throw new RemotingException(channel, "test connect biz error");
            }
            sleep(20);
        }

        /**
         * {@code invokeWithBizError} 成立时抛出 {@code RemotingException}。
         *
         * @param channel 通道
         */
        @Override
        public void disconnected(Channel channel) throws RemotingException {
            if (invokeWithBizError) {
                throw new RemotingException(channel, "test disconnect biz error");
            }
            sleep(20);
        }

        /**
         * {@code invokeWithBizError} 成立时抛出 {@code RemotingException}。
         *
         * @param channel 通道
         * @param message 消息
         */
        @Override
        public void received(Channel channel, Object message) throws RemotingException {
            if (invokeWithBizError) {
                throw new RemotingException(channel, "test received biz error");
            }
            sleep(20);
        }
    }

    /**
     * 测试使用的 {@code BizException}，以 {@code RuntimeException} 作为协作契约。
     */
    class BizException extends RuntimeException {
        /** Java 序列化使用的类版本标识。 */
        private static final long serialVersionUID = -7541893754900723624L;
    }
}
