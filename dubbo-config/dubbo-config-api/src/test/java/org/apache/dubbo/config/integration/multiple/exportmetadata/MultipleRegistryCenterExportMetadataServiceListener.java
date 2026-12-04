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
package org.apache.dubbo.config.integration.multiple.exportmetadata;

import org.apache.dubbo.config.ServiceListener;
import org.apache.dubbo.config.integration.AbstractRegistryCenterServiceListener;
import org.apache.dubbo.metadata.MetadataService;

/**
 * 测试使用的 {@code MultipleRegistryCenterExportMetadataServiceListener}，以 {@link org.apache.dubbo.config.integration.AbstractRegistryCenterServiceListener} 作为协作契约。
 *
 * This implementation of {@link ServiceListener} is to record exported metadata services in multiple registry center.
 */
public class MultipleRegistryCenterExportMetadataServiceListener extends AbstractRegistryCenterServiceListener {

    /**
     * 读取接口。
     *
     * {@inheritDoc}
     *
     * @return 接口
     */
    @Override
    protected Class<?> getInterface() {
        return MetadataService.class;
    }
}
