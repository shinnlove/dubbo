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
package org.apache.dubbo.rpc.cluster.router.mesh.rule.virtualservice.match;

import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.support.RpcUtils;

import java.util.List;
import java.util.Map;

/**
 * 保存服务网格路由规则所需的名称匹配、{@code argc}、实参数组。
 */
public class DubboMethodMatch {
    /** 名称匹配。由 {@link #setName_match} 更新，{@link #getName_match} 读取。 */
    private StringMatch name_match;

    /** 由 {@link #setArgc} 更新，{@link #getArgc} 读取。 */
    private Integer argc;

    /** 实参数组。由 {@link #setArgs} 更新，{@link #getArgs} 读取。 */
    private List<DubboMethodArg> args;

    /** 由 {@link #setArgp} 更新，{@link #getArgp} 读取。 */
    private List<StringMatch> argp;

    /** 首部集合的索引，映射类型为 {@code Map<String, StringMatch>}。 */
    private Map<String, StringMatch> headers;

    /**
     * 读取名称匹配。
     *
     * @return 名称匹配
     */
    public StringMatch getName_match() {
        return name_match;
    }

    /**
     * 设置名称匹配。
     *
     * @param name_match 名称匹配
     */
    public void setName_match(StringMatch name_match) {
        this.name_match = name_match;
    }

    /**
     * 返回字段 {@code argc}。
     */
    public Integer getArgc() {
        return argc;
    }

    /**
     * 将 {@code argc} 保存到字段 {@code argc}。
     */
    public void setArgc(Integer argc) {
        this.argc = argc;
    }

    /**
     * 读取实参数组。
     *
     * @return 实参数组
     */
    public List<DubboMethodArg> getArgs() {
        return args;
    }

    /**
     * 设置实参数组。
     *
     * @param args 实参数组
     */
    public void setArgs(List<DubboMethodArg> args) {
        this.args = args;
    }

    /**
     * 返回字段 {@code argp}。
     */
    public List<StringMatch> getArgp() {
        return argp;
    }

    /**
     * 将 {@code argp} 保存到字段 {@code argp}。
     */
    public void setArgp(List<StringMatch> argp) {
        this.argp = argp;
    }

    /**
     * 读取首部集合。
     *
     * @return 首部集合
     */
    public Map<String, StringMatch> getHeaders() {
        return headers;
    }

    /**
     * 设置首部集合。
     *
     * @param headers 首部集合
     */
    public void setHeaders(Map<String, StringMatch> headers) {
        this.headers = headers;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "DubboMethodMatch{" + "name_match="
                + name_match + ", argc="
                + argc + ", args="
                + args + ", argp="
                + argp + ", headers="
                + headers + '}';
    }

    /**
     * 判断匹配条件是否成立。
     * {@code nameMatch != null && !nameMatch.isMatch(RpcUtils.getMethodName(invocation))} 成立时返回 {@code false}。
     *
     * @param invocation 本次调用描述
     * @return 条件是否成立
     */
    public boolean isMatch(Invocation invocation) {
        StringMatch nameMatch = getName_match();
        if (nameMatch != null && !nameMatch.isMatch(RpcUtils.getMethodName(invocation))) {
            return false;
        }

        Integer argc = getArgc();
        Object[] arguments = invocation.getArguments();
        if (argc != null
                && ((argc != 0 && (arguments == null || arguments.length == 0)) || (argc != arguments.length))) {
            return false;
        }

        List<StringMatch> argp = getArgp();
        Class<?>[] parameterTypes = invocation.getParameterTypes();
        if (argp != null && argp.size() > 0) {
            if (parameterTypes == null || parameterTypes.length == 0) {
                return false;
            }
            if (argp.size() != parameterTypes.length) {
                return false;
            }

            for (int index = 0; index < argp.size(); index++) {
                boolean match = argp.get(index).isMatch(parameterTypes[index].getName())
                        || argp.get(index).isMatch(parameterTypes[index].getSimpleName());
                if (!match) {
                    return false;
                }
            }
        }

        List<DubboMethodArg> args = getArgs();
        if (args != null && args.size() > 0) {
            if (arguments == null || arguments.length == 0) {
                return false;
            }

            for (DubboMethodArg dubboMethodArg : args) {
                int index = dubboMethodArg.getIndex();
                if (index >= arguments.length) {
                    throw new IndexOutOfBoundsException("DubboMethodArg index >= parameters.length");
                }
                if (!dubboMethodArg.isMatch(arguments[index])) {
                    return false;
                }
            }
        }

        return true;
    }
}
