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
package org.apache.dubbo.remoting.transport.netty4;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 测试使用的 {@code DemoServiceImpl}，以 {@link org.apache.dubbo.remoting.transport.netty4.DemoService} 作为协作契约。
 *
 * <code>TestServiceImpl</code>
 */
public class DemoServiceImpl implements DemoService {
    /** 记录 DemoServiceImpl 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(DemoServiceImpl.class);

    public void sayHello(String name) {
        logger.info("hello {}", name);
    }

    /**
     * 返回路径中使用 {@code a + b} 作为结果。
     */
    public int plus(int a, int b) {
        return a + b;
    }
}
