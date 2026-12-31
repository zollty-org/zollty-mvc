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
import static org.junit.Assert.assertNull;

import javax.servlet.http.HttpServletRequest;

import org.junit.Test;
import org.zollty.framework.mvc.View;
import org.zollty.framework.mvc.annotation.RequestMapping;
import org.zollty.framework.mvc.handler.ControllerMeta;
import org.zollty.framework.mvc.handler.RequestViewHandler;
import org.zollty.framework.mvc.test.ServletMock;
import org.zollty.framework.mvc.view.BlankView;

/**
 * 普通URI（非pattern）精确匹配的解码回退：
 * servletURI 是未解码的原始 requestURI，开发者写的字面URI（如含中文）若只用原始串
 * 比对，percent-encoded 的请求（如 /首页 → /%E9%A6%96%E9%A1%B5）永远匹配不到。
 *
 * @author zollty
 * @since 1.9.0
 */
public class ExactRouteDecodeTest {

    public static class CnRouteController {
        @RequestMapping("/首页")
        public View home() {
            return new BlankView();
        }

        @RequestMapping("/file a b")
        public View space() {
            return new BlankView();
        }

        @RequestMapping("/plain")
        public View plain() {
            return new BlankView();
        }
    }

    private static ViewHandlerFactory newFactory() throws Exception {
        ViewHandlerFactory factory = new ViewHandlerFactory();
        factory.addControllerMeta(meta("/首页", "home"));
        factory.addControllerMeta(meta("/file a b", "space"));
        factory.addControllerMeta(meta("/plain", "plain"));
        return factory;
    }

    private static ControllerMeta meta(String servletURI, String methodName) throws Exception {
        CnRouteController controller = new CnRouteController();
        return new ControllerMeta(HandlerTestSupport.controllerDef(controller),
                CnRouteController.class.getMethod(methodName), new String[] { "GET" }, servletURI);
    }

    private static RequestViewHandler match(String servletURI) throws Exception {
        HttpServletRequest request = ServletMock.request("GET");
        return (RequestViewHandler) newFactory().getHandler(servletURI, request);
    }

    @Test
    public void testLiteralAsciiRouteStillMatchesRaw() throws Exception {
        assertNotNull("/plain should match directly", match("/plain"));
    }

    @Test
    public void testEncodedCjkRouteMatchesViaDecodeFallback() throws Exception {
        // /首页 percent-encoded
        RequestViewHandler h = match("/%E9%A6%96%E9%A1%B5");
        assertNotNull("/%E9%A6%96%E9%A1%B5 should match the literal /首页 route", h);
        assertEquals("/首页", h.getMeta().getServletURI());
    }

    @Test
    public void testEncodedSpaceRouteMatches() throws Exception {
        RequestViewHandler h = match("/file%20a%20b");
        assertNotNull("/file%20a%20b should match the literal \"/file a b\" route", h);
    }

    @Test
    public void testUnrelatedEncodedRouteDoesNotMatch() throws Exception {
        // "/其它" 的 percent-encoding，未注册该路由，应返回 null
        assertNull(match("/%E5%85%B6%E5%AE%83"));
    }

}
