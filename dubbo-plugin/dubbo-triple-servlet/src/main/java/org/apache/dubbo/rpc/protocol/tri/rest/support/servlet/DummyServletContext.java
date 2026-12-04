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
package org.apache.dubbo.rpc.protocol.tri.rest.support.servlet;

import org.apache.dubbo.common.config.Configuration;
import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.protocol.tri.rest.RestConstants;

import javax.servlet.Filter;
import javax.servlet.FilterRegistration;
import javax.servlet.RequestDispatcher;
import javax.servlet.Servlet;
import javax.servlet.ServletContext;
import javax.servlet.ServletRegistration;
import javax.servlet.ServletRegistration.Dynamic;
import javax.servlet.SessionCookieConfig;
import javax.servlet.SessionTrackingMode;
import javax.servlet.descriptor.JspConfigDescriptor;

import java.io.InputStream;
import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;
import java.util.EventListener;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Triple 协议调用中的 {@code DummyServletContext}。承接 {@code ServletContext} 的约定。
 * 主要处理入口为 {@code createServlet}。
 */
final class DummyServletContext implements ServletContext {

    /** 框架作用域模型。 */
    private final FrameworkModel frameworkModel;

    /** 属性集合的索引，映射类型为 {@code Map<String, Object>}。 */
    private final Map<String, Object> attributes = new HashMap<>();

    /** 初始化参数集合的索引，映射类型为 {@code Map<String, String>}。 */
    private final Map<String, String> initParameters = new HashMap<>();

    /**
     * 构造时保存框架作用域模型。
     *
     * @param frameworkModel 框架作用域模型
     */
    public DummyServletContext(FrameworkModel frameworkModel) {
        this.frameworkModel = frameworkModel;
    }

    /**
     * 读取上下文路径。该实现固定返回 {@code ""}。
     *
     * @return 上下文路径
     */
    @Override
    public String getContextPath() {
        return "";
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     *
     * @return 上下文
     */
    @Override
    public ServletContext getContext(String uripath) {
        return this;
    }

    /**
     * 该实现固定返回 {@code 3}。
     */
    @Override
    public int getMajorVersion() {
        return 3;
    }

    /**
     * 该实现固定返回 {@code 1}。
     */
    @Override
    public int getMinorVersion() {
        return 1;
    }

    /**
     * 该实现固定返回 {@code 3}。
     */
    @Override
    public int getEffectiveMajorVersion() {
        return 3;
    }

    /**
     * 该实现固定返回 {@code 1}。
     */
    @Override
    public int getEffectiveMinorVersion() {
        return 1;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param file 文件
     */
    @Override
    public String getMimeType(String file) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param path 路径
     */
    @Override
    public Set<String> getResourcePaths(String path) {
        return null;
    }

    /**
     * 读取资源。该实现固定返回 {@code null}。
     *
     * @param path 路径
     * @return 资源
     */
    @Override
    public URL getResource(String path) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param path 路径
     */
    @Override
    public InputStream getResourceAsStream(String path) {
        return null;
    }

    /**
     * 读取请求分派器。该实现固定返回 {@code null}。
     *
     * @param path 路径
     * @return 请求分派器
     */
    @Override
    public RequestDispatcher getRequestDispatcher(String path) {
        return null;
    }

    /**
     * 读取具名分派器。该实现固定返回 {@code null}。
     *
     * @param name 名称
     * @return 具名分派器
     */
    @Override
    public RequestDispatcher getNamedDispatcher(String name) {
        return null;
    }

    public Servlet getServlet(String name) {
        throw new UnsupportedOperationException();
    }

    public Enumeration<Servlet> getServlets() {
        throw new UnsupportedOperationException();
    }

    public Enumeration<String> getServletNames() {
        throw new UnsupportedOperationException();
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code LoggerFactory.getLogger(DummyServletContext.class).info(msg)}。
     *
     * @param msg 消息
     */
    @Override
    public void log(String msg) {
        LoggerFactory.getLogger(DummyServletContext.class).info(msg);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code LoggerFactory.getLogger(DummyServletContext.class).info(msg, exception)}。
     *
     * @param exception 异常
     * @param msg 消息
     */
    public void log(Exception exception, String msg) {
        LoggerFactory.getLogger(DummyServletContext.class).info(msg, exception);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code LoggerFactory.getLogger(DummyServletContext.class).info(message, throwable)}。
     *
     * @param message 消息
     * @param throwable 异常对象
     */
    @Override
    public void log(String message, Throwable throwable) {
        LoggerFactory.getLogger(DummyServletContext.class).info(message, throwable);
    }

    @Override
    public String getRealPath(String path) {
        throw new UnsupportedOperationException();
    }

    /**
     * 读取服务端信息。该实现固定返回 {@code "Dubbo Rest Server/1.0"}。
     *
     * @return 服务端信息
     */
    @Override
    public String getServerInfo() {
        return "Dubbo Rest Server/1.0";
    }

    /**
     * 读取初始化参数。值有值时返回 {@code value}。
     *
     * @param name 名称
     * @return 初始化参数
     */
    @Override
    public String getInitParameter(String name) {
        String value = initParameters.get(name);
        if (value != null) {
            return value;
        }
        Configuration conf = ConfigurationUtils.getGlobalConfiguration(frameworkModel.defaultApplication());
        return conf.getString(RestConstants.CONFIG_PREFIX + "servlet-context." + name);
    }

    /**
     * 读取初始化参数名称集合。结果取自 {@code Collections.enumeration(initParameters.keySet())}。
     *
     * @return 初始化参数名称集合
     */
    @Override
    public Enumeration<String> getInitParameterNames() {
        return Collections.enumeration(initParameters.keySet());
    }

    /**
     * 设置初始化参数。判定条件为 {@code initParameters.putIfAbsent(name, value) == null}。
     *
     * @param name 名称
     * @param value 值
     * @return 条件是否成立
     */
    @Override
    public boolean setInitParameter(String name, String value) {
        return initParameters.putIfAbsent(name, value) == null;
    }

    /**
     * 读取属性。结果取自 {@code attributes.get(name)}。
     *
     * @param name 名称
     * @return 属性
     */
    @Override
    public Object getAttribute(String name) {
        return attributes.get(name);
    }

    /**
     * 读取属性名称集合。结果取自 {@code Collections.enumeration(attributes.keySet())}。
     *
     * @return 属性名称集合
     */
    @Override
    public Enumeration<String> getAttributeNames() {
        return Collections.enumeration(attributes.keySet());
    }

    /**
     * 设置属性。具体调用 {@code attributes.put(name, object)}。
     *
     * @param name 名称
     * @param object 对象
     */
    @Override
    public void setAttribute(String name, Object object) {
        attributes.put(name, object);
    }

    /**
     * 移除属性。具体调用 {@code attributes.remove(name)}。
     *
     * @param name 名称
     */
    @Override
    public void removeAttribute(String name) {
        attributes.remove(name);
    }

    /**
     * 该实现固定返回 {@code ""}。
     */
    @Override
    public String getServletContextName() {
        return "";
    }

    @Override
    public ServletRegistration.Dynamic addServlet(String servletName, String className) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ServletRegistration.Dynamic addServlet(String servletName, Servlet servlet) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ServletRegistration.Dynamic addServlet(String servletName, Class<? extends Servlet> servletClass) {
        throw new UnsupportedOperationException();
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public Dynamic addJspFile(String servletName, String jspFile) {
        return null;
    }

    @Override
    public <T extends Servlet> T createServlet(Class<T> clazz) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ServletRegistration getServletRegistration(String servletName) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map<String, ? extends ServletRegistration> getServletRegistrations() {
        throw new UnsupportedOperationException();
    }

    /**
     * 添加过滤器。
     *
     * @param filterName 过滤器名称
     * @param className 类名
     */
    @Override
    public FilterRegistration.Dynamic addFilter(String filterName, String className) {
        throw new UnsupportedOperationException();
    }

    /**
     * 添加过滤器。
     *
     * @param filterName 过滤器名称
     * @param filter 过滤器
     */
    @Override
    public FilterRegistration.Dynamic addFilter(String filterName, Filter filter) {
        throw new UnsupportedOperationException();
    }

    /**
     * 添加过滤器。
     *
     * @param filterName 过滤器名称
     * @param filterClass 过滤器类
     */
    @Override
    public FilterRegistration.Dynamic addFilter(String filterName, Class<? extends Filter> filterClass) {
        throw new UnsupportedOperationException();
    }

    /**
     * 创建过滤器。
     *
     * @param clazz Java类型
     */
    @Override
    public <T extends Filter> T createFilter(Class<T> clazz) {
        throw new UnsupportedOperationException();
    }

    @Override
    public FilterRegistration getFilterRegistration(String filterName) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map<String, ? extends FilterRegistration> getFilterRegistrations() {
        throw new UnsupportedOperationException();
    }

    @Override
    public SessionCookieConfig getSessionCookieConfig() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setSessionTrackingModes(Set<SessionTrackingMode> sessionTrackingModes) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<SessionTrackingMode> getDefaultSessionTrackingModes() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<SessionTrackingMode> getEffectiveSessionTrackingModes() {
        throw new UnsupportedOperationException();
    }

    /**
     * 添加监听器。
     *
     * @param className 类名
     */
    @Override
    public void addListener(String className) {
        throw new UnsupportedOperationException();
    }

    /**
     * 添加监听器。
     */
    @Override
    public <T extends EventListener> void addListener(T t) {
        throw new UnsupportedOperationException();
    }

    /**
     * 添加监听器。
     *
     * @param listenerClass 监听器类
     */
    @Override
    public void addListener(Class<? extends EventListener> listenerClass) {
        throw new UnsupportedOperationException();
    }

    /**
     * 创建监听器。
     *
     * @param clazz Java类型
     */
    @Override
    public <T extends EventListener> T createListener(Class<T> clazz) {
        throw new UnsupportedOperationException();
    }

    @Override
    public JspConfigDescriptor getJspConfigDescriptor() {
        throw new UnsupportedOperationException();
    }

    /**
     * 读取类加载器。结果取自 {@code getClass().getClassLoader()}。
     *
     * @return 类加载器
     */
    @Override
    public ClassLoader getClassLoader() {
        return getClass().getClassLoader();
    }

    @Override
    public void declareRoles(String... roleNames) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getVirtualServerName() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int getSessionTimeout() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setSessionTimeout(int i) {
        throw new UnsupportedOperationException();
    }

    /**
     * 读取请求字符编码方式。
     *
     * @return 请求字符编码方式
     */
    @Override
    public String getRequestCharacterEncoding() {
        throw new UnsupportedOperationException();
    }

    /**
     * 设置请求字符编码方式。
     *
     * @param encoding 编码方式
     */
    @Override
    public void setRequestCharacterEncoding(String encoding) {
        throw new UnsupportedOperationException();
    }

    /**
     * 读取响应字符编码方式。
     *
     * @return 响应字符编码方式
     */
    @Override
    public String getResponseCharacterEncoding() {
        throw new UnsupportedOperationException();
    }

    /**
     * 设置响应字符编码方式。
     *
     * @param encoding 编码方式
     */
    @Override
    public void setResponseCharacterEncoding(String encoding) {
        throw new UnsupportedOperationException();
    }
}
