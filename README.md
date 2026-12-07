# 电子商务前台子系统（before 商城）

面向消费者的 B2C 网上商城前台，服务端渲染（SSR）。与 `admin` 后台相对，本模块覆盖用户从浏览、注册登录、购物车到下单、订单全生命周期的完整链路。

## 技术栈

- Spring Boot 3.2.5（Spring MVC、声明式事务、@ControllerAdvice）
- Thymeleaf（服务端模板，`spring.thymeleaf.cache=false` 便于热更新）
- MyBatis 3.5（XML 映射 + 动态 SQL + 结果映射）
- MySQL / MariaDB（数据库名 `electron_db`，字符集 utf8mb4）
- 构建：Maven；Lombok（需配合 maven-compiler-plugin 注解处理器）
- 前端：原生 HTML/CSS/JavaScript，主题色电商橙 #ff5000

## 环境要求

- JDK 17 及以上（已在 JDK 24 验证通过）
- Maven 3.6+
- MySQL 5.7+ / MariaDB 10+

## 启动步骤

### 1. 启动数据库

确保数据库实例在 3306 端口监听，并确认 `application.yml` 中的账号密码与本机一致。

> 本机当前使用小皮（phpStudy）MySQL 8.0.12：在小皮面板中启动 MySQL8.0.12，
> 默认账号 root / 密码 root，`application.yml` 已配置为 root/root。
> 注意小皮 MySQL 与禅道 MariaDB 都占用 3306，二者不能同时运行，启动小皮前请先停掉禅道 mysqld。
>
> 若使用禅道自带 MariaDB（账号 root / 123456），其 Windows 服务 `mysqlzt` 启动会报 1067，
> 可改用前台手动启动：
> `D:\software\candao\ZenTao\bin\mysql\bin\mysqld.exe --console`
> （配置文件为同目录下的 my.ini），并把 `application.yml` 密码改回 123456。

### 2. 初始化数据库

脚本 `sql/electron_db.sql` 已包含 `DROP DATABASE IF EXISTS`，可重复执行、幂等：

```bash
# 小皮 MySQL8（root/root），用小皮客户端
D:\phpstudy_pro\Extensions\MySQL8.0.12\bin\mysql.exe -uroot -proot --host=127.0.0.1 -e "source D:/IdeaProjects/electronic_commerce_platform/sql/electron_db.sql"

# 或进入客户端后执行
mysql -uroot -proot
source D:/IdeaProjects/electronic_commerce_platform/sql/electron_db.sql
```

脚本会创建 6 张表并灌入测试数据：5 个分类、20 个商品、1 个测试用户、1 条演示订单。

### 3. 启动应用

```bash
mvn spring-boot:run
```

启动成功后访问商城首页：<http://localhost:8080/ch11>

应用已配置上下文路径 `server.servlet.context-path=/ch11`，访问 `/ch11` 会自动 302 到
`/ch11/before/index`；登录页地址为 <http://localhost:8080/ch11/before/login>。
（如需去掉前缀，删除 `application.yml` 中的 `context-path` 配置即可。）

## 测试账号

| 邮箱 | 密码 | 说明 |
|------|------|------|
| test@test.com | 123456 | 已预填收货信息，含一条演示订单 |

## 后台管理子系统（admin）

后台入口：<http://localhost:8080/ch11/admin/login>

初始管理员账号：`admin` / `admin123`（密码以 MD5 存储，与前台用户一致）

首次启用后台需在已有数据库上执行增量脚本（不会清空原数据）：

```bash
mysql -uroot -p electron_db < sql/admin_upgrade.sql
```

脚本内容：新建 `admintable` 管理员表、写入初始管理员、为 `busertable` 增加 `bstatus` 账号状态字段。

后台功能：

- 管理员登录 / 安全退出，未登录访问后台自动跳转后台登录页
- 商品类型：列表、新增、修改、删除（分类下有商品时禁止删除）
- 商品管理：列表、分页、按名称/类型筛选、新增（图片 URL、库存、类型、价格、热门、上架状态）、修改、删除
- 订单管理：列表、按状态/用户/订单号筛选、订单详情、发货（待发货 → 已发货）
- 用户管理：列表、按邮箱/昵称/电话查询、启用/禁用、删除（有订单的用户禁止删除）
- 销量统计：按月统计、按商品类型统计（已取消订单不计入）

## 功能清单

### 匿名可访问
- 首页：热门推荐、最新上架、分类导航、关键字搜索框
- 商品列表：按分类筛选、关键字搜索、分页（PageBean，每页 8 条）
- 商品详情：图文介绍、库存展示、数量选择、加入购物车 / 立即购买
- 登录、注册（含图形验证码）、登录拦截（未登录访问受保护页面自动跳转登录）

### 登录后
- 购物车：加入（同商品累加）、数量修改、单条删除、勾选结算、实时合计
- 订单：
  - 支持购物车勾选结算与商品详情直接购买两种下单入口
  - 事务内完成库存校验/扣减（`stock >= num` 防超卖）、订单与明细落库（名称/单价/图片快照）、清理已结算购物车
  - 订单状态流转：0 待发货 → 1 已发货 → 2 已完成；0/1 → 3 已取消
  - 取消订单自动回补库存；确认收货；终态订单可删除（级联删除明细）
- 个人中心：资料修改、密码修改（校验原密码，MD5 存储）、退出登录

## 目录结构

```
src/main/java/com/ch/ch11/
├── entity/            # 7 个实体（含 PageBean 分页对象、小计/关联方法）
├── util/              # MD5Util、MyUtil（判空/安全转换/订单号生成）
├── repository/before/ # 6 个 MyBatis Mapper 接口
├── service/before/    # 4 个 Service（OrderService 为核心事务逻辑）
├── controller/before/ # 登录/商品/购物车/订单/用户/根路径控制器
├── config/            # 全局异常处理、统一模型注入
└── NoLoginException.java
src/main/resources/
├── mapper/            # 6 个 MyBatis XML
├── templates/before/  # 12 个 Thymeleaf 页面
├── static/            # mall.css、mall.js、占位图
└── application.yml
sql/electron_db.sql    # 数据库初始化脚本
```

## 订单状态约定

| 值 | 含义 |
|----|------|
| 0 | 待发货 |
| 1 | 已发货 |
| 2 | 已完成 |
| 3 | 已取消 |

> 说明：`1 已发货` 由后台管理侧（admin）操作；前台消费者在已发货后可执行确认收货。
