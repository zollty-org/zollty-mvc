# IoC / DI 容器

ZolltyMVC 内置一个轻量 BeanFactory，支持 XML 和注解两种方式定义 bean，并支持属性注入、构造注入、工厂方法生成等高级用法。

# 入门

## 注解方式

```java
@Component
public class DiServiceImpl implements DiService { ... }

@Controller
public class HelloWorldController {

    @Inject                    // 按类型注入
    private DiService diService;

    @Inject("diService")       // 按 bean id 注入
    private DiService anOtherDiService;
}
```

## XML 方式

```xml
<bean id="jack" class="com.zollty.mvcdemo.beans.Student">
  <property name="name" value="jack" />
  <property name="clasz" ref="clasz0732" />
</bean>
```

容器随 Web 应用由 `ContextLoaderListener` 启动（见 [controller.md](controller.md#参考) 的 web.xml 示例）；
配置文件位置由 ServletContext init-param `_zollty_mvc_context` 指定，缺省为 `classpath:zollty-mvc.xml`。

# 基础

## XML 支持的完整定义方式

以下示例均来自 README，均为已支持特性：

- **类型自动识别 + ref 引用**：`<property name="clasz" ref="clasz0732" />` 或 `<ref bean="..."/>` 标签
- **集合类型**：List / Map / Array / Set

  ```xml
  <bean id="shelf" class="com.zollty.mvcdemo.beans.BookShelf">
    <property name="books">
      <list><value>spring</value><value>docker</value></list>
    </property>
  </bean>
  ```

- **构造函数生成实例**

  ```xml
  <bean id="foo" class="com.zollty.mvcdemo.beans.Foo">
    <constructor><value>180</value><value>jdbc/zollty</value></constructor>
  </bean>
  ```

- **静态工厂方法**：`class` 写成 `完整类名#方法名`

  ```xml
  <bean id="foo" class="com.zollty.mvcdemo.StaticBuilder#buildFoo">
    <constructor><value>180</value></constructor>
  </bean>
  ```

- **实例工厂方法（引用已有 bean）**：`class` 写成 `beanId#方法名`

  ```xml
  <bean id="fooBuilder" class="com.zollty.mvcdemo.FooBuilder" />
  <bean id="foo" class="fooBuilder#build">
    <constructor><value>black</value><value>260.01</value></constructor>
  </bean>
  ```

- **实例工厂方法（自动实例化宿主 bean）**

  ```xml
  <bean id="car" class="com.zollty.mvcdemo.CarFactory#build">
    <property name="color" value="black" />
    <constructor><ref bean="driver" /></constructor>
  </bean>
  ```

- **引入其他 XML 文件**

  ```xml
  <import resource="classpath:unittest-beans-2.xml" />
  ```

- **值支持 `${...}` 占位符**，写入时自动做类型转换（源码 `SystemPlaceHolderUtils` + `ConvertUtil`）

* 支持类型自动识别，支持 ref 属性 或者 ref标签 引入其他bean

```xml
  <bean id="jack" class="com.zollty.mvcdemo.beans.Student">
    <property name="name" value="jack" />
    <property name="clasz" ref="clasz0732" />
  </bean>
  
  <bean id="clasz0732" class="com.zollty.mvcdemo.beans.Class">
    <property name="id" value="10045348540" />
    <property name="name" value="07-3-1" />
  </bean>
```

* 支持数组（List）、Map、Array、Set等

```xml
  <bean id="shelf" class="com.zollty.mvcdemo.beans.BookShelf">
    <property name="id" value="0732" />
    <property name="books">
      <list>
        <value>spring</value>
        <value>docker</value>
      </list>
    </property>
  </bean>
```

* 支持构造函数（Constructor）生成bean实例

```xml
  <bean id="foo" class="com.zollty.mvcdemo.beans.Foo">
    <constructor>
      <value>180</value>
      <value>jdbc/zollty</value>
    </constructor>
    <property name="name" value="docker"></property>
  </bean>
```

* 支持通过静态方法（Static Method）生成bean实例

```xml
  <bean id="foo" class="com.zollty.mvcdemo.StaticBuilder#buildFoo">
    <constructor>
      <value>180</value>
      <value>docker</value>
    </constructor>
  </bean>
```

* 支持通过非静态方法（Method）生成bean实例 （使用已实例化的宿主bean对象）

```xml
  <bean id="fooBuilder" class="com.zollty.mvcdemo.FooBuilder">
  </bean>

  <bean id="foo" class="fooBuilder#build">
    <constructor>
      <value>black</value>
      <value>260.01</value>
    </constructor>
  </bean>
```

* 支持通过非静态方法（Method）生成bean实例 （自动实例化宿主bean对象）

```xml
  <bean id="car" class="com.zollty.mvcdemo.CarFactory#build">
    <property name="color" value="black" />
    <property name="speed" value="260.01" />
  </bean>

  <bean id="car" class="com.zollty.mvcdemo.CarFactory#build">
    <constructor>
      <value>black</value>
      <value>260.01</value>
    </constructor>
  </bean>

  <bean id="car" class="com.zollty.mvcdemo.CarFactory#build">
    <constructor>
      <value>black</value>
      <value>260.01</value>
      <ref bean="driver" />
    </constructor>
  </bean>
```

* 支持引入其他xml文件

```xml
<import resource="classpath:unittest-beans-2.xml" />
```

* 还有其他许多功能，此处不再一一介绍，具体参见 [zolltymvc-beans.xsd](http://assets.zollty.com/misc/p/schema/zolltymvc-beans-1.3.xsd) 和 Demo。

See the XML Schema and use it to validate your XML configuration: 

 http://assets.zollty.com/misc/p/schema/zolltymvc-beans-1.3.xsd

## 作用域与实例化时机

当前实现为**全单例、立即加载**（源码 `beans/support/BeansLoader`、`AbstractBeanFactory`）：

- 容器 `refresh()` 时一次性实例化全部 bean：先 XML 定义的 bean，后 `@Component` 注解 bean；依赖的 bean 递归先建。
- 所有 bean 均为单例，`getBean(...)` 每次返回同一实例；没有 prototype / lazy-init / request 等 scope 配置项。
- 实例以 id、类名、接口名三种 key 存入 beanMap，所以 `getBean` 支持按 id、按类、按接口查找。
- 按类型自动注入（`@Inject` 不带 id）要求匹配唯一：同类型/同接口存在多个 bean 时必须在注入处指定 id，否则启动报 `Bean [x] has multi matching`。

# 高级

## BeanFactory 扩展点

核心接口位于 `org.zollty.framework.core.beans`：

| 接口/类 | 说明 |
|---------|------|
| `BeanFactory` / `ListableBeanFactory` / `ConfigurableBeanFactory` | 容器顶层抽象 |
| `BeanReader` | bean 定义读取器抽象（XML / 注解各有一个实现） |
| `BeanDefinition` | bean 定义元数据 |

内置实现：`ClassPathXmlApplicationContext`、`ClassPathAnnotationApplicationContext`、`WebXmlApplicationContext` 等（README 描述），均继承 `AbstractBeanFactory`（`.../beans/support/`）。

如需自定义加载方式（如从数据库读取定义），实现 `BeanReader` 并注册到自定义 BeanFactory 即可。

## 容器生命周期回调

bean 级没有 init-method / destroy-method；容器级提供 4 个回调接口（`org.zollty.framework.core.interceptor`，各只有一个 `onEnvent()` 方法，源码方法名如此）：

| 接口 | 触发时机 | 注册方式 |
|------|----------|----------|
| `BeforeRefresh` | refresh 之前（bean 尚未创建） | 应用配置中以类名列出（键 `before-refresh`） |
| `AfterRefresh` | refresh 之后（bean 已就绪） | 实现为容器 bean，自动回调 |
| `BeforeClose` | close 之前（bean 仍在） | 实现为容器 bean，自动回调 |
| `AfterClose` | close 之后 | 应用配置中以类名列出（键 `after-close`） |

回调收集逻辑见 `AbstractApplicationContext` 的 `doBeforeRefresh / doAfterRefresh / doBeforeClose / doAfterClose`。

# 参考

- XML Schema（校验配置用）：http://assets.zollty.com/misc/p/schema/zolltymvc-beans-1.3.xsd
- 旧版详解文档：[XmlBeanConfig.md](../XmlBeanConfig.md)、[2019-Bean生命周期拦截器.md](../2019-Bean生命周期拦截器.md)
- IOC 解析流程图：[ZolltyMVC-bean（IOC）解析流程.doc](../ZolltyMVC-bean（IOC）解析流程.doc)
- 源码入口：`org.zollty.framework.core.beans.*`、注解 `org.zollty.framework.core.annotation.{Component,Inject,MethodBeanId}`
