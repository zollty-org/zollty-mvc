# 拦截器与 Controller 层 AOP

ZolltyMVC 不依赖 AspectJ / CGLIB、不使用代理，但在 **Controller 层**提供了完整的切面能力：可在 Controller 方法执行的前、后、异常、渲染等阶段插入逻辑，也支持按 URI 匹配的通用拦截器。

# 入门

切面阶段的五个注解（`org.zollty.framework.mvc.aop.annotation`）：

| 注解 | 时机 | 对应接口 |
|------|------|----------|
| `@CBefore` | Controller 方法执行前 | `MvcBefore` |
| `@CAfter` | 执行后（渲染前） | `MvcAfter` |
| `@CAround` | 环绕 | `MvcAround` |
| `@CAfterThrow` | 抛出异常后 | `MvcAfterThrow` |
| `@CBeforeRender` | 渲染前 | `MvcBeforeRender` |

用法一：**方法 / 类级切面**。拦截器类实现对应接口并注册为 bean，在 Controller 类或方法上用注解引用：

```java
@Component
public class LogInterceptor implements MvcBefore { ... }

@Controller
@CBefore(LogInterceptor.class)          // 类级：作用于本 Controller 所有请求方法
public class UserController {

    @RequestMapping("/user/{name}")
    @CAround(MonitorInterceptor.class)  // 方法级：只作用于该方法，可与类级叠加
    public View hello() { ... }
}
```

所有 `@C*` 注解的 value 都是拦截器类的数组（可传多个）；同一处重复引用同一拦截器，启动即报错。

# 基础

## 通用 URI 拦截器

不逐个 Controller 标注、按 URI 模式全局生效（如全站登录校验）：拦截器类实现 Mvc* 接口并注册为 bean，类上加 `@AopMapping`：

```java
@Component
@AopMapping("/api/**")                  // 或带优先级："100:/api/**"
public class LoginCheckInterceptor implements MvcBefore { ... }
```

`@AopMapping` 规则（源码 `HttpRequestHandlerMapping.addAopIntercList`、`AopHandlerPattern`）：

- 仅类级（`@Target(TYPE)`），只有一个 `String[] value()` 属性，元素格式 `"[order:]uriPattern"`，order 缺省 100，数值小者先执行。
- 模式串不允许出现 `***`（连续 3 个星），匹配由 ZolltyPathMatcher 完成。
- **数组每个元素都独立生效**（1.9.0 修复：旧版注册循环覆盖同一 bean 的 pattern，实际只有最后一个元素生效）。
- 同一个拦截器 bean 若被多个模式同时命中，一次请求只执行一次（框架自动按 bean 去重）。

## 异步调用

README 提到"支持异步调用"，但当前源码中未找到对应 API。
> TODO（待作者确认）：是否为历史版本特性？若已移除，建议同步修改 README。

# 设计说明

为什么不用代理实现 AOP（避免 AspectJ/CGLIB 依赖、代理带来的问题），以及 URI 匹配算法的设计，见：

- [AOP-design.md](../AOP-design.md)（官方设计文档）
- [2019-Bean生命周期拦截器.md](../2019-Bean生命周期拦截器.md)（Bean 生命周期层面的拦截）
- [explanation/design-origin.md](../explanation/design-origin.md)（整体性能哲学）

# 参考

- 源码：`org.zollty.framework.mvc.aop.*`、`handler/support/AopHandlerPattern`、`ViewHandlerAopSupport`
- 注解解析器：`context/support/ControllerAopAnnotationParser`（类级 + 方法级注解绑定到 Method）
- AOP 定义元数据：`aop/bean/*BeanDefinition`、`ControllerAopDefinition`、`ControllerMethodAopMeta`
