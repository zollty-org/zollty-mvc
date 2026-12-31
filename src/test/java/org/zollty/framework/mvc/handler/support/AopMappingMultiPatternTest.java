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
package org.zollty.framework.mvc.handler.support;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.StringWriter;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.junit.Test;
import org.zollty.framework.core.beans.annotation.AnnotationBeanDefinition;
import org.zollty.framework.mvc.View;
import org.zollty.framework.mvc.ViewHandler;
import org.zollty.framework.mvc.annotation.RequestMapping;
import org.zollty.framework.mvc.aop.MvcBefore;
import org.zollty.framework.mvc.aop.annotation.AopMapping;
import org.zollty.framework.mvc.aop.bean.MvcBeforeBeanDefinition;
import org.zollty.framework.mvc.test.ServletMock;
import org.zollty.framework.mvc.view.BlankView;

/**
 * @author zollty
 * @since 1.9.0
 */
public class AopMappingMultiPatternTest {

    @AopMapping({ "100:/api/**", "/web/**" })
    public static class TwoPatternInterceptor implements MvcBefore {
        static final AtomicInteger INVOKED = new AtomicInteger();

        @Override
        public View doBefore(HttpServletRequest request, HttpServletResponse response) {
            INVOKED.incrementAndGet();
            return null;
        }
    }

    @AopMapping({ "/api/**", "/api/v1/**" })
    public static class OverlapInterceptor implements MvcBefore {
        static final AtomicInteger INVOKED = new AtomicInteger();

        @Override
        public View doBefore(HttpServletRequest request, HttpServletResponse response) {
            INVOKED.incrementAndGet();
            return null;
        }
    }

    @AopMapping({ "not-a-number:/bad/**" })
    public static class BadOrderInterceptor implements MvcBefore {
        @Override
        public View doBefore(HttpServletRequest request, HttpServletResponse response) {
            return null;
        }
    }

    /** /[rest] 是多段通配，可匹配任意URI，便于触发请求处理 */
    public static class AnyUriController {
        @RequestMapping("/[rest]")
        public View any() {
            return new BlankView();
        }
    }

    @Test
    public void testEachPatternTakesEffect() throws Exception {
        TwoPatternInterceptor.INVOKED.set(0);
        List<AnnotationBeanDefinition> defs = Arrays.asList(
                (AnnotationBeanDefinition) HandlerTestSupport.controllerDef(new AnyUriController()),
                interceptorDef(new TwoPatternInterceptor()));

        HttpRequestHandlerMapping mapping = new HttpRequestHandlerMapping(defs,
                HandlerTestSupport.mockConfig());

        // 旧版bug：只有最后一个模式 /web/** 生效，/api/** 会被覆盖丢弃
        ViewHandler handler = mapping.match("/api/v1/list", ServletMock.request("GET"));
        assertNotNull(handler);
        handler.getView(ServletMock.request("GET"), ServletMock.response(new StringWriter()));
        assertEquals("pattern /api/** should take effect", 1, TwoPatternInterceptor.INVOKED.get());

        ViewHandler handler2 = mapping.match("/web/index", ServletMock.request("GET"));
        assertNotNull(handler2);
        handler2.getView(ServletMock.request("GET"), ServletMock.response(new StringWriter()));
        assertEquals("pattern /web/** should take effect", 2, TwoPatternInterceptor.INVOKED.get());
    }

    @Test
    public void testSameBeanExecutedOncePerRequest() throws Exception {
        OverlapInterceptor.INVOKED.set(0);
        List<AnnotationBeanDefinition> defs = Arrays.asList(
                (AnnotationBeanDefinition) HandlerTestSupport.controllerDef(new AnyUriController()),
                interceptorDef(new OverlapInterceptor()));

        HttpRequestHandlerMapping mapping = new HttpRequestHandlerMapping(defs,
                HandlerTestSupport.mockConfig());

        // /api/v1/list 同时命中 /api/** 和 /api/v1/**，同一个拦截器bean一次请求只执行一次
        ViewHandler handler = mapping.match("/api/v1/list", ServletMock.request("GET"));
        assertNotNull(handler);
        handler.getView(ServletMock.request("GET"), ServletMock.response(new StringWriter()));
        assertEquals(1, OverlapInterceptor.INVOKED.get());
    }

    @Test
    public void testBadOrderFailsWithClearMessage() throws Exception {
        List<AnnotationBeanDefinition> defs = Arrays.asList(
                (AnnotationBeanDefinition) HandlerTestSupport.controllerDef(new AnyUriController()),
                interceptorDef(new BadOrderInterceptor()));
        try {
            new HttpRequestHandlerMapping(defs, HandlerTestSupport.mockConfig());
            fail("expected IllegalArgumentException for a non-number order part");
        }
        catch (IllegalArgumentException e) {
            assertTrue("message should mention @AopMapping syntax, but was: " + e.getMessage(),
                    e.getMessage().contains("@AopMapping"));
            assertTrue("message should contain the bad value, but was: " + e.getMessage(),
                    e.getMessage().contains("not-a-number"));
        }
    }

    private static MvcBeforeBeanDefinition interceptorDef(Object instance) throws Exception {
        MvcBeforeBeanDefinition bd = new MvcBeforeBeanDefinition();
        bd.setObject(instance);
        bd.setClassName(instance.getClass().getName());
        bd.setInterfaceNames(new String[0]);
        for (Method m : instance.getClass().getMethods()) {
            if (m.getName().equals("doBefore")) {
                bd.setDisposeMethod(m);
                break;
            }
        }
        return bd;
    }

}
