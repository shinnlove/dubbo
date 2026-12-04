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
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.remoting.http12.message.HttpMessageCodec;
import org.apache.dubbo.remoting.http12.message.HttpMessageDecoderFactory;
import org.apache.dubbo.remoting.http12.message.HttpMessageEncoderFactory;
import org.apache.dubbo.remoting.http12.message.MediaType;
import org.apache.dubbo.rpc.model.FrameworkModel;

/**
 * 在 Dubbo SPI 配置中以 {@code jsonpb} 登记到 {@link org.apache.dubbo.remoting.http12.message.HttpMessageDecoderFactory}。
 * 所在模块负责HTTP 消息与传输。
 */
@Activate(order = -100, onClass = CommonConstants.PROTOBUF_MESSAGE_CLASS_NAME)
public final class JsonPbCodecFactory implements HttpMessageEncoderFactory, HttpMessageDecoderFactory {

    /**
     * 创建编解码器。相关处理委托给 {@code FrameworkModel.defaultModel}。
     *
     * @param url 本次操作使用的 URL
     * @param frameworkModel 框架作用域模型
     * @param mediaType 媒体类型
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageEncoderFactory#createCodec
     */
    @Override
    public HttpMessageCodec createCodec(URL url, FrameworkModel frameworkModel, String mediaType) {
        return frameworkModel == FrameworkModel.defaultModel() ? JsonPbCodec.INSTANCE : new JsonPbCodec(frameworkModel);
    }

    /**
     * 返回路径中使用 {@code MediaType.APPLICATION_JSON} 作为结果。
     *
     * @see org.apache.dubbo.remoting.http12.message.CodecMediaType#mediaType
     */
    @Override
    public MediaType mediaType() {
        return MediaType.APPLICATION_JSON;
    }

    /**
     * 内部调用 {@link #mediaType}。
     *
     * @param mediaType 媒体类型
     * @see org.apache.dubbo.remoting.http12.message.CodecMediaType#supports
     */
    @Override
    public boolean supports(String mediaType) {
        return mediaType.startsWith(mediaType().getName()) || mediaType.startsWith(MediaType.TEXT_JSON.getName());
    }
}
