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
package org.apache.dubbo.rpc.support;

import org.apache.dubbo.rpc.CustomArgument;
import org.apache.dubbo.rpc.RpcContext;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 测试使用的 {@code DemoServiceImpl}，以 {@link org.apache.dubbo.rpc.support.DemoService} 作为协作契约。
 */
public class DemoServiceImpl implements DemoService {
    /** 记录 DemoServiceImpl 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(DemoServiceImpl.class);

    /**
     * 初始化 {@code DemoServiceImpl}。
     */
    public DemoServiceImpl() {
        super();
    }

    public void sayHello(String name) {
        logger.info("hello {}", name);
    }

    /**
     * 返回路径中使用 {@code text} 作为结果。
     *
     * @param text 文本
     */
    public String echo(String text) {
        return text;
    }

    /**
     * 结果取自 {@code System.currentTimeMillis()}。
     */
    public long timestamp() {
        return System.currentTimeMillis();
    }

    /**
     * 读取线程名。结果取自 {@code Thread.currentThread().getName()}。
     *
     * @return 线程名
     */
    public String getThreadName() {
        return Thread.currentThread().getName();
    }

    /**
     * 读取大小。{@code strs}为空时返回 {@code -1}。
     *
     * @return 大小
     */
    public int getSize(String[] strs) {
        if (strs == null) return -1;
        return strs.length;
    }

    /**
     * 读取大小。{@code os}为空时返回 {@code -1}。
     *
     * @return 大小
     */
    public int getSize(Object[] os) {
        if (os == null) return -1;
        return os.length;
    }

    /**
     * 相关处理委托给 {@code RpcContext.getServiceContext}。
     *
     * @param service 服务
     * @param method 方法
     */
    public Object invoke(String service, String method) throws Exception {
        logger.info(
                "RpcContext.getServerAttachment().getRemoteHost()={}",
                RpcContext.getServiceContext().getRemoteHost());
        return service + ":" + method;
    }

    /**
     * {@code types.length == 0} 成立时返回 {@code Type.Lower}。
     *
     * @param types 类型集合
     */
    public Type enumlength(Type... types) {
        if (types.length == 0) return Type.Lower;
        return types[0];
    }

    /**
     * 返回路径中使用 {@code type} 作为结果。
     *
     * @param type 类型
     */
    public Type enumlength(Type type) {
        return type;
    }

    /**
     * 结果取自 {@code str.length()}。
     */
    public int stringLength(String str) {
        return str.length();
    }

    /**
     * 结果取自 {@code arg1.toString()}。
     */
    public String get(CustomArgument arg1) {
        return arg1.toString();
    }

    /**
     * 返回路径中使用 {@code arg} 作为结果。
     *
     * @return 字节
     */
    public byte getbyte(byte arg) {
        return arg;
    }

    /**
     * 返回路径中使用 {@code person} 作为结果。
     */
    public Person getPerson(Person person) {
        return person;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public String testReturnType(String str) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public List<String> testReturnType1(String str) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @return 表示后续完成结果的 Future
     */
    @Override
    public CompletableFuture<String> testReturnType2(String str) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @return 表示后续完成结果的 Future
     */
    @Override
    public CompletableFuture<List<String>> testReturnType3(String str) {
        return null;
    }

    /**
     * 结果取自 {@code CompletableFuture.completedFuture("")}。
     *
     * @return 表示后续完成结果的 Future
     */
    @Override
    public CompletableFuture testReturnType4(String str) {
        return CompletableFuture.completedFuture("");
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @return 表示后续完成结果的 Future
     */
    @Override
    public CompletableFuture<Map<String, String>> testReturnType5(String str) {
        return null;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void $invoke(String s1, String s2) {}
}
