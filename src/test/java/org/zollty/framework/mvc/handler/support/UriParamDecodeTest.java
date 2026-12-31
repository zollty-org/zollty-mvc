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

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.Test;
import org.zollty.framework.core.beans.annotation.AnnotationBeanDefinition;
import org.zollty.framework.mvc.View;
import org.zollty.framework.mvc.annotation.RequestMapping;
import org.zollty.framework.mvc.annotation.URIParam;
import org.zollty.framework.mvc.handler.RequestViewHandler;
import org.zollty.framework.mvc.test.ServletMock;
import org.zollty.framework.mvc.view.BlankView;

/**
 * URI 模板变量的值必须做 URL 解码（requestURI 是原始的 %XX 编码形式）
 *
 * @author zollty
 * @since 1.9.0
 */
public class UriParamDecodeTest {

    static class UserController {
        @RequestMapping("/user/{name}")
        public View user(@URIParam("name") String name) {
            return new BlankView();
        }

        @RequestMapping("/file/[rest]")
        public View file(@URIParam("rest") String rest) {
            return new BlankView();
        }
    }

    private RequestViewHandler match(String servletURI) throws Exception {
        List<AnnotationBeanDefinition> defs = Arrays.asList(
                (AnnotationBeanDefinition) HandlerTestSupport.controllerDef(new UserController()));
        HttpRequestHandlerMapping mapping = new HttpRequestHandlerMapping(defs,
                HandlerTestSupport.mockConfig());
        RequestViewHandler handler = (RequestViewHandler) mapping.match(servletURI,
                ServletMock.request("GET"));
        assertNotNull("no handler matched for " + servletURI, handler);
        return handler;
    }

    @Test
    public void testEncodedSpaceDecoded() throws Exception {
        Map<String, String> params = match("/user/a%20b").getParamsMap();
        assertEquals("a b", params.get("name"));
    }

    @Test
    public void testChineseDecoded() throws Exception {
        Map<String, String> params = match("/user/%E5%BC%A0%E4%B8%89").getParamsMap();
        assertEquals("张三", params.get("name"));
    }

    @Test
    public void testLiteralPlusPreserved() throws Exception {
        // 路径变量中的 '+' 是字面量，不能被 URLDecoder 转成空格
        Map<String, String> params = match("/user/a+b").getParamsMap();
        assertEquals("a+b", params.get("name"));
    }

    @Test
    public void testEncodedSlashInMultiSegmentVar() throws Exception {
        Map<String, String> params = match("/file/a%2Fb/c").getParamsMap();
        assertEquals("a/b/c", params.get("rest"));
    }

    @Test
    public void testInvalidEscapeKeptAsIs() throws Exception {
        // 孤立的 '%' 等非法序列解码失败时按原值返回
        Map<String, String> params = match("/user/50%").getParamsMap();
        assertEquals("50%", params.get("name"));
    }

}
