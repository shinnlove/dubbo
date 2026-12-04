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
package org.apache.dubbo.test.check.registrycenter;

/**
 * 服务注册与发现的接口。调用方可通过 {@code getConnectionAddress} 使用这一契约。
 *
 * Define the config to obtain the
 */
public interface Config {

    /**
     * 读取连接地址。结果取自 {@code getConnectionAddress1()}。
     *
     * Returns the default connection address in single registry center.
     *
     * @return 连接地址
     */
    default String getConnectionAddress() {
        return getConnectionAddress1();
    }

    /**
     * 实现 {@code getConnectionAddress1} 时返回 {@code String} 类型的结果。
     *
     * Returns the first connection address in multiple registry center.
     */
    String getConnectionAddress1();

    /**
     * 实现 {@code getConnectionAddress2} 时返回 {@code String} 类型的结果。
     *
     * Returns the second connection address in multiple registry center.
     */
    String getConnectionAddress2();

    /**
     * 读取连接地址键。
     *
     * Returns the default connection address key in single registry center.
     * <h3>How to use</h3>
     * <pre>
     * System.getProperty({@link #getConnectionAddressKey()})
     * </pre>
     *
     * @return 连接地址键
     */
    String getConnectionAddressKey();

    /**
     * 实现 {@code getConnectionAddressKey1} 时返回 {@code String} 类型的结果。
     *
     * Returns the first connection address key in multiple registry center.
     * <h3>How to use</h3>
     * <pre>
     * System.getProperty({@link #getConnectionAddressKey1()})
     * </pre>
     */
    String getConnectionAddressKey1();

    /**
     * 实现 {@code getConnectionAddressKey2} 时返回 {@code String} 类型的结果。
     *
     * Returns the second connection address key in multiple registry center.
     * <h3>How to use</h3>
     * <pre>
     * System.getProperty({@link #getConnectionAddressKey2()})
     * </pre>
     */
    String getConnectionAddressKey2();
}
