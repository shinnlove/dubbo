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
package org.apache.dubbo.spring.boot.actuate.endpoint.mvc;

import org.apache.dubbo.spring.boot.actuate.endpoint.DubboEndpoint;
import org.apache.dubbo.spring.boot.actuate.endpoint.metadata.DubboConfigsMetadata;
import org.apache.dubbo.spring.boot.actuate.endpoint.metadata.DubboPropertiesMetadata;
import org.apache.dubbo.spring.boot.actuate.endpoint.metadata.DubboReferencesMetadata;
import org.apache.dubbo.spring.boot.actuate.endpoint.metadata.DubboServicesMetadata;
import org.apache.dubbo.spring.boot.actuate.endpoint.metadata.DubboShutdownMetadata;

import java.util.Map;
import java.util.SortedMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.endpoint.mvc.EndpointMvcAdapter;
import org.springframework.boot.actuate.endpoint.mvc.MvcEndpoint;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.context.request.async.DeferredResult;

/**
 * Spring Boot 集成中的 {@code DubboMvcEndpoint}。
 * 承接 {@code EndpointMvcAdapter} 的约定。
 *
 * {@link MvcEndpoint} to expose Dubbo Metadata
 *
 * @see MvcEndpoint
 * @since 2.7.0
 */
public class DubboMvcEndpoint extends EndpointMvcAdapter {

    public static final String DUBBO_SHUTDOWN_ENDPOINT_URI = "/shutdown";

    public static final String DUBBO_CONFIGS_ENDPOINT_URI = "/configs";

    public static final String DUBBO_SERVICES_ENDPOINT_URI = "/services";

    public static final String DUBBO_REFERENCES_ENDPOINT_URI = "/references";

    public static final String DUBBO_PROPERTIES_ENDPOINT_URI = "/properties";

    /** 记录 DubboMvcEndpoint 的运行日志。 */
    private final Logger logger = LoggerFactory.getLogger(getClass());

    /** 在 {@link #shutdown} 中通过 {@code shutdown} 访问的 {@code DubboShutdownMetadata}。 */
    @Autowired
    private DubboShutdownMetadata dubboShutdownMetadata;

    /** Dubbo配置集合元数据。 */
    @Autowired
    private DubboConfigsMetadata dubboConfigsMetadata;

    /** Dubbo服务集合元数据。 */
    @Autowired
    private DubboServicesMetadata dubboServicesMetadata;

    /** Dubbo引用集合元数据。 */
    @Autowired
    private DubboReferencesMetadata dubboReferencesMetadata;

    /** Dubbo属性集合元数据。 */
    @Autowired
    private DubboPropertiesMetadata dubboPropertiesMetadata;

    /**
     * 将 {@code dubboEndpoint} 传给父类构造器。
     *
     * @param dubboEndpoint Dubbo端点
     */
    public DubboMvcEndpoint(DubboEndpoint dubboEndpoint) {
        super(dubboEndpoint);
    }

    /**
     * 相关处理委托给 {@code dubboShutdownMetadata.shutdown}。
     */
    @RequestMapping(
            value = DUBBO_SHUTDOWN_ENDPOINT_URI,
            method = RequestMethod.POST,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public DeferredResult shutdown() throws Exception {
        Map<String, Object> shutdownCountData = dubboShutdownMetadata.shutdown();
        return new DeferredResult(null, shutdownCountData);
    }

    /**
     * 结果取自 {@code dubboConfigsMetadata.configs()}。
     */
    @RequestMapping(
            value = DUBBO_CONFIGS_ENDPOINT_URI,
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public Map<String, Map<String, Map<String, Object>>> configs() {
        return dubboConfigsMetadata.configs();
    }

    /**
     * 结果取自 {@code dubboServicesMetadata.services()}。
     */
    @RequestMapping(
            value = DUBBO_SERVICES_ENDPOINT_URI,
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public Map<String, Map<String, Object>> services() {
        return dubboServicesMetadata.services();
    }

    /**
     * 结果取自 {@code dubboReferencesMetadata.references()}。
     */
    @RequestMapping(
            value = DUBBO_REFERENCES_ENDPOINT_URI,
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public Map<String, Map<String, Object>> references() {
        return dubboReferencesMetadata.references();
    }

    /**
     * 结果取自 {@code dubboPropertiesMetadata.properties()}。
     */
    @RequestMapping(
            value = DUBBO_PROPERTIES_ENDPOINT_URI,
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public SortedMap<String, Object> properties() {
        return dubboPropertiesMetadata.properties();
    }
}
