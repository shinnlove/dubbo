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
package org.apache.dubbo.gen.tri.reactive;

import org.apache.dubbo.gen.AbstractGenerator;
import org.apache.dubbo.gen.DubboGeneratorPlugin;

/**
 * org.apache.dubbo.gen.tri.reactive中的 {@code ReactorDubbo3TripleGenerator}。
 * 承接 {@link org.apache.dubbo.gen.AbstractGenerator} 的约定。
 */
public class ReactorDubbo3TripleGenerator extends AbstractGenerator {

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code DubboGeneratorPlugin.generate(new ReactorDubbo3TripleGenerator())}。
     *
     * @param args 实参数组
     */
    public static void main(String[] args) {
        DubboGeneratorPlugin.generate(new ReactorDubbo3TripleGenerator());
    }

    /**
     * 读取类前缀。该实现固定返回 {@code "Dubbo"}。
     *
     * @see org.apache.dubbo.gen.AbstractGenerator#getClassPrefix
     */
    @Override
    protected String getClassPrefix() {
        return "Dubbo";
    }

    /**
     * 读取类后缀。该实现固定返回 {@code "Triple"}。
     *
     * @see org.apache.dubbo.gen.AbstractGenerator#getClassSuffix
     */
    @Override
    protected String getClassSuffix() {
        return "Triple";
    }

    /**
     * 该实现固定返回 {@code "ReactorDubbo3TripleStub.mustache"}。
     *
     * @see org.apache.dubbo.gen.AbstractGenerator#getTemplateFileName
     */
    @Override
    protected String getTemplateFileName() {
        return "ReactorDubbo3TripleStub.mustache";
    }

    /**
     * 该实现固定返回 {@code "ReactorDubbo3TripleInterfaceStub.mustache"}。
     *
     * @see org.apache.dubbo.gen.AbstractGenerator#getInterfaceTemplateFileName
     */
    @Override
    protected String getInterfaceTemplateFileName() {
        return "ReactorDubbo3TripleInterfaceStub.mustache";
    }

    @Override
    protected String getSingleTemplateFileName() {
        throw new IllegalStateException("Do not support single template!");
    }

    /**
     * 此实现固定返回 {@code true}。
     *
     * @see org.apache.dubbo.gen.AbstractGenerator#useMultipleTemplate
     */
    @Override
    protected boolean useMultipleTemplate(boolean multipleFiles) {
        return true;
    }
}
