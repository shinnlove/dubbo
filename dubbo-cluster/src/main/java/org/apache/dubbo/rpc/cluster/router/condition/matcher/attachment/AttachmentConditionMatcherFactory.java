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
package org.apache.dubbo.rpc.cluster.router.condition.matcher.attachment;

import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.rpc.cluster.router.condition.matcher.ConditionMatcher;
import org.apache.dubbo.rpc.cluster.router.condition.matcher.ConditionMatcherFactory;
import org.apache.dubbo.rpc.model.ModuleModel;

/**
 * 在 Dubbo SPI 配置中以 {@code attachment} 登记到 {@link org.apache.dubbo.rpc.cluster.router.condition.matcher.ConditionMatcherFactory}。
 * 所在模块负责消费者的候选地址路由。
 */
@Activate(order = 200)
public class AttachmentConditionMatcherFactory implements ConditionMatcherFactory {
    /** 字符串常量，取值为 {@code "attachments"}。 */
    private static final String ATTACHMENTS = "attachments";

    /**
     * 判断是否应匹配。判定条件为 {@code key.startsWith(ATTACHMENTS)}。
     *
     * @param key 键
     * @see org.apache.dubbo.rpc.cluster.router.condition.matcher.ConditionMatcherFactory#shouldMatch
     */
    @Override
    public boolean shouldMatch(String key) {
        return key.startsWith(ATTACHMENTS);
    }

    /**
     * 新建并返回 {@code AttachmentConditionMatcher}。
     *
     * @param key 键
     * @param model 模型
     * @see org.apache.dubbo.rpc.cluster.router.condition.matcher.ConditionMatcherFactory#createMatcher
     */
    @Override
    public ConditionMatcher createMatcher(String key, ModuleModel model) {
        return new AttachmentConditionMatcher(key, model);
    }
}
