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

/**
 * Triple 协议调用中的 {@code ClassLoadUtil}。可从 {@code switchContextLoader} 查看具体处理。
 */
public class ClassLoadUtil {

    /**
     * 相关处理委托给 {@code Thread.currentThread}。
     *
     * @param loader 加载器
     */
    public static void switchContextLoader(ClassLoader loader) {
        try {
            if (loader != null && loader != Thread.currentThread().getContextClassLoader()) {
                Thread.currentThread().setContextClassLoader(loader);
            }
        } catch (SecurityException e) {
            // ignore , ForkJoinPool & jdk8 & securityManager will cause this
        }
    }
}
