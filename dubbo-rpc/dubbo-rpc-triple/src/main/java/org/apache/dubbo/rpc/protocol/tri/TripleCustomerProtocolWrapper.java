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
package org.apache.dubbo.rpc.protocol.tri;

import org.apache.dubbo.common.utils.Assert;
import org.apache.dubbo.common.utils.CollectionUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Triple 协议调用中的包装器。处理入口为 {@code readRawVarint32}。
 */
public class TripleCustomerProtocolWrapper {

    /**
     * 生成标签。
     *
     * @param fieldNumber 字段数值
     */
    static int makeTag(int fieldNumber, int wireType) {
        return fieldNumber << 3 | wireType;
    }

    /**
     * 内部调用 {@link #varIntComputeLength}。
     */
    public static byte[] varIntEncode(int val) {
        byte[] data = new byte[varIntComputeLength(val)];
        for (int i = 0; i < data.length - 1; i++) {
            data[i] = (byte) ((val & 0x7F) | 0x80);
            val = val >>> 7;
        }
        data[data.length - 1] = (byte) (val);
        return data;
    }

    /**
     * {@code val == 0} 成立时返回 {@code 1}。
     */
    public static int varIntComputeLength(int val) {
        if (val == 0) {
            return 1;
        }
        int length = 0;
        while (val != 0) {
            val = val >>> 7;
            length++;
        }
        return length;
    }

    /**
     * 相关处理委托给 {@code byteBuffer.position}。
     *
     * @param byteBuffer 字节缓冲区
     */
    public static int readRawVarint32(ByteBuffer byteBuffer) {
        int val = 0;
        int currentPosition = byteBuffer.position();
        int varIntLength = 1;
        byte currentByte = byteBuffer.get();
        while ((currentByte & 0XF0) >> 7 == 1) {
            varIntLength++;
            currentByte = byteBuffer.get();
        }

        for (int index = currentPosition + varIntLength - 1; index >= currentPosition; index--) {
            val = val << 7;
            val = val | (byteBuffer.get(index) & 0x7F);
        }
        byteBuffer.position(currentPosition + varIntLength);
        return val;
    }

    /**
     * 相关处理委托给 {@code inputStream.read}。
     *
     * @param inputStream 输入流
     */
    public static int readRawVarint32(InputStream inputStream) throws IOException {
        int result = 0;
        int shift = 0;
        while (shift < 35) {
            int b = inputStream.read();
            if (b == -1) {
                throw new IOException("Unexpected end of stream while reading varint");
            }
            result |= (b & 0x7F) << shift;
            if ((b & 0x80) == 0) {
                return result;
            }
            shift += 7;
        }
        throw new IOException("Malformed varint");
    }

    /**
     * 相关处理委托给 {@code inputStream.read}。
     *
     * @param inputStream 输入流
     */
    private static byte[] readExactly(InputStream inputStream, int n) throws IOException {
        byte[] data = new byte[n];
        int offset = 0;
        while (offset < n) {
            int read = inputStream.read(data, offset, n - offset);
            if (read == -1) {
                throw new IOException("Unexpected end of stream, expected " + n + " bytes but got " + offset);
            }
            offset += read;
        }
        return data;
    }

    /**
     * 返回路径中使用 {@code tag >> 3} 作为结果。
     *
     * @param tag 标签
     */
    public static int extractFieldNumFromTag(int tag) {
        return tag >> 3;
    }

    /**
     * 返回路径中使用 {@code tag & 0X07} 作为结果。
     *
     * @param tag 标签
     */
    public static int extractWireTypeFromTag(int tag) {
        return tag & 0X07;
    }

    /**
     * Triple 协议调用中的包装器。处理入口为 {@code parseFrom}。
     */
    public static final class TripleResponseWrapper {
        /** 序列化类型。保存 {@link #getSerializeType} 返回的值。 */
        private String serializeType;

        /** 数据。保存 {@link #getData} 返回的值。 */
        private byte[] data;

        /** 类型。保存 {@link #getType} 返回的值。 */
        private String type;

        /**
         * 读取序列化类型。
         *
         * @return 序列化类型
         */
        public String getSerializeType() {
            return serializeType;
        }

        /**
         * 读取数据。
         *
         * @return 数据
         */
        public byte[] getData() {
            return data;
        }

        /**
         * 读取类型。
         *
         * @return 类型
         */
        public String getType() {
            return type;
        }

        /**
         * 相关处理委托给 {@code ByteBuffer.wrap}。
         *
         * @param data 数据
         */
        public static TripleResponseWrapper parseFrom(byte[] data) {
            TripleResponseWrapper tripleResponseWrapper = new TripleResponseWrapper();
            ByteBuffer byteBuffer = ByteBuffer.wrap(data);
            while (byteBuffer.position() < byteBuffer.limit()) {
                int tag = readRawVarint32(byteBuffer);
                int fieldNum = extractFieldNumFromTag(tag);
                int wireType = extractWireTypeFromTag(tag);
                if (wireType != 2) {
                    throw new RuntimeException(
                            String.format("unexpected wireType, expect %d realType %d", 2, wireType));
                }
                if (fieldNum == 1) {
                    int serializeTypeLength = readRawVarint32(byteBuffer);
                    byte[] serializeTypeBytes = new byte[serializeTypeLength];
                    byteBuffer.get(serializeTypeBytes, 0, serializeTypeLength);
                    tripleResponseWrapper.serializeType = new String(serializeTypeBytes);
                } else if (fieldNum == 2) {
                    int dataLength = readRawVarint32(byteBuffer);
                    byte[] dataBytes = new byte[dataLength];
                    byteBuffer.get(dataBytes, 0, dataLength);
                    tripleResponseWrapper.data = dataBytes;
                } else if (fieldNum == 3) {
                    int typeLength = readRawVarint32(byteBuffer);
                    byte[] typeBytes = new byte[typeLength];
                    byteBuffer.get(typeBytes, 0, typeLength);
                    tripleResponseWrapper.type = new String(typeBytes);
                } else {
                    throw new RuntimeException("fieldNum should in (1,2,3)");
                }
            }
            return tripleResponseWrapper;
        }

        /**
         * 转换为字节数组。通过 {@code byteBuffer} 记录键值映射。
         */
        public byte[] toByteArray() {
            int totalSize = 0;

            int serializeTypeTag = makeTag(1, 2);
            byte[] serializeTypeTagBytes = varIntEncode(serializeTypeTag);
            byte[] serializeTypeBytes = serializeType.getBytes(StandardCharsets.UTF_8);
            byte[] serializeTypeLengthVarIntEncodeBytes = varIntEncode(serializeTypeBytes.length);
            totalSize += serializeTypeTagBytes.length
                    + serializeTypeLengthVarIntEncodeBytes.length
                    + serializeTypeBytes.length;

            int dataTag = makeTag(2, 2);
            if (data != null) {
                totalSize += varIntComputeLength(dataTag) + varIntComputeLength(data.length) + data.length;
            }

            int typeTag = makeTag(3, 2);
            byte[] typeTagBytes = varIntEncode(typeTag);
            byte[] typeBytes = type.getBytes(StandardCharsets.UTF_8);
            byte[] typeLengthVarIntEncodeBytes = varIntEncode(typeBytes.length);
            totalSize += typeTagBytes.length + typeLengthVarIntEncodeBytes.length + typeBytes.length;

            ByteBuffer byteBuffer = ByteBuffer.allocate(totalSize);
            byteBuffer
                    .put(serializeTypeTagBytes)
                    .put(serializeTypeLengthVarIntEncodeBytes)
                    .put(serializeTypeBytes);
            if (data != null) {
                byteBuffer
                        .put(varIntEncode(dataTag))
                        .put(varIntEncode(data.length))
                        .put(data);
            }
            byteBuffer.put(typeTagBytes).put(typeLengthVarIntEncodeBytes).put(typeBytes);
            return byteBuffer.array();
        }

        /**
         * 相关处理委托给 {@code inputStream.read}。
         *
         * @param inputStream 输入流
         */
        public static TripleResponseWrapper parseFrom(InputStream inputStream) throws IOException {
            TripleResponseWrapper tripleResponseWrapper = new TripleResponseWrapper();
            int b;
            while ((b = inputStream.read()) != -1) {
                int tag = b;
                if ((b & 0x80) != 0) {
                    int shift = 7;
                    tag = b & 0x7F;
                    while (shift < 35) {
                        b = inputStream.read();
                        if (b == -1) {
                            throw new IOException("Unexpected end of stream while reading tag");
                        }
                        tag |= (b & 0x7F) << shift;
                        if ((b & 0x80) == 0) {
                            break;
                        }
                        shift += 7;
                    }
                }

                int fieldNum = extractFieldNumFromTag(tag);
                int wireType = extractWireTypeFromTag(tag);
                if (wireType != 2) {
                    throw new RuntimeException(
                            String.format("unexpected wireType, expect %d realType %d", 2, wireType));
                }

                int length = readRawVarint32(inputStream);
                byte[] fieldData = readExactly(inputStream, length);

                if (fieldNum == 1) {
                    tripleResponseWrapper.serializeType = new String(fieldData);
                } else if (fieldNum == 2) {
                    tripleResponseWrapper.data = fieldData;
                } else if (fieldNum == 3) {
                    tripleResponseWrapper.type = new String(fieldData);
                } else {
                    throw new RuntimeException("fieldNum should in (1,2,3)");
                }
            }
            return tripleResponseWrapper;
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code outputStream.write(toByteArray())}。
         *
         * @param outputStream 输出流
         */
        public void writeTo(OutputStream outputStream) throws IOException {
            outputStream.write(toByteArray());
        }

        /**
         * Triple 协议调用中的构建器。处理入口为 {@code build}。
         */
        public static final class Builder {
            /** 序列化类型。由 {@link #setSerializeType} 更新的状态。 */
            private String serializeType;

            /** 数据。由 {@link #setData} 更新的状态。 */
            private byte[] data;

            /** 类型。由 {@link #setType} 更新的状态。 */
            private String type;

            /**
             * 设置序列化类型。返回当前对象以便连续配置。
             *
             * @param serializeType 序列化类型
             */
            public Builder setSerializeType(String serializeType) {
                this.serializeType = serializeType;
                return this;
            }

            /**
             * 设置数据。返回当前对象以便连续配置。
             *
             * @param data 数据
             */
            public Builder setData(byte[] data) {
                this.data = data;
                return this;
            }

            /**
             * 设置类型。返回当前对象以便连续配置。
             *
             * @param type 类型
             */
            public Builder setType(String type) {
                this.type = type;
                return this;
            }

            /**
             * 新建并返回 {@code Builder}。
             */
            public static Builder newBuilder() {
                return new Builder();
            }

            /**
             * 返回路径中使用 {@code tripleResponseWrapper} 作为结果。
             */
            public TripleResponseWrapper build() {
                Assert.notNull(serializeType, "serializeType can not be null");
                Assert.notNull(type, "type can not be null");
                TripleResponseWrapper tripleResponseWrapper = new TripleResponseWrapper();
                tripleResponseWrapper.data = this.data;
                tripleResponseWrapper.serializeType = this.serializeType;
                tripleResponseWrapper.type = this.type;
                return tripleResponseWrapper;
            }
        }
    }

    /**
     * Triple 协议调用中的包装器。处理入口为 {@code parseFrom}。
     */
    public static final class TripleRequestWrapper {

        /** 序列化类型。保存 {@link #getSerializeType} 返回的值。 */
        private String serializeType;

        /** 实参数组。保存 {@link #getArgs} 返回的值。 */
        private List<byte[]> args;

        /** 保存 {@link #getArgTypes} 返回的值。 */
        private List<String> argTypes;

        /**
         * 读取序列化类型。
         *
         * @return 序列化类型
         */
        public String getSerializeType() {
            return serializeType;
        }

        /**
         * 读取实参数组。
         *
         * @return 实参数组
         */
        public List<byte[]> getArgs() {
            return args;
        }

        /**
         * 返回字段 {@code argTypes}。
         */
        public List<String> getArgTypes() {
            return argTypes;
        }

        public TripleRequestWrapper() {}

        /**
         * 通过 {@code tripleRequestWrapper.args} 追加条目。
         *
         * @param data 数据
         */
        public static TripleRequestWrapper parseFrom(byte[] data) {
            TripleRequestWrapper tripleRequestWrapper = new TripleRequestWrapper();
            ByteBuffer byteBuffer = ByteBuffer.wrap(data);
            tripleRequestWrapper.args = new ArrayList<>();
            tripleRequestWrapper.argTypes = new ArrayList<>();
            while (byteBuffer.position() < byteBuffer.limit()) {
                int tag = readRawVarint32(byteBuffer);
                int fieldNum = extractFieldNumFromTag(tag);
                int wireType = extractWireTypeFromTag(tag);
                if (wireType != 2) {
                    throw new RuntimeException(
                            String.format("unexpected wireType, expect %d realType %d", 2, wireType));
                }
                if (fieldNum == 1) {
                    int serializeTypeLength = readRawVarint32(byteBuffer);
                    byte[] serializeTypeBytes = new byte[serializeTypeLength];
                    byteBuffer.get(serializeTypeBytes, 0, serializeTypeLength);
                    tripleRequestWrapper.serializeType = new String(serializeTypeBytes);
                } else if (fieldNum == 2) {
                    int argLength = readRawVarint32(byteBuffer);
                    byte[] argBytes = new byte[argLength];
                    byteBuffer.get(argBytes, 0, argLength);
                    tripleRequestWrapper.args.add(argBytes);
                } else if (fieldNum == 3) {
                    int argTypeLength = readRawVarint32(byteBuffer);
                    byte[] argTypeBytes = new byte[argTypeLength];
                    byteBuffer.get(argTypeBytes, 0, argTypeLength);
                    tripleRequestWrapper.argTypes.add(new String(argTypeBytes));
                } else {
                    throw new RuntimeException("fieldNum should in (1,2,3)");
                }
            }
            return tripleRequestWrapper;
        }

        /**
         * 转换为字节数组。通过 {@code byteBuffer} 记录键值映射。
         */
        public byte[] toByteArray() {

            int totalSize = 0;
            int serializeTypeTag = makeTag(1, 2);
            byte[] serializeTypeTagBytes = varIntEncode(serializeTypeTag);
            byte[] serializeTypeBytes = serializeType.getBytes(StandardCharsets.UTF_8);
            byte[] serializeTypeLengthVarIntEncodeBytes = varIntEncode(serializeTypeBytes.length);
            totalSize += serializeTypeTagBytes.length
                    + serializeTypeLengthVarIntEncodeBytes.length
                    + serializeTypeBytes.length;

            int argTypeTag = makeTag(3, 2);
            if (CollectionUtils.isNotEmpty(argTypes)) {
                totalSize += varIntComputeLength(argTypeTag) * argTypes.size();
                for (String argType : argTypes) {
                    byte[] argTypeBytes = argType.getBytes(StandardCharsets.UTF_8);
                    totalSize += argTypeBytes.length + varIntComputeLength(argTypeBytes.length);
                }
            }

            int argTag = makeTag(2, 2);
            if (CollectionUtils.isNotEmpty(args)) {
                totalSize += varIntComputeLength(argTag) * args.size();
                for (byte[] arg : args) {
                    totalSize += arg.length + varIntComputeLength(arg.length);
                }
            }

            ByteBuffer byteBuffer = ByteBuffer.allocate(totalSize);
            byteBuffer
                    .put(serializeTypeTagBytes)
                    .put(serializeTypeLengthVarIntEncodeBytes)
                    .put(serializeTypeBytes);

            if (CollectionUtils.isNotEmpty(args)) {
                byte[] argTagBytes = varIntEncode(argTag);
                for (byte[] arg : args) {
                    byteBuffer.put(argTagBytes).put(varIntEncode(arg.length)).put(arg);
                }
            }

            if (CollectionUtils.isNotEmpty(argTypes)) {
                byte[] argTypeTagBytes = varIntEncode(argTypeTag);
                for (String argType : argTypes) {
                    byte[] argTypeBytes = argType.getBytes(StandardCharsets.UTF_8);
                    byteBuffer
                            .put(argTypeTagBytes)
                            .put(varIntEncode(argTypeBytes.length))
                            .put(argTypeBytes);
                }
            }
            return byteBuffer.array();
        }

        /**
         * 通过 {@code tripleRequestWrapper.args} 追加条目。
         *
         * @param inputStream 输入流
         */
        public static TripleRequestWrapper parseFrom(InputStream inputStream) throws IOException {
            TripleRequestWrapper tripleRequestWrapper = new TripleRequestWrapper();
            tripleRequestWrapper.args = new ArrayList<>();
            tripleRequestWrapper.argTypes = new ArrayList<>();
            int b;
            while ((b = inputStream.read()) != -1) {
                int tag = b;
                if ((b & 0x80) != 0) {
                    int shift = 7;
                    tag = b & 0x7F;
                    while (shift < 35) {
                        b = inputStream.read();
                        if (b == -1) {
                            throw new IOException("Unexpected end of stream while reading tag");
                        }
                        tag |= (b & 0x7F) << shift;
                        if ((b & 0x80) == 0) {
                            break;
                        }
                        shift += 7;
                    }
                }

                int fieldNum = extractFieldNumFromTag(tag);
                int wireType = extractWireTypeFromTag(tag);
                if (wireType != 2) {
                    throw new RuntimeException(
                            String.format("unexpected wireType, expect %d realType %d", 2, wireType));
                }

                int length = readRawVarint32(inputStream);
                byte[] fieldData = readExactly(inputStream, length);

                if (fieldNum == 1) {
                    tripleRequestWrapper.serializeType = new String(fieldData);
                } else if (fieldNum == 2) {
                    tripleRequestWrapper.args.add(fieldData);
                } else if (fieldNum == 3) {
                    tripleRequestWrapper.argTypes.add(new String(fieldData));
                } else {
                    throw new RuntimeException("fieldNum should in (1,2,3)");
                }
            }
            return tripleRequestWrapper;
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code outputStream.write(toByteArray())}。
         *
         * @param outputStream 输出流
         */
        public void writeTo(OutputStream outputStream) throws IOException {
            outputStream.write(toByteArray());
        }

        /**
         * Triple 协议调用中的构建器。处理入口为 {@code build}。
         */
        public static final class Builder {

            /** 序列化类型。由 {@link #setSerializeType} 更新的状态。 */
            private String serializeType;

            /** 实参数组。 */
            private final List<byte[]> args = new ArrayList<>();

            /** 由 {@link #addArgTypes} 添加元素的列表字符串。 */
            private final List<String> argTypes = new ArrayList<>();

            /**
             * 设置序列化类型。返回当前对象以便连续配置。
             *
             * @param serializeType 序列化类型
             */
            public Builder setSerializeType(String serializeType) {
                this.serializeType = serializeType;
                return this;
            }

            /**
             * 通过 {@code argTypes} 追加条目。
             *
             * @param argsType 实参数组类型
             */
            public Builder addArgTypes(String argsType) {
                Assert.notEmptyString(argsType, "argsType cannot be empty.");
                argTypes.add(argsType);
                return this;
            }

            /**
             * 添加实参数组。通过 {@code args} 追加条目。
             */
            public Builder addArgs(byte[] arg) {
                args.add(arg);
                return this;
            }

            /**
             * 新建并返回 {@code Builder}。
             */
            public static Builder newBuilder() {
                return new Builder();
            }

            /**
             * 返回路径中使用 {@code tripleRequestWrapper} 作为结果。
             */
            public TripleRequestWrapper build() {
                Assert.notNull(serializeType, "serializeType can not be null");
                TripleRequestWrapper tripleRequestWrapper = new TripleRequestWrapper();
                tripleRequestWrapper.args = this.args;
                tripleRequestWrapper.argTypes = this.argTypes;
                tripleRequestWrapper.serializeType = this.serializeType;
                return tripleRequestWrapper;
            }
        }

        /**
         * 按本类型的相等规则比较两个对象。
         *
         * @return 条件是否成立
         */
        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof TripleRequestWrapper)) {
                return false;
            }
            TripleRequestWrapper that = (TripleRequestWrapper) o;
            return Objects.equals(serializeType, that.serializeType)
                    && Objects.equals(args, that.args)
                    && Objects.equals(argTypes, that.argTypes);
        }

        /**
         * 返回对象的散列值，供哈希集合定位条目。
         * 结果取自 {@code Objects.hash(serializeType, args, argTypes)}。
         */
        @Override
        public int hashCode() {
            return Objects.hash(serializeType, args, argTypes);
        }
    }
}
