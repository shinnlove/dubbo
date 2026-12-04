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
package org.apache.dubbo.rpc.protocol.dubbo.support;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * 测试使用的 {@code RemoteService}，以 {@code Remote} 作为协作契约。
 */
public interface RemoteService extends Remote {
    /**
     * 测试服务的 {@code sayHello} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    String sayHello(String name) throws RemoteException;

    /**
     * 测试服务的 {@code getThreadName} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @return 线程名
     */
    String getThreadName() throws RemoteException;
}
