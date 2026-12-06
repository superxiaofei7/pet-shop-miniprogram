"""Build sql/pet_shop.sql (MySQL 8.0) from the H2 development schema/seed.

The H2 schema intentionally mirrors the MySQL model, so we transform the small
dialect differences and append the production-only tables (RBAC, aftersale,
marketing activities, invoice, AI cost statistics).
"""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SCHEMA = ROOT / "backend" / "src" / "main" / "resources" / "db" / "h2" / "schema.sql"
DATA = ROOT / "backend" / "src" / "main" / "resources" / "db" / "h2" / "data.sql"
TARGET = ROOT / "sql" / "pet_shop.sql"
TARGET.parent.mkdir(parents=True, exist_ok=True)

TABLE_COMMENTS = {
    "sys_user": "用户表",
    "sys_admin": "管理员表",
    "pet_category": "商品分类表",
    "pet_brand": "品牌表",
    "pet_product": "商品表",
    "pet_product_sku": "商品 SKU 表",
    "pet_product_image": "商品图片表",
    "pet_store": "门店表",
    "pet_service": "服务项目表",
    "pet_staff": "服务人员表",
    "pet_appointment": "服务预约表",
    "pet_cart": "购物车表",
    "pet_address": "收货地址表",
    "pet_coupon_template": "优惠券模板表",
    "pet_user_coupon": "用户优惠券表",
    "pet_order": "订单表",
    "pet_order_item": "订单明细表",
    "pet_order_log": "订单操作日志表",
    "pet_payment": "支付流水表",
    "pet_review": "评价表",
    "pet_shipment": "发货物流表",
    "pet_points_log": "积分流水表",
    "pet_member_level": "会员等级配置表",
    "ai_knowledge": "AI 知识库表",
    "ai_chat_log": "AI 对话日志表",
    "ai_prompt_template": "AI Prompt 模板表",
    "sys_oper_log": "后台操作日志表",
}

EXTRA_TABLES = """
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
"""

EXTRA_INDEXES = """
-- 高频查询索引（与《建设方案》4.3.4 设计规范一致）
CREATE INDEX idx_product_category ON pet_product (category_id);
CREATE INDEX idx_product_status_sales ON pet_product (status, sales);
CREATE INDEX idx_product_brand ON pet_product (brand_id);
CREATE INDEX idx_order_user ON pet_order (user_id);
CREATE INDEX idx_order_status ON pet_order (status);
CREATE INDEX idx_order_create_time ON pet_order (create_time);
CREATE INDEX idx_cart_user ON pet_cart (user_id);
CREATE INDEX idx_address_user ON pet_address (user_id);
CREATE INDEX idx_appointment_user ON pet_appointment (user_id);
CREATE INDEX idx_appointment_date ON pet_appointment (appoint_date);
CREATE INDEX idx_knowledge_category ON ai_knowledge (category);
CREATE INDEX idx_chat_user ON ai_chat_log (user_id);
"""

USERS = """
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
"""


def mysql_schema(text: str) -> str:
    text = text.split("-- =====================================================================", 2)[-1]
    text = text.replace("CLOB", "LONGTEXT")

    def add_options(match):
        name = match.group(1)
        body = match.group(0)
        comment = TABLE_COMMENTS.get(name)
        suffix = "ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci"
        if comment:
            suffix += f" COMMENT='{comment}'"
        return body[:-2] + ")\n    " + suffix + ";"

    text = re.sub(r"CREATE TABLE (\w+) \(.*?\n\);", add_options, text, flags=re.S)

    # Add ON UPDATE for update_time audit columns
    text = text.replace(
        "update_time DATETIME DEFAULT CURRENT_TIMESTAMP\n",
        "update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP\n",
    )
    return text


def mysql_data(text: str) -> str:
    def repl(match):
        unit, amount, base = match.group(1), int(match.group(2)), match.group(3)
        base_sql = "CURDATE()" if base == "CURRENT_DATE" else "NOW()"
        return f"DATE_ADD({base_sql}, INTERVAL {amount} {unit})"

    text = re.sub(r"DATEADD\('(DAY|HOUR|MINUTE)', (-?\d+), (CURRENT_TIMESTAMP|CURRENT_DATE)\)", repl, text)
    return text


def main():
    schema = mysql_schema(SCHEMA.read_text(encoding="utf-8"))
    data = mysql_data(DATA.read_text(encoding="utf-8"))

    header = """-- =====================================================================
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

"""
    footer = """

SET FOREIGN_KEY_CHECKS = 1;

-- =====================================================================
-- 初始化完成：27 张业务/系统表 + 11 张生产扩展表，共 38 张表
-- =====================================================================
"""
    sql = header + schema + "\n" + EXTRA_TABLES + "\n" + EXTRA_INDEXES + "\n"
    sql += "\n-- =====================================================================\n-- 初始化数据\n-- =====================================================================\n\n"
    sql += USERS + "\n" + data + footer
    TARGET.write_text(sql, encoding="utf-8")
    print(f"wrote {TARGET} ({len(sql)} chars)")


if __name__ == "__main__":
    main()
