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
package org.apache.dubbo.common.beans.model;

import org.apache.dubbo.common.resource.Disposable;
import org.apache.dubbo.rpc.model.FrameworkModel;

/**
 * 测试使用的 {@code FooBeanWithFrameworkModel}，以 {@link org.apache.dubbo.common.resource.Disposable} 作为协作契约。
 */
public class FooBeanWithFrameworkModel implements Disposable {
    /** 保存 {@link #getFrameworkModel} 返回的值。 */
    private FrameworkModel frameworkModel;

    /** 由 {@link #destroy} 更新，{@link #isDestroyed} 读取。 */
    private boolean destroyed;

    /**
     * 构造时保存框架作用域模型。
     *
     * @param frameworkModel 框架作用域模型
     */
    public FooBeanWithFrameworkModel(FrameworkModel frameworkModel) {
        this.frameworkModel = frameworkModel;
    }

    /**
     * 读取框架作用域模型。
     *
     * @return 框架作用域模型
     */
    public FrameworkModel getFrameworkModel() {
        return frameworkModel;
    }

    /**
     * 将 {@code true} 保存到字段 {@code destroyed}。
     */
    @Override
    public void destroy() {
        this.destroyed = true;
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
