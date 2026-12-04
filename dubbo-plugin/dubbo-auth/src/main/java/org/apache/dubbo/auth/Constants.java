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
package org.apache.dubbo.auth;

/**
 * org.apache.dubbo.auth使用的常量。调用方通过这些名称共用配置键、默认值或约定值。
 */
public interface Constants {

    /** 参数键，取值为 {@code "auth"}。 */
    String AUTH_KEY = "auth";

    /** 参数键，取值为 {@code "authenticator"}。 */
    String AUTHENTICATOR_KEY = "authenticator";

    /** 参数键，取值为 {@code "username"}。 */
    String USERNAME_KEY = "username";

    /** 参数键，取值为 {@code "password"}。 */
    String PASSWORD_KEY = "password";

    /** 字符串常量，取值为 {@code "basic"}。 */
    String DEFAULT_AUTHENTICATOR = "basic";

    /** 字符串常量，取值为 {@code "urlstorage"}。 */
    String DEFAULT_ACCESS_KEY_STORAGE = "urlstorage";

    /** 参数键，取值为 {@code "accessKey.storage"}。 */
    String ACCESS_KEY_STORAGE_KEY = "accessKey.storage";
    // the key starting  with "." shouldn't be output
    String ACCESS_KEY_ID_KEY = ".accessKeyId";
    // the key starting  with "." shouldn't be output
    String SECRET_ACCESS_KEY_KEY = ".secretAccessKey";

    /** 参数键，取值为 {@code "timestamp"}。 */
    String REQUEST_TIMESTAMP_KEY = "timestamp";

    /** 参数键，取值为 {@code "signature"}。 */
    String REQUEST_SIGNATURE_KEY = "signature";

    /** 参数键，取值为 {@code "ak"}。 */
    String AK_KEY = "ak";

    String SIGNATURE_STRING_FORMAT = "%s#%s#%s#%s";

    /** 参数键，取值为 {@code "param.sign"}。 */
    String PARAMETER_SIGNATURE_ENABLE_KEY = "param.sign";

    /** 字符串常量，取值为 {@code "auth.success"}。 */
    String AUTH_SUCCESS = "auth.success";

    /** 字符串常量，取值为 {@code "authorization"}。 */
    String AUTHORIZATION_HEADER_LOWER = "authorization";

    /** 字符串常量，取值为 {@code "Authorization"}。 */
    String AUTHORIZATION_HEADER = "Authorization";

    /** 参数键，取值为 {@code "tri.remote.address"}。 */
    String REMOTE_ADDRESS_KEY = "tri.remote.address";
}
