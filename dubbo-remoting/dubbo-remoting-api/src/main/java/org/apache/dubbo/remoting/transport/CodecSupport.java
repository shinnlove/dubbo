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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.serialize.ObjectInput;
import org.apache.dubbo.common.serialize.ObjectOutput;
import org.apache.dubbo.common.serialize.Serialization;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.remoting.utils.UrlUtils;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.TRANSPORT_FAILED_SERIALIZATION;

/**
 * 网络传输与通道事件中的 {@code CodecSupport}。可从 {@code deserialize} 查看具体处理。
 */
public class CodecSupport {
    /** 记录 CodecSupport 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(CodecSupport.class);

    private static Map<Byte, Serialization> ID_SERIALIZATION_MAP = new HashMap<>();
    private static Map<Byte, String> ID_SERIALIZATIONNAME_MAP = new HashMap<>();
    private static Map<String, Byte> SERIALIZATIONNAME_ID_MAP = new HashMap<>();
    // Cache null object serialize results, for heartbeat request/response serialize use.
    private static ConcurrentMap<Byte, byte[]> ID_NULLBYTES_MAP = new ConcurrentHashMap<>();

    private static final ThreadLocal<byte[]> TL_BUFFER = ThreadLocal.withInitial(() -> new byte[1024]);

    static {
        ExtensionLoader<Serialization> extensionLoader =
                FrameworkModel.defaultModel().getExtensionLoader(Serialization.class);
        Set<String> supportedExtensions = extensionLoader.getSupportedExtensions();
        for (String name : supportedExtensions) {
            Serialization serialization = extensionLoader.getExtension(name);
            byte idByte = serialization.getContentTypeId();
            if (ID_SERIALIZATION_MAP.containsKey(idByte)) {
                logger.error(
                        TRANSPORT_FAILED_SERIALIZATION,
                        "",
                        "",
                        "Serialization extension " + serialization.getClass().getName()
                                + " has duplicate id to Serialization extension "
                                + ID_SERIALIZATION_MAP.get(idByte).getClass().getName()
                                + ", ignore this Serialization extension");
                continue;
            }
            ID_SERIALIZATION_MAP.put(idByte, serialization);
            ID_SERIALIZATIONNAME_MAP.put(idByte, name);
            SERIALIZATIONNAME_ID_MAP.put(name, idByte);
        }
    }

    private CodecSupport() {}

    /**
     * 结果取自 {@code ID_SERIALIZATION_MAP.get(id)}。
     *
     * @param id 标识
     */
    public static Serialization getSerializationById(Byte id) {
        return ID_SERIALIZATION_MAP.get(id);
    }

    /**
     * 结果取自 {@code SERIALIZATIONNAME_ID_MAP.get(name)}。
     *
     * @param name 名称
     */
    public static Byte getIDByName(String name) {
        return SERIALIZATIONNAME_ID_MAP.get(name);
    }

    /**
     * 读取序列化方式。相关处理委托给 {@code url.getOrDefaultFrameworkModel}。
     *
     * @param url 本次操作使用的 URL
     * @return 序列化方式
     */
    public static Serialization getSerialization(URL url) {
        return url.getOrDefaultFrameworkModel()
                .getExtensionLoader(Serialization.class)
                .getExtension(UrlUtils.serializationOrDefault(url));
    }

    /**
     * 读取序列化方式。结果为空时抛出 {@code IOException}。
     *
     * @param id 标识
     * @return 序列化方式
     */
    public static Serialization getSerialization(Byte id) throws IOException {
        Serialization result = getSerializationById(id);
        if (result == null) {
            throw new IOException("Unrecognized serialize type from consumer: " + id);
        }
        return result;
    }

    /**
     * 其中读取序列化方式的步骤交给 {@code getSerialization}。
     *
     * @param url 本次操作使用的 URL
     */
    public static ObjectInput deserialize(URL url, InputStream is, byte proto) throws IOException {
        Serialization s = getSerialization(proto);
        return s.deserialize(url, is);
    }

    /**
     * 相关处理委托给 {@code ConcurrentHashMapUtils.computeIfAbsent}。
     *
     * Get the null object serialize result byte[] of Serialization from the cache,
     * if not, generate it first.
     *
     * @param s Serialization Instances
     * @return serialize result of null object
     */
    public static byte[] getNullBytesOf(Serialization s) {
        return ConcurrentHashMapUtils.computeIfAbsent(ID_NULLBYTES_MAP, s.getContentTypeId(), k -> {
            // Pre-generated Null object bytes
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] nullBytes = new byte[0];
            try {
                ObjectOutput out = s.serialize(null, baos);
                out.writeObject(null);
                out.flushBuffer();
                nullBytes = baos.toByteArray();
                baos.close();
            } catch (Exception e) {
                logger.warn(
                        TRANSPORT_FAILED_SERIALIZATION,
                        "",
                        "",
                        "Serialization extension " + s.getClass().getName()
                                + " not support serializing null object, return an empty bytes instead.");
            }
            return nullBytes;
        });
    }

    /**
     * 其中读取缓冲区的步骤交给 {@link #getBuffer}。
     *
     * Read all payload to byte[]
     *
     * @param is
     * @return
     * @throws IOException
     */
    public static byte[] getPayload(InputStream is) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = getBuffer(is.available());
        int len;
        while ((len = is.read(buffer)) > -1) {
            baos.write(buffer, 0, len);
        }
        baos.flush();
        return baos.toByteArray();
    }

    /**
     * 读取缓冲区。{@code size <= bytes.length} 成立时返回 {@code bytes}。
     *
     * @param size 大小
     * @return 缓冲区
     */
    private static byte[] getBuffer(int size) {
        byte[] bytes = TL_BUFFER.get();
        if (size <= bytes.length) {
            return bytes;
        }
        return new byte[size];
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code Arrays.equals(payload, getNullBytesOf(getSerializationById(proto)))}。
     *
     * Check if payload is null object serialize result byte[] of serialization
     *
     * @param payload
     * @param proto
     * @return
     */
    public static boolean isHeartBeat(byte[] payload, byte proto) {
        return Arrays.equals(payload, getNullBytesOf(getSerializationById(proto)));
    }

    /**
     * 检查序列化方式。相关处理委托给 {@code UrlUtils.allSerializations}。
     *
     * @param requestSerializeName 请求序列化名称
     * @param url 本次操作使用的 URL
     */
    public static void checkSerialization(String requestSerializeName, URL url) throws IOException {
        Collection<String> all = UrlUtils.allSerializations(url);
        checkSerialization(requestSerializeName, all);
    }

    /**
     * 检查序列化方式。
     *
     * @param requestSerializeName 请求序列化名称
     */
    public static void checkSerialization(String requestSerializeName, Collection<String> allSerializeName)
            throws IOException {
        for (String serialization : allSerializeName) {
            if (serialization.equals(requestSerializeName)) {
                return;
            }
        }
        throw new IOException("Unexpected serialization type:" + requestSerializeName
                + " received from network, please check if the peer send the right id.");
    }
}
