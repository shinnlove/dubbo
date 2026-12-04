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
package org.apache.dubbo.common.serialize.hessian2;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.serialize.ObjectInput;
import org.apache.dubbo.common.serialize.ObjectOutput;
import org.apache.dubbo.common.serialize.Serialization;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Optional;

import static org.apache.dubbo.common.serialize.Constants.HESSIAN2_SERIALIZATION_ID;

/**
 * 在 Dubbo SPI 配置中以 {@code hessian2} 登记到 {@link org.apache.dubbo.common.serialize.Serialization}。
 * 所在模块负责对象序列化。
 *
 * Hessian2 serialization implementation, hessian2 is the default serialization protocol for dubbo
 *
 * <pre>
 *     e.g. &lt;dubbo:protocol serialization="hessian2" /&gt;
 * </pre>
 */
public class Hessian2Serialization implements Serialization {
    /** 记录 Hessian2Serialization 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(Hessian2Serialization.class);

    static {
        Class<?> aClass = null;
        try {
            aClass = com.alibaba.com.caucho.hessian.io.Hessian2Output.class;
        } catch (Throwable ignored) {
        }
        if (aClass == null) {
            logger.info(
                    "Failed to load com.alibaba.com.caucho.hessian.io.Hessian2Output, hessian2 serialization will be disabled.");
            throw new IllegalStateException("The hessian2 is not in classpath.");
        }
    }

    /**
     * 读取内容类型标识。
     *
     * @see org.apache.dubbo.common.serialize.Serialization#getContentTypeId
     */
    @Override
    public byte getContentTypeId() {
        return HESSIAN2_SERIALIZATION_ID;
    }

    /**
     * 读取内容类型。该实现固定返回 {@code "x-application/hessian2"}。
     *
     * @see org.apache.dubbo.common.serialize.Serialization#getContentType
     */
    @Override
    public String getContentType() {
        return "x-application/hessian2";
    }

    /**
     * 相关处理委托给 {@code Optional.ofNullable}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.common.serialize.Serialization#serialize
     */
    @Override
    public ObjectOutput serialize(URL url, OutputStream out) throws IOException {
        Hessian2FactoryManager hessian2FactoryManager = Optional.ofNullable(url)
                .map(URL::getOrDefaultFrameworkModel)
                .orElseGet(FrameworkModel::defaultModel)
                .getBeanFactory()
                .getBean(Hessian2FactoryManager.class);
        return new Hessian2ObjectOutput(out, hessian2FactoryManager);
    }

    /**
     * 相关处理委托给 {@code Optional.ofNullable}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.common.serialize.Serialization#deserialize
     */
    @Override
    public ObjectInput deserialize(URL url, InputStream is) throws IOException {
        Hessian2FactoryManager hessian2FactoryManager = Optional.ofNullable(url)
                .map(URL::getOrDefaultFrameworkModel)
                .orElseGet(FrameworkModel::defaultModel)
                .getBeanFactory()
                .getBean(Hessian2FactoryManager.class);
        return new Hessian2ObjectInput(is, hessian2FactoryManager);
    }
}
