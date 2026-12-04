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
package org.apache.dubbo.metadata.definition.service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * for test
 */
public class ComplexObject {

    public ComplexObject() {}

    /**
     * 使用{@code var1}、{@code var2}、{@code l} 创建 {@code ComplexObject}。
     */
    public ComplexObject(String var1, int var2, long l, String[] var3, List<Integer> var4, TestEnum testEnum) {
        this.setInnerObject(new InnerObject());
        this.getInnerObject().setInnerA(var1);
        this.getInnerObject().setInnerB(var2);
        this.setIntList(var4);
        this.setStrArrays(var3);
        this.setTestEnum(testEnum);
        this.setV(l);
        InnerObject2 io21 = new InnerObject2();
        io21.setInnerA2(var1 + "_21");
        io21.setInnerB2(var2 + 100000);
        InnerObject2 io22 = new InnerObject2();
        io22.setInnerA2(var1 + "_22");
        io22.setInnerB2(var2 + 200000);
        this.setInnerObject2(new HashSet<InnerObject2>(Arrays.asList(io21, io22)));

        InnerObject3 io31 = new InnerObject3();
        io31.setInnerA3(var1 + "_31");
        InnerObject3 io32 = new InnerObject3();
        io32.setInnerA3(var1 + "_32");
        InnerObject3 io33 = new InnerObject3();
        io33.setInnerA3(var1 + "_33");
        this.setInnerObject3(new InnerObject3[] {io31, io32, io33});
        this.maps = new HashMap<>(4);
        this.maps.put(var1 + "_k1", var1 + "_v1");
        this.maps.put(var1 + "_k2", var1 + "_v2");
    }

    /** 由 {@link #setInnerObject} 更新，{@link #getInnerObject} 读取。 */
    private InnerObject innerObject;

    /** 由 {@link #setInnerObject2} 更新，{@link #getInnerObject2} 读取。 */
    private Set<InnerObject2> innerObject2;

    /** 由 {@link #setInnerObject3} 更新，{@link #getInnerObject3} 读取。 */
    private InnerObject3[] innerObject3;

    /** 由 {@link #setStrArrays} 更新，{@link #getStrArrays} 读取。 */
    private String[] strArrays;

    /** 由 {@link #setIntList} 更新，{@link #getIntList} 读取。 */
    private List<Integer> intList;

    /** 由 {@link #setV} 更新，{@link #getV} 读取。 */
    private long v;

    /** 由 {@link #setTestEnum} 更新，{@link #getTestEnum} 读取。 */
    private TestEnum testEnum;

    /** 由 {@link #setMaps} 更新，{@link #getMaps} 读取。 */
    private Map<String, String> maps;

    /**
     * 返回字段 {@code innerObject}。
     */
    public InnerObject getInnerObject() {
        return innerObject;
    }

    /**
     * 将 {@code innerObject} 保存到字段 {@code innerObject}。
     */
    public void setInnerObject(InnerObject innerObject) {
        this.innerObject = innerObject;
    }

    /**
     * 返回字段 {@code strArrays}。
     */
    public String[] getStrArrays() {
        return strArrays;
    }

    /**
     * 将 {@code strArrays} 保存到字段 {@code strArrays}。
     */
    public void setStrArrays(String[] strArrays) {
        this.strArrays = strArrays;
    }

    /**
     * 读取整数列表。
     *
     * @return 整数列表
     */
    public List<Integer> getIntList() {
        return intList;
    }

    /**
     * 设置整数列表。
     *
     * @param intList 整数列表
     */
    public void setIntList(List<Integer> intList) {
        this.intList = intList;
    }

    /**
     * 返回字段 {@code v}。
     */
    public long getV() {
        return v;
    }

    /**
     * 将 {@code v} 保存到字段 {@code v}。
     */
    public void setV(long v) {
        this.v = v;
    }

    /**
     * 返回字段 {@code testEnum}。
     */
    public TestEnum getTestEnum() {
        return testEnum;
    }

    /**
     * 将 {@code testEnum} 保存到字段 {@code testEnum}。
     */
    public void setTestEnum(TestEnum testEnum) {
        this.testEnum = testEnum;
    }

    /**
     * 返回字段 {@code innerObject2}。
     */
    public Set<InnerObject2> getInnerObject2() {
        return innerObject2;
    }

    /**
     * 将 {@code innerObject2} 保存到字段 {@code innerObject2}。
     */
    public void setInnerObject2(Set<InnerObject2> innerObject2) {
        this.innerObject2 = innerObject2;
    }

    /**
     * 返回字段 {@code innerObject3}。
     */
    public InnerObject3[] getInnerObject3() {
        return innerObject3;
    }

    /**
     * 将 {@code innerObject3} 保存到字段 {@code innerObject3}。
     */
    public void setInnerObject3(InnerObject3[] innerObject3) {
        this.innerObject3 = innerObject3;
    }

    /**
     * 返回字段 {@code maps}。
     */
    public Map<String, String> getMaps() {
        return maps;
    }

    /**
     * 将 {@code maps} 保存到字段 {@code maps}。
     */
    public void setMaps(Map<String, String> maps) {
        this.maps = maps;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "ComplexObject{" + "innerObject="
                + innerObject + ", innerObject2="
                + innerObject2 + ", innerObject3="
                + Arrays.toString(innerObject3) + ", strArrays="
                + Arrays.toString(strArrays) + ", intList="
                + intList + ", v="
                + v + ", testEnum="
                + testEnum + ", maps="
                + maps + '}';
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ComplexObject)) return false;
        ComplexObject that = (ComplexObject) o;
        return getV() == that.getV()
                && Objects.equals(getInnerObject(), that.getInnerObject())
                && Objects.equals(getInnerObject2(), that.getInnerObject2())
                && Arrays.equals(getInnerObject3(), that.getInnerObject3())
                && Arrays.equals(getStrArrays(), that.getStrArrays())
                && Objects.equals(getIntList(), that.getIntList())
                && getTestEnum() == that.getTestEnum()
                && Objects.equals(getMaps(), that.getMaps());
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。内部调用 {@link #getInnerObject}。
     */
    @Override
    public int hashCode() {
        int result = Objects.hash(getInnerObject(), getInnerObject2(), getIntList(), getV(), getTestEnum(), getMaps());
        result = 31 * result + Arrays.hashCode(getInnerObject3());
        result = 31 * result + Arrays.hashCode(getStrArrays());
        return result;
    }

    public enum TestEnum {
        VALUE1,
        VALUE2
    }

    public static class InnerObject {
        /** 由 {@link #setInnerA} 更新，{@link #getInnerA} 读取。 */
        String innerA;

        /** 由 {@link #setInnerB} 更新，{@link #getInnerB} 读取。 */
        int innerB;

        /**
         * 返回字段 {@code innerA}。
         */
        public String getInnerA() {
            return innerA;
        }

        /**
         * 将 {@code innerA} 保存到字段 {@code innerA}。
         */
        public void setInnerA(String innerA) {
            this.innerA = innerA;
        }

        /**
         * 返回字段 {@code innerB}。
         */
        public int getInnerB() {
            return innerB;
        }

        /**
         * 将 {@code innerB} 保存到字段 {@code innerB}。
         */
        public void setInnerB(int innerB) {
            this.innerB = innerB;
        }

        /**
         * 转换为字符串。
         */
        @Override
        public String toString() {
            return "InnerObject{" + "innerA='" + innerA + '\'' + ", innerB=" + innerB + '}';
        }

        /**
         * 按本类型的相等规则比较两个对象。
         *
         * @return 条件是否成立
         */
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof InnerObject)) return false;
            InnerObject that = (InnerObject) o;
            return getInnerB() == that.getInnerB() && Objects.equals(getInnerA(), that.getInnerA());
        }

        /**
         * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Objects.hash(getInnerA(), getInnerB())}。
         */
        @Override
        public int hashCode() {
            return Objects.hash(getInnerA(), getInnerB());
        }
    }

    public static class InnerObject2 {
        /** 由 {@link #setInnerA2} 更新，{@link #getInnerA2} 读取。 */
        String innerA2;

        /** 由 {@link #setInnerB2} 更新，{@link #getInnerB2} 读取。 */
        int innerB2;

        /**
         * 返回字段 {@code innerA2}。
         */
        public String getInnerA2() {
            return innerA2;
        }

        /**
         * 将 {@code innerA2} 保存到字段 {@code innerA2}。
         */
        public void setInnerA2(String innerA2) {
            this.innerA2 = innerA2;
        }

        /**
         * 返回字段 {@code innerB2}。
         */
        public int getInnerB2() {
            return innerB2;
        }

        /**
         * 将 {@code innerB2} 保存到字段 {@code innerB2}。
         */
        public void setInnerB2(int innerB2) {
            this.innerB2 = innerB2;
        }

        /**
         * 转换为字符串。
         */
        @Override
        public String toString() {
            return "InnerObject{" + "innerA='" + innerA2 + '\'' + ", innerB=" + innerB2 + '}';
        }

        /**
         * 按本类型的相等规则比较两个对象。
         *
         * @return 条件是否成立
         */
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof InnerObject2)) return false;
            InnerObject2 that = (InnerObject2) o;
            return getInnerB2() == that.getInnerB2() && Objects.equals(getInnerA2(), that.getInnerA2());
        }

        /**
         * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Objects.hash(getInnerA2(), getInnerB2())}。
         */
        @Override
        public int hashCode() {
            return Objects.hash(getInnerA2(), getInnerB2());
        }
    }

    public static class InnerObject3 {
        /** 由 {@link #setInnerA3} 更新，{@link #getInnerA3} 读取。 */
        String innerA3;

        /**
         * 返回字段 {@code innerA3}。
         */
        public String getInnerA3() {
            return innerA3;
        }

        /**
         * 将 {@code innerA3} 保存到字段 {@code innerA3}。
         */
        public void setInnerA3(String innerA3) {
            this.innerA3 = innerA3;
        }

        /**
         * 转换为字符串。
         */
        @Override
        public String toString() {
            return "InnerObject3{" + "innerA3='" + innerA3 + '\'' + '}';
        }

        /**
         * 按本类型的相等规则比较两个对象。
         *
         * @return 条件是否成立
         */
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof InnerObject3)) return false;
            InnerObject3 that = (InnerObject3) o;
            return Objects.equals(getInnerA3(), that.getInnerA3());
        }

        /**
         * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Objects.hash(getInnerA3())}。
         */
        @Override
        public int hashCode() {
            return Objects.hash(getInnerA3());
        }
    }
}
