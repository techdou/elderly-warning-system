-- =====================================================
-- 药品管理 & 支付管理 - 数据库扩展脚本
-- 版本: v3.0
-- 时间: 2026-02-28
-- =====================================================

USE yjxt;

-- =====================================================
-- 药品信息表 (med_drug) - 维护系统药品目录
-- =====================================================
CREATE TABLE IF NOT EXISTS `med_drug` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `drug_code` VARCHAR(50) NOT NULL COMMENT '药品编码',
    `drug_name` VARCHAR(100) NOT NULL COMMENT '药品名称',
    `drug_alias` VARCHAR(100) COMMENT '药品别名/通用名',
    `drug_category` VARCHAR(50) NOT NULL COMMENT '药品分类（降压药/降糖药/心血管/精神类/其他）',
    `specification` VARCHAR(100) NOT NULL COMMENT '规格（如：5mg/片）',
    `unit` VARCHAR(20) NOT NULL DEFAULT '片' COMMENT '单位（片/粒/支/瓶等）',
    `manufacturer` VARCHAR(100) COMMENT '生产厂家',
    `approval_no` VARCHAR(50) COMMENT '批准文号',
    `price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '单价（元）',
    `stock_qty` INT NOT NULL DEFAULT 0 COMMENT '库存数量',
    `stock_warning` INT DEFAULT 50 COMMENT '库存预警数量',
    `storage_condition` VARCHAR(100) COMMENT '存储条件（如：常温避光保存）',
    `description` TEXT COMMENT '药品说明',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0-下架，1-在售）',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志（0-未删除，1-已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_drug_code` (`drug_code`),
    KEY `idx_drug_name` (`drug_name`),
    KEY `idx_drug_category` (`drug_category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='药品信息表';

-- =====================================================
-- 处方单表 (drug_prescription) - 医生开具的处方
-- =====================================================
CREATE TABLE IF NOT EXISTS `drug_prescription` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `prescription_no` VARCHAR(50) NOT NULL COMMENT '处方编号（系统生成）',
    `elderly_id` BIGINT NOT NULL COMMENT '患者(老年人)ID',
    `doctor_id` BIGINT NOT NULL COMMENT '开具医生ID',
    `consultation_id` BIGINT COMMENT '关联问诊记录ID（可选）',
    `diagnosis` VARCHAR(500) COMMENT '诊断说明',
    `total_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '处方总金额（元）',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0-待取药，1-已取药，2-已作废）',
    `issue_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '开具时间',
    `pickup_time` DATETIME COMMENT '取药时间',
    `valid_days` INT DEFAULT 3 COMMENT '处方有效天数',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志（0-未删除，1-已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_prescription_no` (`prescription_no`),
    KEY `idx_elderly_id` (`elderly_id`),
    KEY `idx_doctor_id` (`doctor_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='处方单表';

-- =====================================================
-- 处方药品明细表 (drug_prescription_item)
-- =====================================================
CREATE TABLE IF NOT EXISTS `drug_prescription_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `prescription_id` BIGINT NOT NULL COMMENT '处方单ID',
    `drug_id` BIGINT COMMENT '药品ID（关联med_drug）',
    `drug_name` VARCHAR(100) NOT NULL COMMENT '药品名称（冗余存储，防止药品信息变更影响历史记录）',
    `specification` VARCHAR(100) COMMENT '规格',
    `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
    `unit` VARCHAR(20) DEFAULT '片' COMMENT '单位',
    `dosage` VARCHAR(50) NOT NULL COMMENT '剂量（每次用量）',
    `frequency` VARCHAR(50) NOT NULL COMMENT '频次（如：每日3次）',
    `usage_method` VARCHAR(100) COMMENT '用法（如：饭后口服）',
    `unit_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '单价（元）',
    `subtotal` DECIMAL(10,2) DEFAULT 0.00 COMMENT '小计金额（元）',
    `remark` VARCHAR(200) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_prescription_id` (`prescription_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='处方药品明细表';

-- =====================================================
-- 支付订单表 (payment_order)
-- =====================================================
CREATE TABLE IF NOT EXISTS `payment_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_no` VARCHAR(64) NOT NULL COMMENT '订单编号（系统生成，唯一）',
    `elderly_id` BIGINT NOT NULL COMMENT '患者(老年人)ID',
    `payer_id` BIGINT COMMENT '付款人用户ID（家属）',
    `order_type` TINYINT NOT NULL COMMENT '订单类型（1-问诊费，2-处方药品费，3-上门服务费，4-随访服务费）',
    `ref_id` BIGINT COMMENT '关联业务ID（问诊ID/处方ID/服务ID）',
    `ref_no` VARCHAR(64) COMMENT '关联业务编号',
    `description` VARCHAR(200) COMMENT '订单描述',
    `total_amount` DECIMAL(10,2) NOT NULL COMMENT '订单金额（元）',
    `paid_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '已支付金额（元）',
    `discount_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额（元）',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '订单状态（0-待支付，1-已支付，2-已退款，3-已取消，4-部分退款）',
    `expire_time` DATETIME COMMENT '订单过期时间',
    `pay_time` DATETIME COMMENT '支付时间',
    `refund_time` DATETIME COMMENT '退款时间',
    `refund_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '退款金额（元）',
    `refund_reason` VARCHAR(200) COMMENT '退款原因',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志（0-未删除，1-已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_elderly_id` (`elderly_id`),
    KEY `idx_payer_id` (`payer_id`),
    KEY `idx_order_type` (`order_type`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付订单表';

-- =====================================================
-- 支付流水表 (payment_record)
-- =====================================================
CREATE TABLE IF NOT EXISTS `payment_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `payment_order_id` BIGINT NOT NULL COMMENT '支付订单ID',
    `order_no` VARCHAR(64) NOT NULL COMMENT '关联订单编号',
    `trans_no` VARCHAR(64) COMMENT '第三方交易流水号',
    `payment_method` TINYINT NOT NULL COMMENT '支付方式（1-微信支付，2-支付宝，3-现金，4-医保，5-其他）',
    `payment_type` TINYINT NOT NULL DEFAULT 1 COMMENT '流水类型（1-支付，2-退款）',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '流水金额（元）',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态（1-成功，2-失败，3-处理中）',
    `fail_reason` VARCHAR(200) COMMENT '失败原因',
    `operator_id` BIGINT COMMENT '操作员ID',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_payment_order_id` (`payment_order_id`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_trans_no` (`trans_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付流水表';

-- =====================================================
-- 初始化药品目录测试数据
-- =====================================================
INSERT INTO `med_drug` (`drug_code`, `drug_name`, `drug_alias`, `drug_category`, `specification`, `unit`, `manufacturer`, `price`, `stock_qty`, `description`, `status`) VALUES
('D001', '氨氯地平片', '苯磺酸氨氯地平片', '降压药', '5mg×28片/盒', '片', '辉瑞制药', 35.80, 200, '用于高血压及慢性稳定性心绞痛的治疗', 1),
('D002', '硝苯地平控释片', '拜新同', '降压药', '30mg×7片/盒', '片', '拜耳医药', 42.50, 150, '适用于高血压和稳定型心绞痛', 1),
('D003', '二甲双胍片', '盐酸二甲双胍片', '降糖药', '0.5g×48片/盒', '片', '中美上海施贵宝', 18.60, 300, '用于2型糖尿病，尤其肥胖患者', 1),
('D004', '格列美脲片', '亚莫利', '降糖药', '2mg×15片/盒', '片', '赛诺菲制药', 28.90, 200, '用于2型糖尿病血糖控制', 1),
('D005', '阿托伐他汀钙片', '立普妥', '心血管药', '20mg×7片/盒', '片', '辉瑞制药', 48.60, 180, '用于高胆固醇血症和心血管疾病预防', 1),
('D006', '阿司匹林肠溶片', '拜阿司匹灵', '心血管药', '100mg×30片/盒', '片', '拜耳医药', 16.80, 250, '用于心血管疾病预防', 1),
('D007', '氯吡格雷片', '波立维', '心血管药', '75mg×7片/盒', '片', '赛诺菲制药', 98.50, 100, '用于急性冠脉综合征和PCI术后预防血栓', 1),
('D008', '氟哌啶醇片', '好度来', '精神类药', '2mg×100片/瓶', '片', '广州白云山', 12.40, 80, '用于精神分裂症、躁狂症等', 1),
('D009', '利培酮片', '维思通', '精神类药', '1mg×30片/盒', '片', '西安杨森', 56.70, 80, '用于精神分裂症、双相情感障碍', 1),
('D010', '碳酸锂缓释片', '锂盐缓释片', '精神类药', '0.3g×30片/盒', '片', '昆明制药', 22.30, 60, '用于双相情感障碍的躁狂发作', 1);
