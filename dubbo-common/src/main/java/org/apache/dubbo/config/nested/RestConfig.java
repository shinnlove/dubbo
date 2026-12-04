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
package org.apache.dubbo.config.nested;

import org.apache.dubbo.config.support.Nested;
import org.apache.dubbo.config.support.Parameter;

import java.io.Serializable;
import java.util.Map;

/**
 * Dubbo 配置中的 {@code RestConfig}。承接 {@code Serializable} 的约定。
 *
 * Configuration for triple rest protocol.
 */
public class RestConfig implements Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -8068568976367034755L;

    public static final boolean DEFAULT_TRAILING_SLASH_MATCH = true;
    public static final boolean DEFAULT_SUFFIX_PATTERN_MATCH = true;
    public static final boolean DEFAULT_CASE_SENSITIVE_MATCH = true;

    /** 字符串常量，取值为 {@code "format"}。 */
    public static final String DEFAULT_FORMAT_PARAMETER_NAME = "format";

    /**
     * 启用标志。由 {@link #setEnabled} 更新，{@link #getEnabled} 读取。
     *
     * Whether to enable rest support
     * <p>The default value is 'true'.
     */
    private Boolean enabled;

    /**
     * 启用开关默认映射。
     * 由 {@link #setEnableDefaultMapping} 更新，{@link #getEnableDefaultMapping} 读取。
     *
     *  Whether to enable the default mapping '/{interfaceName}/{methodName}'.
     * <p>The default value is 'true'.
     */
    private Boolean enableDefaultMapping;

    /**
     * 由 {@link #setTrailingSlashMatch} 更新，{@link #getTrailingSlashMatch} 读取。
     *
     * Whether path matching should be match paths with a trailing slash.
     * If enabled, a method mapped to "/users" also matches to "/users/".
     * <p>The default value is {@code true}.
     */
    private Boolean trailingSlashMatch;

    /**
     * 后缀模式匹配。
     * 由 {@link #setSuffixPatternMatch} 更新，{@link #getSuffixPatternMatch} 读取。
     *
     * Whether path matching uses suffix pattern matching (".*").
     * If enabled, a method mapped to "/users" also matches to "/users.*".
     * <p>This also enables suffix content negotiation, with the media-type
     * inferred from the URL suffix, e.g., ".json" for "application/json".
     * <p>The default value is {@code true}.
     */
    private Boolean suffixPatternMatch;

    /**
     * 由 {@link #setCaseSensitiveMatch} 更新，{@link #getCaseSensitiveMatch} 读取。
     *
     * Whether path matching should be case-sensitive.
     * If enabled, a method mapped to "/users" won't match to "/Users/".
     * <p>The default value is {@code true}.
     */
    private Boolean caseSensitiveMatch;

    /**
     * 由 {@link #setFormatParameterName} 更新，{@link #getFormatParameterName} 读取。
     *
     * The parameter name that can be used to specify the response format.
     * <p>The default value is 'format'.
     */
    private String formatParameterName;

    /**
     * JSON框架。由 {@link #setJsonFramework} 更新，{@link #getJsonFramework} 读取。
     *
     * The json framework to use, make sure that dependencies are imported.
     */
    private String jsonFramework;

    /**
     * 由 {@link #setDisallowedContentTypes} 更新，{@link #getDisallowedContentTypes} 读取。
     *
     * The disallowed content-types.
     */
    private String[] disallowedContentTypes;

    /**
     * 由 {@link #setCors} 更新，{@link #getCors} 读取。
     *
     *  The cors configuration.
     */
    @Nested
    private CorsConfig cors;

    /**
     * OpenAPI。由 {@link #setOpenapi} 更新，{@link #getOpenapi} 读取。
     *
     * The openapi configuration.
     */
    @Nested
    private OpenAPIConfig openapi;

    /**
     * 由 {@link #setMcp} 更新，{@link #getMcp} 读取。
     *
     * The Mcp configuration.
     */
    @Nested
    private McpConfig mcp;

    /**
     * {@code openapis}的索引，映射类型为 {@code Map<String, OpenAPIConfig>}。
     *
     * Multiple configurations for openapi.
     */
    private Map<String, OpenAPIConfig> openapis;

    /**
     * 读取启用标志。
     *
     * @return 启用标志
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置启用标志。
     *
     * @param enabled 启用标志
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 读取启用开关默认映射。
     *
     * @return 启用开关默认映射
     */
    public Boolean getEnableDefaultMapping() {
        return enableDefaultMapping;
    }

    /**
     * 设置启用开关默认映射。
     *
     * @param enableDefaultMapping 启用开关默认映射
     */
    public void setEnableDefaultMapping(Boolean enableDefaultMapping) {
        this.enableDefaultMapping = enableDefaultMapping;
    }

    /**
     * 返回字段 {@code trailingSlashMatch}。
     *
     * @return 布尔结果
     */
    public Boolean getTrailingSlashMatch() {
        return trailingSlashMatch;
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code trailingSlashMatch == null ? DEFAULT_TRAILING_SLASH_MATCH : trailingSlashMatch}。
     *
     * @return 条件是否成立
     */
    @Parameter(excluded = true)
    public boolean getTrailingSlashMatchOrDefault() {
        return trailingSlashMatch == null ? DEFAULT_TRAILING_SLASH_MATCH : trailingSlashMatch;
    }

    /**
     * 将 {@code trailingSlashMatch} 保存到字段 {@code trailingSlashMatch}。
     */
    public void setTrailingSlashMatch(Boolean trailingSlashMatch) {
        this.trailingSlashMatch = trailingSlashMatch;
    }

    /**
     * 读取后缀模式匹配。
     *
     * @return 后缀模式匹配
     */
    public Boolean getSuffixPatternMatch() {
        return suffixPatternMatch;
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code suffixPatternMatch == null ? DEFAULT_SUFFIX_PATTERN_MATCH : suffixPatternMatch}。
     *
     * @return 条件是否成立
     */
    @Parameter(excluded = true)
    public boolean getSuffixPatternMatchOrDefault() {
        return suffixPatternMatch == null ? DEFAULT_SUFFIX_PATTERN_MATCH : suffixPatternMatch;
    }

    /**
     * 设置后缀模式匹配。
     *
     * @param suffixPatternMatch 后缀模式匹配
     */
    public void setSuffixPatternMatch(Boolean suffixPatternMatch) {
        this.suffixPatternMatch = suffixPatternMatch;
    }

    /**
     * 返回字段 {@code caseSensitiveMatch}。
     *
     * @return 布尔结果
     */
    public Boolean getCaseSensitiveMatch() {
        return caseSensitiveMatch;
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code caseSensitiveMatch == null ? DEFAULT_CASE_SENSITIVE_MATCH : caseSensitiveMatch}。
     *
     * @return 条件是否成立
     */
    @Parameter(excluded = true)
    public boolean getCaseSensitiveMatchOrDefault() {
        return caseSensitiveMatch == null ? DEFAULT_CASE_SENSITIVE_MATCH : caseSensitiveMatch;
    }

    /**
     * 将 {@code caseSensitiveMatch} 保存到字段 {@code caseSensitiveMatch}。
     */
    public void setCaseSensitiveMatch(Boolean caseSensitiveMatch) {
        this.caseSensitiveMatch = caseSensitiveMatch;
    }

    /**
     * 返回字段 {@code formatParameterName}。
     */
    public String getFormatParameterName() {
        return formatParameterName;
    }

    @Parameter(excluded = true)
    public String getFormatParameterNameOrDefault() {
        return formatParameterName == null ? DEFAULT_FORMAT_PARAMETER_NAME : formatParameterName;
    }

    /**
     * 将 {@code formatParameterName} 保存到字段 {@code formatParameterName}。
     */
    public void setFormatParameterName(String formatParameterName) {
        this.formatParameterName = formatParameterName;
    }

    /**
     * 读取JSON框架。
     *
     * @return JSON框架
     */
    public String getJsonFramework() {
        return jsonFramework;
    }

    /**
     * 设置JSON框架。
     *
     * @param jsonFramework JSON框架
     */
    public void setJsonFramework(String jsonFramework) {
        this.jsonFramework = jsonFramework;
    }

    /**
     * 返回字段 {@code disallowedContentTypes}。
     */
    public String[] getDisallowedContentTypes() {
        return disallowedContentTypes;
    }

    /**
     * 将 {@code disallowedContentTypes} 保存到字段 {@code disallowedContentTypes}。
     */
    public void setDisallowedContentTypes(String[] disallowedContentTypes) {
        this.disallowedContentTypes = disallowedContentTypes;
    }

    /**
     * 返回字段 {@code cors}。
     */
    public CorsConfig getCors() {
        return cors;
    }

    /**
     * 返回路径中使用 {@code cors} 作为结果。
     */
    @Parameter(excluded = true)
    public CorsConfig getCorsOrDefault() {
        if (cors == null) {
            cors = new CorsConfig();
        }
        return cors;
    }

    /**
     * 将 {@code cors} 保存到字段 {@code cors}。
     */
    public void setCors(CorsConfig cors) {
        this.cors = cors;
    }

    /**
     * 读取OpenAPI。
     *
     * @return OpenAPI
     */
    @Parameter(excluded = true)
    public OpenAPIConfig getOpenapi() {
        return openapi;
    }

    /**
     * 设置OpenAPI。
     *
     * @param openapi OpenAPI
     */
    @Parameter(attribute = false)
    public void setOpenapi(OpenAPIConfig openapi) {
        this.openapi = openapi;
    }

    /**
     * 返回字段 {@code mcp}。
     */
    @Parameter(excluded = true)
    public McpConfig getMcp() {
        return mcp;
    }

    /**
     * 将 {@code mcp} 保存到字段 {@code mcp}。
     */
    @Parameter(attribute = false)
    public void setMcp(McpConfig mcp) {
        this.mcp = mcp;
    }

    /**
     * 返回字段 {@code openapis}。
     */
    @Parameter(excluded = true)
    public Map<String, OpenAPIConfig> getOpenapis() {
        return openapis;
    }

    /**
     * 将 {@code openapis} 保存到字段 {@code openapis}。
     */
    @Parameter(attribute = false)
    public void setOpenapis(Map<String, OpenAPIConfig> openapis) {
        this.openapis = openapis;
    }
}
