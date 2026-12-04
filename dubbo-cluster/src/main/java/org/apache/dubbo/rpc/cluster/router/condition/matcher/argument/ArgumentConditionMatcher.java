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
package org.apache.dubbo.rpc.cluster.router.condition.matcher.argument;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.cluster.router.condition.matcher.AbstractConditionMatcher;
import org.apache.dubbo.rpc.model.ModuleModel;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CLUSTER_FAILED_EXEC_CONDITION_ROUTER;

/**
 * 消费者的候选地址路由中的 {@code ArgumentConditionMatcher}。
 * 承接 {@link org.apache.dubbo.rpc.cluster.router.condition.matcher.AbstractConditionMatcher} 的约定。
 *
 * analysis the arguments in the rule.
 * Examples would be like this:
 * "arguments[0]=1", whenCondition is that the first argument is equal to '1'.
 * "arguments[1]=a", whenCondition is that the second argument is equal to 'a'.
 */
@Activate
public class ArgumentConditionMatcher extends AbstractConditionMatcher {
    /** 记录 ArgumentConditionMatcher 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(ArgumentConditionMatcher.class);

    private static final Pattern ARGUMENTS_PATTERN = Pattern.compile("arguments\\[([0-9]+)\\]");

    /**
     * 将 {@code key, model} 传给父类构造器。
     *
     * @param key 键
     * @param model 模型
     */
    public ArgumentConditionMatcher(String key, ModuleModel model) {
        super(key, model);
    }

    /**
     * 读取值。相关处理委托给 {@code key.split}。
     *
     * @param sample 采样样本
     * @param url 本次操作使用的 URL
     * @param invocation 本次调用描述
     * @see org.apache.dubbo.rpc.cluster.router.condition.matcher.AbstractConditionMatcher#getValue
     */
    @Override
    public String getValue(Map<String, String> sample, URL url, Invocation invocation) {
        try {
            // split the rule
            String[] expressArray = key.split("\\.");
            String argumentExpress = expressArray[0];
            final Matcher matcher = ARGUMENTS_PATTERN.matcher(argumentExpress);
            if (!matcher.find()) {
                return DOES_NOT_FOUND_VALUE;
            }

            // extract the argument index
            int index = Integer.parseInt(matcher.group(1));
            if (index < 0 || index > invocation.getArguments().length) {
                return DOES_NOT_FOUND_VALUE;
            }

            // extract the argument value
            return String.valueOf(invocation.getArguments()[index]);
        } catch (Exception e) {
            logger.warn(
                    CLUSTER_FAILED_EXEC_CONDITION_ROUTER,
                    "Parse argument match condition failed",
                    "",
                    "Invalid , will ignore., ",
                    e);
        }
        return DOES_NOT_FOUND_VALUE;
    }
}
