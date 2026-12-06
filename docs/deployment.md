# 部署与运维

## 1. 环境要求

| 组件 | 版本 | 说明 |
| --- | --- | --- |
| JDK | 21（兼容 17） | 后端运行 |
| Maven | 3.9+ | 构建 |
| Node.js | 20 LTS+ | 前端构建 |
| MySQL | 8.0 | 生产数据库 |
| Nginx | 1.24+ | 静态资源与反向代理 |
| Docker | 24+（可选） | 一键部署 |
| 微信开发者工具 | 最新版 | 小程序调试与提审 |

## 2. 本地开发

```bash
# 后端（H2，零依赖）
cd backend
mvn spring-boot:run

# 商城
cd frontend/mall
npm install --registry=https://registry.npmmirror.com
npm run dev

# 管理后台
cd frontend/admin
npm install --registry=https://registry.npmmirror.com
npm run dev
```

| 服务 | 地址 |
| --- | --- |
| 后端 API | http://localhost:8080 |
| H2 控制台 | http://localhost:8080/h2-console |
| 商城 | http://localhost:5173 |
| 管理后台 | http://localhost:5174 |

## 3. 生产构建

```bash
# 后端
cd backend
mvn -DskipTests clean package
# 产物：target/pet-shop-backend-1.0.0.jar

# 商城
cd frontend/mall
npm ci
npm run build
# 产物：dist/

# 管理后台
cd frontend/admin
npm ci
npm run build
# 产物：dist/
```

> Windows 下若 esbuild 报临时文件 `Access is denied`，将 `TEMP`/`TMP` 指向项目内目录后重试。

## 4. 生产配置

`backend/src/main/resources/application-prod.yml` 通过环境变量读取：

| 变量 | 必填 | 说明 |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | 是 | 固定 `prod` |
| `DB_HOST` / `DB_PORT` / `DB_NAME` | 否 | 默认 `localhost/3306/pet_shop` |
| `DB_USERNAME` / `DB_PASSWORD` | 是 | 数据库账号 |
| `JWT_SECRET` | 是 | 至少 32 位随机字符串 |
| `AI_ENABLED` | 否 | 默认 `false` |
| `AI_API_KEY` | 否 | 大模型 API Key |
| `AI_BASE_URL` / `AI_MODEL` | 否 | 默认 DashScope 兼容模式 / `qwen-plus` |

初始化数据库：

```bash
mysql -uroot -p < sql/pet_shop.sql
```

已有数据库升级到商家门店隔离时，先备份数据库，再执行一次 `sql/migrations/20261206_merchant_tenant_scope.sql`。新建数据库已包含所需字段，不要重复执行该迁移。

平台管理员可通过 `POST /api/admin/v1/merchants` 创建绑定门店的商家账号，请求体示例：

```json
{
  "username": "store001",
  "password": "请设置强密码",
  "nickname": "静安店商家",
  "storeId": 1
}
```

门店 ID 可通过公开门店接口 `GET /api/v1/store/list` 查询。已有商品需要由平台管理员通过商品归属接口分配到门店；历史订单的门店归属不会自动推断，默认仍为平台订单。

## 5. Docker Compose 部署

```bash
# 1. 构建前端（dist 会被挂载进 Nginx）
cd frontend/mall && npm ci && npm run build
cd ../admin && npm ci && npm run build

# 2. 启动
cd ../../deploy
cp .env.example .env
# 修改 .env：MYSQL_PASSWORD、JWT_SECRET
docker compose up -d --build

# 3. 查看状态
docker compose ps
docker compose logs -f backend
```

| 服务 | 端口 | 说明 |
| --- | --- | --- |
| nginx | 80 / 8081 | 商城 / 管理后台 |
| backend | 8080 | Spring Boot |
| mysql | 3306 | MySQL 8.0，首次启动导入 `sql/pet_shop.sql` |

访问：

- 商城 <http://localhost>
- 管理后台 <http://localhost:8081>

### 5.1 Nginx 要点

- 商城与管理后台使用不同端口，避免 Vue Router History 模式冲突。
- `/api/` 反向代理到 `backend:8080`，保留 `Host`、`X-Real-IP`、`X-Forwarded-For`。
- `/images/` 由后端静态资源提供，设置 7 天缓存。
- 生产环境需配置 HTTPS 证书与 `listen 443 ssl`，并将 80 重定向到 443。

## 6. HTTPS 与域名

1. 域名完成 ICP 备案（大陆服务器必须）。
2. 申请 SSL 证书（Let's Encrypt / 云厂商免费证书）。
3. Nginx 配置 443、TLS 1.2+、HSTS。
4. 小程序公众平台配置 request/uploadFile/downloadFile 合法域名（必须 HTTPS）。
5. 微信支付需配置商户号、API v3 密钥、支付回调域名。

## 7. 数据备份

```bash
# 每日全量备份
mysqldump -uroot -p --single-transaction --routines --triggers pet_shop \
  > /backup/pet_shop_$(date +%F).sql

# 保留 30 天
find /backup -name 'pet_shop_*.sql' -mtime +30 -delete
```

建议：

- 开启 Binlog，RPO 控制在 5 分钟内；
- 每周验证一次备份可恢复；
- 图片等静态资源使用对象存储并开启跨区域复制。

## 8. 监控与日志

- Spring Boot Actuator：`/actuator/health`、`/actuator/metrics`。
- 生产建议接入 Prometheus + Grafana，JVM/接口 P95/错误率/连接池告警。
- 日志输出到 `./logs`，按天滚动，保留 30 天；敏感字段脱敏。
- 关键告警：接口错误率 > 1%、P95 > 1s、库存不足、支付回调失败、AI 调用失败率。

## 9. 上线检查清单

- [ ] 修改默认管理员密码与 `JWT_SECRET`
- [ ] 数据库账号最小权限，端口不对外暴露
- [ ] 全站 HTTPS，HttpOnly/安全响应头
- [ ] 支付商户资质、回调验签、对账任务
- [ ] AI Key 配额与月度预算告警
- [ ] 备份与回滚预案演练
- [ ] 小程序类目、隐私协议、用户协议审核
- [ ] 核心链路压测（商品列表/下单/支付回调）
