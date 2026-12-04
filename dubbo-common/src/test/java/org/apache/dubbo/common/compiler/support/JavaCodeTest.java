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
package org.apache.dubbo.common.compiler.support;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * {@code JavaCode} 的测试。
 */
class JavaCodeTest {

    /** 测试中创建并持有的 {@code AtomicInteger} 实例。 */
    public static final AtomicInteger SUBFIX = new AtomicInteger(8);

    /**
     * 相关处理委托给 {@code Integer.parseInt}。
     *
     * @return 条件是否成立
     */
    boolean shouldIgnoreWithoutPackage() {
        String jdkVersion = System.getProperty("java.specification.version");
        try {
            return Integer.parseInt(jdkVersion) > 15;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * 读取简单代码。相关处理委托给 {@code code.append}。
     *
     * @return 简单代码
     */
    String getSimpleCode() {
        StringBuilder code = new StringBuilder();
        code.append("package org.apache.dubbo.common.compiler.support;");

        code.append("public class HelloServiceImpl" + SUBFIX.getAndIncrement() + " implements HelloService {");
        code.append("   public String sayHello() { ");
        code.append("       return \"Hello world!\"; ");
        code.append("   }");
        code.append('}');
        return code.toString();
    }

    /**
     * 相关处理委托给 {@code code.append}。
     */
    String getSimpleCodeWithoutPackage() {
        StringBuilder code = new StringBuilder();
        code.append("public class HelloServiceImpl" + SUBFIX.getAndIncrement()
                + "implements org.apache.dubbo.common.compiler.support.HelloService.HelloService {");
        code.append("   public String sayHello() { ");
        code.append("       return \"Hello world!\"; ");
        code.append("   }");
        code.append('}');
        return code.toString();
    }

    /**
     * 相关处理委托给 {@code code.append}。
     */
    String getSimpleCodeWithSyntax() {
        StringBuilder code = new StringBuilder();
        code.append("package org.apache.dubbo.common.compiler.support;");

        code.append("public class HelloServiceImpl" + SUBFIX.getAndIncrement() + " implements HelloService {");
        code.append("   public String sayHello() { ");
        code.append("       return \"Hello world!\"; ");
        // code.append("   }");
        // }
        return code.toString();
    }

    // only used for javassist
    /**
     * 相关处理委托给 {@code code.append}。
     */
    String getSimpleCodeWithSyntax0() {
        StringBuilder code = new StringBuilder();
        code.append("package org.apache.dubbo.common.compiler.support;");

        code.append("public class HelloServiceImpl_0 implements HelloService {");
        code.append("   public String sayHello() { ");
        code.append("       return \"Hello world!\"; ");
        // code.append("   }");
        // }
        return code.toString();
    }

    /**
     * 相关处理委托给 {@code code.append}。
     */
    String getSimpleCodeWithImports() {
        StringBuilder code = new StringBuilder();
        code.append("package org.apache.dubbo.common.compiler.support;");

        code.append("import java.lang.*;\n");
        code.append("import org.apache.dubbo.common.compiler.support;\n");

        code.append("public class HelloServiceImpl2" + SUBFIX.getAndIncrement() + " implements HelloService {");
        code.append("   public String sayHello() { ");
        code.append("       return \"Hello world!\"; ");
        code.append("   }");
        code.append('}');
        return code.toString();
    }

    /**
     * 相关处理委托给 {@code code.append}。
     */
    String getSimpleCodeWithWithExtends() {
        StringBuilder code = new StringBuilder();
        code.append("package org.apache.dubbo.common.compiler.support;");

        code.append("import java.lang.*;\n");
        code.append("import org.apache.dubbo.common.compiler.support;\n");

        code.append("public class HelloServiceImpl" + SUBFIX.getAndIncrement()
                + " extends org.apache.dubbo.common.compiler.support.HelloServiceImpl0 {\n");
        code.append("   public String sayHello() { ");
        code.append("       return \"Hello world3!\"; ");
        code.append("   }");
        code.append('}');
        return code.toString();
    }
}
