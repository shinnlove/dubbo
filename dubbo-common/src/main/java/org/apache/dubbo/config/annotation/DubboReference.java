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
package org.apache.dubbo.config.annotation;

import org.apache.dubbo.common.constants.ClusterRules;
import org.apache.dubbo.common.constants.LoadbalanceRules;
import org.apache.dubbo.common.constants.RegistryConstants;
import org.apache.dubbo.config.AbstractReferenceConfig;
import org.apache.dubbo.config.ReferenceConfigBase;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 注解式服务配置使用的注解。可通过 {@code interfaceClass、interfaceName、version} 指定相应的元数据。
 *
 * An annotation used for referencing a Dubbo service.
 * <p>
 * <b>It is recommended to use @DubboReference on the @Bean method in the Java-config class, but not on the fields or setter methods to be injected.</b>
 * </p>
 * <p>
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
 *     &#64;Bean
 *     &#64;DubboReference(group = "demo", interfaceClass = HelloService.class)
 *     public ReferenceBean&lt;GenericService&gt; genericHelloService() {
 *         return new ReferenceBean();
 *     }
 * }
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
 * @see org.apache.dubbo.config.spring.reference.ReferenceBeanBuilder
 * @see org.apache.dubbo.config.spring.ReferenceBean
 * @since 2.7.7
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.ANNOTATION_TYPE})
public @interface DubboReference {

    /**
     * 声明注解属性 {@code interfaceClass}。缺省值为 {@code void.class}。
     *
     * Interface class, default value is void.class
     *
     * @return 对应的 Java 类型
     */
    Class<?> interfaceClass() default void.class;

    /**
     * 声明注解属性 {@code interfaceName}。缺省值为 {@code ""}。
     *
     * Interface class name, default value is empty string
     */
    String interfaceName() default "";

    /**
     * 声明注解属性 {@code version}。缺省值为 {@code ""}。
     *
     * Service version, default value is empty string
     */
    String version() default "";

    /**
     * 声明注解属性 {@code group}。缺省值为 {@code ""}。
     *
     * Service group, default value is empty string
     */
    String group() default "";

    /**
     * 声明注解属性 {@code url}。缺省值为 {@code ""}。
     *
     * Service target URL for direct invocation, if this is specified, then registry center takes no effect.
     */
    String url() default "";

    /**
     * 声明注解属性 {@code client}。缺省值为 {@code ""}。
     *
     * Client transport type, default value is "netty"
     */
    String client() default "";

    /**
     * 声明注解属性 {@code generic}。缺省值为 {@code false}。
     *
     * Whether to enable generic invocation, default value is false
     *
     * @deprecated Do not need specify generic value, judge by injection type and interface class
     * @return 条件是否成立
     */
    @Deprecated
    boolean generic() default false;

    /**
     * 声明注解属性 {@code injvm}。缺省值为 {@code true}。
     *
     * When enable, prefer to call local service in the same JVM if it's present, default value is true
     *
     * @deprecated using scope="local" or scope="remote" instead
     * @return 条件是否成立
     */
    @Deprecated
    boolean injvm() default true;

    /**
     * 声明注解属性 {@code check}。缺省值为 {@code true}。
     *
     * Check if service provider is available during boot up, default value is true
     *
     * @return 条件是否成立
     */
    boolean check() default true;

    /**
     * 声明注解属性 {@code init}。缺省值为 {@code true}。
     *
     * Whether eager initialize the reference bean when all properties are set, default value is true ( null as true)
     *
     * @see ReferenceConfigBase#shouldInit()
     * @return 条件是否成立
     */
    boolean init() default true;

    /**
     * 声明注解属性 {@code lazy}。缺省值为 {@code false}。
     *
     * Whether to make connection when the client is created, the default value is false
     *
     * @return 条件是否成立
     */
    boolean lazy() default false;

    /**
     * 声明注解属性 {@code stubevent}。缺省值为 {@code false}。
     *
     * Export an stub service for event dispatch, default value is false.
     * <p>
     * see org.apache.dubbo.rpc.Constants#STUB_EVENT_METHODS_KEY
     *
     * @return 条件是否成立
     */
    boolean stubevent() default false;

    /**
     * 声明注解属性 {@code reconnect}。缺省值为 {@code ""}。
     *
     * Whether to reconnect if connection is lost, if not specify, reconnect is enabled by default, and the interval
     * for retry connecting is 2000 ms
     * <p>
     * see org.apache.dubbo.remoting.Constants#DEFAULT_RECONNECT_PERIOD
     */
    String reconnect() default "";

    /**
     * 声明注解属性 {@code sticky}。缺省值为 {@code false}。
     *
     * Whether to stick to the same node in the cluster, the default value is false
     * <p>
     * see Constants#DEFAULT_CLUSTER_STICKY
     *
     * @return 条件是否成立
     */
    boolean sticky() default false;

    /**
     * 声明注解属性 {@code proxy}。缺省值为 {@code ""}。
     *
     * How the proxy is generated, legal values include: jdk, javassist
     */
    String proxy() default "";

    /**
     * 声明注解属性 {@code stub}。缺省值为 {@code ""}。
     *
     * Service stub name, use interface name + Stub if not set
     */
    String stub() default "";

    /**
     * 声明注解属性 {@code cluster}。缺省值为 {@code ClusterRules.EMPTY}。
     *
     * Cluster strategy, legal values include: failover, failfast, failsafe, failback, forking
     * you can use {@link org.apache.dubbo.common.constants.ClusterRules#FAIL_FAST} ……
     */
    String cluster() default ClusterRules.EMPTY;

    /**
     * 声明注解属性 {@code connections}。缺省值为 {@code -1}。
     *
     * Maximum connections service provider can accept, default value is 0 - connection is shared
     */
    int connections() default -1;

    /**
     * 声明注解属性 {@code callbacks}。缺省值为 {@code -1}。
     *
     * The callback instance limit peer connection
     * <p>
     * see org.apache.dubbo.rpc.Constants#DEFAULT_CALLBACK_INSTANCES
     */
    int callbacks() default -1;

    /**
     * 声明注解属性 {@code onconnect}。缺省值为 {@code ""}。
     *
     * Callback method name when connected, default value is empty string
     */
    String onconnect() default "";

    /**
     * 声明注解属性 {@code ondisconnect}。缺省值为 {@code ""}。
     *
     * Callback method name when disconnected, default value is empty string
     */
    String ondisconnect() default "";

    /**
     * 声明注解属性 {@code owner}。缺省值为 {@code ""}。
     *
     * Service owner, default value is empty string
     */
    String owner() default "";

    /**
     * 声明注解属性 {@code layer}。缺省值为 {@code ""}。
     *
     * Service layer, default value is empty string
     */
    String layer() default "";

    /**
     * 声明注解属性 {@code retries}。缺省值为 {@code -1}。
     *
     * Service invocation retry times
     * <p>
     * see Constants#DEFAULT_RETRIES
     */
    int retries() default -1;

    /**
     * 声明注解属性 {@code loadbalance}。缺省值为 {@code LoadbalanceRules.EMPTY}。
     *
     * Load balance strategy, legal values include: random, roundrobin, leastactive
     * you can use {@link org.apache.dubbo.common.constants.LoadbalanceRules#RANDOM} ……
     */
    String loadbalance() default LoadbalanceRules.EMPTY;

    /**
     * 声明注解属性 {@code async}。缺省值为 {@code false}。
     *
     * Whether to enable async invocation, default value is false
     *
     * @return 条件是否成立
     */
    boolean async() default false;

    /**
     * 声明注解属性 {@code actives}。缺省值为 {@code -1}。
     *
     * Maximum active requests allowed, default value is 0
     */
    int actives() default -1;

    /**
     * 声明注解属性 {@code sent}。缺省值为 {@code false}。
     *
     * Whether the async request has already been sent, the default value is false
     *
     * @return 条件是否成立
     */
    boolean sent() default false;

    /**
     * 声明注解属性 {@code mock}。缺省值为 {@code ""}。
     *
     * Service mock name, use interface name + Mock if not set
     */
    String mock() default "";

    /**
     * 声明注解属性 {@code validation}。缺省值为 {@code ""}。
     *
     * Whether to use JSR303 validation, legal values are: true, false
     */
    String validation() default "";

    /**
     * 声明注解属性 {@code timeout}。缺省值为 {@code -1}。
     *
     * Timeout value for service invocation, default value is 0
     */
    int timeout() default -1;

    /**
     * 声明注解属性 {@code cache}。缺省值为 {@code ""}。
     *
     * Specify cache implementation for service invocation, legal values include: lru, threadlocal, jcache
     */
    String cache() default "";

    /**
     * 声明注解属性 {@code filter}。缺省值为 {}。
     *
     * Filters for service invocation
     * <p>
     * see Filter
     */
    String[] filter() default {};

    /**
     * 声明注解属性 {@code listener}。缺省值为 {}。
     *
     * Listeners for service exporting and unexporting
     * <p>
     * see ExporterListener
     */
    String[] listener() default {};

    /**
     * 声明注解属性 {@code parameters}。缺省值为 {}。
     *
     * Customized parameter key-value pair, for example: {key1, value1, key2, value2} or {"key1=value1", "key2=value2"}
     */
    String[] parameters() default {};

    /**
     * 声明注解属性 {@code application}。缺省值为 {@code ""}。
     *
     * Application name
     *
     * @deprecated This attribute was deprecated, use bind application/module of spring ApplicationContext
     */
    @Deprecated
    String application() default "";

    /**
     * 声明注解属性 {@code module}。缺省值为 {@code ""}。
     *
     * Module associated name
     */
    String module() default "";

    /**
     * 声明注解属性 {@code consumer}。缺省值为 {@code ""}。
     *
     * Consumer associated name
     */
    String consumer() default "";

    /**
     * 声明注解属性 {@code monitor}。缺省值为 {@code ""}。
     *
     * Monitor associated name
     */
    String monitor() default "";

    /**
     * 声明注解属性 {@code registry}。缺省值为 {}。
     *
     * Registry associated name
     */
    String[] registry() default {};

    /**
     * 声明注解属性 {@code protocol}。缺省值为 {@code ""}。
     *
     * The communication protocol of Dubbo Service
     *
     * @return the default value is ""
     * @since 2.6.6
     */
    String protocol() default "";

    /**
     * 声明注解属性 {@code tag}。缺省值为 {@code ""}。
     *
     * Service tag name
     */
    String tag() default "";

    /**
     * 声明注解属性 {@code merger}。缺省值为 {@code ""}。
     *
     * Service merger
     */
    String merger() default "";

    /**
     * 声明注解属性 {@code methods}。缺省值为 {}。
     *
     * methods support
     */
    Method[] methods() default {};

    /**
     * 声明注解属性 {@code id}。缺省值为 {@code ""}。
     *
     * The id
     * NOTE: The id attribute is ignored when using @DubboReference on @Bean method
     *
     * @return default value is empty
     * @since 2.7.3
     */
    String id() default "";

    /**
     * 声明注解属性 {@code services}。缺省值为 {}。
     *
     * @return The service names that the Dubbo interface subscribed
     * @see RegistryConstants#SUBSCRIBED_SERVICE_NAMES_KEY
     * @since 2.7.8
     * @deprecated using {@link DubboReference#providedBy()}
     */
    @Deprecated
    String[] services() default {};

    /**
     * 声明注解属性 {@code providedBy}。缺省值为 {}。
     *
     * declares which app or service this interface belongs to
     *
     * @see RegistryConstants#PROVIDED_BY
     */
    String[] providedBy() default {};

    /**
     * 声明注解属性 {@code providerPort}。缺省值为 {@code -1}。
     *
     * The service port of the provider
     *
     * @see AbstractReferenceConfig#providerPort
     * @since 3.1.0
     */
    int providerPort() default -1;

    /**
     * 声明注解属性 {@code providerNamespace}。缺省值为 {@code ""}。
     *
     * assign the namespace that provider belong to
     * @see AbstractReferenceConfig#providerNamespace
     * @since 3.1.1
     */
    String providerNamespace() default "";

    /**
     * 声明注解属性 {@code scope}。缺省值为 {@code ""}。
     *
     * the scope for referring/exporting a service, if it's local, it means searching in current JVM only.
     *
     * @see org.apache.dubbo.rpc.Constants#SCOPE_LOCAL
     * @see org.apache.dubbo.rpc.Constants#SCOPE_REMOTE
     */
    String scope() default "";

    /**
     * 引用异步。缺省值为 {@code false}。
     *
     * Weather the reference is refer asynchronously
     *
     * @return 条件是否成立
     */
    boolean referAsync() default false;

    /**
     * 声明注解属性 {@code unloadClusterRelated}。缺省值为 {@code false}。
     *
     * unload Cluster related in mesh mode
     *
     * @see ReferenceConfigBase#unloadClusterRelated
     * @since 3.1.0
     * @return 条件是否成立
     */
    boolean unloadClusterRelated() default false;
}
