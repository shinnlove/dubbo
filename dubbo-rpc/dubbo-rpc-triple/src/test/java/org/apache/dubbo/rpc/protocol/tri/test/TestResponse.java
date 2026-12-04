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
package org.apache.dubbo.rpc.protocol.tri.test;

import org.apache.dubbo.remoting.http12.HttpHeaderNames;
import org.apache.dubbo.remoting.http12.HttpHeaders;
import org.apache.dubbo.remoting.http12.exception.HttpStatusException;
import org.apache.dubbo.remoting.http12.message.HttpMessageDecoder;
import org.apache.dubbo.remoting.http12.message.MediaType;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import io.netty.handler.codec.http2.Http2Headers.PseudoHeaderName;

import static java.nio.charset.StandardCharsets.UTF_8;

@SuppressWarnings("unchecked")
public class TestResponse {

    /** 保存 {@link #getHeaders} 返回的值。 */
    private final HttpHeaders headers;

    private final List<OutputStream> oss;

    /** 测试使用的解码器。 */
    private final HttpMessageDecoder decoder;

    /** 保存 {@link #getBodies} 返回的值。 */
    private List<Object> bodies;

    /**
     * 构造时保存首部集合、{@code oss}、解码器。
     *
     * @param headers 首部集合
     * @param decoder 解码器
     */
    public TestResponse(HttpHeaders headers, List<OutputStream> oss, HttpMessageDecoder decoder) {
        this.headers = headers;
        this.oss = oss;
        this.decoder = decoder;
    }

    /**
     * 读取首部集合。
     *
     * @return 首部集合
     */
    public HttpHeaders getHeaders() {
        return headers;
    }

    /**
     * 读取首部。结果取自 {@code headers.getFirst(name)}。
     *
     * @param name 名称
     * @return 首部
     */
    public String getHeader(String name) {
        return headers.getFirst(name);
    }

    /**
     * 读取状态。
     * 结果取自 {@code Integer.parseInt(headers.getFirst(PseudoHeaderName.STATUS.value()))}。
     *
     * @return 状态
     */
    public int getStatus() {
        return Integer.parseInt(headers.getFirst(PseudoHeaderName.STATUS.value()));
    }

    /**
     * 检查当前状态。判定条件为 {@code getStatus() == 200}。
     *
     * @return 条件是否成立
     */
    public boolean isOk() {
        return getStatus() == 200;
    }

    /**
     * 读取内容类型。
     * 结果取自 {@code headers.getFirst(HttpHeaderNames.CONTENT_TYPE.getKey())}。
     *
     * @return 内容类型
     */
    public String getContentType() {
        return headers.getFirst(HttpHeaderNames.CONTENT_TYPE.getKey());
    }

    /**
     * 读取消息体。其中读取状态的步骤交给 {@link #getStatus}。
     *
     * @param type 类型
     * @return 消息体
     */
    public <T> T getBody(Class<T> type) {
        if (type != String.class) {
            int status = getStatus();
            if (status >= 400) {
                List<String> bodies = getBodies(String.class);
                String message = bodies.isEmpty() ? null : bodies.get(0);
                throw new HttpStatusException(status, "body=" + message);
            }
        }
        List<T> bodies = getBodies(type);
        return bodies.isEmpty() ? null : bodies.get(0);
    }

    /**
     * 其中读取内容类型的步骤交给 {@link #getContentType}。
     *
     * @param type 类型
     */
    public <T> List<T> getBodies(Class<T> type) {
        List<T> bodies = (List<T>) this.bodies;
        if (bodies == null) {
            bodies = new ArrayList<>(oss.size());
            boolean isTextEvent = MediaType.TEXT_EVENT_STREAM.getName().equals(getContentType());
            for (int i = 0, size = oss.size(); i < size; i++) {
                ByteArrayOutputStream bos = (ByteArrayOutputStream) oss.get(i);
                if (isTextEvent) {
                    String data = new String(bos.toByteArray(), UTF_8);
                    if (data.startsWith("data:")) {
                        String body = data.substring(5, data.length() - 2);
                        bodies.add((T) decoder.decode(new ByteArrayInputStream(body.getBytes(UTF_8)), type));
                    }
                    continue;
                }
                if (bos.size() == 0) {
                    bodies.add(null);
                } else {
                    bodies.add((T) decoder.decode(new ByteArrayInputStream(bos.toByteArray()), type));
                }
            }
            this.bodies = (List<Object>) bodies;
        }
        return bodies;
    }

    /**
     * 读取值。结果取自 {@code getBody(String.class)}。
     *
     * @return 值
     */
    public String getValue() {
        return getBody(String.class);
    }

    /**
     * 读取多个值。结果取自 {@code getBodies(String.class)}。
     *
     * @return 多个值
     */
    public List<String> getValues() {
        return getBodies(String.class);
    }

    /**
     * 读取整数值。结果取自 {@code getBody(Integer.class)}。
     *
     * @return 整数值
     */
    public Integer getIntValue() {
        return getBody(Integer.class);
    }

    /**
     * 读取整数多个值。结果取自 {@code getBodies(Integer.class)}。
     *
     * @return 整数多个值
     */
    public List<Integer> getIntValues() {
        return getBodies(Integer.class);
    }

    /**
     * 读取长整型值。结果取自 {@code getBody(Long.class)}。
     *
     * @return 长整型值
     */
    public Long getLongValue() {
        return getBody(Long.class);
    }

    /**
     * 读取长整型多个值。结果取自 {@code getBodies(Long.class)}。
     *
     * @return 长整型多个值
     */
    public List<Long> getLongValues() {
        return getBodies(Long.class);
    }
}
