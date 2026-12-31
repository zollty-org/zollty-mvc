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

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;
import org.zollty.framework.core.beans.annotation.AnnotationBeanDefinition;
import org.zollty.framework.mvc.View;
import org.zollty.framework.mvc.annotation.RequestMapping;
import org.zollty.framework.mvc.test.ServletMock;
import org.zollty.framework.mvc.view.BlankView;

/**
 * @author zollty
 * @since 1.9.0
 */
public class PatchMethodMappingTest {

    static class DemoController {
        @RequestMapping("/any")
        public View any() {
            return new BlankView();
        }

        @RequestMapping("PATCH:/patch-only")
        public View patchOnly() {
            return new BlankView();
        }

        @RequestMapping("GET:/get-only")
        public View getOnly() {
            return new BlankView();
        }
    }

    @Test
    public void testPatchMatchesUnrestrictedUri() throws Exception {
        List<AnnotationBeanDefinition> defs = Arrays.asList(
                (AnnotationBeanDefinition) HandlerTestSupport.controllerDef(new DemoController()));
        HttpRequestHandlerMapping mapping = new HttpRequestHandlerMapping(defs,
                HandlerTestSupport.mockConfig());

        assertNotNull(mapping.match("/any", ServletMock.request("PATCH")));
        assertNotNull(mapping.match("/patch-only", ServletMock.request("PATCH")));
        assertNull(mapping.match("/get-only", ServletMock.request("PATCH")));
        assertNotNull(mapping.match("/get-only", ServletMock.request("GET")));
        assertNull(mapping.match("/patch-only", ServletMock.request("GET")));
    }

}
