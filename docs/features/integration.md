# 集成与共存

ZolltyMVC 从"Servlet 集中控制转发器"演化而来，设计上刻意保留了与 Servlet 生态和其他框架的互操作性。

# 与 Servlet 互转

- Servlet 可以直接改造成 ZolltyMVC 的 Controller，反之也不难（ DispatcherServlet 基于 HttpServlet，见 [controller.md](controller.md#入门)）。
- `WebContainerDefaultServlet` 支持把未匹配请求交还容器默认 Servlet，便于渐进式迁移旧项目。

# 与 Spring / Struts 共存

- 可与 Spring、Struts 同一个 webapp 并存（SpringMVC 与 Struts 共存存在的经典冲突问题，ZolltyMVC 不存在）。
- 保留了 Spring 的使用习惯（`@Controller`、`@RequestMapping` 命名一致），Spring 用户迁移成本低。

# Webjar：Web 项目打包成 jar

借助 `StaticResourceView`（见 [views.md](views.md)），可以把整个 web 项目（class、html、css、js、图片）打包成一个 jar 分发，
使用方无需再写控制 Servlet 和静态资源的代码。典型案例：阿里的 druid-monitor 打包为 webjar 使用。

# Android

自 v1.7 起，ZolltyMVC 可运行在 Android 系统（Android 1.6 ~ 9.0），配合 i-jetty 等在移动端跑 Java Web 服务。
Spring 等重型框架无法在此环境运行，ZolltyMVC 的轻量特性在这里是刚需。

# 其他集成工具

`org.zollty.framework.ext` 提供：

- `JndiTemplate` / `JndiCallback`：JNDI 访问封装
- `JndiDataSourceCreator`：从 JNDI 创建数据源

# 参考

- 设计初衷（为何强调兼容与迁移）：[explanation/design-origin.md](../explanation/design-origin.md)
