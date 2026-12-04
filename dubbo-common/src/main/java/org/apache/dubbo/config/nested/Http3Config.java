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
package org.apache.dubbo.config.nested;

import org.apache.dubbo.config.support.Parameter;

import java.io.Serializable;

/**
 * Dubbo 配置中的 {@code Http3Config}。承接 {@code Serializable} 的约定。
 */
public class Http3Config implements Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -4443828713331129834L;

    public static final int DEFAULT_INITIAL_MAX_DATA = 8_388_608;
    public static final int DEFAULT_INITIAL_MAX_STREAM_DATA_BIDI_LOCAL = 1_048_576;
    public static final int DEFAULT_INITIAL_MAX_STREAM_DATA_BIDI_REMOTE = 1_048_576;
    public static final int DEFAULT_INITIAL_MAX_STREAM_DATA_UNI = 1_048_576;
    public static final long DEFAULT_INITIAL_MAX_STREAMS_BIDI = 1_073_741_824;
    public static final long DEFAULT_INITIAL_MAX_STREAMS_UNI = 1_073_741_824;

    /**
     * 启用标志。由 {@link #setEnabled} 更新，{@link #getEnabled} 读取。
     *
     * Whether to enable HTTP/3 support
     * <p>The default value is false.
     */
    private Boolean enabled;

    /**
     * 由 {@link #setNegotiation} 更新，{@link #getNegotiation} 读取。
     *
     * Whether to enable HTTP/3 negotiation
     * If set to false, HTTP/2 alt-svc negotiation will be skipped, enabling HTTP/3 but disabling HTTP/2 on the consumer side.
     * <p>The default value is true.
     */
    private Boolean negotiation;

    /**
     * 初始最大值数据。由 {@link #setInitialMaxData} 更新，{@link #getInitialMaxData} 读取。
     *
     * See <a href="https://docs.rs/quiche/0.6.0/quiche/struct.Config.html#method.set_initial_max_data">set_initial_max_data</a>.
     * <p>The default value is 8MiB.
     */
    private Integer initialMaxData;

    /**
     * 由 {@link #setRecvQueueLen} 更新，{@link #getRecvQueueLen} 读取。
     *
     * If configured this will enable <a href="https://tools.ietf.org/html/draft-ietf-quic-datagram-01">Datagram support.</a>
     */
    private Integer recvQueueLen;

    /**
     * 由 {@link #setSendQueueLen} 更新，{@link #getSendQueueLen} 读取。
     *
     * If configured this will enable <a href="https://tools.ietf.org/html/draft-ietf-quic-datagram-01">Datagram support.</a>
     */
    private Integer sendQueueLen;

    /**
     * 由 {@link #setInitialMaxStreamDataBidiLocal} 更新，{@link #getInitialMaxStreamDataBidiLocal} 读取。
     *
     * See
     * <a href="https://docs.rs/quiche/0.6.0/quiche/struct.Config.html#method.set_initial_max_stream_data_bidi_local">set_initial_max_stream_data_bidi_local</a>.
     * <p>The default value is 1MiB.
     */
    private Integer initialMaxStreamDataBidiLocal;

    /**
     * 由 {@link #setInitialMaxStreamDataBidiRemote} 更新，{@link #getInitialMaxStreamDataBidiRemote} 读取。
     *
     * See
     * <a href="https://docs.rs/quiche/0.6.0/quiche/struct.Config.html#method.set_initial_max_stream_data_bidi_remote">set_initial_max_stream_data_bidi_remote</a>.
     * <p>The default value is 1MiB.
     */
    private Integer initialMaxStreamDataBidiRemote;

    /**
     * 由 {@link #setInitialMaxStreamDataUni} 更新，{@link #getInitialMaxStreamDataUni} 读取。
     *
     * See
     * <a href="https://docs.rs/quiche/0.6.0/quiche/struct.Config.html#method.set_initial_max_stream_data_uni">set_initial_max_stream_data_uni</a>.
     * <p>The default value is 0.
     */
    private Integer initialMaxStreamDataUni;

    /**
     * 由 {@link #setInitialMaxStreamsBidi} 更新，{@link #getInitialMaxStreamsBidi} 读取。
     *
     * See
     * <a href="https://docs.rs/quiche/0.6.0/quiche/struct.Config.html#method.set_initial_max_streams_bidi">set_initial_max_streams_bidi</a>.
     * <p>The default value is 1B(2^30).
     */
    private Long initialMaxStreamsBidi;

    /**
     * 由 {@link #setInitialMaxStreamsUni} 更新，{@link #getInitialMaxStreamsUni} 读取。
     *
     * See
     * <a href="https://docs.rs/quiche/0.6.0/quiche/struct.Config.html#method.set_initial_max_streams_uni">set_initial_max_streams_uni</a>.
     * <p>
     * <p>The default value is 1B(2^30).
     */
    private Long initialMaxStreamsUni;

    /**
     * 由 {@link #setMaxAckDelayExponent} 更新，{@link #getMaxAckDelayExponent} 读取。
     *
     * See
     * <a href="https://docs.rs/quiche/0.6.0/quiche/struct.Config.html#method.set_ack_delay_exponent">set_ack_delay_exponent</a>.
     * <p>The default value is 3.
     */
    private Integer maxAckDelayExponent;

    /**
     * 由 {@link #setMaxAckDelay} 更新，{@link #getMaxAckDelay} 读取。
     *
     * See
     * <a href="https://docs.rs/quiche/0.6.0/quiche/struct.Config.html#method.set_max_ack_delay">set_max_ack_delay</a>.
     * <p>The default value is 25 milliseconds.
     */
    private Integer maxAckDelay;

    /**
     * 由 {@link #setDisableActiveMigration} 更新，{@link #getDisableActiveMigration} 读取。
     *
     * See
     * <a href="https://docs.rs/quiche/0.6.0/quiche/struct.Config.html#method.set_disable_active_migration">set_disable_active_migration</a>.
     * <p>The default value is {@code false}.
     */
    private Boolean disableActiveMigration;

    /**
     * 由 {@link #setEnableHystart} 更新，{@link #getEnableHystart} 读取。
     *
     * See
     * <a href="https://docs.rs/quiche/0.6.0/quiche/struct.Config.html#method.enable_hystart">enable_hystart</a>.
     * <p>The default value is {@code true}.
     */
    private Boolean enableHystart;

    /**
     * 由 {@link #setCcAlgorithm} 更新，{@link #getCcAlgorithm} 读取。
     *
     * Sets the congestion control algorithm to use.
     * <p>Supported algorithms are {@code "RENO"} or {@code "CUBIC"} or {@code "BBR"}.
     * <p>The default value is {@code "CUBIC"}.
     */
    private String ccAlgorithm;

    /**
     * 读取启用标志。
     *
     * @return 启用标志
     */
    public Boolean getEnabled() {
        return enabled;
    }

    /**
     * 设置启用标志。
     *
     * @param enabled 启用标志
     */
    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * 返回字段 {@code negotiation}。
     *
     * @return 布尔结果
     */
    public Boolean getNegotiation() {
        return negotiation;
    }

    /**
     * 将 {@code negotiation} 保存到字段 {@code negotiation}。
     */
    public void setNegotiation(Boolean negotiation) {
        this.negotiation = negotiation;
    }

    /**
     * 读取初始最大值数据。
     *
     * @return 初始最大值数据
     */
    public Integer getInitialMaxData() {
        return initialMaxData;
    }

    /**
     * 返回路径中使用 {@code initialMaxData == null ? DEFAULT_INITIAL_MAX_DATA : initialMaxData} 作为结果。
     */
    @Parameter(excluded = true)
    public int getInitialMaxDataOrDefault() {
        return initialMaxData == null ? DEFAULT_INITIAL_MAX_DATA : initialMaxData;
    }

    /**
     * 设置初始最大值数据。
     *
     * @param initialMaxData 初始最大值数据
     */
    public void setInitialMaxData(Integer initialMaxData) {
        this.initialMaxData = initialMaxData;
    }

    /**
     * 返回字段 {@code recvQueueLen}。
     */
    public Integer getRecvQueueLen() {
        return recvQueueLen;
    }

    /**
     * 将 {@code recvQueueLen} 保存到字段 {@code recvQueueLen}。
     */
    public void setRecvQueueLen(Integer recvQueueLen) {
        this.recvQueueLen = recvQueueLen;
    }

    /**
     * 返回字段 {@code sendQueueLen}。
     */
    public Integer getSendQueueLen() {
        return sendQueueLen;
    }

    /**
     * 将 {@code sendQueueLen} 保存到字段 {@code sendQueueLen}。
     */
    public void setSendQueueLen(Integer sendQueueLen) {
        this.sendQueueLen = sendQueueLen;
    }

    /**
     * 返回字段 {@code initialMaxStreamDataBidiLocal}。
     */
    public Integer getInitialMaxStreamDataBidiLocal() {
        return initialMaxStreamDataBidiLocal;
    }

    @Parameter(excluded = true)
    public int getInitialMaxStreamDataBidiLocalOrDefault() {
        return initialMaxStreamDataBidiLocal == null
                ? DEFAULT_INITIAL_MAX_STREAM_DATA_BIDI_LOCAL
                : initialMaxStreamDataBidiLocal;
    }

    /**
     * 将 {@code initialMaxStreamDataBidiLocal} 保存到字段 {@code initialMaxStreamDataBidiLocal}。
     */
    public void setInitialMaxStreamDataBidiLocal(Integer initialMaxStreamDataBidiLocal) {
        this.initialMaxStreamDataBidiLocal = initialMaxStreamDataBidiLocal;
    }

    /**
     * 返回字段 {@code initialMaxStreamDataBidiRemote}。
     */
    public Integer getInitialMaxStreamDataBidiRemote() {
        return initialMaxStreamDataBidiRemote;
    }

    @Parameter(excluded = true)
    public int getInitialMaxStreamDataBidiRemoteOrDefault() {
        return initialMaxStreamDataBidiRemote == null
                ? DEFAULT_INITIAL_MAX_STREAM_DATA_BIDI_REMOTE
                : initialMaxStreamDataBidiRemote;
    }

    /**
     * 将 {@code initialMaxStreamDataBidiRemote} 保存到字段 {@code initialMaxStreamDataBidiRemote}。
     */
    public void setInitialMaxStreamDataBidiRemote(Integer initialMaxStreamDataBidiRemote) {
        this.initialMaxStreamDataBidiRemote = initialMaxStreamDataBidiRemote;
    }

    /**
     * 返回字段 {@code initialMaxStreamDataUni}。
     */
    public Integer getInitialMaxStreamDataUni() {
        return initialMaxStreamDataUni;
    }

    @Parameter(excluded = true)
    public int getInitialMaxStreamDataUniOrDefault() {
        return initialMaxStreamDataUni == null ? DEFAULT_INITIAL_MAX_STREAM_DATA_UNI : initialMaxStreamDataUni;
    }

    /**
     * 将 {@code initialMaxStreamDataUni} 保存到字段 {@code initialMaxStreamDataUni}。
     */
    public void setInitialMaxStreamDataUni(Integer initialMaxStreamDataUni) {
        this.initialMaxStreamDataUni = initialMaxStreamDataUni;
    }

    /**
     * 返回字段 {@code initialMaxStreamsBidi}。
     */
    public Long getInitialMaxStreamsBidi() {
        return initialMaxStreamsBidi;
    }

    @Parameter(excluded = true)
    public long getInitialMaxStreamsBidiOrDefault() {
        return initialMaxStreamsBidi == null ? DEFAULT_INITIAL_MAX_STREAMS_BIDI : initialMaxStreamsBidi;
    }

    /**
     * 将 {@code initialMaxStreamsBidi} 保存到字段 {@code initialMaxStreamsBidi}。
     */
    public void setInitialMaxStreamsBidi(Long initialMaxStreamsBidi) {
        this.initialMaxStreamsBidi = initialMaxStreamsBidi;
    }

    /**
     * 返回字段 {@code initialMaxStreamsUni}。
     */
    public Long getInitialMaxStreamsUni() {
        return initialMaxStreamsUni;
    }

    @Parameter(excluded = true)
    public long getInitialMaxStreamsUniOrDefault() {
        return initialMaxStreamsUni == null ? DEFAULT_INITIAL_MAX_STREAMS_UNI : initialMaxStreamsUni;
    }

    /**
     * 将 {@code initialMaxStreamsUni} 保存到字段 {@code initialMaxStreamsUni}。
     */
    public void setInitialMaxStreamsUni(Long initialMaxStreamsUni) {
        this.initialMaxStreamsUni = initialMaxStreamsUni;
    }

    /**
     * 返回字段 {@code maxAckDelayExponent}。
     */
    public Integer getMaxAckDelayExponent() {
        return maxAckDelayExponent;
    }

    /**
     * 将 {@code maxAckDelayExponent} 保存到字段 {@code maxAckDelayExponent}。
     */
    public void setMaxAckDelayExponent(Integer maxAckDelayExponent) {
        this.maxAckDelayExponent = maxAckDelayExponent;
    }

    /**
     * 返回字段 {@code maxAckDelay}。
     */
    public Integer getMaxAckDelay() {
        return maxAckDelay;
    }

    /**
     * 将 {@code maxAckDelay} 保存到字段 {@code maxAckDelay}。
     */
    public void setMaxAckDelay(Integer maxAckDelay) {
        this.maxAckDelay = maxAckDelay;
    }

    /**
     * 返回字段 {@code disableActiveMigration}。
     *
     * @return 布尔结果
     */
    public Boolean getDisableActiveMigration() {
        return disableActiveMigration;
    }

    /**
     * 将 {@code disableActiveMigration} 保存到字段 {@code disableActiveMigration}。
     */
    public void setDisableActiveMigration(Boolean disableActiveMigration) {
        this.disableActiveMigration = disableActiveMigration;
    }

    /**
     * 返回字段 {@code enableHystart}。
     *
     * @return 布尔结果
     */
    public Boolean getEnableHystart() {
        return enableHystart;
    }

    /**
     * 将 {@code enableHystart} 保存到字段 {@code enableHystart}。
     */
    public void setEnableHystart(Boolean enableHystart) {
        this.enableHystart = enableHystart;
    }

    /**
     * 返回字段 {@code ccAlgorithm}。
     */
    public String getCcAlgorithm() {
        return ccAlgorithm;
    }

    /**
     * 将 {@code ccAlgorithm} 保存到字段 {@code ccAlgorithm}。
     */
    public void setCcAlgorithm(String ccAlgorithm) {
        this.ccAlgorithm = ccAlgorithm;
    }
}
