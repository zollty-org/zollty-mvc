# 设计初衷与取舍

> 本文是背景解释，操作手册请看 [getting-started.md](../getting-started.md)。

## 为什么要有 ZolltyMVC（2013）

2013 年的时间点：Struts 逐渐被 SpringMVC 取代，RESTful 流行，SSH 霸主地位不再；Spring 越来越重，酝酿 4.x。
同期出现了两条轻量化路线：

- **Guice**：轻量 IoC 容器，快（号称比 Spring 快 100 倍）、无外部配置、注解驱动、几乎无学习成本——适合嵌入式或高性能但简单的项目。
- **国内轻量 Web 框架**：58 同城的 Argo、OSChina 的 JFinal，主打极速、简单、方便。

性能问题的实证：[达达科技 SpringMVC url mapping 性能测试](https://tech.imdada.cn/2015/12/23/springmvc-restful-optimize/)。

## 目标场景：中小型项目与嵌入式

作者做项目时先选了 SSH，但很快发现：框架与项目绑定过死——把项目嵌入其他工程，就要求对方也用同样的 SSH 架构甚至相同的 Spring 版本。
于是退回纯 Servlet，写了一套"Servlet 集中控制转发器"，配合反射与注解按 URI 自动定位 controller 方法——这就是 ZolltyMVC 的原型。

## 三条核心取舍

1. **够快 → controller 层做减法**：不支持 MultipartRequest、不使用代理（也因此不依赖 AspectJ/CGLIB），不追求大而全。
2. **够快 → 更快的 URI 匹配**：自研 ZolltyPathMatcher，比经典 AntPathMatcher 快约 10 倍（算法细节见 [AOP-design.md](../AOP-design.md)）。
3. **够简单 → API 直觉化**：如 `@RequestMapping("POST:/rest/api/login")` 这种"方法限定写在 value 里"的写法来自实际写代码时的灵感；
   命名上刻意沿用 Spring 习惯（@Controller/@RequestMapping），降低迁移学习成本。

实测对比（作者项目案例）：简单 OA 项目 ZolltyMVC 启动约 **320ms**，SpringBoot 约 **34s**。

## 与 Spring 的关系

刻意保留 Spring 的好习惯（注解命名、XML bean 风格），但容器和 MVC 独立实现、代码量小一个数量级，
可以与 Spring/Struts 在同一个 webapp 并存（详见 [features/integration.md](../features/integration.md)）。
