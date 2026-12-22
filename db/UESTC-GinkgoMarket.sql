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

