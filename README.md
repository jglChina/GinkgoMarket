# 成电银杏市场（GinkgoMarket）

面向校园的二手交易平台，前后端分离全栈项目：支持商品发布与检索、收藏、私信、下单交易、评价与信用分，以及管理端审核与数据看板。

## 功能特性

- **用户端**：注册 / 登录（JWT）、商品分类与关键词检索、价格筛选与排序、商品详情多图、发布多图商品、收藏、站内私信、下单与订单状态流转（条件更新防止并发超卖）、评价与卖家信用分联动
- **卖家**：我的商品管理、下架 / 重新上架、公开卖家主页（在售商品、收到的评价、好评率）
- **管理端**：ECharts 数据看板（近 7 日趋势、分类分布、订单状态分布）、商品审核、用户管理、订单查询

## 技术栈

| 层 | 技术 |
| --- | --- |
| 后端 | Spring Boot 3.3.5、MyBatis-Plus 3.5.7、MySQL、Hutool（JWT / BCrypt）、Knife4j、Maven |
| 前端 | Vue 3、Vite、Vue Router、Pinia、Element Plus、Axios、ECharts |
| 部署 | systemd、Nginx（配置模板见 `deploy/`） |

## 项目结构

```
project1/
├── backend/            # Spring Boot 后端（入口：uestc.ginkgomarket.GinkgoMarketApplication）
│   └── src/main/resources/application.yml
├── frontend/           # Vue3 + Vite 前端
├── db/
│   └── UESTC-GinkgoMarket-init.sql   # 建库 + 建表 + 演示数据
├── deploy/             # systemd 服务与 Nginx 配置模板
├── design/             # Logo 等设计文件
└── upload/             # 演示图片（运行时上传目录）
```

## 快速开始

### 1. 环境要求

JDK 17、Maven 3.9+、Node.js 18+、MySQL 8.0+（或 9.x）

### 2. 初始化数据库

```bash
mysql -uroot -p < db/UESTC-GinkgoMarket-init.sql
```

脚本会创建 `GinkgoMarket` 库（含 8 张表与演示数据，管理员账号为 `alice`）。Linux 下 MySQL 区分大小写，请保持库名为 `GinkgoMarket`。

### 3. 启动后端

默认连接 `localhost:3306/GinkgoMarket`，用户 `root`、密码 `123456`；可通过环境变量覆盖（Windows PowerShell 示例）：

```powershell
$env:DB_PASSWORD="你的MySQL密码"
$env:FILE_UPLOAD_PATH="D:/你的路径/project1/upload/"
cd backend
mvn spring-boot:run
```

`application.yml` 支持的环境变量：`SERVER_PORT`、`DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`JWT_SECRET`、`FILE_UPLOAD_PATH`、`MYBATIS_LOG_IMPL`。

接口文档（Knife4j）：<http://localhost:8080/doc.html>

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

打开 <http://localhost:5173>，Vite 已将 `/api`、`/upload` 代理到 `localhost:8080`。

## 部署说明

`deploy/ginkgomarket.service`（systemd 托管后端 jar）与 `deploy/nginx.conf`（静态资源 + `/api`、`/upload` 反向代理）可直接用于 Linux 服务器部署，目录约定为 `/www/ginkgomarket/{backend,dist,upload}`，线上通过环境变量传入数据库密码与 JWT 密钥。

## 说明

- 演示数据中的账号密码仅用于展示，正式部署前请修改密码与 `JWT_SECRET`
- 商品图片保存在 `file.upload-path` 对应目录，通过后端 `/upload/**` 静态映射访问
