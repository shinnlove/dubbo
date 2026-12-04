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
package org.apache.dubbo.config.spring.beans.factory.annotation;

import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.config.ReferenceConfig;
import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.dubbo.config.annotation.Method;
import org.apache.dubbo.config.annotation.Reference;
import org.apache.dubbo.config.bootstrap.DubboBootstrap;
import org.apache.dubbo.config.spring.ReferenceBean;
import org.apache.dubbo.config.spring.api.DemoService;
import org.apache.dubbo.config.spring.api.HelloService;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.apache.dubbo.config.spring.reference.ReferenceBeanManager;
import org.apache.dubbo.config.spring.util.DubboBeanUtils;
import org.apache.dubbo.rpc.RpcContext;

import java.net.InetSocketAddress;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.InjectionMetadata;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.stereotype.Component;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.springframework.test.annotation.DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD;

/**
 * {@link org.apache.dubbo.config.spring.beans.factory.annotation.ReferenceAnnotationBeanPostProcessor} 的测试。
 * 可从 {@code testAop} 查看测试输入和断言。
 *
 * {@link ReferenceAnnotationBeanPostProcessor} Test
 *
 * @since 2.5.7
 */
@EnableDubbo(scanBasePackages = "org.apache.dubbo.config.spring.context.annotation.provider")
@ExtendWith(SpringExtension.class)
@ContextConfiguration(
        classes = {
            ServiceAnnotationTestConfiguration.class,
            ReferenceAnnotationBeanPostProcessorTest.class,
            ReferenceAnnotationBeanPostProcessorTest.MyConfiguration.class,
            ReferenceAnnotationBeanPostProcessorTest.TestAspect.class
        })
@DirtiesContext(classMode = AFTER_EACH_TEST_METHOD)
@TestPropertySource(
        properties = {
            "consumer.version = ${demo.service.version}",
            "consumer.url = " + ReferenceAnnotationBeanPostProcessorTest.DEMO_URL,
            "dubbo.metrics.enabled = false",
            "dubbo.metrics.protocol = disabled"
        })
@EnableAspectJAutoProxy(proxyTargetClass = true, exposeProxy = true)
class ReferenceAnnotationBeanPostProcessorTest {

    private static final String PROVIDER_URL =
            "dubbo://127.0.0.1:${" + ServiceAnnotationTestConfiguration.TEST_PORT_PROPERTY + "}";
    private static final String HELLO_URL = PROVIDER_URL + "?version=2";
    static final String DEMO_URL = PROVIDER_URL + "?version=2.5.7";

    /**
     * 通过 {@code properties} 追加条目。
     *
     * @param properties 属性集合
     */
    @DynamicPropertySource
    static void protocolPort(DynamicPropertyRegistry properties) {
        int port = NetUtils.getAvailablePort();
        properties.add(ServiceAnnotationTestConfiguration.TEST_PORT_PROPERTY, () -> port);
    }

    /**
     * 执行用例前调用 {@code DubboBootstrap.reset}，准备测试环境。
     */
    @BeforeAll
    public static void setUp() {
        DubboBootstrap.reset();
    }

    /**
     * 用例结束后调用 {@code DubboBootstrap.reset}，完成测试清理。
     */
    @AfterEach
    public void tearDown() {
        DubboBootstrap.reset();
    }

    private static final String AOP_SUFFIX = "(based on AOP)";

    @Aspect
    @Component
    public static class TestAspect {

        /**
         * 相关处理委托给 {@code pjp.proceed}。
         */
        @Around("execution(* org.apache.dubbo.config.spring.context.annotation.provider.DemoServiceImpl.*(..))")
        public Object aroundDemoService(ProceedingJoinPoint pjp) throws Throwable {
            return pjp.proceed() + AOP_SUFFIX + " from "
                    + RpcContext.getContext().getLocalAddress();
        }

        /**
         * 相关处理委托给 {@code pjp.proceed}。
         */
        @Around("execution(* org.apache.dubbo.config.spring.context.annotation.provider.*HelloService*.*(..))")
        public Object aroundHelloService(ProceedingJoinPoint pjp) throws Throwable {
            return pjp.proceed() + AOP_SUFFIX + " from "
                    + RpcContext.getContext().getLocalAddress();
        }
    }

    /** 从测试用 Spring 容器注入的 {@code ConfigurableApplicationContext}。 */
    @Autowired
    private ConfigurableApplicationContext context;

    /** 从测试用 Spring 容器注入的 {@code HelloService}。 */
    @Autowired
    private HelloService defaultHelloService;

    /** 从测试用 Spring 容器注入的 {@code HelloService}。 */
    @Autowired
    private HelloService helloServiceImpl;

    /** 从测试用 Spring 容器注入的 {@code DemoService}。 */
    @Autowired
    private DemoService demoServiceImpl;

    // #5 ReferenceBean (Field Injection #3)
    @Reference(id = "helloService", methods = @Method(name = "sayHello", timeout = 100))
    private HelloService helloService;

    // #6 ReferenceBean (Field Injection #4)
    @DubboReference(version = "2", url = HELLO_URL, tag = "demo_tag")
    private HelloService helloService2;

    // #7 ReferenceBean (Field Injection #5)
    // The HelloService is the same as above service(#6 ReferenceBean (Field Injection #4)), helloService3 will be
    // registered as an alias of helloService2
    @DubboReference(version = "2", url = HELLO_URL, tag = "demo_tag")
    private HelloService helloService3;

    // #8 ReferenceBean (Method Injection #3)
    /**
     * 将 {@code helloService2} 保存到字段 {@code renamedHelloService2}。
     */
    @DubboReference(version = "3", url = HELLO_URL, tag = "demo_tag")
    public void setHelloService2(HelloService helloService2) {
        // The helloService2 beanName is the same as above(#6 ReferenceBean (Field Injection #4)), and this will rename
        // to helloService2#2
        renamedHelloService2 = helloService2;
    }

    // #9 ReferenceBean (Method Injection #4)
    /**
     * 将 {@code helloService3} 保存到字段 {@code renamedHelloService3}。
     */
    @DubboReference(version = "4", url = HELLO_URL)
    public void setHelloService3(DemoService helloService3) {
        // The helloService3 beanName is the same as above(#7 ReferenceBean (Field Injection #5) is an alias),
        // The current beanName(helloService3) is not registered in the beanDefinitionMap, but it is already an alias.
        // so this will rename to helloService3#2
        this.renamedHelloService3 = helloService3;
    }

    /** 由 {@link #setHelloService2} 更新的状态。 */
    private HelloService renamedHelloService2;

    /** 由 {@link #setHelloService3} 更新的状态。 */
    private DemoService renamedHelloService3;

    /**
     * 核对 {@code myDemoService.sayName("Mercy")} 的结果，预期为 {@code demoServiceResult + callSuffix}。
     */
    @Test
    void testAop() throws Exception {

        Assertions.assertTrue(context.containsBean("helloService"));

        TestBean testBean = context.getBean(TestBean.class);

        Map<String, DemoService> demoServicesMap = context.getBeansOfType(DemoService.class);

        Assertions.assertNotNull(testBean.getDemoServiceFromAncestor());
        Assertions.assertNotNull(testBean.getDemoServiceFromParent());
        Assertions.assertNotNull(testBean.getDemoService());
        Assertions.assertNotNull(testBean.myDemoService);
        Assertions.assertEquals(3, demoServicesMap.size());

        Assertions.assertNotNull(context.getBean("demoServiceImpl"));
        Assertions.assertNotNull(context.getBean("myDemoService"));
        Assertions.assertNotNull(context.getBean("demoService"));
        Assertions.assertNotNull(context.getBean("demoServiceFromParent"));

        int port = context.getEnvironment()
                .getRequiredProperty(ServiceAnnotationTestConfiguration.TEST_PORT_PROPERTY, Integer.class);
        String callSuffix = AOP_SUFFIX + " from " + InetSocketAddress.createUnresolved(NetUtils.getLocalHost(), port);
        String localCallSuffix = AOP_SUFFIX + " from " + InetSocketAddress.createUnresolved("127.0.0.1", 0);
        String directInvokeSuffix = AOP_SUFFIX + " from null";

        String defaultHelloServiceResult = "Greeting, Mercy";
        Assertions.assertEquals(defaultHelloServiceResult + directInvokeSuffix, defaultHelloService.sayHello("Mercy"));
        Assertions.assertEquals(defaultHelloServiceResult + localCallSuffix, helloService.sayHello("Mercy"));

        String helloServiceImplResult = "Hello, Mercy";
        Assertions.assertEquals(helloServiceImplResult + directInvokeSuffix, helloServiceImpl.sayHello("Mercy"));
        Assertions.assertEquals(helloServiceImplResult + callSuffix, helloService2.sayHello("Mercy"));

        String demoServiceResult = "Hello,Mercy";
        Assertions.assertEquals(demoServiceResult + directInvokeSuffix, demoServiceImpl.sayName("Mercy"));
        Assertions.assertEquals(
                demoServiceResult + callSuffix,
                testBean.getDemoServiceFromAncestor().sayName("Mercy"));
        Assertions.assertEquals(demoServiceResult + callSuffix, testBean.myDemoService.sayName("Mercy"));
        Assertions.assertEquals(
                demoServiceResult + callSuffix, testBean.getDemoService().sayName("Mercy"));
        Assertions.assertEquals(
                demoServiceResult + callSuffix,
                testBean.getDemoServiceFromParent().sayName("Mercy"));

        DemoService myDemoService = context.getBean("myDemoService", DemoService.class);
        Assertions.assertEquals(demoServiceResult + callSuffix, myDemoService.sayName("Mercy"));
    }

    /**
     * 核对 {@code referenceBeanMap.size()} 的结果，预期为 {@code 5}。
     */
    @Test
    void testGetInjectedFieldReferenceBeanMap() {

        ReferenceAnnotationBeanPostProcessor beanPostProcessor = getReferenceAnnotationBeanPostProcessor();

        Map<InjectionMetadata.InjectedElement, ReferenceBean<?>> referenceBeanMap =
                beanPostProcessor.getInjectedFieldReferenceBeanMap();

        Assertions.assertEquals(5, referenceBeanMap.size());

        Map<String, Integer> checkingFieldNames = new HashMap<>();
        checkingFieldNames.put(
                "private org.apache.dubbo.config.spring.api.HelloService org.apache.dubbo.config.spring.beans.factory.annotation.ReferenceAnnotationBeanPostProcessorTest$MyConfiguration.helloService",
                0);
        checkingFieldNames.put(
                "private org.apache.dubbo.config.spring.api.HelloService org.apache.dubbo.config.spring.beans.factory.annotation.ReferenceAnnotationBeanPostProcessorTest.helloService",
                0);
        checkingFieldNames.put(
                "private org.apache.dubbo.config.spring.api.HelloService org.apache.dubbo.config.spring.beans.factory.annotation.ReferenceAnnotationBeanPostProcessorTest.helloService2",
                0);
        checkingFieldNames.put(
                "private org.apache.dubbo.config.spring.api.HelloService org.apache.dubbo.config.spring.beans.factory.annotation.ReferenceAnnotationBeanPostProcessorTest.helloService3",
                0);
        checkingFieldNames.put(
                "private org.apache.dubbo.config.spring.api.DemoService org.apache.dubbo.config.spring.beans.factory.annotation.ReferenceAnnotationBeanPostProcessorTest$ParentBean.demoServiceFromParent",
                0);

        for (Map.Entry<InjectionMetadata.InjectedElement, ReferenceBean<?>> entry : referenceBeanMap.entrySet()) {
            InjectionMetadata.InjectedElement injectedElement = entry.getKey();
            String member = injectedElement.getMember().toString();
            Integer count = checkingFieldNames.get(member);
            Assertions.assertNotNull(count);
            checkingFieldNames.put(member, count + 1);
        }

        for (Map.Entry<String, Integer> entry : checkingFieldNames.entrySet()) {
            Assertions.assertEquals(1, entry.getValue().intValue(), "check field element failed: " + entry.getKey());
        }
    }

    /**
     * 结果取自 {@code DubboBeanUtils.getReferenceAnnotationBeanPostProcessor(context)}。
     */
    private ReferenceAnnotationBeanPostProcessor getReferenceAnnotationBeanPostProcessor() {
        return DubboBeanUtils.getReferenceAnnotationBeanPostProcessor(context);
    }

    /**
     * 核对 {@code referenceBeanMap.size()} 的结果，预期为 {@code 4}。
     */
    @Test
    void testGetInjectedMethodReferenceBeanMap() {

        ReferenceAnnotationBeanPostProcessor beanPostProcessor = getReferenceAnnotationBeanPostProcessor();

        Map<InjectionMetadata.InjectedElement, ReferenceBean<?>> referenceBeanMap =
                beanPostProcessor.getInjectedMethodReferenceBeanMap();

        Assertions.assertEquals(4, referenceBeanMap.size());

        Map<String, Integer> checkingMethodNames = new HashMap<>();
        checkingMethodNames.put("setDemoServiceFromAncestor", 0);
        checkingMethodNames.put("setDemoService", 0);
        checkingMethodNames.put("setHelloService2", 0);
        checkingMethodNames.put("setHelloService3", 0);

        for (Map.Entry<InjectionMetadata.InjectedElement, ReferenceBean<?>> entry : referenceBeanMap.entrySet()) {

            InjectionMetadata.InjectedElement injectedElement = entry.getKey();
            java.lang.reflect.Method method = (java.lang.reflect.Method) injectedElement.getMember();
            Integer count = checkingMethodNames.get(method.getName());
            Assertions.assertNotNull(count);
            Assertions.assertEquals(0, count.intValue());
            checkingMethodNames.put(method.getName(), count + 1);
        }

        for (Map.Entry<String, Integer> entry : checkingMethodNames.entrySet()) {
            Assertions.assertEquals(1, entry.getValue().intValue(), "check method element failed: " + entry.getKey());
        }
    }

    /**
     * 验证 {@code referenceBeanManager.getById("helloService2#2")} 有值。
     */
    @Test
    void testReferenceBeansMethodAnnotation() {

        ReferenceBeanManager referenceBeanManager =
                context.getBean(ReferenceBeanManager.BEAN_NAME, ReferenceBeanManager.class);

        Collection<ReferenceBean> referenceBeans = referenceBeanManager.getReferences();

        Assertions.assertEquals(5, referenceBeans.size());

        for (ReferenceBean referenceBean : referenceBeans) {
            ReferenceConfig referenceConfig = referenceBean.getReferenceConfig();
            Assertions.assertNotNull(referenceConfig);
            Assertions.assertNotNull(referenceConfig.get());
        }

        ReferenceBean helloServiceReferenceBean = referenceBeanManager.getById("helloService");
        Assertions.assertEquals("helloService", helloServiceReferenceBean.getId());
        ReferenceConfig referenceConfig = helloServiceReferenceBean.getReferenceConfig();
        Assertions.assertEquals(1, referenceConfig.getMethods().size());

        ReferenceBean demoServiceFromParentReferenceBean = referenceBeanManager.getById("demoServiceFromParent");
        ReferenceBean demoServiceReferenceBean = referenceBeanManager.getById("demoService");
        Assertions.assertEquals(demoServiceFromParentReferenceBean.getKey(), demoServiceReferenceBean.getKey());
        Assertions.assertEquals(
                demoServiceFromParentReferenceBean.getReferenceConfig(), demoServiceReferenceBean.getReferenceConfig());
        Assertions.assertSame(demoServiceFromParentReferenceBean, demoServiceReferenceBean);

        ReferenceBean helloService2Bean = referenceBeanManager.getById("helloService2");
        Assertions.assertNotNull(helloService2Bean);
        Assertions.assertNotNull(helloService2Bean.getReferenceConfig());
        Assertions.assertEquals(
                "demo_tag", helloService2Bean.getReferenceConfig().getTag());

        Assertions.assertNotNull(referenceBeanManager.getById("myDemoService"));
        Assertions.assertNotNull(referenceBeanManager.getById("helloService2#2"));
    }

    /**
     * 供Spring 容器中的服务配置测试使用的 {@code AncestorBean}。
     * 可从 {@code getDemoServiceFromAncestor} 访问这个对象。
     */
    private static class AncestorBean {

        /** 由 {@link #setDemoServiceFromAncestor} 更新，{@link #getDemoServiceFromAncestor} 读取。 */
        private DemoService demoServiceFromAncestor;

        /** 从测试用 Spring 容器注入的 {@code ApplicationContext}。 */
        @Autowired
        private ApplicationContext applicationContext;

        /**
         * 返回字段 {@code demoServiceFromAncestor}。
         */
        public DemoService getDemoServiceFromAncestor() {
            return demoServiceFromAncestor;
        }

        // #4 ReferenceBean (Method Injection #2)
        /**
         * 将 {@code demoServiceFromAncestor} 保存到字段 {@code demoServiceFromAncestor}。
         */
        @Reference(id = "myDemoService", version = "2.5.7", url = DEMO_URL)
        public void setDemoServiceFromAncestor(DemoService demoServiceFromAncestor) {
            this.demoServiceFromAncestor = demoServiceFromAncestor;
        }

        /**
         * 读取Spring应用上下文。
         *
         * @return Spring应用上下文
         */
        public ApplicationContext getApplicationContext() {
            return applicationContext;
        }
    }

    /**
     * 测试使用的 {@code ParentBean}，以 {@link org.apache.dubbo.config.spring.beans.factory.annotation.ReferenceAnnotationBeanPostProcessorTest.AncestorBean} 作为协作契约。
     */
    private static class ParentBean extends AncestorBean {

        // #2 ReferenceBean (Field Injection #2)
        /** 保存 {@link #getDemoServiceFromParent} 返回的值。 */
        @Reference(version = "${consumer.version}", url = "${consumer.url}")
        private DemoService demoServiceFromParent;

        /**
         * 返回字段 {@code demoServiceFromParent}。
         */
        public DemoService getDemoServiceFromParent() {
            return demoServiceFromParent;
        }
    }

    /**
     * 测试使用的 {@code TestBean}，以 {@link org.apache.dubbo.config.spring.beans.factory.annotation.ReferenceAnnotationBeanPostProcessorTest.ParentBean} 作为协作契约。
     */
    static class TestBean extends ParentBean {

        /** 由 {@link #setDemoService} 更新，{@link #getDemoService} 读取。 */
        private DemoService demoService;

        /** 从测试用 Spring 容器注入的 {@code DemoService}。 */
        @Autowired
        private DemoService myDemoService;

        /** 从测试用 Spring 容器注入的 {@code ApplicationContext}。 */
        @Autowired
        private ApplicationContext applicationContext;

        /**
         * 返回字段 {@code demoService}。
         */
        public DemoService getDemoService() {
            return demoService;
        }

        // #3 ReferenceBean (Method Injection #1)
        /**
         * 将 {@code demoService} 保存到字段 {@code demoService}。
         */
        @Reference(version = "2.5.7", url = DEMO_URL)
        public void setDemoService(DemoService demoService) {
            this.demoService = demoService;
        }
    }

    /**
     * 供Spring 容器中的服务配置测试使用的 {@code MyConfiguration}。可从 {@code testBean} 访问这个对象。
     */
    @Configuration
    static class MyConfiguration {

        // #1 ReferenceBean (Field Injection #1)
        @Reference(methods = @Method(name = "sayHello", timeout = 100))
        private HelloService helloService;

        /**
         * 新建并返回 {@code TestBean}。
         */
        @Bean
        public TestBean testBean() {
            return new TestBean();
        }
    }
}
