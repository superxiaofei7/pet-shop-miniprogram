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
(1, '新人无门槛券', 1, 0.00, 10.00, 10000, 328, DATEADD('DAY', -30, CURRENT_TIMESTAMP), DATEADD('DAY', 60, CURRENT_TIMESTAMP), 1, '新用户专享，全场无门槛立减 10 元'),
(2, '满 199 减 30', 1, 199.00, 30.00, 5000, 1206, DATEADD('DAY', -20, CURRENT_TIMESTAMP), DATEADD('DAY', 40, CURRENT_TIMESTAMP), 1, '全场商品满 199 元可用'),
(3, '满 499 减 80', 1, 499.00, 80.00, 2000, 486, DATEADD('DAY', -20, CURRENT_TIMESTAMP), DATEADD('DAY', 40, CURRENT_TIMESTAMP), 1, '全场商品满 499 元可用');

INSERT INTO pet_user_coupon (id, user_id, template_id, status, receive_time, expire_time) VALUES
(1, 1, 1, 0, DATEADD('DAY', -3, CURRENT_TIMESTAMP), DATEADD('DAY', 27, CURRENT_TIMESTAMP)),
(2, 1, 2, 0, DATEADD('DAY', -2, CURRENT_TIMESTAMP), DATEADD('DAY', 28, CURRENT_TIMESTAMP)),
(3, 1, 3, 1, DATEADD('DAY', -10, CURRENT_TIMESTAMP), DATEADD('DAY', 20, CURRENT_TIMESTAMP));

INSERT INTO pet_order (id, order_no, user_id, total_amount, pay_amount, freight, discount_amount, coupon_id, points_used, points_amount, status, pay_type, transaction_id, receiver_name, receiver_phone, receiver_address, remark, pay_time, ship_time, receive_time, create_time, update_time) VALUES
(1, 'PS202612040001', 1, 189.00, 179.00, 0.00, 10.00, 1, 0, 0.00, 2, 1, 'MOCK202612040001', '林小满', '13800138000', '上海市静安区南京西路 1266 号 8 栋 1202 室', '请放门口快递柜', DATEADD('HOUR', -2, CURRENT_TIMESTAMP), NULL, NULL, DATEADD('HOUR', -3, CURRENT_TIMESTAMP), DATEADD('HOUR', -2, CURRENT_TIMESTAMP)),
(2, 'PS202612030002', 1, 568.00, 538.00, 0.00, 30.00, 2, 0, 0.00, 3, 1, 'MOCK202612030002', '林小满', '13800138000', '上海市静安区南京西路 1266 号 8 栋 1202 室', '', DATEADD('DAY', -2, CURRENT_TIMESTAMP), DATEADD('DAY', -1, CURRENT_TIMESTAMP), NULL, DATEADD('DAY', -2, CURRENT_TIMESTAMP), DATEADD('DAY', -1, CURRENT_TIMESTAMP)),
(3, 'PS202612020003', 1, 299.00, 299.00, 0.00, 0.00, NULL, 0, 0.00, 4, 1, 'MOCK202612020003', '林小满', '13800138000', '上海市浦东新区世纪大道 100 号 3 栋 501 室', '', DATEADD('DAY', -3, CURRENT_TIMESTAMP), DATEADD('DAY', -3, CURRENT_TIMESTAMP), DATEADD('DAY', -2, CURRENT_TIMESTAMP), DATEADD('DAY', -3, CURRENT_TIMESTAMP), DATEADD('DAY', -2, CURRENT_TIMESTAMP)),
(4, 'PS202611280004', 1, 159.00, 159.00, 0.00, 0.00, NULL, 0, 0.00, 5, 1, 'MOCK202611280004', '林小满', '13800138000', '上海市静安区南京西路 1266 号 8 栋 1202 室', '', DATEADD('DAY', -6, CURRENT_TIMESTAMP), DATEADD('DAY', -6, CURRENT_TIMESTAMP), DATEADD('DAY', -5, CURRENT_TIMESTAMP), DATEADD('DAY', -6, CURRENT_TIMESTAMP), DATEADD('DAY', -5, CURRENT_TIMESTAMP)),
(5, 'PS202612040005', 1, 49.90, 49.90, 0.00, 0.00, NULL, 0, 0.00, 1, NULL, NULL, '林小满', '13800138000', '上海市静安区南京西路 1266 号 8 栋 1202 室', '', NULL, NULL, NULL, DATEADD('MINUTE', -8, CURRENT_TIMESTAMP), DATEADD('MINUTE', -8, CURRENT_TIMESTAMP)),
(6, 'PS202612010006', 1, 69.00, 69.00, 0.00, 0.00, NULL, 0, 0.00, 6, NULL, NULL, '林小满', '13800138000', '上海市静安区南京西路 1266 号 8 栋 1202 室', '', NULL, NULL, NULL, DATEADD('DAY', -3, CURRENT_TIMESTAMP), DATEADD('DAY', -3, CURRENT_TIMESTAMP));

INSERT INTO pet_order_item (order_id, product_id, sku_id, product_name, product_image, sku_name, price, quantity, total_amount) VALUES
(1, 1, 1, '皇家 幼猫粮 K36 2kg', '/images/products/p1.svg', '2kg 单袋', 189.00, 1, 189.00),
(2, 2, 3, '渴望 无谷鸡肉猫粮 5.4kg', '/images/products/p2.svg', '5.4kg 单袋', 568.00, 1, 568.00),
(3, 9, 14, '小佩 智能饮水机 2 代', '/images/products/p9.svg', '2L 标准版', 299.00, 1, 299.00),
(4, 5, 9, '麦富迪 冻干双拼狗粮 5kg', '/images/products/p5.svg', '5kg 单袋', 159.00, 1, 159.00),
(5, 6, 11, '猫条零食大礼包 60支', '/images/products/p6.svg', '60 支混合装', 49.90, 1, 49.90),
(6, 7, 12, '冻干鸡胸肉宠物零食 500g', '/images/products/p7.svg', '500g 袋装', 69.00, 1, 69.00);

INSERT INTO pet_order_log (order_id, action, operator, remark, create_time) VALUES
(1, 'CREATE', '用户', '提交订单', DATEADD('HOUR', -3, CURRENT_TIMESTAMP)),
(1, 'PAY', '用户', '支付成功', DATEADD('HOUR', -2, CURRENT_TIMESTAMP)),
(2, 'CREATE', '用户', '提交订单', DATEADD('DAY', -2, CURRENT_TIMESTAMP)),
(2, 'PAY', '用户', '支付成功', DATEADD('DAY', -2, CURRENT_TIMESTAMP)),
(2, 'SHIP', '管理员', '顺丰速运 SF1234567890', DATEADD('DAY', -1, CURRENT_TIMESTAMP)),
(3, 'CREATE', '用户', '提交订单', DATEADD('DAY', -3, CURRENT_TIMESTAMP)),
(3, 'PAY', '用户', '支付成功', DATEADD('DAY', -3, CURRENT_TIMESTAMP)),
(3, 'SHIP', '管理员', '京东物流 JD9876543210', DATEADD('DAY', -3, CURRENT_TIMESTAMP)),
(3, 'CONFIRM', '用户', '确认收货', DATEADD('DAY', -2, CURRENT_TIMESTAMP)),
(4, 'CREATE', '用户', '提交订单', DATEADD('DAY', -6, CURRENT_TIMESTAMP)),
(4, 'PAY', '用户', '支付成功', DATEADD('DAY', -6, CURRENT_TIMESTAMP)),
(4, 'SHIP', '管理员', '中通快递 ZT5566778899', DATEADD('DAY', -6, CURRENT_TIMESTAMP)),
(4, 'CONFIRM', '用户', '确认收货', DATEADD('DAY', -5, CURRENT_TIMESTAMP));

INSERT INTO pet_payment (payment_no, order_id, order_no, user_id, amount, pay_type, status, transaction_id, pay_time, create_time) VALUES
('PAY202612040001', 1, 'PS202612040001', 1, 179.00, 1, 1, 'MOCK202612040001', DATEADD('HOUR', -2, CURRENT_TIMESTAMP), DATEADD('HOUR', -2, CURRENT_TIMESTAMP)),
('PAY202612030002', 2, 'PS202612030002', 1, 538.00, 1, 1, 'MOCK202612030002', DATEADD('DAY', -2, CURRENT_TIMESTAMP), DATEADD('DAY', -2, CURRENT_TIMESTAMP)),
('PAY202612020003', 3, 'PS202612020003', 1, 299.00, 1, 1, 'MOCK202612020003', DATEADD('DAY', -3, CURRENT_TIMESTAMP), DATEADD('DAY', -3, CURRENT_TIMESTAMP)),
('PAY202611280004', 4, 'PS202611280004', 1, 159.00, 1, 1, 'MOCK202611280004', DATEADD('DAY', -6, CURRENT_TIMESTAMP), DATEADD('DAY', -6, CURRENT_TIMESTAMP));

INSERT INTO pet_shipment (order_id, company, tracking_no, status, traces, shipped_time) VALUES
(2, '顺丰速运', 'SF1234567890', 1,
 '[{"time":"2026-12-03 18:20","desc":"快件已到达上海静安集散中心"},{"time":"2026-12-03 11:05","desc":"顺丰速运 已收取快件"},{"time":"2026-12-03 10:30","desc":"商家已发货"}]',
 DATEADD('DAY', -1, CURRENT_TIMESTAMP)),
(3, '京东物流', 'JD9876543210', 2,
 '[{"time":"2026-12-02 09:40","desc":"您的订单已签收，感谢使用京东物流"},{"time":"2026-12-02 08:10","desc":"配送员正在为您派送"},{"time":"2026-12-02 06:30","desc":"快件已到达上海浦东营业部"}]',
 DATEADD('DAY', -3, CURRENT_TIMESTAMP)),
(4, '中通快递', 'ZT5566778899', 2,
 '[{"time":"2026-11-29 15:10","desc":"快件已签收"},{"time":"2026-11-29 09:00","desc":"快件正在派送中"}]',
 DATEADD('DAY', -6, CURRENT_TIMESTAMP));

INSERT INTO pet_review (user_id, order_id, order_item_id, product_id, rating, content, images, anonymous, reply, status, create_time) VALUES
(1, 4, 4, 5, 5, '狗子很爱吃，冻干块很大，吃完毛色都亮了。', '', 0, '感谢您的认可，祝毛孩子健康成长～', 1, DATEADD('DAY', -4, CURRENT_TIMESTAMP)),
(1, 3, 3, 9, 5, '饮水机声音很小，APP 提醒很实用，猫咪很快就适应了。', '', 0, '', 1, DATEADD('DAY', -1, CURRENT_TIMESTAMP)),
(1, NULL, NULL, 1, 5, '幼猫吃了两个月，便便成型，毛发也顺滑。', '', 1, '', 1, DATEADD('DAY', -12, CURRENT_TIMESTAMP)),
(1, NULL, NULL, 8, 4, '逗猫棒质量不错，羽毛替换头很受主子欢迎。', '', 0, '', 1, DATEADD('DAY', -9, CURRENT_TIMESTAMP)),
(1, NULL, NULL, 6, 5, '猫条含水量足，家里两只猫都抢着吃。', '', 0, '', 1, DATEADD('DAY', -7, CURRENT_TIMESTAMP));

INSERT INTO pet_appointment (appointment_no, user_id, service_id, store_id, staff_id, appoint_date, time_slot, pet_name, pet_type, contact_name, contact_phone, amount, status, remark, create_time) VALUES
('AP202612050001', 1, 1, 1, 1, DATEADD('DAY', 2, CURRENT_DATE), '14:00-15:00', '奶糖', '英短', '林小满', '13800138000', 128.00, 1, '猫咪有点怕吹风机，请轻一点', DATEADD('DAY', -1, CURRENT_TIMESTAMP)),
('AP202611300002', 1, 4, 1, 2, DATEADD('DAY', -2, CURRENT_DATE), '10:00-11:30', '布丁', '柯基', '林小满', '13800138000', 399.00, 2, '', DATEADD('DAY', -5, CURRENT_TIMESTAMP));

INSERT INTO pet_points_log (user_id, points, type, remark, create_time) VALUES
(1, 100, 'SIGN', '每日签到', DATEADD('DAY', -1, CURRENT_TIMESTAMP)),
(1, 1790, 'ORDER', '订单 PS202612040001 消费奖励', DATEADD('HOUR', -2, CURRENT_TIMESTAMP)),
(1, 20, 'REVIEW', '发表商品评价', DATEADD('DAY', -4, CURRENT_TIMESTAMP));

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
(1, 'demo-session-1', '幼猫吃什么猫粮比较好？', '1-12 月龄幼猫建议选择高蛋白、易消化的幼猫专用粮，例如皇家 K36。换粮请遵循 7 日过渡法。', 'knowledge', 128, 0.0006, DATEADD('HOUR', -5, CURRENT_TIMESTAMP)),
(1, 'demo-session-2', '我的订单什么时候发货？', '现货商品付款后 24 小时内发出，您可以在「我的订单」中查看物流进度。', 'knowledge', 96, 0.0004, DATEADD('HOUR', -3, CURRENT_TIMESTAMP));
