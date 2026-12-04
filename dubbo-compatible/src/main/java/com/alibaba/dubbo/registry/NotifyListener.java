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
package com.alibaba.dubbo.registry;

import java.util.List;
import java.util.stream.Collectors;

import com.alibaba.dubbo.common.DelegateURL;
import com.alibaba.dubbo.common.URL;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.registry.NotifyListener}。
 */
@Deprecated
public interface NotifyListener {

    /**
     * 实现 {@code notify} 时以URL集合为输入。
     *
     * @param urls URL集合
     */
    void notify(List<URL> urls);

    /**
     * 服务注册与发现中的监听器。承接 {@link com.alibaba.dubbo.registry.NotifyListener} 的约定。
     */
    class CompatibleNotifyListener implements NotifyListener {

        /** 监听器。 */
        private org.apache.dubbo.registry.NotifyListener listener;

        /**
         * 构造时保存监听器。
         *
         * @param listener 监听器
         */
        public CompatibleNotifyListener(org.apache.dubbo.registry.NotifyListener listener) {
            this.listener = listener;
        }

        /**
         * 相关处理委托给 {@code listener.notify}。
         *
         * @param urls URL集合
         * @see com.alibaba.dubbo.registry.NotifyListener#notify
         */
        @Override
        public void notify(List<URL> urls) {
            if (listener != null) {
                listener.notify(urls.stream().map(url -> url.getOriginalURL()).collect(Collectors.toList()));
            }
        }
    }

    /**
     * 服务注册与发现中的监听器。承接 {@link org.apache.dubbo.registry.NotifyListener} 的约定。
     */
    class ReverseCompatibleNotifyListener implements org.apache.dubbo.registry.NotifyListener {

        /** 监听器。 */
        private NotifyListener listener;

        /**
         * 构造时保存监听器。
         *
         * @param listener 监听器
         */
        public ReverseCompatibleNotifyListener(NotifyListener listener) {
            this.listener = listener;
        }

        /**
         * 相关处理委托给 {@code listener.notify}。
         *
         * @param urls URL集合
         * @see org.apache.dubbo.registry.NotifyListener#notify
         */
        @Override
        public void notify(List<org.apache.dubbo.common.URL> urls) {
            if (listener != null) {
                listener.notify(urls.stream().map(url -> new DelegateURL(url)).collect(Collectors.toList()));
            }
        }
    }
}
