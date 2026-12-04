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
package org.apache.dubbo.remoting.transport;

import org.apache.dubbo.common.Resetable;
import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.Codec;
import org.apache.dubbo.remoting.Codec2;
import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.remoting.transport.codec.CodecAdapter;
import org.apache.dubbo.rpc.model.FrameworkModel;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.INTERNAL_ERROR;
import static org.apache.dubbo.rpc.model.ScopeModelUtil.getFrameworkModel;

/**
 * 网络传输与通道事件中的 {@code AbstractEndpoint}。
 * 承接 {@link org.apache.dubbo.remoting.transport.AbstractPeer} 的约定。
 */
public abstract class AbstractEndpoint extends AbstractPeer implements Resetable {

    /** 记录 AbstractEndpoint 的运行日志。 */
    protected final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(getClass());

    /** 编解码器。保存 {@link #getCodec} 返回的值。 */
    private Codec2 codec;

    /** 保存 {@link #getConnectTimeout} 返回的值。 */
    private int connectTimeout;

    /**
     * 使用URL、处理器 创建 {@code AbstractEndpoint}。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    public AbstractEndpoint(URL url, ChannelHandler handler) {
        super(url, handler);
        this.codec = getChannelCodec(url);
        this.connectTimeout =
                url.getPositiveParameter(Constants.CONNECT_TIMEOUT_KEY, Constants.DEFAULT_CONNECT_TIMEOUT);
    }

    protected AbstractEndpoint() {}

    /**
     * 读取通道编解码器。相关处理委托给 {@code url.getParameter}。
     *
     * @param url 本次操作使用的 URL
     * @return 通道编解码器
     */
    protected static Codec2 getChannelCodec(URL url) {
        String codecName = url.getParameter(Constants.CODEC_KEY);
        if (StringUtils.isEmpty(codecName)) {
            // codec extension name must stay the same with protocol name
            codecName = url.getProtocol();
        }
        FrameworkModel frameworkModel = getFrameworkModel(url.getScopeModel());
        if (frameworkModel.getExtensionLoader(Codec2.class).hasExtension(codecName)) {
            return frameworkModel.getExtensionLoader(Codec2.class).getExtension(codecName);
        } else if (frameworkModel.getExtensionLoader(Codec.class).hasExtension(codecName)) {
            return new CodecAdapter(
                    frameworkModel.getExtensionLoader(Codec.class).getExtension(codecName));
        } else {
            return frameworkModel.getExtensionLoader(Codec2.class).getExtension("default");
        }
    }

    /**
     * {@code isClosed()} 成立时抛出 {@code IllegalStateException}。
     * 其中读取通道编解码器的步骤交给 {@link #getChannelCodec}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.common.Resetable#reset
     */
    @Override
    public void reset(URL url) {
        if (isClosed()) {
            throw new IllegalStateException(
                    "Failed to reset parameters " + url + ", cause: Channel closed. channel: " + getLocalAddress());
        }

        try {
            if (url.hasParameter(Constants.CONNECT_TIMEOUT_KEY)) {
                int t = url.getParameter(Constants.CONNECT_TIMEOUT_KEY, 0);
                if (t > 0) {
                    this.connectTimeout = t;
                }
            }
        } catch (Throwable t) {
            logger.error(INTERNAL_ERROR, "", "", t.getMessage(), t);
        }

        try {
            if (url.hasParameter(Constants.CODEC_KEY)) {
                this.codec = getChannelCodec(url);
            }
        } catch (Throwable t) {
            logger.error(INTERNAL_ERROR, "unknown error in remoting module", "", t.getMessage(), t);
        }
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code reset(getUrl().addParameters(parameters.getParameters()))}。
     *
     * @param parameters 参数集合
     */
    @Deprecated
    public void reset(org.apache.dubbo.common.Parameters parameters) {
        reset(getUrl().addParameters(parameters.getParameters()));
    }

    /**
     * 读取编解码器。
     *
     * @return 编解码器
     */
    protected Codec2 getCodec() {
        return codec;
    }

    /**
     * 返回字段 {@code connectTimeout}。
     */
    protected int getConnectTimeout() {
        return connectTimeout;
    }
}
