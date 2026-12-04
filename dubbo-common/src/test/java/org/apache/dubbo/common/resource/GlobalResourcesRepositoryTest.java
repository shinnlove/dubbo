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
package org.apache.dubbo.common.resource;

import java.util.concurrent.ExecutorService;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.common.resource.GlobalResourcesRepository} 的测试。
 * 可从 {@code test} 查看测试输入和断言。
 *
 * {@link GlobalResourcesRepository}
 */
class GlobalResourcesRepositoryTest {

    /**
     * 验证 {@code repository.getOneoffDisposables().isEmpty()} 为真。
     */
    @Test
    void test() {
        GlobalResourcesRepository repository = GlobalResourcesRepository.getInstance();

        ExecutorService globalExecutorService = GlobalResourcesRepository.getGlobalExecutorService();
        Assertions.assertNotNull(globalExecutorService);

        GlobalDisposable globalDisposable = new GlobalDisposable();
        GlobalResourcesRepository.registerGlobalDisposable(globalDisposable);

        OneOffDisposable oneOffDisposable = new OneOffDisposable();
        repository.registerDisposable(oneOffDisposable);

        repository.destroy();
        Assertions.assertTrue(globalExecutorService.isShutdown());
        Assertions.assertTrue(globalDisposable.isDestroyed());
        Assertions.assertTrue(oneOffDisposable.isDestroyed());
        Assertions.assertTrue(
                !GlobalResourcesRepository.getGlobalReusedDisposables().isEmpty());
        Assertions.assertTrue(
                GlobalResourcesRepository.getGlobalReusedDisposables().contains(globalDisposable));
        Assertions.assertTrue(repository.getOneoffDisposables().isEmpty());
    }

    /**
     * 测试使用的 {@code GlobalDisposable}，以 {@link org.apache.dubbo.common.resource.Disposable} 作为协作契约。
     */
    class GlobalDisposable implements Disposable {

        /** 由 {@link #destroy} 更新，{@link #isDestroyed} 读取。 */
        boolean destroyed = false;

        /**
         * 将 {@code true} 保存到字段 {@code destroyed}。
         */
        @Override
        public void destroy() {
            destroyed = true;
        }

        /**
         * 读取销毁标志。
         *
         * @return 条件是否成立
         */
        public boolean isDestroyed() {
            return destroyed;
        }
    }

    /**
     * 测试使用的 {@code OneOffDisposable}，以 {@link org.apache.dubbo.common.resource.Disposable} 作为协作契约。
     */
    class OneOffDisposable implements Disposable {
        /** 由 {@link #destroy} 更新，{@link #isDestroyed} 读取。 */
        boolean destroyed = false;

        /**
         * 将 {@code true} 保存到字段 {@code destroyed}。
         */
        @Override
        public void destroy() {
            destroyed = true;
        }

        /**
         * 读取销毁标志。
         *
         * @return 条件是否成立
         */
        public boolean isDestroyed() {
            return destroyed;
        }
    }
}
