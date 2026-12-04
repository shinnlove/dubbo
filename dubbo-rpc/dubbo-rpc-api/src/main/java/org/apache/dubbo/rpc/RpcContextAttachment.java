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

import org.apache.dubbo.common.Experimental;
import org.apache.dubbo.common.utils.CollectionUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * RPC 调用中的 {@code RpcContextAttachment}。
 * 承接 {@link org.apache.dubbo.rpc.RpcContext} 的约定。主要处理入口为 {@code startAsync}。
 */
public class RpcContextAttachment extends RpcContext {
    /** 调用附加信息的索引，映射类型为 {@code Map<String, Object>}。 */
    protected volatile Map<String, Object> attachments = new HashMap<>();
    // only useful on provider side.
    /** 异步上下文。由 {@link #setAsyncContext} 更新，{@link #getAsyncContext} 读取。 */
    protected AsyncContext asyncContext;

    protected RpcContextAttachment() {}

    /**
     * 启动异步。执行期间启动 {@code currentContext.asyncContext}。
     *
     * @return
     * @throws IllegalStateException
     */
    @SuppressWarnings("unchecked")
    public static AsyncContext startAsync() throws IllegalStateException {
        RpcContextAttachment currentContext = getServerAttachment();
        if (currentContext.asyncContext == null) {
            currentContext.asyncContext = new AsyncContextImpl();
        }
        currentContext.asyncContext.start();
        return currentContext.asyncContext;
    }

    /**
     * 设置异步上下文。
     *
     * @param asyncContext 异步上下文
     * @see org.apache.dubbo.rpc.RpcContext#setAsyncContext
     */
    @Override
    protected void setAsyncContext(AsyncContext asyncContext) {
        this.asyncContext = asyncContext;
    }

    /**
     * 判断异步已启动条件是否成立。异步上下文为空时返回 {@code false}。
     *
     * @see org.apache.dubbo.rpc.RpcContext#isAsyncStarted
     */
    @Override
    public boolean isAsyncStarted() {
        if (this.asyncContext == null) {
            return false;
        }
        return asyncContext.isAsyncStarted();
    }

    /**
     * 停止异步。判定条件为 {@code asyncContext.stop()}。
     *
     * @see org.apache.dubbo.rpc.RpcContext#stopAsync
     */
    @Override
    public boolean stopAsync() {
        return asyncContext.stop();
    }

    /**
     * 读取异步上下文。
     *
     * @see org.apache.dubbo.rpc.RpcContext#getAsyncContext
     */
    @Override
    public AsyncContext getAsyncContext() {
        return asyncContext;
    }

    /**
     * 读取调用附加项。{@code value instanceof String} 成立时返回 {@code (String) value}。
     *
     * also see {@link #getObjectAttachment(String)}.
     *
     * @param key
     * @return attachment
     * @see org.apache.dubbo.rpc.RpcContext#getAttachment
     */
    @Override
    public String getAttachment(String key) {
        Object value = attachments.get(key);
        if (value instanceof String) {
            return (String) value;
        }
        return null; // or JSON.toString(value);
    }

    /**
     * 读取对象调用附加项。结果取自 {@code attachments.get(key)}。
     *
     * get attachment.
     *
     * @param key
     * @return attachment
     * @see org.apache.dubbo.rpc.RpcContext#getObjectAttachment
     */
    @Override
    @Experimental("Experiment api for supporting Object transmission")
    public Object getObjectAttachment(String key) {
        return attachments.get(key);
    }

    /**
     * 设置调用附加项。结果取自 {@code setObjectAttachment(key, (Object) value)}。
     *
     * set attachment.
     *
     * @param key
     * @param value
     * @return context
     * @see org.apache.dubbo.rpc.RpcContext#setAttachment(String,String)
     */
    @Override
    public RpcContextAttachment setAttachment(String key, String value) {
        return setObjectAttachment(key, (Object) value);
    }

    /**
     * 设置调用附加项。结果取自 {@code setObjectAttachment(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.RpcContext#setAttachment(String,Object)
     */
    @Override
    public RpcContextAttachment setAttachment(String key, Object value) {
        return setObjectAttachment(key, value);
    }

    /**
     * 设置对象调用附加项。通过 {@code attachments} 移除相应条目。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.RpcContext#setObjectAttachment
     */
    @Override
    @Experimental("Experiment api for supporting Object transmission")
    public RpcContextAttachment setObjectAttachment(String key, Object value) {
        if (value == null) {
            attachments.remove(key);
        } else {
            attachments.put(key, value);
        }
        return this;
    }

    /**
     * 移除调用附加项。通过 {@code attachments} 移除相应条目。
     *
     * remove attachment.
     *
     * @param key
     * @return context
     * @see org.apache.dubbo.rpc.RpcContext#removeAttachment
     */
    @Override
    public RpcContextAttachment removeAttachment(String key) {
        attachments.remove(key);
        return this;
    }

    /**
     * 新建并返回 {@code AttachmentsAdapter.ObjectToStringMap}。读取调用附加信息。
     *
     * get attachments.
     *
     * @return attachments
     * @see org.apache.dubbo.rpc.RpcContext#getAttachments
     */
    @Override
    @Deprecated
    public Map<String, String> getAttachments() {
        return new AttachmentsAdapter.ObjectToStringMap(this.getObjectAttachments());
    }

    /**
     * 读取调用附加信息。
     *
     * get attachments.
     *
     * @return attachments
     * @see org.apache.dubbo.rpc.RpcContext#getObjectAttachments
     */
    @Override
    @Experimental("Experiment api for supporting Object transmission")
    public Map<String, Object> getObjectAttachments() {
        return attachments;
    }

    /**
     * 设置调用附加信息。执行期间清空 {@code this.attachments}。
     *
     * set attachments
     *
     * @param attachment
     * @return context
     * @see org.apache.dubbo.rpc.RpcContext#setAttachments
     */
    @Override
    public RpcContextAttachment setAttachments(Map<String, String> attachment) {
        this.attachments.clear();
        if (attachment != null && attachment.size() > 0) {
            this.attachments.putAll(attachment);
        }
        return this;
    }

    /**
     * 设置对象调用附加信息。执行期间清空 {@code this.attachments}。
     *
     * set attachments
     *
     * @param attachment
     * @return context
     * @see org.apache.dubbo.rpc.RpcContext#setObjectAttachments
     */
    @Override
    @Experimental("Experiment api for supporting Object transmission")
    public RpcContextAttachment setObjectAttachments(Map<String, Object> attachment) {
        this.attachments.clear();
        if (CollectionUtils.isNotEmptyMap(attachment)) {
            this.attachments = attachment;
        }
        return this;
    }

    /**
     * 清除调用附加信息。具体调用 {@code this.attachments.clear()}。
     *
     * @see org.apache.dubbo.rpc.RpcContext#clearAttachments
     */
    @Override
    public void clearAttachments() {
        this.attachments.clear();
    }

    /**
     * 结果取自 {@code getObjectAttachments()}。
     *
     * get values.
     *
     * @return values
     * @see org.apache.dubbo.rpc.RpcContext#get()
     */
    @Override
    @Deprecated
    public Map<String, Object> get() {
        return getObjectAttachments();
    }

    /**
     * 结果取自 {@code setAttachment(key, value)}。
     *
     * set value.
     *
     * @param key
     * @param value
     * @return context
     * @see org.apache.dubbo.rpc.RpcContext#set
     */
    @Override
    @Deprecated
    public RpcContextAttachment set(String key, Object value) {
        return setAttachment(key, value);
    }

    /**
     * 结果取自 {@code removeAttachment(key)}。
     *
     * remove value.
     *
     * @param key
     * @return value
     * @see org.apache.dubbo.rpc.RpcContext#remove
     */
    @Override
    @Deprecated
    public RpcContextAttachment remove(String key) {
        return removeAttachment(key);
    }

    /**
     * 结果取自 {@code getAttachment(key)}。
     *
     * get value.
     *
     * @param key
     * @return value
     * @see org.apache.dubbo.rpc.RpcContext#get(String)
     */
    @Override
    @Deprecated
    public Object get(String key) {
        return getAttachment(key);
    }

    /**
     * {@code !isValid()} 成立时返回 {@code null}。其中判断有效条件是否成立的步骤交给 {@link #isValid}。
     *
     * Also see {@link RpcServiceContext#copyOf(boolean)}
     *
     * @return a copy of RpcContextAttachment with deep copied attachments
     */
    public RpcContextAttachment copyOf(boolean needCopy) {
        if (!isValid()) {
            return null;
        }

        if (needCopy) {
            RpcContextAttachment copy = new RpcContextAttachment();
            if (CollectionUtils.isNotEmptyMap(attachments)) {
                copy.attachments.putAll(this.attachments);
            }
            if (asyncContext != null) {
                copy.asyncContext = this.asyncContext;
            }
            return copy;
        } else {
            return this;
        }
    }

    /**
     * 判断有效条件是否成立。判定条件为 {@code CollectionUtils.isNotEmptyMap(attachments)}。
     *
     * @return 条件是否成立
     */
    protected boolean isValid() {
        return CollectionUtils.isNotEmptyMap(attachments);
    }
}
