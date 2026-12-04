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
package org.apache.dubbo.rpc.cluster.router.script;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.common.utils.Holder;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.cluster.router.RouterSnapshotNode;
import org.apache.dubbo.rpc.cluster.router.state.AbstractStateRouter;
import org.apache.dubbo.rpc.cluster.router.state.BitList;
import org.apache.dubbo.rpc.support.RpcUtils;

import javax.script.Bindings;
import javax.script.Compilable;
import javax.script.CompiledScript;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;

import java.security.AccessControlContext;
import java.security.AccessController;
import java.security.CodeSource;
import java.security.Permissions;
import java.security.PrivilegedAction;
import java.security.ProtectionDomain;
import java.security.cert.Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CLUSTER_SCRIPT_EXCEPTION;
import static org.apache.dubbo.rpc.cluster.Constants.DEFAULT_SCRIPT_TYPE_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.FORCE_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.RULE_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.RUNTIME_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.TYPE_KEY;

/**
 * 消费者的候选地址路由中的 {@code ScriptStateRouter}。
 * 承接 {@link org.apache.dubbo.rpc.cluster.router.state.AbstractStateRouter} 的约定。
 * 主要处理入口为 {@code createBindings}。
 *
 * ScriptRouter
 */
public class ScriptStateRouter<T> extends AbstractStateRouter<T> {
    /** 字符串常量，取值为 {@code "SCRIPT_ROUTER"}。 */
    public static final String NAME = "SCRIPT_ROUTER";

    private static final int SCRIPT_ROUTER_DEFAULT_PRIORITY = 0;

    /** 记录 ScriptStateRouter 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(ScriptStateRouter.class);

    private static final ConcurrentMap<String, ScriptEngine> ENGINES = new ConcurrentHashMap<>();

    /** 在 {@link #createBindings} 中通过 {@code createBindings} 访问的 {@code ScriptEngine}。 */
    private final ScriptEngine engine;

    /** 规则。 */
    private final String rule;

    private CompiledScript function;

    private AccessControlContext accessControlContext;

    {
        // Just give permission of reflect to access member.
        Permissions perms = new Permissions();
        perms.add(new RuntimePermission("accessDeclaredMembers"));
        // Cast to Certificate[] required because of ambiguity:
        ProtectionDomain domain = new ProtectionDomain(new CodeSource(null, (Certificate[]) null), perms);
        accessControlContext = new AccessControlContext(new ProtectionDomain[] {domain});
    }

    /**
     * 使用URL 创建 {@code ScriptStateRouter}。
     *
     * @param url 本次操作使用的 URL
     */
    public ScriptStateRouter(URL url) {
        super(url);
        this.setUrl(url);

        engine = getEngine(url);
        rule = getRule(url);
        try {
            Compilable compilable = (Compilable) engine;
            function = compilable.compile(rule);
        } catch (ScriptException e) {
            logger.error(
                    CLUSTER_SCRIPT_EXCEPTION,
                    "script route rule invalid",
                    "",
                    "script route error, rule has been ignored. rule: " + rule + ", url: "
                            + RpcContext.getServiceContext().getUrl(),
                    e);
        }
    }

    /**
     * 读取规则。
     * {@code StringUtils.isEmpty(vRule)} 成立时抛出 {@code IllegalStateException}。
     *
     * get rule from url parameters.
     *
     * @param url 本次操作使用的 URL
     * @return 规则
     */
    private String getRule(URL url) {
        String vRule = url.getParameterAndDecoded(RULE_KEY);
        if (StringUtils.isEmpty(vRule)) {
            throw new IllegalStateException("route rule can not be empty.");
        }
        return vRule;
    }

    /**
     * 相关处理委托给 {@code url.getParameter}。
     *
     * create ScriptEngine instance by type from url parameters, then cache it
     *
     * @param url 本次操作使用的 URL
     */
    private ScriptEngine getEngine(URL url) {
        String type = url.getParameter(TYPE_KEY, DEFAULT_SCRIPT_TYPE_KEY);

        return ConcurrentHashMapUtils.computeIfAbsent(ENGINES, type, t -> {
            ScriptEngine scriptEngine = new ScriptEngineManager().getEngineByName(type);
            if (scriptEngine == null) {
                throw new IllegalStateException("unsupported route engine type: " + type);
            }
            return scriptEngine;
        });
    }

    /**
     * 内部调用 {@link #createBindings}。
     *
     * @see org.apache.dubbo.rpc.cluster.router.state.AbstractStateRouter#doRoute
     */
    @Override
    protected BitList<Invoker<T>> doRoute(
            BitList<Invoker<T>> invokers,
            URL url,
            Invocation invocation,
            boolean needToPrintMessage,
            Holder<RouterSnapshotNode<T>> nodeHolder,
            Holder<String> messageHolder)
            throws RpcException {
        if (engine == null || function == null) {
            if (needToPrintMessage) {
                messageHolder.set("Directly Return. Reason: engine or function is null");
            }
            return invokers;
        }
        Bindings bindings = createBindings(invokers, invocation);
        return getRoutedInvokers(
                invokers,
                AccessController.doPrivileged(
                        (PrivilegedAction<Object>) () -> {
                            try {
                                return function.eval(bindings);
                            } catch (ScriptException e) {
                                logger.error(
                                        CLUSTER_SCRIPT_EXCEPTION,
                                        "Scriptrouter exec script error",
                                        "",
                                        "Script route error, rule has been ignored. rule: " + rule + ", method:"
                                                + RpcUtils.getMethodName(invocation) + ", url: "
                                                + RpcContext.getContext().getUrl(),
                                        e);
                                return invokers;
                            }
                        },
                        accessControlContext));
    }

    /**
     * 相关处理委托给 {@code invokers.clone}。
     *
     * get routed invokers from result of script rule evaluation
     *
     * @param invokers 候选调用器集合
     * @param obj 对象
     */
    @SuppressWarnings("unchecked")
    protected BitList<Invoker<T>> getRoutedInvokers(BitList<Invoker<T>> invokers, Object obj) {
        BitList<Invoker<T>> result = invokers.clone();
        if (obj instanceof Invoker[]) {
            result.retainAll(Arrays.asList((Invoker<T>[]) obj));
        } else if (obj instanceof Object[]) {
            result.retainAll(
                    Arrays.stream((Object[]) obj).map(item -> (Invoker<T>) item).collect(Collectors.toList()));
        } else {
            result.retainAll((List<Invoker<T>>) obj);
        }
        return result;
    }

    /**
     * 通过 {@code bindings} 记录键值映射。
     *
     * create bindings for script engine
     *
     * @param invokers 候选调用器集合
     * @param invocation 本次调用描述
     */
    private Bindings createBindings(List<Invoker<T>> invokers, Invocation invocation) {
        Bindings bindings = engine.createBindings();
        // create a new List of invokers
        bindings.put("invokers", new ArrayList<>(invokers));
        bindings.put("invocation", invocation);
        bindings.put("context", RpcContext.getClientAttachment());
        return bindings;
    }

    /**
     * 判断运行时条件是否成立。判定条件为 {@code this.getUrl().getParameter(RUNTIME_KEY, false)}。
     *
     * @see org.apache.dubbo.rpc.cluster.router.state.AbstractStateRouter#isRuntime
     */
    @Override
    public boolean isRuntime() {
        return this.getUrl().getParameter(RUNTIME_KEY, false);
    }

    /**
     * 检查当前状态。判定条件为 {@code this.getUrl().getParameter(FORCE_KEY, false)}。
     *
     * @see org.apache.dubbo.rpc.cluster.router.state.AbstractStateRouter#isForce
     */
    @Override
    public boolean isForce() {
        return this.getUrl().getParameter(FORCE_KEY, false);
    }
}
