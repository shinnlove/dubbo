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
package org.apache.dubbo.rpc.protocol.tri.compressor;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.rpc.protocol.tri.compressor.Identity} 的测试。
 * 可从 {@code getMessageEncoding} 查看测试输入和断言。
 */
class IdentityTest {

    /**
     * 核对 {@code Identity.IDENTITY.getMessageEncoding()} 的结果，预期为 {@code "identity"}。
     */
    @Test
    void getMessageEncoding() {
        Assertions.assertEquals("identity", Identity.IDENTITY.getMessageEncoding());
    }

    /**
     * 核对 {@code compressed} 的结果，预期为 {@code input}。
     */
    @Test
    void compress() {
        byte[] input = new byte[] {1, 2, 3, 4, 5};
        final byte[] compressed = Identity.IDENTITY.compress(input);
        Assertions.assertEquals(input, compressed);
    }

    /**
     * 核对 {@code decompressed} 的结果，预期为 {@code input}。
     */
    @Test
    void decompress() {
        byte[] input = new byte[] {1, 2, 3, 4, 5};
        final byte[] decompressed = Identity.IDENTITY.decompress(input);
        Assertions.assertEquals(input, decompressed);
    }
}
