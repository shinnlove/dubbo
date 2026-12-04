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
package org.apache.dubbo.spring.security.oauth2;

import org.apache.dubbo.common.utils.ClassUtils;

import java.util.ArrayList;
import java.util.Collections;

import com.fasterxml.jackson.databind.module.SimpleModule;

/**
 * Spring Security 集成中的 {@code OAuth2SecurityModule}。
 * 承接 {@code SimpleModule} 的约定。主要处理入口为 {@code loadClassIfPresent}。
 */
public class OAuth2SecurityModule extends SimpleModule {

    /**
     * 将 {@code OAuth2SecurityModule.class.getName()} 传给父类构造器。
     */
    public OAuth2SecurityModule() {
        super(OAuth2SecurityModule.class.getName());
    }

    /**
     * 内部调用 {@code setMixInAnnotations}。
     *
     * @param context 上下文
     */
    @Override
    public void setupModule(SetupContext context) {
        setMixInAnnotations(
                context,
                "org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal",
                "org.apache.dubbo.spring.security.oauth2.OAuth2AuthenticatedPrincipalMixin");
        setMixInAnnotations(
                context,
                "org.springframework.security.oauth2.core.DefaultOAuth2AuthenticatedPrincipal",
                "org.apache.dubbo.spring.security.oauth2.OAuth2AuthenticatedPrincipalMixin");
        setMixInAnnotations(
                context,
                "org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthentication",
                "org.apache.dubbo.spring.security.oauth2.BearerTokenAuthenticationMixin");
        setMixInAnnotations(
                context,
                "org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientAuthenticationToken",
                "org.apache.dubbo.spring.security.oauth2.OAuth2ClientAuthenticationTokenMixin");
        setMixInAnnotations(
                context,
                "org.springframework.security.oauth2.core.ClientAuthenticationMethod",
                ClientAuthenticationMethodMixin.class);
        setMixInAnnotations(
                context,
                "org.springframework.security.oauth2.server.authorization.client.RegisteredClient",
                "org.apache.dubbo.spring.security.oauth2.RegisteredClientMixin");
        setMixInAnnotations(
                context,
                "org.springframework.security.oauth2.core.AuthorizationGrantType",
                AuthorizationGrantTypeMixin.class);
        setMixInAnnotations(
                context,
                "org.springframework.security.oauth2.server.authorization.settings.ClientSettings",
                ClientSettingsMixin.class);
        setMixInAnnotations(
                context,
                "org.springframework.security.oauth2.server.authorization.settings.TokenSettings",
                TokenSettingsMixin.class);
        context.setMixInAnnotations(
                Collections.unmodifiableCollection(new ArrayList<>()).getClass(), UnmodifiableCollectionMixin.class);
    }

    /**
     * 内部调用 {@link #loadClassIfPresent}。
     *
     * @param context 上下文
     */
    private void setMixInAnnotations(SetupContext context, String oauth2ClassName, String mixinClassName) {
        Class<?> oauth2Class = loadClassIfPresent(oauth2ClassName);
        if (oauth2Class != null) {
            context.setMixInAnnotations(oauth2Class, loadClassIfPresent(mixinClassName));
        }
    }

    /**
     * 内部调用 {@link #loadClassIfPresent}。
     *
     * @param context 上下文
     */
    private void setMixInAnnotations(SetupContext context, String oauth2ClassName, Class<?> mixinClass) {
        Class<?> oauth2Class = loadClassIfPresent(oauth2ClassName);
        if (oauth2Class != null) {
            context.setMixInAnnotations(oauth2Class, mixinClass);
        }
    }

    /**
     * 相关处理委托给 {@code ClassUtils.forName}。
     *
     * @return 对应的 Java 类型
     */
    private Class<?> loadClassIfPresent(String oauth2ClassName) {
        try {
            return ClassUtils.forName(oauth2ClassName, OAuth2SecurityModule.class.getClassLoader());

        } catch (Throwable ignored) {
        }
        return null;
    }
}
