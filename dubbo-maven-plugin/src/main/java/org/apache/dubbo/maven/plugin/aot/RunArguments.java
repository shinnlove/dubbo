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

import org.codehaus.plexus.util.cli.CommandLineUtils;

import java.util.Arrays;
import java.util.Deque;
import java.util.LinkedList;
import java.util.Objects;

/**
 * 保存预编译元数据所需的实参数组。相关操作从 {@code parseArgs} 进入。
 *
 * Parse and expose arguments specified in a single string.
 */
class RunArguments {

	private static final String[] NO_ARGS = {};

	/** 实参数组。保存 {@link #getArgs} 返回的值。 */
	private final Deque<String> args = new LinkedList<>();

	/**
	 * 沿用本类的构造流程，以 {@code parseArgs(arguments)} 作为委托参数。
	 *
	 * @param arguments 实参数组
	 */
	RunArguments(String arguments) {
		this(parseArgs(arguments));
	}

	/**
	 * 使用实参数组 创建 {@code RunArguments}。
	 *
	 * @param args 实参数组
	 */
	RunArguments(String[] args) {
		if (args != null) {
			Arrays.stream(args).filter(Objects::nonNull).forEach(this.args::add);
		}
	}

	/**
	 * 读取实参数组。
	 *
	 * @return 实参数组
	 */
	Deque<String> getArgs() {
		return this.args;
	}

	/**
	 * 结果取自 {@code this.args.toArray(new String[0])}。
	 */
	String[] asArray() {
		return this.args.toArray(new String[0]);
	}

	/**
	 * 解析实参数组。
	 * {@code arguments == null || arguments.trim().isEmpty()} 成立时返回 {@code NO_ARGS}。
	 *
	 * @param arguments 实参数组
	 */
	private static String[] parseArgs(String arguments) {
		if (arguments == null || arguments.trim().isEmpty()) {
			return NO_ARGS;
		}
		try {
			arguments = arguments.replace('\n', ' ').replace('\t', ' ');
			return CommandLineUtils.translateCommandline(arguments);
		}
		catch (Exception ex) {
			throw new IllegalArgumentException("Failed to parse arguments [" + arguments + "]", ex);
		}
	}

}
