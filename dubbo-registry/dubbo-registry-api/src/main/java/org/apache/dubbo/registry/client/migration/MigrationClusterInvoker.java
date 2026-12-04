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
import org.apache.dubbo.registry.client.migration.model.MigrationRule;
import org.apache.dubbo.registry.client.migration.model.MigrationStep;
import org.apache.dubbo.rpc.cluster.ClusterInvoker;

/**
 * 服务发现模式迁移的接口。承接 {@link org.apache.dubbo.rpc.cluster.ClusterInvoker} 的约定。
 *
 * FIXME, some methods need to be further optimized.
 *
 * @param <T>
 */
public interface MigrationClusterInvoker<T> extends ClusterInvoker<T> {

    /**
     * 判断服务发现组件条件是否成立。
     *
     * @see org.apache.dubbo.rpc.cluster.ClusterInvoker#isServiceDiscovery
     */
    @Override
    boolean isServiceDiscovery();

    /**
     * 实现 {@code getMigrationStep} 时返回 {@code MigrationStep} 类型的结果。
     */
    MigrationStep getMigrationStep();

    /**
     * 实现 {@code setMigrationStep} 时以{@code step}为输入。
     */
    void setMigrationStep(MigrationStep step);

    /**
     * 实现 {@code getMigrationRule} 时返回 {@code MigrationRule} 类型的结果。
     */
    MigrationRule getMigrationRule();

    /**
     * 实现 {@code setMigrationRule} 时以规则为输入。
     *
     * @param rule 规则
     */
    void setMigrationRule(MigrationRule rule);

    /**
     * 实现 {@code migrateToForceInterfaceInvoker} 时以{@code newRule}为输入，返回 {@code boolean} 类型的结果。
     *
     * @return 条件是否成立
     */
    boolean migrateToForceInterfaceInvoker(MigrationRule newRule);

    /**
     * 实现 {@code migrateToForceApplicationInvoker} 时以{@code newRule}为输入，返回 {@code boolean} 类型的结果。
     *
     * @return 条件是否成立
     */
    boolean migrateToForceApplicationInvoker(MigrationRule newRule);

    /**
     * 实现 {@code migrateToApplicationFirstInvoker} 时以{@code newRule}为输入。
     */
    void migrateToApplicationFirstInvoker(MigrationRule newRule);

    /**
     * 实现 {@code reRefer} 时以{@code newSubscribeUrl}为输入。
     */
    void reRefer(URL newSubscribeUrl);
}
