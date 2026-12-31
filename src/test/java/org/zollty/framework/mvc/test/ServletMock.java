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
package org.zollty.framework.mvc.test;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 基于 JDK Proxy 的 Servlet 对象 Mock：只实现测试用到的少量方法，
 * 其余方法返回默认值（boolean=false / int=0 / long=0 / 其他=null）。
 *
 * @author zollty
 * @since 1.9.0
 */
public class ServletMock {

    public static <T> T proxy(Class<T> iface, final Map<String, Object> handlers) {
        return newProxy(iface, handlers, null);
    }

    /**
     * 与 {@link #proxy(Class, Map)} 相同，另外把带实参的方法调用的第一个参数记录到
     * capturedCalls（key=方法名），便于断言 sendRedirect 等调用的实参。
     */
    public static <T> T capturingProxy(Class<T> iface, final Map<String, Object> handlers,
            final Map<String, Object> capturedCalls) {
        return newProxy(iface, handlers, capturedCalls);
    }

    @SuppressWarnings("unchecked")
    private static <T> T newProxy(final Class<T> iface, final Map<String, Object> handlers,
            final Map<String, Object> capturedCalls) {
        return (T) Proxy.newProxyInstance(ServletMock.class.getClassLoader(),
                new Class<?>[] { iface }, new InvocationHandler() {
                    @Override
                    public Object invoke(Object p, Method m, Object[] args) {
                        if (capturedCalls != null && args != null && args.length > 0) {
                            capturedCalls.put(m.getName(), args[0]);
                        }
                        if (handlers.containsKey(m.getName())) {
                            return handlers.get(m.getName());
                        }
                        Class<?> rt = m.getReturnType();
                        if (rt == boolean.class) {
                            return Boolean.FALSE;
                        }
                        if (rt == int.class) {
                            return Integer.valueOf(0);
                        }
                        if (rt == long.class) {
                            return Long.valueOf(0);
                        }
                        if (m.getName().equals("getParameterNames")) {
                            return Collections.emptyEnumeration();
                        }
                        return null;
                    }
                });
    }

    public static HttpServletRequest request(String method) {
        return request(method, new HashMap<String, Object>());
    }

    public static HttpServletRequest request(String method, Map<String, Object> handlers) {
        handlers.put("getMethod", method);
        return proxy(HttpServletRequest.class, handlers);
    }

    public static HttpServletResponse response(StringWriter out) {
        Map<String, Object> handlers = new HashMap<String, Object>();
        handlers.put("getWriter", new PrintWriter(out, true));
        return proxy(HttpServletResponse.class, handlers);
    }

}
