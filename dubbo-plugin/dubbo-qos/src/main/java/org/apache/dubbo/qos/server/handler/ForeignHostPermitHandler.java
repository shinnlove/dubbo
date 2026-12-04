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
package org.apache.dubbo.qos.server.handler;

import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.qos.api.QosConfiguration;
import org.apache.dubbo.qos.common.QosConstants;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.function.Predicate;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerAdapter;
import io.netty.channel.ChannelHandlerContext;

/**
 * QoS 管理命令中的处理器。承接 {@code ChannelHandlerAdapter} 的约定。
 */
public class ForeignHostPermitHandler extends ChannelHandlerAdapter {

    // true means to accept foreign IP
    private final boolean acceptForeignIp;

    // the whitelist of foreign IP when acceptForeignIp = false, the delimiter is colon(,)
    // support specific ip and an ip range from CIDR specification
    private final String acceptForeignIpWhitelist;

    /** 在 {@link #checkForeignIpInWhiteList} 中通过 {@code test} 访问的 {@code Predicate}。 */
    private final Predicate<String> whitelistPredicate;

    /** 在 构造函数 中通过 {@code isAcceptForeignIp} 访问的 {@code QosConfiguration}。 */
    private final QosConfiguration qosConfiguration;

    /**
     * 构造时保存{@code qosConfiguration}。
     */
    public ForeignHostPermitHandler(QosConfiguration qosConfiguration) {
        this.qosConfiguration = qosConfiguration;
        this.acceptForeignIp = qosConfiguration.isAcceptForeignIp();
        this.acceptForeignIpWhitelist = qosConfiguration.getAcceptForeignIpWhitelist();
        this.whitelistPredicate = qosConfiguration.getAcceptForeignIpWhitelistPredicate();
    }

    /**
     * {@code acceptForeignIp} 成立时直接结束处理。内部调用 {@link #checkForeignIpInWhiteList}。
     *
     * @param ctx 当前上下文
     */
    @Override
    public void handlerAdded(ChannelHandlerContext ctx) throws Exception {
        if (acceptForeignIp) {
            return;
        }

        // the anonymous access is enabled by default, permission level is PUBLIC
        // if allow anonymous access, return
        if (qosConfiguration.isAllowAnonymousAccess()) {
            return;
        }

        final InetAddress inetAddress = ((InetSocketAddress) ctx.channel().remoteAddress()).getAddress();
        // loopback address, return
        if (inetAddress.isLoopbackAddress()) {
            return;
        }

        // the ip is in the whitelist, return
        if (checkForeignIpInWhiteList(inetAddress)) {
            return;
        }

        ByteBuf cb = Unpooled.wrappedBuffer((QosConstants.BR_STR
                        + "Foreign Ip Not Permitted, Consider Config It In Whitelist." + QosConstants.BR_STR)
                .getBytes(StandardCharsets.UTF_8));
        ctx.writeAndFlush(cb).addListener(ChannelFutureListener.CLOSE);
    }

    /**
     * {@code StringUtils.isEmpty(acceptForeignIpWhitelist)} 成立时返回 {@code false}。
     * 相关处理委托给 {@code inetAddress.getHostAddress}。
     *
     * @return 条件是否成立
     */
    private boolean checkForeignIpInWhiteList(InetAddress inetAddress) {
        if (StringUtils.isEmpty(acceptForeignIpWhitelist)) {
            return false;
        }

        final String foreignIp = inetAddress.getHostAddress();
        return whitelistPredicate.test(foreignIp);
    }
}
