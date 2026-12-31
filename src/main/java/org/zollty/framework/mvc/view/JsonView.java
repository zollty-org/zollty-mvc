/* 
 * Copyright (C) 2013-2015 the original author or authors.
 * 
 * Licensed under the Apache License, Version 2.0 (the "License").
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *     http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * Create by ZollTy on 2013-8-05 (http://blog.zollty.com, zollty@163.com)
 */
package org.zollty.framework.mvc.view;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.zollty.framework.core.config.IApplicationConfig;
import org.zollty.framework.mvc.View;
import org.zollty.framework.util.MvcUtils;

/**
 * @author zollty
 * @since 2013-8-05
 */
public class JsonView implements View {

    private static String encoding;
    private static volatile JsonSerializer jsonSerializer;

    /** 预渲染好的JSON字符串 */
    private final String jsonStr;
    /** 待序列化对象（JsonView.of 方式创建时使用） */
    private final Object jsonData;

    public JsonView(String jsonStr) {
        this.jsonStr = jsonStr;
        this.jsonData = null;
    }

    private JsonView(Object jsonData) {
        this.jsonStr = null;
        this.jsonData = jsonData;
    }

    /**
     * 输出对象对应的JSON（由注册的 JsonSerializer 序列化）。
     * 框架不内置JSON库，需注册一个 @Component 的 JsonSerializer bean，
     * 或调用 {@link #setJsonSerializer(JsonSerializer)}，否则渲染时报错。
     *
     * @param data 待序列化的对象
     * @since 1.9.0
     */
    public static JsonView of(Object data) {
        return new JsonView(data);
    }

    public String getJsonStr() {
        return jsonStr;
    }

    @Override
    public void render(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (jsonStr != null) {
            renderJsonStr(jsonStr, response);
        }
        else {
            // JsonView.of(null) 也交给序列化器处理（约定输出 "null"），而不是渲染成空 body
            renderJsonStr(toJsonString(jsonData), response);
        }
    }

    private void renderJsonStr(String json, HttpServletResponse response)
            throws ServletException, IOException {
        response.setCharacterEncoding(getEncoding());
        response.setHeader("Content-Type", "application/json; charset=" + getEncoding());
        PrintWriter writer = response.getWriter();
        try {
            writer.print(json);
        } finally {
            MvcUtils.IOUtil.closeIO(writer);
        }
    }

    private static String toJsonString(Object data) {
        JsonSerializer serializer = jsonSerializer;
        if (serializer == null) {
            throw new IllegalStateException(
                    "JsonView.of(Object) requires a JsonSerializer. Register one @Component bean "
                            + "implementing org.zollty.framework.mvc.view.JsonSerializer, "
                            + "or call JsonView.setJsonSerializer(serializer).");
        }
        return serializer.toJson(data);
    }

    /**
     * 注册 JSON 序列化器（供 {@link #of(Object)} 使用）；
     * 容器中唯一的 JsonSerializer bean 会被框架自动注册
     * @since 1.9.0
     */
    public static void setJsonSerializer(JsonSerializer serializer) {
        JsonView.jsonSerializer = serializer;
    }

    public static JsonSerializer getJsonSerializer() {
        return jsonSerializer;
    }

    public static void setEncoding(String encoding) {
        JsonView.encoding = encoding;
    }

    public static String getEncoding() {
        if (JsonView.encoding == null) {
            setEncoding(IApplicationConfig.DEFAULT_VIEW_ENCODING);
        }
        return encoding;
    }
}