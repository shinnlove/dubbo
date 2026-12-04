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
package org.apache.dubbo.remoting.exchange.support;

import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.exchange.ExchangeChannel;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 请求与应答的关联中的 {@code ReplierDispatcher}。
 * 承接 {@link org.apache.dubbo.remoting.exchange.support.Replier} 的约定。
 */
public class ReplierDispatcher implements Replier<Object> {

    /** 保存 {@link #getReplier} 返回的值。 */
    private final Replier<?> defaultReplier;

    /** {@code repliers}的索引，映射类型为 {@code Map<Class<?>, Replier<?>>}。 */
    private final Map<Class<?>, Replier<?>> repliers = new ConcurrentHashMap<>();

    /**
     * 沿用本类的构造流程，以 {@code null, null} 作为委托参数。
     */
    public ReplierDispatcher() {
        this(null, null);
    }

    /**
     * 沿用本类的构造流程，以 {@code defaultReplier, null} 作为委托参数。
     */
    public ReplierDispatcher(Replier<?> defaultReplier) {
        this(defaultReplier, null);
    }

    /**
     * 构造时保存{@code defaultReplier}。
     */
    public ReplierDispatcher(Replier<?> defaultReplier, Map<Class<?>, Replier<?>> repliers) {
        this.defaultReplier = defaultReplier;
        if (CollectionUtils.isNotEmptyMap(repliers)) {
            this.repliers.putAll(repliers);
        }
    }

    /**
     * 通过 {@code repliers} 记录键值映射。
     *
     * @param type 类型
     */
    public <T> ReplierDispatcher addReplier(Class<T> type, Replier<T> replier) {
        repliers.put(type, replier);
        return this;
    }

    /**
     * 通过 {@code repliers} 移除相应条目。
     *
     * @param type 类型
     */
    public <T> ReplierDispatcher removeReplier(Class<T> type) {
        repliers.remove(type);
        return this;
    }

    /**
     * {@code defaultReplier}有值时返回 {@code defaultReplier}。
     * 相关处理委托给 {@code repliers.entrySet}。
     *
     * @param type 类型
     */
    private Replier<?> getReplier(Class<?> type) {
        for (Map.Entry<Class<?>, Replier<?>> entry : repliers.entrySet()) {
            if (entry.getKey().isAssignableFrom(type)) {
                return entry.getValue();
            }
        }
        if (defaultReplier != null) {
            return defaultReplier;
        }
        throw new IllegalStateException("Replier not found, Unsupported message object: " + type);
    }

    /**
     * 内部调用 {@link #getReplier}。
     *
     * @param channel 通道
     * @param request 请求
     * @see org.apache.dubbo.remoting.exchange.support.Replier#reply
     */
    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public Object reply(ExchangeChannel channel, Object request) throws RemotingException {
        return ((Replier) getReplier(request.getClass())).reply(channel, request);
    }
}
