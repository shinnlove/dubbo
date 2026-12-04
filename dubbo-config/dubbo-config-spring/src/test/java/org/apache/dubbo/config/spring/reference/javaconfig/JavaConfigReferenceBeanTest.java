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
package org.apache.dubbo.config.spring.reference.javaconfig;

import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.dubbo.config.annotation.DubboService;
import org.apache.dubbo.config.annotation.Reference;
import org.apache.dubbo.config.bootstrap.DubboBootstrap;
import org.apache.dubbo.config.spring.ReferenceBean;
import org.apache.dubbo.config.spring.SysProps;
import org.apache.dubbo.config.spring.api.DemoService;
import org.apache.dubbo.config.spring.api.HelloService;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.apache.dubbo.config.spring.impl.HelloServiceImpl;
import org.apache.dubbo.config.spring.reference.ReferenceBeanBuilder;
import org.apache.dubbo.rpc.service.GenericException;
import org.apache.dubbo.rpc.service.GenericService;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

/**
 * {@code JavaConfigReferenceBean} 的测试。
 * 可从 {@code testAnnotationAtField} 查看测试输入和断言。
 */
class JavaConfigReferenceBeanTest {

    /**
     * 执行用例前调用 {@code DubboBootstrap.reset}，准备测试环境。
     */
    @BeforeEach
    public void setUp() {
        DubboBootstrap.reset();
        SysProps.clear();
        SysProps.setProperty("dubbo.metrics.enabled", "false");
        SysProps.setProperty("dubbo.metrics.protocol", "disabled");
    }

    /**
     * 用例结束后调用 {@code DubboBootstrap.reset}，完成测试清理。
     */
    @AfterEach
    public void tearDown() {
        DubboBootstrap.reset();
        SysProps.clear();
    }

    /**
     * 本用例执行 {@code context.close}。同时涉及 {@code context.getBeansOfType}。
     */
    @Test
    void testAnnotationAtField() {
        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(CommonConfig.class, AnnotationAtFieldConfiguration.class);

        try {
            Map<String, HelloService> helloServiceMap = context.getBeansOfType(HelloService.class);
            Assertions.assertEquals(2, helloServiceMap.size());
            Assertions.assertNotNull(helloServiceMap.get("helloService"));
            Assertions.assertNotNull(helloServiceMap.get("helloServiceImpl"));

            Map<String, ReferenceBean> referenceBeanMap = context.getBeansOfType(ReferenceBean.class);
            Assertions.assertEquals(1, referenceBeanMap.size());
            ReferenceBean referenceBean = referenceBeanMap.get("&helloService");
            Assertions.assertEquals("demo", referenceBean.getGroup());
            Assertions.assertEquals(HelloService.class, referenceBean.getInterfaceClass());
            Assertions.assertEquals(HelloService.class.getName(), referenceBean.getServiceInterface());
        } finally {
            context.close();
        }
    }

    /**
     * 本用例执行 {@code context.close}。同时涉及 {@code msg.contains}。
     */
    @Test
    @Disabled("support multi reference config")
    public void testAnnotationAtField2() {
        AnnotationConfigApplicationContext context = null;
        try {
            context = new AnnotationConfigApplicationContext(
                    CommonConfig.class, AnnotationAtFieldConfiguration.class, AnnotationAtFieldConfiguration2.class);
            Assertions.fail("Should not load duplicated @DubboReference fields");
        } catch (Exception e) {
            String msg = getStackTrace(e);
            Assertions.assertTrue(
                    msg.contains(
                            "Found multiple ReferenceConfigs with unique service name [demo/org.apache.dubbo.config.spring.api.HelloService]"),
                    msg);
        } finally {
            if (context != null) {
                context.close();
            }
        }
    }

    /**
     * 本用例执行 {@code context.close}。同时涉及 {@code context.getBean}。
     */
    @Test
    void testLazyProxy1() {
        AnnotationConfigApplicationContext context = null;
        try {
            context = new AnnotationConfigApplicationContext(CommonConfig.class, LazyProxyConfiguration1.class);
            HelloService helloServiceClient = context.getBean("helloServiceClient", HelloService.class);
            Assertions.assertNotNull(helloServiceClient);
            Assertions.assertInstanceOf(HelloService.class, helloServiceClient);
            Class<? extends HelloService> clientClass = helloServiceClient.getClass();
            Assertions.assertFalse(Modifier.isFinal(clientClass.getModifiers()));
            Assertions.assertEquals("Hello, dubbo", helloServiceClient.sayHello("dubbo"));
        } finally {
            if (context != null) {
                context.close();
            }
        }
    }

    /**
     * 本用例执行 {@code context.close}。同时涉及 {@code context.getBean}。
     */
    @Test
    void testLazyProxy2() {
        AnnotationConfigApplicationContext context = null;
        try {
            context = new AnnotationConfigApplicationContext(CommonConfig.class, LazyProxyConfiguration2.class);
            HelloService helloServiceClient = context.getBean("helloServiceClient", HelloService.class);
            Assertions.assertNotNull(helloServiceClient);
            Assertions.assertInstanceOf(HelloService.class, helloServiceClient);
            Class<? extends HelloService> clientClass = helloServiceClient.getClass();
            Assertions.assertFalse(Modifier.isFinal(clientClass.getModifiers()));
            Assertions.assertEquals("Hello, dubbo", helloServiceClient.sayHello("dubbo"));
        } finally {
            if (context != null) {
                context.close();
            }
        }
    }

    /**
     * 本用例执行 {@code context.close}。同时涉及 {@code context.getBean}。
     */
    @Test
    void testLazyProxy3() {
        AnnotationConfigApplicationContext context = null;
        try {
            context = new AnnotationConfigApplicationContext(CommonConfig.class, LazyProxyConfiguration3.class);
            HelloService helloServiceClient = context.getBean("helloServiceClient", HelloService.class);
            Assertions.assertNotNull(helloServiceClient);
            Assertions.assertInstanceOf(HelloService.class, helloServiceClient);
            Class<? extends HelloService> clientClass = helloServiceClient.getClass();
            Assertions.assertTrue(Modifier.isFinal(clientClass.getModifiers()));
            Assertions.assertEquals("Hello, dubbo", helloServiceClient.sayHello("dubbo"));
        } finally {
            if (context != null) {
                context.close();
            }
        }
    }

    /**
     * 相关处理委托给 {@code ex.printStackTrace}。
     */
    private String getStackTrace(Throwable ex) {
        StringWriter stringWriter = new StringWriter();
        ex.printStackTrace(new PrintWriter(stringWriter));
        return stringWriter.toString();
    }

    /**
     * 本用例执行 {@code context.close}。同时涉及 {@code context.getBeansOfType}。
     */
    @Test
    void testAnnotationBean() {
        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(CommonConfig.class, AnnotationBeanConfiguration.class);

        try {
            Map<String, HelloService> helloServiceMap = context.getBeansOfType(HelloService.class);
            Assertions.assertEquals(2, helloServiceMap.size());
            Assertions.assertNotNull(helloServiceMap.get("helloService"));
            Assertions.assertNotNull(helloServiceMap.get("helloServiceImpl"));

            Map<String, ReferenceBean> referenceBeanMap = context.getBeansOfType(ReferenceBean.class);
            Assertions.assertEquals(1, referenceBeanMap.size());
            ReferenceBean referenceBean = referenceBeanMap.get("&helloService");
            Assertions.assertEquals("demo", referenceBean.getGroup());
            Assertions.assertEquals(HelloService.class, referenceBean.getInterfaceClass());
            Assertions.assertEquals(HelloService.class.getName(), referenceBean.getServiceInterface());
        } finally {
            context.close();
        }
    }

    /**
     * 本用例执行 {@code context.close}。同时涉及 {@code context.getBeansOfType}。
     */
    @Test
    void testGenericServiceAnnotationBean() {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
                CommonConfig.class, GenericServiceAnnotationBeanConfiguration.class);

        try {
            Map<String, HelloService> helloServiceMap = context.getBeansOfType(HelloService.class);
            Assertions.assertEquals(1, helloServiceMap.size());
            Assertions.assertNotNull(helloServiceMap.get("helloServiceImpl"));

            Map<String, GenericService> genericServiceMap = context.getBeansOfType(GenericService.class);
            Assertions.assertEquals(3, genericServiceMap.size());
            Assertions.assertNotNull(genericServiceMap.get("genericHelloService"));

            Map<String, ReferenceBean> referenceBeanMap = context.getBeansOfType(ReferenceBean.class);
            Assertions.assertEquals(2, referenceBeanMap.size());

            ReferenceBean genericHelloServiceReferenceBean = referenceBeanMap.get("&genericHelloService");
            Assertions.assertEquals("demo", genericHelloServiceReferenceBean.getGroup());
            Assertions.assertEquals(GenericService.class, genericHelloServiceReferenceBean.getInterfaceClass());
            Assertions.assertEquals(
                    HelloService.class.getName(), genericHelloServiceReferenceBean.getServiceInterface());

            ReferenceBean genericServiceWithoutInterfaceBean = referenceBeanMap.get("&genericServiceWithoutInterface");
            Assertions.assertEquals("demo", genericServiceWithoutInterfaceBean.getGroup());
            Assertions.assertEquals(GenericService.class, genericServiceWithoutInterfaceBean.getInterfaceClass());
            Assertions.assertEquals(
                    "org.apache.dubbo.config.spring.api.LocalMissClass",
                    genericServiceWithoutInterfaceBean.getServiceInterface());

            GenericService genericServiceWithoutInterface =
                    context.getBean("genericServiceWithoutInterface", GenericService.class);
            Assertions.assertNotNull(genericServiceWithoutInterface);
            Object sayHelloResult = genericServiceWithoutInterface.$invoke(
                    "sayHello", new String[] {"java.lang.String"}, new Object[] {"Dubbo"});
            Assertions.assertEquals("Hello Dubbo", sayHelloResult);
        } finally {
            context.close();
        }
    }

    /**
     * 本用例执行 {@code context.close}。同时涉及 {@code context.getBeansOfType}。
     */
    @Test
    void testReferenceBean() {
        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(CommonConfig.class, ReferenceBeanConfiguration.class);

        try {
            Map<String, HelloService> helloServiceMap = context.getBeansOfType(HelloService.class);
            Assertions.assertEquals(2, helloServiceMap.size());
            Assertions.assertNotNull(helloServiceMap.get("helloService"));
            Assertions.assertNotNull(helloServiceMap.get("helloServiceImpl"));

            Map<String, ReferenceBean> referenceBeanMap = context.getBeansOfType(ReferenceBean.class);
            Assertions.assertEquals(2, referenceBeanMap.size());
            ReferenceBean referenceBean = referenceBeanMap.get("&helloService");
            Assertions.assertEquals(HelloService.class, referenceBean.getInterfaceClass());
            Assertions.assertEquals(HelloService.class.getName(), referenceBean.getServiceInterface());

            ReferenceBean demoServiceReferenceBean = referenceBeanMap.get("&demoService");
            Assertions.assertEquals(DemoService.class, demoServiceReferenceBean.getInterfaceClass());
            Assertions.assertEquals(DemoService.class.getName(), demoServiceReferenceBean.getServiceInterface());
        } finally {
            context.close();
        }
    }

    /**
     * 本用例执行 {@code context.close}。同时涉及 {@code context.getBeansOfType}。
     */
    @Test
    void testGenericServiceReferenceBean() {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
                CommonConfig.class, GenericServiceReferenceBeanConfiguration.class);

        try {
            Map<String, HelloService> helloServiceMap = context.getBeansOfType(HelloService.class);
            Assertions.assertEquals(1, helloServiceMap.size());
            Assertions.assertNotNull(helloServiceMap.get("helloServiceImpl"));

            Map<String, GenericService> genericServiceMap = context.getBeansOfType(GenericService.class);
            Assertions.assertEquals(2, genericServiceMap.size());
            Assertions.assertNotNull(genericServiceMap.get("localMissClassGenericServiceImpl"));
            Assertions.assertNotNull(genericServiceMap.get("genericHelloService"));

            Map<String, ReferenceBean> referenceBeanMap = context.getBeansOfType(ReferenceBean.class);
            Assertions.assertEquals(1, referenceBeanMap.size());

            ReferenceBean genericHelloServiceReferenceBean = referenceBeanMap.get("&genericHelloService");
            Assertions.assertEquals("demo", genericHelloServiceReferenceBean.getGroup());
            Assertions.assertEquals(GenericService.class, genericHelloServiceReferenceBean.getInterfaceClass());
            Assertions.assertEquals(
                    HelloService.class.getName(), genericHelloServiceReferenceBean.getServiceInterface());
        } finally {
            context.close();
        }
    }

    /**
     * 本用例执行 {@code context.close}。同时涉及 {@code e.toString}。
     */
    @Test
    void testRawReferenceBean() {
        AnnotationConfigApplicationContext context = null;
        try {
            context = new AnnotationConfigApplicationContext(
                    CommonConfig.class, ReferenceBeanWithoutGenericTypeConfiguration.class);
            Assertions.fail("Should not load application");

        } catch (Exception e) {
            String s = e.toString();
            Assertions.assertTrue(s.contains("The ReferenceBean is missing necessary generic type"), s);
            Assertions.assertTrue(s.contains("ReferenceBeanWithoutGenericTypeConfiguration#helloService()"), s);
        } finally {
            if (context != null) {
                context.close();
            }
        }
    }

    /**
     * 本用例执行 {@code context.close}。同时涉及 {@code e.toString}。
     */
    @Test
    void testInconsistentBean() {
        AnnotationConfigApplicationContext context = null;
        try {
            context = new AnnotationConfigApplicationContext(CommonConfig.class, InconsistentBeanConfiguration.class);
            Assertions.fail("Should not load application");
        } catch (Exception e) {
            String s = e.toString();
            Assertions.assertTrue(
                    s.contains("@DubboReference annotation is inconsistent with the generic type of the ReferenceBean"),
                    s);
            Assertions.assertTrue(s.contains("ReferenceBean<org.apache.dubbo.config.spring.api.HelloService>"), s);
            Assertions.assertTrue(s.contains("InconsistentBeanConfiguration#helloService()"), s);
        } finally {
            if (context != null) {
                context.close();
            }
        }
    }

    /**
     * 本用例执行 {@code context.close}。同时涉及 {@code e.toString}。
     */
    @Test
    void testMissingGenericTypeBean() {
        AnnotationConfigApplicationContext context = null;
        try {
            context = new AnnotationConfigApplicationContext(
                    CommonConfig.class, MissingGenericTypeAnnotationBeanConfiguration.class);
            Assertions.fail("Should not load application");
        } catch (Exception e) {
            String s = e.toString();
            Assertions.assertTrue(s.contains("The ReferenceBean is missing necessary generic type"), s);
            Assertions.assertTrue(s.contains("MissingGenericTypeAnnotationBeanConfiguration#helloService()"), s);
        } finally {
            if (context != null) {
                context.close();
            }
        }
    }

    /**
     * 本用例执行 {@code context.close}。同时涉及 {@code e.toString}。
     */
    @Test
    void testMissingInterfaceTypeBean() {
        AnnotationConfigApplicationContext context = null;
        try {
            context = new AnnotationConfigApplicationContext(
                    CommonConfig.class, MissingInterfaceTypeAnnotationBeanConfiguration.class);
            Assertions.fail("Should not load application");
        } catch (Exception e) {
            String s = e.toString();
            Assertions.assertTrue(s.contains("The interface class or name of reference was not found"), s);
        } finally {
            if (context != null) {
                context.close();
            }
        }
    }

    /**
     * 供Spring 容器中的服务配置测试使用的 {@code CommonConfig}。可从 {@code testBean} 访问这个对象。
     */
    @Configuration
    @EnableDubbo
    @PropertySource("classpath:/org/apache/dubbo/config/spring/reference/javaconfig/consumer.properties")
    public static class CommonConfig {

        /**
         * 结果取自 {@code Arrays.asList(helloService.getClass().getName())}。
         */
        @Bean
        public List<String> testBean(HelloService helloService) {
            return Arrays.asList(helloService.getClass().getName());
        }

        /**
         * 新建并返回 {@code HelloServiceImpl}。
         */
        @Bean
        @DubboService(group = "${myapp.group}")
        public HelloService helloServiceImpl() {
            return new HelloServiceImpl();
        }

        /**
         * 构造 {@code GenericService} 并返回给调用方。
         */
        @Bean
        @DubboService(group = "${myapp.group}", interfaceName = "org.apache.dubbo.config.spring.api.LocalMissClass")
        public GenericService localMissClassGenericServiceImpl() {
            return new GenericService() {
                @Override
                public Object $invoke(String method, String[] parameterTypes, Object[] args) throws GenericException {
                    if ("sayHello".equals(method)) {
                        return "Hello " + args[0];
                    }
                    return null;
                }
            };
        }
    }

    @Configuration
    public static class LazyProxyConfiguration1 {

        /** 保存 {@link #helloService} 返回的值。 */
        @DubboReference(group = "${myapp.group}")
        private HelloService helloService;

        /**
         * 返回字段 {@code helloService}。
         */
        @Bean(name = "helloServiceClient")
        public HelloService helloService() {
            return helloService;
        }
    }

    @Configuration
    public static class LazyProxyConfiguration2 {

        /** 保存 {@link #helloService} 返回的值。 */
        @DubboReference(group = "${myapp.group}", proxy = "javassist")
        private HelloService helloService;

        /**
         * 返回字段 {@code helloService}。
         */
        @Bean(name = "helloServiceClient")
        public HelloService helloService() {
            return helloService;
        }
    }

    @Configuration
    public static class LazyProxyConfiguration3 {

        /** 保存 {@link #helloService} 返回的值。 */
        @DubboReference(group = "${myapp.group}", proxy = "jdk")
        private HelloService helloService;

        /**
         * 返回字段 {@code helloService}。
         */
        @Bean(name = "helloServiceClient")
        public HelloService helloService() {
            return helloService;
        }
    }

    /**
     * 供Spring 容器中的服务配置测试使用的 {@code AnnotationAtFieldConfiguration}。
     */
    @Configuration
    public static class AnnotationAtFieldConfiguration {

        @DubboReference(group = "${myapp.group}")
        private HelloService helloService;
    }

    @Configuration
    public static class AnnotationAtFieldConfiguration2 {

        @DubboReference(group = "${myapp.group}", timeout = 2000)
        private HelloService helloService;
    }

    /**
     * 供Spring 容器中的服务配置测试使用的 {@code AnnotationBeanConfiguration}。
     * 可从 {@code helloService} 访问这个对象。
     */
    @Configuration
    public static class AnnotationBeanConfiguration {

        /**
         * 新建并返回 {@code ReferenceBean}。
         */
        @Bean
        @DubboReference(group = "${myapp.group}")
        public ReferenceBean<HelloService> helloService() {
            return new ReferenceBean();
        }
    }

    /**
     * 供Spring 容器中的服务配置测试使用的 {@code GenericServiceAnnotationBeanConfiguration}。
     * 可从 {@code genericHelloService} 访问这个对象。
     */
    @Configuration
    public static class GenericServiceAnnotationBeanConfiguration {

        /**
         * 新建并返回 {@code ReferenceBean}。
         */
        @Bean
        @Reference(group = "${myapp.group}", interfaceClass = HelloService.class)
        public ReferenceBean<GenericService> genericHelloService() {
            return new ReferenceBean();
        }

        /**
         * 新建并返回 {@code ReferenceBean}。
         */
        @Bean
        @DubboReference(
                group = "${myapp.group}",
                interfaceName = "org.apache.dubbo.config.spring.api.LocalMissClass",
                scope = "local")
        public ReferenceBean<GenericService> genericServiceWithoutInterface() {
            return new ReferenceBean();
        }
    }

    /**
     * 供Spring 容器中的服务配置测试使用的 {@code ReferenceBeanConfiguration}。
     * 可从 {@code helloService} 访问这个对象。
     */
    @Configuration
    public static class ReferenceBeanConfiguration {

        @Bean
        public ReferenceBean<HelloService> helloService() {
            return new ReferenceBeanBuilder().setGroup("${myapp.group}").build();
        }

        /**
         * 新建并返回 {@code ReferenceBean}。
         */
        @Bean
        public ReferenceBean<DemoService> demoService() {
            return new ReferenceBean();
        }
    }

    /**
     * 供Spring 容器中的服务配置测试使用的 {@code GenericServiceReferenceBeanConfiguration}。
     * 可从 {@code genericHelloService} 访问这个对象。
     */
    @Configuration
    public static class GenericServiceReferenceBeanConfiguration {

        @Bean
        public ReferenceBean<GenericService> genericHelloService() {
            return new ReferenceBeanBuilder()
                    .setGroup("${myapp.group}")
                    .setInterface(HelloService.class)
                    .build();
        }
    }

    /**
     * 供Spring 容器中的服务配置测试使用的 {@code ReferenceBeanWithoutGenericTypeConfiguration}。
     * 可从 {@code helloService} 访问这个对象。
     */
    @Configuration
    public static class ReferenceBeanWithoutGenericTypeConfiguration {

        // The ReferenceBean is missing necessary generic type
        @Bean
        public ReferenceBean helloService() {
            return new ReferenceBeanBuilder()
                    .setGroup("${myapp.group}")
                    .setInterface(HelloService.class)
                    .build();
        }
    }

    /**
     * 供Spring 容器中的服务配置测试使用的 {@code InconsistentBeanConfiguration}。
     * 可从 {@code helloService} 访问这个对象。
     */
    @Configuration
    public static class InconsistentBeanConfiguration {

        // The 'interfaceClass' or 'interfaceName' attribute value of @DubboReference annotation is inconsistent with
        // the generic type of the ReferenceBean returned by the bean method.
        /**
         * 新建并返回 {@code ReferenceBean}。
         */
        @Bean
        @DubboReference(group = "${myapp.group}", interfaceClass = DemoService.class)
        public ReferenceBean<HelloService> helloService() {
            return new ReferenceBean();
        }
    }

    /**
     * 供Spring 容器中的服务配置测试使用的 {@code MissingGenericTypeAnnotationBeanConfiguration}。
     * 可从 {@code helloService} 访问这个对象。
     */
    @Configuration
    public static class MissingGenericTypeAnnotationBeanConfiguration {

        // The ReferenceBean is missing necessary generic type
        /**
         * 新建并返回 {@code ReferenceBean}。
         */
        @Bean
        @DubboReference(group = "${myapp.group}", interfaceClass = DemoService.class)
        public ReferenceBean helloService() {
            return new ReferenceBean();
        }
    }

    /**
     * 供Spring 容器中的服务配置测试使用的 {@code MissingInterfaceTypeAnnotationBeanConfiguration}。
     * 可从 {@code helloService} 访问这个对象。
     */
    @Configuration
    public static class MissingInterfaceTypeAnnotationBeanConfiguration {

        // The ReferenceBean is missing necessary generic type
        /**
         * 新建并返回 {@code ReferenceBean}。
         */
        @Bean
        @DubboReference(group = "${myapp.group}")
        public ReferenceBean<GenericService> helloService() {
            return new ReferenceBean();
        }
    }
}
