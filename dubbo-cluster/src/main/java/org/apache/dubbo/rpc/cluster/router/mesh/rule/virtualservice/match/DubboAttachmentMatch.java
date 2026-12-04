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
package org.apache.dubbo.rpc.cluster.router.mesh.rule.virtualservice.match;

import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.cluster.router.mesh.util.TracingContextProvider;

import java.util.Map;
import java.util.Set;

/**
 * 保存服务网格路由规则所需的{@code tracingContext}、Dubbo上下文。
 */
public class DubboAttachmentMatch {
    /** {@code tracingContext}的索引，映射类型为 {@code Map<String, StringMatch>}。 */
    private Map<String, StringMatch> tracingContext;

    /** Dubbo上下文的索引，映射类型为 {@code Map<String, StringMatch>}。 */
    private Map<String, StringMatch> dubboContext;

    /**
     * 返回字段 {@code tracingContext}。
     */
    public Map<String, StringMatch> getTracingContext() {
        return tracingContext;
    }

    /**
     * 将 {@code tracingContext} 保存到字段 {@code tracingContext}。
     */
    public void setTracingContext(Map<String, StringMatch> tracingContext) {
        this.tracingContext = tracingContext;
    }

    /**
     * 读取Dubbo上下文。
     *
     * @return Dubbo上下文
     */
    public Map<String, StringMatch> getDubboContext() {
        return dubboContext;
    }

    /**
     * 设置Dubbo上下文。
     *
     * @param dubboContext Dubbo上下文
     */
    public void setDubboContext(Map<String, StringMatch> dubboContext) {
        this.dubboContext = dubboContext;
    }

    /**
     * 判断匹配条件是否成立。相关处理委托给 {@code dubboContext.entrySet}。
     *
     * @param invocation 本次调用描述
     * @return 条件是否成立
     */
    public boolean isMatch(Invocation invocation, Set<TracingContextProvider> contextProviders) {
        // Match Dubbo Context
        if (dubboContext != null) {
            for (Map.Entry<String, StringMatch> entry : dubboContext.entrySet()) {
                String key = entry.getKey();
                if (!entry.getValue().isMatch(invocation.getAttachment(key))) {
                    return false;
                }
            }
        }

        // Match Tracing Context
        if (tracingContext != null) {
            for (Map.Entry<String, StringMatch> entry : tracingContext.entrySet()) {
                String key = entry.getKey();
                boolean match = false;
                for (TracingContextProvider contextProvider : contextProviders) {
                    if (entry.getValue().isMatch(contextProvider.getValue(invocation, key))) {
                        match = true;
                    }
                }
                if (!match) {
                    return false;
                }
            }
        }
        return true;
    }
}
