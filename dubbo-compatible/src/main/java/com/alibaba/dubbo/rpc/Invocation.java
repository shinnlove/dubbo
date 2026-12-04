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
package com.alibaba.dubbo.rpc;

import org.apache.dubbo.rpc.model.ServiceModel;

import java.beans.Transient;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.rpc.Invocation}。
 */
@Deprecated
public interface Invocation extends org.apache.dubbo.rpc.Invocation {

    /**
     * 读取调用器。
     *
     * @see org.apache.dubbo.rpc.Invocation#getInvoker
     */
    @Override
    Invoker<?> getInvoker();

    /**
     * 读取原始。该实现固定返回 {@code null}。
     *
     * @return 原始
     */
    default org.apache.dubbo.rpc.Invocation getOriginal() {
        return null;
    }

    /**
     * 设置调用附加项。具体调用 {@code setObjectAttachment(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.Invocation#setAttachment(String,String)
     */
    @Override
    default void setAttachment(String key, String value) {
        setObjectAttachment(key, value);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code setObjectAttachmentIfAbsent(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.Invocation#setAttachmentIfAbsent(String,String)
     */
    @Override
    default void setAttachmentIfAbsent(String key, String value) {
        setObjectAttachmentIfAbsent(key, value);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.Invocation#setObjectAttachmentIfAbsent
     */
    @Override
    default void setObjectAttachmentIfAbsent(String key, Object value) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.Invocation#setObjectAttachment
     */
    @Override
    default void setObjectAttachment(String key, Object value) {}

    /**
     * 设置调用附加项。具体调用 {@code setObjectAttachment(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.Invocation#setAttachment(String,Object)
     */
    @Override
    default void setAttachment(String key, Object value) {
        setObjectAttachment(key, value);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code setObjectAttachmentIfAbsent(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.Invocation#setAttachmentIfAbsent(String,Object)
     */
    @Override
    default void setAttachmentIfAbsent(String key, Object value) {
        setObjectAttachmentIfAbsent(key, value);
    }

    /**
     * 读取服务名。该实现固定返回 {@code null}。
     *
     * @see org.apache.dubbo.rpc.Invocation#getServiceName
     */
    @Override
    default String getServiceName() {
        return null;
    }

    /**
     * 读取目标服务唯一名称。该实现固定返回 {@code null}。
     *
     * @see org.apache.dubbo.rpc.Invocation#getTargetServiceUniqueName
     */
    @Override
    default String getTargetServiceUniqueName() {
        return null;
    }

    /**
     * 读取调用附加项。该实现固定返回 {@code null}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.rpc.Invocation#getAttachment(String,String)
     */
    @Override
    default String getAttachment(String key, String defaultValue) {
        return null;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceModel 服务模型
     * @see org.apache.dubbo.rpc.Invocation#setServiceModel
     */
    @Override
    default void setServiceModel(ServiceModel serviceModel) {}

    /**
     * 读取服务模型。该实现固定返回 {@code null}。
     *
     * @see org.apache.dubbo.rpc.Invocation#getServiceModel
     */
    @Override
    default ServiceModel getServiceModel() {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.Invocation#put
     */
    @Override
    default Object put(Object key, Object value) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param key 键
     * @see org.apache.dubbo.rpc.Invocation#get
     */
    @Override
    default Object get(Object key) {
        return null;
    }

    /**
     * 读取属性集合。该实现固定返回 {@code null}。
     *
     * @see org.apache.dubbo.rpc.Invocation#getAttributes
     */
    @Override
    default Map<Object, Object> getAttributes() {
        return null;
    }

    /**
     * 读取对象调用附加信息。结果取自 {@code Collections.emptyMap()}。
     *
     * @see org.apache.dubbo.rpc.Invocation#getObjectAttachments
     */
    @Override
    default Map<String, Object> getObjectAttachments() {
        return Collections.emptyMap();
    }

    /**
     * 新建并返回 {@code HashMap}。复制对象调用附加信息。
     *
     * @see org.apache.dubbo.rpc.Invocation#copyObjectAttachments
     */
    @Override
    default Map<String, Object> copyObjectAttachments() {
        return new HashMap<>(getObjectAttachments());
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code getObjectAttachments().entrySet().forEach(consumer)}。
     *
     * @param consumer 消费者
     * @see org.apache.dubbo.rpc.Invocation#foreachAttachment
     */
    @Override
    default void foreachAttachment(Consumer<Map.Entry<String, Object>> consumer) {
        getObjectAttachments().entrySet().forEach(consumer);
    }

    /**
     * 读取对象调用附加项。该实现固定返回 {@code null}。
     *
     * @param key 键
     * @see org.apache.dubbo.rpc.Invocation#getObjectAttachment(String)
     */
    @Override
    default Object getObjectAttachment(String key) {
        return null;
    }

    /**
     * 读取对象调用附加项。该实现固定返回 {@code null}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.rpc.Invocation#getObjectAttachment(String,Object)
     */
    @Override
    default Object getObjectAttachment(String key, Object defaultValue) {
        return null;
    }

    /**
     * RPC 调用中的 {@code CompatibleInvocation}。
     * 承接 {@link com.alibaba.dubbo.rpc.Invocation} 的约定。
     */
    class CompatibleInvocation implements Invocation {

        /** 委托对象。保存 {@link #getOriginal} 返回的值。 */
        private org.apache.dubbo.rpc.Invocation delegate;

        /**
         * 构造时保存委托对象。
         *
         * @param invocation 本次调用描述
         */
        public CompatibleInvocation(org.apache.dubbo.rpc.Invocation invocation) {
            this.delegate = invocation;
        }

        /**
         * 读取目标服务唯一名称。结果取自 {@code delegate.getTargetServiceUniqueName()}。
         *
         * @see com.alibaba.dubbo.rpc.Invocation#getTargetServiceUniqueName
         */
        @Override
        public String getTargetServiceUniqueName() {
            return delegate.getTargetServiceUniqueName();
        }

        /**
         * 读取带协议的服务键。结果取自 {@code delegate.getProtocolServiceKey()}。
         *
         * @see org.apache.dubbo.rpc.Invocation#getProtocolServiceKey
         */
        @Override
        public String getProtocolServiceKey() {
            return delegate.getProtocolServiceKey();
        }

        /**
         * 读取方法名。结果取自 {@code delegate.getMethodName()}。
         *
         * @see org.apache.dubbo.rpc.Invocation#getMethodName
         */
        @Override
        public String getMethodName() {
            return delegate.getMethodName();
        }

        /**
         * 读取服务名。该实现固定返回 {@code null}。
         *
         * @see com.alibaba.dubbo.rpc.Invocation#getServiceName
         */
        @Override
        public String getServiceName() {
            return null;
        }

        /**
         * 读取方法的形参类型数组。结果取自 {@code delegate.getParameterTypes()}。
         *
         * @see org.apache.dubbo.rpc.Invocation#getParameterTypes
         */
        @Override
        public Class<?>[] getParameterTypes() {
            return delegate.getParameterTypes();
        }

        /**
         * 读取实参数组。结果取自 {@code delegate.getArguments()}。
         *
         * @see org.apache.dubbo.rpc.Invocation#getArguments
         */
        @Override
        public Object[] getArguments() {
            return delegate.getArguments();
        }

        /**
         * 读取调用附加信息。结果取自 {@code delegate.getAttachments()}。
         *
         * @see org.apache.dubbo.rpc.Invocation#getAttachments
         */
        @Override
        public Map<String, String> getAttachments() {
            return delegate.getAttachments();
        }

        /**
         * 读取调用附加项。结果取自 {@code delegate.getAttachment(key)}。
         *
         * @param key 键
         * @see org.apache.dubbo.rpc.Invocation#getAttachment(String)
         */
        @Override
        public String getAttachment(String key) {
            return delegate.getAttachment(key);
        }

        /**
         * 读取调用附加项。结果取自 {@code delegate.getAttachment(key, defaultValue)}。
         *
         * @param key 键
         * @param defaultValue 缺省值
         * @see com.alibaba.dubbo.rpc.Invocation#getAttachment
         */
        @Override
        public String getAttachment(String key, String defaultValue) {
            return delegate.getAttachment(key, defaultValue);
        }

        /**
         * 新建并返回 {@code Invoker.CompatibleInvoker}。读取调用器。
         *
         * @see com.alibaba.dubbo.rpc.Invocation#getInvoker
         */
        @Override
        @Transient
        public Invoker<?> getInvoker() {
            return new Invoker.CompatibleInvoker(delegate.getInvoker());
        }

        /**
         * 设置服务模型。具体调用 {@code delegate.setServiceModel(serviceModel)}。
         *
         * @param serviceModel 服务模型
         * @see com.alibaba.dubbo.rpc.Invocation#setServiceModel
         */
        @Override
        public void setServiceModel(ServiceModel serviceModel) {
            delegate.setServiceModel(serviceModel);
        }

        /**
         * 读取服务模型。结果取自 {@code delegate.getServiceModel()}。
         *
         * @see com.alibaba.dubbo.rpc.Invocation#getServiceModel
         */
        @Override
        public ServiceModel getServiceModel() {
            return delegate.getServiceModel();
        }

        /**
         * 结果取自 {@code delegate.put(key, value)}。
         *
         * @param key 键
         * @param value 值
         * @see com.alibaba.dubbo.rpc.Invocation#put
         */
        @Override
        public Object put(Object key, Object value) {
            return delegate.put(key, value);
        }

        /**
         * 结果取自 {@code delegate.get(key)}。
         *
         * @param key 键
         * @see com.alibaba.dubbo.rpc.Invocation#get
         */
        @Override
        public Object get(Object key) {
            return delegate.get(key);
        }

        /**
         * 读取属性集合。结果取自 {@code delegate.getAttributes()}。
         *
         * @see com.alibaba.dubbo.rpc.Invocation#getAttributes
         */
        @Override
        public Map<Object, Object> getAttributes() {
            return delegate.getAttributes();
        }

        /**
         * 读取委托对象。
         *
         * @see com.alibaba.dubbo.rpc.Invocation#getOriginal
         */
        @Override
        public org.apache.dubbo.rpc.Invocation getOriginal() {
            return delegate;
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code delegate.addInvokedInvoker(invoker)}。
         *
         * @param invoker 调用器
         * @see org.apache.dubbo.rpc.Invocation#addInvokedInvoker
         */
        @Override
        public void addInvokedInvoker(org.apache.dubbo.rpc.Invoker<?> invoker) {
            delegate.addInvokedInvoker(invoker);
        }

        /**
         * 结果取自 {@code delegate.getInvokedInvokers()}。
         *
         * @see org.apache.dubbo.rpc.Invocation#getInvokedInvokers
         */
        @Override
        public List<org.apache.dubbo.rpc.Invoker<?>> getInvokedInvokers() {
            return delegate.getInvokedInvokers();
        }
    }
}
