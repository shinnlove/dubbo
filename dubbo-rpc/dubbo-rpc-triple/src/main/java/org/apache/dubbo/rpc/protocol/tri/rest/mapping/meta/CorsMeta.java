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
package org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta;

import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.remoting.http12.HttpMethods;
import org.apache.dubbo.rpc.protocol.tri.rest.cors.CorsUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.apache.dubbo.common.constants.CommonConstants.ANY_VALUE;
import static org.apache.dubbo.common.utils.StringUtils.EMPTY_STRING_ARRAY;

/**
 * 保存REST 请求到处理方法的映射所需的{@code allowedOrigins}、{@code allowedOriginsPatterns}、{@code allowedMethods}。
 * 相关操作从 {@code builder} 进入。
 */
public class CorsMeta {

    /** 保存 {@link #getAllowedOrigins} 返回的值。 */
    private final String[] allowedOrigins;

    /** 保存 {@link #getAllowedOriginsPatterns} 返回的值。 */
    private final Pattern[] allowedOriginsPatterns;

    /** 保存 {@link #getAllowedMethods} 返回的值。 */
    private final String[] allowedMethods;

    /** 保存 {@link #getAllowedHeaders} 返回的值。 */
    private final String[] allowedHeaders;

    /** 保存 {@link #getExposedHeaders} 返回的值。 */
    private final String[] exposedHeaders;

    /** 保存 {@link #getAllowCredentials} 返回的值。 */
    private final Boolean allowCredentials;

    /** 保存 {@link #getMaxAge} 返回的值。 */
    private final Long maxAge;

    /**
     * 构造时保存{@code allowedOrigins}、{@code allowedOriginsPatterns}、{@code allowedMethods}。
     */
    private CorsMeta(
            String[] allowedOrigins,
            Pattern[] allowedOriginsPatterns,
            String[] allowedMethods,
            String[] allowedHeaders,
            String[] exposedHeaders,
            Boolean allowCredentials,
            Long maxAge) {
        this.allowedOrigins = allowedOrigins;
        this.allowedOriginsPatterns = allowedOriginsPatterns;
        this.allowedMethods = allowedMethods;
        this.allowedHeaders = allowedHeaders;
        this.exposedHeaders = exposedHeaders;
        this.allowCredentials = allowCredentials;
        this.maxAge = maxAge;
    }

    /**
     * 新建并返回 {@code Builder}。
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 相关处理委托给 {@code other.applyDefault}。
     *
     * @param source 来源
     * @param other 比较对象
     */
    public static CorsMeta combine(CorsMeta source, CorsMeta other) {
        return source == null || source.isEmpty()
                ? other == null || other.isEmpty() ? null : other.applyDefault()
                : source.combine(other).applyDefault();
    }

    /**
     * 返回字段 {@code allowedOrigins}。
     */
    public String[] getAllowedOrigins() {
        return allowedOrigins;
    }

    /**
     * 返回字段 {@code allowedOriginsPatterns}。
     */
    public Pattern[] getAllowedOriginsPatterns() {
        return allowedOriginsPatterns;
    }

    /**
     * 返回字段 {@code allowedMethods}。
     */
    public String[] getAllowedMethods() {
        return allowedMethods;
    }

    /**
     * 返回字段 {@code allowedHeaders}。
     */
    public String[] getAllowedHeaders() {
        return allowedHeaders;
    }

    /**
     * 返回字段 {@code exposedHeaders}。
     */
    public String[] getExposedHeaders() {
        return exposedHeaders;
    }

    /**
     * 返回字段 {@code allowCredentials}。
     *
     * @return 布尔结果
     */
    public Boolean getAllowCredentials() {
        return allowCredentials;
    }

    /**
     * 返回字段 {@code maxAge}。
     */
    public Long getMaxAge() {
        return maxAge;
    }

    /**
     * 判断空值条件是否成立。
     *
     * @return 条件是否成立
     */
    public boolean isEmpty() {
        return allowedOrigins.length == 0
                && allowedMethods.length == 0
                && allowedHeaders.length == 0
                && exposedHeaders.length == 0
                && allowCredentials == null
                && maxAge == null;
    }

    /**
     * 应用默认。相关处理委托给 {@code HttpMethods.GET.name}。
     */
    public CorsMeta applyDefault() {
        String[] allowedOriginArray = null;
        Pattern[] allowedOriginPatternArray = null;
        if (allowedOrigins.length == 0) {
            allowedOriginArray = new String[] {ANY_VALUE};
            allowedOriginPatternArray = new Pattern[] {null};
        }

        String[] allowedMethodArray = null;
        if (allowedMethods.length == 0) {
            allowedMethodArray =
                    new String[] {HttpMethods.GET.name(), HttpMethods.HEAD.name(), HttpMethods.POST.name()};
        }

        String[] allowedHeaderArray = null;
        if (allowedHeaders.length == 0) {
            allowedHeaderArray = new String[] {ANY_VALUE};
        }

        Long maxAgeValue = null;
        if (maxAge == null) {
            maxAgeValue = 1800L;
        }

        if (allowedOriginArray == null
                && allowedMethodArray == null
                && allowedHeaderArray == null
                && maxAgeValue == null) {
            return this;
        }

        return new CorsMeta(
                allowedOriginArray == null ? allowedOrigins : allowedOriginArray,
                allowedOriginPatternArray == null ? allowedOriginsPatterns : allowedOriginPatternArray,
                allowedMethodArray == null ? allowedMethods : allowedMethodArray,
                allowedHeaderArray == null ? allowedHeaders : allowedHeaderArray,
                exposedHeaders,
                allowCredentials,
                maxAgeValue);
    }

    /**
     * {@code other == null || other.isEmpty()} 成立时返回 {@code this}。
     * 内部调用 {@link #merge}。
     *
     * @param other 比较对象
     */
    public CorsMeta combine(CorsMeta other) {
        if (other == null || other.isEmpty()) {
            return this;
        }
        return new CorsMeta(
                combine(allowedOrigins, other.allowedOrigins),
                merge(allowedOriginsPatterns, other.allowedOriginsPatterns).toArray(new Pattern[0]),
                combine(allowedMethods, other.allowedMethods),
                combine(allowedHeaders, other.allowedHeaders),
                combine(exposedHeaders, other.exposedHeaders),
                other.allowCredentials == null ? allowCredentials : other.allowCredentials,
                other.maxAge == null ? maxAge : other.maxAge);
    }

    /**
     * {@code other.length == 0} 成立时返回 {@code source}。内部调用 {@link #merge}。
     *
     * Merge two arrays of CORS config values, the other array having higher priority.
     *
     * @param source 来源
     * @param other 比较对象
     */
    private static String[] combine(String[] source, String[] other) {
        if (other.length == 0) {
            return source;
        }
        if (source.length == 0 || source[0].equals(ANY_VALUE) || other[0].equals(ANY_VALUE)) {
            return other;
        }
        return merge(source, other).toArray(EMPTY_STRING_ARRAY);
    }

    /**
     * {@code size == 0} 成立时返回 {@code Collections.emptySet()}。
     *
     * @param source 来源
     * @param other 比较对象
     */
    private static <T> Set<T> merge(T[] source, T[] other) {
        int size = source.length + other.length;
        if (size == 0) {
            return Collections.emptySet();
        }
        Set<T> merged = CollectionUtils.newLinkedHashSet(size);
        Collections.addAll(merged, source);
        Collections.addAll(merged, other);
        return merged;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "CorsMeta{"
                + "allowedOrigins=" + Arrays.toString(allowedOrigins)
                + ", allowedOriginsPatterns=" + Arrays.toString(allowedOriginsPatterns)
                + ", allowedMethods=" + Arrays.toString(allowedMethods)
                + ", allowedHeaders=" + Arrays.toString(allowedHeaders)
                + ", exposedHeaders=" + Arrays.toString(exposedHeaders)
                + ", allowCredentials=" + allowCredentials
                + ", maxAge=" + maxAge
                + '}';
    }

    /**
     * REST 请求到处理方法的映射中的构建器。处理入口为 {@code build}。
     */
    public static final class Builder {

        private static final Pattern PORTS_PATTERN = Pattern.compile("(.*):\\[(\\*|\\d+(,\\d+)*)]");

        /** 在 {@link #build} 中通过 {@code size} 访问的 {@code Set}。 */
        private final Set<String> allowedOrigins = new LinkedHashSet<>();

        /** 在 {@link #build} 中通过 {@code toArray} 访问的 {@code Set}。 */
        private final Set<String> allowedMethods = new LinkedHashSet<>();

        /** 在 {@link #build} 中通过 {@code toArray} 访问的 {@code Set}。 */
        private final Set<String> allowedHeaders = new LinkedHashSet<>();

        /** 在 {@link #build} 中通过 {@code toArray} 访问的 {@code Set}。 */
        private final Set<String> exposedHeaders = new LinkedHashSet<>();

        /** 由 {@code allowCredentials} 更新的状态。 */
        private Boolean allowCredentials;

        private Long maxAge;

        /**
         * 其中添加多个值的步骤交给 {@link #addValues}。
         */
        public Builder allowedOrigins(String... origins) {
            addValues(allowedOrigins, CorsUtils::formatOrigin, origins);
            return this;
        }

        /**
         * 其中添加多个值的步骤交给 {@link #addValues}。
         *
         * @param methods 方法集合
         */
        public Builder allowedMethods(String... methods) {
            addValues(allowedMethods, v -> v.trim().toUpperCase(), methods);
            return this;
        }

        /**
         * 其中添加多个值的步骤交给 {@link #addValues}。
         *
         * @param headers 首部集合
         */
        public Builder allowedHeaders(String... headers) {
            addValues(allowedHeaders, String::trim, headers);
            return this;
        }

        /**
         * 其中添加多个值的步骤交给 {@link #addValues}。
         *
         * @param headers 首部集合
         */
        public Builder exposedHeaders(String... headers) {
            addValues(exposedHeaders, String::trim, headers);
            return this;
        }

        /**
         * 添加多个值。{@code values == null || set.contains(ANY_VALUE)} 成立时直接结束处理。
         *
         * @param set 集合
         * @param values 多个值
         */
        private static void addValues(Set<String> set, Function<String, String> fn, String... values) {
            if (values == null || set.contains(ANY_VALUE)) {
                return;
            }
            for (String value : values) {
                if (StringUtils.isNotEmpty(value)) {
                    value = fn.apply(value);
                    if (value.isEmpty()) {
                        continue;
                    }
                    if (ANY_VALUE.equals(value)) {
                        set.clear();
                        set.add(ANY_VALUE);
                        return;
                    }
                    set.add(value);
                }
            }
        }

        /**
         * 初始化模式。相关处理委托给 {@code PORTS_PATTERN.matcher}。
         *
         * @param patternValue 模式值
         */
        private static Pattern initPattern(String patternValue) {
            String ports = null;
            Matcher matcher = PORTS_PATTERN.matcher(patternValue);
            if (matcher.matches()) {
                patternValue = matcher.group(1);
                ports = matcher.group(2);
            }
            patternValue = "\\Q" + patternValue + "\\E";
            patternValue = patternValue.replace("*", "\\E.*\\Q");
            if (ports != null) {
                patternValue += (ANY_VALUE.equals(ports) ? "(:\\d+)?" : ":(" + ports.replace(',', '|') + ")");
            }
            return Pattern.compile(patternValue);
        }

        /**
         * 将 {@code allowCredentials} 保存到字段 {@code allowCredentials}。返回当前对象以便连续配置。
         */
        public Builder allowCredentials(Boolean allowCredentials) {
            this.allowCredentials = allowCredentials;
            return this;
        }

        /**
         * 返回路径中使用 {@code this} 作为结果。
         */
        public Builder allowCredentials(String allowCredentials) {
            if ("true".equals(allowCredentials)) {
                this.allowCredentials = true;
            } else if ("false".equals(allowCredentials)) {
                this.allowCredentials = false;
            }
            return this;
        }

        /**
         * 返回路径中使用 {@code this} 作为结果。
         */
        public Builder maxAge(Long maxAge) {
            if (maxAge != null && maxAge > -1) {
                this.maxAge = maxAge;
            }
            return this;
        }

        /**
         * 其中初始化模式的步骤交给 {@link #initPattern}。
         */
        public CorsMeta build() {
            int len = allowedOrigins.size();
            String[] origins = new String[len];
            List<Pattern> originsPatterns = new ArrayList<>(len);
            int i = 0;
            for (String origin : allowedOrigins) {
                origins[i++] = origin;
                if (ANY_VALUE.equals(origin)) {
                    continue;
                }
                originsPatterns.add(initPattern(origin));
            }
            return new CorsMeta(
                    origins,
                    originsPatterns.toArray(new Pattern[0]),
                    allowedMethods.toArray(EMPTY_STRING_ARRAY),
                    allowedHeaders.toArray(EMPTY_STRING_ARRAY),
                    exposedHeaders.toArray(EMPTY_STRING_ARRAY),
                    allowCredentials,
                    maxAge);
        }
    }
}
