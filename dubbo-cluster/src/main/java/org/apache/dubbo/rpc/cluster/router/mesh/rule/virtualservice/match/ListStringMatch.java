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
package org.apache.dubbo.rpc.cluster.router.mesh.rule.virtualservice.match;

import java.util.List;

/**
 * 保存服务网格路由规则所需的{@code oneof}。
 */
public class ListStringMatch {
    /** 由 {@link #setOneof} 更新，{@link #getOneof} 读取。 */
    private List<StringMatch> oneof;

    /**
     * 返回字段 {@code oneof}。
     */
    public List<StringMatch> getOneof() {
        return oneof;
    }

    /**
     * 将 {@code oneof} 保存到字段 {@code oneof}。
     */
    public void setOneof(List<StringMatch> oneof) {
        this.oneof = oneof;
    }

    /**
     * 判断匹配条件是否成立。相关处理委托给 {@code stringMatch.isMatch}。
     *
     * @param input 输入
     * @return 条件是否成立
     */
    public boolean isMatch(String input) {

        for (StringMatch stringMatch : oneof) {
            if (stringMatch.isMatch(input)) {
                return true;
            }
        }
        return false;
    }
}
