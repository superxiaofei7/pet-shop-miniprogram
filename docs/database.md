# 数据库设计

## 1. 规范

- 引擎 InnoDB，字符集 `utf8mb4`，排序规则 `utf8mb4_unicode_ci`
- 主键 `BIGINT AUTO_INCREMENT`，不使用业务字段作主键
- 金额 `DECIMAL(10,2)`，禁止浮点
- 审计字段 `create_time`、`update_time`；逻辑删除 `deleted`（0 未删除 / 1 已删除）
- 业务表 `pet_` 前缀，系统表 `sys_` 前缀，AI 表 `ai_` 前缀
- 索引遵循最左前缀，高频查询字段单独建索引

## 2. 表清单（38 张）

### 系统与用户

| 表名 | 说明 |
| --- | --- |
| `sys_user` | 用户账号、会员等级、成长值、积分、宠物档案 |
| `sys_admin` | 管理员/商家账号；`role=MERCHANT` 时绑定 `store_id` |
| `sys_role` / `sys_permission` / `sys_role_permission` / `sys_admin_role` | RBAC 权限模型 |
| `sys_oper_log` | 后台操作审计 |
| `pet_address` | 收货地址 |
| `pet_member_level` | 会员等级与权益 |
| `pet_points_log` | 积分流水 |

### 商品

| 表名 | 说明 |
| --- | --- |
| `pet_category` | 商品分类（支持树形） |
| `pet_brand` | 品牌 |
| `pet_product` | 商品主表（价格、库存、AI 摘要、标签、所属 `store_id`） |
| `pet_product_sku` | SKU（规格、价格、库存） |
| `pet_product_image` | 商品图片（轮播/详情） |

### 购物车与订单

| 表名 | 说明 |
| --- | --- |
| `pet_cart` | 购物车 |
| `pet_order` | 订单主表（金额、收货、状态、支付信息、所属 `store_id`） |
| `pet_order_item` | 订单明细（商品快照） |
| `pet_order_log` | 订单状态变更日志 |
| `pet_payment` | 支付流水 |
| `pet_shipment` | 发货与物流轨迹 |
| `pet_aftersale` | 售后申请（表已建，功能待接入） |
| `pet_invoice` | 发票 |
| `pet_shipping_template` | 运费模板 |

### 服务预约

| 表名 | 说明 |
| --- | --- |
| `pet_service` | 服务项目 |
| `pet_store` | 门店 |
| `pet_staff` | 服务人员 |
| `pet_appointment` | 预约记录 |

### 营销

| 表名 | 说明 |
| --- | --- |
| `pet_coupon_template` | 优惠券模板 |
| `pet_user_coupon` | 用户领取的优惠券 |
| `pet_activity` | 营销活动 |
| `pet_group_buy` | 拼团活动 |
| `pet_seckill` | 秒杀活动 |
| `pet_review` | 商品/服务评价 |

### AI

| 表名 | 说明 |
| --- | --- |
| `ai_knowledge` | RAG 知识库 |
| `ai_chat_log` | 对话日志（来源、Token、成本） |
| `ai_prompt_template` | 场景 Prompt 模板 |
| `ai_cost_stat` | 按日/场景的调用成本统计 |

`ai_cost_stat` 由成功的大模型调用增量更新；本地知识库/兜底回答不计入模型成本。成本按当前代码中的固定 Token 费率估算，若模型服务商返回用量则优先使用其 Token 数，未返回时按文本长度估算，实际账单以服务商为准。

商家租户以 `pet_store.id` 为隔离键：商家账号在 `sys_admin.store_id` 绑定门店，商家创建的商品写入 `pet_product.store_id`，消费者订单在单门店商品范围内结算并记录 `pet_order.store_id`；预约使用已有的 `pet_appointment.store_id`。商家接口从已验证的 JWT 主体读取门店 ID，不信任请求参数。

## 3. 核心 ER 关系

```text
sys_user 1 ─── N pet_order 1 ─── N pet_order_item
   │                │ 1
   │                ├── 1 pet_payment
   │                ├── 1 pet_shipment
   │                └── N pet_aftersale
   ├── N pet_address
   ├── N pet_cart
   ├── N pet_user_coupon N ─── 1 pet_coupon_template
   └── N pet_review

pet_category 1 ─── N pet_product 1 ─── N pet_product_sku
                         │ 1
                         └── N pet_product_image

pet_store 1 ─── N pet_service 1 ─── N pet_appointment
     │                  │
     └── N pet_staff ───┘
```

## 4. 关键字段说明

### pet_order.status

| 值 | 含义 |
| --- | --- |
| 1 | 待支付 |
| 2 | 待发货 |
| 3 | 待收货 |
| 4 | 待评价 |
| 5 | 已完成 |
| 6 | 已取消 |
| 7 | 售后中 |

### pet_appointment.status

| 值 | 含义 |
| --- | --- |
| 0 | 待确认 |
| 1 | 已确认 |
| 2 | 已完成 |
| 3 | 已取消 |

### pet_aftersale.status

| 值 | 含义 |
| --- | --- |
| 0 | 待审核 |
| 1 | 已同意 |
| 2 | 已拒绝 |
| 3 | 退货中 |
| 4 | 已收货 |
| 5 | 已退款 |
| 6 | 已完成 |
| 7 | 已取消 |

## 5. 库存与事务

- 下单在一个数据库事务内完成：校验 → 扣库存 → 扣积分 → 核销券 → 写订单/明细/日志 → 清购物车。
- 扣库存 SQL：

```sql
UPDATE pet_product
SET stock = stock - #{num}, sales = sales + #{num}
WHERE id = #{productId} AND stock >= #{num} AND deleted = 0;
```

影响行数为 0 即库存不足，抛出 `1002` 并回滚。

- 取消/超时：归还商品与 SKU 库存、退还积分、恢复优惠券，写取消日志。
- 支付回调应基于订单号唯一索引 + 状态机保证幂等（当前 Mock 支付同步完成）。

## 6. 索引

`sql/pet_shop.sql` 末尾统一创建：

- `pet_product(category_id)`、`(status, sales)`、`(brand_id)`
- `pet_order(user_id)`、`(status)`、`(create_time)`
- `pet_cart(user_id)`、`pet_address(user_id)`
- `pet_appointment(user_id)`、`(appoint_date)`
- `ai_knowledge(category)`、`ai_chat_log(user_id)`
- `pet_order.order_no`、`pet_user.username`、`pet_appointment.appointment_no` 等唯一约束

## 7. 开发库与生产库

| 环境 | 初始化方式 |
| --- | --- |
| 开发 | H2 内存库，`spring.sql.init` 执行 `db/h2/schema.sql`、`data.sql` |
| 生产 | 导入 `sql/pet_shop.sql`，以 `prod` profile 启动 |

H2 使用 `MODE=MySQL` 保持语法接近；生产 SQL 由 `tools/build_mysql_sql.py` 从 H2 脚本转换生成，确保两套结构同步。
