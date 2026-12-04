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
package org.apache.dubbo.metadata.annotation.processing.model;

import org.apache.dubbo.metadata.tools.Parent;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.TimeUnit;

/**
 * 测试使用的 {@code Model}，以 {@link org.apache.dubbo.metadata.tools.Parent} 作为协作契约。
 *
 * Model Object
 */
public class Model extends Parent {

    /** 由 {@code setF} 更新，{@code getF} 读取。 */
    private float f;

    /** 由 {@code setD} 更新，{@code getD} 读取。 */
    private double d;

    /** 由 {@code setTu} 更新，{@code getTu} 读取。 */
    private TimeUnit tu;

    /** 由 {@code setStr} 更新，{@code getStr} 读取。 */
    private String str;

    /** 由 {@code setBi} 更新，{@code getBi} 读取。 */
    private BigInteger bi;

    /** 由 {@code setBd} 更新，{@code getBd} 读取。 */
    private BigDecimal bd;

    /**
     * 返回字段 {@code f}。
     */
    public float getF() {
        return f;
    }

    /**
     * 将 {@code f} 保存到字段 {@code f}。
     */
    public void setF(float f) {
        this.f = f;
    }

    /**
     * 返回字段 {@code d}。
     */
    public double getD() {
        return d;
    }

    /**
     * 将 {@code d} 保存到字段 {@code d}。
     */
    public void setD(double d) {
        this.d = d;
    }

    /**
     * 返回字段 {@code tu}。
     */
    public TimeUnit getTu() {
        return tu;
    }

    /**
     * 将 {@code tu} 保存到字段 {@code tu}。
     */
    public void setTu(TimeUnit tu) {
        this.tu = tu;
    }

    /**
     * 返回字段 {@code str}。
     */
    public String getStr() {
        return str;
    }

    /**
     * 将 {@code str} 保存到字段 {@code str}。
     */
    public void setStr(String str) {
        this.str = str;
    }

    /**
     * 返回字段 {@code bi}。
     */
    public BigInteger getBi() {
        return bi;
    }

    /**
     * 将 {@code bi} 保存到字段 {@code bi}。
     */
    public void setBi(BigInteger bi) {
        this.bi = bi;
    }

    /**
     * 返回字段 {@code bd}。
     */
    public BigDecimal getBd() {
        return bd;
    }

    /**
     * 将 {@code bd} 保存到字段 {@code bd}。
     */
    public void setBd(BigDecimal bd) {
        this.bd = bd;
    }
}
