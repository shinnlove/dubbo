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

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 注解式服务配置使用的注解。可通过 {@code interfaceClass、interfaceName、version} 指定相应的元数据。
 *
 * Service annotation
 *
 * @see DubboService
 * @since 2.7.0
 * @deprecated Recommend {@link DubboService} as the substitute
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
@Inherited
@Deprecated
public @interface Service {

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
     * 声明注解属性 {@code path}。缺省值为 {@code ""}。
     *
     * Service path, default value is empty string
     */
    String path() default "";

    /**
     * 声明注解属性 {@code export}。缺省值为 {@code true}。
     *
     * Whether to export service, default value is true
     *
     * @return 条件是否成立
     */
    boolean export() default true;

    /**
     * 声明注解属性 {@code token}。缺省值为 {@code ""}。
     *
     * Service token, default value is false
     */
    String token() default "";

    /**
     * 声明注解属性 {@code deprecated}。缺省值为 {@code false}。
     *
     * Whether the service is deprecated, default value is false
     *
     * @return 条件是否成立
     */
    boolean deprecated() default false;

    /**
     * 声明注解属性 {@code dynamic}。缺省值为 {@code true}。
     *
     * Whether the service is dynamic, default value is true
     *
     * @return 条件是否成立
     */
    boolean dynamic() default true;

    /**
     * 声明注解属性 {@code accesslog}。缺省值为 {@code ""}。
     *
     * Access log for the service, default value is ""
     */
    String accesslog() default "";

    /**
     * 声明注解属性 {@code executes}。缺省值为 {@code -1}。
     *
     * Maximum concurrent executes for the service, default value is 0 - no limits
     */
    int executes() default -1;

    /**
     * 声明注解属性 {@code register}。缺省值为 {@code true}。
     *
     * Whether to register the service to register center, default value is true
     *
     * @return 条件是否成立
     */
    boolean register() default true;

    /**
     * 声明注解属性 {@code weight}。缺省值为 {@code -1}。
     *
     * Service weight value, default value is 0
     */
    int weight() default -1;

    /**
     * 声明注解属性 {@code document}。缺省值为 {@code ""}。
     *
     * Service doc, default value is ""
     */
    String document() default "";

    /**
     * 声明注解属性 {@code delay}。缺省值为 {@code -1}。
     *
     * Delay time for service registration, default value is 0
     */
    int delay() default -1;

    /**
     * 声明注解属性 {@code local}。缺省值为 {@code ""}。
     *
     * @see Service#stub()
     * @deprecated
     */
    String local() default "";

    /**
     * 声明注解属性 {@code stub}。缺省值为 {@code ""}。
     *
     * Service stub name, use interface name + Local if not set
     */
    String stub() default "";

    /**
     * 声明注解属性 {@code cluster}。缺省值为 {@code ""}。
     *
     * Cluster strategy, legal values include: failover, failfast, failsafe, failback, forking
     */
    String cluster() default "";

    /**
     * 声明注解属性 {@code proxy}。缺省值为 {@code ""}。
     *
     * How the proxy is generated, legal values include: jdk, javassist
     */
    String proxy() default "";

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
     * see org.apache.dubbo.common.constants.CommonConstants.DEFAULT_CALLBACK_INSTANCES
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
     *
     * @see org.apache.dubbo.common.constants.CommonConstants#DEFAULT_RETRIES
     */
    int retries() default -1;

    /**
     * 声明注解属性 {@code loadbalance}。缺省值为 {@code ""}。
     *
     * Load balance strategy, legal values include: random, roundrobin, leastactive
     *
     * @see org.apache.dubbo.common.constants.CommonConstants#DEFAULT_LOADBALANCE
     */
    String loadbalance() default "";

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
     *
     * @see Filter
     */
    String[] filter() default {};

    /**
     * 声明注解属性 {@code listener}。缺省值为 {}。
     *
     * Listeners for service exporting and unexporting
     *
     * @see ExporterListener
     */
    String[] listener() default {};

    /**
     * 声明注解属性 {@code parameters}。缺省值为 {}。
     *
     * Customized parameter key-value pair, for example: {key1, value1, key2, value2}
     */
    String[] parameters() default {};

    /**
     * 声明注解属性 {@code application}。缺省值为 {@code ""}。
     *
     * Application spring bean name
     * @deprecated Do not set it and use the global Application Config
     */
    @Deprecated
    String application() default "";

    /**
     * 声明注解属性 {@code module}。缺省值为 {@code ""}。
     *
     * Module spring bean name
     */
    String module() default "";

    /**
     * 声明注解属性 {@code provider}。缺省值为 {@code ""}。
     *
     * Provider spring bean name
     */
    String provider() default "";

    /**
     * 声明注解属性 {@code protocol}。缺省值为 {}。
     *
     * Protocol spring bean names
     */
    String[] protocol() default {};

    /**
     * 声明注解属性 {@code monitor}。缺省值为 {@code ""}。
     *
     * Monitor spring bean name
     */
    String monitor() default "";

    /**
     * 声明注解属性 {@code registry}。缺省值为 {}。
     *
     * Registry spring bean name
     */
    String[] registry() default {};

    /**
     * 声明注解属性 {@code tag}。缺省值为 {@code ""}。
     *
     * Service tag name
     */
    String tag() default "";

    /**
     * 声明注解属性 {@code methods}。缺省值为 {}。
     *
     * methods support
     *
     * @return
     */
    Method[] methods() default {};
}
