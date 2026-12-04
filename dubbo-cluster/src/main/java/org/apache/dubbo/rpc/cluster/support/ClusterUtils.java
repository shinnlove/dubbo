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
package org.apache.dubbo.rpc.cluster.support;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.rpc.cluster.ProviderURLMergeProcessor;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.ScopeModelAware;

import java.util.Map;

import static org.apache.dubbo.common.constants.CommonConstants.URL_MERGE_PROCESSOR_KEY;

/**
 * 集群调用与容错中的 {@code ClusterUtils}。
 * 承接 {@link org.apache.dubbo.rpc.model.ScopeModelAware} 的约定。
 */
public class ClusterUtils implements ScopeModelAware {

    /** 应用作用域模型。由 {@link #setApplicationModel} 更新的状态。 */
    private ApplicationModel applicationModel;

    /**
     * 设置应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     * @see org.apache.dubbo.rpc.model.ScopeModelAware#setApplicationModel
     */
    @Override
    public void setApplicationModel(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
    }

    /**
     * 合并URL。相关处理委托给 {@code providerUrlMergeProcessor.mergeUrl}。
     *
     * @param remoteUrl 远端URL
     * @param localMap 本地映射表
     * @return 本次操作得到的 URL
     */
    public URL mergeUrl(URL remoteUrl, Map<String, String> localMap) {

        String ump = localMap.get(URL_MERGE_PROCESSOR_KEY);
        ProviderURLMergeProcessor providerUrlMergeProcessor;

        if (StringUtils.isNotEmpty(ump)) {
            providerUrlMergeProcessor = applicationModel
                    .getExtensionLoader(ProviderURLMergeProcessor.class)
                    .getExtension(ump);
        } else {
            providerUrlMergeProcessor = applicationModel
                    .getExtensionLoader(ProviderURLMergeProcessor.class)
                    .getExtension("default");
        }

        return providerUrlMergeProcessor.mergeUrl(remoteUrl, localMap);
    }

    /**
     * 合并本地参数集合。相关处理委托给 {@code providerUrlMergeProcessor.mergeLocalParams}。
     *
     * @param localMap 本地映射表
     */
    public Map<String, String> mergeLocalParams(Map<String, String> localMap) {
        String ump = localMap.get(URL_MERGE_PROCESSOR_KEY);
        ProviderURLMergeProcessor providerUrlMergeProcessor;

        if (StringUtils.isNotEmpty(ump)) {
            providerUrlMergeProcessor = applicationModel
                    .getExtensionLoader(ProviderURLMergeProcessor.class)
                    .getExtension(ump);
        } else {
            providerUrlMergeProcessor = applicationModel
                    .getExtensionLoader(ProviderURLMergeProcessor.class)
                    .getExtension("default");
        }

        return providerUrlMergeProcessor.mergeLocalParams(localMap);
    }
}
