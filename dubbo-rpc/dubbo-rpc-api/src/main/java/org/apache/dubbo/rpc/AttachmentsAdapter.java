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
package org.apache.dubbo.rpc;

import java.util.HashMap;
import java.util.Map;

/**
 * RPC 调用中的适配器。
 *
 * This class provides map adapters to support attachments in RpcContext, Invocation and Result switch from
 * <String, String> to <String, Object>
 */
public class AttachmentsAdapter {

    /**
     * RPC 调用中的 {@code ObjectToStringMap}。承接 {@code HashMap} 的约定。
     * 主要处理入口为 {@code convert}。
     */
    public static class ObjectToStringMap extends HashMap<String, String> {
        /** 调用附加信息的索引，映射类型为 {@code Map<String, Object>}。 */
        private final Map<String, Object> attachments;

        /**
         * 构造时保存调用附加信息。
         *
         * @param attachments 调用附加信息
         */
        public ObjectToStringMap(Map<String, Object> attachments) {
            for (Entry<String, Object> entry : attachments.entrySet()) {
                String convertResult = convert(entry.getValue());
                if (convertResult != null) {
                    super.put(entry.getKey(), convertResult);
                }
            }
            this.attachments = attachments;
        }

        /**
         * 通过 {@code attachments} 记录键值映射。
         *
         * @param key 键
         * @param value 值
         */
        @Override
        public String put(String key, String value) {
            attachments.put(key, value);
            return super.put(key, value);
        }

        /**
         * 通过 {@code attachments} 移除相应条目。
         *
         * @param key 键
         */
        @Override
        public String remove(Object key) {
            attachments.remove(key);
            return super.remove(key);
        }

        /**
         * {@code obj instanceof String} 成立时返回 {@code (String) obj}。
         *
         * @param obj 对象
         */
        private String convert(Object obj) {
            if (obj instanceof String) {
                return (String) obj;
            }
            return null; // or JSON.toString(obj);
        }

        /**
         * 执行期间清空 {@code attachments}。
         */
        @Override
        public void clear() {
            attachments.clear();
            super.clear();
        }

        /**
         * 相关处理委托给 {@code attachments.putAll}。
         *
         * @param map 映射表
         */
        @Override
        public void putAll(Map<? extends String, ? extends String> map) {
            attachments.putAll(map);
            super.putAll(map);
        }
    }
}
