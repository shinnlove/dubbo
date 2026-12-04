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

/**
 * Primitive Type model
 *
 * @since 2.7.6
 */
public class PrimitiveTypeModel {

    /** 保存 {@code isZ} 返回的值。 */
    private boolean z;

    /** 保存 {@code getB} 返回的值。 */
    private byte b;

    /** 保存 {@code getC} 返回的值。 */
    private char c;

    /** 保存 {@code getS} 返回的值。 */
    private short s;

    /** 保存 {@code getI} 返回的值。 */
    private int i;

    /** 保存 {@code getL} 返回的值。 */
    private long l;

    /** 保存 {@code getF} 返回的值。 */
    private float f;

    /** 保存 {@code getD} 返回的值。 */
    private double d;

    /**
     * 返回字段 {@code z}。
     *
     * @return 条件是否成立
     */
    public boolean isZ() {
        return z;
    }

    /**
     * 返回字段 {@code b}。
     */
    public byte getB() {
        return b;
    }

    /**
     * 返回字段 {@code c}。
     */
    public char getC() {
        return c;
    }

    /**
     * 返回字段 {@code s}。
     */
    public short getS() {
        return s;
    }

    /**
     * 返回字段 {@code i}。
     */
    public int getI() {
        return i;
    }

    /**
     * 返回字段 {@code l}。
     */
    public long getL() {
        return l;
    }

    /**
     * 返回字段 {@code f}。
     */
    public float getF() {
        return f;
    }

    /**
     * 返回字段 {@code d}。
     */
    public double getD() {
        return d;
    }
}
