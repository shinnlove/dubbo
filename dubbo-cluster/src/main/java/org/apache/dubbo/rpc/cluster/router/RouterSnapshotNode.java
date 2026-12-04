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
package org.apache.dubbo.rpc.cluster.router;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.cluster.router.state.BitList;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 保存消费者的候选地址路由所需的名称、{@code beforeSize}、节点输出大小。
 */
public class RouterSnapshotNode<T> {
    /** 名称。保存 {@link #getName} 返回的值。 */
    private final String name;

    /** 保存 {@link #getBeforeSize} 返回的值。 */
    private final int beforeSize;

    /** 节点输出大小。由 {@link #setNodeOutputInvokers} 更新，{@link #getNodeOutputSize} 读取。 */
    private int nodeOutputSize;

    /** 链输出大小。由 {@link #setChainOutputInvokers} 更新，{@link #getChainOutputSize} 读取。 */
    private int chainOutputSize;

    /** 路由器消息。由 {@link #setRouterMessage} 更新，{@link #getRouterMessage} 读取。 */
    private String routerMessage;

    /** 输入候选调用器集合。 */
    private final List<Invoker<T>> inputInvokers;

    /** 节点输出候选调用器集合。由 {@link #setNodeOutputInvokers} 更新，{@link #getNodeOutputInvokers} 读取。 */
    private List<Invoker<T>> nodeOutputInvokers;

    /** 链输出候选调用器集合。由 {@link #setChainOutputInvokers} 更新，{@link #getChainOutputInvokers} 读取。 */
    private List<Invoker<T>> chainOutputInvokers;

    /** 下一项节点。保存 {@link #getNextNode} 返回的值。 */
    private final List<RouterSnapshotNode<T>> nextNode = new LinkedList<>();

    /** 父级节点。保存 {@link #getParentNode} 返回的值。 */
    private RouterSnapshotNode<T> parentNode;

    /**
     * 构造时保存名称。
     *
     * @param name 名称
     * @param inputInvokers 输入候选调用器集合
     */
    public RouterSnapshotNode(String name, List<Invoker<T>> inputInvokers) {
        this.name = name;
        this.beforeSize = inputInvokers.size();
        if (inputInvokers instanceof BitList) {
            this.inputInvokers = inputInvokers;
        } else {
            this.inputInvokers = new ArrayList<>(5);
            for (int i = 0; i < Math.min(5, beforeSize); i++) {
                this.inputInvokers.add(inputInvokers.get(i));
            }
        }
        this.nodeOutputSize = 0;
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
     * 返回字段 {@code beforeSize}。
     */
    public int getBeforeSize() {
        return beforeSize;
    }

    /**
     * 读取节点输出大小。
     *
     * @return 节点输出大小
     */
    public int getNodeOutputSize() {
        return nodeOutputSize;
    }

    /**
     * 读取路由器消息。
     *
     * @return 路由器消息
     */
    public String getRouterMessage() {
        return routerMessage;
    }

    /**
     * 设置路由器消息。
     *
     * @param routerMessage 路由器消息
     */
    public void setRouterMessage(String routerMessage) {
        this.routerMessage = routerMessage;
    }

    /**
     * 读取节点输出候选调用器集合。
     *
     * @return 节点输出候选调用器集合
     */
    public List<Invoker<T>> getNodeOutputInvokers() {
        return nodeOutputInvokers;
    }

    /**
     * 设置节点输出候选调用器集合。
     *
     * @param outputInvokers 输出候选调用器集合
     */
    public void setNodeOutputInvokers(List<Invoker<T>> outputInvokers) {
        this.nodeOutputInvokers = outputInvokers;
        this.nodeOutputSize = outputInvokers == null ? 0 : outputInvokers.size();
    }

    /**
     * 设置链输出候选调用器集合。
     *
     * @param outputInvokers 输出候选调用器集合
     */
    public void setChainOutputInvokers(List<Invoker<T>> outputInvokers) {
        this.chainOutputInvokers = outputInvokers;
        this.chainOutputSize = outputInvokers == null ? 0 : outputInvokers.size();
    }

    /**
     * 读取链输出大小。
     *
     * @return 链输出大小
     */
    public int getChainOutputSize() {
        return chainOutputSize;
    }

    /**
     * 读取链输出候选调用器集合。
     *
     * @return 链输出候选调用器集合
     */
    public List<Invoker<T>> getChainOutputInvokers() {
        return chainOutputInvokers;
    }

    /**
     * 读取下一项节点。
     *
     * @return 下一项节点
     */
    public List<RouterSnapshotNode<T>> getNextNode() {
        return nextNode;
    }

    /**
     * 读取父级节点。
     *
     * @return 父级节点
     */
    public RouterSnapshotNode<T> getParentNode() {
        return parentNode;
    }

    /**
     * 追加节点。通过 {@code this.nextNode} 追加条目。
     *
     * @param nextNode 下一项节点
     */
    public void appendNode(RouterSnapshotNode<T> nextNode) {
        this.nextNode.add(nextNode);
        nextNode.parentNode = this;
    }

    /**
     * 转换为字符串。结果取自 {@code toString(1)}。
     */
    @Override
    public String toString() {
        return toString(1);
    }

    /**
     * 转换为字符串。相关处理委托给 {@code inputInvokers.subList}。
     *
     * @param level 级别
     */
    public String toString(int level) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder
                .append("[ ")
                .append(name)
                .append(' ')
                .append("(Input: ")
                .append(beforeSize)
                .append(") ")
                .append("(Current Node Output: ")
                .append(nodeOutputSize)
                .append(") ")
                .append("(Chain Node Output: ")
                .append(chainOutputSize)
                .append(')')
                .append(routerMessage == null ? "" : " Router message: ")
                .append(routerMessage == null ? "" : routerMessage)
                .append(" ] ");
        if (level == 1) {
            stringBuilder
                    .append("Input: ")
                    .append(
                            CollectionUtils.isEmpty(inputInvokers)
                                    ? "Empty"
                                    : inputInvokers.subList(0, Math.min(5, inputInvokers.size())).stream()
                                            .map(Invoker::getUrl)
                                            .map(URL::getAddress)
                                            .collect(Collectors.joining(",")))
                    .append(" -> ");

            stringBuilder
                    .append("Chain Node Output: ")
                    .append(
                            CollectionUtils.isEmpty(chainOutputInvokers)
                                    ? "Empty"
                                    : chainOutputInvokers.subList(0, Math.min(5, chainOutputInvokers.size())).stream()
                                            .map(Invoker::getUrl)
                                            .map(URL::getAddress)
                                            .collect(Collectors.joining(",")));
        } else {
            stringBuilder
                    .append("Current Node Output: ")
                    .append(
                            CollectionUtils.isEmpty(nodeOutputInvokers)
                                    ? "Empty"
                                    : nodeOutputInvokers.subList(0, Math.min(5, nodeOutputInvokers.size())).stream()
                                            .map(Invoker::getUrl)
                                            .map(URL::getAddress)
                                            .collect(Collectors.joining(",")));
        }

        if (nodeOutputInvokers != null && nodeOutputInvokers.size() > 5) {
            stringBuilder.append("...");
        }
        for (RouterSnapshotNode<T> node : nextNode) {
            stringBuilder.append("\n");
            for (int i = 0; i < level; i++) {
                stringBuilder.append("  ");
            }
            stringBuilder.append(node.toString(level + 1));
        }
        return stringBuilder.toString();
    }
}
