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
package org.apache.dubbo.rpc.cluster.loadbalance;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.AdaptiveMetrics;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

/**
 * {@link org.apache.dubbo.rpc.cluster.loadbalance.AdaptiveLoadBalance} 的测试。
 * 可从 {@code testSelectByWeight} 查看测试输入和断言。
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AdaptiveLoadBalanceTest extends LoadBalanceBaseTest {

    /** 由 {@link #testSelectByAdaptive} 更新的状态。 */
    private ApplicationModel scopeModel;

    /** 保存 {@link #getAdaptiveMetricsInstance} 返回的值。 */
    private AdaptiveMetrics adaptiveMetrics;

    /**
     * 本用例执行 {@code selected.getUrl}。同时涉及 {@code ApplicationModel.defaultModel}。
     */
    @Test
    @Order(0)
    void testSelectByWeight() {
        int sumInvoker1 = 0;
        int sumInvoker2 = 0;
        int sumInvoker3 = 0;
        int loop = 10000;

        ApplicationModel scopeModel = ApplicationModel.defaultModel();

        AdaptiveLoadBalance lb = new AdaptiveLoadBalance(scopeModel);
        for (int i = 0; i < loop; i++) {
            Invoker selected = lb.select(weightInvokers, null, weightTestInvocation);

            if (selected.getUrl().getProtocol().equals("test1")) {
                sumInvoker1++;
            }

            if (selected.getUrl().getProtocol().equals("test2")) {
                sumInvoker2++;
            }

            if (selected.getUrl().getProtocol().equals("test3")) {
                sumInvoker3++;
            }
        }

        // 1 : 9 : 6
        Assertions.assertEquals(sumInvoker1 + sumInvoker2 + sumInvoker3, loop, "select failed!");
    }

    /**
     * 构造服务键。相关处理委托给 {@code invoker.getUrl}。
     *
     * @param invoker 调用器
     */
    private String buildServiceKey(Invoker invoker) {
        URL url = invoker.getUrl();
        return url.getAddress() + ":" + invocation.getProtocolServiceKey();
    }

    /**
     * 相关处理委托给 {@code scopeModel.getBeanFactory}。
     */
    private AdaptiveMetrics getAdaptiveMetricsInstance() {
        if (adaptiveMetrics == null) {
            adaptiveMetrics = scopeModel.getBeanFactory().getBean(AdaptiveMetrics.class);
        }
        return adaptiveMetrics;
    }

    /**
     * 本用例执行 {@code weightMap.get}。同时涉及 {@code ApplicationModel.defaultModel}。
     */
    @Test
    @Order(1)
    void testSelectByAdaptive() {
        int sumInvoker1 = 0;
        int sumInvoker2 = 0;
        int sumInvoker5 = 0;
        int loop = 10000;

        scopeModel = ApplicationModel.defaultModel();
        AdaptiveLoadBalance lb = new AdaptiveLoadBalance(scopeModel);

        lb.select(weightInvokersSR, null, weightTestInvocation);

        for (int i = 0; i < loop; i++) {
            Invoker selected = lb.select(weightInvokersSR, null, weightTestInvocation);

            Map<String, String> metricsMap = new HashMap<>();
            String idKey = buildServiceKey(selected);

            if (selected.getUrl().getProtocol().equals("test1")) {
                sumInvoker1++;
                metricsMap.put("rt", "10");
                metricsMap.put("load", "10");
                metricsMap.put("curTime", String.valueOf(System.currentTimeMillis() - 10));
                getAdaptiveMetricsInstance().addConsumerSuccess(idKey);
            }

            if (selected.getUrl().getProtocol().equals("test2")) {
                sumInvoker2++;
                metricsMap.put("rt", "100");
                metricsMap.put("load", "40");
                metricsMap.put("curTime", String.valueOf(System.currentTimeMillis() - 100));
                getAdaptiveMetricsInstance().addConsumerSuccess(idKey);
            }

            if (selected.getUrl().getProtocol().equals("test5")) {
                metricsMap.put("rt", "5000");
                metricsMap.put("load", "400"); // 400%
                metricsMap.put("curTime", String.valueOf(System.currentTimeMillis() - 5000));

                getAdaptiveMetricsInstance().addErrorReq(idKey);
                sumInvoker5++;
            }
            getAdaptiveMetricsInstance().setProviderMetrics(idKey, metricsMap);
        }
        Map<Invoker<LoadBalanceBaseTest>, Integer> weightMap = weightInvokersSR.stream()
                .collect(Collectors.toMap(
                        Function.identity(), e -> Integer.valueOf(e.getUrl().getParameter("weight"))));
        Integer totalWeight = weightMap.values().stream().reduce(0, Integer::sum);
        // max deviation = expectWeightValue * 2
        int expectWeightValue = loop / totalWeight;
        int maxDeviation = expectWeightValue * 2;
        double beta = 0.5;
        // this EMA is an approximate value
        double ewma1 = beta * 50 + (1 - beta) * 10;
        double ewma2 = beta * 50 + (1 - beta) * 100;
        double ewma5 = beta * 50 + (1 - beta) * 5000;

        AtomicInteger weight1 = new AtomicInteger();
        AtomicInteger weight2 = new AtomicInteger();
        AtomicInteger weight5 = new AtomicInteger();
        weightMap.forEach((k, v) -> {
            if (k.getUrl().getProtocol().equals("test1")) {
                weight1.set(v);
            } else if (k.getUrl().getProtocol().equals("test2")) {
                weight2.set(v);
            } else if (k.getUrl().getProtocol().equals("test5")) {
                weight5.set(v);
            }
        });

        Assertions.assertEquals(sumInvoker1 + sumInvoker2 + sumInvoker5, loop, "select failed!");
        Assertions.assertTrue(
                Math.abs(sumInvoker1 / (weightMap.get(weightInvoker1) * ewma1) - expectWeightValue) < maxDeviation,
                "select failed!");
        Assertions.assertTrue(
                Math.abs(sumInvoker2 / (weightMap.get(weightInvoker2) * ewma2) - expectWeightValue) < maxDeviation,
                "select failed!");
        Assertions.assertTrue(
                Math.abs(sumInvoker5 / (weightMap.get(weightInvoker5) * ewma5) - expectWeightValue) < maxDeviation,
                "select failed!");
    }
}
