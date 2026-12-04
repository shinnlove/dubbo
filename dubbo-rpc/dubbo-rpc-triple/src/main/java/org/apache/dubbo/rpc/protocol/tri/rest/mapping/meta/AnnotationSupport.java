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
package org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta;

import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 保存REST 请求到处理方法的映射所需的缓存、数组缓存、{@code toolKit}。
 */
@SuppressWarnings({"rawtypes", "unchecked"})
public abstract class AnnotationSupport {

    private static final AnnotationMeta[] EMPTY = new AnnotationMeta[0];
    private static final int GET_KEY = 1;
    private static final int GET_MERGED_KEY = 2;
    private static final int FIND_KEY = 3;
    private static final int FIND_MERGED_KEY = 4;

    /** 缓存的索引，映射类型为 {@code Map<Key, Optional<AnnotationMeta>>}。 */
    private final Map<Key, Optional<AnnotationMeta>> cache = CollectionUtils.newConcurrentHashMap();

    /** 数组缓存的索引，映射类型为 {@code Map<Integer, AnnotationMeta[]>}。 */
    private final Map<Integer, AnnotationMeta[]> arrayCache = CollectionUtils.newConcurrentHashMap();

    /** 保存 {@link #getToolKit} 返回的值。 */
    private final RestToolKit toolKit;

    /**
     * 构造时保存{@code toolKit}。
     */
    protected AnnotationSupport(RestToolKit toolKit) {
        this.toolKit = toolKit;
    }

    /**
     * 读取注解集合。相关处理委托给 {@code arrayCache.computeIfAbsent}。
     *
     * @return 注解集合
     */
    public final AnnotationMeta[] getAnnotations() {
        return arrayCache.computeIfAbsent(GET_KEY, k -> {
            AnnotatedElement element = getAnnotatedElement();
            Annotation[] annotations = element.getAnnotations();
            int len = annotations.length;
            if (len == 0) {
                return EMPTY;
            }
            AnnotationMeta[] metas = new AnnotationMeta[len];
            for (int i = 0; i < len; i++) {
                metas[i] = new AnnotationMeta(element, annotations[i], toolKit);
            }
            return metas;
        });
    }

    /**
     * 读取原始内容注解集合。其中读取注解集合的步骤交给 {@link #getAnnotations}。
     *
     * @return 原始内容注解集合
     */
    public final Annotation[] getRawAnnotations() {
        AnnotationMeta[] annotations = getAnnotations();
        int len = annotations.length;
        Annotation[] result = new Annotation[len];
        for (int i = 0; i < len; i++) {
            result[i] = annotations[i].getAnnotation();
        }
        return result;
    }

    /**
     * 读取注解。相关处理委托给 {@code cache.computeIfAbsent}。
     *
     * @param annotationType 注解类型
     * @return 注解
     */
    public final <A extends Annotation> AnnotationMeta<A> getAnnotation(Class<A> annotationType) {
        return cache.computeIfAbsent(new Key(annotationType, GET_KEY), k -> {
                    AnnotatedElement element = getAnnotatedElement();
                    Annotation annotation = element.getAnnotation(annotationType);
                    if (annotation != null) {
                        return Optional.of(new AnnotationMeta(element, annotation, toolKit));
                    }
                    return Optional.empty();
                })
                .orElse(null);
    }

    /**
     * 读取注解。相关处理委托给 {@code annotationEnum.type}。
     *
     * @param annotationEnum 注解枚举
     * @return 注解
     */
    public final AnnotationMeta getAnnotation(AnnotationEnum annotationEnum) {
        return annotationEnum.isPresent() ? getAnnotation(annotationEnum.type()) : null;
    }

    /**
     * 判断带注解的条件是否成立。判定条件为 {@code getAnnotation(annotationType) != null}。
     *
     * @param annotationType 注解类型
     * @return 条件是否成立
     */
    public final boolean isAnnotated(Class<? extends Annotation> annotationType) {
        return getAnnotation(annotationType) != null;
    }

    /**
     * 判断带注解的条件是否成立。判定条件为 {@code getAnnotation(annotationEnum) != null}。
     *
     * @param annotationEnum 注解枚举
     * @return 条件是否成立
     */
    public final boolean isAnnotated(AnnotationEnum annotationEnum) {
        return getAnnotation(annotationEnum) != null;
    }

    /**
     * 相关处理委托给 {@code cache.computeIfAbsent}。
     *
     * @param annotationType 注解类型
     */
    public final <A extends Annotation> AnnotationMeta<A> getMergedAnnotation(Class<A> annotationType) {
        return cache.computeIfAbsent(new Key(annotationType, GET_MERGED_KEY), k -> {
                    AnnotatedElement element = getAnnotatedElement();
                    Annotation[] annotations = element.getAnnotations();
                    for (Annotation annotation : annotations) {
                        if (annotation.annotationType() == annotationType) {
                            return Optional.of(new AnnotationMeta(element, annotation, toolKit));
                        }
                        Annotation metaAnnotation = annotation.annotationType().getAnnotation(annotationType);
                        if (metaAnnotation != null) {
                            return Optional.of(new AnnotationMeta(element, metaAnnotation, toolKit));
                        }
                    }
                    return Optional.empty();
                })
                .orElse(null);
    }

    /**
     * 相关处理委托给 {@code annotationEnum.type}。
     *
     * @param annotationEnum 注解枚举
     */
    public final AnnotationMeta getMergedAnnotation(AnnotationEnum annotationEnum) {
        return annotationEnum.isPresent() ? getMergedAnnotation(annotationEnum.type()) : null;
    }

    /**
     * 检查当前状态。判定条件为 {@code getMergedAnnotation(annotationType) != null}。
     *
     * @param annotationType 注解类型
     * @return 条件是否成立
     */
    public final boolean isMergedAnnotated(Class<? extends Annotation> annotationType) {
        return getMergedAnnotation(annotationType) != null;
    }

    /**
     * 检查当前状态。判定条件为 {@code getMergedAnnotation(annotationEnum) != null}。
     *
     * @param annotationEnum 注解枚举
     * @return 条件是否成立
     */
    public final boolean isMergedAnnotated(AnnotationEnum annotationEnum) {
        return getMergedAnnotation(annotationEnum) != null;
    }

    /**
     * 查找注解集合。相关处理委托给 {@code arrayCache.computeIfAbsent}。
     */
    public final AnnotationMeta[] findAnnotations() {
        return arrayCache.computeIfAbsent(FIND_KEY, k -> {
            List<? extends AnnotatedElement> elements = getAnnotatedElements();
            List<AnnotationMeta> metas = new ArrayList<>();
            for (int i = 0, size = elements.size(); i < size; i++) {
                AnnotatedElement element = elements.get(i);
                Annotation[] annotations = element.getAnnotations();
                for (Annotation annotation : annotations) {
                    metas.add(new AnnotationMeta(element, annotation, toolKit));
                }
            }
            if (metas.isEmpty()) {
                return EMPTY;
            }
            return metas.toArray(new AnnotationMeta[0]);
        });
    }

    /**
     * 查找注解。相关处理委托给 {@code cache.computeIfAbsent}。
     *
     * @param annotationType 注解类型
     */
    public final <A extends Annotation> AnnotationMeta<A> findAnnotation(Class<A> annotationType) {
        return cache.computeIfAbsent(new Key(annotationType, FIND_KEY), k -> {
                    List<? extends AnnotatedElement> elements = getAnnotatedElements();
                    for (int i = 0, size = elements.size(); i < size; i++) {
                        AnnotatedElement element = elements.get(i);
                        Annotation annotation = element.getDeclaredAnnotation(annotationType);
                        if (annotation != null) {
                            return Optional.of(new AnnotationMeta(element, annotation, toolKit));
                        }
                    }
                    return Optional.empty();
                })
                .orElse(null);
    }

    /**
     * 查找注解。相关处理委托给 {@code annotationEnum.type}。
     *
     * @param annotationEnum 注解枚举
     */
    public final AnnotationMeta findAnnotation(AnnotationEnum annotationEnum) {
        return annotationEnum.isPresent() ? findAnnotation(annotationEnum.type()) : null;
    }

    /**
     * 检查当前状态。判定条件为 {@code findAnnotation(annotationType) != null}。
     *
     * @param annotationType 注解类型
     * @return 条件是否成立
     */
    public final boolean isHierarchyAnnotated(Class<? extends Annotation> annotationType) {
        return findAnnotation(annotationType) != null;
    }

    /**
     * 检查当前状态。判定条件为 {@code findAnnotation(annotationEnum) != null}。
     *
     * @param annotationEnum 注解枚举
     * @return 条件是否成立
     */
    public final boolean isHierarchyAnnotated(AnnotationEnum annotationEnum) {
        return findAnnotation(annotationEnum) != null;
    }

    /**
     * 相关处理委托给 {@code cache.computeIfAbsent}。
     *
     * @param annotationType 注解类型
     */
    public final <A extends Annotation> AnnotationMeta<A> findMergedAnnotation(Class<A> annotationType) {
        return cache.computeIfAbsent(new Key(annotationType, FIND_MERGED_KEY), k -> {
                    List<? extends AnnotatedElement> elements = getAnnotatedElements();
                    for (int i = 0, size = elements.size(); i < size; i++) {
                        AnnotatedElement element = elements.get(i);
                        Annotation[] annotations = element.getDeclaredAnnotations();
                        for (Annotation annotation : annotations) {
                            if (annotation.annotationType() == annotationType) {
                                return Optional.of(new AnnotationMeta(element, annotation, toolKit));
                            }
                            Annotation metaAnnotation =
                                    annotation.annotationType().getAnnotation(annotationType);
                            if (metaAnnotation != null) {
                                return Optional.of(new AnnotationMeta(element, metaAnnotation, toolKit));
                            }
                        }
                    }
                    return Optional.empty();
                })
                .orElse(null);
    }

    /**
     * 相关处理委托给 {@code annotationEnum.type}。
     *
     * @param annotationEnum 注解枚举
     */
    public final AnnotationMeta findMergedAnnotation(AnnotationEnum annotationEnum) {
        return annotationEnum.isPresent() ? findMergedAnnotation(annotationEnum.type()) : null;
    }

    /**
     * 检查当前状态。判定条件为 {@code findMergedAnnotation(annotationType) != null}。
     *
     * @param annotationType 注解类型
     * @return 条件是否成立
     */
    public final boolean isMergedHierarchyAnnotated(Class<? extends Annotation> annotationType) {
        return findMergedAnnotation(annotationType) != null;
    }

    /**
     * 检查当前状态。判定条件为 {@code findMergedAnnotation(annotationEnum) != null}。
     *
     * @param annotationEnum 注解枚举
     * @return 条件是否成立
     */
    public final boolean isMergedHierarchyAnnotated(AnnotationEnum annotationEnum) {
        return findMergedAnnotation(annotationEnum) != null;
    }

    /**
     * 返回字段 {@code toolKit}。
     */
    public final RestToolKit getToolKit() {
        return toolKit;
    }

    /**
     * 结果取自 {@code Collections.singletonList(getAnnotatedElement())}。
     */
    public List<? extends AnnotatedElement> getAnnotatedElements() {
        return Collections.singletonList(getAnnotatedElement());
    }

    /**
     * 保存REST 请求到处理方法的映射所需的注解类型、类型。
     */
    private static final class Key {

        /** 注解类型。 */
        private final Class<? extends Annotation> annotationType;

        /** 类型。 */
        private final int type;

        /**
         * 构造时保存注解类型、类型。
         *
         * @param annotationType 注解类型
         * @param type 类型
         */
        Key(Class<? extends Annotation> annotationType, int type) {
            this.annotationType = annotationType;
            this.type = type;
        }

        /**
         * 返回对象的散列值，供哈希集合定位条目。
         */
        @Override
        public int hashCode() {
            return (annotationType.hashCode() << 2) + type;
        }

        /**
         * 按本类型的相等规则比较两个对象。
         *
         * @param obj 对象
         * @return 条件是否成立
         */
        @SuppressWarnings({"EqualsWhichDoesntCheckParameterClass", "EqualsDoesntCheckParameterClass"})
        @Override
        public boolean equals(Object obj) {
            Key other = (Key) obj;
            return annotationType == other.annotationType && type == other.type;
        }
    }

    /**
     * 实现 {@code getAnnotatedElement} 时返回 {@code AnnotatedElement} 类型的结果。
     */
    protected abstract AnnotatedElement getAnnotatedElement();
}
