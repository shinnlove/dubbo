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

import org.apache.dubbo.rpc.protocol.tri.rest.Messages;
import org.apache.dubbo.rpc.protocol.tri.rest.PathParserException;
import org.apache.dubbo.rpc.protocol.tri.rest.util.KeyString;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 保存REST 请求到处理方法的映射所需的类型、值、{@code variables}。
 */
public final class PathSegment implements Comparable<PathSegment> {

    /** 类型。由 {@link #setType} 更新，{@link #getType} 读取。 */
    private Type type;

    /** 值。由 {@link #setValue} 更新，{@link #getValue} 读取。 */
    private String value;

    /** 由 {@link #setVariables} 更新，{@link #getVariables} 读取。 */
    private List<String> variables;

    /** 模式。保存 {@link #getPattern} 返回的值。 */
    private Pattern pattern;

    /** 键值。 */
    private KeyString keyValue;

    /**
     * 构造时保存类型、值。
     *
     * @param type 类型
     * @param value 值
     */
    public PathSegment(Type type, String value) {
        this.type = type;
        this.value = value;
    }

    /**
     * 构造时保存类型、值。
     *
     * @param type 类型
     * @param value 值
     */
    public PathSegment(Type type, String value, String variable) {
        this.type = type;
        this.value = value;
        addVariable(variable);
    }

    /**
     * 新建并返回 {@code PathSegment}。
     *
     * @param value 值
     */
    public static PathSegment literal(String value) {
        return new PathSegment(Type.LITERAL, value);
    }

    /**
     * 读取类型。
     *
     * @return 类型
     */
    public Type getType() {
        return type;
    }

    /**
     * 设置类型。
     *
     * @param type 类型
     */
    public void setType(Type type) {
        this.type = type;
    }

    /**
     * 读取值。
     *
     * @return 值
     */
    public String getValue() {
        return value;
    }

    /**
     * 设置值。
     *
     * @param value 值
     */
    public void setValue(String value) {
        this.value = value;
    }

    /**
     * 返回字段 {@code variables}。
     */
    public List<String> getVariables() {
        return variables;
    }

    /**
     * 将 {@code variables} 保存到字段 {@code variables}。
     */
    public void setVariables(List<String> variables) {
        this.variables = variables;
    }

    /**
     * 结果取自 {@code variables.get(0)}。
     */
    public String getVariable() {
        return variables.get(0);
    }

    /**
     * 通过 {@code variables} 追加条目。
     */
    public void addVariable(String variable) {
        if (variables == null) {
            variables = new ArrayList<>();
        } else if (variables.contains(variable)) {
            throw new PathParserException(Messages.DUPLICATE_CAPTURE_VARIABLE, variable);
        }
        variables.add(variable);
    }

    /**
     * 读取模式。其中初始化模式的步骤交给 {@link #initPattern}。
     *
     * @return 模式
     */
    public Pattern getPattern() {
        if (pattern == null) {
            initPattern();
        }
        return pattern;
    }

    /**
     * 初始化模式。其中判断模式条件是否成立的步骤交给 {@link #isPattern}。
     */
    public void initPattern() {
        if (isPattern()) {
            pattern = Pattern.compile(value);
        }
    }

    /**
     * 判断模式条件是否成立。
     * 判定条件为 {@code type == Type.PATTERN || type == Type.PATTERN_MULTI}。
     *
     * @return 条件是否成立
     */
    public boolean isPattern() {
        return type == Type.PATTERN || type == Type.PATTERN_MULTI;
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code type == Type.WILDCARD_TAIL || type == Type.PATTERN_MULTI}。
     *
     * @return 条件是否成立
     */
    public boolean isTailMatching() {
        return type == Type.WILDCARD_TAIL || type == Type.PATTERN_MULTI;
    }

    /**
     * 内部调用 {@link #getVariable}。
     *
     * @param path 路径
     * @param start 启动
     * @return 条件是否成立
     */
    public boolean match(KeyString path, int start, int end, Map<String, String> variableMap) {
        switch (type) {
            case SLASH:
            case LITERAL:
                if (keyValue == null) {
                    keyValue = new KeyString(value);
                }
                return path.regionMatches(start, keyValue);
            case WILDCARD_TAIL:
                if (variables != null) {
                    variableMap.put(getVariable(), path.toString(start));
                }
                return true;
            case VARIABLE:
                if (variables != null) {
                    variableMap.put(getVariable(), path.toString(start, end));
                }
                return true;
            case PATTERN:
                return matchPattern(path.toString(start, end), variableMap);
            case PATTERN_MULTI:
                return matchPattern(path.toString(start), variableMap);
            default:
                return false;
        }
    }

    /**
     * 检查当前状态。判定条件为 {@code match(new KeyString(path), start, end, variableMap)}。
     *
     * @param path 路径
     * @param start 启动
     * @return 条件是否成立
     */
    public boolean match(String path, int start, int end, Map<String, String> variableMap) {
        return match(new KeyString(path), start, end, variableMap);
    }

    /**
     * 匹配模式。其中读取模式的步骤交给 {@link #getPattern}。
     *
     * @param path 路径
     * @return 条件是否成立
     */
    private boolean matchPattern(String path, Map<String, String> variableMap) {
        Matcher matcher = getPattern().matcher(path);
        if (matcher.matches()) {
            if (variables == null) {
                return true;
            }
            for (int i = 0, size = variables.size(); i < size; i++) {
                String variable = variables.get(i);
                variableMap.put(variable, matcher.group(variable));
            }
            return true;
        }
        return false;
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code type.ordinal() | (value == null ? 0 : value.hashCode() << 3)}。
     */
    @Override
    public int hashCode() {
        return type.ordinal() | (value == null ? 0 : value.hashCode() << 3);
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
        if (obj == null || obj.getClass() != PathSegment.class) {
            return false;
        }
        PathSegment that = (PathSegment) obj;
        return type == that.type && value.equals(that.value);
    }

    /**
     * 转换为字符串。相关处理委托给 {@code sb.append}。
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{type=");
        sb.append(type);
        if (value != null) {
            sb.append(", value=").append(value);
        }
        if (variables != null) {
            sb.append(", variables=").append(variables);
        }
        sb.append('}');
        return sb.toString();
    }

    /**
     * 按本类型的自然顺序与另一对象比较。相关处理委托给 {@code type.score}。
     *
     * @param other 比较对象
     */
    @Override
    public int compareTo(PathSegment other) {
        if (type != other.type) {
            int comparison = type.score() - other.type.score;
            if (comparison != 0) {
                return comparison;
            }
        }
        int size = variables == null ? 99 : variables.size();
        int otherSize = other.variables == null ? 99 : other.variables.size();
        return size - otherSize;
    }

    /**
     * REST 请求到处理方法的映射使用的枚举。
     * 可选值包括 {@code SLASH}、{@code LITERAL}、{@code WILDCARD}、{@code WILDCARD_TAIL}。
     */
    public enum Type {
        /**
         * A slash segment, transient type used for parsing.
         * will not be present in the PathExpression
         * E.g.: '/'
         */
        SLASH,
        /**
         * A literal segment.
         * E.g.: 'foo'
         */
        LITERAL(1),
        /**
         * A wildcard segment.
         * E.g.: 't?st*uv'
         */
        WILDCARD,
        /**
         * A wildcard matching suffix.
         * Transient type used for parsing, will not be present in the PathExpression
         * E.g.: '/foo/**' or '/**' or '/{*bar}'
         */
        WILDCARD_TAIL,
        /**
         * A template variable segment.
         * E.g.: '{foo}' or '/foo/&ast;/bar'
         */
        VARIABLE(10),
        /**
         * A regex variable matching single segment.
         * E.g.: '{foo:\d+}'
         */
        PATTERN(100),
        /**
         * A regex variable matching multiple segments.
         * E.g.: '{foo:.*}'
         */
        PATTERN_MULTI(200);

        /** 保存 {@link #score} 返回的值。 */
        private final int score;

        /**
         * 构造时保存{@code score}。
         */
        Type(int score) {
            this.score = score;
        }

        /**
         * 初始化 {@code Type}。
         */
        Type() {
            score = 10000;
        }

        /**
         * 返回字段 {@code score}。
         */
        public int score() {
            return score;
        }
    }
}
