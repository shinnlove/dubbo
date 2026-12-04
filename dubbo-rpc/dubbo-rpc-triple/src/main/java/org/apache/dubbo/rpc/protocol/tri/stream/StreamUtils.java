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
package org.apache.dubbo.rpc.protocol.tri.stream;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.JsonUtils;
import org.apache.dubbo.common.utils.LRU2Cache;
import org.apache.dubbo.remoting.http12.HttpHeaders;
import org.apache.dubbo.rpc.TriRpcStatus;
import org.apache.dubbo.rpc.protocol.tri.TripleConstants;
import org.apache.dubbo.rpc.protocol.tri.TripleHeaderEnum;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;

import io.netty.handler.codec.DateFormatter;
import io.netty.handler.codec.http2.DefaultHttp2Headers;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_FAILED_PARSE;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_UNSUPPORTED;

/**
 * Triple 协议调用中的 {@code StreamUtils}。可从 {@code encodeBase64ASCII} 查看具体处理。
 */
public final class StreamUtils {

    /** 记录 StreamUtils 的运行日志。 */
    private static final ErrorTypeAwareLogger LOGGER = LoggerFactory.getErrorTypeAwareLogger(StreamUtils.class);

    private static final Base64.Decoder BASE64_DECODER = Base64.getDecoder();
    private static final Base64.Encoder BASE64_ENCODER = Base64.getEncoder().withoutPadding();

    /** {@code MAX_LRU_HEADER_MAP_SIZE}的取值为 {@code 10000}。 */
    private static final int MAX_LRU_HEADER_MAP_SIZE = 10000;

    /** {@code lruHeaderMap}的索引，映射类型为 {@code Map<String, String>}。 */
    private static final Map<String, String> lruHeaderMap = new LRU2Cache<>(MAX_LRU_HEADER_MAP_SIZE);

    private StreamUtils() {}

    /**
     * 新建并返回 {@code String}。
     */
    public static String encodeBase64ASCII(byte[] in) {
        return new String(encodeBase64(in), StandardCharsets.US_ASCII);
    }

    /**
     * 结果取自 {@code BASE64_ENCODER.encode(in)}。
     */
    public static byte[] encodeBase64(byte[] in) {
        return BASE64_ENCODER.encode(in);
    }

    /**
     * 结果取自 {@code BASE64_DECODER.decode(value.getBytes(StandardCharsets.US_ASCII))}。
     *
     * @param value 值
     */
    public static byte[] decodeASCIIByte(String value) {
        return BASE64_DECODER.decode(value.getBytes(StandardCharsets.US_ASCII));
    }

    /**
     * 写入首部集合。
     * 具体调用 {@code putHeaders(attachments, needConvertHeaderKey, headers::set)}。
     *
     * Parse and put attachments into headers.
     * Ignore Http2 PseudoHeaderName and internal name.
     * Only strings, dates, and byte arrays are allowed.
     *
     * @param headers              the headers
     * @param attachments          the attachments
     * @param needConvertHeaderKey whether need to convert the header key to lower-case
     */
    public static void putHeaders(
            DefaultHttp2Headers headers, Map<String, Object> attachments, boolean needConvertHeaderKey) {
        putHeaders(attachments, needConvertHeaderKey, headers::set);
    }

    /**
     * 写入首部集合。
     * 具体调用 {@code putHeaders(attachments, needConvertHeaderKey, headers::set)}。
     *
     * Parse and put attachments into headers.
     * Ignore Http2 PseudoHeaderName and internal name.
     * Only strings, dates, and byte arrays are allowed.
     *
     * @param headers              the headers
     * @param attachments          the attachments
     * @param needConvertHeaderKey whether need to convert the header key to lower-case
     */
    public static void putHeaders(HttpHeaders headers, Map<String, Object> attachments, boolean needConvertHeaderKey) {
        putHeaders(attachments, needConvertHeaderKey, headers::set);
    }

    /**
     * 写入首部集合。{@code CollectionUtils.isEmptyMap(attachments)} 成立时直接结束处理。
     *
     * @param attachments 调用附加信息
     * @param consumer 消费者
     */
    private static void putHeaders(
            Map<String, Object> attachments, boolean needConvertHeaderKey, BiConsumer<CharSequence, String> consumer) {
        if (CollectionUtils.isEmptyMap(attachments)) {
            return;
        }
        Map<String, String> needConvertKeys = new HashMap<>();
        for (Map.Entry<String, Object> entry : attachments.entrySet()) {
            Object value = entry.getValue();
            if (value == null) {
                continue;
            }
            String key = entry.getKey();
            String lowerCaseKey = lruHeaderMap.computeIfAbsent(key, k -> k.toLowerCase(Locale.ROOT));
            if (TripleHeaderEnum.containsExcludeAttachments(lowerCaseKey)) {
                continue;
            }
            if (needConvertHeaderKey && !lowerCaseKey.equals(key)) {
                needConvertKeys.put(lowerCaseKey, key);
            }
            putHeader(consumer, lowerCaseKey, value);
        }
        if (needConvertKeys.isEmpty()) {
            return;
        }
        consumer.accept(
                TripleHeaderEnum.TRI_HEADER_CONVERT.getKey(),
                TriRpcStatus.encodeMessage(JsonUtils.toJson(needConvertKeys)));
    }

    /**
     * 写入首部。内部调用 {@link #encodeBase64ASCII}。
     *
     * Put a KV pairs into headers.
     *
     * @param consumer outbound headers consumer
     * @param key      the key of the attachment
     * @param value    the value of the attachment (Only strings, dates, and byte arrays are allowed in the attachment value.)
     */
    private static void putHeader(BiConsumer<CharSequence, String> consumer, String key, Object value) {
        try {
            if (value instanceof CharSequence || value instanceof Number || value instanceof Boolean) {
                String str = value.toString();
                consumer.accept(key, str);
            } else if (value instanceof Date) {
                consumer.accept(key, DateFormatter.format((Date) value));
            } else if (value instanceof byte[]) {
                String str = encodeBase64ASCII((byte[]) value);
                consumer.accept(key + TripleConstants.HEADER_BIN_SUFFIX, str);
            } else {
                LOGGER.warn(
                        PROTOCOL_UNSUPPORTED,
                        "",
                        "",
                        "Unsupported attachment k: " + key + " class: "
                                + value.getClass().getName());
            }
        } catch (Throwable t) {
            LOGGER.warn(
                    PROTOCOL_UNSUPPORTED,
                    "",
                    "",
                    "Meet exception when convert single attachment key:" + key + " value=" + value,
                    t);
        }
    }

    /**
     * 转换为调用附加信息。
     * {@code CollectionUtils.isEmptyMap(map)} 成立时返回 {@code Collections.emptyMap()}。
     *
     * Convert the given map to attachments. Ignore Http2 PseudoHeaderName and internal name.
     *
     * @param map The map
     * @return the attachments
     */
    public static Map<String, Object> toAttachments(Map<String, Object> map) {
        if (CollectionUtils.isEmptyMap(map)) {
            return Collections.emptyMap();
        }
        Map<String, Object> res = CollectionUtils.newHashMap(map.size());
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            String key = entry.getKey();
            if (TripleHeaderEnum.containsExcludeAttachments(key)) {
                continue;
            }
            res.put(key, entry.getValue());
        }
        return res;
    }

    /**
     * 转换为调用附加信息。首部集合为空时返回 {@code Collections.emptyMap()}。
     *
     * Parse and convert headers to attachments. Ignore Http2 PseudoHeaderName and internal name.
     *
     * @param headers the headers
     * @return the attachments
     */
    public static Map<String, Object> toAttachments(HttpHeaders headers) {
        if (headers == null) {
            return Collections.emptyMap();
        }

        Map<String, Object> attachments = CollectionUtils.newHashMap(headers.size());
        for (Map.Entry<CharSequence, String> entry : headers) {
            String key = entry.getKey().toString();
            String value = entry.getValue();
            int len = key.length() - TripleConstants.HEADER_BIN_SUFFIX.length();
            if (len > 0 && TripleConstants.HEADER_BIN_SUFFIX.equals(key.substring(len))) {
                try {
                    putAttachment(attachments, key.substring(0, len), value == null ? null : decodeASCIIByte(value));
                } catch (Exception e) {
                    LOGGER.error(PROTOCOL_FAILED_PARSE, "", "", "Failed to parse response attachment key=" + key, e);
                }
            } else {
                putAttachment(attachments, key, value);
            }
        }

        // try converting upper key
        String converted = headers.getFirst(TripleHeaderEnum.TRI_HEADER_CONVERT.getKey());
        if (converted == null) {
            return attachments;
        }
        String json = TriRpcStatus.decodeMessage(converted);
        Map<String, String> map = JsonUtils.toJavaObject(json, Map.class);
        for (Map.Entry<String, String> entry : map.entrySet()) {
            String key = entry.getKey();
            Object value = attachments.remove(key);
            if (value != null) {
                putAttachment(attachments, entry.getValue(), value);
            }
        }
        return attachments;
    }

    /**
     * 写入调用附加项。
     * {@code TripleHeaderEnum.containsExcludeAttachments(key)} 成立时直接结束处理。
     *
     * Put a KV pairs into attachments.
     *
     * @param attachments the map to which the attachment will be added
     * @param key         the key of the header
     * @param value       the value of the header
     */
    private static void putAttachment(Map<String, Object> attachments, String key, Object value) {
        if (TripleHeaderEnum.containsExcludeAttachments(key)) {
            return;
        }
        attachments.put(key, value);
    }
}
