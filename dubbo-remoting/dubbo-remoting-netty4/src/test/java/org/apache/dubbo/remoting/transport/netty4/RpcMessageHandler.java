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
package org.apache.dubbo.remoting.transport.netty4;

import org.apache.dubbo.common.bytecode.NoSuchMethodException;
import org.apache.dubbo.common.bytecode.Wrapper;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.exchange.ExchangeChannel;
import org.apache.dubbo.remoting.exchange.support.Replier;

import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 测试使用的 {@code RpcMessageHandler}，以 {@link org.apache.dubbo.remoting.exchange.support.Replier} 作为协作契约。
 *
 * RpcMessageHandler.
 */
public class RpcMessageHandler implements Replier<RpcMessage> {
    private static final ConcurrentMap<String, Object> IMPLEMENT_MAP = new ConcurrentHashMap<>();
    private static final ServiceProvider DEFAULT_PROVIDER = new ServiceProvider() {
        public Object getImplementation(String service) {
            String impl = service + "Impl";
            return ConcurrentHashMapUtils.computeIfAbsent(IMPLEMENT_MAP, impl, (s) -> {
                try {
                    Class<?> cl = Thread.currentThread().getContextClassLoader().loadClass(s);
                    return cl.getDeclaredConstructor().newInstance();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            });
        }
    };
    private ServiceProvider mProvider;

    /**
     * 沿用本类的构造流程，以 {@code DEFAULT_PROVIDER} 作为委托参数。
     */
    public RpcMessageHandler() {
        this(DEFAULT_PROVIDER);
    }

    /**
     * 构造时保存{@code mProvider}。
     */
    public RpcMessageHandler(ServiceProvider prov) {
        mProvider = prov;
    }

    /**
     * 返回路径中使用 {@code RpcMessage.class} 作为结果。
     *
     * @return 对应的 Java 类型
     */
    public Class<RpcMessage> interest() {
        return RpcMessage.class;
    }

    /**
     * 相关处理委托给 {@code wrap.invokeMethod}。
     *
     * @param channel 通道
     * @param msg 消息
     */
    public Object reply(ExchangeChannel channel, RpcMessage msg) throws RemotingException {
        String desc = msg.getMethodDesc();
        Object[] args = msg.getArguments();
        Object impl = mProvider.getImplementation(msg.getClassName());
        Wrapper wrap = Wrapper.getWrapper(impl.getClass());
        try {
            return new MockResult(wrap.invokeMethod(impl, desc, msg.getParameterTypes(), args));
        } catch (NoSuchMethodException e) {
            throw new RemotingException(channel, "Service method not found.");
        } catch (InvocationTargetException e) {
            return new MockResult(e.getTargetException());
        }
    }

    /**
     * 供Netty 4 传输测试使用的 {@code ServiceProvider}。
     * 可从 {@code getImplementation} 访问这个对象。
     */
    public interface ServiceProvider {
        /**
         * 测试服务的 {@code getImplementation} 契约。调用方接收 {@code Object} 类型的结果。
         *
         * @param service 服务
         */
        Object getImplementation(String service);
    }
}
