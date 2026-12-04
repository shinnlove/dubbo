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
package org.apache.dubbo.rpc.protocol.tri.rest.filter;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.beans.support.InstantiationStrategy;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.common.extension.ExtensionAccessorAware;
import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.ArrayUtils;
import org.apache.dubbo.common.utils.ClassUtils;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.common.utils.UrlUtils;
import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.rpc.AppResponse;
import org.apache.dubbo.rpc.AsyncRpcResult;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.protocol.tri.ExceptionUtils;
import org.apache.dubbo.rpc.protocol.tri.rest.Messages;
import org.apache.dubbo.rpc.protocol.tri.rest.RestConstants;
import org.apache.dubbo.rpc.protocol.tri.rest.RestInitializeException;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.RadixTree;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.RadixTree.Match;
import org.apache.dubbo.rpc.protocol.tri.rest.util.RequestUtils;
import org.apache.dubbo.rpc.protocol.tri.rest.util.RestUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/**
 * 在 Dubbo SPI 配置中以 {@code rest-extension} 登记到 {@link org.apache.dubbo.rpc.Filter}。
 * 所在模块负责Triple 协议调用。
 */
@Activate(group = CommonConstants.PROVIDER, order = 1000)
public class RestExtensionExecutionFilter extends RestFilterAdapter {

    /** 记录 RestExtensionExecutionFilter 的运行日志。 */
    private static final Logger LOGGER = LoggerFactory.getLogger(RestExtensionExecutionFilter.class);

    private static final String KEY = RestExtensionExecutionFilter.class.getSimpleName();

    /** 字符串常量，取值为 {@code "REST_FILTER_CACHE"}。 */
    private static final String REST_FILTER_CACHE = "REST_FILTER_CACHE";

    /** {@code filterTreeCache}的索引，映射类型为 {@code Map<RestFilter, RadixTree<Boolean>>}。 */
    private final Map<RestFilter, RadixTree<Boolean>> filterTreeCache = CollectionUtils.newConcurrentHashMap();

    /** 应用作用域模型。 */
    private final ApplicationModel applicationModel;

    private final List<RestExtensionAdapter<Object>> extensionAdapters;

    /**
     * 构造时保存应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public RestExtensionExecutionFilter(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
        extensionAdapters = (List) applicationModel.getActivateExtensions(RestExtensionAdapter.class);
    }

    /**
     * 内部调用 {@link #matchFilters}。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     * @param request 请求
     * @param response 响应
     * @see org.apache.dubbo.rpc.protocol.tri.rest.filter.RestFilterAdapter#invoke(org.apache.dubbo.rpc.Invoker,org.apache.dubbo.rpc.Invocation,org.apache.dubbo.remoting.http12.HttpRequest,org.apache.dubbo.remoting.http12.HttpResponse)
     */
    @Override
    protected Result invoke(Invoker<?> invoker, Invocation invocation, HttpRequest request, HttpResponse response)
            throws RpcException {
        String path = RequestUtils.decodePath(request.attribute(RestConstants.PATH_ATTRIBUTE));
        RestFilter[] filters = matchFilters(getFilters(invoker), path);
        DefaultFilterChain chain = new DefaultFilterChain(filters, invocation, () -> invoker.invoke(invocation));
        invocation.put(KEY, chain);
        try {
            Result result = chain.execute(request, response);
            if (result != null) {
                return result;
            }
            Object body = response.body();
            if (body instanceof Throwable) {
                response.setBody(null);
                return AsyncRpcResult.newDefaultAsyncResult((Throwable) body, invocation);
            }
            if (body instanceof CompletableFuture) {
                CompletableFuture<?> future = (CompletableFuture<?>) body;
                response.setBody(null);
                return new AsyncRpcResult(
                        future.handleAsync((v, t) -> {
                            AppResponse r = new AppResponse(invocation);
                            if (t != null) {
                                r.setException(t);
                            } else {
                                r.setValue(v);
                            }
                            return r;
                        }),
                        invocation);
            }
            return AsyncRpcResult.newDefaultAsyncResult(invocation);
        } catch (Throwable t) {
            throw ExceptionUtils.wrap(t);
        }
    }

    /**
     * 处理响应。链为空时直接结束处理。
     *
     * @param result 结果
     * @param invoker 调用器
     * @param invocation 本次调用描述
     * @param request 请求
     * @param response 响应
     * @see org.apache.dubbo.rpc.protocol.tri.rest.filter.RestFilterAdapter#onResponse(org.apache.dubbo.rpc.Result,org.apache.dubbo.rpc.Invoker,org.apache.dubbo.rpc.Invocation,org.apache.dubbo.remoting.http12.HttpRequest,org.apache.dubbo.remoting.http12.HttpResponse)
     */
    @Override
    protected void onResponse(
            Result result, Invoker<?> invoker, Invocation invocation, HttpRequest request, HttpResponse response) {
        DefaultFilterChain chain = (DefaultFilterChain) invocation.get(KEY);
        if (chain == null) {
            return;
        }
        chain.onResponse(result, request, response);
        if (result.hasException()) {
            Object body = response.body();
            if (body != null) {
                if (body instanceof Throwable) {
                    result.setException((Throwable) body);
                } else {
                    result.setValue(body);
                    result.setException(null);
                }
                response.setBody(null);
            }
        }
    }

    /**
     * 处理错误。链为空时直接结束处理。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     * @param request 请求
     * @param response 响应
     * @see org.apache.dubbo.rpc.protocol.tri.rest.filter.RestFilterAdapter#onError(Throwable,org.apache.dubbo.rpc.Invoker,org.apache.dubbo.rpc.Invocation,org.apache.dubbo.remoting.http12.HttpRequest,org.apache.dubbo.remoting.http12.HttpResponse)
     */
    @Override
    protected void onError(
            Throwable t, Invoker<?> invoker, Invocation invocation, HttpRequest request, HttpResponse response) {
        DefaultFilterChain chain = (DefaultFilterChain) invocation.get(KEY);
        if (chain == null) {
            return;
        }
        chain.onError(t, request, response);
    }

    /**
     * {@code bitSet.isEmpty()} 成立时返回 {@code filters}。相关处理委托给 {@code bitSet.set}。
     *
     * @param path 路径
     */
    private RestFilter[] matchFilters(RestFilter[] filters, String path) {
        int len = filters.length;
        BitSet bitSet = new BitSet(len);
        for (int i = 0; i < len; i++) {
            RestFilter filter = filters[i];
            String[] patterns = filter.getPatterns();
            if (ArrayUtils.isEmpty(patterns)) {
                continue;
            }

            RadixTree<Boolean> filterTree = filterTreeCache.computeIfAbsent(filter, f -> {
                RadixTree<Boolean> tree = new RadixTree<>();
                for (String pattern : patterns) {
                    if (StringUtils.isNotEmpty(pattern)) {
                        if (pattern.charAt(0) == '!') {
                            tree.addPath(pattern.substring(1), false);
                        } else {
                            tree.addPath(pattern, true);
                        }
                    }
                }
                return tree;
            });

            List<Match<Boolean>> matches = filterTree.match(path);
            int size = matches.size();
            if (size > 0) {
                if (size > 1) {
                    Collections.sort(matches);
                }
                if (matches.get(0).getValue()) {
                    continue;
                }
            }
            bitSet.set(i);
        }
        if (bitSet.isEmpty()) {
            return filters;
        }
        RestFilter[] matched = new RestFilter[len - bitSet.cardinality()];
        for (int i = 0, j = 0; i < len; i++) {
            if (!bitSet.get(i)) {
                matched[j++] = filters[i];
            }
        }
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Matched filters for path '{}' is {}", path, Arrays.toString(matched));
        }
        return matched;
    }

    /**
     * 相关处理委托给 {@code UrlUtils.computeServiceAttribute}。
     *
     * @param invoker 调用器
     */
    private RestFilter[] getFilters(Invoker<?> invoker) {
        return UrlUtils.computeServiceAttribute(invoker.getUrl(), REST_FILTER_CACHE, this::loadFilters);
    }

    /**
     * 内部调用 {@link #adaptExtension}。
     *
     * @param url 本次操作使用的 URL
     */
    private RestFilter[] loadFilters(URL url) {
        List<RestFilter> extensions = new ArrayList<>();

        // 1. load from extension config
        String extensionConfig = url.getParameter(RestConstants.EXTENSION_KEY);
        InstantiationStrategy strategy = new InstantiationStrategy(() -> applicationModel);
        for (String className : StringUtils.tokenize(extensionConfig)) {
            try {
                Object extension = strategy.instantiate(ClassUtils.loadClass(className));
                if (extension instanceof ExtensionAccessorAware) {
                    ((ExtensionAccessorAware) extension).setExtensionAccessor(applicationModel);
                }
                adaptExtension(extension, extensions);
            } catch (Throwable t) {
                throw new RestInitializeException(t, Messages.EXTENSION_INIT_FAILED, className, url);
            }
        }

        // 2. load from extension loader
        List<RestExtension> restExtensions = applicationModel
                .getExtensionLoader(RestExtension.class)
                .getActivateExtension(url, RestConstants.REST_FILTER_KEY);
        for (RestExtension extension : restExtensions) {
            adaptExtension(extension, extensions);
        }

        // 3. sorts by order
        extensions.sort(Comparator.comparingInt(RestUtils::getPriority));

        LOGGER.info("Rest filters for [{}] loaded: {}", url, extensions);
        return extensions.toArray(new RestFilter[0]);
    }

    /**
     * 内部调用 {@link #addRestFilter}。
     *
     * @param extension 扩展
     * @param extensions 扩展集合
     */
    private void adaptExtension(Object extension, List<RestFilter> extensions) {
        if (extension instanceof Supplier) {
            extension = ((Supplier<?>) extension).get();
        }
        if (extension instanceof RestFilter) {
            addRestFilter(extension, (RestFilter) extension, extensions);
            return;
        }
        for (RestExtensionAdapter<Object> adapter : extensionAdapters) {
            if (adapter.accept(extension)) {
                addRestFilter(extension, adapter.adapt(extension), extensions);
            }
        }
    }

    /**
     * {@code !LOGGER.isInfoEnabled()} 成立时直接结束处理。通过 {@code extensions} 追加条目。
     *
     * @param extension 扩展
     * @param filter 过滤器
     * @param extensions 扩展集合
     */
    private void addRestFilter(Object extension, RestFilter filter, List<RestFilter> extensions) {
        extensions.add(filter);
        if (!LOGGER.isInfoEnabled()) {
            return;
        }
        StringBuilder sb = new StringBuilder(64);
        sb.append("Rest filter [").append(extension).append("] loaded");
        if (filter.getPriority() != 0) {
            sb.append(", priority=").append(filter.getPriority());
        }
        if (ArrayUtils.isNotEmpty(filter.getPatterns())) {
            sb.append(", patterns=").append(Arrays.toString(filter.getPatterns()));
        }
        LOGGER.info(sb.toString());
    }
}
