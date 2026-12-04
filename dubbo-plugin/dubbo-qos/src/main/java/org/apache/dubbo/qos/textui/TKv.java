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

import org.apache.dubbo.common.utils.StringUtils;

import java.util.Scanner;

/**
 * QoS 管理命令中的 {@code TKv}。
 * 承接 {@link org.apache.dubbo.qos.textui.TComponent} 的约定。
 *
 * KV
 */
public class TKv implements TComponent {

    /** 在 构造函数 中通过 {@code getBorder} 访问的 {@code TTable}。 */
    private final TTable tTable;

    /**
     * 初始化 {@code TKv}。相关处理委托给 {@code this.tTable.getBorder}。
     */
    public TKv() {
        this.tTable = new TTable(new TTable.ColumnDefine[] {
                    new TTable.ColumnDefine(TTable.Align.RIGHT),
                    new TTable.ColumnDefine(TTable.Align.RIGHT),
                    new TTable.ColumnDefine(TTable.Align.LEFT)
                })
                .padding(0);
        this.tTable.getBorder().set(TTable.Border.BORDER_NON);
    }

    /**
     * 使用{@code keyColumnDefine}、{@code valueColumnDefine} 创建 {@code TKv}。
     */
    public TKv(TTable.ColumnDefine keyColumnDefine, TTable.ColumnDefine valueColumnDefine) {
        this.tTable = new TTable(new TTable.ColumnDefine[] {
                    keyColumnDefine, new TTable.ColumnDefine(TTable.Align.RIGHT), valueColumnDefine
                })
                .padding(0);
        this.tTable.getBorder().set(TTable.Border.BORDER_NON);
    }

    /**
     * 相关处理委托给 {@code tTable.addRow}。
     *
     * @param key 键
     * @param value 值
     */
    public TKv add(final Object key, final Object value) {
        tTable.addRow(key, " : ", value);
        return this;
    }

    /**
     * 结果取自 {@code filterEmptyLine(tTable.rendering())}。
     *
     * @see org.apache.dubbo.qos.textui.TComponent#rendering
     */
    @Override
    public String rendering() {
        return filterEmptyLine(tTable.rendering());
    }

    /**
     * 相关处理委托给 {@code scanner.hasNextLine}。
     *
     * @param content 内容
     */
    private String filterEmptyLine(String content) {
        final StringBuilder sb = new StringBuilder();
        try (Scanner scanner = new Scanner(content)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line != null) {
                    // remove extra space at line's end
                    line = StringUtils.stripEnd(line, " ");
                    if (line.isEmpty()) {
                        line = " ";
                    }
                }
                sb.append(line).append(System.lineSeparator());
            }
        }

        return sb.toString();
    }
}
