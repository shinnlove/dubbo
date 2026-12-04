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
package org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition;

import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.rpc.protocol.tri.rest.RestConstants;
import org.apache.dubbo.rpc.protocol.tri.rest.util.PathUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * REST 请求到处理方法的映射中的 {@code PathCondition}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition} 的约定。
 */
public final class PathCondition implements Condition<PathCondition, HttpRequest> {

    /** 上下文路径。 */
    private final String contextPath;

    /** 在 {@link #combine} 中通过 {@code isEmpty} 访问的 {@code Set}。 */
    private final Set<String> paths;

    /** 保存 {@link #getExpressions} 返回的值。 */
    private List<PathExpression> expressions;

    /**
     * 构造时保存上下文路径。
     *
     * @param contextPath 上下文路径
     */
    public PathCondition(String contextPath, String... paths) {
        this.contextPath = contextPath;
        this.paths = new LinkedHashSet<>(Arrays.asList(paths));
    }

    /**
     * 构造时保存上下文路径、{@code paths}。
     *
     * @param contextPath 上下文路径
     */
    private PathCondition(String contextPath, Set<String> paths) {
        this.contextPath = contextPath;
        this.paths = paths;
    }

    /**
     * 使用路径 创建 {@code PathCondition}。
     *
     * @param path 路径
     */
    public PathCondition(PathExpression path) {
        contextPath = null;
        paths = Collections.singleton(path.getPath());
        expressions = Collections.singletonList(path);
    }

    /**
     * 通过 {@code expressions} 追加条目。
     */
    public List<PathExpression> getExpressions() {
        List<PathExpression> expressions = this.expressions;
        if (expressions == null) {
            expressions = new ArrayList<>();
            for (String path : paths) {
                expressions.add(PathExpression.parse(PathUtils.normalize(contextPath, path)));
            }
            this.expressions = expressions;
        }
        return expressions;
    }

    /**
     * 通过 {@code result} 追加条目。
     *
     * @param other 比较对象
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition#combine
     */
    @Override
    public PathCondition combine(PathCondition other) {
        Set<String> result = new LinkedHashSet<>();
        if (paths.isEmpty()) {
            if (other.paths.isEmpty()) {
                result.add(StringUtils.EMPTY_STRING);
            } else {
                result.addAll(other.paths);
            }
        } else {
            if (other.paths.isEmpty()) {
                result.addAll(paths);
            } else {
                for (String left : paths) {
                    for (String right : other.paths) {
                        result.add(PathUtils.combine(left, right));
                    }
                }
            }
        }
        return new PathCondition(contextPath, result);
    }

    /**
     * 内部调用 {@link #getExpressions}。
     *
     * @param request 请求
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition#match
     */
    @Override
    public PathCondition match(HttpRequest request) {
        List<PathExpression> matches = null;
        String path = request.rawPath();
        List<PathExpression> expressions = getExpressions();
        for (int i = 0, size = expressions.size(); i < size; i++) {
            PathExpression expression = expressions.get(i);
            Map<String, String> variables = expression.match(path);
            if (variables != null) {
                if (matches == null) {
                    matches = new ArrayList<>();
                }
                matches.add(expression);
            }
        }
        if (matches != null) {
            if (matches.size() > 1) {
                Collections.sort(matches);
            }
            Set<String> result = CollectionUtils.newLinkedHashSet(matches.size());
            for (int i = 0, size = matches.size(); i < size; i++) {
                result.add(matches.get(i).getPath());
            }
            return new PathCondition(contextPath, result);
        }
        return null;
    }

    /**
     * 按本类型的自然顺序与另一对象比较。{@code it.hasNext()} 成立时返回 {@code -1}。
     *
     * @param other 比较对象
     * @param request 请求
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition#compareTo
     */
    @Override
    public int compareTo(PathCondition other, HttpRequest request) {
        String lookupPath = request.attribute(RestConstants.PATH_ATTRIBUTE);
        Iterator<PathExpression> it = getExpressions().iterator();
        Iterator<PathExpression> oit = other.getExpressions().iterator();
        while (it.hasNext() && oit.hasNext()) {
            int result = it.next().compareTo(oit.next(), lookupPath);
            if (result != 0) {
                return result;
            }
        }
        if (it.hasNext()) {
            return -1;
        }
        if (oit.hasNext()) {
            return 1;
        }
        return 0;
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     */
    @Override
    public int hashCode() {
        return 31 * paths.hashCode() + contextPath.hashCode();
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == obj} 成立时返回 {@code true}。
     *
     * @param obj 对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || obj.getClass() != PathCondition.class) {
            return false;
        }
        PathCondition other = (PathCondition) obj;
        return paths.equals(other.paths) && Objects.equals(contextPath, other.contextPath);
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "PathCondition{paths=" + paths + '}';
    }
}
