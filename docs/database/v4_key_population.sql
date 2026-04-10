-- =======================================
-- 重点人群识别与分级 - 数据库扩展脚本
-- 执行方式：source docs/database/v4_key_population.sql
-- =======================================

USE yjxt;

-- -------------------------------------------
-- 1. 老年人标签表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS elderly_tag (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    elderly_id   BIGINT       NOT NULL COMMENT '老年人ID',
    tag_code     VARCHAR(50)  NOT NULL COMMENT '标签编码(mental_disorder/disabled/living_alone/cognitive_impairment)',
    tag_name     VARCHAR(50)  NOT NULL COMMENT '标签名称',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '状态(0-停用/1-启用)',
    remark       VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by    BIGINT       DEFAULT NULL COMMENT '创建人',
    update_by    BIGINT       DEFAULT NULL COMMENT '更新人',
    deleted      TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-正常/1-删除)',
    PRIMARY KEY (id),
    KEY idx_elderly_id (elderly_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='老年人重点人群标签';

-- -------------------------------------------
-- 2. 标签随访政策配置表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS tag_followup_policy (
    id                    BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    tag_code              VARCHAR(50)  NOT NULL COMMENT '标签编码',
    tag_name              VARCHAR(50)  NOT NULL COMMENT '标签名称',
    followup_interval_days INT         NOT NULL DEFAULT 7 COMMENT '随访间隔天数',
    risk_threshold        INT          DEFAULT 60 COMMENT '触发预警阈值(0-100)',
    alert_risk_level      VARCHAR(20)  DEFAULT 'high' COMMENT '产生的预警级别',
    status                TINYINT      NOT NULL DEFAULT 1 COMMENT '状态(0-停用/1-启用)',
    create_time           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by             BIGINT       DEFAULT NULL COMMENT '创建人',
    update_by             BIGINT       DEFAULT NULL COMMENT '更新人',
    deleted               TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-正常/1-删除)',
    PRIMARY KEY (id),
    UNIQUE KEY uk_tag_code (tag_code, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标签随访政策配置';

-- -------------------------------------------
-- 3. 精神状态评估记录表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS mental_assessment (
    id                 BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    elderly_id         BIGINT       NOT NULL COMMENT '老年人ID',
    assessor_id        BIGINT       DEFAULT NULL COMMENT '评估人ID',
    emotion_stability  TINYINT      NOT NULL DEFAULT 3 COMMENT '情绪稳定性得分(1-5，5最严重)',
    sleep_quality      TINYINT      NOT NULL DEFAULT 3 COMMENT '睡眠质量得分(1-5，5最差)',
    impulse_behavior   TINYINT      NOT NULL DEFAULT 1 COMMENT '冲动行为得分(1-5，5最严重)',
    cognitive_status   TINYINT      NOT NULL DEFAULT 3 COMMENT '认知状态得分(1-5，5最差)',
    mental_risk_level  VARCHAR(20)  DEFAULT 'low' COMMENT '精神风险等级(low/medium/high/urgent)',
    assessment_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评估时间',
    remark             TEXT         DEFAULT NULL COMMENT '备注说明',
    create_time        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by          BIGINT       DEFAULT NULL COMMENT '创建人',
    update_by          BIGINT       DEFAULT NULL COMMENT '更新人',
    deleted            TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-正常/1-删除)',
    PRIMARY KEY (id),
    KEY idx_elderly_id (elderly_id),
    KEY idx_assessment_time (assessment_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='精神状态评估记录';

-- -------------------------------------------
-- 4. 精神异常事件上报表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS mental_incident_report (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    elderly_id     BIGINT       NOT NULL COMMENT '老年人ID',
    reporter_id    BIGINT       DEFAULT NULL COMMENT '上报人ID',
    incident_type  VARCHAR(50)  NOT NULL COMMENT '事件类型(aggressive/hallucination/delusion/lost_contact/other)',
    severity_level VARCHAR(20)  NOT NULL DEFAULT 'high' COMMENT '严重程度(low/medium/high/urgent)',
    urgent         TINYINT      NOT NULL DEFAULT 0 COMMENT '是否紧急(0-否/1-是)',
    incident_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '事件发生时间',
    description    TEXT         DEFAULT NULL COMMENT '事件详细描述',
    status         TINYINT      NOT NULL DEFAULT 0 COMMENT '处理状态(0-待处理/1-处理中/2-已处理)',
    handler_id     BIGINT       DEFAULT NULL COMMENT '处理人ID',
    handle_remark  VARCHAR(500) DEFAULT NULL COMMENT '处理备注',
    handle_time    DATETIME     DEFAULT NULL COMMENT '处理完成时间',
    create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by      BIGINT       DEFAULT NULL COMMENT '创建人',
    update_by      BIGINT       DEFAULT NULL COMMENT '更新人',
    deleted        TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-正常/1-删除)',
    PRIMARY KEY (id),
    KEY idx_elderly_id (elderly_id),
    KEY idx_status (status),
    KEY idx_incident_time (incident_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='精神异常事件上报';

-- -------------------------------------------
-- 5. elderly_info 表补充字段（如果不存在则添加）
-- -------------------------------------------
ALTER TABLE elderly_info
    ADD COLUMN IF NOT EXISTS key_person TINYINT NOT NULL DEFAULT 0 COMMENT '是否重点人群(0-否/1-是)';

-- -------------------------------------------
-- 6. 标签随访政策初始数据
-- -------------------------------------------
INSERT IGNORE INTO tag_followup_policy (tag_code, tag_name, followup_interval_days, risk_threshold, alert_risk_level, status)
VALUES
    ('mental_disorder',       '精神障碍',     7,  80, 'high',   1),
    ('disabled',              '失能老人',     14, 70, 'high',   1),
    ('living_alone',          '独居老人',     10, 60, 'medium', 1),
    ('cognitive_impairment',  '认知障碍',     7,  75, 'high',   1);

-- -------------------------------------------
-- 7. 精神状态评估测试数据（需替换为实际elderlyId）
-- -------------------------------------------
-- 以下仅为数据库测试，实际运行时由系统自动创建
-- INSERT INTO mental_assessment (elderly_id, assessor_id, emotion_stability, sleep_quality, impulse_behavior, cognitive_status, mental_risk_level, assessment_time, remark)
-- VALUES (1, 1, 4, 4, 2, 3, 'medium', NOW(), '测试评估记录');

SELECT '重点人群数据库脚本执行完成' AS result;
