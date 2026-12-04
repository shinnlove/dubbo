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
package org.apache.dubbo.common.bytecode;

import java.io.InputStream;
import java.net.URL;
import javassist.LoaderClassPath;
import javassist.NotFoundException;

/**
 * 代理与字节码生成中的 {@code DubboLoaderClassPath}。承接 {@code LoaderClassPath} 的约定。
 *
 * Ensure javassist will load Dubbo's class from Dubbo's classLoader
 */
public class DubboLoaderClassPath extends LoaderClassPath {
    /**
     * 将 {@code DubboLoaderClassPath.class.getClassLoader()} 传给父类构造器。
     */
    public DubboLoaderClassPath() {
        super(DubboLoaderClassPath.class.getClassLoader());
    }

    /**
     * 相关处理委托给 {@code classname.startsWith}。
     */
    @Override
    public InputStream openClassfile(String classname) throws NotFoundException {
        if (!classname.startsWith("org.apache.dubbo")
                && !classname.startsWith("grpc.health")
                && !classname.startsWith("com.google")) {
            return null;
        }
        return super.openClassfile(classname);
    }

    /**
     * {@code !classname.startsWith("org.apache.dubbo")} 成立时返回 {@code null}。
     * 相关处理委托给 {@code classname.startsWith}。
     *
     * @return 本次操作得到的 URL
     */
    @Override
    public URL find(String classname) {
        if (!classname.startsWith("org.apache.dubbo")) {
            return null;
        }
        return super.find(classname);
    }
}
