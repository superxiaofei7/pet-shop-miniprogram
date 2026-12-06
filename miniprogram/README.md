# 宠爱之家微信小程序（uni-app）

> 这是 **uni-app 源码**，不是微信原生小程序目录。
> 微信开发者工具不能直接导入本目录，必须导入编译产物 `dist/build/mp-weixin`。

## 一、直接运行（已编译）

1. 启动后端（默认 8080；本机 8080 被占用时用 8081，并确认 `common/config.js` 的 `BASE_URL` 一致）；
2. 打开微信开发者工具 → 导入项目；
3. 目录选择：

```text
miniprogram\dist\build\mp-weixin
```

4. AppID 可先用测试号，或替换 `dist/build/mp-weixin/project.config.json` 中的 `appid`；
5. 详情 → 本地设置 → 勾选「不校验合法域名、web-view（业务域名）、TLS 版本以及 HTTPS 证书」。

## 二、重新编译

```bash
cd miniprogram
npm install --registry=https://registry.npmmirror.com
npm run build:mp-weixin
```

产物：`dist/build/mp-weixin`（包含 `app.json`、`pages/`、`app.js` 等，可直接导入微信开发者工具）。

开发监听：

```bash
npm run dev:mp-weixin
```

## 三、HBuilderX 方式（可选）

HBuilderX 可直接打开 `miniprogram/` 源码目录，运行 → 运行到小程序模拟器 → 微信开发者工具。HBuilderX 会自动把 uni-app 编译成微信原生结构。

## 四、接口地址

`common/config.js`：

```js
export const BASE_URL = 'http://localhost:8081'
```

- 微信开发者工具模拟器可用 `localhost`；
- 真机调试必须改成电脑局域网 IP（如 `http://192.168.1.10:8081`），且手机与电脑同一网络；
- 正式发布必须使用已备案 HTTPS 域名，并在微信公众平台配置合法域名。

## 五、目录说明

```text
miniprogram/
├── pages/                 # 页面（Vue SFC）
├── components/            # 商品卡片等组件
├── common/                # 请求封装、配置、格式化
├── App.vue / main.js      # uni-app 入口
├── pages.json / manifest.json
├── scripts/mp.cjs         # 跨平台构建脚本
└── dist/build/mp-weixin/  # 编译产物（导入微信开发者工具）
```
