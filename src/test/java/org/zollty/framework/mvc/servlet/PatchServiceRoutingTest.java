/*
 * Copyright (C) 2013-2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License").
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *     http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 */
package org.zollty.framework.mvc.servlet;

import static org.junit.Assert.assertEquals;

import java.io.StringWriter;
import java.util.concurrent.atomic.AtomicInteger;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.junit.Test;
import org.zollty.framework.mvc.test.ServletMock;

/**
 * PATCH 等 HttpServlet 未覆写的方法应进入统一分发入口（原版返回501）
 *
 * @author zollty
 * @since 1.9.0
 */
public class PatchServiceRoutingTest {

    @Test
    public void testPatchAndStandardMethodsEnterDispatcher() throws Exception {
        final AtomicInteger count = new AtomicInteger();
        HttpRequestHandler handler = new HttpRequestHandler() {
            @Override
            public void dispatcher(HttpServletRequest request, HttpServletResponse response) {
                count.incrementAndGet();
            }

            @Override
            public void finalInit() {
            }
        };

        handler.service(ServletMock.request("PATCH"), ServletMock.response(new StringWriter()));
        assertEquals(1, count.get());

        handler.service(ServletMock.request("GET"), ServletMock.response(new StringWriter()));
        assertEquals(2, count.get());

        handler.service(ServletMock.request("POST"), ServletMock.response(new StringWriter()));
        assertEquals(3, count.get());
    }

}
