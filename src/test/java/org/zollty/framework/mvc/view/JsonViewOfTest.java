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
import static org.junit.Assert.fail;

import java.io.StringWriter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.junit.After;
import org.junit.Test;
import org.zollty.framework.mvc.test.ServletMock;

/**
 * @author zollty
 * @since 1.9.0
 */
public class JsonViewOfTest {

    @After
    public void cleanup() {
        JsonView.setJsonSerializer(null);
    }

    static class UserBean {
        private final String name;

        UserBean(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    @Test
    public void testOfWithSerializer() throws Exception {
        JsonView.setJsonSerializer(new JsonSerializer() {
            @Override
            public String toJson(Object data) {
                return "{\"name\":\"" + ((UserBean) data).getName() + "\"}";
            }
        });

        StringWriter out = new StringWriter();
        JsonView.of(new UserBean("zollty")).render(ServletMock.request("GET"),
                ServletMock.response(out));

        assertEquals("{\"name\":\"zollty\"}", out.toString());
    }

    @Test
    public void testOfWithoutSerializerThrows() throws Exception {
        JsonView.setJsonSerializer(null);
        HttpServletRequest request = ServletMock.request("GET");
        HttpServletResponse response = ServletMock.response(new StringWriter());
        try {
            JsonView.of(new UserBean("zollty")).render(request, response);
            fail("expected IllegalStateException");
        }
        catch (IllegalStateException expected) {
        }
    }

    @Test
    public void testOfNullRendersJsonNull() throws Exception {
        JsonView.setJsonSerializer(new JsonSerializer() {
            @Override
            public String toJson(Object data) {
                return String.valueOf(data);
            }
        });

        StringWriter out = new StringWriter();
        JsonView.of(null).render(ServletMock.request("GET"), ServletMock.response(out));

        assertEquals("null", out.toString());
    }

    @Test
    public void testOfNullWithoutSerializerThrows() throws Exception {
        JsonView.setJsonSerializer(null);
        try {
            JsonView.of(null).render(ServletMock.request("GET"),
                    ServletMock.response(new StringWriter()));
            fail("expected IllegalStateException");
        }
        catch (IllegalStateException expected) {
        }
    }

    @Test
    public void testStringConstructorUnchanged() throws Exception {
        StringWriter out = new StringWriter();
        new JsonView("{\"a\":1}").render(ServletMock.request("GET"), ServletMock.response(out));
        assertEquals("{\"a\":1}", out.toString());
    }

}
