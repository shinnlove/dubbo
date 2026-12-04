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
package org.apache.dubbo.config;

import org.apache.dubbo.common.config.Environment;
import org.apache.dubbo.common.config.InmemoryConfiguration;
import org.apache.dubbo.common.utils.ClassUtils;
import org.apache.dubbo.common.utils.MethodUtils;
import org.apache.dubbo.common.utils.ReflectUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.annotation.Method;
import org.apache.dubbo.config.support.Parameter;
import org.apache.dubbo.rpc.model.AsyncMethodInfo;
import org.apache.dubbo.rpc.model.ModuleModel;
import org.apache.dubbo.rpc.model.ScopeModelUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.apache.dubbo.config.Constants.ON_INVOKE_INSTANCE_PARAMETER_KEY;
import static org.apache.dubbo.config.Constants.ON_INVOKE_METHOD_PARAMETER_KEY;
import static org.apache.dubbo.config.Constants.ON_RETURN_INSTANCE_PARAMETER_KEY;
import static org.apache.dubbo.config.Constants.ON_RETURN_METHOD_PARAMETER_KEY;
import static org.apache.dubbo.config.Constants.ON_THROW_INSTANCE_PARAMETER_KEY;
import static org.apache.dubbo.config.Constants.ON_THROW_METHOD_PARAMETER_KEY;

/**
 * Dubbo 配置中的 {@code MethodConfig}。
 * 承接 {@link org.apache.dubbo.config.AbstractMethodConfig} 的约定。
 * 主要处理入口为 {@code processExtraRefresh}。
 *
 * The method configuration
 *
 * @export
 */
public class MethodConfig extends AbstractMethodConfig {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 884908855422675941L;

    /**
     * 名称。由 {@link #setName} 更新，{@link #getName} 读取。
     *
     * The method name
     */
    private String name;

    /**
     * 由 {@link #setStat} 更新，{@link #getStat} 读取。
     *
     * Stat
     */
    private Integer stat;

    /**
     * 重试。由 {@link #setRetry} 更新，{@link #isRetry} 读取。
     *
     * Whether to retry
     */
    private Boolean retry;

    /**
     * 由 {@link #setReliable} 更新，{@link #isReliable} 读取。
     *
     * If it's reliable
     */
    private Boolean reliable;

    /**
     * 由 {@link #setExecutes} 更新，{@link #getExecutes} 读取。
     *
     * Thread limits for method invocations
     */
    private Integer executes;

    /**
     * 由 {@link #setDeprecated} 更新，{@link #getDeprecated} 读取。
     *
     * If it's deprecated
     */
    private Boolean deprecated;

    /**
     * 由 {@link #setSticky} 更新，{@link #getSticky} 读取。
     *
     * Whether to enable sticky
     */
    private Boolean sticky;

    /**
     * 由 {@link #setReturn} 更新，{@link #isReturn} 读取。
     *
     * Whether you need to return
     */
    private Boolean isReturn;

    /**
     * 由 {@link #setOninvoke} 更新，{@link #getOninvoke} 读取。
     *
     * Callback instance when async-call is invoked
     */
    private Object oninvoke;

    /**
     * 由 {@link #setOninvokeMethod} 更新，{@link #getOninvokeMethod} 读取。
     *
     * Callback method when async-call is invoked
     */
    private String oninvokeMethod;

    /**
     * 由 {@link #setOnreturn} 更新，{@link #getOnreturn} 读取。
     *
     * Callback instance when async-call is returned
     */
    private Object onreturn;

    /**
     * 由 {@link #setOnreturnMethod} 更新，{@link #getOnreturnMethod} 读取。
     *
     * Callback method when async-call is returned
     */
    private String onreturnMethod;

    /**
     * 由 {@link #setOnthrow} 更新，{@link #getOnthrow} 读取。
     *
     * Callback instance when async-call has exception thrown
     */
    private Object onthrow;

    /**
     * 由 {@link #setOnthrowMethod} 更新，{@link #getOnthrowMethod} 读取。
     *
     * Callback method when async-call has exception thrown
     */
    private String onthrowMethod;

    /**
     * 实参数组。由 {@link #setArguments} 更新，{@link #getArguments} 读取。
     *
     * The method arguments
     */
    private List<ArgumentConfig> arguments;

    /**
     * 服务。由 {@link #setService} 更新，{@link #getService} 读取。
     *
     * TODO remove service and serviceId
     * These properties come from MethodConfig's parent Config module, they will neither be collected directly from xml or API nor be delivered to url
     */
    private String service;

    /** 服务标识。由 {@link #setServiceId} 更新，{@link #getServiceId} 读取。 */
    private String serviceId;

    /**
     * 父级前缀。由 {@link #setParentPrefix} 更新，{@link #getParentPrefix} 读取。
     *
     * The preferred prefix of parent
     */
    private String parentPrefix;

    public MethodConfig() {}

    /**
     * 将 {@code moduleModel} 传给父类构造器。
     *
     * @param moduleModel 模块作用域模型
     */
    public MethodConfig(ModuleModel moduleModel) {
        super(moduleModel);
    }

    /**
     * 使用方法 创建 {@code MethodConfig}。
     *
     * TODO remove this construct, the callback method processing logic needs to rely on Spring context
     *
     * @param method 方法
     */
    @Deprecated
    public MethodConfig(Method method) {
        appendAnnotation(Method.class, method);

        this.setReturn(method.isReturn());

        String split = ".";

        if (!"".equals(method.oninvoke()) && method.oninvoke().lastIndexOf(split) > 0) {
            int index = method.oninvoke().lastIndexOf(split);
            String ref = method.oninvoke().substring(0, index);
            String methodName = method.oninvoke().substring(index + 1);
            this.setOninvoke(ref);
            this.setOninvokeMethod(methodName);
        }
        if (!"".equals(method.onreturn()) && method.onreturn().lastIndexOf(split) > 0) {
            int index = method.onreturn().lastIndexOf(split);
            String ref = method.onreturn().substring(0, index);
            String methodName = method.onreturn().substring(index + 1);
            this.setOnreturn(ref);
            this.setOnreturnMethod(methodName);
        }
        if (!"".equals(method.onthrow()) && method.onthrow().lastIndexOf(split) > 0) {
            int index = method.onthrow().lastIndexOf(split);
            String ref = method.onthrow().substring(0, index);
            String methodName = method.onthrow().substring(index + 1);
            this.setOnthrow(ref);
            this.setOnthrowMethod(methodName);
        }

        if (method.arguments() != null && method.arguments().length != 0) {
            List<ArgumentConfig> argumentConfigs = new ArrayList<>(method.arguments().length);
            this.setArguments(argumentConfigs);
            for (int i = 0; i < method.arguments().length; i++) {
                ArgumentConfig argumentConfig = new ArgumentConfig(method.arguments()[i]);
                argumentConfigs.add(argumentConfig);
            }
        }
    }

    /**
     * 通过 {@code methodConfigs} 追加条目。
     *
     * TODO remove constructMethodConfig
     *
     * @param methods
     * @return
     */
    @Deprecated
    public static List<MethodConfig> constructMethodConfig(Method[] methods) {
        if (methods != null && methods.length != 0) {
            List<MethodConfig> methodConfigs = new ArrayList<>(methods.length);
            for (int i = 0; i < methods.length; i++) {
                MethodConfig methodConfig = new MethodConfig(methods[i]);
                methodConfigs.add(methodConfig);
            }
            return methodConfigs;
        }
        return Collections.emptyList();
    }

    /**
     * 通过 {@code prefixes} 追加条目。
     *
     * Get method prefixes
     *
     * @return
     * @see org.apache.dubbo.config.AbstractConfig#getPrefixes
     */
    @Override
    @Parameter(excluded = true, attribute = false)
    public List<String> getPrefixes() {
        // parent prefix + method name
        if (parentPrefix != null) {
            List<String> prefixes = new ArrayList<>();
            prefixes.add(parentPrefix + "." + this.getName());
            return prefixes;
        }
        return null;
    }

    /**
     * 其中读取实参数组的步骤交给 {@link #getArguments}。
     *
     * @see org.apache.dubbo.config.AbstractConfig#processExtraRefresh
     */
    @Override
    protected void processExtraRefresh(String preferredPrefix, InmemoryConfiguration subPropsConfiguration) {
        // refresh ArgumentConfigs
        if (this.getArguments() != null && this.getArguments().size() > 0) {
            for (ArgumentConfig argument : this.getArguments()) {
                refreshArgument(argument, subPropsConfiguration);
            }
        }
    }

    /**
     * 刷新实参。通过 {@code method} 委托执行调用。
     *
     * @param argument 实参
     */
    private void refreshArgument(ArgumentConfig argument, InmemoryConfiguration subPropsConfiguration) {
        if (argument.getIndex() != null && argument.getIndex() >= 0) {
            String prefix = argument.getIndex() + ".";
            Environment environment = getScopeModel().modelEnvironment();
            List<java.lang.reflect.Method> methods =
                    MethodUtils.getMethods(argument.getClass(), method -> method.getDeclaringClass() != Object.class);
            for (java.lang.reflect.Method method : methods) {
                if (MethodUtils.isSetter(method)) {
                    String propertyName = extractPropertyName(method.getName());
                    // ignore attributes: 'index' / 'type'
                    if (StringUtils.isEquals(propertyName, "index") || StringUtils.isEquals(propertyName, "type")) {
                        continue;
                    }
                    // convert camelCase/snake_case to kebab-case
                    String kebabPropertyName = prefix + StringUtils.convertToSplitName(propertyName, "-");

                    try {
                        String value = StringUtils.trim(subPropsConfiguration.getString(kebabPropertyName));
                        if (StringUtils.hasText(value)
                                && ClassUtils.isTypeMatch(method.getParameterTypes()[0], value)) {
                            value = environment.resolvePlaceholders(value);
                            method.invoke(
                                    argument,
                                    ClassUtils.convertPrimitive(
                                            ScopeModelUtil.getFrameworkModel(getScopeModel()),
                                            method.getParameterTypes()[0],
                                            value));
                        }
                    } catch (Exception e) {
                        logger.info("Failed to override the property " + method.getName() + " in "
                                + this.getClass().getSimpleName()
                                + ", please make sure every property has getter/setter method provided.");
                    }
                }
            }
        }
    }

    /**
     * 内部调用 {@link #getOninvoke}。
     */
    public AsyncMethodInfo convertMethodConfig2AsyncInfo() {
        if ((getOninvoke() == null && getOnreturn() == null && getOnthrow() == null)) {
            return null;
        }

        // check config conflict
        if (Boolean.FALSE.equals(isReturn()) && (getOnreturn() != null || getOnthrow() != null)) {
            throw new IllegalStateException(
                    "method config error : return attribute must be set true when on-return or on-throw has been set.");
        }

        AsyncMethodInfo asyncMethodInfo = new AsyncMethodInfo();

        asyncMethodInfo.setOninvokeInstance(getOninvoke());
        asyncMethodInfo.setOnreturnInstance(getOnreturn());
        asyncMethodInfo.setOnthrowInstance(getOnthrow());

        try {
            if (StringUtils.isNotEmpty(oninvokeMethod)) {
                asyncMethodInfo.setOninvokeMethod(getMethodByName(getOninvoke().getClass(), oninvokeMethod));
            }

            if (StringUtils.isNotEmpty(onreturnMethod)) {
                asyncMethodInfo.setOnreturnMethod(getMethodByName(getOnreturn().getClass(), onreturnMethod));
            }

            if (StringUtils.isNotEmpty(onthrowMethod)) {
                asyncMethodInfo.setOnthrowMethod(getMethodByName(getOnthrow().getClass(), onthrowMethod));
            }
        } catch (Exception e) {
            throw new IllegalStateException(e.getMessage(), e);
        }

        return asyncMethodInfo;
    }

    /**
     * 相关处理委托给 {@code ReflectUtils.findMethodByMethodName}。
     *
     * @param clazz Java类型
     * @param methodName 方法名
     */
    private java.lang.reflect.Method getMethodByName(Class<?> clazz, String methodName) {
        try {
            return ReflectUtils.findMethodByMethodName(clazz, methodName);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * 检查默认。内部调用 {@link #isReturn}。
     *
     * Set default field values of MethodConfig.
     *
     * @see org.apache.dubbo.config.annotation.Method
     * @see org.apache.dubbo.config.AbstractConfig#checkDefault
     */
    @Override
    protected void checkDefault() {
        super.checkDefault();

        // set default field values
        // org.apache.dubbo.config.annotation.Method.isReturn() default true;
        if (isReturn() == null) {
            setReturn(true);
        }

        // org.apache.dubbo.config.annotation.Method.sent() default true;
        if (getSent() == null) {
            setSent(true);
        }
    }

    /**
     * 读取名称。
     *
     * @return 名称
     */
    @Parameter(excluded = true)
    public String getName() {
        return name;
    }

    /**
     * 设置名称。
     *
     * @param name 名称
     */
    public void setName(String name) {
        this.name = name;
        // FIXME, add id strategy in ConfigManager
        //        if (StringUtils.isEmpty(id)) {
        //            id = name;
        //        }
    }

    /**
     * 返回字段 {@code stat}。
     */
    public Integer getStat() {
        return stat;
    }

    /**
     * 将 {@code stat} 保存到字段 {@code stat}。
     */
    @Deprecated
    public void setStat(Integer stat) {
        this.stat = stat;
    }

    /**
     * 读取重试。
     *
     * @return 布尔结果
     */
    @Deprecated
    public Boolean isRetry() {
        return retry;
    }

    /**
     * 设置重试。
     *
     * @param retry 重试
     */
    @Deprecated
    public void setRetry(Boolean retry) {
        this.retry = retry;
    }

    /**
     * 返回字段 {@code reliable}。
     *
     * @return 布尔结果
     */
    @Deprecated
    public Boolean isReliable() {
        return reliable;
    }

    /**
     * 将 {@code reliable} 保存到字段 {@code reliable}。
     */
    @Deprecated
    public void setReliable(Boolean reliable) {
        this.reliable = reliable;
    }

    /**
     * 返回字段 {@code executes}。
     */
    public Integer getExecutes() {
        return executes;
    }

    /**
     * 将 {@code executes} 保存到字段 {@code executes}。
     */
    public void setExecutes(Integer executes) {
        this.executes = executes;
    }

    /**
     * 返回字段 {@code deprecated}。
     *
     * @return 布尔结果
     */
    public Boolean getDeprecated() {
        return deprecated;
    }

    /**
     * 将 {@code deprecated} 保存到字段 {@code deprecated}。
     */
    public void setDeprecated(Boolean deprecated) {
        this.deprecated = deprecated;
    }

    /**
     * 读取实参数组。
     *
     * @return 实参数组
     */
    public List<ArgumentConfig> getArguments() {
        return arguments;
    }

    /**
     * 将 {@code (List<ArgumentConfig>) arguments} 保存到字段 {@code arguments}。
     *
     * @param arguments 实参数组
     */
    @SuppressWarnings("unchecked")
    public void setArguments(List<? extends ArgumentConfig> arguments) {
        this.arguments = (List<ArgumentConfig>) arguments;
    }

    /**
     * 返回字段 {@code sticky}。
     *
     * @return 布尔结果
     */
    public Boolean getSticky() {
        return sticky;
    }

    /**
     * 将 {@code sticky} 保存到字段 {@code sticky}。
     */
    public void setSticky(Boolean sticky) {
        this.sticky = sticky;
    }

    /**
     * 返回字段 {@code onreturn}。
     */
    @Parameter(key = ON_RETURN_INSTANCE_PARAMETER_KEY, excluded = true, attribute = true)
    public Object getOnreturn() {
        return onreturn;
    }

    /**
     * 将 {@code onreturn} 保存到字段 {@code onreturn}。
     */
    public void setOnreturn(Object onreturn) {
        this.onreturn = onreturn;
    }

    /**
     * 返回字段 {@code onreturnMethod}。
     */
    @Parameter(key = ON_RETURN_METHOD_PARAMETER_KEY, excluded = true, attribute = true)
    public String getOnreturnMethod() {
        return onreturnMethod;
    }

    /**
     * 将 {@code onreturnMethod} 保存到字段 {@code onreturnMethod}。
     */
    public void setOnreturnMethod(String onreturnMethod) {
        this.onreturnMethod = onreturnMethod;
    }

    /**
     * 返回字段 {@code onthrow}。
     */
    @Parameter(key = ON_THROW_INSTANCE_PARAMETER_KEY, excluded = true, attribute = true)
    public Object getOnthrow() {
        return onthrow;
    }

    /**
     * 将 {@code onthrow} 保存到字段 {@code onthrow}。
     */
    public void setOnthrow(Object onthrow) {
        this.onthrow = onthrow;
    }

    /**
     * 返回字段 {@code onthrowMethod}。
     */
    @Parameter(key = ON_THROW_METHOD_PARAMETER_KEY, excluded = true, attribute = true)
    public String getOnthrowMethod() {
        return onthrowMethod;
    }

    /**
     * 将 {@code onthrowMethod} 保存到字段 {@code onthrowMethod}。
     */
    public void setOnthrowMethod(String onthrowMethod) {
        this.onthrowMethod = onthrowMethod;
    }

    /**
     * 返回字段 {@code oninvoke}。
     */
    @Parameter(key = ON_INVOKE_INSTANCE_PARAMETER_KEY, excluded = true, attribute = true)
    public Object getOninvoke() {
        return oninvoke;
    }

    /**
     * 将 {@code oninvoke} 保存到字段 {@code oninvoke}。
     */
    public void setOninvoke(Object oninvoke) {
        this.oninvoke = oninvoke;
    }

    /**
     * 返回字段 {@code oninvokeMethod}。
     */
    @Parameter(key = ON_INVOKE_METHOD_PARAMETER_KEY, excluded = true, attribute = true)
    public String getOninvokeMethod() {
        return oninvokeMethod;
    }

    /**
     * 将 {@code oninvokeMethod} 保存到字段 {@code oninvokeMethod}。
     */
    public void setOninvokeMethod(String oninvokeMethod) {
        this.oninvokeMethod = oninvokeMethod;
    }

    /**
     * 返回字段 {@code isReturn}。
     *
     * @return 布尔结果
     */
    public Boolean isReturn() {
        return isReturn;
    }

    /**
     * 将 {@code isReturn} 保存到字段 {@code isReturn}。
     */
    public void setReturn(Boolean isReturn) {
        this.isReturn = isReturn;
    }

    /**
     * 读取服务。
     *
     * @return 服务
     */
    @Parameter(excluded = true, attribute = false)
    public String getService() {
        return service;
    }

    /**
     * 设置服务。
     *
     * @param service 服务
     */
    public void setService(String service) {
        this.service = service;
    }

    /**
     * 读取服务标识。
     *
     * @return 服务标识
     */
    @Parameter(excluded = true, attribute = false)
    public String getServiceId() {
        return serviceId;
    }

    /**
     * 设置服务标识。
     *
     * @param serviceId 服务标识
     */
    public void setServiceId(String serviceId) {
        this.serviceId = serviceId;
    }

    /**
     * 设置父级前缀。
     *
     * @param parentPrefix 父级前缀
     */
    public void setParentPrefix(String parentPrefix) {
        this.parentPrefix = parentPrefix;
    }

    /**
     * 读取父级前缀。
     *
     * @return 父级前缀
     */
    @Parameter(excluded = true, attribute = false)
    public String getParentPrefix() {
        return parentPrefix;
    }

    /**
     * 添加实参。通过 {@code arguments} 追加条目。
     *
     * @param argumentConfig 实参配置
     */
    public void addArgument(ArgumentConfig argumentConfig) {
        if (arguments == null) {
            arguments = new ArrayList<>();
        }
        arguments.add(argumentConfig);
    }
}
