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

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.lang.reflect.Method;

import org.junit.Test;
import org.zollty.framework.mvc.View;
import org.zollty.framework.mvc.annotation.HttpParam;
import org.zollty.framework.mvc.annotation.RequestMapping;
import org.zollty.framework.mvc.context.ControllerBeanDefinition;
import org.zollty.framework.mvc.context.support.ControllerBeanBuilder;
import org.zollty.framework.mvc.view.BlankView;

/**
 * @HttpParam 复合类型（Bean）参数必须在启动期完成实例化校验，
 * 无默认构造的 POJO 不应拖到请求期才报错。
 *
 * @author zollty
 * @since 1.9.0
 */
public class BeanParamStartupTest {

    public static class GoodBean {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    public static class BadBean {
        public BadBean(String mustHaveArg) {
        }
    }

    public static class GoodController {
        @RequestMapping("/good")
        public View good(@HttpParam("q") GoodBean q) {
            return new BlankView();
        }
    }

    public static class BadController {
        @RequestMapping("/bad")
        public View bad(@HttpParam("q") BadBean q) {
            return new BlankView();
        }
    }

    @Test
    public void testGoodBeanAccepted() throws Exception {
        ControllerMeta meta = buildMeta(new GoodController(), "good", GoodBean.class);
        assertTrue("param should be registered as HttpParamBean",
                meta.getParamType()[0] == ControllerMethodParamType.HttpParamBean);
    }

    @Test
    public void testNoArgConstructorMissingFailsAtStartup() throws Exception {
        try {
            buildMeta(new BadController(), "bad", BadBean.class);
            fail("expected IllegalArgumentException for POJO without no-arg constructor");
        }
        catch (IllegalArgumentException e) {
            assertTrue("message should name the bean type, but was: " + e.getMessage(),
                    e.getMessage().contains(BadBean.class.getName()));
            assertTrue("message should explain the no-arg constructor requirement, but was: "
                    + e.getMessage(), e.getMessage().contains("no-arg constructor"));
        }
    }

    private static ControllerMeta buildMeta(Object controller, String methodName,
            Class<?> paramType) throws Exception {
        ControllerBeanDefinition def = ControllerBeanBuilder.getControllerBeanDef();
        def.setObject(controller);
        Method m = controller.getClass().getMethod(methodName, paramType);
        return new ControllerMeta(def, m, new String[] { "GET" }, "/x");
    }

}
