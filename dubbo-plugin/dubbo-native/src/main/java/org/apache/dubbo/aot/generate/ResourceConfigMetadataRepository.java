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
package org.apache.dubbo.aot.generate;

import org.apache.dubbo.aot.api.ResourceBundleDescriber;
import org.apache.dubbo.aot.api.ResourcePatternDescriber;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 保存预编译元数据所需的{@code includes}、{@code excludes}、{@code resourceBundles}。
 */
public class ResourceConfigMetadataRepository {

    /** 保存 {@link #getIncludes} 返回的值。 */
    private final List<ResourcePatternDescriber> includes;

    /** 保存 {@link #getExcludes} 返回的值。 */
    private final List<ResourcePatternDescriber> excludes;

    /** 保存 {@link #getResourceBundles} 返回的值。 */
    private final Set<ResourceBundleDescriber> resourceBundles;

    /**
     * 初始化 {@code ResourceConfigMetadataRepository}。
     */
    public ResourceConfigMetadataRepository() {
        this.includes = new ArrayList<>();
        this.excludes = new ArrayList<>();
        this.resourceBundles = new LinkedHashSet<>();
    }

    /**
     * 内部调用 {@link #registerIncludesPattern}。
     */
    public ResourceConfigMetadataRepository registerIncludesPatterns(String... patterns) {
        for (String pattern : patterns) {
            registerIncludesPattern(new ResourcePatternDescriber(pattern, null));
        }
        return this;
    }

    /**
     * 通过 {@code this.includes} 追加条目。
     */
    public ResourceConfigMetadataRepository registerIncludesPattern(ResourcePatternDescriber describer) {
        this.includes.add(describer);
        return this;
    }

    /**
     * 通过 {@code this.excludes} 追加条目。
     */
    public ResourceConfigMetadataRepository registerExcludesPattern(ResourcePatternDescriber describer) {
        this.excludes.add(describer);
        return this;
    }

    /**
     * 通过 {@code this.resourceBundles} 追加条目。
     */
    public ResourceConfigMetadataRepository registerBundles(ResourceBundleDescriber describer) {
        this.resourceBundles.add(describer);
        return this;
    }

    /**
     * 返回字段 {@code includes}。
     */
    public List<ResourcePatternDescriber> getIncludes() {
        return includes;
    }

    /**
     * 返回字段 {@code excludes}。
     */
    public List<ResourcePatternDescriber> getExcludes() {
        return excludes;
    }

    /**
     * 返回字段 {@code resourceBundles}。
     */
    public Set<ResourceBundleDescriber> getResourceBundles() {
        return resourceBundles;
    }
}
