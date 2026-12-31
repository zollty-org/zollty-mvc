# 视图渲染

Controller 方法返回 `View` 对象即完成渲染。内置多种视图实现，返回类型不受单一 ModelAndView 限制，也可以自定义扩展。

# 入门

内置视图一览（`org.zollty.framework.mvc.view`）：

| 视图类 | 用途 |
|--------|------|
| `JspView` | 转发到 JSP 渲染 |
| `JsonView` | 输出 JSON 字符串；`JsonView.of(Object)` 配合 `JsonSerializer` SPI 输出对象 |
| `HtmlView` | 直接输出 HTML |
| `TextView` | 输出纯文本 |
| `ForwardView` | 服务器端 forward |
| `RedirectView` | 客户端重定向 |
| `BlankView` | 空响应 |
| `ErrorView` | 错误响应（配合状态码） |
| `StaticResourceView` / `AbstractStaticResourceView` | 静态资源输出（Webjar 等场景的基础） |

最小用法：

```java
@RequestMapping("/hello-jsp")
public View helloJsp() { return new JspView("/lesson1/hello.jsp"); }

@RequestMapping("/hello-json")
public View helloJson() { return new JsonView(jsonString); }
```

# 基础

## Model 驱动

框架可自动把请求参数打包进 POJO（表单 → bean），基础类型参数自动注入，无需手工 `request.getParameter`。
配合 `@HttpParam(setAttr=true)` 可同时把参数写入 request attribute 供 JSP 使用（见 [controller.md](controller.md#基础)）。

## View 与 ViewHandler

- `View` 接口只有一个方法 `render(request, response)`——这是唯一的公开扩展点。
- `ViewHandler` / `RequestViewHandler` / `ViewHandlerFactory` 是框架内部的路由-渲染分发组件（`ViewHandlerFactory` 为包私有，不是扩展点）；请求处理完成后经 `doAtfer` 执行 `MvcAfter` 拦截器（见 [interceptor.md](interceptor.md)）。
- Controller 方法返回 `null` 表示"已在方法内直接写 response"；若此时 response 尚未提交，框架按 500 处理。

## JsonView.of(Object)：对象直接转 JSON

框架不内置 JSON 库。注册一个 `@Component` 的 `JsonSerializer` bean（或在应用初始化时调用 `JsonView.setJsonSerializer(...)`）后，Controller 可直接返回对象：

```java
@Component
public class MyJsonSerializer implements JsonSerializer {
    public String toJson(Object data) { ... }   // 内部可对接 jretty-json / Jackson / Fastjson 等
}

@RequestMapping("/user/{id}")
public View user(@URIParam("id") long id) {
    return JsonView.of(userService.getUser(id));   // 渲染时自动序列化
}
```

容器中存在多个 `JsonSerializer` 实现时，框架会忽略全部并输出告警，此时请手动调用 `JsonView.setJsonSerializer(...)` 指定。

# 高级：自定义 View

实现 `View` 接口即可接入渲染管线（输出 XML、Excel、二进制流等），参照 `JsonView` 的实现方式：

```java
public class XmlView implements View {

    private final String xml;

    public XmlView(String xml) { this.xml = xml; }

    @Override
    public void render(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Type", "application/xml; charset=UTF-8");
        PrintWriter writer = response.getWriter();
        try {
            writer.print(xml);
        } finally {
            writer.close();
        }
    }
}

// Controller 中直接返回
@RequestMapping("/data.xml")
public View data() { return new XmlView("<root>ok</root>"); }
```

要点：自行设置编码与 Content-Type，写完关闭流。StaticResourceView 系列是"Web 项目打包成 jar（Webjar）"能力的基础（见 [integration.md](integration.md)）。

# 参考

- 源码：`org.zollty.framework.mvc.view.*`、`org.zollty.framework.mvc.{View, ViewHandler}`
