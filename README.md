ZolltyMVC
==========================

[![CodeQL](https://github.com/zollty-org/zollty-mvc/actions/workflows/codeql.yml/badge.svg)](https://github.com/zollty-org/zollty-mvc/actions/workflows/codeql.yml)

**A lightweight Java MVC framework — one jar, sub-second startup, no heavyweight dependencies.** It can help development teams build **simple, portable, fast and flexible Java applications.**

一个 jar、亚秒级启动、无强制第三方依赖的轻量级 Java MVC 框架。
自 2013 年 6 月首个版本开源，持续维护迭代至今（当前 v1.9.0）。

## 主要特性

| 模块 | 特性 |
|------|------|
| **IoC / DI** | XML + 注解双模式；构造注入、属性注入、静态工厂 / 实例工厂方法生成 bean；集合类型、`${...}` 占位符、XML `<import>` 引入 |
| **Controller** | `@Controller` / `@RequestMapping`；`"POST:/uri"` 方法限定写法（GET/POST/PUT/DELETE/PATCH）；URI 模板变量 `{v}`（单段）与 `[v]`（多段）；`@URIParam` / `@HttpParam`（可直接绑定 `Part` 文件上传）；请求参数自动绑定 POJO |
| **URI 匹配** | 自研 **ZolltyPathMatcher**，比 Spring 使用的 AntPathMatcher 快约一个数量级；支持模糊匹配与 URI 参数提取 |
| **AOP / 拦截器** | Controller 层五阶段切面（`@CBefore` / `@CAfter` / `@CAround` / `@CAfterThrow` / `@CBeforeRender`）；**不依赖 AspectJ / CGLIB，零代理**；支持 URI 模式全局拦截器（order 排序，多模式数组） |
| **视图** | 9 种内置视图（JSP / JSON / HTML / Text / Forward / Redirect / Blank / Error / StaticResource）；`JsonView.of(Object)` 配合可插拔 `JsonSerializer` SPI 直接输出对象；自定义 View 只需实现一个 `render` 方法 |
| **集成与共存** | 可与 Spring、Struts 同一 webapp 并存；Servlet 可直接互转；Web 项目（class/html/css/js）打包为一个 jar 使用（Webjar）；可在 Android 上随 App 内嵌运行（无代理设计，Dalvik 上无需字节码插桩） |
| **扩展点** | `BeanFactory` / `BeanReader` / `HandlerMapping` / `View` / `JsonSerializer` / `ExceptionResolver` 均为可替换接口，框架组件只是默认实现 |

各特性的用法与完整示例见 [docs/features/](docs/features/ioc-di.md) 系列文档。

## 快速一览

```java
@Controller
public class HelloWorldController {

    @Inject                                   // IoC 容器注入
    private DiService diService;

    // 限定 POST，URI 模板参数
    @RequestMapping("POST:/user/{name}")
    public View hello(@URIParam("name") String name) {
        return new JsonView("{\"msg\":\"Hello " + name + "\"}");
    }
}
```

5 分钟上手：[docs/getting-started.md](docs/getting-started.md) · 完整可运行示例：[zollty-mvc-demo](https://github.com/zollty/zollty-mvc-demo)

## 关键优势，差异化特点

#### 1. Lightweight MVC Framework support RESTful web service （Easy and very efficient）

Only **one jar**, much more lightweight than Spring and Struts Framework! 强调一下：速度飞快！（一个案例：一个简单OA项目，用ZolltyMVC启动只需要320毫秒-“启动不足一秒”，而用SpringBoot启动需要34秒！）

Support REST-ful, nice url customization. Its URI matching algorithm is very efficient, tens times faster than AntPathMather (which Spring used).

The URI matching also support approximate matching（模糊匹配）, and extracting parameters from URI. There are many nice functions.

It's ease to use. Through long term practice and research, after many improvements, we have taken that flexibility to extremes! Its usage is much easier than Spring or Struts Framework, you will like it!

#### 2. Dependency Injection and Inversion of Control （Concise and Powerful）

ZolltyMVC Framework support Java Beans management, through xml config or code annotation you can define bean instances, and inject bean instances into other bean instances. 

#### 3. Interceptor and Aspect-Oriented Programming （Practical）

ZolltyMVC Framework does not dependency on AspectJ and CGLIB, so we don't use proxy which may cause many problems. But we still support Aspect-Oriented Programming at controller layer. You can define interceptors base on Java annotation at any controller method. Interceptors can be defined at any stage of the execution of the controller method (before, after, after throwing exception, and so on).

The Framework also support to define common interceptors matched the special URIs. And support asynchronous call.

See [ZolltyMVC AOP Design](https://github.com/zollty-org/zollty-mvc/blob/master/docs/AOP-design.md) for more details.


#### 4. Model Driven and multiple Views （Powerful and flexible）

ZolltyMVC Framework can automatic packaging request parameters into 'POJO' beans. So you can package form parameters into a Java bean. It also support primitive type automatic injection.

ZolltyMVC Framework provide many views to use. Like JspView, JsonView, HtmlView, ForwardView and so on. You can also customize and extend Views. Its usage is more flexible than Spring's ModelAndView because in SpringMVC, the returned View cannot be of many types.


#### 5. 易于扩展、定制、迁移和集成

ZolltyMVC是在"Servlet集中控制转发器"基础上演变而来的，设计时特别考虑了它和Servlet的互相转换，以及和Struts、Spring等框架的同时存在和兼容。

1. 兼容Servlet，Servelt可以直接转换成ZolltyMVC的Controller，反之也不难。
2. 可以和Spring，Struts框架并存。（SpringMVC+Struts兼容并不是很好，比如存在WAS下的".do"的问题，而ZolltyMVC+Struts则兼容很好）
3. 支持 Webjar，使用ZolltyMVC可以将web项目（包括class、html、picture、css、js）打包成一个jar，例如阿里的druid-monitor，如果使用ZolltyMVC的话，则完全不用再自己去写控制Servlet、HTML、CSS、JS的代码。
4. ZolltyMVC框架预留了很多扩展和自定义的空间，许多组件框架只是提供了默认实现而已，如果需要个性化，则继承、实现、重载、重写都很方便。

另外，ZolltyMVC**刻意**保留了部分比较好的Spring的使用习惯（比如@Controller和@RequestMapping的命名），有Spring使用经验的人，掌握ZolltyMVC只是分分钟的事。

### 6. Big news! ZolltyMVC support run on Android system！！！（Since v1.7）

目前Android运行Java Web服务器，主要是使用jetty（i-jetty）。

Spring等重型框架，是没办法在Android Java Web下运行的。

ZolltyMVC框架能替代SpringMVC的绝大多数常用功能！  

得益于ZolltyMVC的简洁、灵活和高可DIY性，自1.7版本，它已经可以完美运行在Android系统上（从 Android 1.6 到最新的 Android 9.0 都可以）。

--------------------------

## ZolltyMVC设计初衷（2013）

#### 1. SSH框架的地位不在，Spring越来越复杂，支持RESTful的轻量级框架开始发展

时值2013年，当时Struts已经逐渐被SpringMVC替代，随着RESTful的流行，许多支持RESTful的框架出现，SSH框架的霸主地位不在，Spring也面临着越来越重的包袱，开始酝酿全新的4.x版本。更为轻量级的框架逐渐出现在生产项目中，比如Google推出的[Guice](https://github.com/google/guice)，是一款轻量级的Java Ioc容器，它的描述如下：

  1. 速度快，号称比spring快100倍。
  2. 无外部配置(如需要使用外部可以可以选用Guice的扩展包)，完全基于annotation特性，支持重构，代码静态检查。
  3. 简单，快速，基本没有学习成本。

Guice和Spring各有所长，Guice更适合与嵌入式或者高性能但项目简单的方案。

Spring性能问题案例：[达达科技对SpringMVC url mapping的一次性能测试](https://tech.imdada.cn/2015/12/23/springmvc-restful-optimize/)

同样，还有58同城开源的轻量级Web框架[Argo](https://github.com/58code/Argo)，同时期在OSChina开源的[JFinal](https://www.oschina.net/p/jfinal)，主打特点是极速、简单、方便，目前已经被业界广泛使用。

#### 2. ZolltyMVC主打中小型项目，特别是嵌入式项目

刚开始在做项目时，我们选择了SSH框架，但是随后很快意识到，SSH框架和项目绑定死了，如果要把我们的项目嵌入到其他项目中，则必须要求其他项目也采用一样的SSH架构，甚至要求使用的Spring版本一样。

所以，我们摒弃了SSH和SpringMVC，我们的项目开始只用Servlet！但是Servlet使用起来确实不太方便，我便编写了一套Servlet集中控制转发器，再配合Java的反射机制、注解机制，自动根据访问的uri寻找对应的controller和method。这就是ZolltyMVC的原型。

#### 3. ZolltyMVC不追求大而全，只把简洁、高效和实用做到极致

ZolltyMVC相比其他框架，没有历史包袱，要足够简单、实用、高效，所以在这些方面下足了功夫。

  1.  ZolltyMVC要足够快，那就不能像Spring那样，在controller层添加那么多东西，ZolltyMVC不支持MultipartRequest，也不支持代理，不追求大而全，只追求实用和简洁，彻底地提高性能。
  2.  ZolltyMVC要足够快，那就要有更快的URI匹配算法，Spring采用的AntPathMather还是太慢了，我花了很多心思，写出来了一个全新的URI匹配算法（命名为ZolltyPathMather），比经典的AntPathMather还要快10倍！
  3.  ZolltyMVC要足够简单、足够顺手，让开发者无需记忆太多API，写起代码来飞快。经过我不断的尝试和改进，许多功能和API达到了简洁易用的效果。比如限制Controller的某个方法只能通过POST方式访问，则在Method上直接注解定义为：@RequestMapping("POST:/rest/api/login")，`这个独创的方法来源于写代码时的灵感`。另外，之所以采用了像RequestMapping这样的名字，其实是为了和Spring的使用习惯保持一致，让新手容易上手。



## 为什么不是"又一个 Spring"

- **体量**：一个 jar 覆盖 IoC + MVC + 拦截器 + 视图，无强制第三方依赖（不引 AspectJ、CGLIB、JSON 库）
- **速度**：作者真实项目实测——简单 OA 项目 ZolltyMVC 启动 **320ms**，SpringBoot 启动 **34s**
- **可读**：整个框架一个人一下午能读完源码，行为看得见、问题摸得着
- **零成本迁移**：刻意沿用 Spring 的使用习惯（`@Controller` / `@RequestMapping` 命名一致），Spring 用户上手只差改 import

**适用**：中小型项目、嵌入式 / 内嵌场景（包括 Android 内嵌）、需要秒级启动的服务、教学与架构研读。
**不适用**：需要 Spring 生态全家桶（Security / Cloud / 事务全家桶）的大型企业项目。


## 文档

* 入门与学习路径：[docs/getting-started.md](docs/getting-started.md)
* 功能文档：[IoC/DI](docs/features/ioc-di.md) · [Controller 与路由](docs/features/controller.md) · [视图](docs/features/views.md) · [拦截器与 AOP](docs/features/interceptor.md) · [集成与共存](docs/features/integration.md)
* 设计说明：[设计初衷与取舍](docs/explanation/design-origin.md) · [AOP 设计](docs/AOP-design.md)
* XML Schema（配置校验用）：http://assets.zollty.com/misc/p/schema/zolltymvc-beans-1.3.xsd

License
--------------------------

ZolltyMVC is Open Source software released under the [Apache License, Version 2.0](http://www.apache.org/licenses/LICENSE-2.0).

> 历史版本（v1.8.2 及更早）以 [GPL 2.0](http://www.gnu.org/licenses/old-licenses/gpl-2.0.html) 发布，按其原授权仍有效。

Contribution
--------------------------

We are actively looking for contributors, so if you have any ideas, bug reports, or patches you would like to contribute please do not hesitate to do that.

Author(s):

* zollty (Zollty Tsou) <zolltytsou@gmail.com>
