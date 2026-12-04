# Dubbo Java 中文源码导读

从仓库自带的 `demoService.sayHello("world")` 开始，跟踪 Spring 发布一个服务、消费者找到地址、一条 RPC 请求在两个进程之间往返的全过程。Word 正文共 10 页，含 9 张图。

[下载 Word 导读](Dubbo-Java-Source-Guide-ZH.docx) · [查看逐文件覆盖统计](coverage.tsv) · [Apache 上游基线 `3f7cd67fce`](https://github.com/apache/dubbo/commit/3f7cd67fce4352e3e1c612b5f5f1e8e906adf0cc)

本分支基于 `3.3`，工程版本为 `3.3.8-SNAPSHOT`。在 IDEA 导入根目录的 `pom.xml`。类和方法的 Javadoc 可用快速文档查看，接口实现处的 `@see` 和方法之间的 `{@link}` 可继续导航。

## 从一次调用开始

1. 在消费者的 `ConsumerApplication.doSayHello` 和提供者的 `DemoServiceImpl.sayHello` 各设一个断点，观察业务接口和真正的实现对象。
2. 阅读启动时，从 `ServiceAnnotationPostProcessor.scanServiceBeans` 观察实现 Bean 和发布配置，再到 `DefaultModuleDeployer.startSync` 看服务何时导出、注册。
3. 阅读一次请求时，先在 `FailoverClusterInvoker.doInvoke` 看选中的地址，再到提供端 `AbstractProxyInvoker.invoke` 看方法名、形参类型和实参。

仓库中的 Spring Boot provider 示例默认使用 `tri`，配置的 ZooKeeper 地址是 `127.0.0.1:2181`。运行原配置时看 `TripleProtocol`。跟读第 6–8 页的经典 `dubbo` 协议时，在提供者的 IDEA Run Configuration → Program arguments 加入 `--dubbo.protocol.name=dubbo`。

## 章节、方法与源码路径

每个方法名链接到本阅读分支的声明行。路径以仓库根目录为起点。

### 1　从业务接口进入 RPC

看服务名、注册中心通知和业务请求各自到达哪里。

- [ConsumerApplication.doSayHello](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-demo/dubbo-demo-spring-boot/dubbo-demo-spring-boot-consumer/src/main/java/org/apache/dubbo/springboot/demo/consumer/ConsumerApplication.java#L75) · `dubbo-demo/dubbo-demo-spring-boot/dubbo-demo-spring-boot-consumer/src/main/java/org/apache/dubbo/springboot/demo/consumer/ConsumerApplication.java`
- [DemoServiceImpl.sayHello](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-demo/dubbo-demo-spring-boot/dubbo-demo-spring-boot-provider/src/main/java/org/apache/dubbo/springboot/demo/provider/DemoServiceImpl.java#L41) · `dubbo-demo/dubbo-demo-spring-boot/dubbo-demo-spring-boot-provider/src/main/java/org/apache/dubbo/springboot/demo/provider/DemoServiceImpl.java`
- [TripleProtocol.export](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-rpc/dubbo-rpc-triple/src/main/java/org/apache/dubbo/rpc/protocol/tri/TripleProtocol.java#L135) · `dubbo-rpc/dubbo-rpc-triple/src/main/java/org/apache/dubbo/rpc/protocol/tri/TripleProtocol.java`
- [DubboProtocol.export](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-rpc/dubbo-rpc-dubbo/src/main/java/org/apache/dubbo/rpc/protocol/dubbo/DubboProtocol.java#L414) · `dubbo-rpc/dubbo-rpc-dubbo/src/main/java/org/apache/dubbo/rpc/protocol/dubbo/DubboProtocol.java`

### 2　扫描怎样关联实现对象与发布配置

对照实现 Bean、ServiceBean 和消费者注入的惰性代理。

- [DubboComponentScanRegistrar.registerBeanDefinitions](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-config/dubbo-config-spring/src/main/java/org/apache/dubbo/config/spring/context/annotation/DubboComponentScanRegistrar.java#L64) · `dubbo-config/dubbo-config-spring/src/main/java/org/apache/dubbo/config/spring/context/annotation/DubboComponentScanRegistrar.java`
- [ServiceAnnotationPostProcessor.scanServiceBeans](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-config/dubbo-config-spring/src/main/java/org/apache/dubbo/config/spring/beans/factory/annotation/ServiceAnnotationPostProcessor.java#L251) · `dubbo-config/dubbo-config-spring/src/main/java/org/apache/dubbo/config/spring/beans/factory/annotation/ServiceAnnotationPostProcessor.java`
- [ServiceAnnotationPostProcessor.buildServiceBeanDefinition](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-config/dubbo-config-spring/src/main/java/org/apache/dubbo/config/spring/beans/factory/annotation/ServiceAnnotationPostProcessor.java#L533) · `dubbo-config/dubbo-config-spring/src/main/java/org/apache/dubbo/config/spring/beans/factory/annotation/ServiceAnnotationPostProcessor.java`
- [ReferenceAnnotationBeanPostProcessor.prepareInjection](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-config/dubbo-config-spring/src/main/java/org/apache/dubbo/config/spring/beans/factory/annotation/ReferenceAnnotationBeanPostProcessor.java#L442) · `dubbo-config/dubbo-config-spring/src/main/java/org/apache/dubbo/config/spring/beans/factory/annotation/ReferenceAnnotationBeanPostProcessor.java`
- [ReferenceBean.getObject](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-config/dubbo-config-spring/src/main/java/org/apache/dubbo/config/spring/ReferenceBean.java#L253) · `dubbo-config/dubbo-config-spring/src/main/java/org/apache/dubbo/config/spring/ReferenceBean.java`
- [ReferenceBean.getCallProxy](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-config/dubbo-config-spring/src/main/java/org/apache/dubbo/config/spring/ReferenceBean.java#L559) · `dubbo-config/dubbo-config-spring/src/main/java/org/apache/dubbo/config/spring/ReferenceBean.java`

### 3　监听端口和注册服务发生在启动的哪一步

观察容器刷新后，模块如何安排导出、引用、注册和启动完成通知。

- [ServiceBean.afterPropertiesSet](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-config/dubbo-config-spring/src/main/java/org/apache/dubbo/config/spring/ServiceBean.java#L164) · `dubbo-config/dubbo-config-spring/src/main/java/org/apache/dubbo/config/spring/ServiceBean.java`
- [DubboDeployApplicationListener.onContextRefreshedEvent](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-config/dubbo-config-spring/src/main/java/org/apache/dubbo/config/spring/context/DubboDeployApplicationListener.java#L210) · `dubbo-config/dubbo-config-spring/src/main/java/org/apache/dubbo/config/spring/context/DubboDeployApplicationListener.java`
- [DefaultModuleDeployer.startSync](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-config/dubbo-config-api/src/main/java/org/apache/dubbo/config/deploy/DefaultModuleDeployer.java#L212) · `dubbo-config/dubbo-config-api/src/main/java/org/apache/dubbo/config/deploy/DefaultModuleDeployer.java`
- [ServiceConfig.doExportUrl](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-config/dubbo-config-api/src/main/java/org/apache/dubbo/config/ServiceConfig.java#L1192) · `dubbo-config/dubbo-config-api/src/main/java/org/apache/dubbo/config/ServiceConfig.java`

### 4　注册接口 URL、应用映射和实例

区分本地接口元数据、接口级服务 URL 与应用级实例，跟踪 ZooKeeper 和 Nacos 的写入入口。

- [ServiceConfig.exported](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-config/dubbo-config-api/src/main/java/org/apache/dubbo/config/ServiceConfig.java#L503) · `dubbo-config/dubbo-config-api/src/main/java/org/apache/dubbo/config/ServiceConfig.java`
- [RegistryProtocol.doLocalExport](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-registry/dubbo-registry-api/src/main/java/org/apache/dubbo/registry/integration/RegistryProtocol.java#L455) · `dubbo-registry/dubbo-registry-api/src/main/java/org/apache/dubbo/registry/integration/RegistryProtocol.java`
- [AbstractServiceDiscovery.register(URL)](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-registry/dubbo-registry-api/src/main/java/org/apache/dubbo/registry/client/AbstractServiceDiscovery.java#L464) · `dubbo-registry/dubbo-registry-api/src/main/java/org/apache/dubbo/registry/client/AbstractServiceDiscovery.java`
- [AbstractServiceDiscovery.register()](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-registry/dubbo-registry-api/src/main/java/org/apache/dubbo/registry/client/AbstractServiceDiscovery.java#L217) · `dubbo-registry/dubbo-registry-api/src/main/java/org/apache/dubbo/registry/client/AbstractServiceDiscovery.java`
- [ZookeeperServiceDiscovery.doRegister](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-registry/dubbo-registry-zookeeper/src/main/java/org/apache/dubbo/registry/zookeeper/ZookeeperServiceDiscovery.java#L125) · `dubbo-registry/dubbo-registry-zookeeper/src/main/java/org/apache/dubbo/registry/zookeeper/ZookeeperServiceDiscovery.java`
- [NacosServiceDiscovery.doRegister](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-registry/dubbo-registry-nacos/src/main/java/org/apache/dubbo/registry/nacos/NacosServiceDiscovery.java#L120) · `dubbo-registry/dubbo-registry-nacos/src/main/java/org/apache/dubbo/registry/nacos/NacosServiceDiscovery.java`
- [ZookeeperRegistry.doRegister](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-registry/dubbo-registry-zookeeper/src/main/java/org/apache/dubbo/registry/zookeeper/ZookeeperRegistry.java#L203) · `dubbo-registry/dubbo-registry-zookeeper/src/main/java/org/apache/dubbo/registry/zookeeper/ZookeeperRegistry.java`
- [InterfaceCompatibleRegistryProtocol.getMigrationInvoker](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-registry/dubbo-registry-api/src/main/java/org/apache/dubbo/registry/integration/InterfaceCompatibleRegistryProtocol.java#L120) · `dubbo-registry/dubbo-registry-api/src/main/java/org/apache/dubbo/registry/integration/InterfaceCompatibleRegistryProtocol.java`
- [ServiceInstanceMetadataUtils.registerMetadataAndInstance](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-registry/dubbo-registry-api/src/main/java/org/apache/dubbo/registry/client/metadata/ServiceInstanceMetadataUtils.java#L267) · `dubbo-registry/dubbo-registry-api/src/main/java/org/apache/dubbo/registry/client/metadata/ServiceInstanceMetadataUtils.java`

### 5　寻址时，一次推送怎样改变下一次 RPC

从服务名映射、实例 revision、目录刷新一直跟到本次调用选出的 Invoker。

- [ServiceDiscoveryRegistry.doSubscribe](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-registry/dubbo-registry-api/src/main/java/org/apache/dubbo/registry/client/ServiceDiscoveryRegistry.java#L294) · `dubbo-registry/dubbo-registry-api/src/main/java/org/apache/dubbo/registry/client/ServiceDiscoveryRegistry.java`
- [ServiceInstancesChangedListener.doOnEvent](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-registry/dubbo-registry-api/src/main/java/org/apache/dubbo/registry/client/event/listener/ServiceInstancesChangedListener.java#L177) · `dubbo-registry/dubbo-registry-api/src/main/java/org/apache/dubbo/registry/client/event/listener/ServiceInstancesChangedListener.java`
- [ServiceDiscoveryRegistryDirectory.refreshInvoker](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-registry/dubbo-registry-api/src/main/java/org/apache/dubbo/registry/client/ServiceDiscoveryRegistryDirectory.java#L458) · `dubbo-registry/dubbo-registry-api/src/main/java/org/apache/dubbo/registry/client/ServiceDiscoveryRegistryDirectory.java`
- [AbstractDirectory.list](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-cluster/src/main/java/org/apache/dubbo/rpc/cluster/directory/AbstractDirectory.java#L258) · `dubbo-cluster/src/main/java/org/apache/dubbo/rpc/cluster/directory/AbstractDirectory.java`
- [AbstractClusterInvoker.select](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-cluster/src/main/java/org/apache/dubbo/rpc/cluster/support/AbstractClusterInvoker.java#L217) · `dubbo-cluster/src/main/java/org/apache/dubbo/rpc/cluster/support/AbstractClusterInvoker.java`
- [RandomLoadBalance.doSelect](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-cluster/src/main/java/org/apache/dubbo/rpc/cluster/loadbalance/RandomLoadBalance.java#L61) · `dubbo-cluster/src/main/java/org/apache/dubbo/rpc/cluster/loadbalance/RandomLoadBalance.java`
- [FailoverClusterInvoker.doInvoke](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-cluster/src/main/java/org/apache/dubbo/rpc/cluster/support/FailoverClusterInvoker.java#L76) · `dubbo-cluster/src/main/java/org/apache/dubbo/rpc/cluster/support/FailoverClusterInvoker.java`

### 6　请求 ID 怎样关联网络应答与业务结果

用同一个 Request.id 跟踪请求发送、响应关联、超时和返回值。

- [DubboInvoker.doInvoke](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-rpc/dubbo-rpc-dubbo/src/main/java/org/apache/dubbo/rpc/protocol/dubbo/DubboInvoker.java#L117) · `dubbo-rpc/dubbo-rpc-dubbo/src/main/java/org/apache/dubbo/rpc/protocol/dubbo/DubboInvoker.java`
- [HeaderExchangeChannel.request](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-remoting/dubbo-remoting-api/src/main/java/org/apache/dubbo/remoting/exchange/support/header/HeaderExchangeChannel.java#L206) · `dubbo-remoting/dubbo-remoting-api/src/main/java/org/apache/dubbo/remoting/exchange/support/header/HeaderExchangeChannel.java`
- [HeaderExchangeHandler.handleRequest](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-remoting/dubbo-remoting-api/src/main/java/org/apache/dubbo/remoting/exchange/support/header/HeaderExchangeHandler.java#L126) · `dubbo-remoting/dubbo-remoting-api/src/main/java/org/apache/dubbo/remoting/exchange/support/header/HeaderExchangeHandler.java`
- [DubboProtocol.reply](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-rpc/dubbo-rpc-dubbo/src/main/java/org/apache/dubbo/rpc/protocol/dubbo/DubboProtocol.java#L142) · `dubbo-rpc/dubbo-rpc-dubbo/src/main/java/org/apache/dubbo/rpc/protocol/dubbo/DubboProtocol.java`
- [DefaultFuture.received](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-remoting/dubbo-remoting-api/src/main/java/org/apache/dubbo/remoting/exchange/support/DefaultFuture.java#L304) · `dubbo-remoting/dubbo-remoting-api/src/main/java/org/apache/dubbo/remoting/exchange/support/DefaultFuture.java`

### 7　Java Method 在调用的哪一端出现

比较 JDK 的 Method.invoke 和 Javassist Wrapper 的生成式分派。

- [ProxyFactory](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-rpc/dubbo-rpc-api/src/main/java/org/apache/dubbo/rpc/ProxyFactory.java#L31) · `dubbo-rpc/dubbo-rpc-api/src/main/java/org/apache/dubbo/rpc/ProxyFactory.java`
- [JdkProxyFactory.doInvoke](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-rpc/dubbo-rpc-api/src/main/java/org/apache/dubbo/rpc/proxy/jdk/JdkProxyFactory.java#L78) · `dubbo-rpc/dubbo-rpc-api/src/main/java/org/apache/dubbo/rpc/proxy/jdk/JdkProxyFactory.java`
- [JavassistProxyFactory.doInvoke](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-rpc/dubbo-rpc-api/src/main/java/org/apache/dubbo/rpc/proxy/javassist/JavassistProxyFactory.java#L126) · `dubbo-rpc/dubbo-rpc-api/src/main/java/org/apache/dubbo/rpc/proxy/javassist/JavassistProxyFactory.java`
- [Wrapper.makeWrapper](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-common/src/main/java/org/apache/dubbo/common/bytecode/Wrapper.java#L136) · `dubbo-common/src/main/java/org/apache/dubbo/common/bytecode/Wrapper.java`
- [ReflectionServiceDescriptor.initMethods](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-common/src/main/java/org/apache/dubbo/rpc/model/ReflectionServiceDescriptor.java#L103) · `dubbo-common/src/main/java/org/apache/dubbo/rpc/model/ReflectionServiceDescriptor.java`
- [AbstractProxyInvoker.invoke](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-rpc/dubbo-rpc-api/src/main/java/org/apache/dubbo/rpc/proxy/AbstractProxyInvoker.java#L132) · `dubbo-rpc/dubbo-rpc-api/src/main/java/org/apache/dubbo/rpc/proxy/AbstractProxyInvoker.java`
- [AppResponse](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-rpc/dubbo-rpc-api/src/main/java/org/apache/dubbo/rpc/AppResponse.java#L56) · `dubbo-rpc/dubbo-rpc-api/src/main/java/org/apache/dubbo/rpc/AppResponse.java`
- [InvocationUtil.invoke](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-rpc/dubbo-rpc-api/src/main/java/org/apache/dubbo/rpc/proxy/InvocationUtil.java#L49) · `dubbo-rpc/dubbo-rpc-api/src/main/java/org/apache/dubbo/rpc/proxy/InvocationUtil.java`

### 8　链路静默后，谁发心跳、谁重连

对照 Netty 4 空闲事件、Dubbo 心跳应答、关闭连接与重连任务。

- [NettyClientHandler.userEventTriggered](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-remoting/dubbo-remoting-netty4/src/main/java/org/apache/dubbo/remoting/transport/netty4/NettyClientHandler.java#L139) · `dubbo-remoting/dubbo-remoting-netty4/src/main/java/org/apache/dubbo/remoting/transport/netty4/NettyClientHandler.java`
- [NettyServerHandler.userEventTriggered](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-remoting/dubbo-remoting-netty4/src/main/java/org/apache/dubbo/remoting/transport/netty4/NettyServerHandler.java#L173) · `dubbo-remoting/dubbo-remoting-netty4/src/main/java/org/apache/dubbo/remoting/transport/netty4/NettyServerHandler.java`
- [HeartbeatHandler.received](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-remoting/dubbo-remoting-api/src/main/java/org/apache/dubbo/remoting/exchange/support/header/HeartbeatHandler.java#L106) · `dubbo-remoting/dubbo-remoting-api/src/main/java/org/apache/dubbo/remoting/exchange/support/header/HeartbeatHandler.java`
- [HeaderExchangeClient.startHeartBeatTask](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-remoting/dubbo-remoting-api/src/main/java/org/apache/dubbo/remoting/exchange/support/header/HeaderExchangeClient.java#L387) · `dubbo-remoting/dubbo-remoting-api/src/main/java/org/apache/dubbo/remoting/exchange/support/header/HeaderExchangeClient.java`
- [ReconnectTimerTask.doTask](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-remoting/dubbo-remoting-api/src/main/java/org/apache/dubbo/remoting/exchange/support/header/ReconnectTimerTask.java#L61) · `dubbo-remoting/dubbo-remoting-api/src/main/java/org/apache/dubbo/remoting/exchange/support/header/ReconnectTimerTask.java`

### 9　哪一次失败会交给 mock 降级

分别跟踪强制降级、失败降级、业务异常和 Failover 重试。

- [MockClusterInvoker.invoke](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-cluster/src/main/java/org/apache/dubbo/rpc/cluster/support/wrapper/MockClusterInvoker.java#L161) · `dubbo-cluster/src/main/java/org/apache/dubbo/rpc/cluster/support/wrapper/MockClusterInvoker.java`
- [MockClusterInvoker.doMockInvoke](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-cluster/src/main/java/org/apache/dubbo/rpc/cluster/support/wrapper/MockClusterInvoker.java#L229) · `dubbo-cluster/src/main/java/org/apache/dubbo/rpc/cluster/support/wrapper/MockClusterInvoker.java`
- [MockInvoker.invoke](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-rpc/dubbo-rpc-api/src/main/java/org/apache/dubbo/rpc/support/MockInvoker.java#L133) · `dubbo-rpc/dubbo-rpc-api/src/main/java/org/apache/dubbo/rpc/support/MockInvoker.java`
- [FailoverClusterInvoker.calculateInvokeTimes](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-cluster/src/main/java/org/apache/dubbo/rpc/cluster/support/FailoverClusterInvoker.java#L157) · `dubbo-cluster/src/main/java/org/apache/dubbo/rpc/cluster/support/FailoverClusterInvoker.java`

### 10　在 IDEA 从业务入口读到结果

用现成测试观察接口扫描、地址推送、代理、集群和传输各环节。

- [ServiceAnnotationPostProcessorTest](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-config/dubbo-config-spring/src/test/java/org/apache/dubbo/config/spring/beans/factory/annotation/ServiceAnnotationPostProcessorTest.java#L52) · `dubbo-config/dubbo-config-spring/src/test/java/org/apache/dubbo/config/spring/beans/factory/annotation/ServiceAnnotationPostProcessorTest.java`
- [ServiceInstancesChangedListenerTest](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-registry/dubbo-registry-api/src/test/java/org/apache/dubbo/registry/client/event/listener/ServiceInstancesChangedListenerTest.java#L78) · `dubbo-registry/dubbo-registry-api/src/test/java/org/apache/dubbo/registry/client/event/listener/ServiceInstancesChangedListenerTest.java`
- [MockClusterInvokerTest](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-cluster/src/test/java/org/apache/dubbo/rpc/cluster/support/wrapper/MockClusterInvokerTest.java#L54) · `dubbo-cluster/src/test/java/org/apache/dubbo/rpc/cluster/support/wrapper/MockClusterInvokerTest.java`
- [AbstractProxyTest](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-rpc/dubbo-rpc-api/src/test/java/org/apache/dubbo/rpc/proxy/AbstractProxyTest.java#L37) · `dubbo-rpc/dubbo-rpc-api/src/test/java/org/apache/dubbo/rpc/proxy/AbstractProxyTest.java`
- [DubboProtocolTest](https://github.com/shinnlove/dubbo/blob/docs/zh-source-annotations/dubbo-rpc/dubbo-rpc-dubbo/src/test/java/org/apache/dubbo/rpc/protocol/dubbo/DubboProtocolTest.java#L67) · `dubbo-rpc/dubbo-rpc-dubbo/src/test/java/org/apache/dubbo/rpc/protocol/dubbo/DubboProtocolTest.java`

## 中文注释覆盖

分母来自上游基线跟踪的 4,243 个 Java 文件。只统计含 Java 词法单元的原始行，排除空行和纯注释行。把类型声明头、字段、方法或构造器与其中文 Javadoc 正文关联，方法体计入该方法。嵌套类型和匿名实现按最内层声明判断。同一行的所有词法单元都落入有中文说明的声明，才计一行。包和导入仍计入分母。此百分比衡量有文档说明的代码范围。方法内的 `//` 另用于解释关键分支。

| 范围 | 文件数 | 中文类型文档 / 具名类型 | 中文方法文档 / 方法及构造器 | 中文字段文档 / 字段 | 覆盖的原始代码行 / 原始代码行 |
| --- | ---: | ---: | ---: | ---: | ---: |
| 全部 Java | 4,243 | 4,811 / 5,125 (93.87%) | 31,713 / 33,793 (93.84%) | 9,530 / 12,956 (73.56%) | 280,583 / 348,261 (80.57%) |
| 生产 `src/main/java` | 2,580 | 3,021 / 3,021 (100.00%) | 21,826 / 22,663 (96.31%) | 7,227 / 9,752 (74.11%) | 177,509 / 214,727 (82.67%) |
| 测试 `src/test/java` | 1,662 | 1,790 / 2,102 (85.16%) | 9,887 / 11,125 (88.87%) | 2,303 / 3,192 (72.15%) | 103,074 / 133,416 (77.26%) |

总计还含一个位于标准 Maven 源码目录以外的文件 `dubbo-test/xds/istio/IstiodRelay.java`。类型统计包含接口、枚举和注解类型等具名声明。生产代码的三个 `package-info.java` 只有包级信息。

### 按生产模块查看

| 顶层模块 | Java 文件数 | 中文方法文档 / 方法及构造器 | 覆盖的原始代码行 / 原始代码行 |
| --- | ---: | ---: | ---: |
| [dubbo-config](../../dubbo-config) | 129 | 1,388 / 1,422 (97.61%) | 13,001 / 15,401 (84.42%) |
| [dubbo-registry](../../dubbo-registry) | 113 | 1,215 / 1,259 (96.51%) | 12,386 / 14,847 (83.42%) |
| [dubbo-cluster](../../dubbo-cluster) | 197 | 1,048 / 1,062 (98.68%) | 9,766 / 11,897 (82.09%) |
| [dubbo-rpc](../../dubbo-rpc) | 375 | 2,910 / 3,020 (96.36%) | 27,147 / 33,046 (82.15%) |
| [dubbo-remoting](../../dubbo-remoting) | 326 | 2,814 / 2,928 (96.11%) | 18,542 / 22,658 (81.83%) |
| [dubbo-common](../../dubbo-common) | 465 | 5,526 / 5,710 (96.78%) | 39,700 / 45,649 (86.97%) |
| [dubbo-compatible](../../dubbo-compatible) | 93 | 907 / 937 (96.80%) | 4,313 / 5,031 (85.73%) |
| [dubbo-configcenter](../../dubbo-configcenter) | 11 | 127 / 129 (98.45%) | 1,055 / 1,307 (80.72%) |
| [dubbo-demo](../../dubbo-demo) | 23 | 72 / 87 (82.76%) | 443 / 653 (67.84%) |
| [dubbo-maven-plugin](../../dubbo-maven-plugin) | 26 | 148 / 153 (96.73%) | 1,343 / 1,645 (81.64%) |
| [dubbo-metadata](../../dubbo-metadata) | 77 | 1,121 / 1,168 (95.98%) | 7,661 / 9,124 (83.97%) |
| [dubbo-metrics](../../dubbo-metrics) | 156 | 815 / 875 (93.14%) | 6,092 / 8,500 (71.67%) |
| [dubbo-plugin](../../dubbo-plugin) | 369 | 2,333 / 2,414 (96.64%) | 20,805 / 25,812 (80.60%) |
| [dubbo-serialization](../../dubbo-serialization) | 31 | 191 / 195 (97.95%) | 1,320 / 1,637 (80.64%) |
| [dubbo-spring-boot-project](../../dubbo-spring-boot-project) | 69 | 273 / 281 (97.15%) | 2,398 / 3,460 (69.31%) |
| [dubbo-test](../../dubbo-test) | 57 | 290 / 333 (87.09%) | 3,569 / 4,694 (76.03%) |
| [dubbo-xds](../../dubbo-xds) | 63 | 648 / 690 (93.91%) | 7,968 / 9,366 (85.07%) |

逐文件的 TSV 可以用 Excel 或脚本打开。按类名筛选 `path`，用 `coveredOriginalLines / originalCodeLines` 看该文件的行覆盖，用 `methodCN / methods` 看方法覆盖。模块和全仓统计均先求和再相除。

## 验证范围

使用 JDK 解析全部 4,243 个 Java 文件，并将阅读分支与基线逐个词法单元对比。所有 Java 标识符、操作符、关键字和字面量均一致。

仓库的 Spotless 格式检查已通过。

使用 JDK 21 运行下列 16 个上游测试类。Maven 构建成功，共发现 119 个用例，114 个通过，5 个由上游的 `@Disabled` 标记跳过，失败和错误均为 0。经典协议和 Netty 测试在本地回环网络运行。注册发现测试覆盖实例事件与元数据处理。ZooKeeper、Nacos 的外部部署与集群故障演练不在这次实测范围内。

| 环节 | 上游测试类 |
| --- | --- |
| Spring 扫描和服务发现 | `ServiceAnnotationPostProcessorTest`、`ServiceInstancesChangedListenerTest` |
| 集群、负载均衡和降级 | `FailoverClusterInvokerTest`、`RandomLoadBalanceTest`、`MockClusterInvokerTest` |
| 代理与分派 | `JdkProxyFactoryTest`、`JavassistProxyFactoryTest`、`InvokerInvocationHandlerTest` |
| 协议与应答关联 | `DubboProtocolTest`、`HeaderExchangeChannelTest`、`HeaderExchangeHandlerTest`、`DefaultFutureTest` |
| 心跳和重连 | `HeartbeatHandlerTest`、`ReconnectTimerTaskTest`、`CloseTimerTaskTest`、`NettyClientHandlerTest` |
