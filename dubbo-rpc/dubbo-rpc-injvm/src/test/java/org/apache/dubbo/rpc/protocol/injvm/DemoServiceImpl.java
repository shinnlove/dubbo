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
package org.apache.dubbo.rpc.protocol.injvm;

import org.apache.dubbo.rpc.RpcContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 测试使用的 {@code DemoServiceImpl}，以 {@link org.apache.dubbo.rpc.protocol.injvm.DemoService} 作为协作契约。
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
        logger.debug("hello {}", name);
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
     * 结果取自 {@code str.length()}。
     */
    public int stringLength(String str) {
        return str.length();
    }

    /**
     * 读取异步结果。相关处理委托给 {@code Thread.sleep}。
     *
     * @return 异步结果
     */
    @Override
    public String getAsyncResult() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            logger.error("getAsyncResult() Interrupted");
        }
        return "DONE";
    }

    /**
     * 读取应用。
     * 结果取自 {@code RpcContext.getServiceContext().getRemoteApplicationName()}。
     *
     * @return 应用
     */
    @Override
    public String getApplication() {
        return RpcContext.getServiceContext().getRemoteApplicationName();
    }

    /**
     * 读取对端地址。
     * 结果取自 {@code RpcContext.getServiceContext().getRemoteAddressString()}。
     *
     * @return 对端地址
     */
    @Override
    public String getRemoteAddress() {
        return RpcContext.getServiceContext().getRemoteAddressString();
    }
}
