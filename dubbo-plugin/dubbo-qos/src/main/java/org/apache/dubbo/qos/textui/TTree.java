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
package org.apache.dubbo.qos.textui;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static java.lang.System.currentTimeMillis;
import static org.apache.dubbo.common.utils.StringUtils.EMPTY_STRING;
import static org.apache.dubbo.common.utils.StringUtils.length;
import static org.apache.dubbo.common.utils.StringUtils.repeat;

/**
 * QoS 管理命令中的 {@code TTree}。
 * 承接 {@link org.apache.dubbo.qos.textui.TComponent} 的约定。
 *
 * tree
 */
public class TTree implements TComponent {

    private static final String STEP_FIRST_CHAR = "`---";
    private static final String STEP_NORMAL_CHAR = "+---";
    private static final String STEP_HAS_BOARD = "|   ";
    private static final String STEP_EMPTY_BOARD = "    ";

    // should output cost or not
    private final boolean isPrintCost;

    // tree node
    /** 根节点。 */
    private final Node root;

    // current node
    /** 当前。由 {@code begin} 更新的状态。 */
    private Node current;

    /**
     * 构造时保存{@code isPrintCost}。
     */
    public TTree(boolean isPrintCost, String title) {
        this.root = new Node(title).markBegin().markEnd();
        this.current = root;
        this.isPrintCost = isPrintCost;
    }

    /**
     * 内部调用 {@link #recursive}。
     *
     * @see org.apache.dubbo.qos.textui.TComponent#rendering
     */
    @Override
    public String rendering() {

        final StringBuilder treeSB = new StringBuilder();
        recursive(0, true, "", root, new Callback() {

            @Override
            public void callback(int deep, boolean isLast, String prefix, Node node) {

                final boolean hasChild = !node.children.isEmpty();
                final String stepString = isLast ? STEP_FIRST_CHAR : STEP_NORMAL_CHAR;
                final int stepStringLength = length(stepString);
                treeSB.append(prefix).append(stepString);

                int costPrefixLength = 0;
                if (hasChild) {
                    treeSB.append('+');
                }
                if (isPrintCost && !node.isRoot()) {
                    final String costPrefix = String.format(
                            "[%s,%sms]",
                            (node.endTimestamp - root.beginTimestamp), (node.endTimestamp - node.beginTimestamp));
                    costPrefixLength = length(costPrefix);
                    treeSB.append(costPrefix);
                }

                try (Scanner scanner = new Scanner(new StringReader(node.data.toString()))) {
                    boolean isFirst = true;
                    while (scanner.hasNextLine()) {
                        if (isFirst) {
                            treeSB.append(scanner.nextLine()).append('\n');
                            isFirst = false;
                        } else {
                            treeSB.append(prefix)
                                    .append(repeat(' ', stepStringLength))
                                    .append(hasChild ? "|" : EMPTY_STRING)
                                    .append(repeat(' ', costPrefixLength))
                                    .append(scanner.nextLine())
                                    .append(System.lineSeparator());
                        }
                    }
                }
            }
        });

        return treeSB.toString();
    }

    /**
     * 相关处理委托给 {@code callback.callback}。
     *
     * recursive visit
     *
     * @param prefix 前缀
     * @param node 节点
     * @param callback 回调
     */
    private void recursive(int deep, boolean isLast, String prefix, Node node, Callback callback) {
        callback.callback(deep, isLast, prefix, node);
        if (!node.isLeaf()) {
            final int size = node.children.size();
            for (int index = 0; index < size; index++) {
                final boolean isLastFlag = index == size - 1;
                final String currentPrefix = isLast ? prefix + STEP_EMPTY_BOARD : prefix + STEP_HAS_BOARD;
                recursive(deep + 1, isLastFlag, currentPrefix, node.children.get(index), callback);
            }
        }
    }

    /**
     * 检查当前状态。判定条件为 {@code current.isRoot()}。
     *
     * @return 条件是否成立
     */
    public boolean isTop() {
        return current.isRoot();
    }

    /**
     * 相关处理委托给 {@code current.markBegin}。
     *
     * create a branch node
     *
     * @param data node data
     * @return this
     */
    public TTree begin(Object data) {
        current = new Node(current, data);
        current.markBegin();
        return this;
    }

    /**
     * 结果取自 {@code begin(null)}。
     */
    public TTree begin() {
        return begin(null);
    }

    /**
     * {@code current.isRoot()} 成立时抛出 {@code IllegalStateException}。
     * 相关处理委托给 {@code current.isRoot}。
     */
    public Object get() {
        if (current.isRoot()) {
            throw new IllegalStateException("current node is root.");
        }
        return current.data;
    }

    /**
     * {@code current.isRoot()} 成立时抛出 {@code IllegalStateException}。
     * 相关处理委托给 {@code current.isRoot}。
     *
     * @param data 数据
     */
    public TTree set(Object data) {
        if (current.isRoot()) {
            throw new IllegalStateException("current node is root.");
        }
        current.data = data;
        return this;
    }

    /**
     * {@code current.isRoot()} 成立时抛出 {@code IllegalStateException}。
     * 相关处理委托给 {@code current.isRoot}。
     *
     * end a branch node
     *
     * @return this
     */
    public TTree end() {
        if (current.isRoot()) {
            throw new IllegalStateException("current node is root.");
        }
        current.markEnd();
        current = current.parent;
        return this;
    }

    /**
     * 保存QoS 管理命令所需的父级、数据、子节点。
     *
     * tree node
     */
    private static class Node {

        /**
         * 父级。
         *
         * parent node
         */
        final Node parent;

        /**
         * 数据。
         *
         * node data
         */
        Object data;

        /**
         * 子节点。
         *
         * child nodes
         */
        final List<Node> children = new ArrayList<>();

        /**
         * 由 {@link #markBegin} 更新的状态。
         *
         * begin timestamp
         */
        private long beginTimestamp;

        /**
         * 由 {@link #markEnd} 更新的状态。
         *
         * end timestamp
         */
        private long endTimestamp;

        /**
         * 构造时保存数据。
         *
         * construct root node
         *
         * @param data 数据
         */
        private Node(Object data) {
            this.parent = null;
            this.data = data;
        }

        /**
         * 构造时保存父级、数据。
         *
         * construct a regular node
         *
         * @param parent parent node
         * @param data   node data
         */
        private Node(Node parent, Object data) {
            this.parent = parent;
            this.data = data;
            parent.children.add(this);
        }

        /**
         * 判断根节点条件是否成立。判定条件为 {@code null == parent}。
         *
         * is the current node the root node
         *
         * @return true / false
         */
        boolean isRoot() {
            return null == parent;
        }

        /**
         * 检查当前状态。判定条件为 {@code children.isEmpty()}。
         *
         * if the current node the leaf node
         *
         * @return true / false
         */
        boolean isLeaf() {
            return children.isEmpty();
        }

        /**
         * 将 {@code currentTimeMillis()} 保存到字段 {@code beginTimestamp}。返回当前对象以便连续配置。
         */
        Node markBegin() {
            beginTimestamp = currentTimeMillis();
            return this;
        }

        /**
         * 将 {@code currentTimeMillis()} 保存到字段 {@code endTimestamp}。返回当前对象以便连续配置。
         */
        Node markEnd() {
            endTimestamp = currentTimeMillis();
            return this;
        }
    }

    /**
     * QoS 管理命令的接口。调用方可通过 {@code callback} 使用这一契约。
     *
     * callback interface for recursive visit
     */
    private interface Callback {

        /**
         * 实现 {@code callback} 时以{@code deep}、{@code isLast}为输入。
         *
         * @param prefix 前缀
         * @param node 节点
         */
        void callback(int deep, boolean isLast, String prefix, Node node);
    }
}
