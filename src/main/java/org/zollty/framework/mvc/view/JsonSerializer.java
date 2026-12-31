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

/**
 * JSON 序列化扩展点，供 {@link JsonView#of(Object)} 使用。
 * <p>
 * 框架本身不内置 JSON 库。应用只需注册一个实现了本接口的 @Component bean
 * （或调用 {@link JsonView#setJsonSerializer(JsonSerializer)}），即可使用
 * {@code JsonView.of(anyObject)} 输出 JSON。容器中存在多个实现时框架忽略全部，
 * 需手动指定。
 *
 * @author zollty
 * @since 1.9.0
 */
public interface JsonSerializer {

    /**
     * 将对象序列化为 JSON 字符串
     *
     * @param data 待序列化的对象
     * @return JSON 字符串
     */
    String toJson(Object data);

}
