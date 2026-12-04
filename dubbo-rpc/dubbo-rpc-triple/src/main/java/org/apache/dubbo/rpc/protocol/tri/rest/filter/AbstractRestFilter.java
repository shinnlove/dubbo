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
package org.apache.dubbo.rpc.protocol.tri.rest.filter;

import org.apache.dubbo.common.utils.ArrayUtils;
import org.apache.dubbo.rpc.protocol.tri.rest.util.RestUtils;

import java.util.Arrays;

/**
 * Triple 协议调用中的过滤器。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.filter.RestFilter} 的约定。
 */
public abstract class AbstractRestFilter<E> implements RestFilter {

    /** 扩展。 */
    protected final E extension;

    /**
     * 构造时保存扩展。
     *
     * @param extension 扩展
     */
    public AbstractRestFilter(E extension) {
        this.extension = extension;
    }

    /**
     * 读取优先级。结果取自 {@code RestUtils.getPriority(extension)}。
     *
     * @see org.apache.dubbo.common.lang.Prioritized#getPriority
     */
    @Override
    public int getPriority() {
        return RestUtils.getPriority(extension);
    }

    /**
     * 结果取自 {@code RestUtils.getPattens(extension)}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.filter.RestExtension#getPatterns
     */
    @Override
    public String[] getPatterns() {
        return RestUtils.getPattens(extension);
    }

    /**
     * 转换为字符串。其中读取优先级的步骤交给 {@link #getPriority}。
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("RestFilter{extension=");
        sb.append(extension);
        int priority = getPriority();
        if (priority != 0) {
            sb.append(", priority=").append(priority);
        }
        String[] patterns = getPatterns();
        if (ArrayUtils.isNotEmpty(patterns)) {
            sb.append(", patterns=").append(Arrays.toString(patterns));
        }
        return sb.append('}').toString();
    }
}
