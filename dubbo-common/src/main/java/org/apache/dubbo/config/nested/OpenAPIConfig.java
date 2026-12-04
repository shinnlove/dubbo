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

import java.io.Serializable;
import java.util.Map;

/**
 * Dubbo 配置中的 {@code OpenAPIConfig}。承接 {@code Serializable} 的约定。
 */
public class OpenAPIConfig implements Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 6943417456345001947L;

    /**
     * 启用标志。由 {@link #setEnabled} 更新，{@link #getEnabled} 读取。
     *
     * Whether to enable OpenAPI support
     * <p>The default value is 'true'.
     */
    private Boolean enabled;

    /**
     * 缓存。由 {@link #setCache} 更新，{@link #getCache} 读取。
     *
     * Whether to cache the OpenAPI document.
     * <p>The default value is 'true'.
     */
    private Boolean cache;

    /**
     * 路径。由 {@link #setPath} 更新，{@link #getPath} 读取。
     *
     * The HTTP path where OpenAPI will be registered.
     * <p>The default value is '/dubbo/openapi'.
     */
    private String path;

    /**
     * 由 {@link #setInfoTitle} 更新，{@link #getInfoTitle} 读取。
     *
     * The title of the OpenAPI information.
     */
    private String infoTitle;

    /**
     * 信息描述。由 {@link #setInfoDescription} 更新，{@link #getInfoDescription} 读取。
     *
     * A brief description of the OpenAPI information.
     */
    private String infoDescription;

    /**
     * 信息版本。由 {@link #setInfoVersion} 更新，{@link #getInfoVersion} 读取。
     *
     * The version number of the OpenAPI information.
     */
    private String infoVersion;

    /**
     * 由 {@link #setInfoContactName} 更新，{@link #getInfoContactName} 读取。
     *
     * The name of the contact.
     */
    private String infoContactName;

    /**
     * 由 {@link #setInfoContactUrl} 更新，{@link #getInfoContactUrl} 读取。
     *
     * The url of the contact.
     */
    private String infoContactUrl;

    /**
     * 由 {@link #setInfoContactEmail} 更新，{@link #getInfoContactEmail} 读取。
     *
     * The email address of the contact.
     */
    private String infoContactEmail;

    /**
     * 由 {@link #setExternalDocsDescription} 更新，{@link #getExternalDocsDescription} 读取。
     *
     * A description of the external documentation.
     */
    private String externalDocsDescription;

    /**
     * 由 {@link #setExternalDocsUrl} 更新，{@link #getExternalDocsUrl} 读取。
     *
     * The URL of the external documentation.
     */
    private String externalDocsUrl;

    /**
     * 由 {@link #setServers} 更新，{@link #getServers} 读取。
     *
     * A list of servers.
     */
    private String[] servers;

    /**
     * 由 {@link #setSecurityScheme} 更新，{@link #getSecurityScheme} 读取。
     *
     * The security scheme.
     */
    private String securityScheme;

    /**
     * 由 {@link #setSecurity} 更新，{@link #getSecurity} 读取。
     *
     * The security.
     */
    private String security;

    /**
     * 由 {@link #setNameStrategy} 更新，{@link #getNameStrategy} 读取。
     *
     * The strategy used to generate operation id and schema name.
     */
    private String nameStrategy;

    /**
     * 由 {@link #setDefaultConsumesMediaTypes} 更新，{@link #getDefaultConsumesMediaTypes} 读取。
     *
     * The default media types that are consumed.
     */
    private String[] defaultConsumesMediaTypes;

    /**
     * 由 {@link #setDefaultProducesMediaTypes} 更新，{@link #getDefaultProducesMediaTypes} 读取。
     *
     * The default media types that are produced.
     */
    private String[] defaultProducesMediaTypes;

    /**
     * 默认HTTP方法集合。
     * 由 {@link #setDefaultHttpMethods} 更新，{@link #getDefaultHttpMethods} 读取。
     *
     * The default HTTP methods are used.
     */
    private String[] defaultHttpMethods;

    /**
     * 由 {@link #setDefaultHttpStatusCodes} 更新，{@link #getDefaultHttpStatusCodes} 读取。
     *
     * The default HTTP status codes are returned.
     */
    private String[] defaultHttpStatusCodes;

    /**
     * 由 {@link #setSchemaFlatten} 更新，{@link #getSchemaFlatten} 读取。
     *
     * Whether to flatten the inherited fields from the parent class into the schema.
     * <p>The default value is {@code false}.
     */
    private Boolean schemaFlatten;

    /**
     * 由 {@link #setSchemaClassExcludes} 更新，{@link #getSchemaClassExcludes} 读取。
     *
     * Specifies the classes to be excluded from schema generation.
     * <p>For example:
     * <ul>
     *     <li>com.example.MyClass - Exclude the MyClass class.</li>
     *     <li>com.example. - Exclude all classes in the com.example package.</li>
     *     <li>!com.example.exclude. - Exclude all classes except those in the com.example.exclude package.</li>
     * </ul>
     * Note that the package name should end with a dot (.) or an exclamation mark (!) to indicate the exclusion scope.
     * <p>Multiple classes or package names can be separated by commas, for
     * example: com.example.MyClass,com.example.,!com.example.exclude
     */
    private String[] schemaClassExcludes;

    /**
     * {@code settings}的索引，映射类型为 {@code Map<String, String>}。
     *
     * The custom settings.
     */
    private Map<String, String> settings;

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
     * 读取缓存。
     *
     * @return 缓存
     */
    public Boolean getCache() {
        return cache;
    }

    /**
     * 设置缓存。
     *
     * @param cache 缓存
     */
    public void setCache(Boolean cache) {
        this.cache = cache;
    }

    /**
     * 读取路径。
     *
     * @return 路径
     */
    public String getPath() {
        return path;
    }

    /**
     * 设置路径。
     *
     * @param path 路径
     */
    public void setPath(String path) {
        this.path = path;
    }

    /**
     * 返回字段 {@code infoTitle}。
     */
    public String getInfoTitle() {
        return infoTitle;
    }

    /**
     * 将 {@code infoTitle} 保存到字段 {@code infoTitle}。
     */
    public void setInfoTitle(String infoTitle) {
        this.infoTitle = infoTitle;
    }

    /**
     * 读取信息描述。
     *
     * @return 信息描述
     */
    public String getInfoDescription() {
        return infoDescription;
    }

    /**
     * 设置信息描述。
     *
     * @param infoDescription 信息描述
     */
    public void setInfoDescription(String infoDescription) {
        this.infoDescription = infoDescription;
    }

    /**
     * 读取信息版本。
     *
     * @return 信息版本
     */
    public String getInfoVersion() {
        return infoVersion;
    }

    /**
     * 设置信息版本。
     *
     * @param infoVersion 信息版本
     */
    public void setInfoVersion(String infoVersion) {
        this.infoVersion = infoVersion;
    }

    /**
     * 返回字段 {@code infoContactName}。
     */
    public String getInfoContactName() {
        return infoContactName;
    }

    /**
     * 将 {@code infoContactName} 保存到字段 {@code infoContactName}。
     */
    public void setInfoContactName(String infoContactName) {
        this.infoContactName = infoContactName;
    }

    /**
     * 返回字段 {@code infoContactUrl}。
     */
    public String getInfoContactUrl() {
        return infoContactUrl;
    }

    /**
     * 将 {@code infoContactUrl} 保存到字段 {@code infoContactUrl}。
     */
    public void setInfoContactUrl(String infoContactUrl) {
        this.infoContactUrl = infoContactUrl;
    }

    /**
     * 返回字段 {@code infoContactEmail}。
     */
    public String getInfoContactEmail() {
        return infoContactEmail;
    }

    /**
     * 将 {@code infoContactEmail} 保存到字段 {@code infoContactEmail}。
     */
    public void setInfoContactEmail(String infoContactEmail) {
        this.infoContactEmail = infoContactEmail;
    }

    /**
     * 返回字段 {@code externalDocsDescription}。
     */
    public String getExternalDocsDescription() {
        return externalDocsDescription;
    }

    /**
     * 将 {@code externalDocsDescription} 保存到字段 {@code externalDocsDescription}。
     */
    public void setExternalDocsDescription(String externalDocsDescription) {
        this.externalDocsDescription = externalDocsDescription;
    }

    /**
     * 返回字段 {@code externalDocsUrl}。
     */
    public String getExternalDocsUrl() {
        return externalDocsUrl;
    }

    /**
     * 将 {@code externalDocsUrl} 保存到字段 {@code externalDocsUrl}。
     */
    public void setExternalDocsUrl(String externalDocsUrl) {
        this.externalDocsUrl = externalDocsUrl;
    }

    /**
     * 返回字段 {@code servers}。
     */
    public String[] getServers() {
        return servers;
    }

    /**
     * 将 {@code servers} 保存到字段 {@code servers}。
     */
    public void setServers(String[] servers) {
        this.servers = servers;
    }

    /**
     * 返回字段 {@code securityScheme}。
     */
    public String getSecurityScheme() {
        return securityScheme;
    }

    /**
     * 将 {@code securityScheme} 保存到字段 {@code securityScheme}。
     */
    public void setSecurityScheme(String securityScheme) {
        this.securityScheme = securityScheme;
    }

    /**
     * 返回字段 {@code security}。
     */
    public String getSecurity() {
        return security;
    }

    /**
     * 将 {@code security} 保存到字段 {@code security}。
     */
    public void setSecurity(String security) {
        this.security = security;
    }

    /**
     * 返回字段 {@code nameStrategy}。
     */
    public String getNameStrategy() {
        return nameStrategy;
    }

    /**
     * 将 {@code nameStrategy} 保存到字段 {@code nameStrategy}。
     */
    public void setNameStrategy(String nameStrategy) {
        this.nameStrategy = nameStrategy;
    }

    /**
     * 返回字段 {@code defaultConsumesMediaTypes}。
     */
    public String[] getDefaultConsumesMediaTypes() {
        return defaultConsumesMediaTypes;
    }

    /**
     * 将 {@code defaultConsumesMediaTypes} 保存到字段 {@code defaultConsumesMediaTypes}。
     */
    public void setDefaultConsumesMediaTypes(String[] defaultConsumesMediaTypes) {
        this.defaultConsumesMediaTypes = defaultConsumesMediaTypes;
    }

    /**
     * 返回字段 {@code defaultProducesMediaTypes}。
     */
    public String[] getDefaultProducesMediaTypes() {
        return defaultProducesMediaTypes;
    }

    /**
     * 将 {@code defaultProducesMediaTypes} 保存到字段 {@code defaultProducesMediaTypes}。
     */
    public void setDefaultProducesMediaTypes(String[] defaultProducesMediaTypes) {
        this.defaultProducesMediaTypes = defaultProducesMediaTypes;
    }

    /**
     * 读取默认HTTP方法集合。
     *
     * @return 默认HTTP方法集合
     */
    public String[] getDefaultHttpMethods() {
        return defaultHttpMethods;
    }

    /**
     * 设置默认HTTP方法集合。
     *
     * @param defaultHttpMethods 默认HTTP方法集合
     */
    public void setDefaultHttpMethods(String[] defaultHttpMethods) {
        this.defaultHttpMethods = defaultHttpMethods;
    }

    /**
     * 返回字段 {@code defaultHttpStatusCodes}。
     */
    public String[] getDefaultHttpStatusCodes() {
        return defaultHttpStatusCodes;
    }

    /**
     * 将 {@code defaultHttpStatusCodes} 保存到字段 {@code defaultHttpStatusCodes}。
     */
    public void setDefaultHttpStatusCodes(String[] defaultHttpStatusCodes) {
        this.defaultHttpStatusCodes = defaultHttpStatusCodes;
    }

    /**
     * 返回字段 {@code schemaFlatten}。
     *
     * @return 布尔结果
     */
    public Boolean getSchemaFlatten() {
        return schemaFlatten;
    }

    /**
     * 将 {@code schemaFlatten} 保存到字段 {@code schemaFlatten}。
     */
    public void setSchemaFlatten(Boolean schemaFlatten) {
        this.schemaFlatten = schemaFlatten;
    }

    /**
     * 返回字段 {@code schemaClassExcludes}。
     */
    public String[] getSchemaClassExcludes() {
        return schemaClassExcludes;
    }

    /**
     * 将 {@code schemaClassExcludes} 保存到字段 {@code schemaClassExcludes}。
     */
    public void setSchemaClassExcludes(String[] schemaClassExcludes) {
        this.schemaClassExcludes = schemaClassExcludes;
    }

    /**
     * 返回字段 {@code settings}。
     */
    public Map<String, String> getSettings() {
        return settings;
    }

    /**
     * 将 {@code settings} 保存到字段 {@code settings}。
     */
    public void setSettings(Map<String, String> settings) {
        this.settings = settings;
    }

    /**
     * 返回路径中使用 {@code settings == null ? null : settings.get(key)} 作为结果。
     *
     * @param key 键
     */
    public String getSetting(String key) {
        return settings == null ? null : settings.get(key);
    }

    /**
     * 相关处理委托给 {@code settings.getOrDefault}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     */
    public String getSetting(String key, String defaultValue) {
        return settings == null ? defaultValue : settings.getOrDefault(key, defaultValue);
    }
}
