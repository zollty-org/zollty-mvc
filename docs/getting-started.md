# ZolltyMVC 文档导航（学习路径）

> 文档组织规范见 [docs-writing-guide](https://github.com/zollty-org/zollty-mvc)（本仓库遵循"一个功能一个家"原则）。
> 各功能的完整说明都在 `docs/features/` 下的对应文档中，本文只做路径索引，不复制内容。

## 建议学习顺序

1. **快速感受**：先看 [README](../README.md) 的 controller demo（10 分钟）
2. **动手跑通**：clone [zollty-mvc-demo](https://github.com/zollty/zollty-mvc-demo)，本地跑起来
3. **按需深入各功能**（每个文档内部按 入门 → 基础 → 高级 → 参考 分层）：

| 功能 | 文档 | 一句话说明 |
|------|------|-----------|
| IoC / DI 容器 | [features/ioc-di.md](features/ioc-di.md) | XML / 注解两种方式定义和注入 bean |
| Controller 与路由 | [features/controller.md](features/controller.md) | @Controller、@RequestMapping、URI 参数提取 |
| 视图渲染 | [features/views.md](features/views.md) | JspView / JsonView / TextView 等内置视图及自定义 |
| 拦截器与 AOP | [features/interceptor.md](features/interceptor.md) | Controller 层切面：@CBefore / @CAround 等 |
| 集成与共存 | [features/integration.md](features/integration.md) | 与 Servlet / Spring / Struts 共存、Webjar、Android |

## 背景与设计

- 框架的设计初衷与性能取舍：[explanation/design-origin.md](explanation/design-origin.md)
- URI 匹配算法与拦截器 AOP 的设计：[AOP-design.md](AOP-design.md)（早期设计文档，仍然有效）

## 历史文档

`docs/` 下还有若干 2013–2019 年的原始文档（ControllerDemo.md、XmlBeanConfig.md 等），
已在新功能文档中以"参考/延伸阅读"形式链接，原文件保持原位不做搬迁。
