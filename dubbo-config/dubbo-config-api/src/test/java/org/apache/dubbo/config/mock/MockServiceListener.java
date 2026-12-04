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
package org.apache.dubbo.config.mock;

import org.apache.dubbo.config.ServiceConfig;
import org.apache.dubbo.config.ServiceListener;
import org.apache.dubbo.metadata.MetadataService;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 测试使用的 {@code MockServiceListener}，以 {@link org.apache.dubbo.config.ServiceListener} 作为协作契约。
 */
public class MockServiceListener implements ServiceListener {

    /** 保存 {@link #getExportedServices} 返回的值。 */
    private Map<String, ServiceConfig> exportedServices = new ConcurrentHashMap<>();

    /**
     * {@code sc.getInterfaceClass() == MetadataService.class} 成立时直接结束处理。
     * 通过 {@code exportedServices} 记录键值映射。
     */
    @Override
    public void exported(ServiceConfig sc) {
        // Ignore MetadataService
        if (sc.getInterfaceClass() == MetadataService.class) {
            return;
        }
        exportedServices.put(sc.getUniqueServiceName(), sc);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void unexported(ServiceConfig sc) {}

    /**
     * 读取导出标志服务集合。
     *
     * @return 导出标志服务集合
     */
    public Map<String, ServiceConfig> getExportedServices() {
        return exportedServices;
    }

    /**
     * 清除导出标志服务集合。具体调用 {@code exportedServices.clear()}。
     */
    public void clearExportedServices() {
        exportedServices.clear();
    }
}
