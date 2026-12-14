-- =============================================================
-- 中餐餐饮系统 数据库初始化脚本
-- 数据库: MySQL 8.0+
-- 字符集: utf8mb4
-- 说明: 执行前请先创建数据库 restaurant_db
-- =============================================================

CREATE DATABASE IF NOT EXISTS restaurant_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE restaurant_db;

-- -------------------------------------------------------------
-- 1. 用户表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `openid`        VARCHAR(64)  NOT NULL COMMENT '微信openid',
  `union_id`      VARCHAR(64)  DEFAULT NULL COMMENT '微信unionid',
  `nickname`      VARCHAR(64)  DEFAULT '' COMMENT '昵称',
  `avatar`        VARCHAR(512) DEFAULT '' COMMENT '头像URL',
  `phone`         VARCHAR(20)  DEFAULT '' COMMENT '手机号',
  `gender`        TINYINT      DEFAULT 0 COMMENT '性别 0未知 1男 2女',
  `token`         VARCHAR(128) DEFAULT NULL COMMENT '登录token(冗余,主要存Redis)',
  `last_login_at` DATETIME     DEFAULT NULL COMMENT '最后登录时间',
  `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted`    TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_openid` (`openid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- -------------------------------------------------------------
-- 2. 轮播图表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `biz_banner`;
CREATE TABLE `biz_banner` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title`       VARCHAR(64)  DEFAULT '' COMMENT '标题',
  `image`       VARCHAR(512) NOT NULL COMMENT '图片URL',
  `link`        VARCHAR(256) DEFAULT '' COMMENT '跳转链接/页面路径',
  `sort`        INT          DEFAULT 0 COMMENT '排序值 越大越前',
  `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 0下架 1上架',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted`  TINYINT      NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='首页轮播图';

-- -------------------------------------------------------------
-- 3. 菜品分类表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `biz_category`;
CREATE TABLE `biz_category` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`        VARCHAR(32)  NOT NULL COMMENT '分类名称',
  `icon`        VARCHAR(512) DEFAULT '' COMMENT '分类图标',
  `sort`        INT          DEFAULT 0 COMMENT '排序值 越大越前',
  `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 0禁用 1启用',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted`  TINYINT      NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_status_sort` (`status`, `sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品分类表';

-- -------------------------------------------------------------
-- 4. 菜品表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `biz_dish`;
CREATE TABLE `biz_dish` (
  `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `category_id` BIGINT        NOT NULL COMMENT '分类ID',
  `name`        VARCHAR(64)   NOT NULL COMMENT '菜品名称',
  `description` VARCHAR(256)  DEFAULT '' COMMENT '菜品描述',
  `image`       VARCHAR(512)  DEFAULT '' COMMENT '菜品图片',
  `price`       DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '基础价格(元)',
  `status`      TINYINT       NOT NULL DEFAULT 1 COMMENT '状态 0下架 1上架',
  `sort`        INT           DEFAULT 0 COMMENT '排序值 越大越前',
  `sales`       INT           DEFAULT 0 COMMENT '销量',
  `is_recommend` TINYINT      DEFAULT 0 COMMENT '是否推荐 0否 1是',
  `create_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted`  TINYINT       NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category_id`),
  KEY `idx_status_sort` (`status`, `sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品表';

-- -------------------------------------------------------------
-- 5. 菜品规格表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `biz_dish_spec`;
CREATE TABLE `biz_dish_spec` (
  `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `dish_id`     BIGINT        NOT NULL COMMENT '菜品ID',
  `name`        VARCHAR(32)   NOT NULL COMMENT '规格名称 如:小份/大份/微辣',
  `price`       DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '规格价格',
  `sort`        INT           DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted`  TINYINT       NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_dish` (`dish_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品规格表';

-- -------------------------------------------------------------
-- 6. 购物车表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `biz_cart_item`;
CREATE TABLE `biz_cart_item` (
  `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id`     BIGINT        NOT NULL COMMENT '用户ID',
  `dish_id`     BIGINT        NOT NULL COMMENT '菜品ID',
  `spec_id`     BIGINT        DEFAULT NULL COMMENT '规格ID 可为空',
  `quantity`    INT           NOT NULL DEFAULT 1 COMMENT '数量',
  `create_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_dish_spec` (`user_id`, `dish_id`, `spec_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- -------------------------------------------------------------
-- 7. 预约表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `biz_reservation`;
CREATE TABLE `biz_reservation` (
  `id`              BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `reservation_no`  VARCHAR(32) NOT NULL COMMENT '预约单号',
  `user_id`         BIGINT      NOT NULL COMMENT '用户ID',
  `name`            VARCHAR(32) NOT NULL COMMENT '联系人姓名',
  `phone`           VARCHAR(20) NOT NULL COMMENT '联系电话',
  `people_count`    INT         NOT NULL DEFAULT 2 COMMENT '用餐人数',
  `reservation_date` DATE       NOT NULL COMMENT '预约日期',
  `reservation_time` VARCHAR(16) NOT NULL COMMENT '预约时间段 如:18:00-19:00',
  `remark`          VARCHAR(256) DEFAULT '' COMMENT '备注',
  `status`          TINYINT     NOT NULL DEFAULT 0 COMMENT '状态 0待确认 1已确认 2已取消 3已完成 4已拒绝',
  `cancel_reason`   VARCHAR(128) DEFAULT '' COMMENT '取消原因',
  `create_time`     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted`      TINYINT     NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_reservation_no` (`reservation_no`),
  KEY `idx_user` (`user_id`),
  KEY `idx_date` (`reservation_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- -------------------------------------------------------------
-- 8. 订单表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `biz_order`;
CREATE TABLE `biz_order` (
  `id`             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_no`       VARCHAR(32)   NOT NULL COMMENT '订单编号',
  `user_id`        BIGINT        NOT NULL COMMENT '用户ID',
  `order_type`     TINYINT       NOT NULL DEFAULT 1 COMMENT '订单类型 1堂食点单 2预点单',
  `reservation_id` BIGINT        DEFAULT NULL COMMENT '关联预约ID(预点单)',
  `total_amount`   DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '订单总金额',
  `discount_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '优惠金额',
  `pay_amount`     DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '实付金额',
  `pay_status`     TINYINT       NOT NULL DEFAULT 0 COMMENT '支付状态 0未支付 1已支付 2已退款',
  `order_status`   TINYINT       NOT NULL DEFAULT 0 COMMENT '订单状态 0待确认 1已确认 2制作中 3已完成 4已取消',
  `table_no`       VARCHAR(16)   DEFAULT '' COMMENT '桌号',
  `people_count`   INT           DEFAULT 1 COMMENT '用餐人数',
  `remark`         VARCHAR(256)  DEFAULT '' COMMENT '订单备注',
  `pay_time`       DATETIME      DEFAULT NULL COMMENT '支付时间',
  `finish_time`    DATETIME      DEFAULT NULL COMMENT '完成时间',
  `create_time`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_deleted`     TINYINT       NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user` (`user_id`),
  KEY `idx_status` (`order_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- -------------------------------------------------------------
-- 9. 订单明细表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `biz_order_item`;
CREATE TABLE `biz_order_item` (
  `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_id`    BIGINT        NOT NULL COMMENT '订单ID',
  `dish_id`     BIGINT        NOT NULL COMMENT '菜品ID',
  `spec_id`     BIGINT        DEFAULT NULL COMMENT '规格ID',
  `dish_name`   VARCHAR(64)   NOT NULL COMMENT '菜品名称(冗余)',
  `spec_name`   VARCHAR(32)   DEFAULT '' COMMENT '规格名称(冗余)',
  `image`       VARCHAR(512)  DEFAULT '' COMMENT '菜品图片(冗余)',
  `price`       DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '单价',
  `quantity`    INT           NOT NULL DEFAULT 1 COMMENT '数量',
  `subtotal`    DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '小计',
  `create_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- -------------------------------------------------------------
-- 10. 门店配置表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `config_key`   VARCHAR(64)  NOT NULL COMMENT '配置键',
  `config_value` VARCHAR(512) NOT NULL COMMENT '配置值',
  `remark`       VARCHAR(128) DEFAULT '' COMMENT '备注',
  `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- =============================================================
-- 种子数据
-- =============================================================

-- 门店配置
INSERT INTO `sys_config` (`config_key`, `config_value`, `remark`) VALUES
('store_name',   '悦味轩·家常中餐',        '门店名称'),
('store_phone',  '400-888-6688',           '门店电话'),
('store_address', '上海市静安区南京西路1288号3F', '门店地址'),
('business_hours', '10:30-21:30',          '营业时间'),
('notice',       '堂食满100减10，会员享95折',   '门店公告'),
('min_booking_days', '0',                 '最少提前预约天数 0=当天可约'),
('max_booking_days', '30',                '最多可提前预约天数'),
('time_slots',   '11:00-11:30,11:30-12:00,12:00-12:30,12:30-13:00,17:30-18:00,18:00-18:30,18:30-19:00,19:00-19:30,19:30-20:00', '可预约时间段');

-- 轮播图
INSERT INTO `biz_banner` (`title`, `image`, `link`, `sort`, `status`) VALUES
('招牌菜推荐', 'https://images.unsplash.com/photo-1563245372-f21724e3856d?w=750&h=360&fit=crop', '/pages/menu/menu', 100, 1),
('限时优惠',   'https://images.unsplash.com/photo-1525755662778-989d0524087e?w=750&h=360&fit=crop', '/pages/reservation/reservation', 90, 1),
('新品上市',   'https://images.unsplash.com/photo-1541696432-82c6da8ce7bf?w=750&h=360&fit=crop', '/pages/menu/menu', 80, 1);

-- 分类
INSERT INTO `biz_category` (`name`, `icon`, `sort`, `status`) VALUES
('招牌热菜', '', 100, 1),
('经典凉菜', '', 90, 1),
('汤品羹类', '', 80, 1),
('主食面点', '', 70, 1),
('饮品甜点', '', 60, 1),
('时令海鲜', '', 50, 1);

-- 招牌热菜 (category_id=1)
INSERT INTO `biz_dish` (`category_id`, `name`, `description`, `image`, `price`, `sort`, `sales`, `is_recommend`) VALUES
(1, '宫保鸡丁',   '鸡丁滑嫩，花生酥香，酸甜微辣经典川味',   'https://images.unsplash.com/photo-1525755662778-989d0524087e?w=400&h=400&fit=crop', 38.00, 100, 328, 1),
(1, '麻婆豆腐',   '麻辣鲜香，嫩滑入味，下饭神器',         'https://images.unsplash.com/photo-1563245372-f21724e3856d?w=400&h=400&fit=crop', 28.00, 99, 456, 1),
(1, '鱼香肉丝',   '酸甜咸鲜，肉丝滑嫩，配菜脆爽',         'https://images.unsplash.com/photo-1541696432-82c6da8ce7bf?w=400&h=400&fit=crop', 32.00, 98, 267, 0),
(1, '回锅肉',     '肥而不腻，蒜苗飘香，川菜经典',         'https://images.unsplash.com/photo-1563379926898-05f4575a45d8?w=400&h=400&fit=crop', 36.00, 97, 289, 1),
(1, '红烧狮子头', '肉质鲜嫩，汤汁浓郁，江南名菜',         'https://images.unsplash.com/photo-1562967914-608f82629710?w=400&h=400&fit=crop', 42.00, 96, 156, 0),
(1, '糖醋里脊',   '外酥里嫩，酸甜可口，老少皆宜',         'https://images.unsplash.com/photo-1529042410759-befb1204b468?w=400&h=400&fit=crop', 34.00, 95, 312, 0);

-- 经典凉菜 (category_id=2)
INSERT INTO `biz_dish` (`category_id`, `name`, `description`, `image`, `price`, `sort`, `sales`, `is_recommend`) VALUES
(2, '口水鸡',     '麻辣鲜香，肉质滑嫩，佐餐必备',         'https://images.unsplash.com/photo-1562967914-608f82629710?w=400&h=400&fit=crop', 32.00, 100, 198, 1),
(2, '凉拌黄瓜',   '清脆爽口，蒜香浓郁',                   'https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=400&h=400&fit=crop', 12.00, 99, 421, 0),
(2, '皮蛋豆腐',   '滑嫩豆腐配香醇皮蛋，清爽开胃',         'https://images.unsplash.com/photo-1467003909585-2f8a72700288?w=400&h=400&fit=crop', 16.00, 98, 234, 0),
(2, '夫妻肺片',   '红油飘香，麻辣醇厚，地道成都味',       'https://images.unsplash.com/photo-1534422298391-e4f8c172dddb?w=400&h=400&fit=crop', 38.00, 97, 167, 1);

-- 汤品羹类 (category_id=3)
INSERT INTO `biz_dish` (`category_id`, `name`, `description`, `image`, `price`, `sort`, `sales`, `is_recommend`) VALUES
(3, '酸辣汤',     '酸辣开胃，配料丰富，暖身暖胃',         'https://images.unsplash.com/photo-1547592166-23ac45744acd?w=400&h=400&fit=crop', 18.00, 100, 345, 1),
(3, '老火靓汤',   '慢火炖煮4小时，原汁原味',              'https://images.unsplash.com/photo-1476718406336-bb5a9690ee2a?w=400&h=400&fit=crop', 28.00, 99, 189, 0),
(3, '西湖牛肉羹', '滑嫩鲜美，江南经典汤羹',               'https://images.unsplash.com/photo-1476718406336-bb5a9690ee2a?w=400&h=400&fit=crop', 26.00, 98, 156, 0),
(3, '紫菜蛋花汤', '清淡鲜美，家常温馨',                   'https://images.unsplash.com/photo-1547592166-23ac45744acd?w=400&h=400&fit=crop', 12.00, 97, 278, 0);

-- 主食面点 (category_id=4)
INSERT INTO `biz_dish` (`category_id`, `name`, `description`, `image`, `price`, `sort`, `sales`, `is_recommend`) VALUES
(4, '扬州炒饭',   '粒粒分明，配料丰富，咸鲜适口',         'https://images.unsplash.com/photo-1512058564366-18510be2db19?w=400&h=400&fit=crop', 22.00, 100, 412, 1),
(4, '手工水饺',   '皮薄馅大，猪肉白菜馅，现包现煮',       'https://images.unsplash.com/photo-1496116218417-1a781b1c416c?w=400&h=400&fit=crop', 24.00, 99, 367, 0),
(4, '担担面',     '麻辣鲜香，芽菜肉末，川味十足',         'https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=400&h=400&fit=crop', 18.00, 98, 289, 1),
(4, '葱油拌面',   '葱香浓郁，面条劲道',                   'https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=400&h=400&fit=crop', 14.00, 97, 234, 0),
(4, '小米粥',     '软糯香浓，养胃佳品',                   'https://images.unsplash.com/photo-1536304993881-ff6e9eefa2a6?w=400&h=400&fit=crop', 8.00, 96, 198, 0);

-- 饮品甜点 (category_id=5)
INSERT INTO `biz_dish` (`category_id`, `name`, `description`, `image`, `price`, `sort`, `sales`, `is_recommend`) VALUES
(5, '酸梅汤',     '冰镇酸梅汤，生津解渴',                 'https://images.unsplash.com/photo-1536304993881-ff6e9eefa2a6?w=400&h=400&fit=crop', 12.00, 100, 356, 1),
(5, '杨枝甘露',   '芒果西柚，椰汁西米，甜蜜清凉',         'https://images.unsplash.com/photo-1536304993881-ff6e9eefa2a6?w=400&h=400&fit=crop', 22.00, 99, 189, 0),
(5, '红糖糍粑',   '软糯香甜，红糖黄豆粉',                 'https://images.unsplash.com/photo-1536304993881-ff6e9eefa2a6?w=400&h=400&fit=crop', 16.00, 98, 234, 0),
(5, '桂花酒酿圆子', '桂花飘香，圆子软糯，温润甜品',       'https://images.unsplash.com/photo-1536304993881-ff6e9eefa2a6?w=400&h=400&fit=crop', 18.00, 97, 167, 0);

-- 时令海鲜 (category_id=6)
INSERT INTO `biz_dish` (`category_id`, `name`, `description`, `image`, `price`, `sort`, `sales`, `is_recommend`) VALUES
(6, '清蒸鲈鱼',   '鲜活鲈鱼，清蒸锁鲜，豆豉蒸汁',         'https://images.unsplash.com/photo-1534766555764-ce878a5e3a2b?w=400&h=400&fit=crop', 88.00, 100, 123, 1),
(6, '蒜蓉粉丝蒸虾', '大虾鲜甜，蒜香浓郁，粉丝入味',       'https://images.unsplash.com/photo-1534766555764-ce878a5e3a2b?w=400&h=400&fit=crop', 68.00, 99, 156, 0),
(6, '香辣蟹',     '肉蟹饱满，香辣入味，吮指回味',         'https://images.unsplash.com/photo-1534766555764-ce878a5e3a2b?w=400&h=400&fit=crop', 128.00, 98, 89, 0);

-- 规格数据
INSERT INTO `biz_dish_spec` (`dish_id`, `name`, `price`, `sort`) VALUES
(1, '小份', 38.00, 2), (1, '大份', 58.00, 1),
(2, '微辣', 28.00, 2), (2, '中辣', 28.00, 1),
(3, '小份', 32.00, 2), (3, '大份', 48.00, 1),
(4, '小份', 36.00, 2), (4, '大份', 52.00, 1),
(7, '小份', 32.00, 2), (7, '大份', 48.00, 1),
(11, '酸辣', 18.00, 2), (11, '微酸', 18.00, 1),
(15, '小份', 22.00, 2), (15, '大份', 32.00, 1),
(16, '12只', 24.00, 2), (16, '18只', 34.00, 1),
(17, '小份', 18.00, 2), (17, '大份', 26.00, 1);

-- 演示用户
INSERT INTO `sys_user` (`openid`, `nickname`, `avatar`, `phone`, `gender`) VALUES
('demo_openid_001', '美食家小王', 'https://thirdwx.qlogo.cn/mmopen/vi_32/Q0j4TwGTfTQJxKbUOwKicQxYd9Qic0sibu5TsLZibv3ZQ8QQEKaWy1nibUXQnEQ1vZibmiaZj2A0M8XkiaQibicQibicQia/132', '13800138001', 1);
