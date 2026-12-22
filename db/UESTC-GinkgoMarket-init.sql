-- 成电银杏市场（GinkgoMarket）完整初始化脚本：建库 + 建表 + 演示数据
-- 用法（Linux/Windows 均可）：mysql -uroot -p < UESTC-GinkgoMarket-init.sql
-- 注意：Linux 下 MySQL 库名区分大小写，脚本已固定库名为 GinkgoMarket，与 application.yml 中一致

CREATE DATABASE IF NOT EXISTS `GinkgoMarket` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `GinkgoMarket`;

create table if not exists category
(
    id          bigint auto_increment comment '主键'
        primary key,
    name        varchar(32)                        not null comment '分类名称',
    sort        int      default 0                 not null comment '排序值，越小越靠前',
    create_time datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    constraint uk_name
        unique (name)
)
    comment '商品分类表' charset = utf8mb4;

create table if not exists favorite
(
    id          bigint auto_increment comment '主键'
        primary key,
    user_id     bigint                             not null comment '用户ID',
    product_id  bigint                             not null comment '商品ID',
    create_time datetime default CURRENT_TIMESTAMP not null comment '收藏时间',
    constraint uk_user_product
        unique (user_id, product_id) comment '同一用户同一商品只能收藏一次'
)
    comment '收藏表' charset = utf8mb4;

create table if not exists message
(
    id           bigint auto_increment comment '主键'
        primary key,
    from_user_id bigint                             not null comment '发送人ID',
    to_user_id   bigint                             not null comment '接收人ID',
    product_id   bigint                             null comment '关联商品ID',
    content      varchar(500)                       not null comment '消息内容',
    is_read      tinyint  default 0                 not null comment '0-未读 1-已读',
    create_time  datetime default CURRENT_TIMESTAMP not null comment '发送时间'
)
    comment '站内私信表' charset = utf8mb4;

create index idx_from
    on message (from_user_id);

create index idx_to_read
    on message (to_user_id, is_read);

create table if not exists orders
(
    id            bigint auto_increment comment '主键'
        primary key,
    order_no      varchar(32)                        not null comment '订单号',
    product_id    bigint                             not null comment '商品ID',
    buyer_id      bigint                             not null comment '买家ID',
    seller_id     bigint                             not null comment '卖家ID',
    product_title varchar(64)                        not null comment '下单时商品标题（快照）',
    product_cover varchar(255)                       null comment '下单时商品封面（快照）',
    amount        decimal(10, 2)                     not null comment '成交金额（快照）',
    status        tinyint  default 0                 not null comment '0-待卖家确认 1-待买家收货 2-已完成 3-已取消',
    remark        varchar(255)                       null comment '买家留言',
    create_time   datetime default CURRENT_TIMESTAMP not null comment '下单时间',
    update_time   datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    constraint uk_order_no
        unique (order_no)
)
    comment '订单表' charset = utf8mb4;

create index idx_buyer
    on orders (buyer_id);

create index idx_product
    on orders (product_id);

create index idx_seller
    on orders (seller_id);

create table if not exists product
(
    id             bigint auto_increment comment '主键'
        primary key,
    title          varchar(64)                        not null comment '商品标题',
    description    text                               null comment '商品描述',
    price          decimal(10, 2)                     not null comment '售价',
    original_price decimal(10, 2)                     null comment '原价',
    category_id    bigint                             not null comment '分类ID',
    seller_id      bigint                             not null comment '卖家ID',
    cover_image    varchar(255)                       null comment '封面图',
    item_condition tinyint  default 1                 not null comment '成色 1-全新 2-几乎全新 3-轻微痕迹 4-明显痕迹',
    trade_location varchar(64)                        null comment '交易地点',
    status         tinyint  default 0                 not null comment '0-待审核 1-在售 2-已售出 3-已下架 4-审核驳回',
    view_count     int      default 0                 not null comment '浏览量',
    deleted        tinyint  default 0                 not null comment '逻辑删除 0-正常 1-删除',
    create_time    datetime default CURRENT_TIMESTAMP not null comment '发布时间',
    update_time    datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间'
)
    comment '商品表' charset = utf8mb4;

create index idx_category
    on product (category_id);

create index idx_seller
    on product (seller_id);

create index idx_status
    on product (status);

create table if not exists product_image
(
    id          bigint auto_increment comment '主键'
        primary key,
    product_id  bigint                             not null comment '商品ID',
    url         varchar(255)                       not null comment '图片地址',
    sort        int      default 0                 not null comment '排序，0 为封面',
    create_time datetime default CURRENT_TIMESTAMP not null comment '创建时间'
)
    comment '商品图片表' charset = utf8mb4;

create index idx_product
    on product_image (product_id);

create table if not exists review
(
    id           bigint auto_increment comment '主键'
        primary key,
    order_id     bigint                             not null comment '订单ID',
    product_id   bigint                             not null comment '商品ID',
    from_user_id bigint                             not null comment '评价人ID',
    to_user_id   bigint                             not null comment '被评价人ID',
    rating       tinyint                            not null comment '评分 1~5',
    content      varchar(500)                       null comment '评价内容',
    create_time  datetime default CURRENT_TIMESTAMP not null comment '评价时间',
    constraint uk_order
        unique (order_id) comment '一个订单只能评价一次'
)
    comment '评价表' charset = utf8mb4;

create index idx_to_user
    on review (to_user_id);

create table if not exists user
(
    id           bigint auto_increment comment '主键'
        primary key,
    username     varchar(32)                           not null comment '登录账号',
    password     varchar(100)                          not null comment '密码（BCrypt 密文）',
    nickname     varchar(32)                           null comment '昵称',
    avatar       varchar(255)                          null comment '头像',
    phone        varchar(20)                           null comment '手机号',
    email        varchar(64)                           null comment '邮箱',
    role         varchar(16) default 'USER'            not null comment '角色：USER 普通用户 / ADMIN 管理员',
    status       tinyint     default 1                 not null comment '1-正常 0-禁用',
    credit_score int         default 100               not null comment '信用分',
    deleted      tinyint     default 0                 not null comment '逻辑删除 0-正常 1-删除',
    create_time  datetime    default CURRENT_TIMESTAMP not null comment '创建时间',
    update_time  datetime    default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    constraint uk_username
        unique (username)
)
    comment '用户表' charset = utf8mb4;

-- ===== 演示数据 =====

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

LOCK TABLES `category` WRITE;
/*!40000 ALTER TABLE `category` DISABLE KEYS */;
INSERT INTO `category` VALUES (1,'数码产品',1,'2026-12-14 15:45:22'),(2,'图书教材',2,'2026-12-14 15:45:22'),(3,'生活用品',3,'2026-12-14 15:45:22'),(4,'运动户外',4,'2026-12-14 15:45:22'),(5,'服饰鞋包',5,'2026-12-14 15:45:22'),(6,'美妆个护',6,'2026-12-14 15:45:22'),(7,'宿舍神器',7,'2026-12-14 15:45:22'),(8,'其他',99,'2026-12-14 15:45:22');
/*!40000 ALTER TABLE `category` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `favorite` WRITE;
/*!40000 ALTER TABLE `favorite` DISABLE KEYS */;
INSERT INTO `favorite` VALUES (2,4,15,'2026-12-19 16:54:35'),(3,4,18,'2026-12-19 16:55:15'),(8,2,12,'2026-12-22 15:07:17');
/*!40000 ALTER TABLE `favorite` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `message` WRITE;
/*!40000 ALTER TABLE `message` DISABLE KEYS */;
INSERT INTO `message` VALUES (1,3,2,1,'商品还在吗',1,'2026-12-17 16:31:01'),(2,2,3,NULL,'gun',0,'2026-12-19 17:05:56'),(3,5,3,15,'你好',0,'2026-12-19 21:12:35'),(4,5,3,15,'你好',0,'2026-12-22 14:40:36'),(5,2,4,10,'nishishi',0,'2026-12-22 15:16:15');
/*!40000 ALTER TABLE `message` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (1,'FM2134177269416722432',1,3,2,'二手 iPad Air 5 64G','/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',2599.00,2,'周末图书馆面交','2026-12-19 14:41:26','2026-12-19 15:13:09'),(2,'FM2134210808715743232',15,4,3,'机械键盘 87键 青轴','/upload/d01231c4fd3e4d61838288da746e161b.jpg',110.00,3,NULL,'2026-12-19 16:54:43','2026-12-19 17:01:38'),(3,'FM2134276261496602624',13,5,4,'羽毛球拍一对','/upload/d01231c4fd3e4d61838288da746e161b.jpg',45.00,1,NULL,'2026-12-19 21:14:48','2026-12-22 14:52:27'),(4,'FM2134276889262276608',22,5,2,'富士拍立得 mini11（多图展示）','/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',320.00,2,NULL,'2026-12-19 21:17:18','2026-12-19 21:19:26'),(5,'FM2135264289329352704',15,5,3,'机械键盘 87键 青轴','/upload/d01231c4fd3e4d61838288da746e161b.jpg',110.00,0,NULL,'2026-12-22 14:40:52','2026-12-22 14:40:52'),(6,'FM2135266831517949952',18,5,3,'日语初级教材+练习册','/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',28.00,0,NULL,'2026-12-22 14:50:58','2026-12-22 14:50:58'),(7,'FM2135267047876927488',19,2,4,'篮球 7号 斯伯丁','/upload/d01231c4fd3e4d61838288da746e161b.jpg',60.00,2,NULL,'2026-12-22 14:51:50','2026-12-22 14:52:52'),(8,'FM2135272516804788224',16,2,4,'行李箱 24寸 万向轮','/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',120.00,2,NULL,'2026-12-22 15:13:34','2026-12-22 15:14:19');
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `product` WRITE;
/*!40000 ALTER TABLE `product` DISABLE KEYS */;
INSERT INTO `product` VALUES (1,'二手 iPad Air 5 64G','99 新，只用了半年，无磕碰，带保护壳',2599.00,4399.00,1,2,'/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',2,'图书馆门口',2,1,0,'2026-12-17 15:18:37','2026-12-19 14:41:26'),(6,'大学英语四级真题（近5年）','只做过两套，答案齐全，无缺页',15.00,45.00,2,3,'/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',3,'图书馆一楼',1,36,0,'2026-12-13 16:48:28','2026-12-19 16:48:28'),(7,'高等数学同济第七版 上下册','有少量笔记，不影响阅读',20.00,79.80,2,4,'/upload/d01231c4fd3e4d61838288da746e161b.jpg',3,'三食堂门口',1,58,0,'2026-12-14 16:48:28','2026-12-19 16:48:28'),(8,'Redmi Buds 4 蓝牙耳机','用了两个月，续航正常，盒子齐全',89.00,199.00,1,2,'/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',2,'宿舍楼下',1,121,0,'2026-12-15 16:48:28','2026-12-19 21:04:47'),(9,'罗技 M590 无线鼠标','静音多设备切换，功能完好',65.00,199.00,1,3,'/upload/d01231c4fd3e4d61838288da746e161b.jpg',3,'图书馆二楼',1,44,0,'2026-12-15 16:48:28','2026-12-19 16:48:28'),(10,'宿舍护眼小台灯（可调光）','三档调光，充电款，用了一学期',25.00,59.00,7,4,'/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',2,'学生公寓5栋',1,32,0,'2026-12-16 16:48:28','2026-12-22 15:16:48'),(11,'考研政治全套资料','含真题、背诵手册，已上岸出',35.00,120.00,2,2,'/upload/d01231c4fd3e4d61838288da746e161b.jpg',3,'图书馆三楼',3,80,0,'2026-12-17 16:48:28','2026-12-22 15:24:30'),(12,'耐克运动鞋 42码','穿了三四次，鞋底干净',150.00,499.00,5,3,'/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',3,'体育馆门口',1,68,0,'2026-12-17 16:48:28','2026-12-22 15:38:55'),(13,'羽毛球拍一对','入门款，送两个球',45.00,120.00,4,4,'/upload/d01231c4fd3e4d61838288da746e161b.jpg',3,'体育馆门口',2,57,0,'2026-12-18 16:48:28','2026-12-19 21:15:14'),(14,'全新保温杯 500ml','抽奖抽到的，全新未拆封',30.00,69.00,3,2,'/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',1,'教学楼A区',3,25,0,'2026-12-18 16:48:28','2026-12-22 15:24:22'),(15,'机械键盘 87键 青轴','手感不错，键帽无打油',110.00,299.00,1,3,'/upload/d01231c4fd3e4d61838288da746e161b.jpg',3,'宿舍楼下',2,113,0,'2026-12-19 16:48:28','2026-12-22 14:40:52'),(16,'行李箱 24寸 万向轮','轮子顺滑，拉杆正常',120.00,299.00,3,4,'/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',3,'快递站',2,37,0,'2026-12-16 16:48:28','2026-12-22 15:28:09'),(17,'蓝牙音箱 小钢炮','音质好，续航约6小时',55.00,129.00,1,2,'/upload/d01231c4fd3e4d61838288da746e161b.jpg',2,'图书馆一楼',1,66,0,'2026-12-14 16:48:28','2026-12-22 15:39:52'),(18,'日语初级教材+练习册','标日初级上下册，九成新',28.00,88.00,2,3,'/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',2,'教学楼B区',2,22,0,'2026-12-19 16:48:28','2026-12-22 14:50:58'),(19,'篮球 7号 斯伯丁','打了几次，弹性好',60.00,150.00,4,4,'/upload/d01231c4fd3e4d61838288da746e161b.jpg',3,'操场旁边',2,44,0,'2026-12-18 16:48:28','2026-12-22 15:06:35'),(20,'优衣库卫衣 L码','只穿过一次，无起球',45.00,199.00,5,2,'/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',2,'宿舍楼下',1,25,0,'2026-12-13 16:48:28','2026-12-19 16:48:28'),(21,'1','1',1.00,1.00,1,4,'/upload/93e618bc7a7a47229648b5ae4496e177.jpg',1,'1',4,0,0,'2026-12-19 16:59:24','2026-12-19 17:08:12'),(22,'富士拍立得 mini11（多图展示）','99新富士拍立得 mini11，买了没怎么用，含原装相机包、挂绳和两盒相纸。多角度实拍图见详情，支持沙河校区当面交易验货。',320.00,599.00,1,2,'/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',2,'沙河校区主楼门口',2,11,0,'2026-12-19 21:14:30','2026-12-22 15:22:52'),(23,'1','1',1.00,1.00,1,2,'/upload/eba0b0e4e4814cae9c1f5f0638e5cd91.jpg',1,'1',3,2,0,'2026-12-22 15:18:11','2026-12-22 15:39:55');
/*!40000 ALTER TABLE `product` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `product_image` WRITE;
/*!40000 ALTER TABLE `product_image` DISABLE KEYS */;
INSERT INTO `product_image` VALUES (1,1,'/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',0,'2026-12-17 15:18:37'),(6,6,'/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',0,'2026-12-19 16:48:28'),(7,7,'/upload/d01231c4fd3e4d61838288da746e161b.jpg',0,'2026-12-19 16:48:28'),(8,8,'/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',0,'2026-12-19 16:48:28'),(9,9,'/upload/d01231c4fd3e4d61838288da746e161b.jpg',0,'2026-12-19 16:48:28'),(10,10,'/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',0,'2026-12-19 16:48:28'),(11,11,'/upload/d01231c4fd3e4d61838288da746e161b.jpg',0,'2026-12-19 16:48:28'),(12,12,'/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',0,'2026-12-19 16:48:28'),(13,13,'/upload/d01231c4fd3e4d61838288da746e161b.jpg',0,'2026-12-19 16:48:28'),(14,14,'/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',0,'2026-12-19 16:48:28'),(15,15,'/upload/d01231c4fd3e4d61838288da746e161b.jpg',0,'2026-12-19 16:48:28'),(16,16,'/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',0,'2026-12-19 16:48:28'),(17,17,'/upload/d01231c4fd3e4d61838288da746e161b.jpg',0,'2026-12-19 16:48:28'),(18,18,'/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',0,'2026-12-19 16:48:28'),(19,19,'/upload/d01231c4fd3e4d61838288da746e161b.jpg',0,'2026-12-19 16:48:28'),(20,20,'/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',0,'2026-12-19 16:48:28'),(21,21,'/upload/93e618bc7a7a47229648b5ae4496e177.jpg',0,'2026-12-19 16:59:24'),(22,22,'/upload/48aa4d94146c4b13bdb3284ebc9c6e26.jpg',0,'2026-12-19 21:14:30'),(23,22,'/upload/d01231c4fd3e4d61838288da746e161b.jpg',1,'2026-12-19 21:14:30'),(24,22,'/upload/a3e9a8ff165244c4a6a8d7509d4d3fcd.jpg',2,'2026-12-19 21:14:30'),(25,22,'/upload/93e618bc7a7a47229648b5ae4496e177.jpg',3,'2026-12-19 21:14:30'),(26,23,'/upload/eba0b0e4e4814cae9c1f5f0638e5cd91.jpg',0,'2026-12-22 15:18:11'),(27,23,'/upload/9a60a1d0f1f04732826332e530371153.jpg',1,'2026-12-22 15:18:11');
/*!40000 ALTER TABLE `product_image` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `review` WRITE;
/*!40000 ALTER TABLE `review` DISABLE KEYS */;
INSERT INTO `review` VALUES (1,1,1,3,2,5,'评价功能测试完成，继续加油哦','2026-12-19 15:13:48'),(2,4,22,5,2,5,'','2026-12-19 21:20:00'),(3,7,19,2,4,5,'good','2026-12-22 14:53:08'),(4,8,16,2,4,1,'bad','2026-12-22 15:14:32');
/*!40000 ALTER TABLE `review` ENABLE KEYS */;
UNLOCK TABLES;

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (2,'alice','$2a$10$jnxa4m/71Zn6N2mRNyH5.O8/iPO/mIutg4kc5DP22wtRbwd0omE4S','爱丽丝','/upload/cc00df09f234438f8dbf6cb3646672b8.jpg',NULL,NULL,'ADMIN',1,100,0,'2026-12-15 15:37:11','2026-12-22 15:01:32'),(3,'bob','$2a$10$ZvEnAbhbcrW9Rpm4lf2Cqut0HXFOW4tnv/40dbZ33Uq6o33luiopW','鲍勃',NULL,NULL,NULL,'USER',1,100,0,'2026-12-17 16:28:00','2026-12-22 14:54:52'),(4,'jianguolong','$2a$10$TkObnUNkfAFeqyt.PFv0.eeU68XrSiOX5Th42nwHVd2XxLJ5qi2Rm','简国龙','/upload/94fe2ce26e7f45809ccaf2841e673312.jpg',NULL,NULL,'USER',1,100,0,'2026-12-19 16:41:36','2026-12-22 15:14:32'),(5,'longguojian','$2a$10$IWMB4JB94oDN.HHUMFPw0e/ctECRLqYu63QcUNZaGl9p.0Cgdfud6','龙国建',NULL,NULL,NULL,'USER',1,100,0,'2026-12-19 21:00:31','2026-12-19 21:00:31');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
