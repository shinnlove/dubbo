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
package org.apache.dubbo.remoting.http12.message.codec;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.Configuration;
import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.common.utils.Assert;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.remoting.http12.exception.UnsupportedMediaTypeException;
import org.apache.dubbo.remoting.http12.message.HttpMessageDecoder;
import org.apache.dubbo.remoting.http12.message.HttpMessageDecoderFactory;
import org.apache.dubbo.remoting.http12.message.HttpMessageEncoder;
import org.apache.dubbo.remoting.http12.message.HttpMessageEncoderFactory;
import org.apache.dubbo.rpc.Constants;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 保存HTTP 消息与传输所需的框架作用域模型、{@code decoderFactories}、{@code encoderFactories}。
 */
public final class CodecUtils {

    /** 框架作用域模型。 */
    private final FrameworkModel frameworkModel;

    /** 保存 {@link #getDecoderFactories} 返回的值。 */
    private final List<HttpMessageDecoderFactory> decoderFactories;

    /** 保存 {@link #getEncoderFactories} 返回的值。 */
    private final List<HttpMessageEncoderFactory> encoderFactories;

    /** 编码器缓存的索引，映射类型为 {@code ConcurrentHashMap<String, Optional<HttpMessageEncoderFactory>>}。 */
    private final ConcurrentHashMap<String, Optional<HttpMessageEncoderFactory>> encoderCache =
            new ConcurrentHashMap<>();

    /** 解码器缓存的索引，映射类型为 {@code ConcurrentHashMap<String, Optional<HttpMessageDecoderFactory>>}。 */
    private final ConcurrentHashMap<String, Optional<HttpMessageDecoderFactory>> decoderCache =
            new ConcurrentHashMap<>();

    private Set<String> disallowedContentTypes = Collections.emptySet();

    /**
     * 构造时保存框架作用域模型。
     *
     * @param frameworkModel 框架作用域模型
     */
    public CodecUtils(FrameworkModel frameworkModel) {
        this.frameworkModel = frameworkModel;
        decoderFactories = frameworkModel.getActivateExtensions(HttpMessageDecoderFactory.class);
        encoderFactories = frameworkModel.getActivateExtensions(HttpMessageEncoderFactory.class);

        Configuration configuration = ConfigurationUtils.getGlobalConfiguration(frameworkModel.defaultApplication());
        String contentTypes = configuration.getString(Constants.H2_SETTINGS_DISALLOWED_CONTENT_TYPES, null);
        if (contentTypes != null) {
            disallowedContentTypes = new HashSet<>(StringUtils.tokenizeToList(contentTypes));
        }
    }

    /**
     * 内部调用 {@link #determineHttpMessageDecoderFactory}。
     *
     * @param url 本次操作使用的 URL
     * @param mediaType 媒体类型
     */
    public HttpMessageDecoder determineHttpMessageDecoder(URL url, String mediaType) {
        return determineHttpMessageDecoderFactory(mediaType)
                .orElseThrow(() -> new UnsupportedMediaTypeException(mediaType))
                .createCodec(url, frameworkModel, mediaType);
    }

    /**
     * 结果取自 {@code determineHttpMessageDecoder(null, mediaType)}。
     *
     * @param mediaType 媒体类型
     */
    public HttpMessageDecoder determineHttpMessageDecoder(String mediaType) {
        return determineHttpMessageDecoder(null, mediaType);
    }

    /**
     * 内部调用 {@link #determineHttpMessageEncoderFactory}。
     *
     * @param url 本次操作使用的 URL
     * @param mediaType 媒体类型
     */
    public HttpMessageEncoder determineHttpMessageEncoder(URL url, String mediaType) {
        return determineHttpMessageEncoderFactory(mediaType)
                .orElseThrow(() -> new UnsupportedMediaTypeException(mediaType))
                .createCodec(url, frameworkModel, mediaType);
    }

    /**
     * 结果取自 {@code determineHttpMessageEncoder(null, mediaType)}。
     *
     * @param mediaType 媒体类型
     */
    public HttpMessageEncoder determineHttpMessageEncoder(String mediaType) {
        return determineHttpMessageEncoder(null, mediaType);
    }

    /**
     * 相关处理委托给 {@code ConcurrentHashMapUtils.computeIfAbsent}。
     *
     * @param mediaType 媒体类型
     */
    public Optional<HttpMessageDecoderFactory> determineHttpMessageDecoderFactory(String mediaType) {
        Assert.notNull(mediaType, "mediaType must not be null");
        return ConcurrentHashMapUtils.computeIfAbsent(decoderCache, mediaType, k -> {
            for (HttpMessageDecoderFactory factory : decoderFactories) {
                if (factory.supports(k)
                        && !disallowedContentTypes.contains(factory.mediaType().getName())) {
                    return Optional.of(factory);
                }
            }
            return Optional.empty();
        });
    }

    /**
     * 相关处理委托给 {@code ConcurrentHashMapUtils.computeIfAbsent}。
     *
     * @param mediaType 媒体类型
     */
    public Optional<HttpMessageEncoderFactory> determineHttpMessageEncoderFactory(String mediaType) {
        Assert.notNull(mediaType, "mediaType must not be null");
        return ConcurrentHashMapUtils.computeIfAbsent(encoderCache, mediaType, k -> {
            for (HttpMessageEncoderFactory factory : encoderFactories) {
                if (factory.supports(k)
                        && !disallowedContentTypes.contains(factory.mediaType().getName())) {
                    return Optional.of(factory);
                }
            }
            return Optional.empty();
        });
    }

    /**
     * 返回字段 {@code decoderFactories}。
     */
    public List<HttpMessageDecoderFactory> getDecoderFactories() {
        return decoderFactories;
    }

    /**
     * 返回字段 {@code encoderFactories}。
     */
    public List<HttpMessageEncoderFactory> getEncoderFactories() {
        return encoderFactories;
    }
}
