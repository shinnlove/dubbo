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
package org.apache.dubbo.metrics.model.key;

import org.apache.dubbo.common.utils.Assert;

/**
 * 运行指标采集中的包装器。内部持有 {@code level}。
 */
public class TypeWrapper {
    /** 级别。保存 {@link #getLevel} 返回的值。 */
    private final MetricsLevel level;

    private final MetricsKey postType;
    private final MetricsKey finishType;

    /** 错误类型。 */
    private final MetricsKey errorType;

    /**
     * 沿用本类的构造流程，以 {@code level, postType, null, null} 作为委托参数。
     *
     * @param level 级别
     */
    public TypeWrapper(MetricsLevel level, MetricsKey postType) {
        this(level, postType, null, null);
    }

    /**
     * 构造时保存级别、{@code postType}、{@code finishType}。
     *
     * @param level 级别
     * @param errorType 错误类型
     */
    public TypeWrapper(MetricsLevel level, MetricsKey postType, MetricsKey finishType, MetricsKey errorType) {
        this.level = level;
        this.postType = postType;
        this.finishType = finishType;
        this.errorType = errorType;
    }

    /**
     * 读取级别。
     *
     * @return 级别
     */
    public MetricsLevel getLevel() {
        return level;
    }

    /**
     * 返回路径中使用 {@code type.equals(postType) || type.equals(finishType) || type.equals(errorType)} 作为结果。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    public boolean isAssignableFrom(Object type) {
        Assert.notNull(type, "Type can not be null");
        return type.equals(postType) || type.equals(finishType) || type.equals(errorType);
    }
}
