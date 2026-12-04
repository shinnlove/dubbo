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
package org.apache.dubbo.test.check.registrycenter;

import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.Assert;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.common.utils.SystemPropertyConfigUtils;
import org.apache.dubbo.test.check.exception.DubboTestException;
import org.apache.dubbo.test.check.registrycenter.context.ZookeeperContext;
import org.apache.dubbo.test.check.registrycenter.context.ZookeeperWindowsContext;
import org.apache.dubbo.test.check.registrycenter.initializer.ConfigZookeeperInitializer;
import org.apache.dubbo.test.check.registrycenter.initializer.DownloadZookeeperInitializer;
import org.apache.dubbo.test.check.registrycenter.initializer.UnpackZookeeperInitializer;
import org.apache.dubbo.test.check.registrycenter.initializer.ZookeeperInitializer;
import org.apache.dubbo.test.check.registrycenter.processor.ResetZookeeperProcessor;
import org.apache.dubbo.test.check.registrycenter.processor.StartZookeeperUnixProcessor;
import org.apache.dubbo.test.check.registrycenter.processor.StartZookeeperWindowsProcessor;
import org.apache.dubbo.test.check.registrycenter.processor.StopZookeeperUnixProcessor;
import org.apache.dubbo.test.check.registrycenter.processor.StopZookeeperWindowsProcessor;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.apache.dubbo.common.constants.CommonConstants.SystemProperty.SYSTEM_JAVA_IO_TMPDIR;
import static org.apache.dubbo.common.constants.CommonConstants.SystemProperty.SYSTEM_OS_NAME;
import static org.apache.dubbo.common.constants.CommonConstants.SystemProperty.USER_HOME;

/**
 * 服务注册与发现中的 {@code ZookeeperRegistryCenter}。
 * 承接 {@link org.apache.dubbo.test.check.registrycenter.RegistryCenter} 的约定。
 * 主要处理入口为 {@code startup}。
 *
 * Build the registry center with embedded zookeeper, which is run by a new process.
 */
class ZookeeperRegistryCenter implements RegistryCenter {

    /**
     * 初始化 {@code ZookeeperRegistryCenter}。内部调用 {@link #put}。
     */
    public ZookeeperRegistryCenter() {
        this.initializers = new ArrayList<>();
        this.initializers.add(new DownloadZookeeperInitializer());
        this.initializers.add(new UnpackZookeeperInitializer());
        this.initializers.add(new ConfigZookeeperInitializer());
        // start processor
        this.put(OS.Unix, Command.Start, new StartZookeeperUnixProcessor());
        this.put(OS.Windows, Command.Start, new StartZookeeperWindowsProcessor());

        // reset processor
        Processor resetProcessor = new ResetZookeeperProcessor();
        this.put(OS.Unix, Command.Reset, resetProcessor);
        this.put(OS.Windows, Command.Reset, resetProcessor);

        // stop processor
        this.put(OS.Unix, Command.Stop, new StopZookeeperUnixProcessor());
        this.put(OS.Windows, Command.Stop, new StopZookeeperWindowsProcessor());

        // initialize the global context
        if (OS.Unix.equals(os)) {
            this.context = new ZookeeperContext();
        } else {
            this.context = new ZookeeperWindowsContext();
        }

        // initialize the context
        this.context.setUnpackedDirectory(UNPACKED_DIRECTORY);
        this.context.setSourceFile(TARGET_FILE_PATH);
    }

    /** 记录 ZookeeperRegistryCenter 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(ZookeeperRegistryCenter.class);

    /**
     * 字符串常量，取值为 {@code "embeddedZookeeperPath"}。
     *
     * The JVM arguments to set the embedded zookeeper directory.
     */
    private static final String CONFIG_EMBEDDED_ZOOKEEPER_DIRECTORY = "embeddedZookeeperPath";

    /**
     * 保存 {@link #getOS} 返回的值。
     *
     * The OS type.
     */
    private static OS os = getOS();

    /**
     * 由 构造函数 添加元素的{@code List<Initializer>}。
     *
     * All of {@link ZookeeperInitializer} instances.
     */
    private List<Initializer> initializers;

    /**
     * 上下文。
     *
     * The global context of zookeeper.
     */
    private ZookeeperContext context;

    /**
     * {@code processors}的索引，映射类型为 {@code Map<OS, Map<Command, Processor>>}。
     *
     * To store all processor instances.
     */
    private Map<OS, Map<Command, Processor>> processors = new HashMap<>();

    /**
     * 字符串常量，取值为 {@code "apache-zookeeper-bin"}。
     *
     * The default unpacked directory.
     */
    private static final String UNPACKED_DIRECTORY = "apache-zookeeper-bin";

    /**
     * The target name of zookeeper binary file.
     */
    private static final String TARGET_ZOOKEEPER_FILE_NAME = UNPACKED_DIRECTORY + ".tar.gz";

    /**
     * The path of target zookeeper binary file.
     */
    private static final Path TARGET_FILE_PATH = getTargetFilePath();

    /**
     * The {@link #INITIALIZED} for flagging the {@link #startup()} method is called or not.
     */
    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);

    /**
     * {@code StringUtils.isNotEmpty(directory)} 成立时返回 {@code directory}。
     * 相关处理委托给 {@code SystemPropertyConfigUtils.getSystemProperty}。
     *
     * Returns the directory to store zookeeper binary archive.
     * <p>The priorities to obtain the directory are as follows:</p>
     * <p>1. Use System.getProperty({@link #CONFIG_EMBEDDED_ZOOKEEPER_DIRECTORY}) if not null or empty</p>
     * <p>2. Use System.getProperty(user.home) if not null or empty</p>
     * <p>3. Use System.getProperty(java.io.tmpdir)</p>
     */
    private static String getEmbeddedZookeeperDirectory() {
        String directory;
        // Use System.getProperty({@link #CONFIG_EMBEDDED_ZOOKEEPER_DIRECTORY})
        directory = System.getProperty(CONFIG_EMBEDDED_ZOOKEEPER_DIRECTORY);
        logger.info(String.format("The customized directory is %s to store zookeeper binary archive.", directory));
        if (StringUtils.isNotEmpty(directory)) {
            return directory;
        }
        // Use System.getProperty(user.home)
        logger.info(String.format("The user home is %s to store zookeeper binary archive.", directory));
        directory = SystemPropertyConfigUtils.getSystemProperty(USER_HOME);
        logger.info(String.format("user.home is %s", directory));
        if (StringUtils.isEmpty(directory)) {
            // Use default temporary directory
            directory = SystemPropertyConfigUtils.getSystemProperty(SYSTEM_JAVA_IO_TMPDIR);
            logger.info(String.format("The temporary directory is %s to store zookeeper binary archive.", directory));
        }
        Assert.notEmptyString(directory, "The directory to store zookeeper binary archive cannot be null or empty.");
        return directory + File.separator + ".tmp" + File.separator + "zookeeper";
    }

    /**
     * 读取目标文件路径。内部调用 {@link #getEmbeddedZookeeperDirectory}。
     *
     * Returns the target file path.
     *
     * @return 目标文件路径
     */
    private static Path getTargetFilePath() {
        String zookeeperDirectory = getEmbeddedZookeeperDirectory();
        Path targetFilePath = Paths.get(zookeeperDirectory, TARGET_ZOOKEEPER_FILE_NAME);
        logger.info("Target file's absolute directory: " + targetFilePath);
        return targetFilePath;
    }

    /**
     * 相关处理委托给 {@code SystemPropertyConfigUtils.getSystemProperty}。
     *
     * Returns the Operating System.
     */
    private static OS getOS() {
        String osName =
                SystemPropertyConfigUtils.getSystemProperty(SYSTEM_OS_NAME).toLowerCase();
        OS os = OS.Unix;
        if (osName.contains("windows")) {
            os = OS.Windows;
        }
        return os;
    }

    /**
     * 通过 {@code this.processors} 记录键值映射。
     *
     * Store all initialized processor instances.
     *
     * @param os        the {@link OS} type.
     * @param command   the {@link Command} to execute.
     * @param processor the {@link Processor} to run.
     */
    private void put(OS os, Command command, Processor processor) {
        Map<Command, Processor> commandProcessorMap = this.processors.get(os);
        if (commandProcessorMap == null) {
            commandProcessorMap = new HashMap<>();
            this.processors.put(os, commandProcessorMap);
        }
        commandProcessorMap.put(command, processor);
    }

    /**
     * 返回路径中使用 {@code processor} 作为结果。
     *
     * Gets the {@link Processor} with the given {@link OS} type and {@link Command}.
     *
     * @param os      the {@link OS} type.
     * @param command the {@link Command} to execute.
     * @return the {@link Processor} to run.
     */
    private Processor get(OS os, Command command) {
        Map<Command, Processor> commandProcessorMap = this.processors.get(os);
        Objects.requireNonNull(commandProcessorMap, "The command with the OS cannot be null");
        Processor processor = commandProcessorMap.get(command);
        Objects.requireNonNull(processor, "The processor cannot be null");
        return processor;
    }

    /**
     * 相关处理委托给 {@code INITIALIZED.set}。
     *
     * {@inheritDoc}
     *
     * @see org.apache.dubbo.test.check.registrycenter.RegistryCenter#startup
     */
    @Override
    public void startup() throws DubboTestException {
        if (!INITIALIZED.get()) {
            // global look, make sure only one thread can initialize the zookeeper instances.
            synchronized (ZookeeperRegistryCenter.class) {
                if (!INITIALIZED.get()) {
                    for (Initializer initializer : this.initializers) {
                        initializer.initialize(this.context);
                    }
                    // add shutdown hook
                    Runtime.getRuntime().addShutdownHook(new Thread(() -> shutdown()));
                    INITIALIZED.set(true);
                }
            }
        }
        this.get(os, Command.Start).process(this.context);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code this.get(os, Command.Reset).process(this.context)}。
     *
     * {@inheritDoc}
     *
     * @see org.apache.dubbo.test.check.registrycenter.RegistryCenter#reset
     */
    @Override
    public void reset() throws DubboTestException {
        this.get(os, Command.Reset).process(this.context);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code this.get(os, Command.Stop).process(this.context)}。
     *
     * {@inheritDoc}
     *
     * @see org.apache.dubbo.test.check.registrycenter.RegistryCenter#shutdown
     */
    @Override
    public void shutdown() throws DubboTestException {
        this.get(os, Command.Stop).process(this.context);
    }

    /**
     * 服务注册与发现使用的枚举。
     *
     * The type of OS.
     */
    enum OS {
        Windows,
        Unix
    }

    /**
     * 服务注册与发现使用的枚举。
     *
     * The commands to support the zookeeper.
     */
    enum Command {
        Start,
        Reset,
        Stop
    }
}
