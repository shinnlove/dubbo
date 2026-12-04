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
package org.apache.dubbo.remoting.transport.netty4.ssl;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.resource.Disposable;
import org.apache.dubbo.common.ssl.Cert;
import org.apache.dubbo.common.ssl.ProviderCert;
import org.apache.dubbo.common.utils.NamedThreadFactory;

import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.cert.X509Certificate;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.function.Supplier;

import io.netty.handler.ssl.SslContext;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CONFIG_SSL_PATH_LOAD_FAILED;

/**
 * Netty 4 传输中的 {@code RefreshingTcpSslContexts}。
 * 承接 {@link org.apache.dubbo.common.resource.Disposable} 的约定。
 *
 * Proactively reloads the application-wide, file-backed TLS identities off the Netty I/O threads.
 */
public final class RefreshingTcpSslContexts implements Disposable {
    /** 记录 RefreshingTcpSslContexts 的运行日志。 */
    private static final ErrorTypeAwareLogger LOGGER =
            LoggerFactory.getErrorTypeAwareLogger(RefreshingTcpSslContexts.class);

    /** 执行器。 */
    private final ScheduledThreadPoolExecutor executor =
            new ScheduledThreadPoolExecutor(1, new NamedThreadFactory("dubbo-tls-refresh", true));

    /** 服务端。 */
    private volatile Role<PreparedServerCert> server;

    /** 客户端。 */
    private volatile Role<SslContext> client;

    /**
     * 检查当前对象是否包含服务端。判定条件为 {@code server != null}。
     *
     * @return 条件是否成立
     */
    boolean hasServer() {
        return server != null;
    }

    /**
     * 其中准备服务端的步骤交给 {@link #prepareServer}。
     *
     * @param interval 间隔
     */
    PreparedServerCert server(Supplier<ProviderCert> material, int interval) {
        Role<PreparedServerCert> current = server;
        return current != null ? current.get() : prepareServer(material, interval);
    }

    /**
     * 准备服务端。内部调用 {@link #prepare}。
     *
     * @param interval 间隔
     */
    private synchronized PreparedServerCert prepareServer(Supplier<ProviderCert> material, int interval) {
        if (server == null) {
            server = prepare(material, SslContexts::buildServerSslContext, PreparedServerCert::new, interval);
        }
        return server.get();
    }

    /**
     * 其中准备客户端的步骤交给 {@link #prepareClient}。
     *
     * @param interval 间隔
     */
    Supplier<SslContext> client(Supplier<Cert> material, int interval) {
        Role<SslContext> current = client;
        return current != null ? current::get : prepareClient(material, interval);
    }

    /**
     * 准备客户端。内部调用 {@link #prepare}。
     *
     * @param interval 间隔
     */
    private synchronized Supplier<SslContext> prepareClient(Supplier<Cert> material, int interval) {
        if (client == null) {
            client = prepare(material, SslContexts::buildClientSslContext, (cert, context) -> context, interval);
        }
        return client::get;
    }

    /**
     * 相关处理委托给 {@code executor.scheduleWithFixedDelay}。
     *
     * @param interval 间隔
     */
    private <T extends Cert, R> Role<R> prepare(
            Supplier<T> material, Function<T, SslContext> build, MaterialView<T, R> view, int interval) {
        Role<R> role = new Role<>();
        Runnable update = () -> {
            T cert = material.get();
            if (cert == null) {
                throw new IllegalStateException("TLS material is unavailable");
            }
            byte[] fingerprint = TcpSslContextCache.fingerprint(cert);
            Generation<R> previous = role.current;
            if (previous != null && TcpSslContextCache.isCurrent(previous.validity, fingerprint)) {
                return;
            }
            PemIdentity.verify(cert);
            SslContext context = build.apply(cert);
            TcpSslContextCache.Entry validity =
                    TcpSslContextCache.createEntry(context, fingerprint, cert.getKeyCertChain(), null);
            if (validity == null || !validity.isValid()) {
                throw new IllegalStateException("TLS certificate material is outside its validity window");
            }
            role.current = new Generation<>(view.create(cert, context), validity);
        };
        update.run();
        executor.scheduleWithFixedDelay(
                new Runnable() {
                    private boolean failed;

                    @Override
                    public void run() {
                        try {
                            update.run();
                            if (failed) {
                                LOGGER.info("TLS certificate refresh recovered");
                                failed = false;
                            }
                        } catch (RuntimeException error) {
                            if (!failed) {
                                LOGGER.warn(
                                        CONFIG_SSL_PATH_LOAD_FAILED,
                                        "",
                                        "",
                                        "TLS certificate refresh failed: "
                                                + error.getClass().getSimpleName());
                                failed = true;
                            }
                        }
                    }
                },
                interval,
                interval,
                TimeUnit.MILLISECONDS);
        return role;
    }

    /**
     * 相关处理委托给 {@code executor.shutdownNow}。
     *
     * @see org.apache.dubbo.common.resource.Disposable#destroy
     */
    @Override
    public synchronized void destroy() {
        executor.shutdownNow();
        if (server != null) {
            server.current = null;
        }
        if (client != null) {
            client.current = null;
        }
    }

    /**
     * Netty 4 传输的接口。实现者通过 {@code create} 参与处理。
     */
    private interface MaterialView<T, R> {
        /**
         * 实现 {@code create} 时以{@code cert}、上下文为输入，返回 {@code R} 类型的结果。
         *
         * @param context 上下文
         */
        R create(T cert, SslContext context);
    }

    /**
     * Netty 4 传输中的 {@code PemIdentity}。承接 {@code SslContext} 的约定。
     */
    private abstract static class PemIdentity extends SslContext {
        /**
         * 相关处理委托给 {@code signature.update}。
         */
        static void verify(Cert cert) {
            try (InputStream chain = cert.getKeyCertChainInputStream();
                    InputStream key = cert.getPrivateKeyInputStream()) {
                if (chain == null || key == null) {
                    throw new IllegalArgumentException("TLS identity requires both certificate and private key");
                }
                X509Certificate publicCert = toX509Certificates(chain)[0];
                PrivateKey privateKey = toPrivateKey(key, cert.getPassword());
                String signatureAlgorithm;
                switch (privateKey.getAlgorithm()) {
                    case "RSA":
                        signatureAlgorithm = "SHA256withRSA";
                        break;
                    case "EC":
                        signatureAlgorithm = "SHA256withECDSA";
                        break;
                    default:
                        return;
                }
                Signature signature = Signature.getInstance(signatureAlgorithm);
                signature.initSign(privateKey);
                signature.update((byte) 0);
                byte[] proof = signature.sign();
                signature.initVerify(publicCert);
                signature.update((byte) 0);
                if (!signature.verify(proof)) {
                    throw new IllegalArgumentException("TLS certificate and private key do not match");
                }
            } catch (GeneralSecurityException | IOException error) {
                throw new IllegalArgumentException("Could not verify TLS certificate identity", error);
            }
        }
    }

    /**
     * 保存Netty 4 传输所需的当前。
     */
    private final class Role<R> {
        /** 当前。 */
        private volatile Generation<R> current;

        /**
         * {@code executor.isShutdown() || last == null || !last.validity.isValid()} 成立时抛出 {@code IllegalStateException}。
         * 相关处理委托给 {@code executor.isShutdown}。
         */
        R get() {
            Generation<R> last = current;
            if (executor.isShutdown() || last == null || !last.validity.isValid()) {
                throw new IllegalStateException("No valid TLS certificate material is available");
            }
            return last.value;
        }
    }

    /**
     * 保存Netty 4 传输所需的值、{@code validity}。
     */
    private static final class Generation<T> {
        /** 值。 */
        private final T value;

        private final TcpSslContextCache.Entry validity;

        /**
         * 构造时保存值、{@code validity}。
         *
         * @param value 值
         */
        private Generation(T value, TcpSslContextCache.Entry validity) {
            this.value = value;
            this.validity = validity;
        }
    }

    /**
     * Netty 4 传输中的 {@code PreparedServerCert}。
     * 承接 {@link org.apache.dubbo.common.ssl.ProviderCert} 的约定。
     */
    static final class PreparedServerCert extends ProviderCert {
        /** 上下文。 */
        final SslContext context;

        /**
         * 构造时保存上下文。
         *
         * @param context 上下文
         */
        private PreparedServerCert(ProviderCert cert, SslContext context) {
            super(null, null, null, null, cert.getAuthPolicy());
            this.context = context;
        }
    }

    /**
     * Netty 4 传输中的 {@code PreparedClientCert}。
     * 承接 {@link org.apache.dubbo.common.ssl.Cert} 的约定。
     */
    static final class PreparedClientCert extends Cert {
        /** 上下文。 */
        final Supplier<SslContext> context;

        /**
         * 构造时保存上下文。
         *
         * @param context 上下文
         */
        PreparedClientCert(Supplier<SslContext> context) {
            super(null, null, null);
            this.context = context;
        }
    }
}
