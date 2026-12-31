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
package org.zollty.framework.mvc.view;

import static org.junit.Assert.assertEquals;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.junit.Test;
import org.zollty.framework.mvc.test.ServletMock;

/**
 * RedirectView：以 "/" 开头的地址拼 contextPath，
 * 绝对地址（http://... 等）不能再拼，否则产生 "/apphttp://..." 这类坏地址。
 *
 * @author zollty
 * @since 1.9.0
 */
public class RedirectViewTest {

    private static HttpServletRequest reqWithContext(String contextPath) {
        Map<String, Object> handlers = new HashMap<String, Object>();
        handlers.put("getContextPath", contextPath);
        return ServletMock.request("GET", handlers);
    }

    private static HttpServletResponse capturingResp(Map<String, Object> captured) {
        Map<String, Object> handlers = new HashMap<String, Object>();
        return ServletMock.capturingProxy(HttpServletResponse.class, handlers, captured);
    }

    @Test
    public void testContextRelativeUriGetsContextPath() throws Exception {
        Map<String, Object> captured = new HashMap<String, Object>();

        new RedirectView("/login").render(reqWithContext("/app"), capturingResp(captured));

        assertEquals("/app/login", captured.get("sendRedirect"));
    }

    @Test
    public void testAbsoluteUrlNotPrefixed() throws Exception {
        Map<String, Object> captured = new HashMap<String, Object>();

        new RedirectView("https://www.example.com/next?a=1").render(reqWithContext("/app"),
                capturingResp(captured));

        assertEquals("https://www.example.com/next?a=1", captured.get("sendRedirect"));
    }

    @Test
    public void testEmptyContextPathNoDoubleSlash() throws Exception {
        Map<String, Object> captured = new HashMap<String, Object>();

        new RedirectView("/home").render(reqWithContext(""), capturingResp(captured));

        assertEquals("/home", captured.get("sendRedirect"));
    }

}
