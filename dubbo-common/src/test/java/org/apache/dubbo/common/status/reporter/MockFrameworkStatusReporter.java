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
package org.apache.dubbo.common.status.reporter;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试使用的 {@code MockFrameworkStatusReporter}，以 {@link org.apache.dubbo.common.status.reporter.FrameworkStatusReporter} 作为协作契约。
 */
public class MockFrameworkStatusReporter implements FrameworkStatusReporter {
    /** 保存 {@link #getReportContent} 返回的值。 */
    Map<String, Object> reportContent = new HashMap<>();

    /**
     * 将处理委托给下层对象。具体调用 {@code reportContent.put(type, obj)}。
     *
     * @param type 类型
     * @param obj 对象
     */
    @Override
    public void report(String type, Object obj) {
        reportContent.put(type, obj);
    }

    /**
     * 返回字段 {@code reportContent}。
     */
    public Map<String, Object> getReportContent() {
        return reportContent;
    }
}
