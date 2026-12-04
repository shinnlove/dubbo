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
package org.apache.dubbo.service;

import org.apache.dubbo.rpc.RpcContext;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 测试使用的 {@code DemoServiceImpl}，以 {@link org.apache.dubbo.service.DemoService} 作为协作契约。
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

    /**
     * 返回路径中使用 {@code "hello " + name} 作为结果。
     *
     * @param name 名称
     */
    public String sayHello(String name) {
        return "hello " + name;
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
     * 返回路径中使用 {@code input + "###" + co.toString()} 作为结果。
     *
     * @param input 输入
     */
    @Override
    public String complexCompute(String input, ComplexObject co) {
        return input + "###" + co.toString();
    }

    /**
     * 新建并返回 {@code ComplexObject}。
     */
    @Override
    public ComplexObject findComplexObject(
            String var1, int var2, long l, String[] var3, List<Integer> var4, ComplexObject.TestEnum testEnum) {

        return new ComplexObject(var1, var2, l, var3, var4, testEnum);
    }

    /**
     * 返回路径中使用 {@code person} 作为结果。
     */
    public Person gerPerson(Person person) {
        return person;
    }
}
