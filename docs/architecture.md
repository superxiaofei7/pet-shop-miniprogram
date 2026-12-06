# 系统架构设计

## 1. 总体架构

```text
┌─────────────────────┐   ┌─────────────────────┐   ┌─────────────────────┐
│  微信小程序 (uni-app) │   │  Web 商城 (Vue 3)    │   │ 管理后台 (Vue 3)     │
└──────────┬──────────┘   └──────────┬──────────┘   └──────────┬──────────┘
           │ HTTPS / JWT             │                          │
           └───────────────┬─────────┴──────────────┬───────────┘
                           ▼                        ▼
                    ┌──────────────────────────────────┐
                    │        Nginx（静态资源 / 反代）     │
                    └──────────────────┬───────────────┘
                                       ▼
                    ┌──────────────────────────────────┐
                    │      Spring Boot 3 模块化单体      │
                    │  security / user / product / cart │
                    │  order / service / marketing / ai │
                    │  admin / job / common             │
                    └───────┬──────────────────┬───────┘
                            ▼                  ▼
                    ┌──────────────┐   ┌──────────────┐
                    │ MySQL / H2   │   │ 大模型 API（可选）│
                    └──────────────┘   └──────────────┘
```

## 2. 后端模块划分

| 包 | 职责 | 关键类 |
| --- | --- | --- |
| `common` | 统一响应、异常、分页、Jackson、MyBatis 配置、数据初始化 | `Result`、`PageResult`、`GlobalExceptionHandler` |
| `security` | JWT 签发/解析、过滤器、Security 配置、当前用户 | `JwtService`、`JwtAuthFilter`、`SecurityConfig` |
| `user` | 注册登录、个人资料、地址、会员等级、积分 | `AuthService`、`UserService`、`AddressService` |
| `product` | 分类、品牌、商品、SKU、评价查询、首页聚合 | `ProductService` |
| `cart` | 购物车增删改查、勾选、角标 | `CartService` |
| `order` | 下单、库存扣减、Mock 支付、取消、发货、确认、评价、物流、定时任务 | `OrderService`、`OrderJob` |
| `service` | 门店、服务项目、服务人员、可约时段、预约 | `StoreService` |
| `marketing` | 优惠券模板、领券、我的券、核销/退回 | `CouponService` |
| `ai` | 知识库检索、多轮会话、推荐、对话日志 | `AiService` |
| `admin` | 看板统计、商品/订单/用户/预约/营销/AI 管理接口 | `DashboardService` |
| `job` | 订单超时取消、自动确认收货 | `OrderJob` |

> 采用“模块化单体”而非 13 个 Maven 子模块：初期的部署、调试与事务一致性更简单，包边界即为未来拆分微服务的边界。

## 3. 认证与授权

1. 用户/管理员登录成功后，服务端以 `userId + username + role` 签发 HS256 JWT（默认 24h）。
2. 前端将 Token 存入 `localStorage`（Web）或 `uni.setStorageSync`（小程序），请求头携带 `Authorization: Bearer <token>`。
3. `JwtAuthFilter` 解析 Token，写入 `SecurityContext`，权限为 `ROLE_USER` / `ROLE_ADMIN`。
4. `/api/admin/**` 仅允许 `ROLE_ADMIN`；商品、分类、服务、AI 问答等公开接口放行；其余接口需登录。
5. 密码使用 BCrypt 加盐存储；用户手机号在返回 VO 时脱敏。

## 4. 下单与支付流程

```text
提交订单
  ├─ 校验收货地址归属
  ├─ 构建订单明细（购物车 / 立即购买）
  ├─ 校验优惠券（归属、状态、门槛、有效期）
  ├─ 校验积分（余额、30% 上限，100 积分 = 1 元）
  ├─ 数据库乐观锁扣库存：UPDATE ... WHERE stock >= num
  ├─ 生成订单 + 明细 + 操作日志（状态=待支付）
  └─ 清理购物车
支付（演示 Mock）
  ├─ 校验订单归属与状态
  ├─ 写入支付流水，更新订单为待发货
  ├─ 发放消费积分（实付金额 × 10）
  └─ 记录订单日志
发货（管理端）
  ├─ 校验状态=待发货
  ├─ 创建发货记录与物流轨迹
  └─ 更新为待收货
确认收货
  └─ 待收货 → 待评价
评价
  ├─ 校验订单状态、防重复评价
  ├─ 写入评价、订单完成
  └─ 奖励 20 积分
取消 / 超时
  ├─ 归还库存与 SKU 库存
  ├─ 退还积分
  ├─ 优惠券恢复为未使用
  └─ 状态=已取消
```

**超卖防护**：`ProductMapper.deductStock` 与 `ProductSkuMapper.deductStock` 均使用条件更新，通过影响行数判断是否成功；任一失败抛业务异常，事务回滚。

**超时取消**：`OrderJob` 每分钟扫描创建超过 30 分钟且状态为待支付的订单，复用 `cancelInternal` 释放资源。

## 5. AI 能力设计

```text
用户提问
  ├─ 登录用户每日限额（默认 50 次）
  ├─ 知识库检索：问题相似度 + 关键词 + 二元组重合度
  ├─ 命中高分知识 → 直接返回（source=knowledge）
  ├─ 未命中且启用大模型 → 调用 OpenAI 兼容接口（source=llm）
  ├─ 调用失败 / 未启用 → 知识库兜底或友好提示（source=fallback）
  └─ 写入 ai_chat_log（Token 估算、成本）
```

- 会话历史保存在进程内 `ConcurrentHashMap`，最多保留 10 轮；生产可替换为 Redis。
- 知识库、Prompt 模板可在管理端维护。
- 通过 `AI_ENABLED`、`AI_API_KEY`、`AI_BASE_URL`、`AI_MODEL` 配置，默认关闭大模型也能完整演示。

## 6. 统一响应与异常

```json
{ "code": 0, "message": "success", "data": {}, "timestamp": 1764830000000 }
```

- 业务异常：`BusinessException(code, message)`，HTTP 200，`code != 0`。
- 参数校验：返回 400 + 第一条字段错误。
- 未登录/无权限：HTTP 401/403，同时返回统一结构。
- 未知异常：记录 ERROR 日志，返回 500 与友好提示，不泄露堆栈。

## 7. 安全设计

- 全站无状态，不使用 Cookie/Session，降低 CSRF 风险。
- SQL 全部通过 MyBatis-Plus 参数绑定，避免拼接注入。
- 商品详情、评价等富文本由管理端录入；生产环境应增加 HTML 白名单过滤。
- 支付、退款、库存等关键操作保留幂等扩展点（订单号唯一、支付流水唯一、状态机校验）。
- 日志不输出密码、Token 明文。

## 8. 可扩展方向

| 方向 | 落地方式 |
| --- | --- |
| Redis 缓存 | 商品详情、分类树、会话、AI 配额迁移至 Redis |
| 消息队列 | 订单超时、支付成功、发货通知改为 MQ 事件 |
| 分布式任务 | `OrderJob` 迁移到 XXL-Job |
| 支付 | 以策略模式实现 `WechatPayService` / `AlipayService` |
| 售后 | 基于 `pet_aftersale` 状态机补齐用户端与管理端 |
| 可观测性 | 接入 Micrometer + Prometheus + Grafana，日志增加 traceId |
