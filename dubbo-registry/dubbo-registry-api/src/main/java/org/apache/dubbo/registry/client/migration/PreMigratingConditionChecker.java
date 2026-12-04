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
package org.apache.dubbo.registry.client.migration;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.SPI;

/**
 * 服务发现模式迁移的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 */
@SPI
public interface PreMigratingConditionChecker {
    /**
     * 实现 {@code checkCondition} 时以消费者URL为输入，返回 {@code boolean} 类型的结果。
     *
     * @param consumerUrl 消费者URL
     * @return 条件是否成立
     */
    boolean checkCondition(URL consumerUrl);
}
