# API 接口文档

## 1. 通用约定

- 用户端 Base URL：`http://localhost:8081/api/v1`
- 管理端 Base URL：`http://localhost:8081/api/admin/v1`
- 商家端 Base URL：`http://localhost:8081/api/merchant/v1`
- 请求/响应：`application/json; charset=UTF-8`
- 鉴权：`Authorization: Bearer <JWT>`
- 金额单位：元，保留两位小数
- 时间格式：`yyyy-MM-dd HH:mm:ss`

### 统一响应

```json
{
  "code": 0,
  "message": "success",
  "data": {},
  "timestamp": 1764830000000
}
```

### 错误码

| code | 含义 |
| --- | --- |
| 0 | 成功 |
| 400 | 参数错误 |
| 401 | 未登录 / Token 失效 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 429 | 请求过于频繁 |
| 500 | 服务器内部错误 |
| 1001 | 商品已下架 |
| 1002 | 库存不足 |
| 2001 | 订单不存在 |
| 2002 | 订单状态异常 |
| 2003 | 支付失败 |
| 3001 | 优惠券不可用 |
| 4001 | AI 服务不可用 |
| 4002 | AI 调用超限 |

### 分页结构

```json
{
  "records": [],
  "total": 12,
  "page": 1,
  "size": 10,
  "pages": 2
}
```

---

## 2. 认证

### POST `/auth/register`

```json
{ "username": "newuser", "password": "123456", "nickname": "新用户", "phone": "13800138001" }
```

返回 `token`、`expiresIn`、`user`、`role`。

### POST `/auth/login`

```json
{ "username": "petuser", "password": "123456" }
```

### POST `/auth/admin/login`

```json
{ "username": "admin", "password": "admin123" }
```

### GET `/auth/me`

当前登录用户信息（需登录）。

---

## 3. 商品与首页

| 方法 | 路径 | 参数 | 说明 |
| --- | --- | --- | --- |
| GET | `/home` | - | 首页轮播、分类、热销、新品、服务、公告 |
| GET | `/product/list` | `page,size,categoryId,brandId,keyword,minPrice,maxPrice,sort` | 商品分页；sort：default/sales/priceAsc/priceDesc/newest |
| GET | `/product/{id}` | - | 商品详情（SKU、图片、评分） |
| GET | `/product/{id}/reviews` | - | 评价列表 |
| GET | `/product/search` | 同 list | 搜索（语义搜索预留） |
| GET | `/product/recommend` | `limit` | 推荐商品 |
| GET | `/category/tree` | - | 分类树 |
| GET | `/brand/list` | - | 品牌列表 |

商品详情示例（节选）：

```json
{
  "code": 0,
  "data": {
    "id": 1,
    "name": "皇家 幼猫粮 K36 2kg",
    "price": 189.00,
    "memberPrice": 179.00,
    "stock": 120,
    "sales": 328,
    "rating": 5.0,
    "reviewCount": 1,
    "skus": [{ "id": 1, "skuName": "2kg 单袋", "price": 189.00, "stock": 80 }],
    "images": [{ "url": "/images/products/p1.svg" }]
  }
}
```

---

## 4. 购物车（需登录）

| 方法 | 路径 | Body / 参数 | 说明 |
| --- | --- | --- | --- |
| GET | `/cart/list` | - | 列表（含商品、SKU、价格、库存） |
| GET | `/cart/count` | - | 购物车条目数 |
| POST | `/cart/add` | `{productId, skuId, quantity}` | 加购 |
| PUT | `/cart/{id}` | `{quantity, checked}` | 修改数量/勾选 |
| DELETE | `/cart/{id}` | - | 删除 |
| PUT | `/cart/check-all?checked=true` | - | 全选/取消全选 |

---

## 5. 地址（需登录）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/address/list` | 地址列表 |
| POST | `/address` | 新增 `{receiver, phone, province, city, district, detail, isDefault}` |
| PUT | `/address/{id}` | 修改 |
| DELETE | `/address/{id}` | 删除 |

---

## 6. 订单（需登录）

### POST `/order/submit`

```json
{
  "addressId": 1,
  "cartItemIds": [1, 2],
  "couponId": 1,
  "pointsUsed": 100,
  "remark": "请放快递柜"
}
```

立即购买时改为：

```json
{ "addressId": 1, "productId": 1, "skuId": 1, "quantity": 1 }
```

返回创建的订单（含 `orderNo`、金额、明细、状态）。

### 其他接口

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/order/list?status=&page=&size=` | 我的订单分页 |
| GET | `/order/{id}` | 订单详情 |
| POST | `/order/{id}/pay` | 支付 `{payType: 1微信/2支付宝}`，返回 Mock 交易号 |
| PUT | `/order/{id}/cancel` | 取消待支付订单 |
| PUT | `/order/{id}/confirm` | 确认收货 |
| GET | `/order/{id}/logistics` | 物流公司、单号、轨迹 |
| GET | `/order/{id}/logs` | 订单操作日志 |
| POST | `/order/{id}/review` | 评价 `{productId, rating, content, images, anonymous}` |

> 演示环境的支付不会真实扣款，`pay` 返回 `mock: true`。

---

## 7. 服务与预约

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/service/list?category=` | 服务列表 |
| GET | `/service/{id}` | 服务详情、门店、服务人员、时段 |
| GET | `/service/{id}/slots?date=2026-12-06&storeId=1` | 可约时段 |
| GET | `/store/list` | 门店列表 |
| GET | `/store/{id}/staff` | 门店服务人员 |
| POST | `/appointment` | 创建预约 |
| GET | `/appointment/list` | 我的预约 |
| PUT | `/appointment/{id}/cancel` | 取消预约 |

预约请求：

```json
{
  "serviceId": 1,
  "storeId": 1,
  "staffId": 1,
  "appointDate": "2026-12-06",
  "timeSlot": "14:00-15:00",
  "petName": "奶糖",
  "petType": "英短",
  "contactName": "林小满",
  "contactPhone": "13800138000",
  "remark": "怕吹风机"
}
```

同一门店 + 日期 + 时段 + 服务人员重复预约会被拒绝。

---

## 8. 优惠券

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/coupon/available` | 可领取模板（公开） |
| POST | `/coupon/{templateId}/claim` | 领取（需登录） |
| GET | `/coupon/mine` | 我的优惠券（含过期状态刷新） |

---

## 9. AI

### POST `/ai/chat`

```json
{ "message": "幼猫应该吃什么猫粮？", "sessionId": "可选，首次不传" }
```

```json
{
  "code": 0,
  "data": {
    "sessionId": "9f2c...",
    "answer": "1-12 月龄幼猫建议选择高蛋白、易消化的幼猫专用粮……",
    "source": "knowledge",
    "suggestions": ["幼猫应该吃什么猫粮？", "怎么预约洗护？"]
  }
}
```

`source`：`knowledge`（知识库）、`llm`（大模型）、`fallback`（兜底）。

### 其他

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/ai/suggestions` | 推荐问题 |
| GET | `/ai/recommend?limit=6` | 推荐商品 |

---

## 10. 用户

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/user/profile` | 个人资料 |
| PUT | `/user/profile` | 修改昵称、头像、性别、生日、宠物档案、邮箱 |
| GET | `/user/points` | 积分流水（最近 50 条） |
| GET | `/user/member-levels` | 会员等级配置 |

---

## 11. 管理端（需 ADMIN）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/dashboard` | 看板：销售额、订单、用户、趋势、品类、热销、最近订单、AI 统计 |
| GET | `/product/list` | 商品分页（含下架） |
| GET | `/product/{id}` | 商品详情 |
| POST | `/product` | 新增商品 |
| PUT | `/product/{id}` | 修改商品 |
| PUT | `/product/{id}/status?status=1` | 上下架 |
| DELETE | `/product/{id}` | 逻辑删除 |
| GET | `/order/list?status=&keyword=&page=&size=` | 订单分页 |
| GET | `/order/{id}` | 订单详情 |
| PUT | `/order/{id}/ship` | 发货 `{company, trackingNo}` |
| GET | `/user/list?keyword=&page=&size=` | 用户分页 |
| PUT | `/user/{id}/status?status=1` | 启用/禁用 |
| GET | `/appointment/list?status=` | 预约列表 |
| PUT | `/appointment/{id}/status?status=1` | 确认/完成/取消 |
| GET | `/merchants` | 商家账号列表（平台管理员） |
| POST | `/merchants` | 创建并绑定门店的商家账号 `{username,password,nickname,storeId}` |
| PUT | `/merchants/{id}/status?status=0|1` | 启停商家账号 |
| PUT | `/merchants/{id}/store?storeId=` | 变更商家绑定门店并使旧门店 Token 失效 |
| PUT | `/product/{id}/store?storeId=` | 将商品分配至门店；省略 `storeId` 表示设为平台商品 |
| GET | `/marketing/coupons` | 优惠券模板 |
| GET | `/ai/knowledge?keyword=` | 知识库列表 |
| POST | `/ai/knowledge` | 新增知识 |
| PUT | `/ai/knowledge/{id}` | 修改知识 |
| DELETE | `/ai/knowledge/{id}` | 删除知识 |
| GET | `/ai/logs?page=&size=` | AI 对话日志 |
| GET | `/ai/cost-stats?days=30` | 按日汇总大模型调用次数、Token 与估算成本（最多 365 天） |
| GET | `/ai/prompts` | Prompt 模板 |
| PUT | `/ai/prompts/{id}` | 修改 Prompt |

### 商家端租户接口

商家通过 `POST /api/v1/auth/merchant/login` 登录。登录后只能访问 `/api/merchant/v1/**`；后端根据 Token 中校验过的门店绑定过滤数据，不接受客户端自行指定 `storeId`。
消费者下单时，一个订单只能包含同一门店的商品；平台商品（`store_id IS NULL`）与门店商品也不能混合下单，以保证订单和发货责任只归属一个商家。

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/merchant/v1/dashboard` | 当前门店经营概览 |
| GET/POST/PUT/DELETE | `/merchant/v1/product/**` | 当前门店商品查询与管理 |
| GET | `/merchant/v1/order/list` | 当前门店订单 |
| GET | `/merchant/v1/order/{id}` | 当前门店订单详情 |
| PUT | `/merchant/v1/order/{id}/ship` | 当前门店订单发货 |
| GET | `/merchant/v1/appointment/list` | 当前门店预约 |
| PUT | `/merchant/v1/appointment/{id}/status` | 更新当前门店预约状态 |

---

## 12. 调用示例

```bash
# 登录并取出 token
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"petuser","password":"123456"}' | jq -r '.data.token')

# 加购
curl -X POST http://localhost:8080/api/v1/cart/add \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"productId":1,"skuId":1,"quantity":1}'

# 下单
curl -X POST http://localhost:8080/api/v1/order/submit \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"addressId":1,"cartItemIds":[1],"pointsUsed":100}'
```
