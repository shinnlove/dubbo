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
package org.apache.dubbo.config.provider.impl;

import org.apache.dubbo.config.api.Box;
import org.apache.dubbo.config.api.DemoException;
import org.apache.dubbo.config.api.DemoService;
import org.apache.dubbo.config.api.User;

import java.util.List;

/**
 * 测试使用的 {@code DemoServiceImpl}，以 {@link org.apache.dubbo.config.api.DemoService} 作为协作契约。
 */
public class DemoServiceImpl implements DemoService {

    /**
     * 返回路径中使用 {@code "say:" + name} 作为结果。
     *
     * @param name 名称
     */
    public String sayName(String name) {
        return "say:" + name;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    public Box getBox() {
        return null;
    }

    public void throwDemoException() throws DemoException {
        throw new DemoException("DemoServiceImpl");
    }

    /**
     * 返回路径中使用 {@code users} 作为结果。
     */
    public List<User> getUsers(List<User> users) {
        return users;
    }

    /**
     * 返回路径中使用 {@code i} 作为结果。
     */
    public int echo(int i) {
        return i;
    }
}
