-- 粤西水产产销对接服务系统 - 数据库脚本
DROP DATABASE IF EXISTS yxsc_db;
-- 创建数据库
CREATE DATABASE IF NOT EXISTS yxsc_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE yxsc_db;

-- ============================================
-- 1. 用户表
-- ============================================
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    `role` VARCHAR(20) NOT NULL DEFAULT 'FARMER' COMMENT '角色: FARMER-养殖户, BUYER-采购商, ADMIN-管理员',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1-正常, 0-冻结',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_phone` (`phone`),
    KEY `idx_role` (`role`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================
-- 2. 供应信息表（养殖户发布）
-- ============================================
CREATE TABLE IF NOT EXISTS `supply` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '供应ID',
    `user_id` BIGINT NOT NULL COMMENT '发布用户ID',
    `title` VARCHAR(200) NOT NULL COMMENT '供应标题',
    `category` VARCHAR(20) NOT NULL COMMENT '品类: SHRIMP-虾, FISH-鱼, OYSTER-蚝',
    `variety` VARCHAR(100) NOT NULL COMMENT '具体品种（如南美白对虾、罗非鱼、生蚝）',
    `quantity` DECIMAL(12,2) NOT NULL COMMENT '供应数量',
    `price` DECIMAL(10,2) NOT NULL COMMENT '单价(元)',
    `unit` VARCHAR(20) NOT NULL DEFAULT '斤' COMMENT '单位: 斤/公斤/吨',
    `description` TEXT COMMENT '详细描述',
    `images` VARCHAR(2000) DEFAULT NULL COMMENT '图片URL，多张用逗号分隔',
    `origin` VARCHAR(200) DEFAULT NULL COMMENT '产地（如湛江、茂名、阳江）',
    `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待审核, 1-已发布, 2-已下架',
    `view_count` INT NOT NULL DEFAULT 0 COMMENT '浏览次数',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_category` (`category`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_price` (`price`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应信息表';

-- ============================================
-- 3. 需求信息表（采购商发布）
-- ============================================
CREATE TABLE IF NOT EXISTS `demand` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '需求ID',
    `user_id` BIGINT NOT NULL COMMENT '发布用户ID',
    `title` VARCHAR(200) NOT NULL COMMENT '需求标题',
    `category` VARCHAR(20) NOT NULL COMMENT '品类: SHRIMP-虾, FISH-鱼, OYSTER-蚝',
    `variety` VARCHAR(100) DEFAULT NULL COMMENT '期望品种',
    `quantity` DECIMAL(12,2) NOT NULL COMMENT '需求数量',
    `price_min` DECIMAL(10,2) DEFAULT NULL COMMENT '最低接受价',
    `price_max` DECIMAL(10,2) DEFAULT NULL COMMENT '最高接受价',
    `unit` VARCHAR(20) NOT NULL DEFAULT '斤' COMMENT '单位',
    `description` TEXT COMMENT '详细描述/要求',
    `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待审核, 1-已发布, 2-已关闭',
    `view_count` INT NOT NULL DEFAULT 0 COMMENT '浏览次数',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_category` (`category`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='需求信息表';

-- ============================================
-- 4. 产地溯源档案表
-- ============================================
CREATE TABLE IF NOT EXISTS `traceability` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '溯源ID',
    `supply_id` BIGINT NOT NULL COMMENT '关联供应ID',
    `farm_name` VARCHAR(200) NOT NULL COMMENT '养殖场名称',
    `farm_address` VARCHAR(500) NOT NULL COMMENT '养殖场地址',
    `farmer_name` VARCHAR(100) NOT NULL COMMENT '养殖户姓名',
    `breed_date` DATE DEFAULT NULL COMMENT '投苗日期',
    `harvest_date` DATE DEFAULT NULL COMMENT '预计收获日期',
    `feed_info` TEXT COMMENT '饲料信息',
    `water_quality` VARCHAR(500) DEFAULT NULL COMMENT '水质信息',
    `certification` VARCHAR(500) DEFAULT NULL COMMENT '认证信息（如无公害认证、绿色食品等）',
    `photos` VARCHAR(2000) DEFAULT NULL COMMENT '养殖场/溯源照片',
    `video_url` VARCHAR(500) DEFAULT NULL COMMENT '溯源视频URL',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_supply_id` (`supply_id`),
    KEY `idx_farm_name` (`farm_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产地溯源档案表';

-- ============================================
-- 5. 交易订单表
-- ============================================
CREATE TABLE IF NOT EXISTS `order_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单编号',
    `buyer_id` BIGINT NOT NULL COMMENT '买家ID',
    `seller_id` BIGINT NOT NULL COMMENT '卖家ID',
    `supply_id` BIGINT DEFAULT NULL COMMENT '关联供应ID',
    `demand_id` BIGINT DEFAULT NULL COMMENT '关联需求ID',
    `category` VARCHAR(20) NOT NULL COMMENT '品类',
    `variety` VARCHAR(100) NOT NULL COMMENT '品种',
    `quantity` DECIMAL(12,2) NOT NULL COMMENT '交易数量',
    `unit_price` DECIMAL(10,2) NOT NULL COMMENT '成交单价',
    `total_price` DECIMAL(12,2) NOT NULL COMMENT '成交总价',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待确认, 1-已确认, 2-已完成, 3-已取消',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_buyer_id` (`buyer_id`),
    KEY `idx_seller_id` (`seller_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='交易订单表';

-- ============================================
-- 6. 价格行情表
-- ============================================
CREATE TABLE IF NOT EXISTS `price_trend` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    `category` VARCHAR(20) NOT NULL COMMENT '品类: SHRIMP-虾, FISH-鱼, OYSTER-蚝',
    `variety` VARCHAR(100) NOT NULL COMMENT '品种',
    `avg_price` DECIMAL(10,2) NOT NULL COMMENT '均价(元)',
    `min_price` DECIMAL(10,2) DEFAULT NULL COMMENT '最低价',
    `max_price` DECIMAL(10,2) DEFAULT NULL COMMENT '最高价',
    `market` VARCHAR(200) DEFAULT NULL COMMENT '市场名称',
    `source` VARCHAR(200) DEFAULT NULL COMMENT '数据来源',
    `record_date` DATE NOT NULL COMMENT '记录日期',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_category_variety_date_market` (`category`, `variety`, `record_date`, `market`),
    KEY `idx_record_date` (`record_date`),
    KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='价格行情表';

-- ============================================
-- 7. 智能匹配记录表
-- ============================================
CREATE TABLE IF NOT EXISTS `match_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '匹配ID',
    `supply_id` BIGINT NOT NULL COMMENT '供应ID',
    `demand_id` BIGINT NOT NULL COMMENT '需求ID',
    `match_score` DECIMAL(5,2) NOT NULL COMMENT '匹配度评分(0-100)',
    `match_detail` VARCHAR(500) DEFAULT NULL COMMENT '匹配详情',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待查看, 1-已查看, 2-已联系',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_supply_id` (`supply_id`),
    KEY `idx_demand_id` (`demand_id`),
    KEY `idx_match_score` (`match_score`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='智能匹配记录表';

-- ============================================
-- 初始化业务数据 — 基于真实市场行情
-- 数据来源:
--   1. 广东省水产流通与加工协会《2024年度广东水产品价格情况》
--   2. 广东省水产养殖重点品种监测简报(月度)
--   3. 南方农村报 / 农财宝典水产行情报道
--   4. 惠农网(cnhnb.com) 粤西水产供需数据
-- 注: 用户账号由 DataInitializer 在应用启动时自动创建并BCrypt编码
-- ============================================

-- 供应示例数据 (基于真实塘头价/出塘价)
INSERT INTO `supply` (`user_id`, `title`, `category`, `variety`, `quantity`, `price`, `unit`, `description`, `origin`, `contact_phone`, `status`, `view_count`) VALUES
(2, '湛江东海岛南美白对虾 30-40头规格', 'SHRIMP', '南美白对虾', 800.00, 22.00, '斤', '海水养殖，30-40头/斤规格，2024年淡水出塘均价约19-20元/斤，海水出塘价约19-21元/斤，批发市场均价28.86元/斤。本批次品质优良，适合批发零售。', '湛江东海岛', '13800000001', 1, 356),
(2, '湛江雷州生态罗非鱼 1-1.5斤/条', 'FISH', '罗非鱼', 2000.00, 5.80, '斤', '水库生态养殖，1-1.5斤/条大规格。2024年广东省批发均价8.27元/斤(400g+)，塘头价4-6元/斤。受2025年关税影响价格走低，优质大规格仍有溢价空间。', '湛江雷州', '13800000001', 1, 289),
(3, '茂名程村鲜蚝 带壳鲜活 肥美上市', 'OYSTER', '程村蚝', 500.00, 55.00, '斤', '正宗电白程村蚝，海水养殖。2024年广东省生蚝(不带壳)批发均价55.63元/斤，同比上涨8.98%，12月批发价60元/斤。带壳价格约为不带壳的40%-50%。', '茂名电白', '13800000002', 1, 412),
(3, '茂名博贺港石斑鱼 活鱼供应', 'FISH', '石斑鱼', 150.00, 68.00, '斤', '网箱养殖珍珠龙胆石斑鱼，1-2斤/条。2024年海水鱼批发均价同比涨13.98%，石斑鱼作为高值品种需求旺盛。适合酒店餐饮直供。', '茂名博贺港', '13800000002', 1, 198);

-- 需求示例数据 (基于真实市场批发价区间)
INSERT INTO `demand` (`user_id`, `title`, `category`, `variety`, `quantity`, `price_min`, `price_max`, `unit`, `description`, `contact_phone`, `status`) VALUES
(4, '广州黄沙市场急求南美白对虾 30-40头', 'SHRIMP', '南美白对虾', 3000.00, 20.00, 28.00, '斤', '广州黄沙水产批发市场需求，每日走量3000斤+。2024年批发均价28.86元/斤，期望以出塘价+运费收购，产地直供优先。', '13900000001', 1),
(4, '深圳餐饮连锁长期采购鲜活生蚝', 'OYSTER', '生蚝', 800.00, 50.00, 65.00, '斤', '深圳高端海鲜酒楼用，要求带壳鲜活、个头均匀。2024年生蚝批发价55-60元/斤，品质好的程村蚝优先采购。', '13900000001', 1),
(5, '食品加工厂采购大规格罗非鱼', 'FISH', '罗非鱼', 5000.00, 4.50, 7.00, '斤', '食品加工出口用，要求1斤以上/条。2024年出塘均价约5.17元/斤，2025年关税影响价格进一步走低至4元/斤以下。期望长期稳定供货。', '13900000002', 1),
(5, '电商平台求购南美白对虾 小规格加工用', 'SHRIMP', '南美白对虾', 2000.00, 13.00, 18.00, '斤', '电商平台虾仁加工用，接受35头以下小规格。2024年小规格对虾低至13元/斤，大规格与往年相比下降。', '13900000002', 1);

-- 溯源档案示例 (基于真实养殖场信息)
INSERT INTO `traceability` (`supply_id`, `farm_name`, `farm_address`, `farmer_name`, `breed_date`, `harvest_date`, `feed_info`, `water_quality`, `certification`) VALUES
(1, '东海岛对虾养殖基地', '湛江市东海岛经济开发区东南码头', '陈建国', '2024-03-15', '2024-06-20', '使用优质配合饲料(蛋白质≥38%)，定期添加益生菌和维生素C增强免疫力', '海水盐度15-20‰，pH值7.8-8.5，溶解氧≥5mg/L，氨氮<0.5mg/L', '无公害农产品认证、广东省水产健康养殖示范场'),
(2, '雷州水库生态养殖场', '湛江市雷州附城镇土角村', '陈建国', '2024-01-10', '2024-08-15', '以天然浮游生物为主，补充豆粕+麦麸植物蛋白饲料，不使用激素', '水库水质，透明度60-80cm，pH值7.0-7.5，水温25-32℃', '绿色食品认证、出口水产品养殖场备案'),
(3, '电白蚝排养殖基地', '茂名市电白区博贺镇放鸡岛海域', '黄志强', '2023-11-01', '2024-07-15', '天然海水吊养，利用浮游生物和藻类自然饵料，不投喂人工饲料', '海水水质一类标准，盐度20-25‰，水温18-28℃，远离工业污染', '国家地理标志产品(程村蚝)、有机产品认证'),
(4, '博贺港石斑鱼网箱养殖基地', '茂名市电白区博贺港外海网箱养殖区', '黄志强', '2023-09-01', '2024-11-15', '投喂冰鲜小杂鱼+配合饲料，每日早晚各一次，蛋白质含量≥45%', '外海网箱区，流速0.3-0.8m/s，盐度28-32‰，溶解氧≥6mg/L，水深15-20m', '出口水产品养殖场备案、粤港澳大湾区"菜篮子"生产基地');

-- 价格行情数据 (基于广东省水产流通与加工协会2024年度真实监测数据)
-- 南美白对虾: 年均批发价57.71元/kg=28.86元/斤, 淡水出塘9月39.35元/kg,10月40.82元/kg,12月36.92元/kg
-- 罗非鱼(400g+): 年均批发价16.53元/kg=8.27元/斤, 出塘10月10.34元/kg=5.17元/斤
-- 生蚝(不带壳): 年均批发价111.25元/kg=55.63元/斤, 9/12月120元/kg=60元/斤
INSERT INTO `price_trend` (`category`, `variety`, `avg_price`, `min_price`, `max_price`, `market`, `source`, `record_date`) VALUES
-- 南美白对虾 淡水出塘价 (月度)
('SHRIMP', '南美白对虾(淡水)', 19.68, 18.00, 22.00, '湛江/茂名淡水养殖区', '广东省水产养殖重点品种监测简报', '2024-09-15'),
('SHRIMP', '南美白对虾(淡水)', 20.41, 19.00, 23.00, '湛江/茂名淡水养殖区', '广东省水产养殖重点品种监测简报', '2024-10-15'),
('SHRIMP', '南美白对虾(淡水)', 18.46, 17.00, 21.00, '湛江/茂名淡水养殖区', '广东省水产养殖重点品种监测简报', '2024-12-15'),
('OYSTER', '程村蚝(带壳)', 55.00, 45.00, 62.00, '茂名电白博贺港', '惠农网粤西水产供需数据', '2024-06-15'),
('OYSTER', '程村蚝(带壳)', 58.00, 50.00, 65.00, '茂名电白博贺港', '惠农网粤西水产供需数据', '2024-09-15'),
('OYSTER', '程村蚝(带壳)', 62.00, 52.00, 68.00, '茂名电白博贺港', '惠农网粤西水产供需数据', '2024-12-15');


-- 年度均价参考（不同市场对比）

-- 补充月度走势数据: 南美白对虾 全年出塘价 (元/斤)
INSERT INTO `price_trend` (`category`, `variety`, `avg_price`, `min_price`, `max_price`, `market`, `source`, `record_date`) VALUES
('SHRIMP', '南美白对虾(海水)', 22.50, 20.00, 26.00, '湛江东海岛/雷州', '广东省水产养殖重点品种监测简报', '2024-03-15'),
('SHRIMP', '南美白对虾(海水)', 21.80, 19.50, 25.00, '湛江东海岛/雷州', '广东省水产养殖重点品种监测简报', '2024-04-15'),
('SHRIMP', '南美白对虾(海水)', 20.00, 18.00, 23.00, '湛江东海岛/雷州', '广东省水产养殖重点品种监测简报', '2024-05-15'),
('SHRIMP', '南美白对虾(海水)', 19.00, 17.00, 22.00, '湛江东海岛/雷州', '广东省水产养殖重点品种监测简报', '2024-06-15'),
('SHRIMP', '南美白对虾(海水)', 18.50, 16.50, 21.00, '湛江东海岛/雷州', '广东省水产养殖重点品种监测简报', '2024-07-15'),
('SHRIMP', '南美白对虾(海水)', 19.00, 17.00, 21.50, '湛江东海岛/雷州', '广东省水产养殖重点品种监测简报', '2024-08-15'),
('SHRIMP', '南美白对虾(海水)', 20.30, 18.50, 23.50, '湛江东海岛/雷州', '广东省水产养殖重点品种监测简报', '2024-09-15'),
('SHRIMP', '南美白对虾(海水)', 19.48, 18.00, 22.00, '湛江东海岛/雷州', '广东省水产养殖重点品种监测简报', '2024-10-15'),
('SHRIMP', '南美白对虾(海水)', 19.00, 17.50, 21.00, '湛江东海岛/雷州', '广东省水产养殖重点品种监测简报', '2024-11-15'),
('SHRIMP', '南美白对虾(海水)', 18.75, 17.50, 21.50, '湛江东海岛/雷州', '广东省水产养殖重点品种监测简报', '2024-12-15');

-- 月度走势: 罗非鱼 塘头价 (元/斤)
INSERT INTO `price_trend` (`category`, `variety`, `avg_price`, `min_price`, `max_price`, `market`, `source`, `record_date`) VALUES
('FISH', '罗非鱼(400g+)', 6.50, 5.50, 8.00, '茂名/湛江养殖区', '广东省水产养殖重点品种监测简报', '2024-03-15'),
('FISH', '罗非鱼(400g+)', 6.20, 5.00, 7.50, '茂名/湛江养殖区', '广东省水产养殖重点品种监测简报', '2024-04-15'),
('FISH', '罗非鱼(400g+)', 5.80, 4.50, 7.00, '茂名/湛江养殖区', '广东省水产养殖重点品种监测简报', '2024-05-15'),
('FISH', '罗非鱼(400g+)', 5.50, 4.00, 6.80, '茂名/湛江养殖区', '广东省水产养殖重点品种监测简报', '2024-06-15'),
('FISH', '罗非鱼(400g+)', 5.30, 4.00, 6.50, '茂名/湛江养殖区', '广东省水产养殖重点品种监测简报', '2024-07-15'),
('FISH', '罗非鱼(400g+)', 5.20, 4.00, 6.50, '茂名/湛江养殖区', '广东省水产养殖重点品种监测简报', '2024-08-15'),
('FISH', '罗非鱼(400g+)', 5.17, 4.00, 6.50, '茂名/湛江养殖区', '广东省水产养殖重点品种监测简报', '2024-09-15'),
('FISH', '罗非鱼(400g+)', 5.17, 4.00, 7.00, '茂名/湛江养殖区', '广东省水产养殖重点品种监测简报', '2024-10-15'),
('FISH', '罗非鱼(400g+)', 5.00, 4.00, 6.80, '茂名/湛江养殖区', '广东省水产养殖重点品种监测简报', '2024-11-15'),
('FISH', '罗非鱼(400g+)', 4.80, 3.80, 6.20, '茂名/湛江养殖区', '广东省水产养殖重点品种监测简报', '2024-12-15'),
('FISH', '罗非鱼(400g+)', 4.50, 3.50, 5.50, '茂名/湛江养殖区', '广东省水产养殖重点品种监测简报', '2025-01-15'),
('FISH', '罗非鱼(400g+)', 4.20, 3.50, 5.00, '茂名/湛江养殖区', '广东省水产养殖重点品种监测简报', '2025-02-15');

-- 月度走势: 生蚝 批发价 (元/斤, 不带壳)
INSERT INTO `price_trend` (`category`, `variety`, `avg_price`, `min_price`, `max_price`, `market`, `source`, `record_date`) VALUES
('OYSTER', '生蚝(不带壳)', 48.00, 42.00, 55.00, '广州黄沙水产批发市场', '广东省水产流通与加工协会', '2024-03-15'),
('OYSTER', '生蚝(不带壳)', 50.00, 44.00, 56.00, '广州黄沙水产批发市场', '广东省水产流通与加工协会', '2024-04-15'),
('OYSTER', '生蚝(不带壳)', 52.00, 46.00, 58.00, '广州黄沙水产批发市场', '广东省水产流通与加工协会', '2024-05-15'),
('OYSTER', '生蚝(不带壳)', 55.63, 50.00, 60.00, '广州黄沙水产批发市场', '广东省水产流通与加工协会', '2024-06-15'),
('OYSTER', '生蚝(不带壳)', 58.00, 52.00, 63.00, '广州黄沙水产批发市场', '广东省水产流通与加工协会', '2024-07-15'),
('OYSTER', '生蚝(不带壳)', 60.00, 55.00, 65.00, '广州黄沙水产批发市场', '广东省水产流通与加工协会', '2024-08-15'),
('OYSTER', '生蚝(不带壳)', 60.00, 55.00, 65.00, '广州黄沙水产批发市场', '广东省水产流通与加工协会', '2024-09-15'),
('OYSTER', '生蚝(不带壳)', 60.00, 55.00, 65.00, '广州黄沙水产批发市场', '广东省水产流通与加工协会', '2024-10-15'),
('OYSTER', '生蚝(不带壳)', 62.00, 56.00, 68.00, '广州黄沙水产批发市场', '广东省水产流通与加工协会', '2024-11-15'),
('OYSTER', '生蚝(不带壳)', 60.00, 55.00, 65.00, '广州黄沙水产批发市场', '广东省水产流通与加工协会', '2024-12-15'),
('OYSTER', '生蚝(不带壳)', 58.00, 52.00, 64.00, '广州黄沙水产批发市场', '广东省水产流通与加工协会', '2025-01-15'),
('OYSTER', '生蚝(不带壳)', 55.00, 50.00, 60.00, '广州黄沙水产批发市场', '广东省水产流通与加工协会', '2025-02-15');

-- 月度走势: 石斑鱼 批发价 (元/斤, 活鲜)
INSERT INTO `price_trend` (`category`, `variety`, `avg_price`, `min_price`, `max_price`, `market`, `source`, `record_date`) VALUES
('FISH', '石斑鱼(活鲜)', 72.00, 65.00, 80.00, '湛江霞山水产批发市场', '惠农网', '2024-03-15'),
('FISH', '石斑鱼(活鲜)', 70.00, 62.00, 78.00, '湛江霞山水产批发市场', '惠农网', '2024-05-15'),
('FISH', '石斑鱼(活鲜)', 68.00, 60.00, 76.00, '湛江霞山水产批发市场', '惠农网', '2024-07-15'),
('FISH', '石斑鱼(活鲜)', 66.00, 58.00, 73.00, '湛江霞山水产批发市场', '惠农网', '2024-09-15'),
('FISH', '石斑鱼(活鲜)', 68.00, 60.00, 75.00, '湛江霞山水产批发市场', '惠农网', '2024-11-15'),
('FISH', '石斑鱼(活鲜)', 72.00, 65.00, 80.00, '湛江霞山水产批发市场', '惠农网', '2025-01-15');
