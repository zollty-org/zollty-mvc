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
package org.zollty.framework.mvc.handler;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.StringWriter;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.junit.Test;
import org.zollty.framework.mvc.ExceptionResolver;
import org.zollty.framework.mvc.View;
import org.zollty.framework.mvc.annotation.RequestMapping;
import org.zollty.framework.mvc.context.ControllerBeanDefinition;
import org.zollty.framework.mvc.context.WebApplicationContext;
import org.zollty.framework.mvc.context.support.ControllerBeanBuilder;
import org.zollty.framework.mvc.test.ServletMock;
import org.zollty.framework.mvc.view.ErrorView;
import org.zollty.framework.mvc.view.TextView;

/**
 * @author zollty
 * @since 1.9.0
 */
public class ExceptionResolverTest {

    public static class BoomController {
        @RequestMapping("/boom")
        public View boom() {
            throw new IllegalStateException("boom-test");
        }
    }

    @Test
    public void testResolverHandlesControllerException() throws Exception {
        RequestViewHandler handler = new RequestViewHandler(buildMeta());
        HttpServletRequest request = requestWithResolverContext();

        View v = handler.getView(request, ServletMock.response(new StringWriter()));

        assertTrue(v instanceof TextView);
        StringWriter out = new StringWriter();
        v.render(request, ServletMock.response(out));
        assertEquals("resolved:boom-test", out.toString());
    }

    @Test
    public void testNoResolverFallsBackToErrorView() throws Exception {
        RequestViewHandler handler = new RequestViewHandler(buildMeta());
        // 默认 mock 的 getServletContext() 返回 null，无可用 resolver
        HttpServletRequest request = ServletMock.request("GET");

        View v = handler.getView(request, ServletMock.response(new StringWriter()));

        assertTrue(v instanceof ErrorView);
    }

    private static ControllerMeta buildMeta() throws Exception {
        ControllerBeanDefinition def = ControllerBeanBuilder.getControllerBeanDef();
        def.setObject(new BoomController());
        Method m = BoomController.class.getMethod("boom");
        return new ControllerMeta(def, m, new String[] { "GET" }, "/boom");
    }

    private static HttpServletRequest requestWithResolverContext() {
        final ExceptionResolver resolver = new ExceptionResolver() {
            @Override
            public View resolveException(HttpServletRequest req, HttpServletResponse resp,
                    Object handler, Throwable ex) {
                return new TextView("resolved:" + ex.getMessage());
            }
        };
        Map<String, Object> ctxHandlers = new HashMap<String, Object>();
        ctxHandlers.put("getBeansOfType", Collections.singleton(resolver));
        final WebApplicationContext ctx = ServletMock.proxy(WebApplicationContext.class, ctxHandlers);

        Map<String, Object> scHandlers = new HashMap<String, Object>();
        scHandlers.put("getAttribute", ctx);
        final ServletContext sc = ServletMock.proxy(ServletContext.class, scHandlers);

        Map<String, Object> reqHandlers = new HashMap<String, Object>();
        reqHandlers.put("getServletContext", sc);
        return ServletMock.request("GET", reqHandlers);
    }

}
