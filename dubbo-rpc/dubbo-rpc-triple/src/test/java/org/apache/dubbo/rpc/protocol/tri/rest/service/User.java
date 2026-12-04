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
package org.apache.dubbo.rpc.protocol.tri.rest.service;

import org.apache.dubbo.remoting.http12.rest.Param;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class User {

    /** 由 {@link #setId} 更新，{@link #getId} 读取。 */
    private Long id;

    /** 由 {@link #setName} 更新，{@link #getName} 读取。 */
    private String name;

    /** 由 {@link #setGroup} 更新，{@link #getGroup} 读取。 */
    private Group group;

    /** 由 {@link #setIds} 更新，{@link #getIds} 读取。 */
    private long[] ids;

    /** 由 {@link #setScores} 更新，{@link #getScores} 读取。 */
    private List<Integer> scores;

    /** 由 {@link #setTags} 更新，{@link #getTags} 读取。 */
    private List<Tag> tags;

    /** 由 {@link #setTagsA} 更新，{@link #getTagsA} 读取。 */
    private Tag[] tagsA;

    /** 由 {@link #setTagsB} 更新，{@link #getTagsB} 读取。 */
    private List<Tag> tagsB = new ArrayList<>();

    /** 由 {@link #setTagsC} 更新，{@link #getTagsC} 读取。 */
    private Tag[] tagsC = new Tag[] {new Tag("a", "b")};

    /** 由 {@link #setGroupMaps} 更新，{@link #getGroupMaps} 读取。 */
    private List<Map<String, Group>> groupMaps;

    /** 由 {@link #setFeatures} 更新，{@link #getFeatures} 读取。 */
    private Map<String, String> features;

    /** 由 {@link #setTagMap} 更新，{@link #getTagMap} 读取。 */
    private Map<String, Tag> tagMap;

    /** 由 {@link #setTagMapA} 更新，{@link #getTagMapA} 读取。 */
    private Map<String, Tag> tagMapA = new HashMap<>();

    /** 由 {@link #setTagMapB} 更新，{@link #getTagMapB} 读取。 */
    private Map<Integer, Tag> tagMapB;

    /** 由 {@link #setGroupsMap} 更新，{@link #getGroupsMap} 读取。 */
    private Map<String, List<Group>> groupsMap;

    /**
     * 初始化 {@code User}。通过 {@code tagsB} 追加条目。
     */
    public User() {
        tagsB.add(new Tag("a", "b"));
        tagMapA.put("a", new Tag("a", "b"));
    }

    /**
     * 读取标识。
     *
     * @return 标识
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置标识。
     *
     * @param id 标识
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 读取名称。
     *
     * @return 名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置名称。
     *
     * @param name 名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 读取分组。
     *
     * @return 分组
     */
    public Group getGroup() {
        return group;
    }

    /**
     * 设置分组。
     *
     * @param group 分组
     */
    public void setGroup(Group group) {
        this.group = group;
    }

    /**
     * 返回字段 {@code ids}。
     */
    public long[] getIds() {
        return ids;
    }

    /**
     * 将 {@code ids} 保存到字段 {@code ids}。
     */
    public void setIds(long[] ids) {
        this.ids = ids;
    }

    /**
     * 返回字段 {@code scores}。
     */
    public List<Integer> getScores() {
        return scores;
    }

    /**
     * 将 {@code scores} 保存到字段 {@code scores}。
     */
    public void setScores(List<Integer> scores) {
        this.scores = scores;
    }

    /**
     * 读取标签集合。
     *
     * @return 标签集合
     */
    public List<Tag> getTags() {
        return tags;
    }

    /**
     * 设置标签集合。
     *
     * @param tags 标签集合
     */
    public void setTags(List<Tag> tags) {
        this.tags = tags;
    }

    /**
     * 返回字段 {@code tagsA}。
     */
    public Tag[] getTagsA() {
        return tagsA;
    }

    /**
     * 将 {@code tagsA} 保存到字段 {@code tagsA}。
     */
    public void setTagsA(Tag[] tagsA) {
        this.tagsA = tagsA;
    }

    /**
     * 返回字段 {@code tagsB}。
     */
    public List<Tag> getTagsB() {
        return tagsB;
    }

    /**
     * 将 {@code tagsB} 保存到字段 {@code tagsB}。
     */
    public void setTagsB(List<Tag> tagsB) {
        this.tagsB = tagsB;
    }

    /**
     * 返回字段 {@code tagsC}。
     */
    public Tag[] getTagsC() {
        return tagsC;
    }

    /**
     * 将 {@code tagsC} 保存到字段 {@code tagsC}。
     */
    public void setTagsC(Tag[] tagsC) {
        this.tagsC = tagsC;
    }

    /**
     * 返回字段 {@code groupMaps}。
     */
    public List<Map<String, Group>> getGroupMaps() {
        return groupMaps;
    }

    /**
     * 将 {@code groupMaps} 保存到字段 {@code groupMaps}。
     */
    public void setGroupMaps(List<Map<String, Group>> groupMaps) {
        this.groupMaps = groupMaps;
    }

    /**
     * 返回字段 {@code features}。
     */
    public Map<String, String> getFeatures() {
        return features;
    }

    /**
     * 将 {@code features} 保存到字段 {@code features}。
     */
    public void setFeatures(Map<String, String> features) {
        this.features = features;
    }

    /**
     * 读取标签映射表。
     *
     * @return 标签映射表
     */
    public Map<String, Tag> getTagMap() {
        return tagMap;
    }

    /**
     * 设置标签映射表。
     *
     * @param tagMap 标签映射表
     */
    public void setTagMap(Map<String, Tag> tagMap) {
        this.tagMap = tagMap;
    }

    /**
     * 返回字段 {@code tagMapA}。
     */
    public Map<String, Tag> getTagMapA() {
        return tagMapA;
    }

    /**
     * 将 {@code tagMapA} 保存到字段 {@code tagMapA}。
     */
    public void setTagMapA(Map<String, Tag> tagMapA) {
        this.tagMapA = tagMapA;
    }

    /**
     * 返回字段 {@code tagMapB}。
     */
    public Map<Integer, Tag> getTagMapB() {
        return tagMapB;
    }

    /**
     * 将 {@code tagMapB} 保存到字段 {@code tagMapB}。
     */
    public void setTagMapB(Map<Integer, Tag> tagMapB) {
        this.tagMapB = tagMapB;
    }

    /**
     * 返回字段 {@code groupsMap}。
     */
    public Map<String, List<Group>> getGroupsMap() {
        return groupsMap;
    }

    /**
     * 将 {@code groupsMap} 保存到字段 {@code groupsMap}。
     */
    public void setGroupsMap(Map<String, List<Group>> groupsMap) {
        this.groupsMap = groupsMap;
    }

    /**
     * 测试使用的 {@code UserEx}，以 {@link org.apache.dubbo.rpc.protocol.tri.rest.service.User} 作为协作契约。
     */
    public static class UserEx extends User {

        /** 由 {@link #setEmail} 更新，{@link #getEmail} 读取。 */
        private String email;

        /** 由 {@link #setPhone} 更新，{@link #getPhone} 读取。 */
        @Param(value = "p")
        private String phone;

        /**
         * 构造时保存{@code email}。
         */
        public UserEx(String email) {
            this.email = email;
        }

        /**
         * 返回字段 {@code email}。
         */
        public String getEmail() {
            return email;
        }

        /**
         * 将 {@code email} 保存到字段 {@code email}。
         */
        public void setEmail(String email) {
            this.email = email;
        }

        /**
         * 返回字段 {@code phone}。
         */
        public String getPhone() {
            return phone;
        }

        /**
         * 将 {@code phone} 保存到字段 {@code phone}。
         */
        public void setPhone(String phone) {
            this.phone = phone;
        }
    }

    public static class Group {

        /** 由 {@link #setId} 更新，{@link #getId} 读取。 */
        private int id;

        /** 由 {@link #setName} 更新，{@link #getName} 读取。 */
        private String name;

        /** 由 {@link #setOwner} 更新，{@link #getOwner} 读取。 */
        private User owner;

        /** 由 {@link #setParent} 更新，{@link #getParent} 读取。 */
        private Group parent;

        /** 由 {@link #setChildren} 更新，{@link #getChildren} 读取。 */
        private List<Group> children;

        /** 由 {@link #setFeatures} 更新，{@link #getFeatures} 读取。 */
        private Map<String, String> features;

        /**
         * 读取标识。
         *
         * @return 标识
         */
        public int getId() {
            return id;
        }

        /**
         * 设置标识。
         *
         * @param id 标识
         */
        public void setId(int id) {
            this.id = id;
        }

        /**
         * 读取名称。
         *
         * @return 名称
         */
        public String getName() {
            return name;
        }

        /**
         * 设置名称。
         *
         * @param name 名称
         */
        public void setName(String name) {
            this.name = name;
        }

        /**
         * 返回字段 {@code owner}。
         */
        public User getOwner() {
            return owner;
        }

        /**
         * 将 {@code owner} 保存到字段 {@code owner}。
         */
        public void setOwner(User owner) {
            this.owner = owner;
        }

        /**
         * 读取父级。
         *
         * @return 父级
         */
        public Group getParent() {
            return parent;
        }

        /**
         * 设置父级。
         *
         * @param parent 父级
         */
        public void setParent(Group parent) {
            this.parent = parent;
        }

        /**
         * 读取子节点。
         *
         * @return 子节点
         */
        public List<Group> getChildren() {
            return children;
        }

        /**
         * 设置子节点。
         *
         * @param children 子节点
         */
        public void setChildren(List<Group> children) {
            this.children = children;
        }

        /**
         * 返回字段 {@code features}。
         */
        public Map<String, String> getFeatures() {
            return features;
        }

        /**
         * 将 {@code features} 保存到字段 {@code features}。
         */
        public void setFeatures(Map<String, String> features) {
            this.features = features;
        }
    }

    public static class Tag {

        /** 由 {@link #setName} 更新，{@link #getName} 读取。 */
        private String name;

        /** 由 {@link #setValue} 更新，{@link #getValue} 读取。 */
        private String value;

        public Tag() {}

        /**
         * 构造时保存名称、值。
         *
         * @param name 名称
         * @param value 值
         */
        public Tag(String name, String value) {
            this.name = name;
            this.value = value;
        }

        /**
         * 读取名称。
         *
         * @return 名称
         */
        public String getName() {
            return name;
        }

        /**
         * 设置名称。
         *
         * @param name 名称
         */
        public void setName(String name) {
            this.name = name;
        }

        /**
         * 读取值。
         *
         * @return 值
         */
        public String getValue() {
            return value;
        }

        /**
         * 设置值。
         *
         * @param value 值
         */
        public void setValue(String value) {
            this.value = value;
        }
    }
}
