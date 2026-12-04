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
import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;

/**
 * 保存预编译元数据所需的{@code workingDirectory}、命令、{@code process}。
 * 相关操作从 {@code handleSigInt} 进入。
 *
 * Utility used to run a process.
 */
public class RunProcess {

	/** {@code JUST_ENDED_LIMIT}的取值为 {@code 500}。 */
	private static final long JUST_ENDED_LIMIT = 500;

	private final File workingDirectory;

	/** 命令。 */
	private final String[] command;

	/** 保存 {@link #getRunningProcess} 返回的值。 */
	private volatile Process process;

	private volatile long endTime;

	/**
	 * 沿用本类的构造流程，以 {@code null, command} 作为委托参数。
	 *
	 * Creates new {@link RunProcess} instance for the specified command.
	 * @param command the program to execute and its arguments
	 */
	public RunProcess(String... command) {
		this(null, command);
	}

	/**
	 * 构造时保存{@code workingDirectory}、命令。
	 *
	 * Creates new {@link RunProcess} instance for the specified working directory and
	 * command.
	 * @param workingDirectory the working directory of the child process or {@code null}
	 * to run in the working directory of the current Java process
	 * @param command the program to execute and its arguments
	 */
	public RunProcess(File workingDirectory, String... command) {
		this.workingDirectory = workingDirectory;
		this.command = command;
	}

	/**
	 * 结果取自 {@code run(waitForProcess, Arrays.asList(args), Collections.emptyMap())}。
	 *
	 * @param args 实参数组
	 */
	public int run(boolean waitForProcess, String... args) throws IOException {
		return run(waitForProcess, Arrays.asList(args), Collections.emptyMap());
	}

	/**
	 * 相关处理委托给 {@code builder.directory}。
	 *
	 * @param args 实参数组
	 */
	public int run(boolean waitForProcess, Collection<String> args, Map<String, String> environmentVariables)
			throws IOException {
		ProcessBuilder builder = new ProcessBuilder(this.command);
		builder.directory(this.workingDirectory);
		builder.command().addAll(args);
		builder.environment().putAll(environmentVariables);
		builder.redirectErrorStream(true);
		builder.inheritIO();
		try {
			Process process = builder.start();
			this.process = process;
			if (waitForProcess) {
				try {
					return process.waitFor();
				}
				catch (InterruptedException ex) {
					Thread.currentThread().interrupt();
					return 1;
				}
			}
			return 5;
		}
		finally {
			if (waitForProcess) {
				this.endTime = System.currentTimeMillis();
				this.process = null;
			}
		}
	}

	/**
	 * 返回字段 {@code process}。
	 *
	 * Return the running process.
	 * @return the process or {@code null}
	 */
	public Process getRunningProcess() {
		return this.process;
	}

	/**
	 * {@code allowChildToHandleSigInt()} 成立时返回 {@code true}。
	 * 内部调用 {@link #allowChildToHandleSigInt}。
	 *
	 * Return if the process was stopped.
	 * @return {@code true} if stopped
	 */
	public boolean handleSigInt() {
		if (allowChildToHandleSigInt()) {
			return true;
		}
		return doKill();
	}

	/**
	 * {@code process}为空时返回 {@code true}。相关处理委托给 {@code process.isAlive}。
	 *
	 * @return 条件是否成立
	 */
	private boolean allowChildToHandleSigInt() {
		Process process = this.process;
		if (process == null) {
			return true;
		}
		long end = System.currentTimeMillis() + 5000;
		while (System.currentTimeMillis() < end) {
			if (!process.isAlive()) {
				return true;
			}
			try {
				Thread.sleep(500);
			}
			catch (InterruptedException ex) {
				Thread.currentThread().interrupt();
				return false;
			}
		}
		return false;
	}

	/**
	 * 将处理委托给下层对象。具体调用 {@code doKill()}。
	 *
	 * Kill this process.
	 */
	public void kill() {
		doKill();
	}

	/**
	 * 执行期间释放 {@code process}。
	 *
	 * @return 条件是否成立
	 */
	private boolean doKill() {
		// destroy the running process
		Process process = this.process;
		if (process != null) {
			try {
				process.destroy();
				process.waitFor();
				this.process = null;
				return true;
			}
			catch (InterruptedException ex) {
				Thread.currentThread().interrupt();
			}
		}
		return false;
	}

	/**
	 * 检查当前状态。
	 * 判定条件为 {@code System.currentTimeMillis() < (this.endTime + JUST_ENDED_LIMIT)}。
	 *
	 * @return 条件是否成立
	 */
	public boolean hasJustEnded() {
		return System.currentTimeMillis() < (this.endTime + JUST_ENDED_LIMIT);
	}

}
