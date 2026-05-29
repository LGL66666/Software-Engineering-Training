# 基于 Spring Boot 的社区团购管理系统

这是一个社区团购管理系统项目。当前已经完成后端 MVP、数据库持久化、登录权限控制、订单/活动状态流转封装、模拟支付记录、微信小程序登录适配层、Quartz 自动佣金结算，以及轻量 Web UI。

## 当前进度

- Spring Boot 后端项目骨架
- 通用接口返回结构和异常处理
- 管理端接口：商品、团购活动、佣金规则、佣金结算
- 用户端接口：查看团购、下单、付款、查看订单
- 团长端接口：查看推广订单、核销订单、查看佣金
- 支持全额付款和定金加尾款两种付款模式
- 已加入 MyBatis-Plus、MySQL 驱动、Mapper 接口和建表脚本
- 服务层已从内存 Map 改为 Mapper 数据库读写
- 已加入订单状态机，统一管理付款、核销、完成等状态流转
- 已加入活动状态机，按活动起止时间自动刷新未开始、进行中、已结束状态
- 已加入 Quartz 定时任务，自动扫描并结算可结算佣金
- 已加入管理员、团长、用户三类账号登录和接口权限控制
- 已加入模拟支付服务和支付记录查询
- 已加入微信小程序登录适配接口，默认关闭，配置后可启用
- 已加入商品图片、描述、上下架状态，活动详情、限购、成团人数和手动关闭
- 已加入订单取消、退款申请和管理员退款审批
- 已加入订单超时自动取消（Quartz 每分钟扫描）、库存回补、退款后佣金冲正
- 已加入登录页、管理端、用户端、团长端静态页面
- 已加入 Docker Compose 和 Windows 本地启动脚本

## 技术栈

- Java 17
- Spring Boot 2.7.18
- Maven
- MyBatis-Plus 3.5.9
- MySQL 8.x
- Quartz
- wx-java-miniapp
- H2 测试数据库
- JUnit 5

## 数据库准备

先创建数据库：

```sql
CREATE DATABASE IF NOT EXISTS group_buy
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

然后在 `group_buy` 数据库中执行：

```text
src/main/resources/schema.sql
```

如果你已经执行过旧版建表脚本，只需要补执行一次：

```text
docs/migration-v2.sql
```

如果是从 v2 升级，执行：

```text
docs/migration-v3.sql
```

如果是从 v3 升级，执行：

```text
docs/migration-v4.sql
```

默认连接配置在 `src/main/resources/application.yml`，支持通过环境变量覆盖：

```yaml
spring:
  datasource:
    url: ${GROUP_BUY_DB_URL:jdbc:mysql://localhost:3306/group_buy?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false}
    username: ${GROUP_BUY_DB_USERNAME:root}
    password: ${GROUP_BUY_DB_PASSWORD:}
```

本地运行前建议设置 `GROUP_BUY_DB_PASSWORD`，或参考 `src/main/resources/application-dev.yml.example` 创建本地开发配置。

也可以用 Docker Compose 启动 MySQL 8：

```bash
docker compose up -d mysql
```

首次启动会自动挂载执行 `src/main/resources/schema.sql`。如果是旧数据库升级，只执行一次 `docs/migration-v2.sql`。

## 默认账号

执行 `schema.sql` 后会写入三类演示账号：

| 角色 | 用户名 | 密码 | 默认 ID |
| --- | --- | --- | --- |
| 管理员 | `admin` | `admin123` | `1` |
| 团长 | `leader` | `leader123` | `10` |
| 用户 | `user` | `user123` | `100` |

登录接口：

```text
POST /api/auth/login
```

登录成功后，将返回的 `token` 放到后续请求头：

```text
Authorization: Bearer <token>
```

微信小程序登录接口：

```text
POST /api/auth/wx-login
```

默认关闭，如需启用，需要在 `application.yml` 配置：

```yaml
group-buy:
  wx:
    miniapp:
      enabled: true
      appid: your-appid
      secret: your-secret
```

相关敏感配置也可以使用环境变量：`GROUP_BUY_WX_MINIAPP_APPID`、`GROUP_BUY_WX_MINIAPP_SECRET`。

微信支付回调默认关闭，如需接入真实微信支付 V3 回调，需要配置：

```yaml
group-buy:
  wechat-pay:
    enabled: true
    appid: your-appid
    merchant-id: your-merchant-id
    merchant-serial-no: your-merchant-serial-no
    api-v3-key: your-api-v3-key
    private-key-path: /path/to/apiclient_key.pem
    notify-url: https://your-domain/api/pay/wechat/notify
```

也可以使用环境变量：`GROUP_BUY_WECHAT_PAY_APPID`、`GROUP_BUY_WECHAT_PAY_MERCHANT_ID`、`GROUP_BUY_WECHAT_PAY_MERCHANT_SERIAL_NO`、`GROUP_BUY_WECHAT_PAY_API_V3_KEY`、`GROUP_BUY_WECHAT_PAY_PRIVATE_KEY_PATH`、`GROUP_BUY_WECHAT_PAY_NOTIFY_URL`。

回调入口：

```text
POST /api/pay/wechat/notify
```

微信支付回调验签和解密由 SDK 完成。回调会校验支付金额，并通过 `attach` 中的订单 ID 或 `GB-订单ID-...` 格式的 `out_trade_no` 推进订单状态。

## 定时任务配置

系统包含两个定时任务：

**佣金结算**：默认每 10 分钟扫描并结算可结算佣金：

```yaml
group-buy:
  commission-settlement:
    enabled: true
    cron: 0 0/10 * * * ?
```

**订单超时取消**：默认每分钟扫描超时未付款订单并自动取消（同时回补库存）：

```yaml
group-buy:
  order:
    timeout-minutes: 30
  order-timeout:
    enabled: true
    cron: 0 * * * * ?
```

如需关闭自动结算或超时取消，可将对应 `enabled` 改为 `false`，仍然可以通过管理端接口手动触发。

## 运行项目

```bash
mvn spring-boot:run
```

Windows 也可以运行：

```bat
run-dev.bat
```

启动后接口地址：

```text
http://localhost:8080
```

页面入口：

```text
http://localhost:8080/login.html
http://localhost:8080/admin.html
http://localhost:8080/user.html
http://localhost:8080/leader.html
```

如果 Maven 依赖下载失败，优先检查网络、代理或 Maven 镜像配置。

## 核心业务流程

```text
管理员创建商品 -> 管理员创建团购活动 -> 用户参团下单
-> 用户付款
-> 团长核销
-> 佣金变为可结算 -> Quartz 自动结算或管理员手动结算
-> 订单完成
```

订单状态流转：

```text
PENDING_PAYMENT
-> DEPOSIT_PAID（定金尾款模式首付款）-> PAID
-> VERIFIED
-> COMPLETED
```

取消和退款分支：

```text
PENDING_PAYMENT -> CANCELLED
PAID/DEPOSIT_PAID -> REFUND_REQUESTED -> REFUNDED
```

活动状态流转：

```text
NOT_STARTED -> RUNNING -> ENDED
RUNNING -> CLOSED（管理员手动关闭）
```

## 主要接口

管理端：

- `POST /api/auth/login`
- `POST /api/auth/wx-login`
- `POST /api/admin/products`
- `GET /api/admin/products`
- `PUT /api/admin/products/{productId}/status`
- `POST /api/admin/activities`
- `GET /api/admin/activities`
- `POST /api/admin/activities/{activityId}/close`
- `PUT /api/admin/commission-rules/{productId}`
- `GET /api/admin/commissions`
- `POST /api/admin/commissions/settle`
- `GET /api/admin/payments`
- `GET /api/admin/orders?status=PAID`
- `GET /api/admin/refunds`
- `POST /api/admin/refunds/{refundId}/approve`
- `POST /api/admin/orders/cancel-timeout`

用户端：

- `GET /api/user/activities`
- `POST /api/user/orders`
- `POST /api/user/orders/{orderId}/pay`
- `POST /api/user/orders/{orderId}/cancel`
- `POST /api/user/orders/{orderId}/refund`
- `GET /api/user/orders/{orderId}/payments`
- `GET /api/user/{userId}/orders`
- `GET /api/user/{userId}/refunds`

团长端：

- `GET /api/leader/{leaderId}/orders?status=PAID`
- `POST /api/leader/orders/{orderId}/verify`
- `GET /api/leader/{leaderId}/commissions`

## 接口示例

可以查看：

```text
docs/api-examples.http
```

## 测试

项目包含 H2 内存数据库集成测试，不需要本机 MySQL 即可执行核心流程验证：

```bash
mvn test
```

当前测试覆盖登录、权限、完整订单流、定金尾款支付、支付记录、取消、退款、商品下架、活动限购和状态机。

## 实训报告

完整交付说明可以查看：

```text
docs/final-report.md
```

## 下一阶段建议

1. ~~接入真实微信支付回调，由回调推进订单支付状态。~~（已完成）
2. ~~增加订单超时取消、库存回补、退款后佣金冲正等边界处理。~~（已完成）
3. ~~用 Vue 或 React 重构前端页面，增加分页、筛选和更完整的表单校验。~~（已完成）
4. ~~增加后端服务 Dockerfile，将 MySQL 和应用服务一起纳入 Compose。~~（已完成）
