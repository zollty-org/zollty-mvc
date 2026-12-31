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
 * Create by ZollTy on 2015-7-23 (http://blog.zollty.com, zollty@163.com)
 */
package org.zollty.framework.mvc.view;

import java.io.IOException;
import java.util.Date;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.zollty.framework.mvc.View;
import org.zollty.framework.util.MvcUtils;
import org.jretty.log.LogFactory;
import org.jretty.log.Logger;

/**
 * 
 * @author zollty
 * @since 2015-7-23
 */
public class ErrorView implements View {
    
    private static final Logger LOG = LogFactory.getLogger(ErrorView.class);

    private static String errorPage;

    protected Throwable e;
    protected String msg;
    protected int status = -1;
    
    public static final String HTTP_ERR_500_INNER_ERR = "Server internal error.";
    public static final String HTTP_ERR_500_RESPONSE_NOT_COMMIT = "Server internal error. Response not commit.";
    public static final String HTTP_ERR_500_RENDER_ERR = "View render error.";
    public static final String HTTP_ERR_500_CTRLLER_ERR = "Controller Method invoke error.";
    public static final String HTTP_ERR_500_BEFORE_ERR = "AOP Before Method invoke error.";
    
    /**
     * @param status HTTP错误代码
     * @param e 要记录日志的异常
     * @param msg 要显示在页面上的内容
     */
    public ErrorView(int status, Throwable e, String msg) {
        this.status = status;
        this.e = e;
        this.msg = msg;
    }

    @Override
    public void render(HttpServletRequest request, HttpServletResponse response) {
        
        try {
            View v = getErrorView(request, response);
            if (null != v)
                v.render(request, response);
        }
        catch (Throwable e) {
            LOG.error(e, "the last invoke failed! ");
            try {
                response.sendError(status);
            }
            catch (IOException e1) {
                LOG.debug(e1, "response.sendError() failed! ");
            }
        }

    }
    
    /**
     * 返回指定的错误页面视图对象
     */
    private View getErrorView(HttpServletRequest request, HttpServletResponse response) {
        if (status != -1) {
            response.setStatus(status);
            // 不标记http的错误信息。也就是说返回的不管是什么status，都是success的
            // try { response.sendError(status);
            // } catch (IOException e1) { log.debug("response.sendError() failed! ",e1); }
        }

        boolean isAjaxRequest = MvcUtils.WebUtil.isAjaxRequest(request);
        if (!isAjaxRequest && errorPage != null) {
            request.setAttribute("e", e);
            request.setAttribute("msg", msg);
            return new JspView(errorPage);
        }
        
        if (isAjaxRequest) {
            return new JsonView( defaultJsonErrorInfo() );
        }
        
        return new HtmlView( defaultErrorPage() );
    }
    
    

    // ~---------------------------------
    
    /** 形如 {"errorCode":"z-ds7eq","errorMsg":"HTTP ERROR 500 java.lang.ArithmeticException: / by zero"} */
    private String defaultJsonErrorInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("HTTP ERROR ");
        sb.append(status == -1 ? "" : Integer.toString(status));
        if (MvcUtils.StringUtil.isNotEmpty(msg)) {
            sb.append(" ");
            sb.append(msg);
        }
        if (e != null) {
            sb.append(" ");
            sb.append(MvcUtils.ExceptionUtil.getExceptionProfile(e, 200));
        }
        String errorCode = "z-" + MvcUtils.RandomUtil.getRadomStr09az(5);
        // 记录错误信息
        // [MVC ERROR]: [z-ds7eq] Controller Method invoke error. java.lang.ArithmeticException: / by zero
        if ( status==HttpServletResponse.SC_INTERNAL_SERVER_ERROR && LOG.isDebugEnabled()) {
            LOG.error("[MVC ERROR]: [{}] {} {}", errorCode, msg, MvcUtils.ExceptionUtil.getStackTraceStr(e));
        }

        return "{\"errorCode\":\"" + errorCode + "\",\"errorMsg\":\""
                + jsonEscape(sb.toString()) + "\"}";
    }

    /**
     * JSON 字符串转义：异常消息可能含有引号、换行、反斜杠等字符，
     * 不转义会产出非法 JSON（errorMsg 可控时还会造成 JSON 注入）。
     */
    private static String jsonEscape(String s) {
        StringBuilder sb = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
            case '"': sb.append("\\\""); break;
            case '\\': sb.append("\\\\"); break;
            case '\b': sb.append("\\b"); break;
            case '\f': sb.append("\\f"); break;
            case '\n': sb.append("\\n"); break;
            case '\r': sb.append("\\r"); break;
            case '\t': sb.append("\\t"); break;
            default:
                if (c < 0x20) {
                    sb.append(String.format("\\u%04x", (int) c));
                }
                else {
                    sb.append(c);
                }
            }
        }
        return sb.toString();
    }
    
    
    private String defaultErrorPage() {

        String errorCode = null;
        // 记录错误信息
        // [MVC ERROR]: [z-ds7eq] Controller Method invoke error. java.lang.ArithmeticException: / by zero
        if (status == HttpServletResponse.SC_INTERNAL_SERVER_ERROR && LOG.isDebugEnabled()) {
            errorCode = "z-" + MvcUtils.RandomUtil.getRadomStr09az(5);
            LOG.error("[MVC ERROR]: [{}] {} {}", errorCode, msg,
                    MvcUtils.ExceptionUtil.getStackTraceStr(e));
        }

        StringBuilder ret = new StringBuilder();
        ret.append("<!DOCTYPE html><html><head><title>Server Error ")
                .append(status == -1 ? "" : Integer.toString(status))
                .append("</title></head><body>").append("<h2>HTTP ERROR ")
                .append(status == -1 ? "" : Integer.toString(status)).append("</h2><div>");

        if (MvcUtils.StringUtil.isNotEmpty(msg)) {
            ret.append(MvcUtils.StringUtil.simpleHtmlEscape(MvcUtils.PathUtil.decodeUriValue(msg)));
        }
        if (e != null) {
            // 异常详情不拼进 javascript: URL（存在被反斜杠等字符绕过转义的 XSS 风险），
            // 仅展示错误码，详情看服务端日志或自定义 errorPage（e 已放入 request attribute）
            ret.append("&nbsp;(Error Code: ")
                    .append(errorCode != null ? errorCode : Integer.toString(status))
                    .append(", see server log)");
        }

        ret.append("</div><hr/>")
                .append("<div style=\"font-style: italic; font-family: Baskerville, 'Group Old Style', Palatino, 'Book Antiqua', serif;\">")
                .append("<small>Created-By: ZolltyMVC Framework ")
                .append(MvcUtils.DATEFORMAT.format(new Date()))
                .append("</small></div></body></html>");

        return ret.toString();
    }

    public static String getErrorPage() {
        return errorPage;
    }

    public static void setErrorPage(String errorPage) {
        ErrorView.errorPage = errorPage;
    }

}
