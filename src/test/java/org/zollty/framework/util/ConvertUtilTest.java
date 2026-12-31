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
package org.zollty.framework.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

import org.junit.Test;
import org.zollty.framework.util.MvcUtils;

/**
 * ConvertUtil 对不支持的目标类型必须显式报错
 * （旧版按字符串内容"猜类型"，Date 等类型永远得到错误结果）
 *
 * @author zollty
 * @since 1.9.0
 */
public class ConvertUtilTest {

    @Test
    public void testSupportedTypes() {
        assertEquals(Integer.valueOf(123), MvcUtils.ConvertUtil.convert("123", int.class));
        assertEquals("abc", MvcUtils.ConvertUtil.convert("abc", String.class));
        assertEquals(Boolean.TRUE, MvcUtils.ConvertUtil.convert("true", boolean.class));
        assertEquals("abc", MvcUtils.ConvertUtil.convert("abc", "java.lang.String"));
        assertEquals(Long.valueOf(9), MvcUtils.ConvertUtil.convert("9", "long"));
    }

    @Test
    public void testUnsupportedTypeThrows() {
        try {
            MvcUtils.ConvertUtil.convert("123", java.util.Date.class);
            fail("expected IllegalArgumentException");
        }
        catch (IllegalArgumentException expected) {
        }
        try {
            MvcUtils.ConvertUtil.convert("abc", "java.util.Date");
            fail("expected IllegalArgumentException");
        }
        catch (IllegalArgumentException expected) {
        }
    }

    @Test
    public void testGuessFallbackForNullTypeName() {
        // 兼容历史用法：XML <property value="..."/> 不指定 type 属性时按内容猜基础类型
        assertEquals(Integer.valueOf(180), MvcUtils.ConvertUtil.convert("180", (String) null));
        assertEquals("abc", MvcUtils.ConvertUtil.convert("abc", (String) null));
        assertNull(MvcUtils.ConvertUtil.convert(null, (String) null));
    }

    @Test
    public void testNullValueOnStringTypeReturnsNull() {
        assertNull(MvcUtils.ConvertUtil.convert(null, String.class));
    }

}
