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
package org.apache.dubbo.metrics.event;

import org.apache.dubbo.metrics.MetricsConstants;
import org.apache.dubbo.metrics.model.MethodMetric;
import org.apache.dubbo.metrics.model.MetricsSupport;
import org.apache.dubbo.metrics.model.key.MetricsLevel;
import org.apache.dubbo.metrics.model.key.TypeWrapper;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.model.ApplicationModel;

import static org.apache.dubbo.metrics.MetricsConstants.ATTACHMENT_KEY_SERVICE;
import static org.apache.dubbo.metrics.model.key.MetricsKey.METRIC_REQUESTS;

/**
 * 运行指标采集中的 {@code MetricsInitEvent}。
 * 承接 {@link org.apache.dubbo.metrics.event.TimeCounterEvent} 的约定。
 */
public class MetricsInitEvent extends TimeCounterEvent {

    private static final TypeWrapper METRIC_EVENT = new TypeWrapper(MetricsLevel.SERVICE, METRIC_REQUESTS);

    /**
     * 将 {@code source, typeWrapper} 传给父类构造器。
     *
     * @param source 来源
     * @param typeWrapper 类型包装器
     */
    public MetricsInitEvent(ApplicationModel source, TypeWrapper typeWrapper) {
        super(source, typeWrapper);
    }

    /**
     * 转换为指标初始化事件。相关处理委托给 {@code initEvent.putAttachment}。
     *
     * @param applicationModel 应用作用域模型
     * @param invocation 本次调用描述
     * @param serviceLevel 服务级别
     */
    public static MetricsInitEvent toMetricsInitEvent(
            ApplicationModel applicationModel, Invocation invocation, boolean serviceLevel) {
        MethodMetric methodMetric = new MethodMetric(applicationModel, invocation, serviceLevel);
        MetricsInitEvent initEvent = new MetricsInitEvent(applicationModel, METRIC_EVENT);
        initEvent.putAttachment(MetricsConstants.INVOCATION, invocation);
        initEvent.putAttachment(MetricsConstants.METHOD_METRICS, methodMetric);
        initEvent.putAttachment(ATTACHMENT_KEY_SERVICE, MetricsSupport.getInterfaceName(invocation));
        initEvent.putAttachment(MetricsConstants.INVOCATION_SIDE, MetricsSupport.getSide(invocation));
        return initEvent;
    }
}
