/*
 * Copyright 2012-2019 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.dubbo.maven.plugin.aot;

import org.apache.maven.plugins.annotations.Parameter;

/**
 * 保存预编译元数据所需的分组标识、{@code artifactId}、{@code classifier}。
 *
 * A model for a dependency to include or exclude.
 */
abstract class FilterableDependency {

	/**
	 * 分组标识。由 {@link #setGroupId} 更新，{@link #getGroupId} 读取。
	 *
	 * The groupId of the artifact to exclude.
	 */
	@Parameter(required = true)
	private String groupId;

	/**
	 * 由 {@link #setArtifactId} 更新，{@link #getArtifactId} 读取。
	 *
	 * The artifactId of the artifact to exclude.
	 */
	@Parameter(required = true)
	private String artifactId;

	/**
	 * 由 {@link #setClassifier} 更新，{@link #getClassifier} 读取。
	 *
	 * The classifier of the artifact to exclude.
	 */
	@Parameter
	private String classifier;

	/**
	 * 读取分组标识。
	 *
	 * @return 分组标识
	 */
	String getGroupId() {
		return this.groupId;
	}

	/**
	 * 设置分组标识。
	 *
	 * @param groupId 分组标识
	 */
	void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	/**
	 * 返回字段 {@code artifactId}。
	 */
	String getArtifactId() {
		return this.artifactId;
	}

	/**
	 * 将 {@code artifactId} 保存到字段 {@code artifactId}。
	 */
	void setArtifactId(String artifactId) {
		this.artifactId = artifactId;
	}

	/**
	 * 返回字段 {@code classifier}。
	 */
	String getClassifier() {
		return this.classifier;
	}

	/**
	 * 将 {@code classifier} 保存到字段 {@code classifier}。
	 */
	void setClassifier(String classifier) {
		this.classifier = classifier;
	}

}
