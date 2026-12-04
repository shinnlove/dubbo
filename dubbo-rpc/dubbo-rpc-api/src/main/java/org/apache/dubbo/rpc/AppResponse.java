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

import org.apache.dubbo.common.compact.Dubbo2CompactUtils;
import org.apache.dubbo.rpc.support.Dubbo2RpcExceptionUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.BiConsumer;
import java.util.function.Function;

import static org.apache.dubbo.rpc.Constants.INVOCATION_KEY;

/**
 * 承载一次业务执行的返回值、异常和响应附加信息。协议层成功送达的响应也可能携带业务异常。
 *
 * {@link AsyncRpcResult} is introduced in 3.0.0 to replace RpcResult, and RpcResult is replaced with {@link AppResponse}:
 * <ul>
 *     <li>AsyncRpcResult is the object that is actually passed in the call chain</li>
 *     <li>AppResponse only simply represents the business result</li>
 * </ul>
 * <p>
 *  The relationship between them can be described as follow, an abstraction of the definition of AsyncRpcResult:
 *  <pre>
 *  {@code
 *   Public class AsyncRpcResult implements CompletionStage<AppResponse> {
 *       ......
 *   }
 *  }
 *  </pre>
 * </p>
 * AsyncRpcResult is a future representing an unfinished RPC call, while AppResponse is the actual return type of this call.
 * In theory, AppResponse doesn't have to implement the {@link Result} interface, this is done mainly for compatibility purpose.
 *
 * @serial Do not change the class name and properties.
 */
public class AppResponse implements Result {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -6925924956850004727L;

    /** 结果。由 {@link #setValue} 更新，{@link #recreate} 读取。 */
    private Object result;

    /** 异常。由 {@link #setException} 更新，{@link #getException} 读取。 */
    private Throwable exception;

    /** 调用附加信息的索引，映射类型为 {@code Map<String, Object>}。 */
    private Map<String, Object> attachments = new HashMap<>();

    /** 属性集合的索引，映射类型为 {@code Map<String, Object>}。 */
    private final Map<String, Object> attributes = new HashMap<>();

    public AppResponse() {}

    /**
     * 使用本次调用描述 创建 {@code AppResponse}。
     *
     * @param invocation 本次调用描述
     */
    public AppResponse(Invocation invocation) {
        this.setAttribute(INVOCATION_KEY, invocation);
    }

    /**
     * 构造时保存结果。
     *
     * @param result 结果
     */
    public AppResponse(Object result) {
        this.result = result;
    }

    /**
     * 构造时保存异常。
     *
     * @param exception 异常
     */
    public AppResponse(Throwable exception) {
        this.exception = exception;
    }

    /**
     * 相关处理委托给 {@code exception.setStackTrace}。
     *
     * @see org.apache.dubbo.rpc.Result#recreate
     */
    @Override
    public Object recreate() throws Throwable {
        if (exception != null) {
            // fix issue#619
            try {
                Object stackTrace = exception.getStackTrace();
                if (stackTrace == null) {
                    exception.setStackTrace(new StackTraceElement[0]);
                }
            } catch (Exception e) {
                // ignore
            }
            if (Dubbo2CompactUtils.isEnabled()
                    && Dubbo2RpcExceptionUtils.isRpcExceptionClassLoaded()
                    && (exception instanceof RpcException)
                    && !Dubbo2RpcExceptionUtils.getRpcExceptionClass().isAssignableFrom(exception.getClass())) {
                RpcException recreated = Dubbo2RpcExceptionUtils.newRpcException(
                        ((RpcException) exception).getCode(), exception.getMessage(), exception.getCause());
                if (recreated != null) {
                    recreated.setStackTrace(exception.getStackTrace());
                    throw recreated;
                }
            }
            throw exception;
        }
        return result;
    }

    /**
     * 读取结果。
     *
     * @return 值
     * @see org.apache.dubbo.rpc.Result#getValue
     */
    @Override
    public Object getValue() {
        return result;
    }

    /**
     * 将 {@code value} 保存到字段 {@code result}。
     *
     * @param value 值
     * @see org.apache.dubbo.rpc.Result#setValue
     */
    @Override
    public void setValue(Object value) {
        this.result = value;
    }

    /**
     * 读取异常。
     *
     * @return 异常
     * @see org.apache.dubbo.rpc.Result#getException
     */
    @Override
    public Throwable getException() {
        return exception;
    }

    /**
     * 将 {@code e} 保存到字段 {@code exception}。
     *
     * @see org.apache.dubbo.rpc.Result#setException
     */
    @Override
    public void setException(Throwable e) {
        this.exception = e;
    }

    /**
     * 检查当前对象是否包含异常。判定条件为 {@code exception != null}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.rpc.Result#hasException
     */
    @Override
    public boolean hasException() {
        return exception != null;
    }

    /**
     * 新建并返回 {@code AttachmentsAdapter.ObjectToStringMap}。读取调用附加信息。
     *
     * @return 调用附加信息
     * @see org.apache.dubbo.rpc.Result#getAttachments
     */
    @Override
    @Deprecated
    public Map<String, String> getAttachments() {
        return new AttachmentsAdapter.ObjectToStringMap(attachments);
    }

    /**
     * 读取调用附加信息。
     *
     * @return 对象调用附加信息
     * @see org.apache.dubbo.rpc.Result#getObjectAttachments
     */
    @Override
    public Map<String, Object> getObjectAttachments() {
        return attachments;
    }

    /**
     * 将 {@code map == null ? new HashMap<>() : new HashMap<>(map)} 保存到字段 {@code attachments}。
     *
     * Append all items from the map into the attachment, if map is empty then nothing happens
     *
     * @param map contains all key-value pairs to append
     */
    public void setAttachments(Map<String, String> map) {
        this.attachments = map == null ? new HashMap<>() : new HashMap<>(map);
    }

    /**
     * 将 {@code map == null ? new HashMap<>() : map} 保存到字段 {@code attachments}。
     *
     * @param map 映射表
     * @see org.apache.dubbo.rpc.Result#setObjectAttachments
     */
    @Override
    public void setObjectAttachments(Map<String, Object> map) {
        this.attachments = map == null ? new HashMap<>() : map;
    }

    /**
     * 添加调用附加信息。映射表为空时直接结束处理。
     *
     * @param map 映射表
     */
    public void addAttachments(Map<String, String> map) {
        if (map == null) {
            return;
        }
        if (this.attachments == null) {
            this.attachments = new HashMap<>(map.size());
        }
        this.attachments.putAll(map);
    }

    /**
     * 添加对象调用附加信息。映射表为空时直接结束处理。
     *
     * @param map 映射表
     * @see org.apache.dubbo.rpc.Result#addObjectAttachments
     */
    @Override
    public void addObjectAttachments(Map<String, Object> map) {
        if (map == null) {
            return;
        }
        if (this.attachments == null) {
            this.attachments = new HashMap<>(map.size());
        }
        this.attachments.putAll(map);
    }

    /**
     * 读取调用附加项。{@code value instanceof String} 成立时返回 {@code (String) value}。
     *
     * @param key 键
     * @return 调用附加项
     * @see org.apache.dubbo.rpc.Result#getAttachment(String)
     */
    @Override
    public String getAttachment(String key) {
        Object value = attachments.get(key);
        if (value instanceof String) {
            return (String) value;
        }
        return null;
    }

    /**
     * 读取对象调用附加项。结果取自 {@code attachments.get(key)}。
     *
     * @param key 键
     * @return 对象调用附加项
     * @see org.apache.dubbo.rpc.Result#getObjectAttachment(String)
     */
    @Override
    public Object getObjectAttachment(String key) {
        return attachments.get(key);
    }

    /**
     * 读取调用附加项。结果为空时返回 {@code defaultValue}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 调用附加项
     * @see org.apache.dubbo.rpc.Result#getAttachment(String,String)
     */
    @Override
    public String getAttachment(String key, String defaultValue) {
        Object result = attachments.get(key);
        if (result == null) {
            return defaultValue;
        }
        if (result instanceof String) {
            return (String) result;
        }
        return defaultValue;
    }

    /**
     * 读取对象调用附加项。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 对象调用附加项
     * @see org.apache.dubbo.rpc.Result#getObjectAttachment(String,Object)
     */
    @Override
    public Object getObjectAttachment(String key, Object defaultValue) {
        Object result = attachments.get(key);
        if (result == null) {
            result = defaultValue;
        }
        return result;
    }

    /**
     * 设置调用附加项。具体调用 {@code setObjectAttachment(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.Result#setAttachment(String,String)
     */
    @Override
    public void setAttachment(String key, String value) {
        setObjectAttachment(key, value);
    }

    /**
     * 设置调用附加项。具体调用 {@code setObjectAttachment(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.Result#setAttachment(String,Object)
     */
    @Override
    public void setAttachment(String key, Object value) {
        setObjectAttachment(key, value);
    }

    /**
     * 设置对象调用附加项。具体调用 {@code attachments.put(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.Result#setObjectAttachment
     */
    @Override
    public void setObjectAttachment(String key, Object value) {
        attachments.put(key, value);
    }

    /**
     * 读取属性。结果取自 {@code attributes.get(key)}。
     *
     * @param key 键
     * @return 属性
     */
    public Object getAttribute(String key) {
        return attributes.get(key);
    }

    /**
     * 设置属性。具体调用 {@code attributes.put(key, value)}。
     *
     * @param key 键
     * @param value 值
     */
    public void setAttribute(String key, Object value) {
        attributes.put(key, value);
    }

    @Override
    public Result whenCompleteWithContext(BiConsumer<Result, Throwable> fn) {
        throw new UnsupportedOperationException(
                "AppResponse represents an concrete business response, there will be no status changes, you should get internal values directly.");
    }

    @Override
    public <U> CompletableFuture<U> thenApply(Function<Result, ? extends U> fn) {
        throw new UnsupportedOperationException(
                "AppResponse represents an concrete business response, there will be no status changes, you should get internal values directly.");
    }

    @Override
    public Result get() throws InterruptedException, ExecutionException {
        throw new UnsupportedOperationException(
                "AppResponse represents an concrete business response, there will be no status changes, you should get internal values directly.");
    }

    @Override
    public Result get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
        throw new UnsupportedOperationException(
                "AppResponse represents an concrete business response, there will be no status changes, you should get internal values directly.");
    }

    /**
     * 执行期间清空 {@code this.attachments}。
     */
    public void clear() {
        this.result = null;
        this.exception = null;
        this.attachments.clear();
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "AppResponse [value=" + result + ", exception=" + exception + "]";
    }
}
