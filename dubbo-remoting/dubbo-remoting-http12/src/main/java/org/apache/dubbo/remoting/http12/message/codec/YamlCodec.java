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
package org.apache.dubbo.remoting.http12.message.codec;

import org.apache.dubbo.common.utils.ClassUtils;
import org.apache.dubbo.common.utils.DefaultSerializeClassChecker;
import org.apache.dubbo.remoting.http12.HttpJsonUtils;
import org.apache.dubbo.remoting.http12.exception.DecodeException;
import org.apache.dubbo.remoting.http12.exception.EncodeException;
import org.apache.dubbo.remoting.http12.exception.HttpStatusException;
import org.apache.dubbo.remoting.http12.message.HttpMessageCodec;
import org.apache.dubbo.remoting.http12.message.MediaType;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.lang.reflect.Type;
import java.nio.charset.Charset;
import java.util.Iterator;

import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;
import org.yaml.snakeyaml.representer.Representer;

/**
 * HTTP 消息与传输中的编解码器。
 * 承接 {@link org.apache.dubbo.remoting.http12.message.HttpMessageCodec} 的约定。
 */
@SuppressWarnings({"unchecked", "rawtypes"})
public class YamlCodec implements HttpMessageCodec {

    public static final YamlCodec INSTANCE = new YamlCodec();

    /** HTTPJSON工具。 */
    private final HttpJsonUtils httpJsonUtils;

    /**
     * 沿用本类的构造流程，以 {@code FrameworkModel.defaultModel()} 作为委托参数。
     */
    private YamlCodec() {
        this(FrameworkModel.defaultModel());
    }

    /**
     * 使用框架作用域模型 创建 {@code YamlCodec}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public YamlCodec(FrameworkModel frameworkModel) {
        httpJsonUtils = frameworkModel.getBeanFactory().getOrRegisterBean(HttpJsonUtils.class);
    }

    /**
     * 内部调用 {@link #createYaml}。
     *
     * @param targetType 目标类型
     * @param charset 字符集
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageDecoder#decode(java.io.InputStream,Class,java.nio.charset.Charset)
     */
    @Override
    public Object decode(InputStream is, Class<?> targetType, Charset charset) throws DecodeException {
        try (InputStreamReader reader = new InputStreamReader(is, charset)) {
            return createYaml().loadAs(reader, (Class) targetType);
        } catch (HttpStatusException e) {
            throw e;
        } catch (Throwable t) {
            throw new DecodeException("Error decoding yaml", t);
        }
    }

    /**
     * {@code targetType instanceof Class} 成立时返回 {@code decode(is, (Class<?>) targetType, charset)}。
     * 内部调用 {@link #createYaml}。
     *
     * @param targetType 目标类型
     * @param charset 字符集
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageDecoder#decode(java.io.InputStream,java.lang.reflect.Type,java.nio.charset.Charset)
     */
    @Override
    public Object decode(InputStream is, Type targetType, Charset charset) throws DecodeException {
        if (targetType instanceof Class) {
            return decode(is, (Class<?>) targetType, charset);
        }

        try (InputStreamReader reader = new InputStreamReader(is, charset)) {
            return httpJsonUtils.convertObject(createYaml().load(reader), targetType);
        } catch (HttpStatusException e) {
            throw e;
        } catch (Throwable t) {
            throw new DecodeException("Error decoding yaml", t);
        }
    }

    /**
     * 内部调用 {@link #createYaml}。
     *
     * @param targetTypes 目标类型集合
     * @param charset 字符集
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageDecoder#decode(java.io.InputStream,Class,java.nio.charset.Charset)
     */
    @Override
    public Object[] decode(InputStream is, Class<?>[] targetTypes, Charset charset) throws DecodeException {
        try (InputStreamReader reader = new InputStreamReader(is, charset)) {
            Yaml yaml = createYaml();
            Iterator<Object> iterator = yaml.loadAll(reader).iterator();
            int len = targetTypes.length;
            Object[] results = new Object[len];
            for (int i = 0; i < len; i++) {
                if (iterator.hasNext()) {
                    Object result = iterator.next();
                    Class targetType = targetTypes[i];
                    if (targetType.isInstance(result)) {
                        results[i] = result;
                    } else {
                        results[i] = yaml.loadAs(yaml.dump(result), targetType);
                    }
                } else {
                    throw new DecodeException("Not enough yaml documents in the stream");
                }
            }
            return results;
        } catch (HttpStatusException e) {
            throw e;
        } catch (Throwable t) {
            throw new DecodeException("Error decoding yaml", t);
        }
    }

    /**
     * 内部调用 {@link #createYaml}。
     *
     * @param data 数据
     * @param charset 字符集
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageEncoder#encode(java.io.OutputStream,Object,java.nio.charset.Charset)
     */
    @Override
    public void encode(OutputStream os, Object data, Charset charset) throws EncodeException {
        try (OutputStreamWriter writer = new OutputStreamWriter(os, charset)) {
            createYaml().dump(data, writer);
        } catch (HttpStatusException e) {
            throw e;
        } catch (Throwable t) {
            throw new EncodeException("Error encoding yaml", t);
        }
    }

    /**
     * 内部调用 {@link #createYaml}。
     *
     * @param data 数据
     * @param charset 字符集
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageEncoder#encode(java.io.OutputStream,Object,java.nio.charset.Charset)
     */
    @Override
    public void encode(OutputStream os, Object[] data, Charset charset) throws EncodeException {
        try (OutputStreamWriter writer = new OutputStreamWriter(os, charset)) {
            createYaml().dump(data, writer);
        } catch (HttpStatusException e) {
            throw e;
        } catch (Throwable t) {
            throw new EncodeException("Error encoding yaml", t);
        }
    }

    /**
     * 返回路径中使用 {@code MediaType.APPLICATION_YAML} 作为结果。
     *
     * @see org.apache.dubbo.remoting.http12.message.CodecMediaType#mediaType
     */
    @Override
    public MediaType mediaType() {
        return MediaType.APPLICATION_YAML;
    }

    /**
     * 相关处理委托给 {@code options.setAllowDuplicateKeys}。
     */
    private Yaml createYaml() {
        LoaderOptions options = new LoaderOptions();
        options.setAllowDuplicateKeys(false);
        DumperOptions dumperOptions = new DumperOptions();
        return new Yaml(new FilteringConstructor(options), new Representer(dumperOptions), dumperOptions, options);
    }

    /**
     * HTTP 消息与传输中的 {@code FilteringConstructor}。承接 {@code Constructor} 的约定。
     */
    private static final class FilteringConstructor extends Constructor {

        /**
         * 将 {@code loaderOptions} 传给父类构造器。
         *
         * @param loaderOptions 加载器选项
         */
        FilteringConstructor(LoaderOptions loaderOptions) {
            super(loaderOptions);
        }

        /**
         * 相关处理委托给 {@code DefaultSerializeClassChecker.getInstance}。
         *
         * @param name 名称
         * @return 对应的 Java 类型
         */
        @Override
        protected Class<?> getClassForName(String name) throws ClassNotFoundException {
            return DefaultSerializeClassChecker.getInstance().loadClass(ClassUtils.getClassLoader(), name);
        }
    }
}
