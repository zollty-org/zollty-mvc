# Controller 与路由

一个 jar 内置的轻量 MVC：通过 `DispatcherServlet` 集中转发，用注解把 URI 映射到 Controller 方法，支持 RESTful 风格、URI 参数提取和方法级请求限定。

# 入门

```java
@Controller
public class HelloWorldController {

    @RequestMapping("/hello-json")
    public View helloJson() {
        return new JsonView(jsonString);
    }

    // 限定 GET 方法访问
    @RequestMapping("GET:/hello-jsp")
    public View helloJsp() {
        return new JspView("/lesson1/hello.jsp");
    }

    // 从 URI 提取参数
    @RequestMapping("/user/{name}")
    public View helloSomeOne(@URIParam("name") String name) {
        return new TextView("Hello " + name);
    }
}
```

## web.xml 启动配置

```xml
<context-param>
  <param-name>_zollty_mvc_context</param-name>
  <param-value>classpath:zollty-mvc.xml</param-value>
</context-param>

<listener>
  <listener-class>org.zollty.framework.mvc.ContextLoaderListener</listener-class>
</listener>

<servlet>
  <servlet-name>zollty-mvc</servlet-name>
  <servlet-class>org.zollty.framework.mvc.DispatcherServlet</servlet-class>
</servlet>
<servlet-mapping>
  <servlet-name>zollty-mvc</servlet-name>
  <url-pattern>/</url-pattern>
</servlet-mapping>
```

> 说明：`_zollty_mvc_context` 为源码 `ContextLoader.CONFIG_LOCATION_PARAM`，缺省即 `classpath:zollty-mvc.xml`（可省略）。

### url-pattern 怎么选

框架在 `DispatcherServlet` 内自行匹配路由：`servletURI = requestURI − contextPath`，与容器怎么映射 Servlet 无关，所以 web.xml 用哪种 url-pattern 都可以：

- `"/"`：RESTful 推荐。未匹配请求（含静态资源）由 `WebContainerDefaultServlet` 交还容器默认 Servlet，不会卡死。
- `"*.do"` 等后缀：传统风格，与容器内其他 Servlet 无缝共存。
- `"/api/*"` 等前缀：可用，但 `@RequestMapping` 的值必须带上该前缀（如 `/api/user`），因为匹配基准是去掉 contextPath 后的完整路径。

分发细节：GET/POST/PUT/DELETE/PATCH 都进统一入口；未匹配返回 404（ErrorView）；Controller 方法返回 null 且 response 未提交时按 500 处理。

# 基础

## 方法级请求限定

`@RequestMapping` 的 value 支持 `方法:URI` 前缀写法（源码 `mvc/annotation/RequestMapping.java`）：

```java
@RequestMapping("POST:/rest/api/login")   // 只允许 POST
@RequestMapping("GET:/user/{name}")       // 只允许 GET
@RequestMapping("/open/api")              // 不限定方法
```

## URI 参数与 HTTP 参数

| 注解 | 用途 | 签名 |
|------|------|------|
| `@URIParam("name")` | 提取 URI 模板变量 | `String value()` |
| `@HttpParam("key")` | 取请求参数 | `String value()`；`boolean setAttr()` 默认 true（同时放入 request attribute） |

> URI 变量值会自动按 UTF-8 做 URL 解码（如 `%20` → 空格、中文正常还原）；路径中的字面 `+` 保留不变。`@URIParam` 只支持基础类型（int/long/String 等）。
> 直接写成字面的路由（如 `@RequestMapping("/首页")`）同样能匹配 percent-encoded 的请求（`/%E9%A6%96%E9%A1%B5`）。

## 文件上传（Servlet 3.0+）

`@HttpParam` 可直接绑定 `javax.servlet.http.Part`，零新增依赖：

```java
@RequestMapping("POST:/upload")
public View upload(@HttpParam("file") Part file) {
    // file 为上传的文件，file.getInputStream() 读内容，file.getSubmittedFileName() 取文件名
}
```

web.xml 中需给 DispatcherServlet 加上 `<multipart-config>`（否则部分容器不解析 multipart 请求）：

```xml
<servlet>
  <servlet-name>zollty-mvc</servlet-name>
  <servlet-class>org.zollty.framework.mvc.DispatcherServlet</servlet-class>
  <multipart-config>
    <max-file-size>10485760</max-file-size>
    <max-request-size>20971520</max-request-size>
  </multipart-config>
</servlet>
```

> 需要 Servlet 3.0+ 容器（Tomcat 7+）；不使用上传功能时，框架其余功能在 Servlet 2.5 容器上不受影响。

## 全局异常解析（ExceptionResolver）

注册一个 `@Component`（或 XML）的 `ExceptionResolver` bean，即可统一把 Controller 异常转成自定义 View：

```java
@Component
public class MyExceptionResolver implements ExceptionResolver {
    public View resolveException(HttpServletRequest req, HttpServletResponse resp,
            Object handler, Throwable ex) {
        return new JsonView("{\"errorCode\":\"E1\",\"errorMsg\":\"...\"}");  // 返回 null 则走默认 500 ErrorView
    }
}
```

执行时机：`@CAfterThrow` 切面之后、默认 500 ErrorView 之前；容器中存在多个实现时框架忽略全部并告警。

## URI 匹配

路由匹配由自研的 ZolltyPathMatcher 完成，支持模糊匹配，性能比 AntPathMatcher（Spring 使用）快约一个数量级。
算法设计见 [AOP-design.md](../AOP-design.md) 与 [设计说明](../explanation/design-origin.md)。

URI 模板语法（源码 `ViewHandlerFactory.parseUriParams` / `ControllerHandlerPattern`）：

| 写法 | 含义 |
|------|------|
| `/user/{name}` | `{v}` 匹配单段路径，变量名对应 `@URIParam("v")` |
| `/file/[dir]` | `[v]` 匹配多段路径（如 `a/b/c`），同样可注入 `@URIParam` |
| 相邻变量必须有分隔符 | `/{v1}-{v2}` 合法；`/{v1}{v2}` 启动直接报错 |

另外 `@Controller("prefix")` 的 value 是类级 URI 前缀，会拼接到该类所有方法 `@RequestMapping` 的值前面。

# 高级

- `HandlerMapping`（`org.zollty.framework.mvc.handler`）是路由查找的抽象，默认实现 `HttpRequestHandlerMapping`；自定义映射策略可实现该接口。
- `WebContainerDefaultServlet` 可把未匹配的请求交还容器默认 Servlet 处理（静态资源等场景）。
- Controller 类同样参与 IoC 容器，可 `@Inject` 其他 bean（见 [ioc-di.md](ioc-di.md)）。

# 参考

- 源码入口：`org.zollty.framework.mvc.{DispatcherServlet, ContextLoaderListener, handler.*, annotation.*}`
- 旧版详解：[ControllerDemo.md](../ControllerDemo.md)
- 完整可运行示例：[zollty-mvc-demo](https://github.com/zollty/zollty-mvc-demo)
