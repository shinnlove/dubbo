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
package demo;

/**
 * 供demo测试使用的 {@code MultiClassLoaderService}。可从 {@code call} 访问这个对象。
 */
public interface MultiClassLoaderService {

    /**
     * 测试服务的 {@code call} 契约。调用方接收 {@code Object} 类型的结果。
     */
    Object call(MultiClassLoaderServiceRequest innerRequest);
}
