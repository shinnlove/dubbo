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
package org.apache.dubbo.rpc.protocol.tri.rest.mapping;

import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.remoting.http12.HttpMethods;
import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.rpc.protocol.tri.rest.RestConstants;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.ConditionWrapper;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.ConsumesCondition;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.HeadersCondition;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.MethodsCondition;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.ParamsCondition;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.PathCondition;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.PathExpression;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.ProducesCondition;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.ServiceGroupVersionCondition;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.CorsMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ResponseMeta;

import java.util.Objects;

import static org.apache.dubbo.common.utils.ArrayUtils.isEmpty;

/**
 * REST 请求到处理方法的映射中的 {@code RequestMapping}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition} 的约定。
 * 主要处理入口为 {@code builder}。
 */
public final class RequestMapping implements Condition<RequestMapping, HttpRequest> {

    /** 名称。保存 {@link #getName} 返回的值。 */
    private final String name;

    /** 保存 {@link #getSig} 返回的值。 */
    private final String sig;

    /** 保存 {@link #getPathCondition} 返回的值。 */
    private final PathCondition pathCondition;

    /** 保存 {@link #getMethodsCondition} 返回的值。 */
    private final MethodsCondition methodsCondition;

    /** 保存 {@link #getParamsCondition} 返回的值。 */
    private final ParamsCondition paramsCondition;

    /** 保存 {@link #getHeadersCondition} 返回的值。 */
    private final HeadersCondition headersCondition;

    /** 保存 {@link #getConsumesCondition} 返回的值。 */
    private final ConsumesCondition consumesCondition;

    /** 保存 {@link #getProducesCondition} 返回的值。 */
    private final ProducesCondition producesCondition;

    /** 保存 {@link #getCustomCondition} 返回的值。 */
    private final ConditionWrapper customCondition;

    /** 保存 {@link #getCors} 返回的值。 */
    private final CorsMeta cors;

    /** 响应。保存 {@link #getResponse} 返回的值。 */
    private final ResponseMeta response;

    /** 保存 {@link #hashCode} 返回的值。 */
    private int hashCode;

    /**
     * 构造时保存名称、{@code sig}、{@code pathCondition}。
     */
    private RequestMapping(
            String name,
            String sig,
            PathCondition pathCondition,
            MethodsCondition methodsCondition,
            ParamsCondition paramsCondition,
            HeadersCondition headersCondition,
            ConsumesCondition consumesCondition,
            ProducesCondition producesCondition,
            ConditionWrapper customCondition,
            CorsMeta cors,
            ResponseMeta response) {
        this.name = name;
        this.sig = sig;
        this.pathCondition = pathCondition;
        this.methodsCondition = methodsCondition;
        this.paramsCondition = paramsCondition;
        this.headersCondition = headersCondition;
        this.consumesCondition = consumesCondition;
        this.producesCondition = producesCondition;
        this.customCondition = customCondition;
        this.cors = cors;
        this.response = response;
    }

    /**
     * 新建并返回 {@code Builder}。
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 内部调用 {@link #combineName}。
     *
     * @param other 比较对象
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition#combine
     */
    @Override
    public RequestMapping combine(RequestMapping other) {
        return new RequestMapping(
                combineName(name, other.name, other.sig),
                other.sig,
                combine(pathCondition, other.pathCondition),
                combine(methodsCondition, other.methodsCondition),
                combine(paramsCondition, other.paramsCondition),
                combine(headersCondition, other.headersCondition),
                combine(consumesCondition, other.consumesCondition),
                combine(producesCondition, other.producesCondition),
                combine(customCondition, other.customCondition),
                CorsMeta.combine(cors, other.cors),
                ResponseMeta.combine(response, other.response));
    }

    /**
     * 返回路径中使用 {@code otherSig == null ? name : name + '~' + otherSig} 作为结果。
     *
     * @param name 名称
     * @param otherName 比较对象名称
     */
    private String combineName(String name, String otherName, String otherSig) {
        if (name == null) {
            name = otherName;
        } else if (otherName != null) {
            name += '#' + otherName;
        }
        return otherSig == null ? name : name + '~' + otherSig;
    }

    /**
     * 相关处理委托给 {@code source.combine}。
     *
     * @param source 来源
     * @param other 比较对象
     */
    private <T extends Condition<T, HttpRequest>> T combine(T source, T other) {
        return source == null ? other : other == null ? source : source.combine(other);
    }

    /**
     * 结果取自 {@code doMatch(request, new PathCondition(path))}。
     *
     * @param request 请求
     * @param path 路径
     */
    public RequestMapping match(HttpRequest request, PathExpression path) {
        return doMatch(request, new PathCondition(path));
    }

    /**
     * 匹配方法。
     * 判定条件为 {@code methodsCondition == null || methodsCondition.getMethods().contains(method)}。
     *
     * @param method 方法
     * @return 条件是否成立
     */
    public boolean matchMethod(String method) {
        return methodsCondition == null || methodsCondition.getMethods().contains(method);
    }

    /**
     * 匹配参数集合。
     * 判定条件为 {@code paramsCondition == null || paramsCondition.match(request) != null}。
     *
     * @param request 请求
     * @return 条件是否成立
     */
    public boolean matchParams(HttpRequest request) {
        return paramsCondition == null || paramsCondition.match(request) != null;
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code consumesCondition == null || consumesCondition.match(request) != null}。
     *
     * @param request 请求
     * @return 条件是否成立
     */
    public boolean matchConsumes(HttpRequest request) {
        return consumesCondition == null || consumesCondition.match(request) != null;
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code producesCondition == null || producesCondition.match(request) != null}。
     *
     * @param request 请求
     * @return 条件是否成立
     */
    public boolean matchProduces(HttpRequest request) {
        return producesCondition == null || producesCondition.match(request) != null;
    }

    /**
     * 结果取自 {@code doMatch(request, null)}。
     *
     * @param request 请求
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition#match
     */
    @Override
    public RequestMapping match(HttpRequest request) {
        return doMatch(request, null);
    }

    /**
     * 相关处理委托给 {@code methodsCondition.match}。
     *
     * @param request 请求
     */
    private RequestMapping doMatch(HttpRequest request, PathCondition pathCondition) {
        MethodsCondition methods = null;
        if (methodsCondition != null) {
            methods = methodsCondition.match(request);
            if (methods == null) {
                return null;
            }
        }

        PathCondition paths = pathCondition;
        if (paths == null && this.pathCondition != null) {
            paths = this.pathCondition.match(request);
            if (paths == null) {
                return null;
            }
        }

        ParamsCondition params = null;
        if (paramsCondition != null) {
            params = paramsCondition.match(request);
            if (params == null) {
                return null;
            }
        }

        HeadersCondition headers = null;
        if (headersCondition != null) {
            headers = headersCondition.match(request);
            if (headers == null) {
                return null;
            }
        }

        ConsumesCondition consumes = null;
        if (consumesCondition != null) {
            consumes = consumesCondition.match(request);
            if (consumes == null) {
                return null;
            }
        }

        ProducesCondition produces = null;
        if (producesCondition != null) {
            produces = producesCondition.match(request);
            if (produces == null) {
                return null;
            }
        }

        ConditionWrapper custom = null;
        if (customCondition != null) {
            custom = customCondition.match(request);
            if (custom == null) {
                return null;
            }
        }

        if (StringUtils.isNotEmpty(sig)) {
            String rSig = request.attribute(RestConstants.SIG_ATTRIBUTE);
            if (rSig != null && !rSig.equals(sig)) {
                return null;
            }
        }

        return new RequestMapping(
                name, sig, paths, methods, params, headers, consumes, produces, custom, cors, response);
    }

    /**
     * 读取名称。
     *
     * @return 名称
     */
    public String getName() {
        return name;
    }

    /**
     * 返回字段 {@code sig}。
     */
    public String getSig() {
        return sig;
    }

    /**
     * 返回字段 {@code pathCondition}。
     */
    public PathCondition getPathCondition() {
        return pathCondition;
    }

    /**
     * 返回字段 {@code methodsCondition}。
     */
    public MethodsCondition getMethodsCondition() {
        return methodsCondition;
    }

    /**
     * 返回字段 {@code paramsCondition}。
     */
    public ParamsCondition getParamsCondition() {
        return paramsCondition;
    }

    /**
     * 返回字段 {@code headersCondition}。
     */
    public HeadersCondition getHeadersCondition() {
        return headersCondition;
    }

    /**
     * 返回字段 {@code consumesCondition}。
     */
    public ConsumesCondition getConsumesCondition() {
        return consumesCondition;
    }

    /**
     * 返回字段 {@code producesCondition}。
     */
    public ProducesCondition getProducesCondition() {
        return producesCondition;
    }

    /**
     * 返回字段 {@code customCondition}。
     */
    public ConditionWrapper getCustomCondition() {
        return customCondition;
    }

    /**
     * 返回字段 {@code cors}。
     */
    public CorsMeta getCors() {
        return cors;
    }

    /**
     * 读取响应。
     *
     * @return 响应
     */
    public ResponseMeta getResponse() {
        return response;
    }

    /**
     * 按本类型的自然顺序与另一对象比较。相关处理委托给 {@code HttpMethods.HEAD.name}。
     *
     * @param other 比较对象
     * @param request 请求
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition.Condition#compareTo
     */
    @Override
    public int compareTo(RequestMapping other, HttpRequest request) {
        int result;
        if (methodsCondition != null && HttpMethods.HEAD.name().equals(request.method())) {
            result = methodsCondition.compareTo(other.methodsCondition, request);
            if (result != 0) {
                return result;
            }
        }
        if (pathCondition != null) {
            result = pathCondition.compareTo(other.pathCondition, request);
            if (result != 0) {
                return result;
            }
        }
        if (paramsCondition != null) {
            result = paramsCondition.compareTo(other.paramsCondition, request);
            if (result != 0) {
                return result;
            }
        }
        if (headersCondition != null) {
            result = headersCondition.compareTo(other.headersCondition, request);
            if (result != 0) {
                return result;
            }
        }
        if (consumesCondition != null) {
            result = consumesCondition.compareTo(other.consumesCondition, request);
            if (result != 0) {
                return result;
            }
        }
        if (producesCondition != null) {
            result = producesCondition.compareTo(other.producesCondition, request);
            if (result != 0) {
                return result;
            }
        }
        if (methodsCondition != null) {
            result = methodsCondition.compareTo(other.methodsCondition, request);
            if (result != 0) {
                return result;
            }
        }
        if (customCondition != null) {
            result = customCondition.compareTo(other.customCondition, request);
            if (result != 0) {
                return result;
            }
        }
        if (sig != null && other.sig != null) {
            int size = request.queryParameters().size();
            int size1 = sig.length();
            int size2 = other.sig.length();
            if (size1 == size) {
                if (size2 != size) {
                    return -1;
                }
            } else if (size2 == size) {
                return 1;
            }
        }
        return 0;
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     */
    @Override
    public int hashCode() {
        int hashCode = this.hashCode;
        if (hashCode == 0) {
            hashCode = Objects.hash(
                    pathCondition,
                    methodsCondition,
                    paramsCondition,
                    headersCondition,
                    consumesCondition,
                    producesCondition,
                    customCondition,
                    sig);
            this.hashCode = hashCode;
        }
        return hashCode;
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == obj} 成立时返回 {@code true}。
     *
     * @param obj 对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || obj.getClass() != RequestMapping.class) {
            return false;
        }
        RequestMapping other = (RequestMapping) obj;
        return Objects.equals(pathCondition, other.pathCondition)
                && Objects.equals(methodsCondition, other.methodsCondition)
                && Objects.equals(paramsCondition, other.paramsCondition)
                && Objects.equals(headersCondition, other.headersCondition)
                && Objects.equals(consumesCondition, other.consumesCondition)
                && Objects.equals(producesCondition, other.producesCondition)
                && Objects.equals(customCondition, other.customCondition)
                && Objects.equals(sig, other.sig);
    }

    /**
     * 转换为字符串。相关处理委托给 {@code sb.append}。
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("RequestMapping{name='");
        sb.append(name).append('\'');
        if (pathCondition != null) {
            sb.append(", path=").append(pathCondition);
        }
        if (methodsCondition != null) {
            sb.append(", methods=").append(methodsCondition);
        }
        if (paramsCondition != null) {
            sb.append(", params=").append(paramsCondition);
        }
        if (headersCondition != null) {
            sb.append(", headers=").append(headersCondition);
        }
        if (consumesCondition != null) {
            sb.append(", consumes=").append(consumesCondition);
        }
        if (producesCondition != null) {
            sb.append(", produces=").append(producesCondition);
        }
        if (customCondition != null) {
            sb.append(", custom=").append(customCondition);
        }
        if (response != null) {
            sb.append(", response=").append(response);
        }
        if (cors != null) {
            sb.append(", cors=").append(cors);
        }
        sb.append('}');
        return sb.toString();
    }

    /**
     * REST 请求到处理方法的映射中的构建器。处理入口为 {@code build}。
     */
    public static final class Builder {

        /** 名称。由 {@link #name} 更新的状态。 */
        private String name;

        /** 由 {@link #sig} 更新的状态。 */
        private String sig;

        /** 上下文路径。由 {@link #contextPath} 更新的状态。 */
        private String contextPath;

        /** 由 {@link #path} 更新的状态。 */
        private String[] paths;

        /** 方法集合。由 {@link #method} 更新的状态。 */
        private String[] methods;

        /** 参数集合。由 {@link #param} 更新的状态。 */
        private String[] params;

        /** 首部集合。由 {@link #header} 更新的状态。 */
        private String[] headers;

        /** 由 {@link #consume} 更新的状态。 */
        private String[] consumes;

        /** 由 {@link #produce} 更新的状态。 */
        private String[] produces;

        /** 由 {@link #custom} 更新的状态。 */
        private Condition<?, HttpRequest> customCondition;

        /** 由 {@link #cors} 更新的状态。 */
        private CorsMeta cors;

        /** 响应状态。由 {@link #responseStatus} 更新的状态。 */
        private Integer responseStatus;

        /** 由 {@link #responseReason} 更新的状态。 */
        private String responseReason;

        /**
         * 设置名称。返回当前对象以便连续配置。
         *
         * @param name 名称
         */
        public Builder name(String name) {
            this.name = name;
            return this;
        }

        /**
         * 将 {@code sig} 保存到字段 {@code sig}。返回当前对象以便连续配置。
         */
        public Builder sig(String sig) {
            this.sig = sig;
            return this;
        }

        /**
         * 设置上下文路径。返回当前对象以便连续配置。
         *
         * @param contextPath 上下文路径
         */
        public Builder contextPath(String contextPath) {
            this.contextPath = contextPath;
            return this;
        }

        /**
         * 将 {@code paths} 保存到字段 {@code paths}。返回当前对象以便连续配置。
         */
        public Builder path(String... paths) {
            this.paths = paths;
            return this;
        }

        /**
         * 设置方法集合。返回当前对象以便连续配置。
         *
         * @param methods 方法集合
         */
        public Builder method(String... methods) {
            this.methods = methods;
            return this;
        }

        /**
         * 设置参数集合。返回当前对象以便连续配置。
         *
         * @param params 参数集合
         */
        public Builder param(String... params) {
            this.params = params;
            return this;
        }

        /**
         * 设置首部集合。返回当前对象以便连续配置。
         *
         * @param headers 首部集合
         */
        public Builder header(String... headers) {
            this.headers = headers;
            return this;
        }

        /**
         * 将 {@code consumes} 保存到字段 {@code consumes}。返回当前对象以便连续配置。
         */
        public Builder consume(String... consumes) {
            this.consumes = consumes;
            return this;
        }

        /**
         * 将 {@code produces} 保存到字段 {@code produces}。返回当前对象以便连续配置。
         */
        public Builder produce(String... produces) {
            this.produces = produces;
            return this;
        }

        /**
         * 将 {@code customCondition} 保存到字段 {@code customCondition}。返回当前对象以便连续配置。
         */
        public Builder custom(Condition<?, HttpRequest> customCondition) {
            this.customCondition = customCondition;
            return this;
        }

        /**
         * 返回路径中使用 {@code this} 作为结果。
         *
         * @param ServiceGroup 服务分组
         * @param ServiceVersion 服务版本
         */
        public Builder service(String ServiceGroup, String ServiceVersion) {
            if (ServiceGroup != null || ServiceVersion != null) {
                customCondition = new ServiceGroupVersionCondition(ServiceGroup, ServiceVersion);
            }
            return this;
        }

        /**
         * 将 {@code cors} 保存到字段 {@code cors}。返回当前对象以便连续配置。
         */
        public Builder cors(CorsMeta cors) {
            this.cors = cors;
            return this;
        }

        /**
         * 将 {@code status} 保存到字段 {@code responseStatus}。返回当前对象以便连续配置。
         *
         * @param status 状态
         */
        public Builder responseStatus(int status) {
            responseStatus = status;
            return this;
        }

        /**
         * 将 {@code reason} 保存到字段 {@code responseReason}。返回当前对象以便连续配置。
         */
        public Builder responseReason(String reason) {
            responseReason = reason;
            return this;
        }

        /**
         * 相关处理委托给 {@code ConditionWrapper.wrap}。
         */
        public RequestMapping build() {
            return new RequestMapping(
                    name,
                    sig,
                    isEmpty(paths) ? null : new PathCondition(contextPath, paths),
                    isEmpty(methods) ? null : new MethodsCondition(methods),
                    isEmpty(params) ? null : new ParamsCondition(params),
                    isEmpty(headers) ? null : new HeadersCondition(headers),
                    isEmpty(consumes) ? null : new ConsumesCondition(consumes),
                    isEmpty(produces) ? null : new ProducesCondition(produces),
                    customCondition == null ? null : ConditionWrapper.wrap(customCondition),
                    cors == null || cors.isEmpty() ? null : cors,
                    responseStatus == null ? null : new ResponseMeta(responseStatus, responseReason));
        }
    }
}
