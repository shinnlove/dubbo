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
package org.apache.dubbo.config.integration;

import org.apache.dubbo.rpc.Exporter;
import org.apache.dubbo.rpc.ExporterListener;
import org.apache.dubbo.rpc.Filter;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.cluster.filter.FilterChainBuilder;
import org.apache.dubbo.rpc.diagnostics.DiagnosticInvoker;
import org.apache.dubbo.rpc.listener.ListenerExporterWrapper;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 测试使用的 {@code AbstractRegistryCenterExporterListener}，以 {@link org.apache.dubbo.rpc.ExporterListener} 作为协作契约。
 *
 * The abstraction of {@link ExporterListener} is to record exported exporters, which should be extended by different sub-classes.
 */
public abstract class AbstractRegistryCenterExporterListener implements ExporterListener {

    /**
     * Exported exporters.
     */
    private List<Exporter<?>> exportedExporters = new ArrayList();

    /**
     * Resolve all filters
     */
    private Set<Filter> filters = new HashSet<>();

    /**
     * 测试服务的 {@code getInterface} 契约。调用方接收 {@code Class<?>} 类型的结果。
     *
     * Returns the interface of exported service.
     *
     * @return 接口
     */
    protected abstract Class<?> getInterface();

    /**
     * 其中读取过滤器链节点的步骤交给 {@link #getFilterChainNode}。
     *
     * {@inheritDoc}
     *
     * @param exporter 导出句柄
     */
    @Override
    public void exported(Exporter<?> exporter) throws RpcException {
        ListenerExporterWrapper listenerExporterWrapper = (ListenerExporterWrapper) exporter;

        Invoker invoker = listenerExporterWrapper.getInvoker();
        if (!(invoker instanceof FilterChainBuilder.CallbackRegistrationInvoker)) {
            exportedExporters.add(exporter);
            return;
        }
        FilterChainBuilder.CallbackRegistrationInvoker callbackRegistrationInvoker =
                (FilterChainBuilder.CallbackRegistrationInvoker) invoker;
        if (callbackRegistrationInvoker == null || callbackRegistrationInvoker.getInterface() != getInterface()) {
            return;
        }
        exportedExporters.add(exporter);
        FilterChainBuilder.CopyOfFilterChainNode filterChainNode = getFilterChainNode(callbackRegistrationInvoker);
        do {
            Filter filter = this.getFilter(filterChainNode);
            if (filter != null) {
                filters.add(filter);
            }
            filterChainNode = this.getNextNode(filterChainNode);
        } while (filterChainNode != null);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code exportedExporters.remove(exporter)}。
     *
     * {@inheritDoc}
     *
     * @param exporter 导出句柄
     */
    @Override
    public void unexported(Exporter<?> exporter) {
        exportedExporters.remove(exporter);
    }

    /**
     * 结果取自 {@code Collections.unmodifiableList(exportedExporters)}。
     *
     * Returns the exported exporters.
     */
    public List<Exporter<?>> getExportedExporters() {
        return Collections.unmodifiableList(exportedExporters);
    }

    /**
     * 结果取自 {@code Collections.unmodifiableSet(filters)}。
     *
     * Returns all filters
     */
    public Set<Filter> getFilters() {
        return Collections.unmodifiableSet(filters);
    }

    /**
     * 读取过滤器链节点。相关处理委托给 {@code callbackRegistrationInvoker.getFilterInvoker}。
     *
     * @return 过滤器链节点
     */
    private FilterChainBuilder.CopyOfFilterChainNode<?, ?, ?> getFilterChainNode(
            FilterChainBuilder.CallbackRegistrationInvoker<?, ?> callbackRegistrationInvoker) {
        Invoker<?> filterInvoker = callbackRegistrationInvoker.getFilterInvoker();
        if (filterInvoker instanceof DiagnosticInvoker) {
            filterInvoker = ((DiagnosticInvoker<?>) filterInvoker).getDelegate();
        }
        return (FilterChainBuilder.CopyOfFilterChainNode<?, ?, ?>) filterInvoker;
    }

    /**
     * 读取过滤器。相关处理委托给 {@code field.setAccessible}。
     *
     * Use reflection to obtain {@link Filter}
     *
     * @param filterChainNode 过滤器链节点
     * @return 过滤器
     */
    private Filter getFilter(FilterChainBuilder.CopyOfFilterChainNode filterChainNode) {
        if (filterChainNode != null) {
            Field field = null;
            try {
                field = filterChainNode.getClass().getDeclaredField("filter");
                field.setAccessible(true);
                return (Filter) field.get(filterChainNode);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                // ignore
            }
        }
        return null;
    }

    /**
     * 读取下一项节点。相关处理委托给 {@code field.setAccessible}。
     *
     * Use reflection to obtain {@link FilterChainBuilder.CopyOfFilterChainNode}
     *
     * @param filterChainNode 过滤器链节点
     * @return 下一项节点
     */
    private FilterChainBuilder.CopyOfFilterChainNode getNextNode(
            FilterChainBuilder.CopyOfFilterChainNode filterChainNode) {
        if (filterChainNode != null) {
            Field field = null;
            try {
                field = filterChainNode.getClass().getDeclaredField("nextNode");
                field.setAccessible(true);
                Object object = field.get(filterChainNode);
                if (object instanceof FilterChainBuilder.CopyOfFilterChainNode) {
                    return (FilterChainBuilder.CopyOfFilterChainNode) object;
                }
            } catch (NoSuchFieldException | IllegalAccessException e) {
                // ignore
            }
        }
        return null;
    }
}
