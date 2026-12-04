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
package org.apache.dubbo.rpc.support;

import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.common.utils.ToStringUtils;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcContext;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 保存RPC 调用所需的数据。相关操作从 {@code buildAccessLogData} 进入。
 *
 * AccessLogData is a container for log event data. In internally uses map and store each field of log as value. It
 * does not generate any dynamic value e.g. time stamp, local jvm machine host address etc. It does not allow any null
 * or empty key.
 */
public final class AccessLogData {

    /** 字符串常量，取值为 {@code "yyyy-MM-dd HH:mm:ss.SSSSS"}。 */
    private static final String MESSAGE_DATE_FORMAT = "yyyy-MM-dd HH:mm:ss.SSSSS";

    private static final DateTimeFormatter MESSAGE_DATE_FORMATTER = DateTimeFormatter.ofPattern(MESSAGE_DATE_FORMAT);

    /** 字符串常量，取值为 {@code "version"}。 */
    private static final String VERSION = "version";

    /** 字符串常量，取值为 {@code "group"}。 */
    private static final String GROUP = "group";

    /** 字符串常量，取值为 {@code "service"}。 */
    private static final String SERVICE = "service";

    /** 字符串常量，取值为 {@code "method-name"}。 */
    private static final String METHOD_NAME = "method-name";

    /** 字符串常量，取值为 {@code "invocation-time"}。 */
    private static final String INVOCATION_TIME = "invocation-time";

    /** 字符串常量，取值为 {@code "out-time"}。 */
    private static final String OUT_TIME = "out-time";

    /** 字符串常量，取值为 {@code "types"}。 */
    private static final String TYPES = "types";

    /** 字符串常量，取值为 {@code "arguments"}。 */
    private static final String ARGUMENTS = "arguments";

    /** 字符串常量，取值为 {@code "remote-host"}。 */
    private static final String REMOTE_HOST = "remote-host";

    /** 字符串常量，取值为 {@code "remote-port"}。 */
    private static final String REMOTE_PORT = "remote-port";

    /** 字符串常量，取值为 {@code "localhost"}。 */
    private static final String LOCAL_HOST = "localhost";

    /** 字符串常量，取值为 {@code "local-port"}。 */
    private static final String LOCAL_PORT = "local-port";

    /**
     * 数据的索引，映射类型为 {@code Map<String, Object>}。
     *
     * This is used to store log data in key val format.
     */
    private final Map<String, Object> data;

    /**
     * 初始化 {@code AccessLogData}。其中设置本地主机名的步骤交给 {@link #setLocalHost}。
     *
     * Default constructor.
     */
    private AccessLogData() {
        RpcContext context = RpcContext.getServiceContext();
        data = new HashMap<>();
        setLocalHost(context.getLocalHost());
        setLocalPort(context.getLocalPort());
        setRemoteHost(context.getRemoteHost());
        setRemotePort(context.getRemotePort());
    }

    /**
     * 新建并返回 {@code AccessLogData}。
     *
     * Get new instance of log data.
     *
     * @return instance of AccessLogData
     */
    public static AccessLogData newLogData() {
        return new AccessLogData();
    }

    /**
     * 设置版本。具体调用 {@code set(VERSION, version)}。
     *
     * Add version information.
     *
     * @param version
     */
    public void setVersion(String version) {
        set(VERSION, version);
    }

    /**
     * 设置服务名。具体调用 {@code set(SERVICE, serviceName)}。
     *
     * Add service name.
     *
     * @param serviceName
     */
    public void setServiceName(String serviceName) {
        set(SERVICE, serviceName);
    }

    /**
     * 设置分组。具体调用 {@code set(GROUP, group)}。
     *
     * Add group name
     *
     * @param group
     */
    public void setGroup(String group) {
        set(GROUP, group);
    }

    /**
     * 设置本次调用描述时间。具体调用 {@code set(INVOCATION_TIME, invocationTime)}。
     *
     * Set the invocation date. As an argument it accept date string.
     *
     * @param invocationTime
     */
    public void setInvocationTime(Date invocationTime) {
        set(INVOCATION_TIME, invocationTime);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code set(OUT_TIME, outTime)}。
     *
     * Set the out date. As an argument it accept date string.
     *
     * @param outTime
     */
    public void setOutTime(Date outTime) {
        set(OUT_TIME, outTime);
    }

    /**
     * 设置对端主机号。具体调用 {@code set(REMOTE_HOST, remoteHost)}。
     *
     * Set caller remote host
     *
     * @param remoteHost
     */
    private void setRemoteHost(String remoteHost) {
        set(REMOTE_HOST, remoteHost);
    }

    /**
     * 设置对端端口。具体调用 {@code set(REMOTE_PORT, remotePort)}。
     *
     * Set caller remote port.
     *
     * @param remotePort
     */
    private void setRemotePort(Integer remotePort) {
        set(REMOTE_PORT, remotePort);
    }

    /**
     * 设置本地主机名。具体调用 {@code set(LOCAL_HOST, localHost)}。
     *
     * Set local host
     *
     * @param localHost
     */
    private void setLocalHost(String localHost) {
        set(LOCAL_HOST, localHost);
    }

    /**
     * 设置本地端口。具体调用 {@code set(LOCAL_PORT, localPort)}。
     *
     * Set local port of exported service
     *
     * @param localPort
     */
    private void setLocalPort(Integer localPort) {
        set(LOCAL_PORT, localPort);
    }

    /**
     * 设置方法名。具体调用 {@code set(METHOD_NAME, methodName)}。
     *
     * Set target method name.
     *
     * @param methodName
     */
    public void setMethodName(String methodName) {
        set(METHOD_NAME, methodName);
    }

    /**
     * 设置类型集合。
     * 具体调用 {@code set(TYPES, types != null ? Arrays.copyOf(types, types.length) : null)}。
     *
     * Set invocation's method's input parameter's types
     *
     * @param types
     */
    public void setTypes(Class[] types) {
        set(TYPES, types != null ? Arrays.copyOf(types, types.length) : null);
    }

    /**
     * 设置实参数组。
     * 具体调用 {@code set(ARGUMENTS, arguments != null ? Arrays.copyOf(arguments, arguments.length) : null)}。
     *
     * Sets invocation arguments
     *
     * @param arguments
     */
    public void setArguments(Object[] arguments) {
        set(ARGUMENTS, arguments != null ? Arrays.copyOf(arguments, arguments.length) : null);
    }

    /**
     * 读取服务名。结果取自 {@code get(SERVICE).toString()}。
     *
     * Return gthe service of access log entry
     *
     * @return
     */
    public String getServiceName() {
        return get(SERVICE).toString();
    }

    /**
     * 其中读取本次调用描述时间的步骤交给 {@link #getInvocationTime}。
     */
    public String getLogMessage() {
        StringBuilder sn = new StringBuilder();

        sn.append("[")
                .append(LocalDateTime.ofInstant(getInvocationTime().toInstant(), ZoneId.systemDefault())
                        .format(MESSAGE_DATE_FORMATTER))
                .append("] ")
                .append("-> ")
                .append("[")
                .append(LocalDateTime.ofInstant(getOutTime().toInstant(), ZoneId.systemDefault())
                        .format(MESSAGE_DATE_FORMATTER))
                .append("] ")
                .append(get(REMOTE_HOST))
                .append(':')
                .append(get(REMOTE_PORT))
                .append(" -> ")
                .append(get(LOCAL_HOST))
                .append(':')
                .append(get(LOCAL_PORT))
                .append(" - ");

        String group = get(GROUP) != null ? get(GROUP).toString() : "";
        if (StringUtils.isNotEmpty(group)) {
            sn.append(group).append('/');
        }

        sn.append(get(SERVICE));

        String version = get(VERSION) != null ? get(VERSION).toString() : "";
        if (StringUtils.isNotEmpty(version)) {
            sn.append(':').append(version);
        }

        sn.append(' ');
        sn.append(get(METHOD_NAME));

        sn.append('(');
        Class<?>[] types = get(TYPES) != null ? (Class<?>[]) get(TYPES) : new Class[0];
        boolean first = true;
        for (Class<?> type : types) {
            if (first) {
                first = false;
            } else {
                sn.append(',');
            }
            sn.append(type.getName());
        }
        sn.append(") ");

        Object[] args = get(ARGUMENTS) != null ? (Object[]) get(ARGUMENTS) : null;
        if (args != null && args.length > 0) {
            sn.append(ToStringUtils.printToString(args));
        }

        return sn.toString();
    }

    /**
     * 读取本次调用描述时间。
     *
     * @return 本次调用描述时间
     */
    private Date getInvocationTime() {
        return (Date) get(INVOCATION_TIME);
    }

    /**
     * 返回路径中使用 {@code (Date) get(OUT_TIME)} 作为结果。
     */
    private Date getOutTime() {
        return (Date) get(OUT_TIME);
    }

    /**
     * 结果取自 {@code data.get(key)}。
     *
     * Return value of key
     *
     * @param key
     * @return
     */
    private Object get(String key) {
        return data.get(key);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code data.put(key, value)}。
     *
     * Add log key along with his value.
     *
     * @param key   Any not null or non empty string
     * @param value Any object including null.
     */
    private void set(String key, Object value) {
        data.put(key, value);
    }

    /**
     * 其中设置服务名的步骤交给 {@link #setServiceName}。
     *
     * @param invoker 调用器
     */
    public void buildAccessLogData(Invoker<?> invoker, Invocation inv) {
        setServiceName(invoker.getInterface().getName());
        setMethodName(RpcUtils.getMethodName(inv));
        setVersion(invoker.getUrl().getVersion());
        setGroup(invoker.getUrl().getGroup());
        setInvocationTime(new Date());
        setTypes(inv.getParameterTypes());
        setArguments(inv.getArguments());
    }
}
