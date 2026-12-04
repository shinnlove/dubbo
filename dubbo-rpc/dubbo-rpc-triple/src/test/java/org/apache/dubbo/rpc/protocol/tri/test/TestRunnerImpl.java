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
package org.apache.dubbo.rpc.protocol.tri.test;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.utils.Assert;
import org.apache.dubbo.common.utils.ClassUtils;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.config.Constants;
import org.apache.dubbo.remoting.http12.HttpMethods;
import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.h2.Http2InputMessage;
import org.apache.dubbo.remoting.http12.h2.Http2InputMessageFrame;
import org.apache.dubbo.remoting.http12.message.HttpMessageDecoder;
import org.apache.dubbo.remoting.http12.message.HttpMessageEncoder;
import org.apache.dubbo.remoting.http12.message.MediaType;
import org.apache.dubbo.remoting.http12.message.codec.JsonCodec;
import org.apache.dubbo.rpc.Protocol;
import org.apache.dubbo.rpc.ProxyFactory;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ModuleServiceRepository;
import org.apache.dubbo.rpc.model.ProviderModel;
import org.apache.dubbo.rpc.model.ServiceDescriptor;
import org.apache.dubbo.rpc.model.ServiceMetadata;
import org.apache.dubbo.rpc.protocol.tri.RpcInvocationBuildContext;
import org.apache.dubbo.rpc.protocol.tri.TripleConstants;
import org.apache.dubbo.rpc.protocol.tri.rest.RestHttpMessageCodec;
import org.apache.dubbo.rpc.protocol.tri.rest.util.RequestUtils;
import org.apache.dubbo.rpc.protocol.tri.test.TestRunnerBuilder.TProvider;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 测试使用的 {@code TestRunnerImpl}，以 {@link org.apache.dubbo.rpc.protocol.tri.test.TestRunner} 作为协作契约。
 */
final class TestRunnerImpl implements TestRunner {

    /** 测试中创建并持有的 {@code Http2InputMessage} 实例。 */
    static final Http2InputMessage END = new Http2InputMessageFrame(new ByteArrayInputStream(new byte[0]), true);

    /** 测试使用的框架作用域模型。 */
    private final FrameworkModel frameworkModel;

    /** 测试使用的应用作用域模型。 */
    private final ApplicationModel applicationModel;

    /**
     * 使用{@code providers} 创建 {@code TestRunnerImpl}。
     */
    TestRunnerImpl(List<TProvider<?>> providers) {
        frameworkModel = FrameworkModel.defaultModel();
        applicationModel = frameworkModel.newApplication();
        Protocol protocol = applicationModel.getExtensionLoader(Protocol.class).getExtension(TestProtocol.NAME);
        ProxyFactory proxy =
                applicationModel.getExtensionLoader(ProxyFactory.class).getAdaptiveExtension();
        for (TProvider<?> provider : providers) {
            registerProvider(provider, protocol, proxy);
        }
    }

    /**
     * 注册提供者。通过 {@code parameters} 记录键值映射。
     *
     * @param provider 提供者
     * @param protocol 协议
     * @param proxy 代理对象
     */
    private <T> void registerProvider(TProvider<T> provider, Protocol protocol, ProxyFactory proxy) {
        Class<T> type = provider.type;
        String typeName = type.getName();
        Map<String, String> parameters = new LinkedHashMap<>(provider.parameters);
        parameters.put(CommonConstants.INTERFACE_KEY, typeName);
        String contextPath = parameters.get(Constants.CONTEXTPATH_KEY);
        String path = contextPath == null ? typeName : contextPath + '/' + typeName;
        URL providerUrl = new URL(TestProtocol.NAME, TestProtocol.HOST, TestProtocol.PORT, path, parameters);
        ModuleServiceRepository serviceRepository =
                applicationModel.getDefaultModule().getServiceRepository();
        ServiceDescriptor serviceDescriptor = serviceRepository.registerService(type);
        ProviderModel providerModel = new ProviderModel(
                providerUrl.getServiceKey(),
                provider.service,
                serviceDescriptor,
                new ServiceMetadata(),
                ClassUtils.getClassLoader(type));
        serviceRepository.registerProvider(providerModel);
        providerUrl = providerUrl.setServiceModel(providerModel);
        protocol.export(proxy.getInvoker(provider.service, type, providerUrl));
    }

    /**
     * 相关处理委托给 {@code request.setMethod}。
     *
     * @param request 请求
     */
    @Override
    @SuppressWarnings("unchecked")
    public TestResponse run(TestRequest request) {
        MockH2StreamChannel channel = new MockH2StreamChannel();
        URL url = new URL(TestProtocol.NAME, TestProtocol.HOST, TestProtocol.PORT, request.getProviderParams());
        TestServerTransportListener listener = new TestServerTransportListener(channel, url, frameworkModel);

        if (request.getMethod() == null) {
            request.setMethod(HttpMethods.GET.name());
        }

        String path = request.getPath();
        Assert.notNull(path, "path is required");

        if (!request.getParams().isEmpty()) {
            StringBuilder sb = new StringBuilder(path);
            boolean hasQuery = path.indexOf('?') != -1;
            for (Map.Entry<String, Object> entry : request.getParams().entrySet()) {
                String key = RequestUtils.encodeURL(entry.getKey());
                Object value = entry.getValue();
                if (value instanceof List) {
                    for (Object obj : (List<Object>) value) {
                        if (obj != null) {
                            if (hasQuery) {
                                sb.append('&');
                            } else {
                                hasQuery = true;
                                sb.append('?');
                            }
                            sb.append(key).append('=').append(RequestUtils.encodeURL(obj.toString()));
                        }
                    }
                } else if (value instanceof Object[]) {
                    for (Object obj : (Object[]) value) {
                        if (obj != null) {
                            if (hasQuery) {
                                sb.append('&');
                            } else {
                                hasQuery = true;
                                sb.append('?');
                            }
                            sb.append(key).append('=').append(RequestUtils.encodeURL(obj.toString()));
                        }
                    }
                } else {
                    if (hasQuery) {
                        sb.append('&');
                    } else {
                        hasQuery = true;
                        sb.append('?');
                    }
                    sb.append(key);
                    if (value != null) {
                        sb.append('=').append(RequestUtils.encodeURL(value.toString()));
                    }
                }
            }
            request.setPath(sb.toString());
        }

        if (!request.getCookies().isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, String> entry : request.getCookies().entrySet()) {
                sb.append(entry.getKey())
                        .append('=')
                        .append(RequestUtils.encodeURL(entry.getValue()))
                        .append(';');
            }
            request.setHeader("cookie", sb.toString());
        }

        listener.onMetadata(request.toMetadata());
        RpcInvocationBuildContext context = listener.getContext();
        HttpMessageDecoder decoder = JsonCodec.INSTANCE;
        if (context != null) {
            String ct = request.getContentType();
            boolean isForm = ct != null && ct.startsWith(MediaType.APPLICATION_FROM_URLENCODED.getName());
            HttpMessageEncoder encoder;
            Object coder;
            if (isForm) {
                encoder = UrlEncodeFormEncoder.INSTANCE;
                coder = context.getHttpMessageDecoder();
            } else {
                encoder = context.getHttpMessageEncoder();
                coder = encoder;
            }
            if (coder instanceof RestHttpMessageCodec) {
                coder = ((RestHttpMessageCodec) coder).getMessageEncoder();
                if (coder instanceof HttpMessageDecoder) {
                    decoder = (HttpMessageDecoder) coder;
                }
            }

            HttpRequest hRequest = (HttpRequest) context.getAttributes().get(TripleConstants.HTTP_REQUEST_KEY);
            if (CollectionUtils.isEmpty(request.getBodies())) {
                if (HttpMethods.supportBody(hRequest.method())) {
                    listener.onData(END);
                }
            } else {
                for (Object body : request.getBodies()) {
                    byte[] bytes;
                    if (body instanceof String) {
                        bytes = ((String) body).getBytes(StandardCharsets.UTF_8);
                    } else {
                        ByteArrayOutputStream bos = new ByteArrayOutputStream(256);
                        encoder.encode(bos, body);
                        bytes = bos.toByteArray();
                    }
                    listener.onData(new Http2InputMessageFrame(new ByteArrayInputStream(bytes), false));
                }
                listener.onData(END);
            }
        }
        return new TestResponse(channel.getHttpMetadata().headers(), channel.getBodies(), decoder);
    }

    /**
     * 结果取自 {@code run(request).getBody(type)}。
     *
     * @param request 请求
     * @param type 类型
     */
    @Override
    public <T> T run(TestRequest request, Class<T> type) {
        return run(request).getBody(type);
    }

    /**
     * 结果取自 {@code run(request.setMethod(HttpMethods.GET.name()), type)}。
     *
     * @param request 请求
     * @param type 类型
     */
    @Override
    public <T> T get(TestRequest request, Class<T> type) {
        return run(request.setMethod(HttpMethods.GET.name()), type);
    }

    /**
     * 结果取自 {@code get(request, String.class)}。
     *
     * @param request 请求
     */
    @Override
    public String get(TestRequest request) {
        return get(request, String.class);
    }

    /**
     * 结果取自 {@code get(new TestRequest(path), type)}。
     *
     * @param path 路径
     * @param type 类型
     */
    @Override
    public <T> T get(String path, Class<T> type) {
        return get(new TestRequest(path), type);
    }

    /**
     * 结果取自 {@code run(new TestRequest(path).setMethod(HttpMethods.GET.name())).getBodies(type)}。
     *
     * @param path 路径
     * @param type 类型
     */
    @Override
    public <T> List<T> gets(String path, Class<T> type) {
        return run(new TestRequest(path).setMethod(HttpMethods.GET.name())).getBodies(type);
    }

    /**
     * 结果取自 {@code get(new TestRequest(path))}。
     *
     * @param path 路径
     */
    @Override
    public String get(String path) {
        return get(new TestRequest(path));
    }

    /**
     * 结果取自 {@code gets(path, String.class)}。
     *
     * @param path 路径
     */
    @Override
    public List<String> gets(String path) {
        return gets(path, String.class);
    }

    /**
     * 结果取自 {@code run(request.setMethod(HttpMethods.POST.name()), type)}。
     *
     * @param request 请求
     * @param type 类型
     */
    @Override
    public <T> T post(TestRequest request, Class<T> type) {
        return run(request.setMethod(HttpMethods.POST.name()), type);
    }

    /**
     * 结果取自 {@code post(request, String.class)}。
     *
     * @param request 请求
     */
    @Override
    public String post(TestRequest request) {
        return post(request, String.class);
    }

    /**
     * 结果取自 {@code post(new TestRequest(path).setBody(body), type)}。
     *
     * @param path 路径
     * @param body 消息体
     * @param type 类型
     */
    @Override
    public <T> T post(String path, Object body, Class<T> type) {
        return post(new TestRequest(path).setBody(body), type);
    }

    /**
     * 内部调用 {@code run}。
     *
     * @param path 路径
     * @param body 消息体
     * @param type 类型
     */
    @Override
    public <T> List<T> posts(String path, Object body, Class<T> type) {
        return run(new TestRequest(path).setMethod(HttpMethods.POST.name()).setBody(body))
                .getBodies(type);
    }

    /**
     * 结果取自 {@code post(new TestRequest(path).setBody(body))}。
     *
     * @param path 路径
     * @param body 消息体
     */
    @Override
    public String post(String path, Object body) {
        return post(new TestRequest(path).setBody(body));
    }

    /**
     * 结果取自 {@code posts(path, body, String.class)}。
     *
     * @param path 路径
     * @param body 消息体
     */
    @Override
    public List<String> posts(String path, Object body) {
        return posts(path, body, String.class);
    }

    /**
     * 结果取自 {@code run(request.setMethod(HttpMethods.PUT.name()), type)}。
     *
     * @param request 请求
     * @param type 类型
     */
    @Override
    public <T> T put(TestRequest request, Class<T> type) {
        return run(request.setMethod(HttpMethods.PUT.name()), type);
    }

    /**
     * 结果取自 {@code put(request, String.class)}。
     *
     * @param request 请求
     */
    @Override
    public String put(TestRequest request) {
        return put(request, String.class);
    }

    /**
     * 结果取自 {@code put(new TestRequest(path).setBody(body), type)}。
     *
     * @param path 路径
     * @param body 消息体
     * @param type 类型
     */
    @Override
    public <T> T put(String path, Object body, Class<T> type) {
        return put(new TestRequest(path).setBody(body), type);
    }

    /**
     * 结果取自 {@code post(new TestRequest(path).setBody(body))}。
     *
     * @param path 路径
     * @param body 消息体
     */
    @Override
    public String put(String path, Object body) {
        return post(new TestRequest(path).setBody(body));
    }

    /**
     * 结果取自 {@code run(request.setMethod(HttpMethods.PATCH.name()), type)}。
     *
     * @param request 请求
     * @param type 类型
     */
    @Override
    public <T> T patch(TestRequest request, Class<T> type) {
        return run(request.setMethod(HttpMethods.PATCH.name()), type);
    }

    /**
     * 结果取自 {@code patch(request, String.class)}。
     *
     * @param request 请求
     */
    @Override
    public String patch(TestRequest request) {
        return patch(request, String.class);
    }

    /**
     * 结果取自 {@code patch(new TestRequest(path).setBody(body), type)}。
     *
     * @param path 路径
     * @param body 消息体
     * @param type 类型
     */
    @Override
    public <T> T patch(String path, Object body, Class<T> type) {
        return patch(new TestRequest(path).setBody(body), type);
    }

    /**
     * 结果取自 {@code patch(new TestRequest(path).setBody(body))}。
     *
     * @param path 路径
     * @param body 消息体
     */
    @Override
    public String patch(String path, Object body) {
        return patch(new TestRequest(path).setBody(body));
    }

    /**
     * 结果取自 {@code run(request.setMethod(HttpMethods.DELETE.name()), type)}。
     *
     * @param request 请求
     * @param type 类型
     */
    @Override
    public <T> T delete(TestRequest request, Class<T> type) {
        return run(request.setMethod(HttpMethods.DELETE.name()), type);
    }

    /**
     * 结果取自 {@code delete(request, String.class)}。
     *
     * @param request 请求
     */
    @Override
    public String delete(TestRequest request) {
        return delete(request, String.class);
    }

    /**
     * 结果取自 {@code patch(new TestRequest(path), type)}。
     *
     * @param path 路径
     * @param type 类型
     */
    @Override
    public <T> T delete(String path, Class<T> type) {
        return patch(new TestRequest(path), type);
    }

    /**
     * 结果取自 {@code delete(new TestRequest(path))}。
     *
     * @param path 路径
     */
    @Override
    public String delete(String path) {
        return delete(new TestRequest(path));
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code applicationModel.destroy()}。
     */
    @Override
    public void destroy() {
        applicationModel.destroy();
    }
}
