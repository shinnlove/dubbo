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
package org.apache.dubbo.metadata.tools;

/**
 * 测试使用的 {@code Parent}，以 {@link org.apache.dubbo.metadata.tools.Ancestor} 作为协作契约。
 */
public class Parent extends Ancestor {

    /** 由 {@code setB} 更新，{@code getB} 读取。 */
    private byte b;

    /** 由 {@code setS} 更新，{@code getS} 读取。 */
    private short s;

    /** 由 {@code setI} 更新，{@code getI} 读取。 */
    private int i;

    /** 由 {@code setL} 更新，{@code getL} 读取。 */
    private long l;

    /**
     * 返回字段 {@code b}。
     */
    public byte getB() {
        return b;
    }

    /**
     * 将 {@code b} 保存到字段 {@code b}。
     */
    public void setB(byte b) {
        this.b = b;
    }

    /**
     * 返回字段 {@code s}。
     */
    public short getS() {
        return s;
    }

    /**
     * 将 {@code s} 保存到字段 {@code s}。
     */
    public void setS(short s) {
        this.s = s;
    }

    /**
     * 返回字段 {@code i}。
     */
    public int getI() {
        return i;
    }

    /**
     * 将 {@code i} 保存到字段 {@code i}。
     */
    public void setI(int i) {
        this.i = i;
    }

    /**
     * 返回字段 {@code l}。
     */
    public long getL() {
        return l;
    }

    /**
     * 将 {@code l} 保存到字段 {@code l}。
     */
    public void setL(long l) {
        this.l = l;
    }
}
