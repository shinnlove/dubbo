/*
 * Copyright 2012-2022 the original author or authors.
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

import org.apache.maven.model.Plugin;
import org.apache.maven.project.MavenProject;
import org.codehaus.plexus.util.xml.Xpp3Dom;

import java.util.Arrays;

/**
 * 保存预编译元数据所需的{@code project}。
 *
 * Provides access to the Maven Java Compiler plugin configuration.
 */
class JavaCompilerPluginConfiguration {

	/** 在 {@link #getConfigurationValue} 中通过 {@code getPlugin} 访问的 {@code MavenProject}。 */
	private final MavenProject project;

	/**
	 * 构造时保存{@code project}。
	 */
	JavaCompilerPluginConfiguration(MavenProject project) {
		this.project = project;
	}

	/**
	 * 其中读取配置值的步骤交给 {@link #getConfigurationValue}。
	 */
	String getSourceMajorVersion() {
		String version = getConfigurationValue("source");

		if (version == null) {
			version = getPropertyValue("maven.compiler.source");
		}

		return majorVersionFor(version);
	}

	/**
	 * 其中读取配置值的步骤交给 {@link #getConfigurationValue}。
	 */
	String getTargetMajorVersion() {
		String version = getConfigurationValue("target");

		if (version == null) {
			version = getPropertyValue("maven.compiler.target");
		}

		return majorVersionFor(version);
	}

	/**
	 * 其中读取配置值的步骤交给 {@link #getConfigurationValue}。
	 */
	String getReleaseVersion() {
		String version = getConfigurationValue("release");

		if (version == null) {
			version = getPropertyValue("maven.compiler.release");
		}

		return majorVersionFor(version);
	}

	/**
	 * 读取配置值。其中读取节点值的步骤交给 {@link #getNodeValue}。
	 *
	 * @param propertyName 属性名称
	 * @return 配置值
	 */
	private String getConfigurationValue(String propertyName) {
		Plugin plugin = this.project.getPlugin("org.apache.maven.plugins:maven-compiler-plugin");
		if (plugin != null) {
			Object pluginConfiguration = plugin.getConfiguration();
			if (pluginConfiguration instanceof Xpp3Dom) {
				return getNodeValue((Xpp3Dom)pluginConfiguration, propertyName);
			}
		}
		return null;
	}

	/**
	 * 读取属性值。
	 * {@code this.project.getProperties().containsKey(propertyName)} 成立时返回 {@code this.project.getProperties().get(propertyName).toString()}。
	 *
	 * @param propertyName 属性名称
	 * @return 属性值
	 */
	private String getPropertyValue(String propertyName) {
		if (this.project.getProperties().containsKey(propertyName)) {
			return this.project.getProperties().get(propertyName).toString();
		}
		return null;
	}

	/**
	 * 读取节点值。子级节点为空时返回 {@code null}。
	 *
	 * @param childNames 子级名称集合
	 * @return 节点值
	 */
	private String getNodeValue(Xpp3Dom dom, String... childNames) {
		Xpp3Dom childNode = dom.getChild(childNames[0]);

		if (childNode == null) {
			return null;
		}

		if (childNames.length > 1) {
			return getNodeValue(childNode, Arrays.copyOfRange(childNames, 1, childNames.length));
		}

		return childNode.getValue();
	}

	/**
	 * {@code version != null && version.startsWith("1.")} 成立时返回 {@code version.substring("1.".length())}。
	 * 相关处理委托给 {@code version.startsWith}。
	 *
	 * @param version 版本
	 */
	private String majorVersionFor(String version) {
		if (version != null && version.startsWith("1.")) {
			return version.substring("1.".length());
		}
		return version;
	}

}
