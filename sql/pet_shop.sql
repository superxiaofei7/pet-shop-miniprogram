-- =====================================================================
-- 宠物商城数据库（MySQL 8.0）
-- 依据《宠物商城项目全流程建设方案 V2.0》第 4.3 节设计
-- 字符集 utf8mb4 · InnoDB · 金额 DECIMAL(10,2) · 逻辑删除 deleted
--
-- 使用方式：
--   mysql -uroot -p < sql/pet_shop.sql
-- 说明：
--   1. 开发环境默认使用 H2 内存库，启动后端即可自动初始化，无需执行本文件；
--   2. 生产环境执行本文件后，以 prod profile 启动后端；
--   3. DataInitializer 在表为空时会自动补建演示账号，本文件已内置演示账号。
-- =====================================================================

CREATE DATABASE IF NOT EXISTS pet_shop DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE pet_shop;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;



DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nickname VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    avatar VARCHAR(500),
    gender TINYINT DEFAULT 0,
    birthday DATE,
    member_level INT DEFAULT 1,
    growth INT DEFAULT 0,
    points INT DEFAULT 0,
    pet_info VARCHAR(500),
    status TINYINT DEFAULT 1,
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

DROP TABLE IF EXISTS sys_admin;
CREATE TABLE sys_admin (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nickname VARCHAR(50),
    avatar VARCHAR(500),
    role VARCHAR(30) DEFAULT 'ADMIN',
    store_id BIGINT,
    status TINYINT DEFAULT 1,
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';

DROP TABLE IF EXISTS pet_category;
CREATE TABLE pet_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id BIGINT DEFAULT 0,
    name VARCHAR(50) NOT NULL,
    icon VARCHAR(100),
    image VARCHAR(500),
    sort_order INT DEFAULT 0,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品分类表';

DROP TABLE IF EXISTS pet_brand;
CREATE TABLE pet_brand (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    logo VARCHAR(500),
    description VARCHAR(500),
    sort_order INT DEFAULT 0,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='品牌表';

DROP TABLE IF EXISTS pet_product;
CREATE TABLE pet_product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT NOT NULL,
    brand_id BIGINT,
    store_id BIGINT,
    name VARCHAR(200) NOT NULL,
    subtitle VARCHAR(300),
    main_image VARCHAR(500),
    price DECIMAL(10, 2) NOT NULL,
    original_price DECIMAL(10, 2),
    member_price DECIMAL(10, 2),
    sales INT DEFAULT 0,
    stock INT DEFAULT 0,
    status TINYINT DEFAULT 1,
    detail LONGTEXT,
    ai_summary VARCHAR(1000),
    tags VARCHAR(200),
    sort_order INT DEFAULT 0,
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

DROP TABLE IF EXISTS pet_product_sku;
CREATE TABLE pet_product_sku (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    sku_name VARCHAR(100),
    specs VARCHAR(200),
    price DECIMAL(10, 2) NOT NULL,
    stock INT DEFAULT 0,
    image VARCHAR(500),
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品 SKU 表';

DROP TABLE IF EXISTS pet_product_image;
CREATE TABLE pet_product_image (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    url VARCHAR(500) NOT NULL,
    type TINYINT DEFAULT 1,
    sort_order INT DEFAULT 0
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品图片表';

DROP TABLE IF EXISTS pet_store;
CREATE TABLE pet_store (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(300),
    phone VARCHAR(32),
    business_hours VARCHAR(100),
    image VARCHAR(500),
    longitude DECIMAL(10, 6),
    latitude DECIMAL(10, 6),
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='门店表';

DROP TABLE IF EXISTS pet_service;
CREATE TABLE pet_service (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category VARCHAR(50),
    name VARCHAR(100) NOT NULL,
    subtitle VARCHAR(300),
    image VARCHAR(500),
    price DECIMAL(10, 2) NOT NULL,
    original_price DECIMAL(10, 2),
    duration INT DEFAULT 60,
    description LONGTEXT,
    store_id BIGINT,
    sales INT DEFAULT 0,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服务项目表';

DROP TABLE IF EXISTS pet_staff;
CREATE TABLE pet_staff (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    store_id BIGINT,
    name VARCHAR(50) NOT NULL,
    avatar VARCHAR(500),
    title VARCHAR(100),
    intro VARCHAR(500),
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服务人员表';

DROP TABLE IF EXISTS pet_appointment;
CREATE TABLE pet_appointment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    appointment_no VARCHAR(64) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    service_id BIGINT NOT NULL,
    store_id BIGINT,
    staff_id BIGINT,
    appoint_date DATE NOT NULL,
    time_slot VARCHAR(20) NOT NULL,
    pet_name VARCHAR(50),
    pet_type VARCHAR(30),
    contact_name VARCHAR(50),
    contact_phone VARCHAR(20),
    amount DECIMAL(10, 2),
    status TINYINT DEFAULT 0,
    remark VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='服务预约表';

DROP TABLE IF EXISTS pet_cart;
CREATE TABLE pet_cart (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    sku_id BIGINT,
    quantity INT DEFAULT 1,
    checked TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车表';

DROP TABLE IF EXISTS pet_address;
CREATE TABLE pet_address (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    receiver VARCHAR(64) NOT NULL,
    phone VARCHAR(32) NOT NULL,
    province VARCHAR(50),
    city VARCHAR(50),
    district VARCHAR(50),
    detail VARCHAR(300),
    is_default TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收货地址表';

DROP TABLE IF EXISTS pet_coupon_template;
CREATE TABLE pet_coupon_template (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type TINYINT DEFAULT 1,
    threshold DECIMAL(10, 2) DEFAULT 0,
    discount DECIMAL(10, 2) NOT NULL,
    total INT DEFAULT 0,
    received INT DEFAULT 0,
    start_time DATETIME,
    end_time DATETIME,
    status TINYINT DEFAULT 1,
    description VARCHAR(300),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='优惠券模板表';

DROP TABLE IF EXISTS pet_user_coupon;
CREATE TABLE pet_user_coupon (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    template_id BIGINT NOT NULL,
    status TINYINT DEFAULT 0,
    receive_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    use_time DATETIME,
    expire_time DATETIME
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户优惠券表';

DROP TABLE IF EXISTS pet_order;
CREATE TABLE pet_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(64) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    store_id BIGINT COMMENT '商家门店ID；NULL表示平台商品/订单',
    total_amount DECIMAL(10, 2) NOT NULL,
    pay_amount DECIMAL(10, 2) NOT NULL,
    freight DECIMAL(10, 2) DEFAULT 0,
    discount_amount DECIMAL(10, 2) DEFAULT 0,
    coupon_id BIGINT,
    points_used INT DEFAULT 0,
    points_amount DECIMAL(10, 2) DEFAULT 0,
    status TINYINT NOT NULL,
    pay_type TINYINT,
    transaction_id VARCHAR(128),
    receiver_name VARCHAR(64),
    receiver_phone VARCHAR(32),
    receiver_address VARCHAR(500),
    remark VARCHAR(500),
    pay_time DATETIME,
    ship_time DATETIME,
    receive_time DATETIME,
    cancel_time DATETIME,
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

DROP TABLE IF EXISTS pet_order_item;
CREATE TABLE pet_order_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    sku_id BIGINT,
    product_name VARCHAR(200),
    product_image VARCHAR(500),
    sku_name VARCHAR(100),
    price DECIMAL(10, 2),
    quantity INT,
    total_amount DECIMAL(10, 2)
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单明细表';

DROP TABLE IF EXISTS pet_order_log;
CREATE TABLE pet_order_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    action VARCHAR(50),
    operator VARCHAR(50),
    remark VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单操作日志表';

DROP TABLE IF EXISTS pet_payment;
CREATE TABLE pet_payment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    payment_no VARCHAR(64) NOT NULL UNIQUE,
    order_id BIGINT NOT NULL,
    order_no VARCHAR(64),
    user_id BIGINT,
    amount DECIMAL(10, 2),
    pay_type TINYINT,
    status TINYINT DEFAULT 0,
    transaction_id VARCHAR(128),
    pay_time DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付流水表';

DROP TABLE IF EXISTS pet_review;
CREATE TABLE pet_review (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    order_id BIGINT,
    order_item_id BIGINT,
    product_id BIGINT,
    rating INT DEFAULT 5,
    content VARCHAR(1000),
    images VARCHAR(1000),
    anonymous TINYINT DEFAULT 0,
    reply VARCHAR(1000),
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评价表';

DROP TABLE IF EXISTS pet_shipment;
CREATE TABLE pet_shipment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    company VARCHAR(50),
    tracking_no VARCHAR(64),
    status TINYINT DEFAULT 1,
    traces LONGTEXT,
    shipped_time DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='发货物流表';

DROP TABLE IF EXISTS pet_points_log;
CREATE TABLE pet_points_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    points INT NOT NULL,
    type VARCHAR(30),
    remark VARCHAR(200),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='积分流水表';

DROP TABLE IF EXISTS pet_member_level;
CREATE TABLE pet_member_level (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    level INT NOT NULL,
    name VARCHAR(30),
    min_growth INT,
    discount DECIMAL(4, 2),
    icon VARCHAR(100),
    benefits VARCHAR(500)
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会员等级配置表';

DROP TABLE IF EXISTS ai_knowledge;
CREATE TABLE ai_knowledge (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category VARCHAR(50),
    question VARCHAR(300),
    content LONGTEXT,
    keywords VARCHAR(300),
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI 知识库表';

DROP TABLE IF EXISTS ai_chat_log;
CREATE TABLE ai_chat_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    session_id VARCHAR(64),
    question VARCHAR(1000),
    answer LONGTEXT,
    source VARCHAR(30),
    tokens INT DEFAULT 0,
    cost DECIMAL(10, 4) DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI 对话日志表';

DROP TABLE IF EXISTS ai_prompt_template;
CREATE TABLE ai_prompt_template (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    scene VARCHAR(50),
    name VARCHAR(100),
    content LONGTEXT,
    version VARCHAR(20),
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI Prompt 模板表';

DROP TABLE IF EXISTS sys_oper_log;
CREATE TABLE sys_oper_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    admin_id BIGINT,
    username VARCHAR(50),
    module VARCHAR(50),
    action VARCHAR(100),
    method VARCHAR(200),
    params VARCHAR(1000),
    ip VARCHAR(64),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='后台操作日志表';


-- =====================================================================
-- 生产环境补充表：RBAC、售后、营销活动、运费模板、发票、AI 成本统计
-- =====================================================================

DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL COMMENT '角色名称',
    code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    description VARCHAR(200) COMMENT '角色描述',
    status TINYINT DEFAULT 1 COMMENT '状态:1启用 0停用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

DROP TABLE IF EXISTS sys_permission;
CREATE TABLE sys_permission (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id BIGINT DEFAULT 0 COMMENT '父级ID',
    name VARCHAR(50) NOT NULL COMMENT '权限名称',
    code VARCHAR(100) NOT NULL UNIQUE COMMENT '权限标识',
    type TINYINT DEFAULT 1 COMMENT '类型:1菜单 2按钮 3接口',
    path VARCHAR(200) COMMENT '前端路由/接口路径',
    sort_order INT DEFAULT 0,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

DROP TABLE IF EXISTS sys_role_permission;
CREATE TABLE sys_role_permission (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

DROP TABLE IF EXISTS sys_admin_role;
CREATE TABLE sys_admin_role (
    admin_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (admin_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员角色关联表';

DROP TABLE IF EXISTS pet_aftersale;
CREATE TABLE pet_aftersale (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    aftersale_no VARCHAR(64) NOT NULL UNIQUE COMMENT '售后单号',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    order_item_id BIGINT COMMENT '订单明细ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    type TINYINT NOT NULL COMMENT '类型:1仅退款 2退货退款 3换货',
    status TINYINT NOT NULL COMMENT '状态:0待审核 1已同意 2已拒绝 3退货中 4已收货 5已退款 6已完成 7已取消',
    reason VARCHAR(200) COMMENT '售后原因',
    description TEXT COMMENT '问题描述',
    images VARCHAR(1000) COMMENT '凭证图片，逗号分隔',
    refund_amount DECIMAL(10,2) COMMENT '退款金额',
    audit_time DATETIME COMMENT '审核时间',
    audit_remark VARCHAR(500) COMMENT '审核备注',
    return_address VARCHAR(500) COMMENT '退货地址',
    logistics_no VARCHAR(64) COMMENT '退货物流单号',
    logistics_company VARCHAR(64) COMMENT '退货物流公司',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user (user_id),
    INDEX idx_order (order_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='售后申请表';

DROP TABLE IF EXISTS pet_shipping_template;
CREATE TABLE pet_shipping_template (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '模板名称',
    charge_type TINYINT DEFAULT 1 COMMENT '计费方式:1按件 2按重量 3按金额',
    free_threshold DECIMAL(10,2) DEFAULT 0 COMMENT '包邮门槛',
    first_unit DECIMAL(10,2) DEFAULT 1 COMMENT '首件/首重',
    first_price DECIMAL(10,2) DEFAULT 0 COMMENT '首费',
    extra_unit DECIMAL(10,2) DEFAULT 1 COMMENT '续件/续重',
    extra_price DECIMAL(10,2) DEFAULT 0 COMMENT '续费',
    regions VARCHAR(1000) COMMENT '配送区域JSON',
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运费模板表';

DROP TABLE IF EXISTS pet_activity;
CREATE TABLE pet_activity (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '活动名称',
    type TINYINT NOT NULL COMMENT '类型:1满减 2满赠 3拼团 4秒杀 5新人',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    rules TEXT COMMENT '活动规则JSON',
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='营销活动表';

DROP TABLE IF EXISTS pet_group_buy;
CREATE TABLE pet_group_buy (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    activity_id BIGINT COMMENT '活动ID',
    product_id BIGINT NOT NULL,
    group_size INT DEFAULT 2 COMMENT '成团人数',
    group_price DECIMAL(10,2) NOT NULL COMMENT '拼团价',
    stock INT DEFAULT 0,
    start_time DATETIME,
    end_time DATETIME,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼团活动表';

DROP TABLE IF EXISTS pet_seckill;
CREATE TABLE pet_seckill (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    activity_id BIGINT COMMENT '活动ID',
    product_id BIGINT NOT NULL,
    sku_id BIGINT,
    seckill_price DECIMAL(10,2) NOT NULL,
    stock INT DEFAULT 0,
    per_limit INT DEFAULT 1 COMMENT '每人限购',
    start_time DATETIME,
    end_time DATETIME,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_product (product_id),
    INDEX idx_time (start_time, end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀活动表';

DROP TABLE IF EXISTS pet_invoice;
CREATE TABLE pet_invoice (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    type TINYINT DEFAULT 1 COMMENT '类型:1电子普票 2纸质普票 3专票',
    title_type TINYINT DEFAULT 1 COMMENT '抬头类型:1个人 2企业',
    title VARCHAR(200) COMMENT '发票抬头',
    tax_no VARCHAR(50) COMMENT '税号',
    content VARCHAR(200) COMMENT '发票内容',
    email VARCHAR(100) COMMENT '接收邮箱',
    status TINYINT DEFAULT 0 COMMENT '状态:0待开 1已开 2已冲红',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_order (order_id),
    INDEX idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='发票表';

DROP TABLE IF EXISTS ai_cost_stat;
CREATE TABLE ai_cost_stat (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    stat_date DATE NOT NULL COMMENT '统计日期',
    scene VARCHAR(50) COMMENT '场景:chat/recommend/copywriting',
    calls INT DEFAULT 0 COMMENT '调用次数',
    prompt_tokens INT DEFAULT 0,
    completion_tokens INT DEFAULT 0,
    cost DECIMAL(12,4) DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_date_scene (stat_date, scene)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI 调用成本统计表';


-- 高频查询索引（与《建设方案》4.3.4 设计规范一致）
CREATE INDEX idx_product_category ON pet_product (category_id);
CREATE INDEX idx_product_status_sales ON pet_product (status, sales);
CREATE INDEX idx_product_brand ON pet_product (brand_id);
CREATE INDEX idx_product_store_id ON pet_product (store_id);
CREATE INDEX idx_order_user ON pet_order (user_id);
CREATE INDEX idx_order_status ON pet_order (status);
CREATE INDEX idx_order_create_time ON pet_order (create_time);
CREATE INDEX idx_order_store_id ON pet_order (store_id);
CREATE INDEX idx_cart_user ON pet_cart (user_id);
CREATE INDEX idx_address_user ON pet_address (user_id);
CREATE INDEX idx_appointment_user ON pet_appointment (user_id);
CREATE INDEX idx_appointment_date ON pet_appointment (appoint_date);
CREATE INDEX idx_appointment_store_status ON pet_appointment (store_id, status);
CREATE INDEX idx_knowledge_category ON ai_knowledge (category);
CREATE INDEX idx_chat_user ON ai_chat_log (user_id);


-- =====================================================================
-- 初始化数据
-- =====================================================================


-- 演示账号（密码分别为 123456 / admin123，BCrypt 加盐哈希）
INSERT INTO sys_user (id, username, password, nickname, phone, gender, member_level, growth, points, pet_info, status, deleted) VALUES
(1, 'petuser', '$2a$10$9gwT.86A75VXbL5bjPEoPex2rdzN1CaDCdSEAarb8EKLtTy3aC7Am', '奶糖妈妈', '13800138000', 2, 2, 1280, 1280, '英短蓝白 · 奶糖 · 2岁 · 4.2kg', 1, 0);

INSERT INTO sys_admin (id, username, password, nickname, role, status, deleted) VALUES
(1, 'admin', '$2a$10$iTzowSsEOOBYLFlfwfPM8ujQt1NbJbxdx2NiSGt3Kla0IphCzY4uK', '超级管理员', 'ADMIN', 1, 0);

INSERT INTO sys_role (id, name, code, description) VALUES
(1, '超级管理员', 'SUPER_ADMIN', '拥有全部权限'),
(2, '运营管理员', 'OPERATOR', '商品、订单、营销管理'),
(3, '客服', 'SERVICE', '订单查询与售后处理'),
(4, '财务', 'FINANCE', '对账、退款与报表');

INSERT INTO sys_admin_role (admin_id, role_id) VALUES (1, 1);

-- =====================================================================
-- 宠物商城演示数据（H2）
-- =====================================================================

INSERT INTO pet_category (id, parent_id, name, icon, image, sort_order) VALUES
(1, 0, '猫粮', '🐱', '/images/categories/cat-food.svg', 1),
(2, 0, '狗粮', '🐶', '/images/categories/dog-food.svg', 2),
(3, 0, '零食', '🦴', '/images/categories/snack.svg', 3),
(4, 0, '玩具', '🧶', '/images/categories/toy.svg', 4),
(5, 0, '清洁护理', '🛁', '/images/categories/clean.svg', 5),
(6, 0, '服饰', '👕', '/images/categories/clothes.svg', 6),
(7, 0, '医疗保健', '💊', '/images/categories/health.svg', 7),
(8, 0, '智能用品', '📱', '/images/categories/smart.svg', 8),
(9, 0, '出行用品', '🎒', '/images/categories/travel.svg', 9);

INSERT INTO pet_brand (id, name, logo, description, sort_order) VALUES
(1, '皇家 ROYAL CANIN', '', '源自法国的宠物营养专家，专注精准营养。', 1),
(2, '渴望 Orijen', '', '高蛋白无谷配方，还原猫咪原始饮食。', 2),
(3, '麦富迪 Myfoodie', '', '国产高性价比宠粮品牌，覆盖犬猫全品类。', 3),
(4, '小佩 PETKIT', '', '智能宠物用品品牌，让养宠更简单。', 4);

INSERT INTO pet_product (id, category_id, brand_id, name, subtitle, main_image, price, original_price, member_price, sales, stock, status, detail, ai_summary, tags, sort_order) VALUES
(1, 1, 1, '皇家 幼猫粮 K36 2kg', '1-12月龄幼猫专属，呵护肠道与免疫力', '/images/products/p1.svg', 189.00, 229.00, 179.00, 328, 120, 1,
 '<p>专为 1-12 月龄幼猫设计，添加益生元与抗氧化复合物，帮助幼猫建立自身免疫力。</p><p>高易消化蛋白配方，颗粒大小适合幼猫咀嚼。</p>',
 '皇家 K36 幼猫粮，2kg 装，适合 1-12 月龄幼猫，主打肠道健康与免疫力。', '幼猫,护肠道,免疫力', 100),
(2, 1, 2, '渴望 无谷鸡肉猫粮 5.4kg', '85% 动物性原料，无谷高蛋白', '/images/products/p2.svg', 568.00, 628.00, 548.00, 156, 60, 1,
 '<p>85% 优质动物性原料，搭配新鲜蔬果，模拟猫咪自然饮食结构。</p><p>无谷物添加，适合对谷物敏感的猫咪。</p>',
 '渴望无谷鸡肉猫粮，5.4kg，85% 动物性原料，高蛋白无谷配方。', '无谷,高蛋白,成猫', 95),
(3, 1, 3, '麦富迪 成猫粮 10kg', '全阶段成猫通用，高性价比大包装', '/images/products/p3.svg', 269.00, 329.00, 259.00, 512, 200, 1,
 '<p>精选鸡肉与鱼肉蛋白，添加牛磺酸，满足成猫日常营养需求。</p><p>10kg 大包装，多猫家庭更划算。</p>',
 '麦富迪成猫粮 10kg，鸡肉鱼肉配方，含牛磺酸，适合多猫家庭。', '成猫,大包装,性价比', 90),
(4, 2, 1, '皇家 小型犬成犬粮 3kg', '适配 10kg 以下小型犬，亮毛护关节', '/images/products/p4.svg', 219.00, 259.00, 209.00, 231, 90, 1,
 '<p>针对小型犬咀嚼与消化特点设计的小颗粒，添加 EPA/DHA 与钙磷配比。</p>',
 '皇家小型犬成犬粮 3kg，小颗粒易咀嚼，呵护毛发与关节。', '小型犬,成犬,亮毛', 85),
(5, 2, 3, '麦富迪 冻干双拼狗粮 5kg', '鸡肉冻干 + 膨化粮，适口性拉满', '/images/products/p5.svg', 159.00, 199.00, 149.00, 408, 150, 1,
 '<p>冻干鸡肉块与膨化粮双拼，挑食狗狗也爱吃。</p><p>添加益生菌，帮助调理肠胃。</p>',
 '麦富迪冻干双拼狗粮 5kg，鸡肉冻干配比，适合挑食犬只。', '冻干,挑食,益生菌', 80),
(6, 3, 3, '猫条零食大礼包 60支', '五种口味混合，补水互动两不误', '/images/products/p6.svg', 49.90, 69.90, 45.90, 1203, 300, 1,
 '<p>金枪鱼、鸡肉、三文鱼等五种口味混合装，共 60 支。</p><p>含水量高，适合日常补水与互动奖励。</p>',
 '60 支混合口味猫条，高含水量，适合互动奖励与日常补水。', '猫条,补水,混合口味', 75),
(7, 3, 3, '冻干鸡胸肉宠物零食 500g', '整块鸡胸冻干，猫狗通用', '/images/products/p7.svg', 69.00, 89.00, 65.00, 866, 180, 1,
 '<p>整块鸡胸肉低温冻干，保留营养与口感，无添加诱食剂。</p>',
 '冻干鸡胸肉 500g，猫狗通用，整块原切无添加。', '冻干,鸡胸肉,猫狗通用', 70),
(8, 4, 4, '逗猫棒羽毛玩具套装', '替换头 5 件套，消耗猫咪精力', '/images/products/p8.svg', 29.90, 39.90, 26.90, 1520, 500, 1,
 '<p>天然羽毛与铃铛设计，激发猫咪捕猎天性，含 5 个可替换头。</p>',
 '羽毛逗猫棒套装，5 个替换头，适合日常互动与消耗精力。', '逗猫棒,互动,羽毛', 65),
(9, 8, 4, '小佩 智能饮水机 2 代', '四重过滤，静音循环，APP 提醒', '/images/products/p9.svg', 299.00, 359.00, 279.00, 342, 80, 1,
 '<p>四重滤芯过滤，静音水泵，缺水与滤芯到期 APP 提醒。</p><p>2L 大容量，适合多猫家庭。</p>',
 '小佩智能饮水机 2 代，四重过滤、静音循环、APP 提醒，2L 容量。', '智能,饮水机,静音', 60),
(10, 9, 4, '宠物航空箱 便携外出箱', '加厚加固，符合航空托运标准', '/images/products/p10.svg', 129.00, 169.00, 119.00, 198, 70, 1,
 '<p>加厚 PP 材质，四面通风，配有可拆卸食盆与软垫，适合出行与航空托运。</p>',
 '便携宠物航空箱，加厚加固、四面通风，符合航空托运标准。', '出行,航空箱,便携', 55),
(11, 5, 4, '猫咪梳毛神器 一键除毛', '圆头针梳，不伤皮肤，一键退毛', '/images/products/p11.svg', 39.90, 59.90, 36.90, 720, 260, 1,
 '<p>圆头钢针设计，梳理浮毛的同时按摩皮肤，一键退毛方便清理。</p>',
 '猫咪一键除毛梳，圆头针梳不伤皮肤，适合换毛季日常护理。', '梳毛,除毛,护理', 50),
(12, 7, 1, '宠物益生菌调理肠胃 30袋', '双菌株配方，缓解软便与挑食', '/images/products/p12.svg', 88.00, 118.00, 82.00, 645, 220, 1,
 '<p>含枯草芽孢杆菌与嗜酸乳杆菌，帮助调理肠道菌群，缓解软便、食欲不振。</p>',
 '宠物益生菌 30 袋，双菌株配方，适合肠胃敏感、软便的猫狗。', '益生菌,肠胃,软便', 45);

INSERT INTO pet_product_sku (id, product_id, sku_name, specs, price, stock, image, status) VALUES
(1, 1, '2kg 单袋', '2kg', 189.00, 80, '/images/products/p1.svg', 1),
(2, 1, '2kg×2 组合装', '2kg*2', 359.00, 40, '/images/products/p1.svg', 1),
(3, 2, '5.4kg 单袋', '5.4kg', 568.00, 45, '/images/products/p2.svg', 1),
(4, 2, '5.4kg×2 组合装', '5.4kg*2', 1099.00, 15, '/images/products/p2.svg', 1),
(5, 3, '10kg 单袋', '10kg', 269.00, 150, '/images/products/p3.svg', 1),
(6, 3, '10kg×2 组合装', '10kg*2', 509.00, 50, '/images/products/p3.svg', 1),
(7, 4, '3kg 单袋', '3kg', 219.00, 60, '/images/products/p4.svg', 1),
(8, 4, '3kg×2 组合装', '3kg*2', 419.00, 30, '/images/products/p4.svg', 1),
(9, 5, '5kg 单袋', '5kg', 159.00, 100, '/images/products/p5.svg', 1),
(10, 5, '5kg×2 组合装', '5kg*2', 299.00, 50, '/images/products/p5.svg', 1),
(11, 6, '60 支混合装', '60支', 49.90, 300, '/images/products/p6.svg', 1),
(12, 7, '500g 袋装', '500g', 69.00, 180, '/images/products/p7.svg', 1),
(13, 8, '5 件套', '5件套', 29.90, 500, '/images/products/p8.svg', 1),
(14, 9, '2L 标准版', '2L', 299.00, 80, '/images/products/p9.svg', 1),
(15, 10, '中号 50×32×30cm', '中号', 129.00, 40, '/images/products/p10.svg', 1),
(16, 10, '大号 58×38×36cm', '大号', 169.00, 30, '/images/products/p10.svg', 1),
(17, 11, '标准款', '标准', 39.90, 160, '/images/products/p11.svg', 1),
(18, 11, '两把装', '2把', 69.90, 100, '/images/products/p11.svg', 1),
(19, 12, '30 袋/盒', '30袋', 88.00, 220, '/images/products/p12.svg', 1);

INSERT INTO pet_product_image (product_id, url, type, sort_order) VALUES
(1, '/images/products/p1.svg', 1, 1),
(1, '/images/products/p1-detail.svg', 2, 1),
(2, '/images/products/p2.svg', 1, 1),
(3, '/images/products/p3.svg', 1, 1),
(4, '/images/products/p4.svg', 1, 1),
(5, '/images/products/p5.svg', 1, 1),
(6, '/images/products/p6.svg', 1, 1),
(7, '/images/products/p7.svg', 1, 1),
(8, '/images/products/p8.svg', 1, 1),
(9, '/images/products/p9.svg', 1, 1),
(10, '/images/products/p10.svg', 1, 1),
(11, '/images/products/p11.svg', 1, 1),
(12, '/images/products/p12.svg', 1, 1);

INSERT INTO pet_store (id, name, address, phone, business_hours, image, longitude, latitude, status) VALUES
(1, '宠爱之家 · 静安店', '上海市静安区南京西路 1266 号 2F', '021-6288-1266', '09:00 - 21:00', '/images/stores/store1.svg', 121.452000, 31.229000, 1),
(2, '宠爱之家 · 浦东店', '上海市浦东新区世纪大道 100 号 1F', '021-5888-0100', '10:00 - 22:00', '/images/stores/store2.svg', 121.512000, 31.235000, 1);

INSERT INTO pet_service (id, category, name, subtitle, image, price, original_price, duration, description, store_id, sales, status) VALUES
(1, '洗护美容', '猫咪基础洗护', '温和洗护 + 吹干 + 指甲修剪', '/images/services/s1.svg', 128.00, 168.00, 60, '使用猫咪专用低敏洗护产品，含洗护、吹干、指甲修剪与耳道清洁。', 1, 386, 1),
(2, '洗护美容', '狗狗精致美容', '洗澡 + 造型修剪 + 香氛护理', '/images/services/s2.svg', 238.00, 298.00, 120, '资深美容师一对一服务，含洗澡、造型修剪、肛门腺护理与香氛。', 1, 254, 1),
(3, '寄养', '宠物寄养 · 标准间', '独立空间，每日视频反馈', '/images/services/s3.svg', 88.00, 108.00, 1440, '独立寄养间，每日两次遛弯与视频反馈，可加购鲜食。', 2, 512, 1),
(4, '医疗体检', '宠物全面体检', '血常规 + 生化 + 影像检查', '/images/services/s4.svg', 399.00, 499.00, 90, '含血常规、生化 12 项、腹部 B 超与口腔检查，出具电子报告。', 1, 178, 1),
(5, '训练', '幼犬行为训练课', '定点如厕 + 基础指令', '/images/services/s5.svg', 299.00, 359.00, 60, '一对一行为训练，含定点如厕、坐下、握手等基础指令。', 2, 96, 1),
(6, '上门服务', '上门喂养服务', '喂食 + 换水 + 铲屎 + 拍照', '/images/services/s6.svg', 69.00, 89.00, 45, '服务人员上门喂食换水、清理猫砂，并发送宠物状态照片。', 2, 640, 1);

INSERT INTO pet_staff (id, store_id, name, avatar, title, intro, status) VALUES
(1, 1, '林小满', '/images/staff/staff1.svg', '高级宠物美容师', '8 年从业经验，擅长猫咪洗护与犬只造型。', 1),
(2, 1, '陈辰', '/images/staff/staff2.svg', '执业兽医师', '擅长猫科内科与营养管理。', 1),
(3, 2, '周舟', '/images/staff/staff3.svg', '认证训犬师', '正向训练倡导者，擅长行为纠正。', 1),
(4, 2, '苏禾', '/images/staff/staff4.svg', '寄养管家', '细心耐心，负责寄养日常照护。', 1);

INSERT INTO pet_address (id, user_id, receiver, phone, province, city, district, detail, is_default) VALUES
(1, 1, '林小满', '13800138000', '上海市', '上海市', '静安区', '南京西路 1266 号 8 栋 1202 室', 1),
(2, 1, '林小满', '13800138000', '上海市', '上海市', '浦东新区', '世纪大道 100 号 3 栋 501 室', 0);

INSERT INTO pet_coupon_template (id, name, type, threshold, discount, total, received, start_time, end_time, status, description) VALUES
(1, '新人无门槛券', 1, 0.00, 10.00, 10000, 328, DATE_ADD(NOW(), INTERVAL -30 DAY), DATE_ADD(NOW(), INTERVAL 60 DAY), 1, '新用户专享，全场无门槛立减 10 元'),
(2, '满 199 减 30', 1, 199.00, 30.00, 5000, 1206, DATE_ADD(NOW(), INTERVAL -20 DAY), DATE_ADD(NOW(), INTERVAL 40 DAY), 1, '全场商品满 199 元可用'),
(3, '满 499 减 80', 1, 499.00, 80.00, 2000, 486, DATE_ADD(NOW(), INTERVAL -20 DAY), DATE_ADD(NOW(), INTERVAL 40 DAY), 1, '全场商品满 499 元可用');

INSERT INTO pet_user_coupon (id, user_id, template_id, status, receive_time, expire_time) VALUES
(1, 1, 1, 0, DATE_ADD(NOW(), INTERVAL -3 DAY), DATE_ADD(NOW(), INTERVAL 27 DAY)),
(2, 1, 2, 0, DATE_ADD(NOW(), INTERVAL -2 DAY), DATE_ADD(NOW(), INTERVAL 28 DAY)),
(3, 1, 3, 1, DATE_ADD(NOW(), INTERVAL -10 DAY), DATE_ADD(NOW(), INTERVAL 20 DAY));

INSERT INTO pet_order (id, order_no, user_id, total_amount, pay_amount, freight, discount_amount, coupon_id, points_used, points_amount, status, pay_type, transaction_id, receiver_name, receiver_phone, receiver_address, remark, pay_time, ship_time, receive_time, create_time, update_time) VALUES
(1, 'PS202612040001', 1, 189.00, 179.00, 0.00, 10.00, 1, 0, 0.00, 2, 1, 'MOCK202612040001', '林小满', '13800138000', '上海市静安区南京西路 1266 号 8 栋 1202 室', '请放门口快递柜', DATE_ADD(NOW(), INTERVAL -2 HOUR), NULL, NULL, DATE_ADD(NOW(), INTERVAL -3 HOUR), DATE_ADD(NOW(), INTERVAL -2 HOUR)),
(2, 'PS202612030002', 1, 568.00, 538.00, 0.00, 30.00, 2, 0, 0.00, 3, 1, 'MOCK202612030002', '林小满', '13800138000', '上海市静安区南京西路 1266 号 8 栋 1202 室', '', DATE_ADD(NOW(), INTERVAL -2 DAY), DATE_ADD(NOW(), INTERVAL -1 DAY), NULL, DATE_ADD(NOW(), INTERVAL -2 DAY), DATE_ADD(NOW(), INTERVAL -1 DAY)),
(3, 'PS202612020003', 1, 299.00, 299.00, 0.00, 0.00, NULL, 0, 0.00, 4, 1, 'MOCK202612020003', '林小满', '13800138000', '上海市浦东新区世纪大道 100 号 3 栋 501 室', '', DATE_ADD(NOW(), INTERVAL -3 DAY), DATE_ADD(NOW(), INTERVAL -3 DAY), DATE_ADD(NOW(), INTERVAL -2 DAY), DATE_ADD(NOW(), INTERVAL -3 DAY), DATE_ADD(NOW(), INTERVAL -2 DAY)),
(4, 'PS202611280004', 1, 159.00, 159.00, 0.00, 0.00, NULL, 0, 0.00, 5, 1, 'MOCK202611280004', '林小满', '13800138000', '上海市静安区南京西路 1266 号 8 栋 1202 室', '', DATE_ADD(NOW(), INTERVAL -6 DAY), DATE_ADD(NOW(), INTERVAL -6 DAY), DATE_ADD(NOW(), INTERVAL -5 DAY), DATE_ADD(NOW(), INTERVAL -6 DAY), DATE_ADD(NOW(), INTERVAL -5 DAY)),
(5, 'PS202612040005', 1, 49.90, 49.90, 0.00, 0.00, NULL, 0, 0.00, 1, NULL, NULL, '林小满', '13800138000', '上海市静安区南京西路 1266 号 8 栋 1202 室', '', NULL, NULL, NULL, DATE_ADD(NOW(), INTERVAL -8 MINUTE), DATE_ADD(NOW(), INTERVAL -8 MINUTE)),
(6, 'PS202612010006', 1, 69.00, 69.00, 0.00, 0.00, NULL, 0, 0.00, 6, NULL, NULL, '林小满', '13800138000', '上海市静安区南京西路 1266 号 8 栋 1202 室', '', NULL, NULL, NULL, DATE_ADD(NOW(), INTERVAL -3 DAY), DATE_ADD(NOW(), INTERVAL -3 DAY));

INSERT INTO pet_order_item (order_id, product_id, sku_id, product_name, product_image, sku_name, price, quantity, total_amount) VALUES
(1, 1, 1, '皇家 幼猫粮 K36 2kg', '/images/products/p1.svg', '2kg 单袋', 189.00, 1, 189.00),
(2, 2, 3, '渴望 无谷鸡肉猫粮 5.4kg', '/images/products/p2.svg', '5.4kg 单袋', 568.00, 1, 568.00),
(3, 9, 14, '小佩 智能饮水机 2 代', '/images/products/p9.svg', '2L 标准版', 299.00, 1, 299.00),
(4, 5, 9, '麦富迪 冻干双拼狗粮 5kg', '/images/products/p5.svg', '5kg 单袋', 159.00, 1, 159.00),
(5, 6, 11, '猫条零食大礼包 60支', '/images/products/p6.svg', '60 支混合装', 49.90, 1, 49.90),
(6, 7, 12, '冻干鸡胸肉宠物零食 500g', '/images/products/p7.svg', '500g 袋装', 69.00, 1, 69.00);

INSERT INTO pet_order_log (order_id, action, operator, remark, create_time) VALUES
(1, 'CREATE', '用户', '提交订单', DATE_ADD(NOW(), INTERVAL -3 HOUR)),
(1, 'PAY', '用户', '支付成功', DATE_ADD(NOW(), INTERVAL -2 HOUR)),
(2, 'CREATE', '用户', '提交订单', DATE_ADD(NOW(), INTERVAL -2 DAY)),
(2, 'PAY', '用户', '支付成功', DATE_ADD(NOW(), INTERVAL -2 DAY)),
(2, 'SHIP', '管理员', '顺丰速运 SF1234567890', DATE_ADD(NOW(), INTERVAL -1 DAY)),
(3, 'CREATE', '用户', '提交订单', DATE_ADD(NOW(), INTERVAL -3 DAY)),
(3, 'PAY', '用户', '支付成功', DATE_ADD(NOW(), INTERVAL -3 DAY)),
(3, 'SHIP', '管理员', '京东物流 JD9876543210', DATE_ADD(NOW(), INTERVAL -3 DAY)),
(3, 'CONFIRM', '用户', '确认收货', DATE_ADD(NOW(), INTERVAL -2 DAY)),
(4, 'CREATE', '用户', '提交订单', DATE_ADD(NOW(), INTERVAL -6 DAY)),
(4, 'PAY', '用户', '支付成功', DATE_ADD(NOW(), INTERVAL -6 DAY)),
(4, 'SHIP', '管理员', '中通快递 ZT5566778899', DATE_ADD(NOW(), INTERVAL -6 DAY)),
(4, 'CONFIRM', '用户', '确认收货', DATE_ADD(NOW(), INTERVAL -5 DAY));

INSERT INTO pet_payment (payment_no, order_id, order_no, user_id, amount, pay_type, status, transaction_id, pay_time, create_time) VALUES
('PAY202612040001', 1, 'PS202612040001', 1, 179.00, 1, 1, 'MOCK202612040001', DATE_ADD(NOW(), INTERVAL -2 HOUR), DATE_ADD(NOW(), INTERVAL -2 HOUR)),
('PAY202612030002', 2, 'PS202612030002', 1, 538.00, 1, 1, 'MOCK202612030002', DATE_ADD(NOW(), INTERVAL -2 DAY), DATE_ADD(NOW(), INTERVAL -2 DAY)),
('PAY202612020003', 3, 'PS202612020003', 1, 299.00, 1, 1, 'MOCK202612020003', DATE_ADD(NOW(), INTERVAL -3 DAY), DATE_ADD(NOW(), INTERVAL -3 DAY)),
('PAY202611280004', 4, 'PS202611280004', 1, 159.00, 1, 1, 'MOCK202611280004', DATE_ADD(NOW(), INTERVAL -6 DAY), DATE_ADD(NOW(), INTERVAL -6 DAY));

INSERT INTO pet_shipment (order_id, company, tracking_no, status, traces, shipped_time) VALUES
(2, '顺丰速运', 'SF1234567890', 1,
 '[{"time":"2026-12-03 18:20","desc":"快件已到达上海静安集散中心"},{"time":"2026-12-03 11:05","desc":"顺丰速运 已收取快件"},{"time":"2026-12-03 10:30","desc":"商家已发货"}]',
 DATE_ADD(NOW(), INTERVAL -1 DAY)),
(3, '京东物流', 'JD9876543210', 2,
 '[{"time":"2026-12-02 09:40","desc":"您的订单已签收，感谢使用京东物流"},{"time":"2026-12-02 08:10","desc":"配送员正在为您派送"},{"time":"2026-12-02 06:30","desc":"快件已到达上海浦东营业部"}]',
 DATE_ADD(NOW(), INTERVAL -3 DAY)),
(4, '中通快递', 'ZT5566778899', 2,
 '[{"time":"2026-11-29 15:10","desc":"快件已签收"},{"time":"2026-11-29 09:00","desc":"快件正在派送中"}]',
 DATE_ADD(NOW(), INTERVAL -6 DAY));

INSERT INTO pet_review (user_id, order_id, order_item_id, product_id, rating, content, images, anonymous, reply, status, create_time) VALUES
(1, 4, 4, 5, 5, '狗子很爱吃，冻干块很大，吃完毛色都亮了。', '', 0, '感谢您的认可，祝毛孩子健康成长～', 1, DATE_ADD(NOW(), INTERVAL -4 DAY)),
(1, 3, 3, 9, 5, '饮水机声音很小，APP 提醒很实用，猫咪很快就适应了。', '', 0, '', 1, DATE_ADD(NOW(), INTERVAL -1 DAY)),
(1, NULL, NULL, 1, 5, '幼猫吃了两个月，便便成型，毛发也顺滑。', '', 1, '', 1, DATE_ADD(NOW(), INTERVAL -12 DAY)),
(1, NULL, NULL, 8, 4, '逗猫棒质量不错，羽毛替换头很受主子欢迎。', '', 0, '', 1, DATE_ADD(NOW(), INTERVAL -9 DAY)),
(1, NULL, NULL, 6, 5, '猫条含水量足，家里两只猫都抢着吃。', '', 0, '', 1, DATE_ADD(NOW(), INTERVAL -7 DAY));

INSERT INTO pet_appointment (appointment_no, user_id, service_id, store_id, staff_id, appoint_date, time_slot, pet_name, pet_type, contact_name, contact_phone, amount, status, remark, create_time) VALUES
('AP202612050001', 1, 1, 1, 1, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '14:00-15:00', '奶糖', '英短', '林小满', '13800138000', 128.00, 1, '猫咪有点怕吹风机，请轻一点', DATE_ADD(NOW(), INTERVAL -1 DAY)),
('AP202611300002', 1, 4, 1, 2, DATE_ADD(CURDATE(), INTERVAL -2 DAY), '10:00-11:30', '布丁', '柯基', '林小满', '13800138000', 399.00, 2, '', DATE_ADD(NOW(), INTERVAL -5 DAY));

INSERT INTO pet_points_log (user_id, points, type, remark, create_time) VALUES
(1, 100, 'SIGN', '每日签到', DATE_ADD(NOW(), INTERVAL -1 DAY)),
(1, 1790, 'ORDER', '订单 PS202612040001 消费奖励', DATE_ADD(NOW(), INTERVAL -2 HOUR)),
(1, 20, 'REVIEW', '发表商品评价', DATE_ADD(NOW(), INTERVAL -4 DAY));

INSERT INTO pet_member_level (level, name, min_growth, discount, icon, benefits) VALUES
(1, '普通会员', 0, 1.00, '🐾', '生日礼包、积分兑换'),
(2, '银卡会员', 1000, 0.98, '🥈', '98 折、每月免运费券'),
(3, '金卡会员', 5000, 0.95, '🥇', '95 折、专属客服、优先发货'),
(4, '钻石会员', 20000, 0.90, '💎', '9 折、专属活动、生日双倍积分');

INSERT INTO ai_knowledge (category, question, content, keywords, status) VALUES
('物流', '多久发货？', '现货商品在付款后 24 小时内发出，预售商品以商品详情页标注时间为准。默认合作快递为顺丰、京东物流，偏远地区可能转邮政。', '发货,多久,物流,快递', 1),
('物流', '怎么查询物流？', '进入「我的订单」- 选择对应订单 - 点击「查看物流」，即可看到完整物流节点。已发货订单也会通过小程序订阅消息推送。', '物流,查询,快递,轨迹', 1),
('售后', '支持七天无理由退货吗？', '商品签收后 7 天内，在未拆封、不影响二次销售的情况下支持无理由退货。食品、贴身用品、定制商品等特殊品类不支持。', '退货,七天,无理由,退款', 1),
('售后', '退款多久到账？', '商家确认退款后，款项原路返回，微信支付通常 1-3 个工作日到账，银行卡 1-7 个工作日，具体以支付渠道为准。', '退款,到账,多久', 1),
('商品', '幼猫应该吃什么猫粮？', '1-12 月龄幼猫建议选择高蛋白、易消化的幼猫专用粮，例如皇家 K36。换粮请遵循 7 日过渡法，每日逐步增加新粮比例。', '幼猫,猫粮,吃什么,换粮', 1),
('商品', '无谷猫粮一定更好吗？', '不一定。是否无谷取决于猫咪是否对谷物过敏。无谷粮通常动物蛋白比例更高，但价格也更高；健康猫咪选择营养均衡的常规粮即可。', '无谷,猫粮,过敏,谷物', 1),
('服务', '怎么预约洗护？', '进入「服务」页选择洗护项目，选择门店、日期与时段，填写宠物信息后提交即可。到店前 2 小时可免费取消。', '预约,洗护,美容,取消', 1),
('服务', '寄养需要准备什么？', '请携带疫苗本、常用粮食与牵引绳。寄养前需确认近一年疫苗齐全，如有慢性病请提前告知寄养管家。', '寄养,准备,疫苗', 1),
('会员', '积分怎么获得和使用？', '消费 1 元得 10 积分，每日签到得 5 积分，评价再得 20 积分。100 积分可抵 1 元，单笔订单最多抵扣订单金额的 30%。', '积分,抵扣,签到,会员', 1),
('支付', '支持哪些支付方式？', '小程序支持微信支付，Web 商城支持微信扫码与支付宝。企业采购可联系客服申请对公转账。', '支付,微信,支付宝,对公', 1),
('宠物健康', '猫咪软便怎么办？', '偶尔软便可先观察，适当减少喂食量并补充益生菌；若持续 2 天以上、伴随呕吐或精神萎靡，请及时就医。', '软便,拉稀,益生菌,健康', 1),
('宠物健康', '狗狗多久驱虫一次？', '建议体内驱虫每 3 个月一次，体外驱虫每月一次；经常外出的狗狗可适当增加频率，具体请遵医嘱。', '驱虫,狗狗,体外,体内', 1);

INSERT INTO ai_prompt_template (scene, name, content, version, status) VALUES
('chat', '智能客服系统提示词', '你是「宠爱之家」宠物商城的智能客服，语气专业、友好、简洁。请优先依据提供的知识库内容回答；涉及医疗诊断时提示用户及时就医；无法回答时引导用户转人工客服。', 'v1.0', 1),
('copywriting', '商品文案生成', '你是资深宠物电商文案专家。请根据商品参数生成 3 条不同风格的卖点文案，每条不超过 60 字，不得使用极限词。', 'v1.0', 1),
('recommend', '个性化推荐解释', '根据用户画像与候选商品，生成一句 30 字以内的推荐理由，突出商品与宠物的匹配度。', 'v1.0', 1);

-- AI 对话日志（用于管理端展示）
INSERT INTO ai_chat_log (user_id, session_id, question, answer, source, tokens, cost, create_time) VALUES
(1, 'demo-session-1', '幼猫吃什么猫粮比较好？', '1-12 月龄幼猫建议选择高蛋白、易消化的幼猫专用粮，例如皇家 K36。换粮请遵循 7 日过渡法。', 'knowledge', 128, 0.0006, DATE_ADD(NOW(), INTERVAL -5 HOUR)),
(1, 'demo-session-2', '我的订单什么时候发货？', '现货商品付款后 24 小时内发出，您可以在「我的订单」中查看物流进度。', 'knowledge', 96, 0.0004, DATE_ADD(NOW(), INTERVAL -3 HOUR));


SET FOREIGN_KEY_CHECKS = 1;

-- =====================================================================
-- 初始化完成：27 张业务/系统表 + 11 张生产扩展表，共 38 张表
-- =====================================================================
