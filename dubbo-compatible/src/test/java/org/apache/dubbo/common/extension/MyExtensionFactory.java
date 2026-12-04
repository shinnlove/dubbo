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
package org.apache.dubbo.common.extension;

import com.alibaba.dubbo.common.extension.ExtensionFactory;

/**
 * 测试使用的 {@code MyExtensionFactory}，以 {@link com.alibaba.dubbo.common.extension.ExtensionFactory} 作为协作契约。
 */
public class MyExtensionFactory implements ExtensionFactory {

    /**
     * 读取扩展。
     * {@code type == InjectObject.class} 成立时返回 {@code (T) new InjectObject(name)}。
     *
     * @param type 类型
     * @param name 名称
     * @return 扩展
     */
    @Override
    public <T> T getExtension(final Class<T> type, final String name) {
        if (type == InjectObject.class) {
            return (T) new InjectObject(name);
        }
        return null;
    }

    public static class InjectObject {

        /** 测试使用的名称。 */
        private final String name;

        /**
         * 构造时保存名称。
         *
         * @param name 名称
         */
        public InjectObject(final String name) {
            this.name = name;
        }
    }
}
