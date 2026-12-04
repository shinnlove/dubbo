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
package org.apache.dubbo.common.model.media;

/**
 * 测试使用的 {@code Image}，以 {@code java.io.Serializable} 作为协作契约。
 */
public class Image implements java.io.Serializable {
    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 1L;

    /** 由 {@link #setUri} 更新，{@link #getUri} 读取。 */
    public String uri;

    /** 由 {@link #setTitle} 更新，{@link #getTitle} 读取。 */
    public String title; // Can be null
    /** 由 {@link #setWidth} 更新，{@link #getWidth} 读取。 */
    public int width;

    /** 由 {@link #setHeight} 更新，{@link #getHeight} 读取。 */
    public int height;

    /** 由 {@link #setSize} 更新，{@link #getSize} 读取。 */
    public Size size;

    public Image() {}

    /**
     * 构造时保存{@code height}、{@code title}、{@code uri}。
     *
     * @param size 大小
     */
    public Image(String uri, String title, int width, int height, Size size) {
        this.height = height;
        this.title = title;
        this.uri = uri;
        this.width = width;
        this.size = size;
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == o} 成立时返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Image image = (Image) o;

        if (height != image.height) return false;
        if (width != image.width) return false;
        if (size != image.size) return false;
        if (title != null ? !title.equals(image.title) : image.title != null) return false;
        if (uri != null ? !uri.equals(image.uri) : image.uri != null) return false;

        return true;
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     */
    @Override
    public int hashCode() {
        int result = uri != null ? uri.hashCode() : 0;
        result = 31 * result + (title != null ? title.hashCode() : 0);
        result = 31 * result + width;
        result = 31 * result + height;
        result = 31 * result + (size != null ? size.hashCode() : 0);
        return result;
    }

    /**
     * 转换为字符串。相关处理委托给 {@code sb.append}。
     */
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[Image ");
        sb.append("uri=").append(uri);
        sb.append(", title=").append(title);
        sb.append(", width=").append(width);
        sb.append(", height=").append(height);
        sb.append(", size=").append(size);
        sb.append(']');
        return sb.toString();
    }

    /**
     * 返回字段 {@code uri}。
     */
    public String getUri() {
        return uri;
    }

    /**
     * 将 {@code uri} 保存到字段 {@code uri}。
     */
    public void setUri(String uri) {
        this.uri = uri;
    }

    /**
     * 返回字段 {@code title}。
     */
    public String getTitle() {
        return title;
    }

    /**
     * 将 {@code title} 保存到字段 {@code title}。
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * 返回字段 {@code width}。
     */
    public int getWidth() {
        return width;
    }

    /**
     * 将 {@code width} 保存到字段 {@code width}。
     */
    public void setWidth(int width) {
        this.width = width;
    }

    /**
     * 返回字段 {@code height}。
     */
    public int getHeight() {
        return height;
    }

    /**
     * 将 {@code height} 保存到字段 {@code height}。
     */
    public void setHeight(int height) {
        this.height = height;
    }

    /**
     * 读取大小。
     *
     * @return 大小
     */
    public Size getSize() {
        return size;
    }

    /**
     * 设置大小。
     *
     * @param size 大小
     */
    public void setSize(Size size) {
        this.size = size;
    }

    public enum Size {
        SMALL,
        LARGE
    }
}
