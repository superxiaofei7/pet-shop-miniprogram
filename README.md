# 宠爱之家 · 宠物商城与门店运营平台

> 面向宠物家庭与线下门店的商品、预约和运营平台。包含 Web 商城、消费者微信小程序、商家工作台和平台管理后台，共用一套 Spring Boot 服务。
>
> 提供商品浏览与下单、门店服务预约、订单履约、商家门店数据隔离、AI 养宠问答及平台运营等核心业务闭环。

`Java 21` · `Spring Boot 3.2` · `MyBatis-Plus` · `MySQL 8.0 / H2` · `Vue 3` · `uni-app` · `JWT` · `Docker / Nginx`

## 界面预览

| 用户商城首页 | 运营数据看板 |
| --- | --- |
| ![商城首页](screenshots/home.png) | ![数据看板](screenshots/admin-dashboard.png) |

| AI 养宠助手 | 商品详情 |
| --- | --- |
| ![AI 助手](screenshots/ai.png) | ![商品详情](screenshots/product.png) |

> 更多界面截图见 [`screenshots/`](screenshots/)。

---

## 一、项目简介

「宠爱之家」是一套服务于消费者、门店商家和平台运营人员的宠物零售与服务预约系统。商品、订单、门店、预约和账号权限由同一后端提供 API，前端按使用角色提供不同工作台。

- **消费者 Web 商城**：商品分类与搜索、SKU 选择、购物车、地址与结算、优惠券、积分抵扣、订单/物流、服务预约、会员信息和 AI 助手。
- **消费者微信小程序**：提供移动端浏览、购物、订单、门店预约、优惠券及 AI 对话体验。
- **商家工作台（Web + 小程序）**：查看本门店经营概览、管理本店商品、处理本店订单与发货、处理本店服务预约。
- **平台管理后台**：全平台看板、商品与门店归属、订单、用户、预约、商家账号、AI 知识库、Prompt 和调用成本统计。
- **业务后端**：REST API、JWT 身份鉴权、角色权限、按门店的数据范围校验、库存乐观锁、订单状态流转、预约冲突校验及统一异常处理。

项目默认使用 **H2 内存数据库** 启动，开箱即用；生产环境切换 **MySQL 8.0**（`sql/pet_shop.sql` 已提供完整建表与演示数据）。

### 角色与门店数据边界

- **消费者（`USER`）**：管理自己的购物车、地址、订单、预约和会员数据。
- **平台管理员（`ADMIN`）**：通过网页后台管理全平台业务，并创建商家账号、绑定门店、分配门店商品。
- **门店商家（`MERCHANT`）**：账号绑定一个启用中的门店，只能通过商家 API 查看和操作该门店的商品、订单、履约和预约。
- 商家门店 ID 由后端从已验证的 JWT 身份中取得，不信任前端提交的门店 ID。商品归属写入 `pet_product.store_id`，新订单由商品归属确定 `pet_order.store_id`，预约使用 `pet_appointment.store_id`。
- 为确保一笔订单只有一个履约责任方，**同一订单不能混入不同门店或平台商品**；需要分开结算。

##> **项目定位与边界**：这是可运行的教学/演示型核心业务 MVP，不是完整的生产电商 SaaS。真实支付、退款售后、发票、快递平台、商家结算、细粒度员工权限、消息通知、完整自动化测试和监控告警尚未全部实现。详细差距见 [需求落实对照表](docs/requirements-traceability.md)。

---

## 二、功能清单

| 模块 | 已实现能力 |
| --- | --- |
| 认证 | 用户注册/登录、管理员登录、JWT 无状态鉴权、密码 BCrypt 加盐 |
| 商品 | 分类树、品牌、商品列表/筛选/排序/分页、详情、SKU、评价、AI 摘要、推荐；平台可将商品分配给门店 |
| 购物车 | 加购、数量修改、勾选、全选、删除、失效商品标识、角标 |
| 订单 | 购物车/立即购买下单、运费、优惠券、积分抵扣、Mock 支付、取消、发货、确认收货、订单日志、物流轨迹、评价；订单按门店归属 |
| 服务 | 服务列表/详情、门店、服务人员、可约时段、预约冲突校验、取消预约；平台与所属门店可处理预约 |
| 营销 | 优惠券模板、领券、我的优惠券、下单核销与取消退回 |
| 会员 | 成长值/等级、积分流水、消费返积分、评价返积分、等级权益 |
| AI | 知识库检索、多轮会话、兜底回答、可选大模型增强、推荐、对话日志、按日 Token/估算成本统计、Prompt 模板 |
| 平台后台 | 全局看板、商品 CRUD/门店归属、订单、用户启停、预约、商家账号与门店绑定、AI 知识库/Prompt/日志 |
| 商家端 | 独立商家登录；门店看板、商品 CRUD/上下架、本店订单查询与发货、本店预约处理 |
| 工程化 | 统一响应/错误码、参数校验、全局异常、分页插件、定时任务、Docker Compose、Nginx、初始化 SQL |

### 核心业务流程

1. **消费者购买**：浏览商品时可按门店筛选；商品详情和购物车展示配送商家。提交订单时后端从商品记录读取门店归属并写入订单，不接受客户端自行指定商家。
2. **订单履约**：一笔订单只能包含同一门店的商品；不同门店商品需分开结算。对应门店的商家可查看订单并填写物流信息，平台管理员可查看全平台订单。
3. **商家入驻与运营**：平台管理员在网页端创建商家账号并绑定启用中的门店；商家登录后只访问绑定门店的商品、订单、预约和经营统计。门店变更或停用后，旧 Token 不再有效。
4. **门店服务**：消费者预约时选择门店；商家只处理所属门店的预约，服务人员必须属于所选门店。
5. **AI 助手**：优先检索本地知识库；开启大模型后由兼容 OpenAI 的模型生成回答。按日成本表只统计成功的大模型调用；缺少供应商 Token 用量时按文本长度估算，金额仅供参考。

---

## 三、并发能力

已针对“几百并发 + 几百人同时登录”完成压测与优化，本机单实例结果：

| 场景 | 结果 |
| --- | --- |
| 500 并发持续浏览 | 2,523 RPS，P95 **302ms**，0 错误 |
| 500 人同时登录 | **3.16 秒**全部成功，0 错误 |
| 500 已登录用户浏览 | 3,796 RPS，P95 151ms |
| 200 并发下单 | P95 **414ms**，0 错误，无超卖 |

已启用 Tomcat 400 线程、Hikari 40/50 连接、Caffeine 热点缓存、订单列表批量查询、库存乐观锁。
生产建议 2 台 4C8G + MySQL + Nginx，详见 [并发与性能报告](docs/performance.md)。

> 测试为本机 loopback + H2，未经过 Nginx/HTTPS/真实网络，结果偏乐观；上线前需在 MySQL + HTTPS 环境复测。

## 四、技术栈

| 层次 | 选型 |
| --- | --- |
| 后端 | Java 21、Spring Boot 3.2.5、Spring Security 6、MyBatis-Plus 3.5.7、JJWT 0.11.5 |
| 数据库 | 开发：H2 2.x（MySQL 兼容模式）；生产：MySQL 8.0 |
| Web | Vue 3.4、TypeScript、Vite 5、Element Plus 2.7、Pinia、Vue Router、Axios、ECharts |
| 小程序 | uni-app（Vue 3）、微信开发者工具 / HBuilderX |
| 部署 | Docker / Docker Compose、Nginx |
| AI | 本地知识库检索 + 可选 DashScope/OpenAI 兼容接口 |

> 设计文档还规划了 Redis、RabbitMQ、XXL-Job、MinIO 等中间件。本期为保证“克隆即可运行”，未强制依赖这些组件；对应能力以可替换的简化实现落地（见第九节）。

---

## 五、目录结构

```text
商品销售小程序/
├── backend/                         # Spring Boot 后端
│   ├── src/main/java/com/petshop/
│   │   ├── common/                  # 统一响应、异常、配置、初始化
│   │   ├── security/                # JWT、Spring Security、登录主体
│   │   ├── user/                    # 用户、会员、地址、认证
│   │   ├── product/                 # 分类、品牌、商品、SKU、评价查询
│   │   ├── cart/                    # 购物车
│   │   ├── order/                   # 订单、支付、物流、定时任务
│   │   ├── service/                 # 门店、服务项目、预约
│   │   ├── marketing/               # 优惠券
│   │   ├── ai/                      # 知识库、对话、推荐
│   │   ├── admin/                   # 管理端聚合接口、看板
│   │   └── job/                     # 订单超时/自动收货
│   └── src/main/resources/db/h2/    # H2 建表与演示数据
├── frontend/
│   ├── mall/                        # Web 用户商城（5173）
│   └── admin/                       # 运营管理后台（5174）
├── miniprogram/                     # uni-app 微信小程序源码
├── sql/pet_shop.sql                 # MySQL 8.0 完整建表 + 演示数据
├── deploy/                          # Docker Compose、Nginx、Dockerfile、env 示例
├── docs/                            # 架构、接口、数据库、部署、测试文档
└── tools/                           # SVG 素材生成、MySQL 脚本生成、构建辅助
```

---

## 六、快速开始

### 5.1 环境要求

- JDK 21（或 17）+ Maven 3.9+
- Node.js 20+（推荐 20/22）与 npm
- 可选：MySQL 8.0、Docker Desktop、HBuilderX / 微信开发者工具

### 5.2 启动后端（H2，零配置）

```bash
cd backend
mvn spring-boot:run
# 或
mvn -DskipTests package
java -jar target/pet-shop-backend-1.0.0.jar
```

启动后：

- API：<http://localhost:8081/api/v1>
- 健康检查：<http://localhost:8081/actuator/health>
- H2 控制台：<http://localhost:8081/h2-console>（JDBC URL：`jdbc:h2:mem:petshop`，用户名 `sa`，密码为空）

首次启动自动初始化 12 件商品、6 项服务、优惠券、订单等演示数据。

### 5.3 启动 Web 商城

```bash
cd frontend/mall
npm install --registry=https://registry.npmmirror.com
npm run dev
```

访问 <http://localhost:5173>，`/api` 已代理到 `localhost:8081`。

### 5.4 启动管理后台

```bash
cd frontend/admin
npm install --registry=https://registry.npmmirror.com
npm run dev
```

访问 <http://localhost:5174>。网页端默认进入商家登录；平台管理员从 **`/admin/login`** 登录，商家从 **`/login`** 登录。

### 5.5 运行小程序

> **注意**：`miniprogram/` 是 uni-app 源码，**没有 `app.json`**，不能直接用微信开发者工具导入。
> 微信开发者工具要导入的是编译产物：`miniprogram/dist/build/mp-weixin`。

**方式 A：直接导入已编译产物（最快）**

1. 启动后端（本项目后端在 8081）；
2. 微信开发者工具 → 导入项目，目录选择：

```text
miniprogram\dist\build\mp-weixin
```

3. 详情 → 本地设置 → 勾选「不校验合法域名、web-view（业务域名）、TLS 版本以及 HTTPS 证书」。

**方式 B：修改源码后重新编译**

```bash
cd miniprogram
npm install --registry=https://registry.npmmirror.com
npm run build:mp-weixin
```

然后重新导入 `dist/build/mp-weixin`。

**方式 C：HBuilderX**

使用 HBuilderX 导入 `miniprogram/` 源码目录，运行到微信开发者工具；HBuilderX 会自动编译。

`miniprogram/common/config.js` 中的 `BASE_URL` 当前为 `http://localhost:8081`；真机调试改成电脑局域网 IP（如 `http://192.168.1.10:8081`），正式发布改为已备案 HTTPS 域名。

> 小程序端图片通过后端静态资源 `/images/**` 提供，因此后端必须可访问。
>
> 消费者小程序「我的」页提供「商家工作台」入口。商家账号须由网页管理端「商家账号」页面创建并绑定门店；商家 Token 仅访问该门店的商品、订单和预约数据。平台管理员仍使用网页管理端处理全局业务。

### 5.6 演示账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 用户 | `petuser` | `123456` |
| 管理员 | `admin` | `admin123` |

> 商家账号没有预置演示账号。平台管理员登录后，在网页管理端「商家账号」页面创建账号并绑定门店。

---

## 七、接口速览

统一响应：

```json
{ "code": 0, "message": "success", "data": {}, "timestamp": 1764830000000 }
```

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/v1/auth/register` | 用户注册 |
| POST | `/api/v1/auth/login` | 用户登录 |
| POST | `/api/v1/auth/admin/login` | 管理员登录 |
| GET | `/api/v1/home` | 首页聚合数据 |
| GET | `/api/v1/product/list` | 商品分页（分类/关键词/价格/排序） |
| GET | `/api/v1/product/{id}` | 商品详情（SKU/图片/评分） |
| GET | `/api/v1/product/{id}/reviews` | 商品评价 |
| GET | `/api/v1/cart/list` · POST `/cart/add` | 购物车 |
| POST | `/api/v1/order/submit` | 提交订单 |
| POST | `/api/v1/order/{id}/pay` | 支付（演示 Mock） |
| PUT | `/api/v1/order/{id}/confirm` | 确认收货 |
| GET | `/api/v1/order/{id}/logistics` | 物流轨迹 |
| POST | `/api/v1/appointment` | 服务预约 |
| POST | `/api/v1/ai/chat` | AI 问答 |
| GET | `/api/v1/ai/recommend` | AI 推荐 |
| GET | `/api/admin/v1/dashboard` | 经营看板 |
| GET/POST/PUT | `/api/admin/v1/product` | 商品管理 |
| PUT | `/api/admin/v1/order/{id}/ship` | 订单发货 |
| GET/POST/PUT/DELETE | `/api/admin/v1/ai/knowledge` | AI 知识库维护 |

完整接口、请求体与错误码见 [`docs/api.md`](docs/api.md)。

---

## 八、数据库

- 开发：H2 内存库，后端启动时执行 `backend/src/main/resources/db/h2/schema.sql` 与 `data.sql`。
- 生产：导入 [`sql/pet_shop.sql`](sql/pet_shop.sql)（38 张表，含索引、注释与演示数据）。

```bash
mysql -uroot -p < sql/pet_shop.sql
cd backend
SPRING_PROFILES_ACTIVE=prod DB_PASSWORD=你的密码 JWT_SECRET=至少32位随机串 mvn spring-boot:run
```

核心表：`sys_user`、`pet_product`、`pet_product_sku`、`pet_cart`、`pet_order`、`pet_order_item`、`pet_service`、`pet_appointment`、`pet_coupon_template`、`ai_knowledge`、`ai_chat_log` 等。

详见 [`docs/database.md`](docs/database.md)。

---

## 九、实现说明与取舍

为满足“可运行、可验证、可扩展”，本期做了如下工程取舍，并在代码中预留扩展点：

| 设计文档方案 | 本期实现 | 扩展方式 |
| --- | --- | --- |
| 13 个 Maven 子模块 | 模块化单体，按业务域分包（user/product/order/...） | 各包边界清晰，可逐步抽为独立 module/服务 |
| Redis 缓存、分布式锁 | H2/MySQL + 数据库乐观锁扣库存；缓存接口未强依赖 | 引入 Redis 后替换库存预扣与热点缓存实现 |
| RabbitMQ 延迟队列取消订单 | Spring `@Scheduled` 每分钟扫描超时订单 | 替换为 RabbitMQ 延迟插件或 RocketMQ 定时消息 |
| 微信/支付宝真实支付 | `OrderService.pay` 演示 Mock，返回模拟交易号 | 接入微信支付 V3 / 支付宝 SDK，保留回调幂等逻辑 |
| 售后流程 | 数据库表已建，用户端/管理端页面未开放 | 按 `pet_aftersale` 状态机补充接口与页面 |
| Spring AI + 向量库 | 本地知识库关键词/二元组检索 + 可选大模型 | 配置 `AI_ENABLED=true` 与 `AI_API_KEY` 即切换大模型 |
| XXL-Job | Spring 定时任务 | 将 `OrderJob` 迁移为 XXL-Job Handler |
| MinIO/OSS | 商品图使用内置 SVG 静态资源 | 增加上传接口并替换图片 URL |

> 支付为演示 Mock，不会产生真实扣款；上线前必须完成商户资质、支付回调验签与对账。

---

## 十、测试与验证

已在当前环境完成：

- 后端 `mvn -DskipTests package` 构建通过，服务正常启动；
- 用户登录、首页、商品分页、加购、下单、Mock 支付、订单查询、物流、确认收货、预约、优惠券、AI 问答接口均通过冒烟测试；
- 管理端登录、看板统计、商品分页、订单发货接口通过；
- Web 商城与 admin 后台 `npm run build` 生产构建通过。

详细记录见 [`docs/test-report.md`](docs/test-report.md)。

---

## 十一、部署

```bash
# 1. 构建前端
cd frontend/mall && npm ci && npm run build
cd ../admin && npm ci && npm run build

# 2. 启动容器（MySQL + 后端 + Nginx）
cd ../../deploy
cp .env.example .env
docker compose up -d --build
```

访问：

- 商城：<http://localhost>
- 管理后台：<http://localhost:8081>
- 后端健康检查：<http://localhost:8080/actuator/health>

详见 [`docs/deployment.md`](docs/deployment.md)。

---

## 十二、文档索引

- [需求落实对照表（重要）](docs/requirements-traceability.md)
- [并发与性能报告](docs/performance.md)
- [系统架构设计](docs/architecture.md)
- [API 接口文档](docs/api.md)
- [数据库设计](docs/database.md)
- [部署与运维](docs/deployment.md)
- [测试报告](docs/test-report.md)

---

## 十三、常见问题

**端口被占用**：后端默认 8080、商城 5173、后台 5174、Nginx 80/8081。后端可用 `SERVER_PORT=8081` 启动；前端在 `frontend/*/.env.local` 中设置 `VITE_API_TARGET=http://localhost:8081` 即可切换。

**如何复现并发测试**：先启动后端，再执行 `BASE_URL=http://localhost:8081 node perf/load_test.mjs browse 500 15` 或 `login 500`；下单压测见 `perf/checkout_test.mjs`。

**Maven `clean` 报 `Failed to delete ...target\pet-shop-backend-1.0.0.jar`**：Windows 下正在运行的 JVM 会锁定 `-jar` 启动的 jar 文件。先停止后端进程（`jps -l` 找到进程，或任务管理器结束 `java.exe`），再执行 `mvn clean`；开发时更推荐 `mvn spring-boot:run`，或把 jar 复制到 `backend/run/` 后从该目录启动，避免锁住 `target`。

**IDEA 执行 `spring-boot:run` 报 `No plugin found for prefix 'spring-boot'`**：Maven 当前工作目录不是 `backend`（例如在 `docs` 目录执行），该目录没有 `pom.xml`，因此找不到 Spring Boot 插件。把 Maven 运行配置的 Working directory 改为 `backend`，或直接执行 `mvn -f backend/pom.xml spring-boot:run -Dspring-boot.run.arguments=--server.port=8081`。

**IDEA 启动时出现 `IllegalArgumentException: Illegal group reference` / `com.linkkou.mybatis.log.LogInterceptor`**：这是 IDEA 插件 **MyBatis Log EasyPlus** 在格式化 SQL 时，把 BCrypt 密码中的 `$` 当成正则分组引用导致的，属于插件自身异常；SQL 实际已执行成功。禁用/升级该插件即可，不影响项目代码与生产运行。性能压测时也建议关闭该插件，避免 agent 干扰。

**前端构建报 `spawn EPERM` / esbuild 临时文件被拒绝**：将 `TEMP`、`TMP` 指向项目内可写目录后再构建：

```powershell
$env:TEMP = "$PWD\.tmp"; $env:TMP = "$PWD\.tmp"; npm run build
```

**小程序请求失败**：确认后端已启动、`BASE_URL` 可访问，并在微信开发者工具关闭域名校验；真机不能使用 `localhost`。

**AI 回答来自“知识库/智能兜底”**：默认未配置大模型。设置 `AI_ENABLED=true`、`AI_API_KEY` 后重启后端即可启用大模型增强；未配置时仍可正常问答。

---

> 本项目为教学/演示用途，商品、品牌、门店与评价数据均为虚构。生产使用前请完成 ICP 备案、隐私政策、支付资质、等保与内容合规评估。
