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
package org.apache.dubbo.remoting.http12.message;

import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.remoting.http12.exception.EncodeException;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.util.List;

/**
 * HTTP 消息与传输中的编码器。
 * 承接 {@link org.apache.dubbo.remoting.http12.message.HttpMessageEncoder} 的约定。
 *
 * Encode the data according to the Server-Sent Events specification.
 * <p>
 * The formatted string follows the text/event-stream format as defined in the HTML specification.
 * Each field is formatted as a line with the field name, followed by a colon, followed by the field value,
 * and ending with a newline character.
 *
 * @see <a href="https://html.spec.whatwg.org/multipage/server-sent-events.html#event-stream-interpretation">Event stream interpretation</a>
 */
public final class ServerSentEventEncoder implements HttpMessageEncoder {

    /** HTTP消息编码器。 */
    private final HttpMessageEncoder httpMessageEncoder;

    /**
     * 构造时保存HTTP消息编码器。
     *
     * @param httpMessageEncoder HTTP消息编码器
     */
    public ServerSentEventEncoder(HttpMessageEncoder httpMessageEncoder) {
        this.httpMessageEncoder = httpMessageEncoder;
    }

    /**
     * 其中追加字段的步骤交给 {@link #appendField}。
     *
     * @param outputStream 输出流
     * @param data 数据
     * @param charset 字符集
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageEncoder#encode(java.io.OutputStream,Object,java.nio.charset.Charset)
     */
    @Override
    public void encode(OutputStream outputStream, Object data, Charset charset) throws EncodeException {
        StringBuilder sb = new StringBuilder(256);

        if (data instanceof ServerSentEvent) {
            ServerSentEvent<?> event = (ServerSentEvent<?>) data;
            if (event.getId() != null) {
                appendField(sb, "id", event.getId());
            }
            if (event.getEvent() != null) {
                appendField(sb, "event", event.getEvent());
            }
            if (event.getRetry() != null) {
                appendField(sb, "retry", event.getRetry().toMillis());
            }
            if (event.getComment() != null) {
                sb.append(':')
                        .append(StringUtils.replace(event.getComment(), "\n", "\n:"))
                        .append('\n');
            }
            if (event.getData() != null) {
                encodeData(sb, event.getData(), charset);
            }
        } else {
            encodeData(sb, data, charset);
        }

        sb.append('\n');

        try {
            outputStream.write(sb.toString().getBytes(charset));
        } catch (Exception e) {
            throw new EncodeException("Error encoding ServerSentEvent", e);
        }
    }

    /**
     * 编码数据。其中追加字段的步骤交给 {@link #appendField}。
     *
     * @param data 数据
     * @param charset 字符集
     */
    private void encodeData(StringBuilder sb, Object data, Charset charset) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream(256);
        httpMessageEncoder.encode(bos, data, charset);
        String dataStr = new String(bos.toByteArray(), charset);
        List<String> lines = StringUtils.splitToList(dataStr, '\n');
        for (int i = 0, size = lines.size(); i < size; i++) {
            appendField(sb, "data", lines.get(i));
        }
    }

    /**
     * 追加字段。具体调用 {@code sb.append(name).append(':').append(value).append('\n')}。
     *
     * @param name 名称
     * @param value 值
     */
    private static void appendField(StringBuilder sb, String name, Object value) {
        sb.append(name).append(':').append(value).append('\n');
    }

    /**
     * 结果取自 {@code MediaType.TEXT_EVENT_STREAM.getName()}。
     *
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageEncoder#contentType
     */
    @Override
    public String contentType() {
        // An idea:sse use text/event-stream regardless of the underlying data encoder...
        return MediaType.TEXT_EVENT_STREAM.getName();
    }

    /**
     * 返回路径中使用 {@code MediaType.TEXT_EVENT_STREAM} 作为结果。
     *
     * @see org.apache.dubbo.remoting.http12.message.CodecMediaType#mediaType
     */
    @Override
    public MediaType mediaType() {
        return MediaType.TEXT_EVENT_STREAM;
    }

    /**
     * 检查当前状态。判定条件为 {@code httpMessageEncoder.supports(mediaType)}。
     *
     * @param mediaType 媒体类型
     * @see org.apache.dubbo.remoting.http12.message.CodecMediaType#supports
     */
    @Override
    public boolean supports(String mediaType) {
        return httpMessageEncoder.supports(mediaType);
    }
}
