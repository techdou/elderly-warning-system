-- =======================================
-- 网格员上报机制 + 管理员综合管理 - 数据库扩展脚本
-- 执行方式：source docs/database/v6_grid_report.sql
-- =======================================

USE yjxt;

-- -------------------------------------------
-- 1. 网格员上报记录表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS grid_report (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    elderly_id BIGINT NOT NULL COMMENT '老年人ID',
    report_worker_id BIGINT NOT NULL COMMENT '上报网格员ID',
    report_type VARCHAR(20) NOT NULL COMMENT '类型：disease-病情上报/referral-转诊申请/urgent-紧急求助',
    disease_category VARCHAR(20) COMMENT '疾病类别：mental-精神类/chronic-慢性病类',
    report_content VARCHAR(500) NOT NULL COMMENT '上报内容',
    urgency_level TINYINT DEFAULT 1 COMMENT '紧急程度：1-普通 2-紧急 3-特急',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待处理 1-处理中 2-已完成 3-已拒绝',
    handler_id BIGINT COMMENT '处理人ID（社区管理员）',
    handle_result VARCHAR(500) COMMENT '处理结果',
    handle_time DATETIME COMMENT '处理时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_elderly_id (elderly_id),
    KEY idx_report_worker_id (report_worker_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='网格员上报记录表';

-- -------------------------------------------
-- 2. AlertEvent 表增加字段（如果需要）
-- -------------------------------------------
ALTER TABLE alert_event
    ADD COLUMN alert_source VARCHAR(20) DEFAULT 'system' COMMENT '预警来源：system-系统自动/grid_report-网格员上报';

ALTER TABLE alert_event
    ADD COLUMN report_worker_id BIGINT DEFAULT NULL COMMENT '上报网格员ID';

-- -------------------------------------------
-- 3. 插入字典数据
-- -------------------------------------------
INSERT IGNORE INTO dict_type (dict_type, dict_name, status, remark)
VALUES
    ('report_type', '上报类型', 1, '网格员上报类型'),
    ('disease_category', '疾病类别', 1, '疾病类别分类'),
    ('urgency_level', '紧急程度', 1, '紧急程度分级');

INSERT IGNORE INTO dict_data (dict_type, dict_label, dict_value, sort_order, status, remark)
VALUES
    ('report_type', '病情上报', 'disease', 1, 1, '病情复杂需上级处理'),
    ('report_type', '转诊申请', 'referral', 2, 1, '需要转诊到上级医院'),
    ('report_type', '紧急求助', 'urgent', 3, 1, '紧急情况需要立即处理'),
    ('disease_category', '精神类', 'mental', 1, 1, '精神障碍相关'),
    ('disease_category', '慢性病类', 'chronic', 2, 1, '慢性病相关'),
    ('disease_category', '其他', 'other', 3, 1, '其他疾病'),
    ('urgency_level', '普通', '1', 1, 1, '普通紧急程度'),
    ('urgency_level', '紧急', '2', 2, 1, '较紧急'),
    ('urgency_level', '特急', '3', 3, 1, '非常紧急');

SELECT '网格员上报机制数据库脚本执行完成' AS result;
