# 成电银杏市场（GinkgoMarket）

这是一个面向校园的简易二手交易平台，为前后端分离全栈项目，它的功能主要包括：支持商品发布与按条件检索、收藏、私信、下单交易、评价与信用分，以及管理端审核与数据看板。

## 写在前面

在正式介绍项目的功能和技术栈之前我想先写一个前言，主要是说说我自己的一些感受，虽然也不会被多少人看到，哈哈哈。这个项目算是我的第二个完成的全栈项目吧，我自己是这样认为的。我转码也差不多半年了，从最初的连java都不知道是什么到现在算是了解了一些java的基础知识。学习的过程是痛苦的，尤其是在这个ai快速发展的时代，甚至你都不知道明年还会不会有后端或者全栈这个岗位，反正就是一边迷茫着一边学着。算了，就说到这吧，我现在也要去投简历找实习了，不知道我这两个low项目有没有公司愿意看，愿意招我做实习生，嘿嘿。最后祝愿大家，不管大家看不看得到，也祝愿自己，前路顺遂，扶摇直上！

## 功能特性

- **用户端**：注册 / 登录（JWT）、商品分类与关键词检索、价格筛选与排序、商品详情多图、发布多图商品、收藏、站内私信、下单与订单状态、评价与卖家信用分联动
- **卖家**：我的商品管理、下架 / 重新上架商品、卖家主页（包括在售商品、收到的评价、好评率）
- **管理端**：ECharts 数据看板（近 7 日趋势、分类分布、订单状态分布）、商品审核、用户管理、订单查询

## 技术栈

| 层 | 技术 |
| --- | --- |
| 后端 | Spring Boot 3.3.5、MyBatis-Plus 3.5.7、MySQL、Hutool（JWT / BCrypt）、Knife4j、Maven |
| 前端 | Vue 3、Vite、Vue Router、Pinia、Element Plus、Axios、ECharts |

## 项目结构

```
project1/
├── backend/            # Spring Boot 后端（入口：uestc.ginkgomarket.GinkgoMarketApplication）
│   └── src/main/resources/application.yml
├── frontend/           # Vue3 + Vite 前端
├── db/
│   └── UESTC-GinkgoMarket-init.sql   # 建库 + 建表 + 演示数据
├── design/             # Logo 等设计文件
└── upload/             # 演示图片
```

## 快速开始

### 1. 环境要求

JDK 17、Maven 3.9+、Node.js 18+、MySQL 8.0+（或 9.x）

### 2. 初始化数据库

```bash
mysql -uroot -p < db/UESTC-GinkgoMarket-init.sql
```

脚本会创建 `GinkgoMarket` 库（含 8 张表与演示数据，管理员账号为 `alice`）。

### 3. 启动后端

进入 `backend` 目录，用 Maven 启动 Spring Boot，默认端口为 8080。启动前请先完成上面的数据库初始化。

默认连接 `localhost:3306/GinkgoMarket`，用户 `root`、密码 `123456`；可通过环境变量覆盖（Windows PowerShell 示例）：

```powershell
$env:DB_PASSWORD="你的MySQL密码"
$env:FILE_UPLOAD_PATH="D:/你的路径/project1/upload/"
cd backend
mvn spring-boot:run
```

`application.yml` 支持的环境变量：`SERVER_PORT`、`DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`JWT_SECRET`、`FILE_UPLOAD_PATH`、`MYBATIS_LOG_IMPL`。

启动成功后，控制台会打印“成电银杏市场后端启动成功”，访问 <http://localhost:8080/api/ping> 应返回 `pong`。

本项目接口文档（Knife4j）（启动后端后访问）：<http://localhost:8080/doc.html>

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

打开 <http://localhost:5173>，Vite 已将 `/api`、`/upload` 代理到 `localhost:8080`。

## 说明

- 演示数据中的账号密码仅用于展示，正式在自己的电脑上运行前请修改相关密码处，设为自己的数据库密码
- 商品演示图片保存在 `file.upload-path` 对应目录，通过后端 `/upload/**` 静态映射访问
