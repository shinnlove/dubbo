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
package org.apache.dubbo.common.function;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;
import static java.util.stream.StreamSupport.stream;
import static org.apache.dubbo.common.function.Predicates.and;
import static org.apache.dubbo.common.function.Predicates.or;

/**
 * Dubbo 公共组件的接口。调用方可通过 {@code filterStream} 使用这一契约。
 *
 * The utilities class for {@link Stream}
 *
 * @since 2.7.5
 */
public interface Streams {

    /**
     * 筛选流。结果取自 {@code stream(values.spliterator(), false).filter(predicate)}。
     *
     * @param values 多个值
     */
    static <T, S extends Iterable<T>> Stream<T> filterStream(S values, Predicate<T> predicate) {
        return stream(values.spliterator(), false).filter(predicate);
    }

    /**
     * 筛选列表。结果取自 {@code filterStream(values, predicate).collect(toList())}。
     *
     * @param values 多个值
     */
    static <T, S extends Iterable<T>> List<T> filterList(S values, Predicate<T> predicate) {
        return filterStream(values, predicate).collect(toList());
    }

    /**
     * 筛选集合。其中筛选流的步骤交给 {@link #filterStream}。
     *
     * @param values 多个值
     */
    static <T, S extends Iterable<T>> Set<T> filterSet(S values, Predicate<T> predicate) {
        // new Set with insertion order
        return filterStream(values, predicate).collect(LinkedHashSet::new, Set::add, Set::addAll);
    }

    /**
     * 其中筛选集合的步骤交给 {@link #filterSet}。
     *
     * @param values 多个值
     */
    @SuppressWarnings("unchecked")
    static <T, S extends Iterable<T>> S filter(S values, Predicate<T> predicate) {
        final boolean isSet = Set.class.isAssignableFrom(values.getClass());
        return (S) (isSet ? filterSet(values, predicate) : filterList(values, predicate));
    }

    /**
     * 结果取自 {@code filter(values, and(predicates))}。
     *
     * @param values 多个值
     */
    static <T, S extends Iterable<T>> S filterAll(S values, Predicate<T>... predicates) {
        return filter(values, and(predicates));
    }

    /**
     * 结果取自 {@code filter(values, or(predicates))}。
     *
     * @param values 多个值
     */
    static <T, S extends Iterable<T>> S filterAny(S values, Predicate<T>... predicates) {
        return filter(values, or(predicates));
    }

    /**
     * 筛选首项。相关处理委托给 {@code values.spliterator}。
     *
     * @param values 多个值
     */
    static <T> T filterFirst(Iterable<T> values, Predicate<T>... predicates) {
        return stream(values.spliterator(), false)
                .filter(and(predicates))
                .findFirst()
                .orElse(null);
    }
}
