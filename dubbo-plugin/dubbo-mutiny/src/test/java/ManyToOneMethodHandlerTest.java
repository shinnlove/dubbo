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
import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.mutiny.handler.ManyToOneMethodHandler;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * {@code ManyToOneMethodHandler} 的测试。可从 {@code testInvoker} 查看测试输入和断言。
 *
 * Unit test for ManyToOneMethodHandler
 */
public final class ManyToOneMethodHandlerTest {

    /** 由 {@link #init} 更新的状态。 */
    private StreamObserver<String> requestObserver;

    /** 由 {@link #init} 更新的状态。 */
    private CreateObserverAdapter creator;

    /**
     * 执行用例前调用 {@code handler.invoke}，准备测试环境。
     */
    @BeforeEach
    void init() throws ExecutionException, InterruptedException {
        creator = new CreateObserverAdapter();
        ManyToOneMethodHandler<String, String> handler = new ManyToOneMethodHandler<>(requestMulti -> requestMulti
                .map(Integer::valueOf)
                .collect()
                .asList()
                .map(list -> list.stream().reduce(Integer::sum))
                .map(String::valueOf));
        CompletableFuture<StreamObserver<String>> future = handler.invoke(new Object[] {creator.getResponseObserver()});
        requestObserver = future.get();
    }

    /**
     * 核对 {@code creator.getCompleteCounter().get()} 的结果，预期为 {@code 1}。
     */
    @Test
    void testInvoker() {
        for (int i = 0; i < 10; i++) {
            requestObserver.onNext(String.valueOf(i));
        }
        requestObserver.onCompleted();
        Assertions.assertEquals(1, creator.getNextCounter().get());
        Assertions.assertEquals(0, creator.getErrorCounter().get());
        Assertions.assertEquals(1, creator.getCompleteCounter().get());
    }

    /**
     * 核对 {@code creator.getCompleteCounter().get()} 的结果，预期为 {@code 0}。
     */
    @Test
    void testError() {
        for (int i = 0; i < 10; i++) {
            if (i == 6) {
                requestObserver.onError(new Throwable());
            }
            requestObserver.onNext(String.valueOf(i));
        }
        requestObserver.onCompleted();
        Assertions.assertEquals(0, creator.getNextCounter().get());
        Assertions.assertEquals(1, creator.getErrorCounter().get());
        Assertions.assertEquals(0, creator.getCompleteCounter().get());
    }
}
