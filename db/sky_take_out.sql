-- 苍穹外卖数据库初始化脚本
-- 适用于 MySQL 8.0，字符集 utf8mb4

CREATE DATABASE IF NOT EXISTS sky_take_out DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sky_take_out;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS employee;
CREATE TABLE employee (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(32)  NOT NULL COMMENT '姓名',
    username    VARCHAR(32)  NOT NULL COMMENT '用户名',
    password    VARCHAR(100) NOT NULL COMMENT '密码（BCrypt）',
    phone       VARCHAR(11)  NOT NULL COMMENT '手机号',
    sex         VARCHAR(2)   NOT NULL COMMENT '性别',
    id_number   VARCHAR(18)  NOT NULL COMMENT '身份证号',
    status      INT          NOT NULL DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
    create_time DATETIME     NULL COMMENT '创建时间',
    update_time DATETIME     NULL COMMENT '更新时间',
    create_user BIGINT       NULL COMMENT '创建人',
    update_user BIGINT       NULL COMMENT '修改人',
    PRIMARY KEY (id),
    UNIQUE KEY idx_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '员工信息';

DROP TABLE IF EXISTS category;
CREATE TABLE category (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    type        INT         NULL COMMENT '类型 1 菜品分类 2 套餐分类',
    name        VARCHAR(32) NOT NULL COMMENT '分类名称',
    sort        INT         NOT NULL DEFAULT 0 COMMENT '顺序',
    status      INT         NOT NULL DEFAULT 0 COMMENT '分类状态 0:禁用 1:启用',
    create_time DATETIME    NULL COMMENT '创建时间',
    update_time DATETIME    NULL COMMENT '更新时间',
    create_user BIGINT      NULL COMMENT '创建人',
    update_user BIGINT      NULL COMMENT '修改人',
    PRIMARY KEY (id),
    UNIQUE KEY idx_category_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '菜品及套餐分类';

DROP TABLE IF EXISTS dish;
CREATE TABLE dish (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(32)   NOT NULL COMMENT '菜品名称',
    category_id BIGINT        NOT NULL COMMENT '菜品分类id',
    price       DECIMAL(10,2) NULL COMMENT '菜品价格',
    image       VARCHAR(255)  NULL COMMENT '图片',
    description VARCHAR(255)  NULL COMMENT '描述信息',
    status      INT           NOT NULL DEFAULT 1 COMMENT '0 停售 1 起售',
    create_time DATETIME      NULL COMMENT '创建时间',
    update_time DATETIME      NULL COMMENT '更新时间',
    create_user BIGINT        NULL COMMENT '创建人',
    update_user BIGINT        NULL COMMENT '修改人',
    PRIMARY KEY (id),
    UNIQUE KEY idx_dish_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '菜品';

DROP TABLE IF EXISTS dish_flavor;
CREATE TABLE dish_flavor (
    id      BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    dish_id BIGINT       NOT NULL COMMENT '菜品',
    name    VARCHAR(32)  NULL COMMENT '口味名称',
    value   VARCHAR(255) NULL COMMENT '口味数据list',
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '菜品口味关系表';

DROP TABLE IF EXISTS setmeal;
CREATE TABLE setmeal (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    category_id BIGINT        NOT NULL COMMENT '菜品分类id',
    name        VARCHAR(32)   NOT NULL COMMENT '套餐名称',
    price       DECIMAL(10,2) NULL COMMENT '套餐价格',
    status      INT           NOT NULL DEFAULT 1 COMMENT '状态 0:停用 1:启用',
    description VARCHAR(255)  NULL COMMENT '描述信息',
    image       VARCHAR(255)  NULL COMMENT '图片',
    create_time DATETIME      NULL COMMENT '创建时间',
    update_time DATETIME      NULL COMMENT '更新时间',
    create_user BIGINT        NULL COMMENT '创建人',
    update_user BIGINT        NULL COMMENT '修改人',
    PRIMARY KEY (id),
    UNIQUE KEY idx_setmeal_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '套餐';

DROP TABLE IF EXISTS setmeal_dish;
CREATE TABLE setmeal_dish (
    id         BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    setmeal_id BIGINT        NOT NULL COMMENT '套餐id',
    dish_id    BIGINT        NOT NULL COMMENT '菜品id',
    name       VARCHAR(32)   NULL COMMENT '菜品名称（冗余字段）',
    price      DECIMAL(10,2) NULL COMMENT '菜品原价',
    copies     INT           NULL COMMENT '份数',
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '套餐菜品关系';

DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    openid      VARCHAR(45)  NULL COMMENT '微信用户唯一标识',
    name        VARCHAR(32)  NULL COMMENT '姓名',
    phone       VARCHAR(11)  NULL COMMENT '手机号',
    sex         VARCHAR(2)   NULL COMMENT '性别',
    id_number   VARCHAR(18)  NULL COMMENT '身份证号',
    avatar      VARCHAR(500) NULL COMMENT '头像',
    create_time DATETIME     NULL COMMENT '注册时间',
    PRIMARY KEY (id),
    UNIQUE KEY idx_user_openid (openid)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户信息';

DROP TABLE IF EXISTS address_book;
CREATE TABLE address_book (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id       BIGINT       NOT NULL COMMENT '用户id',
    consignee     VARCHAR(50)  NULL COMMENT '收货人',
    sex           VARCHAR(2)   NULL COMMENT '性别',
    phone         VARCHAR(11)  NULL COMMENT '手机号',
    province_code VARCHAR(12)  NULL COMMENT '省级区划编号',
    province_name VARCHAR(32)  NULL COMMENT '省级名称',
    city_code     VARCHAR(12)  NULL COMMENT '市级区划编号',
    city_name     VARCHAR(32)  NULL COMMENT '市级名称',
    district_code VARCHAR(12)  NULL COMMENT '区级区划编号',
    district_name VARCHAR(32)  NULL COMMENT '区级名称',
    detail        VARCHAR(200) NULL COMMENT '详细地址',
    label         VARCHAR(100) NULL COMMENT '标签',
    is_default    INT          NOT NULL DEFAULT 0 COMMENT '是否默认 0否 1是',
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '地址簿';

DROP TABLE IF EXISTS shopping_cart;
CREATE TABLE shopping_cart (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(32)   NULL COMMENT '商品名称',
    image       VARCHAR(255)  NULL COMMENT '图片',
    user_id     BIGINT        NOT NULL COMMENT '用户id',
    dish_id     BIGINT        NULL COMMENT '菜品id',
    setmeal_id  BIGINT        NULL COMMENT '套餐id',
    dish_flavor VARCHAR(50)   NULL COMMENT '口味',
    number      INT           NOT NULL DEFAULT 1 COMMENT '数量',
    amount      DECIMAL(10,2) NULL COMMENT '金额',
    create_time DATETIME      NULL COMMENT '创建时间',
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '购物车';

DROP TABLE IF EXISTS orders;
CREATE TABLE orders (
    id                      BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    number                  VARCHAR(50)   NULL COMMENT '订单号',
    status                  INT           NULL COMMENT '订单状态 1待付款 2待接单 3已接单 4派送中 5已完成 6已取消',
    user_id                 BIGINT        NOT NULL COMMENT '下单用户',
    address_book_id         BIGINT        NOT NULL COMMENT '地址id',
    order_time              DATETIME      NOT NULL COMMENT '下单时间',
    checkout_time           DATETIME      NULL COMMENT '结账时间',
    pay_method              INT           NOT NULL COMMENT '支付方式 1微信 2支付宝',
    pay_status              INT           NOT NULL DEFAULT 0 COMMENT '支付状态 0未支付 1已支付 2退款',
    amount                  DECIMAL(10,2) NOT NULL COMMENT '实收金额',
    remark                  VARCHAR(100)  NULL COMMENT '备注',
    phone                   VARCHAR(11)   NULL COMMENT '手机号',
    address                 VARCHAR(255)  NULL COMMENT '地址',
    user_name               VARCHAR(32)   NULL COMMENT '用户名',
    consignee               VARCHAR(32)   NULL COMMENT '收货人',
    cancel_reason           VARCHAR(255)  NULL COMMENT '订单取消原因',
    rejection_reason        VARCHAR(255)  NULL COMMENT '订单拒绝原因',
    cancel_time             DATETIME      NULL COMMENT '订单取消时间',
    estimated_delivery_time DATETIME      NULL COMMENT '预计送达时间',
    delivery_status         INT           NOT NULL DEFAULT 1 COMMENT '配送状态 1立即送出 0选择具体时间',
    delivery_time           DATETIME      NULL COMMENT '送达时间',
    pack_amount             INT           NULL COMMENT '打包费',
    tableware_number        INT           NULL COMMENT '餐具数量',
    tableware_status        INT           NULL COMMENT '餐具数量状态 1按餐量提供 0选择具体数量',
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '订单';

DROP TABLE IF EXISTS order_detail;
CREATE TABLE order_detail (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(32)   NULL COMMENT '商品名称',
    image       VARCHAR(255)  NULL COMMENT '图片',
    order_id    BIGINT        NOT NULL COMMENT '订单id',
    dish_id     BIGINT        NULL COMMENT '菜品id',
    setmeal_id  BIGINT        NULL COMMENT '套餐id',
    dish_flavor VARCHAR(50)   NULL COMMENT '口味',
    number      INT           NOT NULL DEFAULT 1 COMMENT '数量',
    amount      DECIMAL(10,2) NOT NULL COMMENT '金额',
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '订单明细';

SET FOREIGN_KEY_CHECKS = 1;

-- 默认管理员：admin / 123456（BCrypt 密文）
INSERT INTO employee (name, username, password, phone, sex, id_number, status, create_time, update_time)
VALUES ('管理员', 'admin', '$2a$10$FXNlKL0KJXIJNBo/iOQogOQmFy/CoWKNV0I6jFOj9kbtcN6QkkLoi', '13800000000', '1', '110101199001010001', 1, NOW(), NOW());

-- 基础分类
INSERT INTO category (type, name, sort, status, create_time, update_time) VALUES
(1, '热销', 1, 1, NOW(), NOW()),
(1, '川菜', 2, 1, NOW(), NOW()),
(1, '凉菜', 3, 1, NOW(), NOW()),
(1, '主食', 4, 1, NOW(), NOW()),
(2, '单人套餐', 5, 1, NOW(), NOW()),
(2, '多人套餐', 6, 1, NOW(), NOW());
