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
package org.apache.dubbo.config.spring.context;

import java.util.HashSet;
import java.util.Set;

/**
 * 保存Spring 容器中的服务配置所需的{@code customizers}。
 *
 * Hold a set of DubboSpringInitCustomizer, for register customizers by programming.
 * <p>All customizers are store in thread local, and they will be clear after apply once.</p>
 *
 * <p>Usages:</p>
 *<pre>
 * DubboSpringInitCustomizerHolder.get().addCustomizer(context -> {...});
 * ClassPathXmlApplicationContext providerContext = new ClassPathXmlApplicationContext(..);
 * ...
 * DubboSpringInitCustomizerHolder.get().addCustomizer(context -> {...});
 * ClassPathXmlApplicationContext consumerContext = new ClassPathXmlApplicationContext(..);
 * </pre>
 */
public class DubboSpringInitCustomizerHolder {

    /** 由 {@link #get} 查询的{@code ThreadLocal<DubboSpringInitCustomizerHolder>}。 */
    private static final ThreadLocal<DubboSpringInitCustomizerHolder> holders =
            ThreadLocal.withInitial(DubboSpringInitCustomizerHolder::new);

    /**
     * 结果取自 {@code holders.get()}。
     */
    public static DubboSpringInitCustomizerHolder get() {
        return holders.get();
    }

    /** 由 {@link #clearCustomizers} 更新，{@link #getCustomizers} 读取。 */
    private Set<DubboSpringInitCustomizer> customizers = new HashSet<>();

    /**
     * 将处理委托给下层对象。具体调用 {@code this.customizers.add(customizer)}。
     */
    public void addCustomizer(DubboSpringInitCustomizer customizer) {
        this.customizers.add(customizer);
    }

    /**
     * 将 {@code new HashSet<>()} 保存到字段 {@code customizers}。
     */
    public void clearCustomizers() {
        this.customizers = new HashSet<>();
    }

    /**
     * 返回字段 {@code customizers}。
     */
    public Set<DubboSpringInitCustomizer> getCustomizers() {
        return customizers;
    }
}
