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
package org.apache.dubbo.rpc.cluster.configurator.override;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.rpc.cluster.configurator.AbstractConfigurator;

/**
 * 消费端集群调用中的 {@code OverrideConfigurator}。
 * 承接 {@link org.apache.dubbo.rpc.cluster.configurator.AbstractConfigurator} 的约定。
 */
public class OverrideConfigurator extends AbstractConfigurator {
    /** 记录 OverrideConfigurator 的运行日志。 */
    public static final Logger logger = LoggerFactory.getLogger(OverrideConfigurator.class);

    /**
     * 将 {@code url} 传给父类构造器。
     *
     * @param url 本次操作使用的 URL
     */
    public OverrideConfigurator(URL url) {
        super(url);
    }

    /**
     * 相关处理委托给 {@code currentUrl.addParameters}。
     *
     * @param currentUrl 当前URL
     * @param configUrl 配置URL
     * @see org.apache.dubbo.rpc.cluster.configurator.AbstractConfigurator#doConfigure
     */
    @Override
    public URL doConfigure(URL currentUrl, URL configUrl) {
        logger.info("Start overriding url " + currentUrl + " with override url " + configUrl);
        return currentUrl.addParameters(configUrl.getParameters());
    }
}
