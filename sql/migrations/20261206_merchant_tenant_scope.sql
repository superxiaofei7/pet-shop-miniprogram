-- Apply only to an existing MySQL database created before merchant store scoping.
-- New installations already receive these columns and indexes from sql/pet_shop.sql.
ALTER TABLE sys_admin ADD COLUMN store_id BIGINT NULL COMMENT 'MERCHANT账号绑定的门店';
ALTER TABLE pet_product ADD COLUMN store_id BIGINT NULL COMMENT '商品所属门店；NULL为平台商品';
ALTER TABLE pet_order ADD COLUMN store_id BIGINT NULL COMMENT '订单所属门店；NULL为平台订单';

CREATE INDEX idx_product_store_id ON pet_product (store_id);
CREATE INDEX idx_order_store_id ON pet_order (store_id);
CREATE INDEX idx_appointment_store_status ON pet_appointment (store_id, status);
