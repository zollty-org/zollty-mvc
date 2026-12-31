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

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;

/**
 * 隔离 Servlet 3.0+ 的 Part API（getPart）。
 * 全框架只有本类引用 Part 相关 API，应用未使用文件上传时，
 * Servlet 2.5 容器不会加载本类，可照常运行。
 *
 * @author zollty
 * @since 1.9.0
 */
class PartParamResolver {

    private PartParamResolver() {
    }

    /**
     * 取 multipart 请求中的上传文件（javax.servlet.http.Part）
     *
     * @return 无对应 part 时返回 null
     */
    static Object getPart(HttpServletRequest request, String name)
            throws ServletException, IOException {
        return request.getPart(name);
    }

}
