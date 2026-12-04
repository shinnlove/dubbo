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
package org.apache.dubbo.mcp;

/**
 * MCP 服务适配的接口。用于标记具备这一角色的对象。
 *
 * Constants for MCP (Model Context Protocol) integration
 */
public interface McpConstant {

    /** 字符串常量，取值为 {@code "dubbo.protocol.triple.rest.mcp"}。 */
    String SETTINGS_MCP_PREFIX = "dubbo.protocol.triple.rest.mcp";

    /** 字符串常量，取值为 {@code "dubbo.protocol.triple.rest.mcp.enabled"}。 */
    String SETTINGS_MCP_ENABLE = "dubbo.protocol.triple.rest.mcp.enabled";

    /** 字符串常量，取值为 {@code "dubbo.protocol.triple.rest.mcp.port"}。 */
    String SETTINGS_MCP_PORT = "dubbo.protocol.triple.rest.mcp.port";

    /** 字符串常量，取值为 {@code "dubbo.protocol.triple.rest.mcp.protocol"}。 */
    String SETTINGS_MCP_PROTOCOL = "dubbo.protocol.triple.rest.mcp.protocol";

    /** 字符串常量，取值为 {@code "dubbo.protocol.triple.rest.mcp.session-timeout"}。 */
    String SETTINGS_MCP_SESSION_TIMEOUT = "dubbo.protocol.triple.rest.mcp.session-timeout";

    /** 字符串常量，取值为 {@code "dubbo.protocol.triple.rest.mcp.default.enabled"}。 */
    String SETTINGS_MCP_DEFAULT_ENABLED = "dubbo.protocol.triple.rest.mcp.default.enabled";

    /** 字符串常量，取值为 {@code "dubbo.protocol.triple.rest.mcp.include-patterns"}。 */
    String SETTINGS_MCP_INCLUDE_PATTERNS = "dubbo.protocol.triple.rest.mcp.include-patterns";

    /** 字符串常量，取值为 {@code "dubbo.protocol.triple.rest.mcp.exclude-patterns"}。 */
    String SETTINGS_MCP_EXCLUDE_PATTERNS = "dubbo.protocol.triple.rest.mcp.exclude-patterns";

    /** 字符串常量，取值为 {@code "dubbo.protocol.triple.rest.mcp.path.sse"}。 */
    String SETTINGS_MCP_PATHS_SSE = "dubbo.protocol.triple.rest.mcp.path.sse";

    /** 字符串常量，取值为 {@code "dubbo.protocol.triple.rest.mcp.path.message"}。 */
    String SETTINGS_MCP_PATHS_MESSAGE = "dubbo.protocol.triple.rest.mcp.path.message";

    /** {@code DEFAULT_SESSION_TIMEOUT}的取值为 {@code 60}。 */
    Integer DEFAULT_SESSION_TIMEOUT = 60;

    // MCP service control-related configuration
    /** 字符串常量，取值为 {@code "dubbo.protocol.triple.rest.mcp.service"}。 */
    String SETTINGS_MCP_SERVICE_PREFIX = "dubbo.protocol.triple.rest.mcp.service";

    /** 字符串常量，取值为 {@code "enabled"}。 */
    String SETTINGS_MCP_SERVICE_ENABLED_SUFFIX = "enabled";

    /** 字符串常量，取值为 {@code "tool-name"}。 */
    String SETTINGS_MCP_SERVICE_NAME_SUFFIX = "tool-name";

    /** 字符串常量，取值为 {@code "description"}。 */
    String SETTINGS_MCP_SERVICE_DESCRIPTION_SUFFIX = "description";

    /** 字符串常量，取值为 {@code "tags"}。 */
    String SETTINGS_MCP_SERVICE_TAGS_SUFFIX = "tags";

    /** 字符串常量，取值为 {@code "tri"}。 */
    String MCP_SERVICE_PROTOCOL = "tri";

    /** {@code MCP_SERVICE_PORT}的取值为 {@code 8081}。 */
    int MCP_SERVICE_PORT = 8081;

    /** 字符串常量，取值为 {@code "arg"}。 */
    String DEFAULT_TOOL_NAME_PREFIX = "arg";

    String DEFAULT_TOOL_DESCRIPTION_TEMPLATE = "Execute method '%s' from service '%s'";
    String DEFAULT_PARAMETER_DESCRIPTION_TEMPLATE = "Parameter %d of type %s";

    /** 字符串常量，取值为 {@code "type"}。 */
    String SCHEMA_PROPERTY_TYPE = "type";

    /** 字符串常量，取值为 {@code "description"}。 */
    String SCHEMA_PROPERTY_DESCRIPTION = "description";

    /** 字符串常量，取值为 {@code "properties"}。 */
    String SCHEMA_PROPERTY_PROPERTIES = "properties";

    // Common JSON Schema property names
    /** 字符串常量，取值为 {@code "format"}。 */
    String SCHEMA_PROPERTY_FORMAT = "format";

    /** 字符串常量，取值为 {@code "enum"}。 */
    String SCHEMA_PROPERTY_ENUM = "enum";

    /** 字符串常量，取值为 {@code "default"}。 */
    String SCHEMA_PROPERTY_DEFAULT = "default";

    String SCHEMA_PROPERTY_REF = "$ref";

    /** 字符串常量，取值为 {@code "items"}。 */
    String SCHEMA_PROPERTY_ITEMS = "items";

    /** 字符串常量，取值为 {@code "additionalProperties"}。 */
    String SCHEMA_PROPERTY_ADDITIONAL_PROPERTIES = "additionalProperties";

    /** 字符串常量，取值为 {@code "required"}。 */
    String SCHEMA_PROPERTY_REQUIRED = "required";

    // Specific parameter names
    /** 字符串常量，取值为 {@code "tri-service-group"}。 */
    String PARAM_TRIPLE_SERVICE_GROUP = "tri-service-group";

    /** 字符串常量，取值为 {@code "requestBodyPayload"}。 */
    String PARAM_REQUEST_BODY_PAYLOAD = "requestBodyPayload";

    // URL parameter names for MCP configuration
    /** 字符串常量，取值为 {@code "mcp.enabled"}。 */
    String PARAM_MCP_ENABLED = "mcp.enabled";

    /** 字符串常量，取值为 {@code "mcp.tool-name"}。 */
    String PARAM_MCP_TOOL_NAME = "mcp.tool-name";

    /** 字符串常量，取值为 {@code "mcp.description"}。 */
    String PARAM_MCP_DESCRIPTION = "mcp.description";

    /** 字符串常量，取值为 {@code "mcp.tags"}。 */
    String PARAM_MCP_TAGS = "mcp.tags";

    /** 字符串常量，取值为 {@code "mcp.priority"}。 */
    String PARAM_MCP_PRIORITY = "mcp.priority";

    // Default parameter descriptions
    /** 字符串常量，取值为 {@code "A numeric value of type Double"}。 */
    String PARAM_DESCRIPTION_DOUBLE = "A numeric value of type Double";

    /** 字符串常量，取值为 {@code "An integer value"}。 */
    String PARAM_DESCRIPTION_INTEGER = "An integer value";

    /** 字符串常量，取值为 {@code "A string value"}。 */
    String PARAM_DESCRIPTION_STRING = "A string value";

    /** 字符串常量，取值为 {@code "A boolean value"}。 */
    String PARAM_DESCRIPTION_BOOLEAN = "A boolean value";
}
