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

import java.util.List;

/**
 * 测试使用的 {@code Media}，以 {@code java.io.Serializable} 作为协作契约。
 */
@SuppressWarnings("serial")
public class Media implements java.io.Serializable {
    /** 由 {@link #setUri} 更新，{@link #getUri} 读取。 */
    public String uri;

    /** 由 {@link #setTitle} 更新，{@link #getTitle} 读取。 */
    public String title; // Can be unset.
    /** 由 {@link #setWidth} 更新，{@link #getWidth} 读取。 */
    public int width;

    /** 由 {@link #setHeight} 更新，{@link #getHeight} 读取。 */
    public int height;

    /** 由 {@link #setFormat} 更新，{@link #getFormat} 读取。 */
    public String format;

    /** 由 {@link #setDuration} 更新，{@link #getDuration} 读取。 */
    public long duration;

    /** 由 {@link #setSize} 更新，{@link #getSize} 读取。 */
    public long size;

    /** 由 {@link #setBitrate} 更新，{@link #getBitrate} 读取。 */
    public int bitrate; // Can be unset.
    /** 由 {@link #setBitrate} 更新的状态。 */
    public boolean hasBitrate;

    /** 由 {@link #setPersons} 更新，{@link #getPersons} 读取。 */
    public List<String> persons;

    /** 由 {@link #setPlayer} 更新，{@link #getPlayer} 读取。 */
    public Player player;

    /** 由 {@link #setCopyright} 更新，{@link #getCopyright} 读取。 */
    public String copyright; // Can be unset.

    public Media() {}

    /**
     * 构造时保存{@code uri}、{@code title}、{@code width}。
     */
    public Media(
            String uri,
            String title,
            int width,
            int height,
            String format,
            long duration,
            long size,
            int bitrate,
            boolean hasBitrate,
            List<String> persons,
            Player player,
            String copyright) {
        this.uri = uri;
        this.title = title;
        this.width = width;
        this.height = height;
        this.format = format;
        this.duration = duration;
        this.size = size;
        this.bitrate = bitrate;
        this.hasBitrate = hasBitrate;
        this.persons = persons;
        this.player = player;
        this.copyright = copyright;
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

        Media media = (Media) o;

        if (bitrate != media.bitrate) return false;
        if (duration != media.duration) return false;
        if (hasBitrate != media.hasBitrate) return false;
        if (height != media.height) return false;
        if (size != media.size) return false;
        if (width != media.width) return false;
        if (copyright != null ? !copyright.equals(media.copyright) : media.copyright != null) return false;
        if (format != null ? !format.equals(media.format) : media.format != null) return false;
        if (persons != null ? !persons.equals(media.persons) : media.persons != null) return false;
        if (player != media.player) return false;
        if (title != null ? !title.equals(media.title) : media.title != null) return false;
        if (uri != null ? !uri.equals(media.uri) : media.uri != null) return false;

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
        result = 31 * result + (format != null ? format.hashCode() : 0);
        result = 31 * result + (int) (duration ^ (duration >>> 32));
        result = 31 * result + (int) (size ^ (size >>> 32));
        result = 31 * result + bitrate;
        result = 31 * result + (hasBitrate ? 1 : 0);
        result = 31 * result + (persons != null ? persons.hashCode() : 0);
        result = 31 * result + (player != null ? player.hashCode() : 0);
        result = 31 * result + (copyright != null ? copyright.hashCode() : 0);
        return result;
    }

    /**
     * 转换为字符串。相关处理委托给 {@code sb.append}。
     */
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[Media ");
        sb.append("uri=").append(uri);
        sb.append(", title=").append(title);
        sb.append(", width=").append(width);
        sb.append(", height=").append(height);
        sb.append(", format=").append(format);
        sb.append(", duration=").append(duration);
        sb.append(", size=").append(size);
        sb.append(", hasBitrate=").append(hasBitrate);
        sb.append(", bitrate=").append(String.valueOf(bitrate));
        sb.append(", persons=").append(persons);
        sb.append(", player=").append(player);
        sb.append(", copyright=").append(copyright);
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
     * 返回字段 {@code format}。
     */
    public String getFormat() {
        return format;
    }

    /**
     * 将 {@code format} 保存到字段 {@code format}。
     */
    public void setFormat(String format) {
        this.format = format;
    }

    /**
     * 返回字段 {@code duration}。
     */
    public long getDuration() {
        return duration;
    }

    /**
     * 将 {@code duration} 保存到字段 {@code duration}。
     */
    public void setDuration(long duration) {
        this.duration = duration;
    }

    /**
     * 读取大小。
     *
     * @return 大小
     */
    public long getSize() {
        return size;
    }

    /**
     * 设置大小。
     *
     * @param size 大小
     */
    public void setSize(long size) {
        this.size = size;
    }

    /**
     * 返回字段 {@code bitrate}。
     */
    public int getBitrate() {
        return bitrate;
    }

    public void setBitrate(int bitrate) {
        this.bitrate = bitrate;
        this.hasBitrate = true;
    }

    /**
     * 返回字段 {@code persons}。
     */
    public List<String> getPersons() {
        return persons;
    }

    /**
     * 将 {@code persons} 保存到字段 {@code persons}。
     */
    public void setPersons(List<String> persons) {
        this.persons = persons;
    }

    /**
     * 返回字段 {@code player}。
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * 将 {@code player} 保存到字段 {@code player}。
     */
    public void setPlayer(Player player) {
        this.player = player;
    }

    /**
     * 返回字段 {@code copyright}。
     */
    public String getCopyright() {
        return copyright;
    }

    /**
     * 将 {@code copyright} 保存到字段 {@code copyright}。
     */
    public void setCopyright(String copyright) {
        this.copyright = copyright;
    }

    public enum Player {
        JAVA,
        FLASH
    }
}
