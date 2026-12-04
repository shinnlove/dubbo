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
package com.alibaba.dubbo.common.utils;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.alibaba.dubbo.common.DelegateURL;
import com.alibaba.dubbo.common.URL;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.common.utils.UrlUtils}。
 *
 * 2019-04-17
 */
@Deprecated
public class UrlUtils {

    /**
     * 新建并返回 {@code DelegateURL}。解析URL。
     *
     * @param address 地址
     * @return 本次操作得到的 URL
     */
    public static URL parseURL(String address, Map<String, String> defaults) {
        return new DelegateURL(org.apache.dubbo.common.utils.UrlUtils.parseURL(address, defaults));
    }

    /**
     * 相关处理委托给 {@code org.apache.dubbo.common.utils.UrlUtils.parseURLs}。
     *
     * @param address 地址
     */
    public static List<URL> parseURLs(String address, Map<String, String> defaults) {
        return org.apache.dubbo.common.utils.UrlUtils.parseURLs(address, defaults).stream()
                .map(e -> new DelegateURL(e))
                .collect(Collectors.toList());
    }

    /**
     * 转换注册。
     * 结果取自 {@code org.apache.dubbo.common.utils.UrlUtils.convertRegister(register)}。
     *
     * @param register 注册
     */
    public static Map<String, Map<String, String>> convertRegister(Map<String, Map<String, String>> register) {
        return org.apache.dubbo.common.utils.UrlUtils.convertRegister(register);
    }

    /**
     * 转换订阅。
     * 结果取自 {@code org.apache.dubbo.common.utils.UrlUtils.convertSubscribe(subscribe)}。
     *
     * @param subscribe 订阅
     */
    public static Map<String, String> convertSubscribe(Map<String, String> subscribe) {
        return org.apache.dubbo.common.utils.UrlUtils.convertSubscribe(subscribe);
    }

    /**
     * 结果取自 {@code org.apache.dubbo.common.utils.UrlUtils.revertRegister(register)}。
     *
     * @param register 注册
     */
    public static Map<String, Map<String, String>> revertRegister(Map<String, Map<String, String>> register) {
        return org.apache.dubbo.common.utils.UrlUtils.revertRegister(register);
    }

    /**
     * 结果取自 {@code org.apache.dubbo.common.utils.UrlUtils.revertSubscribe(subscribe)}。
     *
     * @param subscribe 订阅
     */
    public static Map<String, String> revertSubscribe(Map<String, String> subscribe) {
        return org.apache.dubbo.common.utils.UrlUtils.revertSubscribe(subscribe);
    }

    /**
     * 结果取自 {@code org.apache.dubbo.common.utils.UrlUtils.revertNotify(notify)}。
     */
    public static Map<String, Map<String, String>> revertNotify(Map<String, Map<String, String>> notify) {
        return org.apache.dubbo.common.utils.UrlUtils.revertNotify(notify);
    }

    // compatible for dubbo-2.0.0
    /**
     * 相关处理委托给 {@code subscribed.stream}。
     *
     * @param subscribed 已订阅
     */
    public static List<String> revertForbid(List<String> forbid, Set<URL> subscribed) {
        Set<org.apache.dubbo.common.URL> urls =
                subscribed.stream().map(e -> e.getOriginalURL()).collect(Collectors.toSet());
        return org.apache.dubbo.common.utils.UrlUtils.revertForbid(forbid, urls);
    }

    /**
     * 新建并返回 {@code DelegateURL}。读取空值URL。
     *
     * @param service 服务
     * @return 空值URL
     */
    public static URL getEmptyUrl(String service, String category) {
        return new DelegateURL(org.apache.dubbo.common.utils.UrlUtils.getEmptyUrl(service, category));
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code org.apache.dubbo.common.utils.UrlUtils.isMatchCategory(category, categories)}。
     *
     * @return 条件是否成立
     */
    public static boolean isMatchCategory(String category, String categories) {
        return org.apache.dubbo.common.utils.UrlUtils.isMatchCategory(category, categories);
    }

    /**
     * 判断匹配条件是否成立。相关处理委托给 {@code org.apache.dubbo.common.utils.UrlUtils.isMatch}。
     *
     * @param consumerUrl 消费者URL
     * @param providerUrl 提供者URL
     * @return 条件是否成立
     */
    public static boolean isMatch(URL consumerUrl, URL providerUrl) {
        return org.apache.dubbo.common.utils.UrlUtils.isMatch(
                consumerUrl.getOriginalURL(), providerUrl.getOriginalURL());
    }

    /**
     * 相关处理委托给 {@code org.apache.dubbo.common.utils.UrlUtils.isMatchGlobPattern}。
     *
     * @param pattern 模式
     * @param value 值
     * @param param 参数
     * @return 条件是否成立
     */
    public static boolean isMatchGlobPattern(String pattern, String value, URL param) {
        return org.apache.dubbo.common.utils.UrlUtils.isMatchGlobPattern(pattern, value, param.getOriginalURL());
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code org.apache.dubbo.common.utils.UrlUtils.isMatchGlobPattern(pattern, value)}。
     *
     * @param pattern 模式
     * @param value 值
     * @return 条件是否成立
     */
    public static boolean isMatchGlobPattern(String pattern, String value) {
        return org.apache.dubbo.common.utils.UrlUtils.isMatchGlobPattern(pattern, value);
    }

    /**
     * 判断服务键匹配条件是否成立。
     * 相关处理委托给 {@code org.apache.dubbo.common.utils.UrlUtils.isServiceKeyMatch}。
     *
     * @param pattern 模式
     * @param value 值
     * @return 条件是否成立
     */
    public static boolean isServiceKeyMatch(URL pattern, URL value) {
        return org.apache.dubbo.common.utils.UrlUtils.isServiceKeyMatch(
                pattern.getOriginalURL(), value.getOriginalURL());
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code org.apache.dubbo.common.utils.UrlUtils.isConfigurator(url.getOriginalURL())}。
     *
     * @param url 本次操作使用的 URL
     * @return 条件是否成立
     */
    public static boolean isConfigurator(URL url) {
        return org.apache.dubbo.common.utils.UrlUtils.isConfigurator(url.getOriginalURL());
    }

    /**
     * 判断路由条件是否成立。
     * 判定条件为 {@code org.apache.dubbo.common.utils.UrlUtils.isRoute(url.getOriginalURL())}。
     *
     * @param url 本次操作使用的 URL
     * @return 条件是否成立
     */
    public static boolean isRoute(URL url) {
        return org.apache.dubbo.common.utils.UrlUtils.isRoute(url.getOriginalURL());
    }

    /**
     * 判断提供者条件是否成立。
     * 判定条件为 {@code org.apache.dubbo.common.utils.UrlUtils.isProvider(url.getOriginalURL())}。
     *
     * @param url 本次操作使用的 URL
     * @return 条件是否成立
     */
    public static boolean isProvider(URL url) {
        return org.apache.dubbo.common.utils.UrlUtils.isProvider(url.getOriginalURL());
    }

    /**
     * 读取心跳间隔。
     * 结果取自 {@code org.apache.dubbo.remoting.utils.UrlUtils.getHeartbeat(url.getOriginalURL())}。
     *
     * @param url 本次操作使用的 URL
     * @return 心跳间隔
     */
    public static int getHeartbeat(URL url) {
        return org.apache.dubbo.remoting.utils.UrlUtils.getHeartbeat(url.getOriginalURL());
    }

    /**
     * 读取空闲超时时间。
     * 结果取自 {@code org.apache.dubbo.remoting.utils.UrlUtils.getIdleTimeout(url.getOriginalURL())}。
     *
     * @param url 本次操作使用的 URL
     * @return 空闲超时时间
     */
    public static int getIdleTimeout(URL url) {
        return org.apache.dubbo.remoting.utils.UrlUtils.getIdleTimeout(url.getOriginalURL());
    }
}
