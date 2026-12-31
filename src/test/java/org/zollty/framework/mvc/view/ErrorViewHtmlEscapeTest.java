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

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.StringWriter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.junit.Test;
import org.zollty.framework.mvc.test.ServletMock;

/**
 * ErrorView 非 AJAX（HTML 错误页）输出：
 * 不得包含 javascript: URL（XSS），URI 展示需解码且保留字面 '+'
 *
 * @author zollty
 * @since 1.9.0
 */
public class ErrorViewHtmlEscapeTest {

    private String renderHtmlError(Throwable e, String msg) {
        StringWriter out = new StringWriter();
        // 默认 mock 的 getHeader 返回 null，非 AJAX 请求走 HTML 分支
        HttpServletRequest request = ServletMock.request("GET");
        HttpServletResponse response = ServletMock.response(out);
        new ErrorView(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e, msg).render(request, response);
        return out.toString();
    }

    @Test
    public void testNoJavascriptUrlAndDecodedMsg() {
        String html = renderHtmlError(new RuntimeException("boom"), "/user/a+b%20c not found.");
        assertFalse("must not contain javascript: URL", html.contains("javascript:"));
        assertTrue("URI must be decoded with literal plus preserved: " + html,
                html.contains("/user/a+b c not found."));
        assertTrue("must show error code hint: " + html, html.contains("Error Code"));
        assertTrue("must be escaped html", html.startsWith("<!DOCTYPE html>"));
    }

    @Test
    public void testNoExceptionProfileInPage() {
        String html = renderHtmlError(new RuntimeException("secret-internal-detail"), "err");
        assertFalse("exception detail must not be embedded in html: " + html,
                html.contains("secret-internal-detail"));
        assertTrue(html.contains("Error Code"));
    }

}
