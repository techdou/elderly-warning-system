-- =======================================
-- 网格分级管理 + 精神疾病分级管理 - 数据库扩展脚本
-- 执行方式：source docs/database/v5_grid_mental_disease.sql
-- 注意：如果字段已存在会报错，可忽略该错误继续执行
-- =======================================

USE yjxt;

-- -------------------------------------------
-- 1. grid_worker 表添加网格员级别字段
-- -------------------------------------------
ALTER TABLE grid_worker
    ADD COLUMN worker_level TINYINT NOT NULL DEFAULT 1 COMMENT '网格员级别(1-社区级管理员/2-小区级网格员)';

-- -------------------------------------------
-- 2. elderly_info 表添加精神疾病相关字段
-- -------------------------------------------
ALTER TABLE elderly_info
    ADD COLUMN person_type VARCHAR(20) DEFAULT 'elderly' COMMENT '人员类型(elderly-普通老年人/mental_disorder-精神障碍患者)';

ALTER TABLE elderly_info
    ADD COLUMN mental_disease VARCHAR(50) DEFAULT NULL COMMENT '精神疾病类型(schizophrenia-精神分裂症/bipolar-双相情感障碍/paranoid-偏执性精神病/epilepsy-癫痫所致精神障碍/retardation-精神发育迟滞)';

ALTER TABLE elderly_info
    ADD COLUMN severity_level TINYINT DEFAULT NULL COMMENT '病情严重程度(1-轻度/2-中度/3-重度)';

ALTER TABLE elderly_info
    ADD COLUMN risk_level TINYINT DEFAULT NULL COMMENT '危险性等级(0-5级，按国家规范)';

ALTER TABLE elderly_info
    ADD COLUMN need_guardian TINYINT NOT NULL DEFAULT 0 COMMENT '是否需要监护人(0-否/1-是)';

ALTER TABLE elderly_info
    ADD COLUMN self_care_ability TINYINT DEFAULT NULL COMMENT '自理能力评估(1-完全自理/2-部分自理/3-不能自理)';

-- -------------------------------------------
-- 3. 精神疾病类型字典数据
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS dict_type (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    dict_type    VARCHAR(100) NOT NULL COMMENT '字典类型',
    dict_name    VARCHAR(100) NOT NULL COMMENT '字典名称',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '状态(0-停用/1-启用)',
    remark       VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by    BIGINT       DEFAULT NULL COMMENT '创建人',
    update_by    BIGINT       DEFAULT NULL COMMENT '更新人',
    deleted      TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-正常/1-删除)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_dict_type (dict_type, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典类型表';

CREATE TABLE IF NOT EXISTS dict_data (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    dict_type    VARCHAR(100) NOT NULL COMMENT '字典类型',
    dict_label   VARCHAR(100) NOT NULL COMMENT '字典标签',
    dict_value   VARCHAR(100) NOT NULL COMMENT '字典值',
    sort_order   INT          NOT NULL DEFAULT 0 COMMENT '排序',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '状态(0-停用/1-启用)',
    remark       VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by    BIGINT       DEFAULT NULL COMMENT '创建人',
    update_by    BIGINT       DEFAULT NULL COMMENT '更新人',
    deleted      TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-正常/1-删除)',
    PRIMARY KEY (id),
    KEY idx_dict_type (dict_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典数据表';

-- 插入字典类型
INSERT IGNORE INTO dict_type (dict_type, dict_name, status, remark)
VALUES
    ('mental_disease_type', '精神疾病类型', 1, '精神障碍患者疾病分类'),
    ('person_type', '人员类型', 1, '重点人群人员类型'),
    ('severity_level', '病情严重程度', 1, '病情严重程度分级'),
    ('worker_level', '网格员级别', 1, '网格员级别分类');

-- 插入精神疾病类型字典数据
INSERT IGNORE INTO dict_data (dict_type, dict_label, dict_value, sort_order, status, remark)
VALUES
    ('mental_disease_type', '精神分裂症', 'schizophrenia', 1, 1, '重性精神疾病'),
    ('mental_disease_type', '双相情感障碍', 'bipolar', 2, 1, '重性精神疾病'),
    ('mental_disease_type', '偏执性精神病', 'paranoid', 3, 1, '重性精神疾病'),
    ('mental_disease_type', '分裂情感障碍', 'schizoaffective', 4, 1, '重性精神疾病'),
    ('mental_disease_type', '癫痫所致精神障碍', 'epilepsy', 5, 1, '重性精神疾病'),
    ('mental_disease_type', '精神发育迟滞伴精神障碍', 'retardation', 6, 1, '重性精神疾病');

-- 插入人员类型字典数据
INSERT IGNORE INTO dict_data (dict_type, dict_label, dict_value, sort_order, status, remark)
VALUES
    ('person_type', '普通老年人', 'elderly', 1, 1, '普通老年慢性病患者'),
    ('person_type', '精神障碍患者', 'mental_disorder', 2, 1, '严重精神障碍患者');

-- 插入病情严重程度字典数据
INSERT IGNORE INTO dict_data (dict_type, dict_label, dict_value, sort_order, status, remark)
VALUES
    ('severity_level', '轻度', '1', 1, 1, '病情较轻'),
    ('severity_level', '中度', '2', 2, 1, '病情中等'),
    ('severity_level', '重度', '3', 3, 1, '病情严重');

-- 插入网格员级别字典数据
INSERT IGNORE INTO dict_data (dict_type, dict_label, dict_value, sort_order, status, remark)
VALUES
    ('worker_level', '社区级管理员', '1', 1, 1, '负责整个社区的网格管理'),
    ('worker_level', '小区级网格员', '2', 2, 1, '负责具体小区/楼栋的网格管理');

-- -------------------------------------------
-- 4. 精神疾病分级随访政策配置
-- -------------------------------------------
INSERT IGNORE INTO tag_followup_policy (tag_code, tag_name, followup_interval_days, risk_threshold, alert_risk_level, status)
VALUES
    ('mental_mild', '精神障碍-轻度', 90, 60, 'medium', 1),
    ('mental_moderate', '精神障碍-中度', 30, 70, 'high', 1),
    ('mental_severe', '精神障碍-重度', 14, 80, 'urgent', 1);

-- -------------------------------------------
-- 5. 精神疾病不同病种管理政策配置
-- -------------------------------------------
INSERT IGNORE INTO tag_followup_policy (tag_code, tag_name, followup_interval_days, risk_threshold, alert_risk_level, status)
VALUES
    ('disease_schizophrenia', '精神分裂症', 14, 75, 'high', 1),
    ('disease_bipolar', '双相情感障碍', 30, 70, 'high', 1),
    ('disease_epilepsy', '癫痫所致精神障碍', 30, 65, 'medium', 1);

SELECT '网格分级管理 + 精神疾病分级管理数据库脚本执行完成' AS result;
