-- =====================================================
-- 业务流程调整 增量 SQL 脚本
-- 版本: v2.0  日期: 2026-02-28
-- 适用数据库: MySQL 8.0+
-- =====================================================
USE yjxt;

-- =====================================================
-- 一、存量字段扩展
-- =====================================================

-- 1.1 elderly_info 增加小网格ID
ALTER TABLE `elderly_info`
    ADD COLUMN IF NOT EXISTS `small_grid_id` BIGINT NULL COMMENT '所属小网格ID（社区-小区-楼栋三级中的最小单元）' AFTER `community_id`;

-- 兼容 MySQL 不支持 IF NOT EXISTS 的方案（MySQL 8.0.4- 手动判断）：
-- 若上行报错请改用以下方式：
-- ALTER TABLE `elderly_info` ADD COLUMN `small_grid_id` BIGINT NULL COMMENT '所属小网格ID';
-- 添加索引
ALTER TABLE `elderly_info` ADD INDEX IF NOT EXISTS `idx_small_grid_id` (`small_grid_id`);

-- 1.2 family_binding 增加授权范围字段
ALTER TABLE `family_binding`
    ADD COLUMN IF NOT EXISTS `can_fill_report`     TINYINT DEFAULT 0 COMMENT '代填报权限（0-无，1-有）' AFTER `auth_status`,
    ADD COLUMN IF NOT EXISTS `can_receive_alert`   TINYINT DEFAULT 0 COMMENT '接收预警权限（0-无，1-有）' AFTER `can_fill_report`,
    ADD COLUMN IF NOT EXISTS `can_view_medical_order` TINYINT DEFAULT 0 COMMENT '查看医嘱权限（0-无，1-有）' AFTER `can_receive_alert`;

-- 1.3 followup_task 增加优先级与任务场景
ALTER TABLE `followup_task`
    ADD COLUMN IF NOT EXISTS `priority`   TINYINT DEFAULT 1 COMMENT '优先级（1-普通，2-重要，3-高优先级）' AFTER `status`,
    ADD COLUMN IF NOT EXISTS `task_scene` VARCHAR(50) NULL COMMENT '任务场景（normal/key_population/mental_risk）' AFTER `priority`;

-- =====================================================
-- 二、新建表
-- =====================================================

-- 2.1 老人重点标签表
CREATE TABLE IF NOT EXISTS `elderly_tag` (
    `id`         BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elderly_id` BIGINT NOT NULL COMMENT '老人ID',
    `tag_code`   VARCHAR(50) NOT NULL COMMENT '标签编码(mental_disorder/disabled/living_alone/cognitive_impairment)',
    `tag_name`   VARCHAR(50) NOT NULL COMMENT '标签名称',
    `status`     TINYINT DEFAULT 1 COMMENT '状态（0-停用，1-启用）',
    `remark`     VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `create_by`  BIGINT,
    `update_by`  BIGINT,
    `deleted`    TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_elderly_id` (`elderly_id`),
    KEY `idx_tag_code` (`tag_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='老人重点标签表';

-- 2.2 标签随访策略表
CREATE TABLE IF NOT EXISTS `tag_followup_policy` (
    `id`                    BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `tag_code`              VARCHAR(50) NOT NULL COMMENT '标签编码',
    `tag_name`              VARCHAR(50) NOT NULL COMMENT '标签名称',
    `followup_interval_days` INT DEFAULT 30 COMMENT '随访间隔（天）',
    `risk_threshold`        INT DEFAULT 60 COMMENT '风险阈值（0-100）',
    `alert_risk_level`      VARCHAR(20) DEFAULT 'high' COMMENT '预警风险等级（low/medium/high/urgent）',
    `status`                TINYINT DEFAULT 1,
    `remark`                VARCHAR(500),
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `create_by`  BIGINT,
    `update_by`  BIGINT,
    `deleted`    TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tag_code` (`tag_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='标签随访策略表';

-- 2.3 精神状态评估记录表
CREATE TABLE IF NOT EXISTS `mental_assessment` (
    `id`                BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elderly_id`        BIGINT NOT NULL COMMENT '老人ID',
    `assessor_id`       BIGINT COMMENT '评估人ID',
    `emotion_stability` TINYINT COMMENT '情绪稳定性评分（1最好-5最差）',
    `sleep_quality`     TINYINT COMMENT '睡眠质量评分（1最好-5最差）',
    `impulse_behavior`  TINYINT COMMENT '冲动行为评分（1最好-5最差）',
    `cognitive_status`  TINYINT COMMENT '定向力/认知评分（1最好-5最差）',
    `mental_risk_level` VARCHAR(20) DEFAULT 'low' COMMENT '精神风险等级（low/medium/high/urgent）',
    `assessment_time`   DATETIME NOT NULL COMMENT '评估时间',
    `remark`            VARCHAR(500),
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `create_by`  BIGINT,
    `update_by`  BIGINT,
    `deleted`    TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_elderly_id` (`elderly_id`),
    KEY `idx_assessment_time` (`assessment_time`),
    KEY `idx_mental_risk_level` (`mental_risk_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='精神状态评估记录表';

-- 2.4 精神异常事件上报表
CREATE TABLE IF NOT EXISTS `mental_incident_report` (
    `id`            BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elderly_id`    BIGINT NOT NULL COMMENT '老人ID',
    `reporter_id`   BIGINT COMMENT '上报人ID',
    `incident_type` VARCHAR(50) COMMENT '异常类型（aggressive/hallucination/delusion/lost_contact/other）',
    `severity_level` VARCHAR(20) DEFAULT 'high' COMMENT '严重级别（low/medium/high/urgent）',
    `urgent`        TINYINT DEFAULT 0 COMMENT '是否紧急（0-否，1-是）',
    `incident_time` DATETIME COMMENT '发生时间',
    `description`   TEXT COMMENT '事件描述',
    `status`        TINYINT DEFAULT 0 COMMENT '处置状态（0-待处理，1-处理中，2-已处理）',
    `remark`        VARCHAR(500),
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `create_by`  BIGINT,
    `update_by`  BIGINT,
    `deleted`    TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_elderly_id` (`elderly_id`),
    KEY `idx_incident_time` (`incident_time`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='精神异常事件上报表';

-- 2.5 网格员小网格分配范围表
CREATE TABLE IF NOT EXISTS `worker_grid_scope` (
    `id`           BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `worker_id`    BIGINT NOT NULL COMMENT '网格员ID（grid_worker.id）',
    `small_grid_id` BIGINT NOT NULL COMMENT '小网格ID（grid_community.id）',
    `primary_flag` TINYINT DEFAULT 0 COMMENT '主责标记（0-否，1-是）',
    `status`       TINYINT DEFAULT 1 COMMENT '状态（0-停用，1-启用）',
    `remark`       VARCHAR(500),
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `create_by`  BIGINT,
    `update_by`  BIGINT,
    `deleted`    TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_worker_id` (`worker_id`),
    KEY `idx_small_grid_id` (`small_grid_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='网格员小网格分配范围表';

-- =====================================================
-- 三、初始化策略数据
-- =====================================================
INSERT IGNORE INTO `tag_followup_policy`
    (`tag_code`, `tag_name`, `followup_interval_days`, `risk_threshold`, `alert_risk_level`, `status`)
VALUES
    ('mental_disorder',      '精神障碍',     7,  80, 'urgent', 1),
    ('disabled',             '失能',         14, 70, 'high',   1),
    ('living_alone',         '独居',         14, 60, 'high',   1),
    ('cognitive_impairment', '认知障碍',     10, 75, 'urgent', 1);

-- =====================================================
-- 四、扩展 grid_community 示例数据（三级结构）
-- =====================================================
-- 在已有社区(id=4)下新建小区和楼栋示例
INSERT IGNORE INTO `grid_community` (`id`, `parent_id`, `name`, `code`, `level`, `sort_order`) VALUES
(7,  4, '阳光小区',         'BJ-HD-ZGC-KXY-SQ',    5, 1),
(8,  4, '翠湖小区',         'BJ-HD-ZGC-KXY-CH',    5, 2),
(9,  7, '阳光小区1号楼',    'BJ-HD-ZGC-KXY-SQ-01', 6, 1),
(10, 7, '阳光小区2号楼',    'BJ-HD-ZGC-KXY-SQ-02', 6, 2),
(11, 8, '翠湖小区A座',      'BJ-HD-ZGC-KXY-CH-A',  6, 1);

-- =====================================================
-- 五、dict_data 补充标签字典
-- =====================================================
INSERT IGNORE INTO `dict_data`
    (`dict_type`, `dict_code`, `dict_value`, `dict_label`, `sort_order`, `status`)
VALUES
    ('key_tag_code', 'mental_disorder',      'mental_disorder',      '精神障碍', 1, 1),
    ('key_tag_code', 'disabled',             'disabled',             '失能',     2, 1),
    ('key_tag_code', 'living_alone',         'living_alone',         '独居',     3, 1),
    ('key_tag_code', 'cognitive_impairment', 'cognitive_impairment', '认知障碍', 4, 1),
    ('mental_incident_type', 'aggressive',   'aggressive',   '攻击性行为', 1, 1),
    ('mental_incident_type', 'hallucination','hallucination','幻觉',       2, 1),
    ('mental_incident_type', 'delusion',     'delusion',     '妄想',       3, 1),
    ('mental_incident_type', 'lost_contact', 'lost_contact', '失联',       4, 1),
    ('mental_incident_type', 'other',        'other',        '其他',       5, 1),
    ('mental_risk_level', 'low',    'low',    '低风险', 1, 1),
    ('mental_risk_level', 'medium', 'medium', '中风险', 2, 1),
    ('mental_risk_level', 'high',   'high',   '高风险', 3, 1),
    ('mental_risk_level', 'urgent', 'urgent', '紧急',   4, 1);
