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
package org.apache.dubbo.remoting.exchange;

/**
 * 请求与应答的关联中的 {@code HeartBeatResponse}。
 * 承接 {@link org.apache.dubbo.remoting.exchange.Response} 的约定。
 */
public class HeartBeatResponse extends Response {
    /** 由 {@link #setProto} 更新，{@link #getProto} 读取。 */
    private byte proto;

    /**
     * 将 {@code id, version} 传给父类构造器。
     *
     * @param id 标识
     * @param version 版本
     */
    public HeartBeatResponse(long id, String version) {
        super(id, version);
    }

    /**
     * 返回字段 {@code proto}。
     */
    public byte getProto() {
        return proto;
    }

    /**
     * 将 {@code proto} 保存到字段 {@code proto}。
     */
    public void setProto(byte proto) {
        this.proto = proto;
    }
}
