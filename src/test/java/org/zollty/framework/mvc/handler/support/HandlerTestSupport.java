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

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.zollty.framework.core.config.IApplicationConfig;
import org.zollty.framework.mvc.context.ControllerBeanDefinition;
import org.zollty.framework.mvc.context.support.ControllerBeanBuilder;
import org.zollty.framework.mvc.annotation.RequestMapping;
import org.zollty.framework.mvc.test.ServletMock;

/**
 * handler.support 包测试的公共支撑
 *
 * @author zollty
 * @since 1.9.0
 */
class HandlerTestSupport {

    @SuppressWarnings("unchecked")
    static IApplicationConfig mockConfig() {
        Map<String, Object> handlers = new HashMap<String, Object>();
        handlers.put("getEncoding", "UTF-8");
        handlers.put("getViewPath", null);
        handlers.put("getErrorPagePath", null);
        handlers.put("getExcludePrefixes", new HashSet<String>());
        handlers.put("getExcludeSuffixes", new HashSet<String>());
        return ServletMock.proxy(IApplicationConfig.class, handlers);
    }

    static ControllerBeanDefinition controllerDef(Object instance) throws Exception {
        ControllerBeanDefinition def = ControllerBeanBuilder.getControllerBeanDef();
        def.setObject(instance);
        def.setClassName(instance.getClass().getName());
        def.setInterfaceNames(new String[0]);
        def.setUriPrefix("");
        List<Method> reqMethods = new ArrayList<Method>();
        for (Method m : instance.getClass().getMethods()) {
            if (m.isAnnotationPresent(RequestMapping.class)) {
                reqMethods.add(m);
            }
        }
        def.setReqMethods(reqMethods);
        return def;
    }

}
