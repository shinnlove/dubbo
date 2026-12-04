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
package org.apache.dubbo.common.compiler.support;

import org.apache.dubbo.common.compiler.Compiler;
import org.apache.dubbo.common.extension.Adaptive;
import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ScopeModelAware;

/**
 * 在 Dubbo SPI 配置中以 {@code adaptive} 登记到 {@link org.apache.dubbo.common.compiler.Compiler}。
 * 所在模块负责自适应扩展的运行时编译。
 *
 * AdaptiveCompiler. (SPI, Singleton, ThreadSafe)
 */
@Adaptive
public class AdaptiveCompiler implements Compiler, ScopeModelAware {
    /** 框架作用域模型。由 {@link #setFrameworkModel} 更新的状态。 */
    private FrameworkModel frameworkModel;

    /**
     * 设置框架作用域模型。
     *
     * @param frameworkModel 框架作用域模型
     * @see org.apache.dubbo.rpc.model.ScopeModelAware#setFrameworkModel
     */
    @Override
    public void setFrameworkModel(FrameworkModel frameworkModel) {
        this.frameworkModel = frameworkModel;
    }

    private static volatile String DEFAULT_COMPILER;

    /**
     * 将 {@code compiler} 保存到字段 {@code DEFAULT_COMPILER}。
     */
    public static void setDefaultCompiler(String compiler) {
        DEFAULT_COMPILER = compiler;
    }

    /**
     * 相关处理委托给 {@code frameworkModel.getExtensionLoader}。
     *
     * @param code 代码
     * @param classLoader 类加载器
     * @see org.apache.dubbo.common.compiler.Compiler
     */
    @Override
    public Class<?> compile(Class<?> neighbor, String code, ClassLoader classLoader) {
        Compiler compiler;
        ExtensionLoader<Compiler> loader = frameworkModel.getExtensionLoader(Compiler.class);
        String name = DEFAULT_COMPILER; // copy reference
        if (name != null && name.length() > 0) {
            compiler = loader.getExtension(name);
        } else {
            compiler = loader.getDefaultExtension();
        }
        return compiler.compile(neighbor, code, classLoader);
    }
}
