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
package org.apache.dubbo.remoting.http12;

import org.apache.dubbo.remoting.http12.exception.DecodeException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * HTTP 消息与传输中的 {@code CompositeInputStream}。承接 {@code InputStream} 的约定。
 * 主要处理入口为 {@code read}。
 */
public class CompositeInputStream extends InputStream {

    /** 在 {@link #addInputStream} 中通过 {@code offer} 访问的 {@code Queue}。 */
    private final Queue<InputStream> inputStreams = new ConcurrentLinkedQueue<>();

    /** 总数可用状态。 */
    private int totalAvailable = 0;

    /** 读下标。 */
    private int readIndex = 0;

    /**
     * 添加输入流。相关处理委托给 {@code inputStreams.offer}。
     *
     * @param inputStream 输入流
     */
    public void addInputStream(InputStream inputStream) {
        inputStreams.offer(inputStream);
        try {
            totalAvailable += inputStream.available();
        } catch (IOException e) {
            throw new DecodeException(e);
        }
    }

    /**
     * 内部调用 {@link #releaseHeadStream}。
     */
    @Override
    public int read() throws IOException {
        InputStream inputStream;
        while ((inputStream = inputStreams.peek()) != null) {
            int available = inputStream.available();
            if (available == 0) {
                releaseHeadStream();
                continue;
            }
            int read = inputStream.read();
            if (read != -1) {
                ++readIndex;
                releaseIfNecessary(inputStream);
                return read;
            }
            releaseHeadStream();
        }
        return -1;
    }

    /**
     * {@code b}为空时抛出 {@code NullPointerException}。
     * 内部调用 {@link #releaseHeadStream}。
     */
    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        if (b == null) {
            throw new NullPointerException();
        } else if (off < 0 || len < 0 || len > b.length - off) {
            throw new IndexOutOfBoundsException();
        } else if (len == 0) {
            return 0;
        }

        int total = 0;
        InputStream inputStream;
        while ((inputStream = inputStreams.peek()) != null) {
            int available = inputStream.available();
            if (available == 0) {
                releaseHeadStream();
                continue;
            }

            int read = inputStream.read(b, off + total, Math.min(len - total, available));
            if (read != -1) {
                total += read;
                readIndex += read;
                releaseIfNecessary(inputStream);

                if (total == len) {
                    return total;
                }
            } else {
                releaseHeadStream();
            }
        }

        return total > 0 ? total : -1;
    }

    /**
     * 返回路径中使用 {@code totalAvailable - readIndex} 作为结果。
     */
    @Override
    public int available() {
        return totalAvailable - readIndex;
    }

    /**
     * 执行期间关闭 {@code inputStream}。
     */
    @Override
    public void close() throws IOException {
        IOException firstException = null;
        InputStream inputStream;
        while ((inputStream = inputStreams.poll()) != null) {
            try {
                inputStream.close();
            } catch (IOException e) {
                if (firstException == null) {
                    firstException = e;
                } else {
                    firstException.addSuppressed(e);
                }
            }
        }
        if (firstException != null) {
            throw firstException;
        }
    }

    /**
     * 执行期间关闭 {@code removeStream}。
     */
    private void releaseHeadStream() {
        InputStream removeStream = inputStreams.poll();
        if (removeStream != null) {
            try {
                removeStream.close();
            } catch (IOException ignore) {
                // ignore
            }
        }
    }

    /**
     * 内部调用 {@link #releaseHeadStream}。
     *
     * @param inputStream 输入流
     */
    private void releaseIfNecessary(InputStream inputStream) throws IOException {
        int available = inputStream.available();
        if (available == 0) {
            releaseHeadStream();
        }
    }
}
