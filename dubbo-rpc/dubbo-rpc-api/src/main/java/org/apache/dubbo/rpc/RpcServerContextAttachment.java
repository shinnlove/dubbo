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
package org.apache.dubbo.rpc;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * RPC 调用中的 {@code RpcServerContextAttachment}。
 * 承接 {@link org.apache.dubbo.rpc.RpcContextAttachment} 的约定。
 */
public class RpcServerContextAttachment extends RpcContextAttachment {
    @Override
    public RpcContextAttachment copyOf(boolean needCopy) {
        throw new RuntimeException("copyOf internal method, should not be invoke");
    }

    /**
     * 判断有效条件是否成立。
     *
     * @see org.apache.dubbo.rpc.RpcContextAttachment#isValid
     */
    @Override
    protected boolean isValid() {
        throw new RuntimeException("isValid of is internal method, should not be invoke");
    }

    /**
     * 设置对象调用附加项。相关处理委托给 {@code RpcContext.getServerResponseContext}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.RpcContextAttachment#setObjectAttachment
     */
    @Override
    public RpcContextAttachment setObjectAttachment(String key, Object value) {
        RpcContext.getServerResponseContext().setObjectAttachment(key, value);
        return this;
    }

    /**
     * 设置异步上下文。
     * 具体调用 {@code RpcContext.getServerResponseContext().setAsyncContext(asyncContext)}。
     *
     * @param asyncContext 异步上下文
     * @see org.apache.dubbo.rpc.RpcContextAttachment#setAsyncContext
     */
    @Override
    protected void setAsyncContext(AsyncContext asyncContext) {
        RpcContext.getServerResponseContext().setAsyncContext(asyncContext);
    }

    /**
     * 判断异步已启动条件是否成立。
     * 判定条件为 {@code RpcContext.getServerResponseContext().isAsyncStarted()}。
     *
     * @see org.apache.dubbo.rpc.RpcContextAttachment#isAsyncStarted
     */
    @Override
    public boolean isAsyncStarted() {
        return RpcContext.getServerResponseContext().isAsyncStarted();
    }

    /**
     * 停止异步。判定条件为 {@code RpcContext.getServerResponseContext().stopAsync()}。
     *
     * @see org.apache.dubbo.rpc.RpcContextAttachment#stopAsync
     */
    @Override
    public boolean stopAsync() {
        return RpcContext.getServerResponseContext().stopAsync();
    }

    /**
     * 读取异步上下文。
     * 结果取自 {@code RpcContext.getServerResponseContext().getAsyncContext()}。
     *
     * @see org.apache.dubbo.rpc.RpcContextAttachment#getAsyncContext
     */
    @Override
    public AsyncContext getAsyncContext() {
        return RpcContext.getServerResponseContext().getAsyncContext();
    }

    /**
     * 读取调用附加项。
     * {@code attachment instanceof String} 成立时返回 {@code (String) attachment}。
     *
     * @param key 键
     * @see org.apache.dubbo.rpc.RpcContextAttachment#getAttachment
     */
    @Override
    public String getAttachment(String key) {
        Object attachment = getObjectAttachment(key);
        if (attachment instanceof String) {
            return (String) attachment;
        }
        return null;
    }

    /**
     * 读取对象调用附加项。相关处理委托给 {@code RpcContext.getServerResponseContext}。
     *
     * @param key 键
     * @see org.apache.dubbo.rpc.RpcContextAttachment#getObjectAttachment
     */
    @Override
    public Object getObjectAttachment(String key) {
        Object fromServerResponse = RpcContext.getServerResponseContext().getObjectAttachment(key);
        if (fromServerResponse == null) {
            fromServerResponse = RpcContext.getClientResponseContext().getObjectAttachment(key);
        }
        return fromServerResponse;
    }

    /**
     * 设置调用附加项。
     * 结果取自 {@code RpcContext.getServerResponseContext().setAttachment(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.RpcContextAttachment#setAttachment(String,String)
     */
    @Override
    public RpcContextAttachment setAttachment(String key, String value) {
        return RpcContext.getServerResponseContext().setAttachment(key, value);
    }

    /**
     * 设置调用附加项。
     * 结果取自 {@code RpcContext.getServerResponseContext().setAttachment(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.RpcContextAttachment#setAttachment(String,Object)
     */
    @Override
    public RpcContextAttachment setAttachment(String key, Object value) {
        return RpcContext.getServerResponseContext().setAttachment(key, value);
    }

    /**
     * 移除调用附加项。相关处理委托给 {@code RpcContext.getServerResponseContext}。
     *
     * @param key 键
     * @see org.apache.dubbo.rpc.RpcContextAttachment#removeAttachment
     */
    @Override
    public RpcContextAttachment removeAttachment(String key) {
        RpcContext.getServerResponseContext().removeAttachment(key);
        RpcContext.getClientResponseContext().removeAttachment(key);
        return this;
    }

    /**
     * 新建并返回 {@code AttachmentsAdapter.ObjectToStringMap}。读取调用附加信息。
     *
     * @see org.apache.dubbo.rpc.RpcContextAttachment#getAttachments
     */
    @Override
    public Map<String, String> getAttachments() {
        return new AttachmentsAdapter.ObjectToStringMap(new ObjectAttachmentMap(this));
    }

    /**
     * 新建并返回 {@code ObjectAttachmentMap}。读取对象调用附加信息。
     *
     * @see org.apache.dubbo.rpc.RpcContextAttachment#getObjectAttachments
     */
    @Override
    public Map<String, Object> getObjectAttachments() {
        return new ObjectAttachmentMap(this);
    }

    /**
     * 设置调用附加信息。相关处理委托给 {@code RpcContext.getServerResponseContext}。
     *
     * @param attachment 调用附加项
     * @see org.apache.dubbo.rpc.RpcContextAttachment#setAttachments
     */
    @Override
    public RpcContextAttachment setAttachments(Map<String, String> attachment) {
        RpcContext.getServerResponseContext().setAttachments(attachment);
        RpcContext.getClientResponseContext().clearAttachments();
        return this;
    }

    /**
     * 设置对象调用附加信息。相关处理委托给 {@code RpcContext.getServerResponseContext}。
     *
     * @param attachment 调用附加项
     * @see org.apache.dubbo.rpc.RpcContextAttachment#setObjectAttachments
     */
    @Override
    public RpcContextAttachment setObjectAttachments(Map<String, Object> attachment) {
        RpcContext.getServerResponseContext().setObjectAttachments(attachment);
        RpcContext.getClientResponseContext().clearAttachments();
        return this;
    }

    /**
     * 清除调用附加信息。相关处理委托给 {@code RpcContext.getServerResponseContext}。
     *
     * @see org.apache.dubbo.rpc.RpcContextAttachment#clearAttachments
     */
    @Override
    public void clearAttachments() {
        RpcContext.getServerResponseContext().clearAttachments();
        RpcContext.getClientResponseContext().clearAttachments();
    }

    /**
     * 结果取自 {@code getObjectAttachments()}。
     *
     * @see org.apache.dubbo.rpc.RpcContextAttachment#get()
     */
    @Override
    public Map<String, Object> get() {
        return getObjectAttachments();
    }

    /**
     * 结果取自 {@code setAttachment(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.RpcContextAttachment#set
     */
    @Override
    public RpcContextAttachment set(String key, Object value) {
        return setAttachment(key, value);
    }

    /**
     * 结果取自 {@code removeAttachment(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.rpc.RpcContextAttachment#remove
     */
    @Override
    public RpcContextAttachment remove(String key) {
        return removeAttachment(key);
    }

    /**
     * 结果取自 {@code getAttachment(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.rpc.RpcContextAttachment#get(String)
     */
    @Override
    public Object get(String key) {
        return getAttachment(key);
    }

    /**
     * RPC 调用中的 {@code ObjectAttachmentMap}。承接 {@code Map} 的约定。
     */
    static class ObjectAttachmentMap implements Map<String, Object> {
        /** 适配器。 */
        private final RpcServerContextAttachment adapter;

        /**
         * 构造时保存适配器。
         *
         * @param adapter 适配器
         */
        public ObjectAttachmentMap(RpcServerContextAttachment adapter) {
            this.adapter = adapter;
        }

        /**
         * 读取调用附加信息。相关处理委托给 {@code result.putAll}。
         *
         * @return 调用附加信息
         */
        private Map<String, Object> getAttachments() {
            Map<String, Object> clientResponse =
                    RpcContext.getClientResponseContext().getObjectAttachments();
            Map<String, Object> serverResponse =
                    RpcContext.getServerResponseContext().getObjectAttachments();
            Map<String, Object> result =
                    new HashMap<>((int) (clientResponse.size() + serverResponse.size() / 0.75) + 1);
            result.putAll(clientResponse);
            result.putAll(serverResponse);
            return result;
        }

        /**
         * 结果取自 {@code getAttachments().size()}。
         */
        @Override
        public int size() {
            return getAttachments().size();
        }

        /**
         * 判断空值条件是否成立。相关处理委托给 {@code RpcContext.getClientResponseContext}。
         *
         * @return 条件是否成立
         */
        @Override
        public boolean isEmpty() {
            return RpcContext.getClientResponseContext().getObjectAttachments().isEmpty()
                    && RpcContext.getServerResponseContext()
                            .getObjectAttachments()
                            .isEmpty();
        }

        /**
         * 检查是否包含键。相关处理委托给 {@code RpcContext.getClientResponseContext}。
         *
         * @param key 键
         * @return 条件是否成立
         */
        @Override
        public boolean containsKey(Object key) {
            return RpcContext.getClientResponseContext().getObjectAttachments().containsKey(key)
                    || RpcContext.getServerResponseContext()
                            .getObjectAttachments()
                            .containsKey(key);
        }

        /**
         * 检查是否包含值。相关处理委托给 {@code RpcContext.getClientResponseContext}。
         *
         * @param value 值
         * @return 条件是否成立
         */
        @Override
        public boolean containsValue(Object value) {
            return RpcContext.getClientResponseContext().getObjectAttachments().containsValue(value)
                    || RpcContext.getServerResponseContext()
                            .getObjectAttachments()
                            .containsValue(value);
        }

        /**
         * {@code key instanceof String} 成立时返回 {@code adapter.getObjectAttachment((String) key)}。
         * 相关处理委托给 {@code adapter.getObjectAttachment}。
         *
         * @param key 键
         */
        @Override
        public Object get(Object key) {
            if (key instanceof String) {
                return adapter.getObjectAttachment((String) key);
            } else {
                return null;
            }
        }

        /**
         * 结果取自 {@code adapter.setObjectAttachment(key, value)}。
         *
         * @param key 键
         * @param value 值
         */
        @Override
        public Object put(String key, Object value) {
            return adapter.setObjectAttachment(key, value);
        }

        /**
         * {@code key instanceof String} 成立时返回 {@code adapter.removeAttachment((String) key)}。
         * 相关处理委托给 {@code adapter.removeAttachment}。
         *
         * @param key 键
         */
        @Override
        public Object remove(Object key) {
            if (key instanceof String) {
                return adapter.removeAttachment((String) key);
            } else {
                return null;
            }
        }

        /**
         * 相关处理委托给 {@code adapter.setObjectAttachment}。
         */
        @Override
        public void putAll(Map<? extends String, ?> m) {
            for (Entry<? extends String, ?> entry : m.entrySet()) {
                adapter.setObjectAttachment(entry.getKey(), entry.getValue());
            }
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code adapter.clearAttachments()}。
         */
        @Override
        public void clear() {
            adapter.clearAttachments();
        }

        /**
         * 结果取自 {@code getAttachments().keySet()}。
         */
        @Override
        public Set<String> keySet() {
            return getAttachments().keySet();
        }

        /**
         * 结果取自 {@code getAttachments().values()}。
         */
        @Override
        public Collection<Object> values() {
            return getAttachments().values();
        }

        /**
         * 结果取自 {@code getAttachments().entrySet()}。
         */
        @Override
        public Set<Entry<String, Object>> entrySet() {
            return getAttachments().entrySet();
        }
    }
}
