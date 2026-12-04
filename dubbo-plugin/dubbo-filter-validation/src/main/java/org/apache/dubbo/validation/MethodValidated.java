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
package org.apache.dubbo.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 方法参数校验使用的注解。可通过 {@code value} 指定相应的元数据。
 *
 * Method grouping validation.
 * <p>
 * Scenario: this annotation can be used on interface's method when need to check against group before invoke the method
 * For example: <pre> @MethodValidated({Save.class, Update.class})
 * void relatedQuery(ValidationParameter parameter);
 * </pre>
 * It means both Save group and Update group are needed to check when method relatedQuery is invoked.
 * </p>
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface MethodValidated {
    /**
     * 声明注解属性 {@code value}。缺省值为 {}。
     *
     * @return 对应的 Java 类型
     */
    Class<?>[] value() default {};
}
