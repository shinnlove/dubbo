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
package org.apache.dubbo.config.spring;

import org.apache.dubbo.common.aot.NativeDetector;
import org.apache.dubbo.common.bytecode.Proxy;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.Assert;
import org.apache.dubbo.common.utils.ClassUtils;
import org.apache.dubbo.common.utils.JsonUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.ReferenceConfig;
import org.apache.dubbo.config.spring.aot.AotWithSpringDetector;
import org.apache.dubbo.config.spring.context.DubboConfigApplicationListener;
import org.apache.dubbo.config.spring.context.DubboConfigBeanInitializer;
import org.apache.dubbo.config.spring.reference.ReferenceAttributes;
import org.apache.dubbo.config.spring.reference.ReferenceBeanManager;
import org.apache.dubbo.config.spring.reference.ReferenceBeanSupport;
import org.apache.dubbo.config.spring.schema.DubboBeanDefinitionParser;
import org.apache.dubbo.config.spring.util.LazyTargetInvocationHandler;
import org.apache.dubbo.config.spring.util.LazyTargetSource;
import org.apache.dubbo.config.spring.util.LockUtils;
import org.apache.dubbo.config.support.Parameter;
import org.apache.dubbo.rpc.proxy.AbstractProxyFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.MutablePropertyValues;
import org.springframework.beans.factory.BeanClassLoaderAware;
import org.springframework.beans.factory.BeanNameAware;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CONFIG_DUBBO_BEAN_INITIALIZER;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROXY_FAILED;

/**
 * 以 Spring FactoryBean 的形式暴露消费者接口。
 * 注入时可先交付惰性代理，真正调用时由 {@link org.apache.dubbo.config.ReferenceConfig} 提供 RPC 代理。
 *
 * <p>
 * Spring FactoryBean for {@link ReferenceConfig}.
 * </p>
 *
 *
 * <p></p>
 * Step 1: Register ReferenceBean in Java-config class:
 * <pre class="code">
 * &#64;Configuration
 * public class ReferenceConfiguration {
 *     &#64;Bean
 *     &#64;DubboReference(group = "demo")
 *     public ReferenceBean&lt;HelloService&gt; helloService() {
 *         return new ReferenceBean();
 *     }
 *
 *     // As GenericService
 *     &#64;Bean
 *     &#64;DubboReference(group = "demo", interfaceClass = HelloService.class)
 *     public ReferenceBean&lt;GenericService&gt; genericHelloService() {
 *         return new ReferenceBean();
 *     }
 * }
 * </pre>
 * <p>
 * Or register ReferenceBean in xml:
 * <pre class="code">
 * &lt;dubbo:reference id="helloService" interface="org.apache.dubbo.config.spring.api.HelloService"/&gt;
 * &lt;!-- As GenericService --&gt;
 * &lt;dubbo:reference id="genericHelloService" interface="org.apache.dubbo.config.spring.api.HelloService" generic="true"/&gt;
 * </pre>
 * <p>
 * Step 2: Inject ReferenceBean by @Autowired
 * <pre class="code">
 * public class FooController {
 *     &#64;Autowired
 *     private HelloService helloService;
 *
 *     &#64;Autowired
 *     private GenericService genericHelloService;
 * }
 * </pre>
 *
 * @see org.apache.dubbo.config.annotation.DubboReference
 * @see org.apache.dubbo.config.spring.reference.ReferenceBeanBuilder
 */
public class ReferenceBean<T>
        implements FactoryBean<T>,
                ApplicationContextAware,
                BeanClassLoaderAware,
                BeanNameAware,
                InitializingBean,
                DisposableBean {
    /** 记录 ReferenceBean 的运行日志。 */
    private final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(getClass());

    /** Spring应用上下文。由 {@link #setApplicationContext} 更新的状态。 */
    private transient ApplicationContext applicationContext;

    /** Bean类加载器。由 {@link #setBeanClassLoader} 更新的状态。 */
    private ClassLoader beanClassLoader;

    // lazy proxy of reference
    /** Spring 注入给业务 Bean 的惰性代理，首次取用目标时再解析 RPC 引用。 */
    private Object lazyProxy;

    // beanName
    /** 标识。由 {@link #setId} 更新，{@link #getId} 读取。 */
    protected String id;

    // reference key
    /** 键。由 {@link #setKeyAndReferenceConfig} 更新，{@link #getKey} 读取。 */
    private String key;

    /**
     * 服务接口类型。由 {@link #setInterfaceClass} 更新，{@link #getInterfaceClass} 读取。
     *
     * The interface class of the reference service
     */
    private Class<?> interfaceClass;

    /*
     * remote service interface class name
     */
    // 'interfaceName' field for compatible with seata-1.4.0:
    // io.seata.rm.tcc.remoting.parser.DubboRemotingParser#getServiceDesc()
    /** 接口全名。由 {@link #setInterfaceName} 更新，{@link #getServiceInterface} 读取。 */
    private String interfaceName;

    // proxy style
    /** 代理对象。 */
    private String proxy;

    // from annotation attributes
    /** {@code referenceProps}的索引，映射类型为 {@code Map<String, Object>}。 */
    private Map<String, Object> referenceProps;

    // from xml bean definition
    /** 属性多个值。保存 {@link #getPropertyValues} 返回的值。 */
    private MutablePropertyValues propertyValues;

    // actual reference config
    /** 消费者引用配置。由 {@link #setKeyAndReferenceConfig} 更新，{@link #getReferenceConfig} 读取。 */
    private volatile ReferenceConfig referenceConfig;

    // ReferenceBeanManager
    /** 服务引用Bean对象管理器。 */
    private ReferenceBeanManager referenceBeanManager;

    // Registration sources of this reference, may be xml file or annotation location
    private List<Map<String, Object>> sources = new ArrayList<>();

    /**
     * 初始化 {@code ReferenceBean}。
     */
    public ReferenceBean() {
        super();
    }

    /**
     * 构造时保存{@code referenceProps}。
     */
    public ReferenceBean(Map<String, Object> referenceProps) {
        this.referenceProps = referenceProps;
    }

    /**
     * 设置Spring应用上下文。
     *
     * @param applicationContext Spring应用上下文
     */
    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * 将 {@code classLoader} 保存到字段 {@code beanClassLoader}。
     *
     * @param classLoader 类加载器
     */
    @Override
    public void setBeanClassLoader(ClassLoader classLoader) {
        this.beanClassLoader = classLoader;
    }

    /**
     * 设置Bean名称。具体调用 {@code this.setId(name)}。
     *
     * @param name 名称
     */
    @Override
    public void setBeanName(String name) {
        this.setId(name);
    }

    /**
     * 首次取对象时创建惰性代理，之后返回同一个代理。可以在这里观察 Spring 注入完成和 RPC 引用就绪之间的时间差。
     *
     * Create bean instance.
     *
     * <p></p>
     * Why we need a lazy proxy?
     * <p>
     * <p/>
     * When Spring searches beans by type, if Spring cannot determine the type of a factory bean, it may try to initialize it.
     * The ReferenceBean is also a FactoryBean.
     * <br/>
     * (This has already been resolved by decorating the BeanDefinition: {@link DubboBeanDefinitionParser#configReferenceBean})
     * <p>
     * <p/>
     * In addition, if some ReferenceBeans are dependent on beans that are initialized very early,
     * and dubbo config beans are not ready yet, there will be many unexpected problems if initializing the dubbo reference immediately.
     * <p>
     * <p/>
     * When it is initialized, only a lazy proxy object will be created,
     * and dubbo reference-related resources will not be initialized.
     * <br/>
     * In this way, the influence of Spring is eliminated, and the dubbo configuration initialization is controllable.
     *
     * @see DubboConfigBeanInitializer
     * @see ReferenceBeanManager#initReferenceBean(ReferenceBean)
     * @see DubboBeanDefinitionParser#configReferenceBean
     * @return Spring 暴露给使用方的对象
     * @see org.springframework.beans.factory.FactoryBean#getObject
     */
    @Override
    public T getObject() {
        if (lazyProxy == null) {
            createLazyProxy();
        }
        return (T) lazyProxy;
    }

    /**
     * 读取对象类型。结果取自 {@code getInterfaceClass()}。
     *
     * @return 对象类型
     */
    @Override
    public Class<?> getObjectType() {
        return getInterfaceClass();
    }

    /**
     * 判断单例条件是否成立。该实现固定返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    @Parameter(excluded = true)
    public boolean isSingleton() {
        return true;
    }

    /**
     * 在完成后处理属性集合集合。其中读取Spring容器的步骤交给 {@link #getBeanFactory}。
     */
    @Override
    public void afterPropertiesSet() throws Exception {
        ConfigurableListableBeanFactory beanFactory = getBeanFactory();

        // pre init xml reference bean or @DubboReference annotation
        Assert.notEmptyString(getId(), "The id of ReferenceBean cannot be empty");
        BeanDefinition beanDefinition = beanFactory.getBeanDefinition(getId());
        if (AotWithSpringDetector.useGeneratedArtifacts()) {
            this.interfaceClass =
                    (Class<?>) beanDefinition.getPropertyValues().get(ReferenceAttributes.INTERFACE_CLASS);
            this.interfaceName = (String) beanDefinition.getPropertyValues().get(ReferenceAttributes.INTERFACE_NAME);

        } else {
            this.interfaceClass = (Class<?>) beanDefinition.getAttribute(ReferenceAttributes.INTERFACE_CLASS);
            this.interfaceName = (String) beanDefinition.getAttribute(ReferenceAttributes.INTERFACE_NAME);
        }
        Assert.notNull(this.interfaceClass, "The interface class of ReferenceBean is not initialized");

        if (beanDefinition.hasAttribute(Constants.REFERENCE_PROPS)) {
            // @DubboReference annotation at java-config class @Bean method
            // @DubboReference annotation at reference field or setter method
            referenceProps = (Map<String, Object>) beanDefinition.getAttribute(Constants.REFERENCE_PROPS);
        } else {
            if (beanDefinition instanceof AnnotatedBeanDefinition) {
                // Return ReferenceBean in java-config class @Bean method
                if (referenceProps == null) {
                    referenceProps = new LinkedHashMap<>();
                }
                ReferenceBeanSupport.convertReferenceProps(referenceProps, interfaceClass);
                if (this.interfaceName == null) {
                    this.interfaceName = (String) referenceProps.get(ReferenceAttributes.INTERFACE);
                }
            } else {
                // xml reference bean
                propertyValues = beanDefinition.getPropertyValues();
            }
        }

        if (referenceProps != null) {
            this.proxy = (String) referenceProps.get(ReferenceAttributes.PROXY);
        }
        Assert.notNull(this.interfaceName, "The interface name of ReferenceBean is not initialized");

        this.referenceBeanManager = beanFactory.getBean(ReferenceBeanManager.BEAN_NAME, ReferenceBeanManager.class);
        referenceBeanManager.addReference(this);
    }

    /**
     * 读取Spring容器。
     * 相关处理委托给 {@code applicationContext.getAutowireCapableBeanFactory}。
     *
     * @return Spring容器
     */
    private ConfigurableListableBeanFactory getBeanFactory() {
        return (ConfigurableListableBeanFactory) applicationContext.getAutowireCapableBeanFactory();
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void destroy() {
        // do nothing
    }

    /**
     * 读取标识。
     *
     * @return 标识
     */
    public String getId() {
        return id;
    }

    /**
     * 设置标识。
     *
     * @param id 标识
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * 读取服务接口类型。
     *
     * The interface of this ReferenceBean, for injection purpose
     *
     * @return
     */
    public Class<?> getInterfaceClass() {
        // Compatible with seata-1.4.0: io.seata.rm.tcc.remoting.parser.DubboRemotingParser#getServiceDesc()
        return interfaceClass;
    }

    /**
     * 读取接口全名。
     *
     * The interface of remote service
     *
     * @return 服务接口
     */
    public String getServiceInterface() {
        return interfaceName;
    }

    /**
     * 读取分组。结果取自 {@code referenceConfig.getGroup()}。
     *
     * The group of the service
     *
     * @return 分组
     */
    public String getGroup() {
        // Compatible with seata-1.4.0: io.seata.rm.tcc.remoting.parser.DubboRemotingParser#getServiceDesc()
        return referenceConfig.getGroup();
    }

    /**
     * 读取版本。结果取自 {@code referenceConfig.getVersion()}。
     *
     * The version of the service
     *
     * @return 版本
     */
    public String getVersion() {
        // Compatible with seata-1.4.0: io.seata.rm.tcc.remoting.parser.DubboRemotingParser#getServiceDesc()
        return referenceConfig.getVersion();
    }

    /**
     * 读取键。
     *
     * @return 键
     */
    public String getKey() {
        return key;
    }

    /**
     * 返回字段 {@code referenceProps}。
     */
    public Map<String, Object> getReferenceProps() {
        return referenceProps;
    }

    /**
     * 读取属性多个值。
     *
     * @return 属性多个值
     */
    public MutablePropertyValues getPropertyValues() {
        return propertyValues;
    }

    /**
     * 读取消费者引用配置。
     *
     * @return 消费者引用配置
     */
    public ReferenceConfig getReferenceConfig() {
        return referenceConfig;
    }

    public void setKeyAndReferenceConfig(String key, ReferenceConfig referenceConfig) {
        this.key = key;
        this.referenceConfig = referenceConfig;
    }

    /**
     * 内部调用 {@link #generateFromJdk}。
     *
     * Create lazy proxy for reference.
     */
    private void createLazyProxy() {

        // set proxy interfaces
        // see also: org.apache.dubbo.rpc.proxy.AbstractProxyFactory.getProxy(org.apache.dubbo.rpc.Invoker<T>, boolean)
        List<Class<?>> interfaces = new ArrayList<>();
        interfaces.add(interfaceClass);
        Class<?>[] internalInterfaces = AbstractProxyFactory.getInternalInterfaces();
        Collections.addAll(interfaces, internalInterfaces);
        if (!StringUtils.isEquals(interfaceClass.getName(), interfaceName)) {
            // add service interface
            try {
                Class<?> serviceInterface = ClassUtils.forName(interfaceName, beanClassLoader);
                interfaces.add(serviceInterface);
            } catch (ClassNotFoundException e) {
                // generic call maybe without service interface class locally
            }
        }

        if (NativeDetector.inNativeImage()) {
            generateFromJdk(interfaces);
        }

        if (this.lazyProxy == null
                && (StringUtils.isEmpty(this.proxy) || CommonConstants.DEFAULT_PROXY.equalsIgnoreCase(this.proxy))) {
            generateFromJavassistFirst(interfaces);
        }

        if (this.lazyProxy == null) {
            generateFromJdk(interfaces);
        }
    }

    /**
     * 相关处理委托给 {@code Proxy.getProxy}。
     */
    private void generateFromJavassistFirst(List<Class<?>> interfaces) {
        try {
            this.lazyProxy = Proxy.getProxy(interfaces.toArray(new Class[0]))
                    .newInstance(new LazyTargetInvocationHandler(new DubboReferenceLazyInitTargetSource()));
        } catch (Throwable fromJavassist) {
            // try fall back to JDK proxy factory
            try {
                this.lazyProxy = java.lang.reflect.Proxy.newProxyInstance(
                        beanClassLoader,
                        interfaces.toArray(new Class[0]),
                        new LazyTargetInvocationHandler(new DubboReferenceLazyInitTargetSource()));
                logger.error(
                        PROXY_FAILED,
                        "",
                        "",
                        "Failed to generate proxy by Javassist failed. Fallback to use JDK proxy success. "
                                + "Interfaces: " + interfaces,
                        fromJavassist);
            } catch (Throwable fromJdk) {
                logger.error(
                        PROXY_FAILED,
                        "",
                        "",
                        "Failed to generate proxy by Javassist failed. Fallback to use JDK proxy is also failed. "
                                + "Interfaces: " + interfaces + " Javassist Error.",
                        fromJavassist);
                logger.error(
                        PROXY_FAILED,
                        "",
                        "",
                        "Failed to generate proxy by Javassist failed. Fallback to use JDK proxy is also failed. "
                                + "Interfaces: " + interfaces + " JDK Error.",
                        fromJdk);
                throw fromJavassist;
            }
        }
    }

    /**
     * 相关处理委托给 {@code java.lang.reflect.Proxy.newProxyInstance}。
     */
    private void generateFromJdk(List<Class<?>> interfaces) {
        try {
            this.lazyProxy = java.lang.reflect.Proxy.newProxyInstance(
                    beanClassLoader,
                    interfaces.toArray(new Class[0]),
                    new LazyTargetInvocationHandler(new DubboReferenceLazyInitTargetSource()));
        } catch (Throwable fromJdk) {
            logger.error(
                    PROXY_FAILED,
                    "",
                    "",
                    "Failed to generate proxy by Javassist failed. Fallback to use JDK proxy is also failed. "
                            + "Interfaces: " + interfaces + " JDK Error.",
                    fromJdk);
            throw fromJdk;
        }
    }

    /**
     * 发现引用尚未准备好时，在 Spring 的单例互斥对象下补齐初始化。
     * 最后从 {@link org.apache.dubbo.config.ReferenceConfig#get} 取得真正执行 RPC 的目标。
     *
     * @return 真正执行 RPC 的接口代理
     */
    private Object getCallProxy() throws Exception {
        if (referenceConfig == null) {
            synchronized (LockUtils.getSingletonMutex(applicationContext)) {
                if (referenceConfig == null) {
                    referenceBeanManager.initReferenceBean(this);
                    applicationContext
                            .getBean(
                                    DubboConfigApplicationListener.class.getName(),
                                    DubboConfigApplicationListener.class)
                            .init();
                    logger.warn(
                            CONFIG_DUBBO_BEAN_INITIALIZER,
                            "",
                            "",
                            "ReferenceBean is not ready yet, please make sure to "
                                    + "call reference interface method after dubbo is started.");
                }
            }
        }
        // get reference proxy
        // Subclasses should synchronize on the given Object if they perform any sort of extended singleton creation
        // phase.
        // In particular, subclasses should not have their own mutexes involved in singleton creation, to avoid the
        // potential for deadlocks in lazy-init situations.
        // The redundant type cast is to be compatible with earlier than spring-4.2
        // 已完成初始化的引用可直接取得，首次创建仍与 Spring 的单例创建使用同一个互斥对象。
        if (referenceConfig.configInitialized()) {
            return referenceConfig.get();
        }
        synchronized (LockUtils.getSingletonMutex(applicationContext)) {
            return referenceConfig.get();
        }
    }

    /**
     * Spring 容器中的服务配置中的 {@code DubboReferenceLazyInitTargetSource}。
     * 承接 {@link org.apache.dubbo.config.spring.util.LazyTargetSource} 的约定。
     */
    private class DubboReferenceLazyInitTargetSource implements LazyTargetSource {
        /**
         * 读取目标。结果取自 {@code getCallProxy()}。
         *
         * @see org.apache.dubbo.config.spring.util.LazyTargetSource#getTarget
         */
        @Override
        public Object getTarget() throws Exception {
            return getCallProxy();
        }
    }

    /**
     * 设置服务接口类型。
     *
     * @param interfaceClass 服务接口类型
     */
    public void setInterfaceClass(Class<?> interfaceClass) {
        this.interfaceClass = interfaceClass;
    }

    /**
     * 设置接口全名。
     *
     * @param interfaceName 接口全名
     */
    public void setInterfaceName(String interfaceName) {
        this.interfaceName = interfaceName;
    }

    /**
     * 相关处理委托给 {@code JsonUtils.toJavaObject}。
     *
     * It is only used in native scenarios to get referenceProps
     * because attribute is not passed by BeanDefinition by default.
     * @param referencePropsJson
     */
    public void setReferencePropsJson(String referencePropsJson) {
        if (StringUtils.isNotEmpty(referencePropsJson)) {
            this.referenceProps = JsonUtils.toJavaObject(referencePropsJson, Map.class);
        }
    }
}
