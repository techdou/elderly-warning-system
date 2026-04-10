-- =====================================================
-- 需求变更补丁：网格精细化、重点人群分级、监护人代管
-- 日期：2026-02-28
-- =====================================================

USE yjxt;

-- 1) 老人档案增加小网格归属
ALTER TABLE elderly_info
    ADD COLUMN small_grid_id BIGINT NULL COMMENT '所属小网格ID（社区-小区-楼栋最小单元）' AFTER community_id,
    ADD KEY idx_small_grid_id (small_grid_id);

-- 2) 监护绑定增强授权范围
ALTER TABLE family_binding
    ADD COLUMN can_fill_report TINYINT DEFAULT 1 COMMENT '代填报权限（0-无，1-有）' AFTER confirm_time,
    ADD COLUMN can_receive_alert TINYINT DEFAULT 1 COMMENT '接收预警权限（0-无，1-有）' AFTER can_fill_report,
    ADD COLUMN can_view_medical_order TINYINT DEFAULT 1 COMMENT '查看医嘱权限（0-无，1-有）' AFTER can_receive_alert;

-- 3) 随访任务增加优先级与任务场景
ALTER TABLE followup_task
    ADD COLUMN priority TINYINT DEFAULT 1 COMMENT '优先级（1-普通，2-重要，3-高优先级）' AFTER status,
    ADD COLUMN task_scene VARCHAR(50) NULL COMMENT '任务场景（normal/key_population/mental_risk）' AFTER priority,
    ADD KEY idx_task_scene (task_scene),
    ADD KEY idx_priority (priority);

-- 4) 重点标签表
CREATE TABLE IF NOT EXISTS elderly_tag (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    elderly_id BIGINT NOT NULL COMMENT '老人ID',
    tag_code VARCHAR(50) NOT NULL COMMENT '标签编码',
    tag_name VARCHAR(100) NOT NULL COMMENT '标签名称',
    status TINYINT DEFAULT 1 COMMENT '状态（0-停用，1-启用）',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by BIGINT COMMENT '创建人ID',
    update_by BIGINT COMMENT '更新人ID',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (id),
    KEY idx_elderly_id (elderly_id),
    KEY idx_tag_code (tag_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='重点人群标签表';

-- 5) 标签策略表
CREATE TABLE IF NOT EXISTS tag_followup_policy (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    tag_code VARCHAR(50) NOT NULL COMMENT '标签编码',
    tag_name VARCHAR(100) NOT NULL COMMENT '标签名称',
    followup_interval_days INT NOT NULL COMMENT '随访间隔天数',
    risk_threshold INT DEFAULT 60 COMMENT '风险阈值（0-100）',
    alert_risk_level VARCHAR(20) DEFAULT 'medium' COMMENT '对应风险等级',
    status TINYINT DEFAULT 1 COMMENT '状态（0-停用，1-启用）',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by BIGINT COMMENT '创建人ID',
    update_by BIGINT COMMENT '更新人ID',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (id),
    UNIQUE KEY uk_tag_code (tag_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='标签随访策略表';

-- 6) 精神评估记录
CREATE TABLE IF NOT EXISTS mental_assessment (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    elderly_id BIGINT NOT NULL COMMENT '老人ID',
    assessor_id BIGINT COMMENT '评估人ID',
    emotion_stability TINYINT COMMENT '情绪稳定性评分(1-5)',
    sleep_quality TINYINT COMMENT '睡眠质量评分(1-5)',
    impulse_behavior TINYINT COMMENT '冲动行为评分(1-5)',
    cognitive_status TINYINT COMMENT '认知状态评分(1-5)',
    mental_risk_level VARCHAR(20) COMMENT '精神风险等级（low/medium/high/urgent）',
    assessment_time DATETIME NOT NULL COMMENT '评估时间',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by BIGINT COMMENT '创建人ID',
    update_by BIGINT COMMENT '更新人ID',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (id),
    KEY idx_elderly_id (elderly_id),
    KEY idx_assessment_time (assessment_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='精神状态评估表';

-- 7) 精神异常上报
CREATE TABLE IF NOT EXISTS mental_incident_report (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    elderly_id BIGINT NOT NULL COMMENT '老人ID',
    reporter_id BIGINT COMMENT '上报人ID',
    incident_type VARCHAR(50) NOT NULL COMMENT '异常类型',
    severity_level VARCHAR(20) NOT NULL COMMENT '严重级别（low/medium/high/urgent）',
    urgent TINYINT DEFAULT 0 COMMENT '是否紧急（0-否，1-是）',
    incident_time DATETIME NOT NULL COMMENT '发生时间',
    description TEXT COMMENT '事件描述',
    status TINYINT DEFAULT 0 COMMENT '处置状态（0-待处理，1-处理中，2-已处理）',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by BIGINT COMMENT '创建人ID',
    update_by BIGINT COMMENT '更新人ID',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (id),
    KEY idx_elderly_id (elderly_id),
    KEY idx_incident_time (incident_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='精神异常快速上报表';

-- 8) 网格员小网格分配（支持一人多网格）
CREATE TABLE IF NOT EXISTS worker_grid_scope (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    worker_id BIGINT NOT NULL COMMENT '网格员ID',
    small_grid_id BIGINT NOT NULL COMMENT '小网格ID',
    primary_flag TINYINT DEFAULT 0 COMMENT '是否主责（0-否，1-是）',
    status TINYINT DEFAULT 1 COMMENT '状态（0-停用，1-启用）',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by BIGINT COMMENT '创建人ID',
    update_by BIGINT COMMENT '更新人ID',
    deleted TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (id),
    UNIQUE KEY uk_worker_grid (worker_id, small_grid_id),
    KEY idx_small_grid_id (small_grid_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='网格员小网格范围表';

-- 9) 初始化标签策略
INSERT INTO tag_followup_policy (tag_code, tag_name, followup_interval_days, risk_threshold, alert_risk_level, status)
VALUES
('mental_disorder', '精神障碍', 7, 70, 'high', 1),
('disabled', '失能', 10, 65, 'medium', 1),
('living_alone', '独居', 14, 60, 'medium', 1),
('cognitive_impairment', '认知障碍', 7, 75, 'high', 1)
ON DUPLICATE KEY UPDATE
tag_name = VALUES(tag_name),
followup_interval_days = VALUES(followup_interval_days),
risk_threshold = VALUES(risk_threshold),
alert_risk_level = VALUES(alert_risk_level),
status = VALUES(status);
