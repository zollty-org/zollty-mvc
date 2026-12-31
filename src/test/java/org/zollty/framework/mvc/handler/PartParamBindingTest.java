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
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.io.StringWriter;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.Part;

import org.junit.Test;
import org.zollty.framework.mvc.View;
import org.zollty.framework.mvc.annotation.HttpParam;
import org.zollty.framework.mvc.annotation.RequestMapping;
import org.zollty.framework.mvc.context.ControllerBeanDefinition;
import org.zollty.framework.mvc.context.support.ControllerBeanBuilder;
import org.zollty.framework.mvc.test.ServletMock;
import org.zollty.framework.mvc.view.BlankView;

/**
 * @author zollty
 * @since 1.9.0
 */
public class PartParamBindingTest {

    public static class UploadController {
        static Object lastFile;

        @RequestMapping("POST:/upload")
        public View upload(@HttpParam("file") Part file) {
            lastFile = file;
            return new BlankView();
        }
    }

    @Test
    public void testPartParamTypeDetected() throws Exception {
        ControllerMeta meta = buildMeta();
        assertEquals(ControllerMethodParamType.HttpParamPart, meta.getParamType()[0]);
        assertEquals("file", meta.getParamMetaPrims()[0].getAttribute());
    }

    @Test
    public void testPartBoundFromRequest() throws Exception {
        ControllerMeta meta = buildMeta();
        UploadController.lastFile = null;

        Object fakePart = ServletMock.proxy(Part.class, map("getName", "file"));
        HttpServletRequest request = ServletMock.request("POST", map("getPart", fakePart));

        RequestViewHandler handler = new RequestViewHandler(meta);
        View v = handler.getView(request, ServletMock.response(new StringWriter()));

        assertSame(fakePart, UploadController.lastFile);
        assertTrue(v instanceof BlankView);
    }

    private static ControllerMeta buildMeta() throws Exception {
        ControllerBeanDefinition def = ControllerBeanBuilder.getControllerBeanDef();
        def.setObject(new UploadController());
        Method m = UploadController.class.getMethod("upload", Part.class);
        return new ControllerMeta(def, m, new String[] { "POST" }, "/upload");
    }

    private static Map<String, Object> map(String key, Object value) {
        Map<String, Object> handlers = new HashMap<String, Object>();
        handlers.put(key, value);
        return handlers;
    }

}
