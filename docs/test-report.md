# 测试报告

- 测试日期：2026-12-04
- 测试环境：Windows 11 / JDK 21.0.6 / Maven 3.9.9 / Node.js 22.16.0 / Edge Headless
- 后端版本：Spring Boot 3.2.5 + MyBatis-Plus 3.5.7 + H2 2.x
- 前端版本：Vue 3.4 + Vite 5.4.21 + Element Plus 2.7

## 1. 构建验证

| 对象 | 命令 | 结果 |
| --- | --- | --- |
| 后端 | `mvn -DskipTests package` | ✅ BUILD SUCCESS（115 个 Java 源文件） |
| Web 商城 | `npm run build` | ✅ 1727 modules，产物约 1.29 MB（gzip 418 KB） |
| 管理后台 | `npm run build` | ✅ 2259 modules，产物约 1.22 MB（gzip 393 KB） |
| 小程序源码 | `@vue/compiler-sfc` 解析 | ✅ 15 个 Vue SFC + pages.json + manifest.json，0 失败 |

## 2. 后端接口冒烟测试

服务启动耗时约 7.7s，H2 建表与演示数据初始化成功，`/actuator/health` 返回 `UP`。

| # | 场景 | 请求 | 预期 | 实际 |
| --- | --- | --- | --- | --- |
| 1 | 首页聚合 | `GET /api/v1/home` | 分类 9、热销 8、服务 4 | ✅ 一致 |
| 2 | 商品分页 | `GET /api/v1/product/list?page=1&size=4` | total=12 | ✅ total=12 |
| 3 | 用户登录 | `POST /auth/login` | 返回 JWT、昵称、积分 | ✅ 1280 积分 |
| 4 | 购物车 | `GET /cart/list` → `POST /cart/add` | 加购后 count=1 | ✅ |
| 5 | 提交订单 | `POST /order/submit` | 生成订单、扣积分、算优惠 | ✅ 189 元商品，积分抵扣后 188 元 |
| 6 | Mock 支付 | `POST /order/{id}/pay` | 状态变为待发货 | ✅ status=2，返回模拟交易号 |
| 7 | 订单详情 | `GET /order/{id}` | 含明细、状态文案、支付时间 | ✅ |
| 8 | 订单列表 | `GET /order/list` | total 增加 | ✅ total=7 |
| 9 | AI 问答 | `POST /ai/chat` | 命中知识库 | ✅ source=knowledge |
| 10 | 管理员登录 | `POST /auth/admin/login` | 返回 ADMIN Token | ✅ |
| 11 | 数据看板 | `GET /admin/v1/dashboard` | 趋势 7 天、品类、热销、最近订单 | ✅ |
| 12 | 商品管理 | `GET /admin/v1/product/list` | total=12 | ✅ |
| 13 | 订单发货 | `PUT /admin/v1/order/{id}/ship` | 状态变为待收货 | ✅ |
| 14 | 确认收货 | `PUT /order/{id}/confirm` | 状态变为待评价 | ✅ |
| 15 | 物流查询 | `GET /order/{id}/logistics` | 返回快递公司、单号、轨迹 | ✅ |
| 16 | 服务预约 | `GET /appointment/list` | 2 条演示预约 | ✅ |
| 17 | 优惠券 | `GET /coupon/mine` | 3 张用户券 | ✅ |

## 3. 浏览器端到端测试（Playwright + Edge Headless）

脚本：`tools/ui_check.cjs`

| 步骤 | 操作 | 结果 |
| --- | --- | --- |
| 1 | 打开管理后台登录页 | ✅ 正常渲染 |
| 2 | `admin / admin123` 登录 | ✅ 跳转 `/dashboard` |
| 3 | 数据看板 | ✅ 统计卡、趋势图、品类环图、热销榜、最新订单、AI 卡片正常 |
| 4 | 商品管理 | ✅ 12 条商品、筛选、分页、上下架、编辑/删除按钮正常 |
| 5 | 订单管理 | ✅ 6 条订单、状态标签、发货入口正常 |
| 6 | AI 运营中心 | ✅ 知识库 12 条、日志、Prompt 模板正常 |
| 7 | 商城 `petuser / 123456` 登录 | ✅ 跳转首页，Header 显示昵称 |
| 8 | 商品详情 → 加入购物车 | ✅ 角标更新 |
| 9 | 购物车 → 结算 | ✅ 地址、优惠券、积分、金额计算正常 |
| 10 | 提交订单 → 确认支付 | ✅ 支付成功页，订单号生成 |

控制台错误：**0**（管理端与商城页面均无 JS 报错）。

## 4. 界面核验

已生成并人工检查以下截图（`screenshots/`）：

- `home.png` 商城首页
- `product.png` / `product-detail-logged.png` 商品详情
- `services.png` 服务列表
- `ai.png` AI 助手
- `cart.png` 购物车
- `checkout.png` 确认订单
- `order-success.png` 支付成功
- `admin-login.png` 管理端登录
- `admin-dashboard.png` 数据看板
- `admin-products.png` 商品管理
- `admin-orders.png` 订单管理
- `admin-ai.png` AI 运营中心

检查结论：布局、字体、间距、配色一致；无内容溢出、无图片缺失、无空白首屏。

## 5. 已知限制

1. **支付为 Mock**：未接入微信支付/支付宝真实网关，不产生扣款，也未实现异步回调验签与对账。
2. **小程序未在微信开发者工具中真机运行**：源码已通过 SFC 编译校验，但正式运行需 HBuilderX + 小程序 AppID，并按文档配置合法域名。
3. **售后流程未开放页面**：数据库表 `pet_aftersale` 已建立，接口与页面待二期。
4. **缓存/MQ 未强依赖**：当前使用数据库与本地定时任务；高并发场景需接入 Redis、RabbitMQ 并压测。
5. **图片为内置 SVG 素材**：未接入对象存储与上传服务。
6. **单元测试未编写**：本次以接口冒烟与端到端流程验证为主，后续按方案第 7 章补充 JUnit 5 + Mockito 测试。

## 6. 并发压测

已额外完成 500 并发浏览、500 人同时登录、200 并发下单测试：

- 500 并发浏览：2,523 RPS，P95 302ms，0 错误；
- 500 人同时登录：3.16s 全部成功，0 错误；
- 200 并发下单：P95 414ms，0 错误，无超卖。

详细环境、脚本和结果见 [并发与性能报告](performance.md)。

## 7. 后续测试建议

- 使用 JMeter 对商品列表、下单、AI 问答做 1000 并发压测；
- 使用 OWASP ZAP 做越权、SQL 注入、XSS 扫描；
- 对 AI 问答建立 100 条标准问答集，评估准确率与首字延迟；
- 补充订单状态机、库存并发、优惠券核销的单元测试；
- 小程序真机回归（iOS/Android 主流机型）。
