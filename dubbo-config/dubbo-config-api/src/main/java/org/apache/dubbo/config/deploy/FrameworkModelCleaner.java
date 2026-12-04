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
package org.apache.dubbo.config.deploy;

import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.rpc.Protocol;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ScopeModelDestroyListener;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CONFIG_UNDEFINED_PROTOCOL;

/**
 * 部署生命周期中的 {@code FrameworkModelCleaner}。
 * 承接 {@link org.apache.dubbo.rpc.model.ScopeModelDestroyListener} 的约定。
 *
 * A cleaner to release resources of framework model
 */
public class FrameworkModelCleaner implements ScopeModelDestroyListener<FrameworkModel> {

    /** 记录 FrameworkModelCleaner 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(FrameworkModelCleaner.class);

    /** 协议销毁标志。 */
    private final AtomicBoolean protocolDestroyed = new AtomicBoolean(false);

    /**
     * 判断协议条件是否成立。该实现固定返回 {@code true}。
     *
     * @see org.apache.dubbo.rpc.model.ScopeModelDestroyListener#isProtocol
     */
    @Override
    public boolean isProtocol() {
        return true;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code destroyFrameworkResources(frameworkModel)}。
     *
     * @param frameworkModel 框架作用域模型
     * @see org.apache.dubbo.rpc.model.ScopeModelDestroyListener#onDestroy
     */
    @Override
    public void onDestroy(FrameworkModel frameworkModel) {
        destroyFrameworkResources(frameworkModel);
    }

    /**
     * 销毁框架资源集合。具体调用 {@code destroyProtocols(frameworkModel)}。
     *
     * Destroy all framework resources.
     *
     * @param frameworkModel 框架作用域模型
     */
    private void destroyFrameworkResources(FrameworkModel frameworkModel) {
        // destroy protocol in framework scope
        destroyProtocols(frameworkModel);
    }

    /**
     * 销毁协议集合。执行期间释放 {@code protocol}。
     *
     * Destroy all the protocols.
     *
     * @param frameworkModel 框架作用域模型
     */
    private void destroyProtocols(FrameworkModel frameworkModel) {
        if (protocolDestroyed.compareAndSet(false, true)) {
            ExtensionLoader<Protocol> loader = frameworkModel.getExtensionLoader(Protocol.class);
            for (String protocolName : loader.getLoadedExtensions()) {
                try {
                    Protocol protocol = loader.getLoadedExtension(protocolName);
                    if (protocol != null) {
                        protocol.destroy();
                    }
                } catch (Throwable t) {
                    logger.warn(CONFIG_UNDEFINED_PROTOCOL, "", "", t.getMessage(), t);
                }
            }
        }
    }
}
