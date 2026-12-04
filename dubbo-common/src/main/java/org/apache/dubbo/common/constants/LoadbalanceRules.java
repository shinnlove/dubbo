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
package org.apache.dubbo.common.constants;

/**
 * 框架常量的接口。用于标记具备这一角色的对象。
 *
 *  constant for Load-balance strategy
 */
public interface LoadbalanceRules {

    /**
     * 字符串常量，取值为 {@code "random"}。
     *
     *  This class select one provider from multiple providers randomly.
     *
     */
    String RANDOM = "random";

    /**
     * 字符串常量，取值为 {@code "roundrobin"}。
     *
     * Round-robin load balance.
     *
     */
    String ROUND_ROBIN = "roundrobin";

    /**
     * 字符串常量，取值为 {@code "leastactive"}。
     *
     *  Filter the number of invokers with the least number of active calls and count the weights and quantities of these invokers.
     *
     */
    String LEAST_ACTIVE = "leastactive";

    /**
     * 字符串常量，取值为 {@code "consistenthash"}。
     *
     *  Consistent Hash, requests with the same parameters are always sent to the same provider.
     *
     */
    String CONSISTENT_HASH = "consistenthash";

    /**
     * 字符串常量，取值为 {@code "shortestresponse"}。
     *
     *  Filter the number of invokers with the shortest response time of success calls and count the weights and quantities of these invokers.
     *
     */
    String SHORTEST_RESPONSE = "shortestresponse";

    /**
     * 字符串常量，取值为 {@code "adaptive"}。
     *
     *  adaptive load balance.
     *
     */
    String ADAPTIVE = "adaptive";

    String EMPTY = "";
}
