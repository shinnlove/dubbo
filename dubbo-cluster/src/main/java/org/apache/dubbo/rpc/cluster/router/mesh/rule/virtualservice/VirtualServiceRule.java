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
package org.apache.dubbo.rpc.cluster.router.mesh.rule.virtualservice;

import org.apache.dubbo.rpc.cluster.router.mesh.rule.BaseRule;

/**
 * 服务网格路由规则中的 {@code VirtualServiceRule}。
 * 承接 {@link org.apache.dubbo.rpc.cluster.router.mesh.rule.BaseRule} 的约定。
 */
public class VirtualServiceRule extends BaseRule {
    /** 由 {@link #setSpec} 更新，{@link #getSpec} 读取。 */
    private VirtualServiceSpec spec;

    /**
     * 返回字段 {@code spec}。
     */
    public VirtualServiceSpec getSpec() {
        return spec;
    }

    /**
     * 将 {@code spec} 保存到字段 {@code spec}。
     */
    public void setSpec(VirtualServiceSpec spec) {
        this.spec = spec;
    }

    /**
     * 转换为字符串。
     *
     * @see org.apache.dubbo.rpc.cluster.router.mesh.rule.BaseRule#toString
     */
    @Override
    public String toString() {
        return "VirtualServiceRule{" + "base=" + super.toString() + ", spec=" + spec + '}';
    }
}
