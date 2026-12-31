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
package org.zollty.framework.mvc;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 全局异常解析扩展点：Controller 方法抛出异常时，统一决定返回给前端的 View。
 * <p>
 * 应用只需注册一个实现了本接口的 @Component bean（或 XML bean）。
 * 执行时机：位于 @CAfterThrow 切面之后、框架默认的 500 ErrorView 之前；
 * 返回 null 表示交给框架默认处理。
 * <p>
 * 容器中存在多个实现时框架忽略全部。
 *
 * @author zollty
 * @since 1.9.0
 */
public interface ExceptionResolver {

    /**
     * 解析 Controller 抛出的异常，决定响应内容
     *
     * @param request 当前请求
     * @param response 当前响应
     * @param handler 抛出异常的 Controller 方法（java.lang.reflect.Method）
     * @param ex 抛出的异常（已从 InvocationTargetException 中解包）
     * @return 用于响应的 View；返回 null 表示走框架默认的 500 ErrorView
     */
    View resolveException(HttpServletRequest request, HttpServletResponse response,
            Object handler, Throwable ex);

}
