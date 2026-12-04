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

import java.io.Serializable;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * RPC 调用的接口。承接 {@code Serializable} 的约定。
 *
 * (API, Prototype, NonThreadSafe)
 *
 * An RPC {@link Result}.
 *
 * Known implementations are:
 * 1. {@link AsyncRpcResult}, it's a {@link CompletionStage} whose underlying value signifies the return value of an RPC call.
 * 2. {@link AppResponse}, it inevitably inherits {@link CompletionStage} and {@link Future}, but you should never treat AppResponse as a type of Future,
 *    instead, it is a normal concrete type.
 *
 * @serial Don't change the class name and package name.
 * @see org.apache.dubbo.rpc.Invoker#invoke(Invocation)
 * @see AppResponse
 */
public interface Result extends Serializable {

    /**
     * 读取值。
     *
     * Get invoke result.
     *
     * @return result. if no result return null.
     */
    Object getValue();

    /**
     * 设置值。
     *
     * @param value 值
     */
    void setValue(Object value);

    /**
     * 读取异常。
     *
     * Get exception.
     *
     * @return exception. if no exception return null.
     */
    Throwable getException();

    /**
     * 设置异常。
     */
    void setException(Throwable t);

    /**
     * 检查当前对象是否包含异常。
     *
     * Has exception.
     *
     * @return has exception.
     */
    boolean hasException();

    /**
     * 实现 {@code recreate} 时返回 {@code Object} 类型的结果。
     *
     * Recreate.
     * <p>
     * <code>
     * if (hasException()) {
     * throw getException();
     * } else {
     * return getValue();
     * }
     * </code>
     *
     * @return result.
     * @throws if has exception throw it.
     */
    Object recreate() throws Throwable;

    /**
     * 读取调用附加信息。
     *
     * get attachments.
     *
     * @return attachments.
     */
    Map<String, String> getAttachments();

    /**
     * 读取对象调用附加信息。
     *
     * get attachments.
     *
     * @return attachments.
     */
    @Experimental("Experiment api for supporting Object transmission")
    Map<String, Object> getObjectAttachments();

    /**
     * 添加调用附加信息。
     *
     * Add the specified map to existing attachments in this instance.
     *
     * @param map
     */
    void addAttachments(Map<String, String> map);

    /**
     * 添加对象调用附加信息。
     *
     * Add the specified map to existing attachments in this instance.
     *
     * @param map
     */
    @Experimental("Experiment api for supporting Object transmission")
    void addObjectAttachments(Map<String, Object> map);

    /**
     * 设置调用附加信息。
     *
     * Replace the existing attachments with the specified param.
     *
     * @param map
     */
    void setAttachments(Map<String, String> map);

    /**
     * 设置对象调用附加信息。
     *
     * Replace the existing attachments with the specified param.
     *
     * @param map
     */
    @Experimental("Experiment api for supporting Object transmission")
    void setObjectAttachments(Map<String, Object> map);

    /**
     * 读取调用附加项。
     *
     * get attachment by key.
     *
     * @return attachment value.
     * @param key 键
     */
    String getAttachment(String key);

    /**
     * 读取对象调用附加项。
     *
     * get attachment by key.
     *
     * @return attachment value.
     * @param key 键
     */
    @Experimental("Experiment api for supporting Object transmission")
    Object getObjectAttachment(String key);

    /**
     * 读取调用附加项。
     *
     * get attachment by key with default value.
     *
     * @return attachment value.
     * @param key 键
     * @param defaultValue 缺省值
     */
    String getAttachment(String key, String defaultValue);

    /**
     * 读取对象调用附加项。
     *
     * get attachment by key with default value.
     *
     * @return attachment value.
     * @param key 键
     * @param defaultValue 缺省值
     */
    @Experimental("Experiment api for supporting Object transmission")
    Object getObjectAttachment(String key, Object defaultValue);

    /**
     * 设置调用附加项。
     *
     * @param key 键
     * @param value 值
     */
    void setAttachment(String key, String value);

    /**
     * 设置调用附加项。
     *
     * @param key 键
     * @param value 值
     */
    @Experimental("Experiment api for supporting Object transmission")
    void setAttachment(String key, Object value);

    /**
     * 设置对象调用附加项。
     *
     * @param key 键
     * @param value 值
     */
    @Experimental("Experiment api for supporting Object transmission")
    void setObjectAttachment(String key, Object value);

    /**
     * 实现 {@code whenCompleteWithContext} 时以{@code fn}为输入，返回 {@code Result} 类型的结果。
     *
     * Add a callback which can be triggered when the RPC call finishes.
     * <p>
     * Just as the method name implies, this method will guarantee the callback being triggered under the same context as when the call was started,
     * see implementation in {@link Result#whenCompleteWithContext(BiConsumer)}
     *
     * @param fn
     * @return
     */
    Result whenCompleteWithContext(BiConsumer<Result, Throwable> fn);

    /**
     * 实现 {@code thenApply} 时以{@code fn}为输入，返回 {@code CompletableFuture<U>} 类型的结果。
     *
     * @return 表示后续完成结果的 Future
     */
    <U> CompletableFuture<U> thenApply(Function<Result, ? extends U> fn);

    /**
     * 实现 {@code get} 时返回 {@code Result} 类型的结果。
     *
     * @return 此次调用的 Dubbo 结果
     */
    Result get() throws InterruptedException, ExecutionException;

    /**
     * 实现 {@code get} 时以超时时间、{@code unit}为输入，返回 {@code Result} 类型的结果。
     *
     * @param timeout 超时时间
     * @return 此次调用的 Dubbo 结果
     */
    Result get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException;
}
