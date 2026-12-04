/*
 * Copyright 2012 The Netty Project
 *
 * The Netty Project licenses this file to you under the Apache License,
 * version 2.0 (the "License"); you may not use this file except in compliance
 * with the License. You may obtain a copy of the License at:
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations
 * under the License.
 */

package org.apache.dubbo.common.timer;

/**
 * Dubbo 公共组件的接口。调用方可通过 {@code timer} 使用这一契约。
 *
 * A handle associated with a {@link TimerTask} that is returned by a
 * {@link Timer}.
 */
public interface Timeout {

    /**
     * 实现 {@code timer} 时返回 {@code Timer} 类型的结果。
     *
     * Returns the {@link Timer} that created this handle.
     */
    Timer timer();

    /**
     * 实现 {@code task} 时返回 {@code TimerTask} 类型的结果。
     *
     * Returns the {@link TimerTask} which is associated with this handle.
     */
    TimerTask task();

    /**
     * 实现 {@code isExpired} 时返回 {@code boolean} 类型的结果。
     *
     * Returns {@code true} if and only if the {@link TimerTask} associated
     * with this handle has been expired.
     *
     * @return 条件是否成立
     */
    boolean isExpired();

    /**
     * 实现 {@code isCancelled} 时返回 {@code boolean} 类型的结果。
     *
     * Returns {@code true} if and only if the {@link TimerTask} associated
     * with this handle has been cancelled.
     *
     * @return 条件是否成立
     */
    boolean isCancelled();

    /**
     * 实现 {@code cancel} 时返回 {@code boolean} 类型的结果。
     *
     * Attempts to cancel the {@link TimerTask} associated with this handle.
     * If the task has been executed or cancelled already, it will return with
     * no side effect.
     *
     * @return True if the cancellation completed successfully, otherwise false
     */
    boolean cancel();
}
