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
package org.apache.dubbo.gen;

import org.apache.dubbo.gen.utils.ProtoTypeMap;

import javax.annotation.Nonnull;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.github.mustachejava.DefaultMustacheFactory;
import com.github.mustachejava.Mustache;
import com.github.mustachejava.MustacheFactory;
import com.google.api.AnnotationsProto;
import com.google.api.HttpRule;
import com.google.api.HttpRule.PatternCase;
import com.google.common.base.Charsets;
import com.google.common.base.Preconditions;
import com.google.common.base.Strings;
import com.google.common.html.HtmlEscapers;
import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileOptions;
import com.google.protobuf.DescriptorProtos.MethodDescriptorProto;
import com.google.protobuf.DescriptorProtos.ServiceDescriptorProto;
import com.google.protobuf.DescriptorProtos.SourceCodeInfo.Location;
import com.google.protobuf.ExtensionRegistry;
import com.google.protobuf.compiler.PluginProtos;

/**
 * org.apache.dubbo.gen中的 {@code AbstractGenerator}。
 * 可从 {@code parseWithExtensions} 查看具体处理。
 */
public abstract class AbstractGenerator {

    private static final MustacheFactory MUSTACHE_FACTORY = new DefaultMustacheFactory();
    private static final int SERVICE_NUMBER_OF_PATHS = 2;
    private static final int METHOD_NUMBER_OF_PATHS = 4;

    /**
     * 读取类前缀。
     *
     * @return 类前缀
     */
    protected abstract String getClassPrefix();

    /**
     * 读取类后缀。
     *
     * @return 类后缀
     */
    protected abstract String getClassSuffix();

    /**
     * 结果取自 {@code getTemplateFileName()}。
     */
    protected String getSingleTemplateFileName() {
        return getTemplateFileName();
    }

    /**
     * 其中读取类前缀的步骤交给 {@link #getClassPrefix}。
     */
    protected String getTemplateFileName() {
        return getClassPrefix() + getClassSuffix() + "Stub.mustache";
    }

    /**
     * 其中读取类前缀的步骤交给 {@link #getClassPrefix}。
     */
    protected String getInterfaceTemplateFileName() {
        return getClassPrefix() + getClassSuffix() + "InterfaceStub.mustache";
    }

    /**
     * 该实现固定返回 {@code ""}。
     */
    private String getServiceJavaDocPrefix() {
        return "";
    }

    /**
     * 该实现固定返回 {@code " "}。
     */
    private String getMethodJavaDocPrefix() {
        return "    ";
    }

    /**
     * 其中查找服务集合的步骤交给 {@link #findServices}。
     *
     * @param request 请求
     */
    public List<PluginProtos.CodeGeneratorResponse.File> generateFiles(PluginProtos.CodeGeneratorRequest request) {
        // 1. build ExtensionRegistry and registry
        ExtensionRegistry registry = ExtensionRegistry.newInstance();
        AnnotationsProto.registerAllExtensions(registry);

        // 2. compile proto file
        List<FileDescriptorProto> protosToGenerate = request.getProtoFileList().stream()
                .filter(protoFile -> request.getFileToGenerateList().contains(protoFile.getName()))
                .map(protoFile -> parseWithExtensions(protoFile, registry))
                .collect(Collectors.toList());

        // 3. use compiled proto file build ProtoTypeMap
        final ProtoTypeMap typeMap = ProtoTypeMap.of(protosToGenerate);

        // 4. find and generate serviceContext
        List<ServiceContext> services = findServices(protosToGenerate, typeMap);
        return generateFiles(services);
    }

    /**
     * 相关处理委托给 {@code FileDescriptorProto.parseFrom}。
     *
     * @param registry 注册中心
     */
    private FileDescriptorProto parseWithExtensions(FileDescriptorProto protoFile, ExtensionRegistry registry) {
        try {
            return FileDescriptorProto.parseFrom(protoFile.toByteString(), registry);
        } catch (Exception e) {
            return protoFile;
        }
    }

    /**
     * 查找服务集合。相关处理委托给 {@code protos.forEach}。
     *
     * @param typeMap 类型映射表
     */
    private List<ServiceContext> findServices(List<FileDescriptorProto> protos, ProtoTypeMap typeMap) {
        List<ServiceContext> contexts = new ArrayList<>();

        protos.forEach(fileProto -> {
            for (int serviceNumber = 0; serviceNumber < fileProto.getServiceCount(); serviceNumber++) {
                ServiceContext serviceContext = buildServiceContext(
                        fileProto.getService(serviceNumber),
                        typeMap,
                        fileProto.getSourceCodeInfo().getLocationList(),
                        serviceNumber);
                serviceContext.protoName = fileProto.getName();
                serviceContext.packageName = extractPackageName(fileProto);
                if (!Strings.isNullOrEmpty(fileProto.getOptions().getJavaOuterClassname())) {
                    serviceContext.outerClassName = fileProto.getOptions().getJavaOuterClassname();
                } else {
                    serviceContext.outerClassName =
                            ProtoTypeMap.getJavaOuterClassname(fileProto, fileProto.getOptions());
                }
                serviceContext.commonPackageName = extractCommonPackageName(fileProto);
                serviceContext.multipleFiles = fileProto.getOptions().getJavaMultipleFiles();
                contexts.add(serviceContext);
            }
        });

        return contexts;
    }

    /**
     * {@code !Strings.isNullOrEmpty(javaPackage)} 成立时返回 {@code javaPackage}。
     * 相关处理委托给 {@code proto.getOptions}。
     */
    private String extractPackageName(FileDescriptorProto proto) {
        FileOptions options = proto.getOptions();
        String javaPackage = options.getJavaPackage();
        if (!Strings.isNullOrEmpty(javaPackage)) {
            return javaPackage;
        }

        return Strings.nullToEmpty(proto.getPackage());
    }

    /**
     * 结果取自 {@code Strings.nullToEmpty(proto.getPackage())}。
     */
    private String extractCommonPackageName(FileDescriptorProto proto) {
        return Strings.nullToEmpty(proto.getPackage());
    }

    /**
     * 构造服务上下文。其中读取类前缀的步骤交给 {@link #getClassPrefix}。
     *
     * @param typeMap 类型映射表
     * @param serviceNumber 服务数值
     */
    private ServiceContext buildServiceContext(
            ServiceDescriptorProto serviceProto, ProtoTypeMap typeMap, List<Location> locations, int serviceNumber) {
        ServiceContext serviceContext = new ServiceContext();
        serviceContext.fileName = getClassPrefix() + serviceProto.getName() + getClassSuffix() + ".java";
        serviceContext.className = getClassPrefix() + serviceProto.getName() + getClassSuffix();
        serviceContext.interfaceFileName = serviceProto.getName() + ".java";
        serviceContext.interfaceClassName = serviceProto.getName();
        serviceContext.serviceName = serviceProto.getName();
        serviceContext.deprecated = serviceProto.getOptions().getDeprecated();

        List<Location> allLocationsForService = locations.stream()
                .filter(location -> location.getPathCount() >= 2
                        && location.getPath(0) == FileDescriptorProto.SERVICE_FIELD_NUMBER
                        && location.getPath(1) == serviceNumber)
                .collect(Collectors.toList());

        Location serviceLocation = allLocationsForService.stream()
                .filter(location -> location.getPathCount() == SERVICE_NUMBER_OF_PATHS)
                .findFirst()
                .orElseGet(Location::getDefaultInstance);
        serviceContext.javaDoc = getJavaDoc(getComments(serviceLocation), getServiceJavaDocPrefix());

        for (int methodNumber = 0; methodNumber < serviceProto.getMethodCount(); methodNumber++) {
            MethodContext methodContext =
                    buildMethodContext(serviceProto.getMethod(methodNumber), typeMap, locations, methodNumber);

            serviceContext.methods.add(methodContext);
            serviceContext.methodTypes.add(methodContext.inputType);
            serviceContext.methodTypes.add(methodContext.outputType);
        }
        return serviceContext;
    }

    /**
     * 构造方法上下文。内部调用 {@link #lowerCaseFirst}。
     *
     * @param typeMap 类型映射表
     * @param methodNumber 方法数值
     */
    private MethodContext buildMethodContext(
            MethodDescriptorProto methodProto, ProtoTypeMap typeMap, List<Location> locations, int methodNumber) {
        MethodContext methodContext = new MethodContext();
        methodContext.originMethodName = methodProto.getName();
        methodContext.methodName = lowerCaseFirst(methodProto.getName());
        methodContext.inputType = typeMap.toJavaTypeName(methodProto.getInputType());
        methodContext.outputType = typeMap.toJavaTypeName(methodProto.getOutputType());
        methodContext.deprecated = methodProto.getOptions().getDeprecated();
        methodContext.isManyInput = methodProto.getClientStreaming();
        methodContext.isManyOutput = methodProto.getServerStreaming();
        methodContext.methodNumber = methodNumber;

        // compile google.api.http option
        HttpRule httpRule = parseHttpRule(methodProto);
        if (httpRule != null) {
            PatternCase patternCase = httpRule.getPatternCase();
            String path;
            switch (patternCase) {
                case GET:
                    path = httpRule.getGet();
                    break;
                case PUT:
                    path = httpRule.getPut();
                    break;
                case POST:
                    path = httpRule.getPost();
                    break;
                case DELETE:
                    path = httpRule.getDelete();
                    break;
                case PATCH:
                    path = httpRule.getPatch();
                    break;
                default:
                    path = "";
                    break;
            }
            if (!path.isEmpty()) {
                methodContext.httpMethod = patternCase.name();
                methodContext.path = path;
                methodContext.body = httpRule.getBody();
                methodContext.hasMapping = true;
                methodContext.needRequestAnnotation = !methodContext.body.isEmpty() || path.contains("{");
            }
        }

        Location methodLocation = locations.stream()
                .filter(location -> location.getPathCount() == METHOD_NUMBER_OF_PATHS
                        && location.getPath(METHOD_NUMBER_OF_PATHS - 1) == methodNumber)
                .findFirst()
                .orElseGet(Location::getDefaultInstance);
        methodContext.javaDoc = getJavaDoc(getComments(methodLocation), getMethodJavaDocPrefix());

        if (!methodProto.getClientStreaming() && !methodProto.getServerStreaming()) {
            methodContext.reactiveCallsMethodName = "oneToOne";
            methodContext.grpcCallsMethodName = "asyncUnaryCall";
        }
        if (!methodProto.getClientStreaming() && methodProto.getServerStreaming()) {
            methodContext.reactiveCallsMethodName = "oneToMany";
            methodContext.grpcCallsMethodName = "asyncServerStreamingCall";
        }
        if (methodProto.getClientStreaming() && !methodProto.getServerStreaming()) {
            methodContext.reactiveCallsMethodName = "manyToOne";
            methodContext.grpcCallsMethodName = "asyncClientStreamingCall";
        }
        if (methodProto.getClientStreaming() && methodProto.getServerStreaming()) {
            methodContext.reactiveCallsMethodName = "manyToMany";
            methodContext.grpcCallsMethodName = "asyncBidiStreamingCall";
        }
        return methodContext;
    }

    /**
     * 解析HTTP规则。相关处理委托给 {@code methodProto.hasOptions}。
     */
    private HttpRule parseHttpRule(MethodDescriptorProto methodProto) {
        HttpRule rule = null;
        // check methodProto have options
        if (methodProto.hasOptions()) {
            if (methodProto.getOptions().hasExtension(AnnotationsProto.http)) {
                rule = methodProto.getOptions().getExtension(AnnotationsProto.http);
            }
        }
        return rule;
    }

    /**
     * 结果取自 {@code Character.toLowerCase(s.charAt(0)) + s.substring(1)}。
     */
    private String lowerCaseFirst(String s) {
        return Character.toLowerCase(s.charAt(0)) + s.substring(1);
    }

    /**
     * 其中构造文件的步骤交给 {@link #buildFile}。
     *
     * @param services 服务集合
     */
    private List<PluginProtos.CodeGeneratorResponse.File> generateFiles(List<ServiceContext> services) {
        List<PluginProtos.CodeGeneratorResponse.File> allServiceFiles = new ArrayList<>();
        for (ServiceContext context : services) {
            List<PluginProtos.CodeGeneratorResponse.File> files = buildFile(context);
            allServiceFiles.addAll(files);
        }
        return allServiceFiles;
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    protected boolean useMultipleTemplate(boolean multipleFiles) {
        return false;
    }

    /**
     * 构造文件。内部调用 {@link #useMultipleTemplate}。
     *
     * @param context 上下文
     */
    private List<PluginProtos.CodeGeneratorResponse.File> buildFile(ServiceContext context) {
        List<PluginProtos.CodeGeneratorResponse.File> files = new ArrayList<>();

        if (useMultipleTemplate(context.multipleFiles)) {
            String content = applyTemplate(getTemplateFileName(), context);
            String dir = absoluteDir(context);

            files.add(PluginProtos.CodeGeneratorResponse.File.newBuilder()
                    .setName(getFileName(dir, context.fileName))
                    .setContent(content)
                    .build());

            content = applyTemplate(getInterfaceTemplateFileName(), context);
            files.add(PluginProtos.CodeGeneratorResponse.File.newBuilder()
                    .setName(getFileName(dir, context.interfaceFileName))
                    .setContent(content)
                    .build());
        } else {
            String content = applyTemplate(getSingleTemplateFileName(), context);
            String dir = absoluteDir(context);

            files.add(PluginProtos.CodeGeneratorResponse.File.newBuilder()
                    .setName(getFileName(dir, context.fileName))
                    .setContent(content)
                    .build());
        }

        return files;
    }

    /**
     * 资源为空时抛出 {@code RuntimeException}。相关处理委托给 {@code template.execute}。
     *
     * @param resourcePath 资源路径
     * @param generatorContext 生成器上下文
     */
    protected String applyTemplate(@Nonnull String resourcePath, @Nonnull Object generatorContext) {
        Preconditions.checkNotNull(resourcePath, "resourcePath");
        Preconditions.checkNotNull(generatorContext, "generatorContext");
        InputStream resource = MustacheFactory.class.getClassLoader().getResourceAsStream(resourcePath);
        if (resource == null) {
            throw new RuntimeException("Could not find resource " + resourcePath);
        } else {
            InputStreamReader resourceReader = new InputStreamReader(resource, Charsets.UTF_8);
            Mustache template = MUSTACHE_FACTORY.compile(resourceReader, resourcePath);
            return template.execute(new StringWriter(), generatorContext).toString();
        }
    }

    /**
     * 结果取自 {@code ctx.packageName.replace('.', '/')}。
     *
     * @param ctx 当前上下文
     */
    private String absoluteDir(ServiceContext ctx) {
        return ctx.packageName.replace('.', '/');
    }

    /**
     * 读取文件名称。{@code Strings.isNullOrEmpty(dir)} 成立时返回 {@code fileName}。
     *
     * @param fileName 文件名称
     * @return 文件名称
     */
    private String getFileName(String dir, String fileName) {
        if (Strings.isNullOrEmpty(dir)) {
            return fileName;
        }
        return dir + "/" + fileName;
    }

    /**
     * 相关处理委托给 {@code location.getLeadingComments}。
     */
    private String getComments(Location location) {
        return location.getLeadingComments().isEmpty() ? location.getTrailingComments() : location.getLeadingComments();
    }

    /**
     * 相关处理委托给 {@code HtmlEscapers.htmlEscaper}。
     *
     * @param prefix 前缀
     */
    private String getJavaDoc(String comments, String prefix) {
        if (!comments.isEmpty()) {
            StringBuilder builder = new StringBuilder("/**\n").append(prefix).append(" * <pre>\n");
            Arrays.stream(HtmlEscapers.htmlEscaper().escape(comments).split("\n"))
                    .map(line -> line.replace("*/", "&#42;&#47;").replace("*", "&#42;"))
                    .forEach(line ->
                            builder.append(prefix).append(" * ").append(line).append("\n"));
            builder.append(prefix).append(" * </pre>\n").append(prefix).append(" */");
            return builder.toString();
        }
        return null;
    }

    /**
     * 保存org.apache.dubbo.gen所需的文件名称、接口文件名称、{@code protoName}。
     *
     * Template class for proto Service objects.
     */
    private class ServiceContext {

        // CHECKSTYLE DISABLE VisibilityModifier FOR 8 LINES
        /** 文件名称。 */
        public String fileName;

        /** 接口文件名称。 */
        public String interfaceFileName;

        public String protoName;
        public String packageName;
        public String commonPackageName;

        /** 类名。 */
        public String className;

        /** 接口类名称。 */
        public String interfaceClassName;

        /** 服务名。 */
        public String serviceName;

        public boolean deprecated;
        public String javaDoc;
        public boolean multipleFiles;

        public String outerClassName;

        /** 方法集合。保存 {@link #methods} 返回的值。 */
        public List<MethodContext> methods = new ArrayList<>();

        /** 方法类型集合。 */
        public Set<String> methodTypes = new HashSet<>();

        /**
         * 结果取自 {@code methods.stream().filter(m -> !m.isManyInput).collect(Collectors.toList())}。
         */
        public List<MethodContext> unaryRequestMethods() {
            return methods.stream().filter(m -> !m.isManyInput).collect(Collectors.toList());
        }

        /**
         * 相关处理委托给 {@code methods.stream}。
         */
        public List<MethodContext> unaryMethods() {
            return methods.stream()
                    .filter(m -> (!m.isManyInput && !m.isManyOutput))
                    .collect(Collectors.toList());
        }

        /**
         * 相关处理委托给 {@code methods.stream}。
         */
        public List<MethodContext> serverStreamingMethods() {
            return methods.stream()
                    .filter(m -> !m.isManyInput && m.isManyOutput)
                    .collect(Collectors.toList());
        }

        /**
         * 结果取自 {@code methods.stream().filter(m -> m.isManyInput).collect(Collectors.toList())}。
         */
        public List<MethodContext> biStreamingMethods() {
            return methods.stream().filter(m -> m.isManyInput).collect(Collectors.toList());
        }

        /**
         * 相关处理委托给 {@code methods.stream}。
         */
        public List<MethodContext> biStreamingWithoutClientStreamMethods() {
            return methods.stream().filter(m -> m.isManyInput && m.isManyOutput).collect(Collectors.toList());
        }

        /**
         * 相关处理委托给 {@code methods.stream}。
         */
        public List<MethodContext> clientStreamingMethods() {
            return methods.stream()
                    .filter(m -> m.isManyInput && !m.isManyOutput)
                    .collect(Collectors.toList());
        }

        /**
         * 读取方法集合。
         */
        public List<MethodContext> methods() {
            return methods;
        }
    }

    /**
     * 保存org.apache.dubbo.gen所需的{@code originMethodName}、方法名、输入类型。
     *
     * Template class for proto RPC objects.
     */
    private static class MethodContext {

        // CHECKSTYLE DISABLE VisibilityModifier FOR 10 LINES
        public String originMethodName;

        /** 方法名。 */
        public String methodName;

        /** 输入类型。 */
        public String inputType;

        /** 输出类型。 */
        public String outputType;

        public boolean deprecated;
        public boolean isManyInput;
        public boolean isManyOutput;
        public String reactiveCallsMethodName;
        public String grpcCallsMethodName;

        /** 方法数值。 */
        public int methodNumber;

        public String javaDoc;

        /**
         * HTTP请求方法。
         *
         * The HTTP request method
         */
        public String httpMethod;

        /**
         * 路径。
         *
         * The HTTP request path
         */
        public String path;

        /**
         * 消息体。
         *
         * The message field that the HTTP request body mapping to
         */
        public String body;
        /**
         * Whether the method has HTTP mapping
         */
        public boolean hasMapping;
        /**
         * Whether the request body parameter need @GRequest annotation
         */
        public boolean needRequestAnnotation;

        // This method mimics the upper-casing method ogf gRPC to ensure compatibility
        // See https://github.com/grpc/grpc-java/blob/v1.8.0/compiler/src/java_plugin/cpp/java_generator.cpp#L58
        /**
         * 相关处理委托给 {@code methodName.length}。
         */
        public String methodNameUpperUnderscore() {
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < methodName.length(); i++) {
                char c = methodName.charAt(i);
                s.append(Character.toUpperCase(c));
                if ((i < methodName.length() - 1)
                        && Character.isLowerCase(c)
                        && Character.isUpperCase(methodName.charAt(i + 1))) {
                    s.append('_');
                }
            }
            return s.toString();
        }

        /**
         * 相关处理委托给 {@code methodName.replace}。
         */
        public String methodNamePascalCase() {
            String mn = methodName.replace("_", "");
            return String.valueOf(Character.toUpperCase(mn.charAt(0))) + mn.substring(1);
        }

        /**
         * 相关处理委托给 {@code methodName.replace}。
         */
        public String methodNameCamelCase() {
            String mn = methodName.replace("_", "");
            return String.valueOf(Character.toLowerCase(mn.charAt(0))) + mn.substring(1);
        }
    }
}
