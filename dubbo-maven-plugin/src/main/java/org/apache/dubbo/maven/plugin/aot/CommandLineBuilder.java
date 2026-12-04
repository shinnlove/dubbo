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

import java.io.File;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 预编译元数据中的构建器。处理入口为 {@code build}。
 *
 * Helper class to build the command-line arguments of a java process.
 */
final class CommandLineBuilder {

	/** 选项。 */
	private final List<String> options = new ArrayList<>();

	/** 在 {@link #withClasspath} 中通过 {@code addAll} 访问的 {@code List}。 */
	private final List<URL> classpathElements = new ArrayList<>();

	/** 主入口类。 */
	private final String mainClass;

	/** 实参数组。 */
	private final List<String> arguments = new ArrayList<>();

	/**
	 * 构造时保存主入口类。
	 *
	 * @param mainClass 主入口类
	 */
	private CommandLineBuilder(String mainClass) {
		this.mainClass = mainClass;
	}

	/**
	 * 新建并返回 {@code CommandLineBuilder}。
	 *
	 * @param mainClass 主入口类
	 */
	static CommandLineBuilder forMainClass(String mainClass) {
		return new CommandLineBuilder(mainClass);
	}

	/**
	 * 相关处理委托给 {@code this.options.addAll}。
	 */
	CommandLineBuilder withJvmArguments(String... jvmArguments) {
		if (jvmArguments != null) {
			this.options.addAll(Arrays.stream(jvmArguments).filter(Objects::nonNull).collect(Collectors.toList()));
		}
		return this;
	}

	/**
	 * 相关处理委托给 {@code systemProperties.entrySet}。
	 *
	 * @param systemProperties 系统属性集合
	 */
	CommandLineBuilder withSystemProperties(Map<String, String> systemProperties) {
		if (systemProperties != null) {
			systemProperties.entrySet().stream().map((e) -> SystemPropertyFormatter.format(e.getKey(), e.getValue()))
					.forEach(this.options::add);
		}
		return this;
	}

	/**
	 * 相关处理委托给 {@code this.classpathElements.addAll}。
	 */
	CommandLineBuilder withClasspath(URL... elements) {
		this.classpathElements.addAll(Arrays.asList(elements));
		return this;
	}

	/**
	 * 相关处理委托给 {@code this.arguments.addAll}。
	 *
	 * @param arguments 实参数组
	 */
	CommandLineBuilder withArguments(String... arguments) {
		if (arguments != null) {
			this.arguments.addAll(Arrays.stream(arguments).filter(Objects::nonNull).collect(Collectors.toList()));
		}
		return this;
	}

	/**
	 * 相关处理委托给 {@code commandLine.addAll}。
	 */
	List<String> build() {
		List<String> commandLine = new ArrayList<>();
		if (!this.options.isEmpty()) {
			commandLine.addAll(this.options);
		}
		if (!this.classpathElements.isEmpty()) {
			commandLine.add("-cp");
			commandLine.add(ClasspathBuilder.build(this.classpathElements));
		}
		commandLine.add(this.mainClass);
		if (!this.arguments.isEmpty()) {
			commandLine.addAll(this.arguments);
		}
		return commandLine;
	}

	/**
	 * 预编译元数据中的构建器。处理入口为 {@code build}。
	 */
	static class ClasspathBuilder {

		/**
		 * 其中转换为文件的步骤交给 {@link #toFile}。
		 */
		static String build(List<URL> classpathElements) {
			StringBuilder classpath = new StringBuilder();
			for (URL element : classpathElements) {
				if (classpath.length() > 0) {
					classpath.append(File.pathSeparator);
				}
				classpath.append(toFile(element));
			}
			return classpath.toString();
		}

		/**
		 * 转换为文件。相关处理委托给 {@code element.toURI}。
		 */
		private static File toFile(URL element) {
			try {
				return new File(element.toURI());
			}
			catch (URISyntaxException ex) {
				throw new IllegalArgumentException(ex);
			}
		}

	}

	/**
	 * 预编译元数据中的 {@code SystemPropertyFormatter}。可从 {@code format} 查看具体处理。
	 *
	 * Format System properties.
	 */
	private static class SystemPropertyFormatter {

		/**
		 * 键为空时返回 {@code ""}。
		 *
		 * @param key 键
		 * @param value 值
		 */
		static String format(String key, String value) {
			if (key == null) {
				return "";
			}
			if (value == null || value.isEmpty()) {
				return String.format("-D%s", key);
			}
			return String.format("-D%s=\"%s\"", key, value);
		}

	}

}
