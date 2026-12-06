-- =====================================================================
-- 宠物商城 H2 开发库结构（MySQL 兼容模式）
-- 生产环境请使用 sql/pet_shop.sql（MySQL 8.0）
-- =====================================================================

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
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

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
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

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
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS pet_brand;
CREATE TABLE pet_brand (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    logo VARCHAR(500),
    description VARCHAR(500),
    sort_order INT DEFAULT 0,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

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
    detail CLOB,
    ai_summary VARCHAR(1000),
    tags VARCHAR(200),
    sort_order INT DEFAULT 0,
    deleted TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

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
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS pet_product_image;
CREATE TABLE pet_product_image (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    url VARCHAR(500) NOT NULL,
    type TINYINT DEFAULT 1,
    sort_order INT DEFAULT 0
);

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
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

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
    description CLOB,
    store_id BIGINT,
    sales INT DEFAULT 0,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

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
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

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
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS pet_cart;
CREATE TABLE pet_cart (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    sku_id BIGINT,
    quantity INT DEFAULT 1,
    checked TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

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
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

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
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS pet_user_coupon;
CREATE TABLE pet_user_coupon (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    template_id BIGINT NOT NULL,
    status TINYINT DEFAULT 0,
    receive_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    use_time DATETIME,
    expire_time DATETIME
);

DROP TABLE IF EXISTS pet_order;
CREATE TABLE pet_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(64) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    store_id BIGINT,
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
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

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
);

DROP TABLE IF EXISTS pet_order_log;
CREATE TABLE pet_order_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    action VARCHAR(50),
    operator VARCHAR(50),
    remark VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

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
);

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
);

DROP TABLE IF EXISTS pet_shipment;
CREATE TABLE pet_shipment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    company VARCHAR(50),
    tracking_no VARCHAR(64),
    status TINYINT DEFAULT 1,
    traces CLOB,
    shipped_time DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS pet_points_log;
CREATE TABLE pet_points_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    points INT NOT NULL,
    type VARCHAR(30),
    remark VARCHAR(200),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS pet_member_level;
CREATE TABLE pet_member_level (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    level INT NOT NULL,
    name VARCHAR(30),
    min_growth INT,
    discount DECIMAL(4, 2),
    icon VARCHAR(100),
    benefits VARCHAR(500)
);

DROP TABLE IF EXISTS ai_knowledge;
CREATE TABLE ai_knowledge (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category VARCHAR(50),
    question VARCHAR(300),
    content CLOB,
    keywords VARCHAR(300),
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS ai_chat_log;
CREATE TABLE ai_chat_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    session_id VARCHAR(64),
    question VARCHAR(1000),
    answer CLOB,
    source VARCHAR(30),
    tokens INT DEFAULT 0,
    cost DECIMAL(10, 4) DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

DROP TABLE IF EXISTS ai_cost_stat;
CREATE TABLE ai_cost_stat (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    stat_date DATE NOT NULL,
    scene VARCHAR(50) NOT NULL,
    calls INT DEFAULT 0,
    prompt_tokens INT DEFAULT 0,
    completion_tokens INT DEFAULT 0,
    cost DECIMAL(12, 4) DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_ai_cost_stat_date_scene UNIQUE (stat_date, scene)
);

DROP TABLE IF EXISTS ai_prompt_template;
CREATE TABLE ai_prompt_template (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    scene VARCHAR(50),
    name VARCHAR(100),
    content CLOB,
    version VARCHAR(20),
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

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
);

CREATE INDEX idx_product_store_id ON pet_product (store_id);
CREATE INDEX idx_order_store_id ON pet_order (store_id);
CREATE INDEX idx_appointment_store_status ON pet_appointment (store_id, status);
