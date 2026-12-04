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
package org.apache.dubbo.rpc.cluster.router;

import org.apache.dubbo.common.utils.ConcurrentHashSet;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 保存消费者的候选地址路由所需的启用开关、启用标志服务、偏移量。
 */
public class RouterSnapshotSwitcher {
    /** 启用开关。由 {@link #addEnabledService} 更新，{@code isEnable} 读取。 */
    private volatile boolean enable;

    /** 启用标志服务。 */
    private final Set<String> enabledService = new ConcurrentHashSet<>();

    private static final int MAX_LENGTH = 1 << 5; // 2 ^ 5 = 31

    /** 偏移量。 */
    private final AtomicInteger offset = new AtomicInteger(0);

    /** 由 {@link #addEnabledService} 更新的状态。 */
    private volatile String[] recentSnapshot = new String[MAX_LENGTH];

    /**
     * 读取启用开关。
     *
     * @return 条件是否成立
     */
    public boolean isEnable() {
        return enable;
    }

    /**
     * 添加启用标志服务。通过 {@code enabledService} 追加条目。
     *
     * @param service 服务
     */
    public synchronized void addEnabledService(String service) {
        enabledService.add(service);
        enable = true;
        recentSnapshot = new String[MAX_LENGTH];
    }

    /**
     * 判断启用开关条件是否成立。判定条件为 {@code enabledService.contains(service)}。
     *
     * @param service 服务
     * @return 条件是否成立
     */
    public boolean isEnable(String service) {
        return enabledService.contains(service);
    }

    /**
     * 移除启用标志服务。通过 {@code enabledService} 移除相应条目。
     *
     * @param service 服务
     */
    public synchronized void removeEnabledService(String service) {
        enabledService.remove(service);
        enable = enabledService.size() > 0;
        recentSnapshot = new String[MAX_LENGTH];
    }

    /**
     * 读取启用标志服务。结果取自 {@code Collections.unmodifiableSet(enabledService)}。
     *
     * @return 启用标志服务
     */
    public synchronized Set<String> getEnabledService() {
        return Collections.unmodifiableSet(enabledService);
    }

    /**
     * 执行期间递增 {@code offset}。
     */
    public void setSnapshot(String snapshot) {
        if (enable) {
            // lock free
            recentSnapshot[offset.getAndIncrement() % MAX_LENGTH] = System.currentTimeMillis() + " - " + snapshot;
        }
    }

    /**
     * 返回路径中使用 {@code clonedSnapshot} 作为结果。
     */
    public String[] cloneSnapshot() {
        String[] clonedSnapshot = new String[MAX_LENGTH];
        for (int i = 0; i < MAX_LENGTH; i++) {
            clonedSnapshot[i] = recentSnapshot[i];
        }
        return clonedSnapshot;
    }
}
