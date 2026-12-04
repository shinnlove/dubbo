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

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Date;

/**
 * Simple Type model
 *
 * @since 2.7.6
 */
public class SimpleTypeModel {

    /** 由 {@code setV} 更新，{@code getV} 读取。 */
    private Void v;

    /** 由 {@code setZ} 更新，{@code getZ} 读取。 */
    private Boolean z;

    /** 由 {@code setC} 更新，{@code getC} 读取。 */
    private Character c;

    /** 由 {@code setB} 更新，{@code getB} 读取。 */
    private Byte b;

    /** 由 {@code setS} 更新，{@code getS} 读取。 */
    private Short s;

    /** 由 {@code setI} 更新，{@code getI} 读取。 */
    private Integer i;

    /** 由 {@code setL} 更新，{@code getL} 读取。 */
    private Long l;

    /** 由 {@code setF} 更新，{@code getF} 读取。 */
    private Float f;

    /** 由 {@code setD} 更新，{@code getD} 读取。 */
    private Double d;

    /** 由 {@code setStr} 更新，{@code getStr} 读取。 */
    private String str;

    /** 由 {@code setBd} 更新，{@code getBd} 读取。 */
    private BigDecimal bd;

    /** 由 {@code setBi} 更新，{@code getBi} 读取。 */
    private BigInteger bi;

    /** 由 {@code setDt} 更新，{@code getDt} 读取。 */
    private Date dt;

    private int invalid;

    /**
     * 返回字段 {@code v}。
     */
    public Void getV() {
        return v;
    }

    /**
     * 将 {@code v} 保存到字段 {@code v}。
     */
    public void setV(Void v) {
        this.v = v;
    }

    /**
     * 返回字段 {@code z}。
     *
     * @return 布尔结果
     */
    public Boolean getZ() {
        return z;
    }

    /**
     * 将 {@code z} 保存到字段 {@code z}。
     */
    public void setZ(Boolean z) {
        this.z = z;
    }

    /**
     * 返回字段 {@code c}。
     */
    public Character getC() {
        return c;
    }

    /**
     * 将 {@code c} 保存到字段 {@code c}。
     */
    public void setC(Character c) {
        this.c = c;
    }

    /**
     * 返回字段 {@code b}。
     */
    public Byte getB() {
        return b;
    }

    /**
     * 将 {@code b} 保存到字段 {@code b}。
     */
    public void setB(Byte b) {
        this.b = b;
    }

    /**
     * 返回字段 {@code s}。
     */
    public Short getS() {
        return s;
    }

    /**
     * 将 {@code s} 保存到字段 {@code s}。
     */
    public void setS(Short s) {
        this.s = s;
    }

    /**
     * 返回字段 {@code i}。
     */
    public Integer getI() {
        return i;
    }

    /**
     * 将 {@code i} 保存到字段 {@code i}。
     */
    public void setI(Integer i) {
        this.i = i;
    }

    /**
     * 返回字段 {@code l}。
     */
    public Long getL() {
        return l;
    }

    /**
     * 将 {@code l} 保存到字段 {@code l}。
     */
    public void setL(Long l) {
        this.l = l;
    }

    /**
     * 返回字段 {@code f}。
     */
    public Float getF() {
        return f;
    }

    /**
     * 将 {@code f} 保存到字段 {@code f}。
     */
    public void setF(Float f) {
        this.f = f;
    }

    /**
     * 返回字段 {@code d}。
     */
    public Double getD() {
        return d;
    }

    /**
     * 将 {@code d} 保存到字段 {@code d}。
     */
    public void setD(Double d) {
        this.d = d;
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
     * 返回字段 {@code dt}。
     */
    public Date getDt() {
        return dt;
    }

    /**
     * 将 {@code dt} 保存到字段 {@code dt}。
     */
    public void setDt(Date dt) {
        this.dt = dt;
    }
}
