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
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.junit.Test;
import org.zollty.framework.mvc.test.ServletMock;

/**
 * ErrorView 的 AJAX JSON 错误串必须转义：异常消息含引号/换行/反斜杠时
 * 不能产出非法 JSON
 *
 * @author zollty
 * @since 1.9.0
 */
public class ErrorViewJsonEscapeTest {

    private String renderAjaxError(Throwable e, String msg) {
        StringWriter out = new StringWriter();
        Map<String, Object> handlers = new HashMap<String, Object>();
        handlers.put("getHeader", "XMLHttpRequest"); // 触发 AJAX 分支
        handlers.put("getRequestURI", "/test/error");
        HttpServletRequest request = ServletMock.request("GET", handlers);
        HttpServletResponse response = ServletMock.response(out);
        new ErrorView(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e, msg).render(request, response);
        return out.toString();
    }

    @Test
    public void testQuotesAndNewlineEscaped() {
        String json = renderAjaxError(
                new RuntimeException("boom \"quoted\" and\nnewline\\back\ttab"),
                "user input \"x\"\nsecond line");
        assertTrue("JSON must start with errorCode: " + json,
                json.startsWith("{\"errorCode\":\"z-"));
        assertTrue("quotes must be escaped: " + json, json.contains("\\\"quoted\\\""));
        assertTrue("newline must be escaped: " + json, json.contains("\\n"));
        assertTrue("backslash must be escaped: " + json, json.contains("\\\\"));
        assertTrue("tab must be escaped: " + json, json.contains("\\t"));
        // 整个 JSON 必须是单行（不能有原始换行符）
        assertFalse("raw newline must not appear in JSON", json.contains("\n"));
        assertTrue("JSON must end properly", json.endsWith("}"));
        // errorMsg 的收尾引号前不能是原始引号（转义后才合法）
        assertTrue("errorMsg must be closed after escaped content",
                json.endsWith("\"}"));
    }

    @Test
    public void testNormalMessageUnchanged() {
        String json = renderAjaxError(new RuntimeException("plain error"), "HTTP ERROR 500");
        assertTrue(json.startsWith("{\"errorCode\":\"z-"));
        assertTrue("plain message must pass through: " + json, json.contains("plain error"));
        assertFalse("raw newline must not appear in JSON", json.contains("\n"));
        assertTrue("JSON must end properly", json.endsWith("\"}"));
    }

}
