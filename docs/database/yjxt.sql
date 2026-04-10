-- =====================================================
-- 老年人慢性病监测预警系统 - 完整数据库初始化脚本
-- 数据库: MySQL 8.0+
-- 字符集: utf8mb4
-- 版本: yjxt 完整版（合并 init + v2-v7）
-- =====================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS yjxt DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE yjxt;

-- =====================================================
-- 1. 系统用户表 (sys_user)
-- =====================================================
CREATE TABLE IF NOT EXISTS `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码（加密）',
    `real_name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
    `id_card` VARCHAR(18) COMMENT '身份证号',
    `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
    `email` VARCHAR(100) COMMENT '邮箱',
    `gender` TINYINT DEFAULT 0 COMMENT '性别（0-未知，1-男，2-女）',
    `birth_date` DATE COMMENT '出生日期',
    `avatar` VARCHAR(255) COMMENT '头像URL',
    `role_id` BIGINT COMMENT '角色ID',
    `role_code` VARCHAR(20) NOT NULL COMMENT '角色编码（family-家属，followup-随访人员，doctor-医生，admin-管理员）',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0-禁用，1-启用）',
    `last_login_time` DATETIME COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) COMMENT '最后登录IP',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志（0-未删除，1-已删除）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_phone` (`phone`),
    KEY `idx_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- =====================================================
-- 2. 系统角色表 (sys_role)
-- =====================================================
CREATE TABLE IF NOT EXISTS `sys_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码',
    `description` VARCHAR(200) COMMENT '角色描述',
    `sort_order` INT DEFAULT 0 COMMENT '排序号',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0-禁用，1-启用）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统角色表';

-- =====================================================
-- 3. 系统权限表 (sys_permission) - 树形结构
-- =====================================================
CREATE TABLE IF NOT EXISTS `sys_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父级ID',
    `perm_name` VARCHAR(50) NOT NULL COMMENT '权限名称',
    `perm_code` VARCHAR(100) NOT NULL COMMENT '权限编码',
    `perm_type` TINYINT NOT NULL COMMENT '权限类型（1-目录，2-菜单，3-按钮）',
    `path` VARCHAR(200) COMMENT '路由路径',
    `component` VARCHAR(200) COMMENT '组件路径',
    `icon` VARCHAR(50) COMMENT '图标',
    `sort_order` INT DEFAULT 0 COMMENT '排序号',
    `visible` TINYINT DEFAULT 1 COMMENT '是否可见（0-隐藏，1-显示）',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0-禁用，1-启用）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统权限表（树形结构）';

-- =====================================================
-- 4. 角色权限关联表 (sys_role_permission)
-- =====================================================
CREATE TABLE IF NOT EXISTS `sys_role_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT NOT NULL COMMENT '权限ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_perm` (`role_id`, `permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';

-- =====================================================
-- 5. 社区网格表 (grid_community) - 树形结构
-- =====================================================
CREATE TABLE IF NOT EXISTS `grid_community` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父级ID',
    `name` VARCHAR(100) NOT NULL COMMENT '社区名称',
    `code` VARCHAR(50) NOT NULL COMMENT '社区编码',
    `level` TINYINT DEFAULT 1 COMMENT '层级（1-省/市，2-区/县，3-街道，4-社区，5-小区，6-楼栋）',
    `address` VARCHAR(255) COMMENT '详细地址',
    `leader_name` VARCHAR(50) COMMENT '负责人姓名',
    `leader_phone` VARCHAR(20) COMMENT '负责人电话',
    `sort_order` INT DEFAULT 0 COMMENT '排序号',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0-禁用，1-启用）',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='社区网格表（树形结构）';

-- =====================================================
-- 6. 网格员表 (grid_worker)
-- =====================================================
CREATE TABLE IF NOT EXISTS `grid_worker` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '关联用户ID',
    `community_id` BIGINT NOT NULL COMMENT '所属社区ID',
    `worker_no` VARCHAR(50) COMMENT '工号',
    `work_area` VARCHAR(255) COMMENT '负责区域描述',
    `entry_date` DATE COMMENT '入职日期',
    `qualification` VARCHAR(100) COMMENT '资质证书',
    `worker_level` TINYINT NOT NULL DEFAULT 1 COMMENT '网格员级别(1-社区级管理员/2-小区级网格员)',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0-离职，1-在职）',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_community_id` (`community_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='网格员表';

-- =====================================================
-- 7. 老年人档案表 (elderly_info)
-- =====================================================
CREATE TABLE IF NOT EXISTS `elderly_info` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name` VARCHAR(50) NOT NULL COMMENT '姓名',
    `gender` TINYINT DEFAULT 1 COMMENT '性别（1-男，2-女）',
    `birth_date` DATE NOT NULL COMMENT '出生日期',
    `id_card` VARCHAR(18) NOT NULL COMMENT '身份证号',
    `phone` VARCHAR(20) COMMENT '手机号',
    `emergency_phone` VARCHAR(20) COMMENT '紧急联系电话',
    `community_id` BIGINT COMMENT '所属社区ID',
    `small_grid_id` BIGINT COMMENT '所属小网格ID（社区-小区-楼栋最小单元）',
    `address` VARCHAR(255) COMMENT '详细地址',
    `grid_worker_id` BIGINT COMMENT '网格员ID',
    `living_alone` TINYINT DEFAULT 0 COMMENT '是否独居（0-否，1-是）',
    `key_person` TINYINT DEFAULT 0 COMMENT '是否重点人群（0-否，1-是）',
    `person_type` VARCHAR(20) DEFAULT 'elderly' COMMENT '人员类型(elderly-普通老年人/mental_disorder-精神障碍患者)',
    `mental_disease` VARCHAR(50) DEFAULT NULL COMMENT '精神疾病类型(schizophrenia-精神分裂症/bipolar-双相情感障碍/paranoid-偏执性精神病/epilepsy-癫痫所致精神障碍/retardation-精神发育迟滞)',
    `severity_level` TINYINT DEFAULT NULL COMMENT '病情严重程度(1-轻度/2-中度/3-重度)',
    `risk_level` TINYINT DEFAULT NULL COMMENT '危险性等级(0-5级，按国家规范)',
    `need_guardian` TINYINT NOT NULL DEFAULT 0 COMMENT '是否需要监护人(0-否/1-是)',
    `self_care_ability` TINYINT DEFAULT NULL COMMENT '自理能力评估(1-完全自理/2-部分自理/3-不能自理)',
    `avatar` VARCHAR(255) COMMENT '头像URL',
    `health_file_no` VARCHAR(50) COMMENT '健康档案号',
    `blood_type` VARCHAR(10) COMMENT '血型',
    `marital_status` TINYINT COMMENT '婚姻状况（1-已婚，2-未婚，3-丧偶，4-离异）',
    `education` TINYINT COMMENT '文化程度（1-小学及以下，2-初中，3-高中/中专，4-大专及以上）',
    `occupation` VARCHAR(50) COMMENT '职业',
    `insurance_type` TINYINT COMMENT '医保类型（1-城镇职工，2-城乡居民，3-自费，4-其他）',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0-已归档，1-在管）',
    `remark` TEXT COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_id_card` (`id_card`),
    KEY `idx_community_id` (`community_id`),
    KEY `idx_small_grid_id` (`small_grid_id`),
    KEY `idx_grid_worker_id` (`grid_worker_id`),
    KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='老年人档案表';

-- =====================================================
-- 8. 慢性病类型表 (disease_type) - 树形结构
-- =====================================================
CREATE TABLE IF NOT EXISTS `disease_type` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父级ID',
    `name` VARCHAR(100) NOT NULL COMMENT '疾病名称',
    `code` VARCHAR(50) NOT NULL COMMENT '疾病编码',
    `level` TINYINT NOT NULL COMMENT '层级',
    `description` TEXT COMMENT '描述',
    `sort_order` INT DEFAULT 0 COMMENT '排序号',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0-禁用，1-启用）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='慢性病类型表（树形结构）';

-- =====================================================
-- 9. 老年人慢性病关联表 (elderly_chronic_disease)
-- =====================================================
CREATE TABLE IF NOT EXISTS `elderly_chronic_disease` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elderly_id` BIGINT NOT NULL COMMENT '老年人ID',
    `disease_type_id` BIGINT NOT NULL COMMENT '慢性病类型ID',
    `diagnosis_date` DATE COMMENT '确诊日期',
    `diagnosis_hospital` VARCHAR(100) COMMENT '确诊医院',
    `severity` TINYINT DEFAULT 1 COMMENT '严重程度（1-轻度，2-中度，3-重度）',
    `current_status` TINYINT DEFAULT 1 COMMENT '当前状态（1-稳定，2-控制中，3-恶化）',
    `treatment_plan` TEXT COMMENT '治疗方案',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_elderly_id` (`elderly_id`),
    KEY `idx_disease_type_id` (`disease_type_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='老年人慢性病关联表';

-- =====================================================
-- 10. 家属绑定表 (family_binding)
-- =====================================================
CREATE TABLE IF NOT EXISTS `family_binding` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `family_user_id` BIGINT NOT NULL COMMENT '家属用户ID',
    `elderly_id` BIGINT NOT NULL COMMENT '老年人ID',
    `relationship` VARCHAR(20) NOT NULL COMMENT '关系（子女、配偶、亲属等）',
    `is_primary` TINYINT DEFAULT 0 COMMENT '是否主要联系人（0-否，1-是）',
    `bindtime` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '绑定时间',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0-解绑，1-绑定中）',
    `auth_status` TINYINT DEFAULT 0 COMMENT '授权确认状态（0-待确认，1-已确认，2-已拒绝）',
    `confirm_time` DATETIME COMMENT '确认时间',
    `can_fill_report` TINYINT DEFAULT 1 COMMENT '代填报权限（0-无，1-有）',
    `can_receive_alert` TINYINT DEFAULT 1 COMMENT '接收预警权限（0-无，1-有）',
    `can_view_medical_order` TINYINT DEFAULT 1 COMMENT '查看医嘱权限（0-无，1-有）',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_family_user_id` (`family_user_id`),
    KEY `idx_elderly_id` (`elderly_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='家属绑定表';

-- =====================================================
-- 11. 健康记录表 (health_record)
-- =====================================================
CREATE TABLE IF NOT EXISTS `health_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elderly_id` BIGINT NOT NULL COMMENT '老年人ID',
    `blood_pressure_high` INT COMMENT '收缩压（mmHg）',
    `blood_pressure_low` INT COMMENT '舒张压（mmHg）',
    `blood_sugar` DECIMAL(5,2) COMMENT '血糖（mmol/L）',
    `blood_sugar_type` TINYINT DEFAULT 1 COMMENT '血糖类型（1-空腹，2-餐后）',
    `heart_rate` INT COMMENT '心率（次/分）',
    `temperature` DECIMAL(4,1) COMMENT '体温（℃）',
    `blood_oxygen` INT COMMENT '血氧饱和度（%）',
    `weight` DECIMAL(5,2) COMMENT '体重（kg）',
    `height` DECIMAL(5,2) COMMENT '身高（cm）',
    `bmi` DECIMAL(4,1) COMMENT 'BMI',
    `record_time` DATETIME NOT NULL COMMENT '记录时间',
    `data_source` TINYINT DEFAULT 1 COMMENT '数据来源（1-家属填报，2-随访采集，3-设备上传）',
    `recorder_id` BIGINT COMMENT '填报人ID',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_elderly_id` (`elderly_id`),
    KEY `idx_record_time` (`record_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='健康记录表';

-- =====================================================
-- 12. 用药记录表 (medication_record)
-- =====================================================
CREATE TABLE IF NOT EXISTS `medication_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elderly_id` BIGINT NOT NULL COMMENT '老年人ID',
    `medicine_name` VARCHAR(100) NOT NULL COMMENT '药品名称',
    `medicine_type` VARCHAR(50) COMMENT '药品类型',
    `dosage` VARCHAR(50) NOT NULL COMMENT '剂量',
    `frequency` VARCHAR(50) NOT NULL COMMENT '服用频次（如：每日3次）',
    `usage_method` VARCHAR(100) COMMENT '用法（如：饭后服用）',
    `start_date` DATE COMMENT '开始日期',
    `end_date` DATE COMMENT '结束日期',
    `prescriber` VARCHAR(50) COMMENT '开药医生',
    `hospital` VARCHAR(100) COMMENT '开药医院',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0-停用，1-使用中）',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_elderly_id` (`elderly_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用药记录表';

-- =====================================================
-- 13. 症状记录表 (symptom_record)
-- =====================================================
CREATE TABLE IF NOT EXISTS `symptom_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elderly_id` BIGINT NOT NULL COMMENT '老年人ID',
    `symptom_type` VARCHAR(50) NOT NULL COMMENT '症状类型（头晕、胸闷、乏力等）',
    `description` TEXT COMMENT '症状描述',
    `severity` TINYINT DEFAULT 1 COMMENT '严重程度（1-轻微，2-中等，3-严重）',
    `onset_time` DATETIME COMMENT '发作时间',
    `duration` VARCHAR(50) COMMENT '持续时间',
    `trigger_factor` VARCHAR(255) COMMENT '诱发因素',
    `relief_method` VARCHAR(255) COMMENT '缓解方式',
    `reporter_id` BIGINT COMMENT '上报人ID',
    `is_urgent` TINYINT DEFAULT 0 COMMENT '是否紧急上报（0-否，1-是）',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_elderly_id` (`elderly_id`),
    KEY `idx_onset_time` (`onset_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='症状记录表';

-- =====================================================
-- 14. 预警规则表 (alert_rule)
-- =====================================================
CREATE TABLE IF NOT EXISTS `alert_rule` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `rule_name` VARCHAR(100) NOT NULL COMMENT '规则名称',
    `disease_type_id` BIGINT COMMENT '关联慢性病类型ID',
    `indicator` VARCHAR(50) NOT NULL COMMENT '监测指标（blood_pressure_high, blood_sugar等）',
    `operator` VARCHAR(20) NOT NULL COMMENT '比较运算符（gt, lt, gte, lte, eq, between）',
    `threshold_min` DECIMAL(10,2) COMMENT '最小阈值',
    `threshold_max` DECIMAL(10,2) COMMENT '最大阈值',
    `risk_level` VARCHAR(20) NOT NULL COMMENT '风险等级（low, medium, high）',
    `alert_message` VARCHAR(255) COMMENT '预警消息模板',
    `suggestion` TEXT COMMENT '处理建议',
    `priority` INT DEFAULT 0 COMMENT '优先级',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0-禁用，1-启用）',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_disease_type_id` (`disease_type_id`),
    KEY `idx_indicator` (`indicator`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预警规则表';

-- =====================================================
-- 15. 预警事件表 (alert_event)
-- =====================================================
CREATE TABLE IF NOT EXISTS `alert_event` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elderly_id` BIGINT NOT NULL COMMENT '老年人ID',
    `rule_id` BIGINT COMMENT '预警规则ID',
    `health_record_id` BIGINT COMMENT '关联健康记录ID',
    `alert_type` VARCHAR(50) NOT NULL COMMENT '预警类型（blood_pressure, blood_sugar, heart_rate等）',
    `risk_level` VARCHAR(20) NOT NULL COMMENT '风险等级（low, medium, high）',
    `title` VARCHAR(100) NOT NULL COMMENT '预警标题',
    `description` TEXT COMMENT '预警描述',
    `trigger_value` VARCHAR(50) COMMENT '触发值',
    `threshold_range` VARCHAR(50) COMMENT '阈值范围',
    `alert_time` DATETIME NOT NULL COMMENT '预警时间',
    `alert_source` VARCHAR(20) DEFAULT 'system' COMMENT '预警来源：system-系统自动/grid_report-网格员上报',
    `report_worker_id` BIGINT DEFAULT NULL COMMENT '上报网格员ID',
    `status` TINYINT DEFAULT 0 COMMENT '状态（0-待处理，1-处理中，2-已完成，3-已关闭）',
    `ai_assessment` TEXT COMMENT 'AI评估结果',
    `ai_suggestion` TEXT COMMENT 'AI建议',
    `last_handle_time` DATETIME COMMENT '最后处理时间',
    `close_time` DATETIME COMMENT '关闭时间',
    `close_reason` VARCHAR(255) COMMENT '关闭原因',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_elderly_id` (`elderly_id`),
    KEY `idx_alert_time` (`alert_time`),
    KEY `idx_status` (`status`),
    KEY `idx_risk_level` (`risk_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预警事件表';

-- =====================================================
-- 16. 预警处置表 (alert_handle)
-- =====================================================
CREATE TABLE IF NOT EXISTS `alert_handle` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `alert_id` BIGINT NOT NULL COMMENT '预警事件ID',
    `handler_id` BIGINT NOT NULL COMMENT '处理人ID',
    `handler_type` VARCHAR(20) NOT NULL COMMENT '处理人类型（followup-随访人员，doctor-医生）',
    `handle_type` VARCHAR(50) NOT NULL COMMENT '处置类型（confirm-确认，contact-联系，visit-上门，refer-转诊）',
    `handle_content` TEXT COMMENT '处置内容',
    `handle_result` VARCHAR(255) COMMENT '处置结果',
    `handle_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '处置时间',
    `next_action` VARCHAR(255) COMMENT '下一步行动',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_alert_id` (`alert_id`),
    KEY `idx_handler_id` (`handler_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预警处置表';

-- =====================================================
-- 17. 随访任务表 (followup_task)
-- =====================================================
CREATE TABLE IF NOT EXISTS `followup_task` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elderly_id` BIGINT NOT NULL COMMENT '老年人ID',
    `worker_id` BIGINT NOT NULL COMMENT '随访人员ID',
    `task_type` TINYINT NOT NULL COMMENT '任务类型（1-定期随访，2-异常随访，3-用药随访，4-健康评估）',
    `task_source` TINYINT DEFAULT 1 COMMENT '任务来源（1-系统自动，2-人工创建，3-预警触发）',
    `alert_id` BIGINT COMMENT '关联预警ID',
    `plan_time` DATETIME NOT NULL COMMENT '计划随访时间',
    `actual_time` DATETIME COMMENT '实际随访时间',
    `status` TINYINT DEFAULT 0 COMMENT '状态（0-待执行，1-执行中，2-已完成，3-已取消）',
    `priority` TINYINT DEFAULT 1 COMMENT '优先级（1-普通，2-重要，3-高优先级）',
    `task_scene` VARCHAR(50) NULL COMMENT '任务场景（normal/key_population/mental_risk）',
    `description` TEXT COMMENT '任务说明',
    `complete_remark` VARCHAR(500) COMMENT '完成备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_elderly_id` (`elderly_id`),
    KEY `idx_worker_id` (`worker_id`),
    KEY `idx_plan_time` (`plan_time`),
    KEY `idx_status` (`status`),
    KEY `idx_task_scene` (`task_scene`),
    KEY `idx_priority` (`priority`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='随访任务表';

-- =====================================================
-- 18. 随访记录表 (followup_record)
-- =====================================================
CREATE TABLE IF NOT EXISTS `followup_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `task_id` BIGINT COMMENT '随访任务ID',
    `elderly_id` BIGINT NOT NULL COMMENT '老年人ID',
    `worker_id` BIGINT NOT NULL COMMENT '随访人员ID',
    `followup_method` TINYINT NOT NULL COMMENT '随访方式（1-电话，2-上门，3-视频）',
    `followup_time` DATETIME NOT NULL COMMENT '随访时间',
    `health_status` TINYINT COMMENT '健康状况评价（1-良好，2-一般，3-较差）',
    `medication_compliance` TINYINT COMMENT '用药依从性（1-良好，2-一般，3-较差）',
    `lifestyle_status` TINYINT COMMENT '生活方式评价（1-良好，2-一般，3-较差）',
    `mental_status` TINYINT COMMENT '心理状态评价（1-良好，2-一般，3-较差）',
    `content` TEXT COMMENT '随访内容',
    `suggestion` TEXT COMMENT '健康指导建议',
    `problems` TEXT COMMENT '发现的问题',
    `measures` TEXT COMMENT '处理措施',
    `next_followup_advice` VARCHAR(255) COMMENT '下次随访建议',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_task_id` (`task_id`),
    KEY `idx_elderly_id` (`elderly_id`),
    KEY `idx_worker_id` (`worker_id`),
    KEY `idx_followup_time` (`followup_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='随访记录表';

-- =====================================================
-- 19. 数据字典表 (dict_data) - 树形结构
-- =====================================================
CREATE TABLE IF NOT EXISTS `dict_data` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父级ID',
    `dict_type` VARCHAR(50) NOT NULL COMMENT '字典类型',
    `dict_code` VARCHAR(50) NOT NULL COMMENT '字典编码',
    `dict_value` VARCHAR(100) NOT NULL COMMENT '字典值',
    `dict_label` VARCHAR(100) NOT NULL COMMENT '字典标签',
    `level` TINYINT DEFAULT 1 COMMENT '层级',
    `sort_order` INT DEFAULT 0 COMMENT '排序号',
    `css_class` VARCHAR(50) COMMENT 'CSS类名',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0-禁用，1-启用）',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_dict_type` (`dict_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='数据字典表（树形结构）';

-- =====================================================
-- 19.1 重点人群标签表 (elderly_tag)
-- =====================================================
CREATE TABLE IF NOT EXISTS `elderly_tag` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elderly_id` BIGINT NOT NULL COMMENT '老人ID',
    `tag_code` VARCHAR(50) NOT NULL COMMENT '标签编码(mental_disorder/disabled/living_alone/cognitive_impairment)',
    `tag_name` VARCHAR(50) NOT NULL COMMENT '标签名称',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0-停用，1-启用）',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_elderly_id` (`elderly_id`),
    KEY `idx_tag_code` (`tag_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='老人重点标签表';

-- =====================================================
-- 19.2 标签随访策略表 (tag_followup_policy)
-- =====================================================
CREATE TABLE IF NOT EXISTS `tag_followup_policy` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `tag_code` VARCHAR(50) NOT NULL COMMENT '标签编码',
    `tag_name` VARCHAR(50) NOT NULL COMMENT '标签名称',
    `followup_interval_days` INT DEFAULT 30 COMMENT '随访间隔（天）',
    `risk_threshold` INT DEFAULT 60 COMMENT '风险阈值（0-100）',
    `alert_risk_level` VARCHAR(20) DEFAULT 'high' COMMENT '预警风险等级（low/medium/high/urgent）',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0-停用，1-启用）',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_tag_code` (`tag_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='标签随访策略表';

-- =====================================================
-- 19.3 精神状态评估记录表 (mental_assessment)
-- =====================================================
CREATE TABLE IF NOT EXISTS `mental_assessment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elderly_id` BIGINT NOT NULL COMMENT '老人ID',
    `assessor_id` BIGINT COMMENT '评估人ID',
    `emotion_stability` TINYINT COMMENT '情绪稳定性评分（1最好-5最差）',
    `sleep_quality` TINYINT COMMENT '睡眠质量评分（1最好-5最差）',
    `impulse_behavior` TINYINT COMMENT '冲动行为评分（1最好-5最差）',
    `cognitive_status` TINYINT COMMENT '定向力/认知评分（1最好-5最差）',
    `mental_risk_level` VARCHAR(20) DEFAULT 'low' COMMENT '精神风险等级（low/medium/high/urgent）',
    `assessment_time` DATETIME NOT NULL COMMENT '评估时间',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_elderly_id` (`elderly_id`),
    KEY `idx_assessment_time` (`assessment_time`),
    KEY `idx_mental_risk_level` (`mental_risk_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='精神状态评估记录表';

-- =====================================================
-- 19.4 精神异常事件上报表 (mental_incident_report)
-- =====================================================
CREATE TABLE IF NOT EXISTS `mental_incident_report` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elderly_id` BIGINT NOT NULL COMMENT '老人ID',
    `reporter_id` BIGINT COMMENT '上报人ID',
    `incident_type` VARCHAR(50) COMMENT '异常类型（aggressive/hallucination/delusion/lost_contact/other）',
    `severity_level` VARCHAR(20) DEFAULT 'high' COMMENT '严重级别（low/medium/high/urgent）',
    `urgent` TINYINT DEFAULT 0 COMMENT '是否紧急（0-否，1-是）',
    `incident_time` DATETIME COMMENT '发生时间',
    `description` TEXT COMMENT '事件描述',
    `status` TINYINT DEFAULT 0 COMMENT '处置状态（0-待处理，1-处理中，2-已处理）',
    `handler_id` BIGINT DEFAULT NULL COMMENT '处理人ID',
    `handle_remark` VARCHAR(500) DEFAULT NULL COMMENT '处理备注',
    `handle_time` DATETIME DEFAULT NULL COMMENT '处理时间',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_elderly_id` (`elderly_id`),
    KEY `idx_incident_time` (`incident_time`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='精神异常事件上报表';

-- =====================================================
-- 19.5 网格员小网格分配范围表 (worker_grid_scope)
-- =====================================================
CREATE TABLE IF NOT EXISTS `worker_grid_scope` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `worker_id` BIGINT NOT NULL COMMENT '网格员ID（grid_worker.id）',
    `small_grid_id` BIGINT NOT NULL COMMENT '小网格ID（grid_community.id）',
    `primary_flag` TINYINT DEFAULT 0 COMMENT '主责标记（0-否，1-是）',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0-停用，1-启用）',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_worker_id` (`worker_id`),
    KEY `idx_small_grid_id` (`small_grid_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='网格员小网格分配范围表';

-- =====================================================
-- 19.6 字典类型表 (dict_type)
-- =====================================================
CREATE TABLE IF NOT EXISTS `dict_type` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `dict_type` VARCHAR(100) NOT NULL COMMENT '字典类型',
    `dict_name` VARCHAR(100) NOT NULL COMMENT '字典名称',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态(0-停用/1-启用)',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建人',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新人',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-正常/1-删除)',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_dict_type` (`dict_type`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典类型表';

CREATE TABLE IF NOT EXISTS `grid_report` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `elderly_id` BIGINT NOT NULL COMMENT '老年人ID',
    `report_worker_id` BIGINT NOT NULL COMMENT '上报网格员ID',
    `report_type` VARCHAR(20) NOT NULL COMMENT '类型：disease-病情上报/referral-转诊申请/urgent-紧急求助',
    `disease_category` VARCHAR(20) COMMENT '疾病类别：mental-精神类/chronic-慢性病类',
    `report_content` VARCHAR(500) NOT NULL COMMENT '上报内容',
    `urgency_level` TINYINT DEFAULT 1 COMMENT '紧急程度：1-普通 2-紧急 3-特急',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0-待处理 1-处理中 2-已完成 3-已拒绝',
    `handler_id` BIGINT COMMENT '处理人ID（社区管理员）',
    `handle_result` VARCHAR(500) COMMENT '处理结果',
    `handle_time` DATETIME COMMENT '处理时间',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建人ID',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新人ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    KEY `idx_elderly_id` (`elderly_id`),
    KEY `idx_report_worker_id` (`report_worker_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='网格员上报记录表';

-- =====================================================
-- 21. 操作日志表 (operation_log)
-- =====================================================
CREATE TABLE IF NOT EXISTS `operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT COMMENT '操作用户ID',
    `username` VARCHAR(50) COMMENT '操作用户名',
    `operation` VARCHAR(100) NOT NULL COMMENT '操作类型',
    `method` VARCHAR(200) COMMENT '请求方法',
    `request_url` VARCHAR(255) COMMENT '请求URL',
    `request_method` VARCHAR(10) COMMENT '请求方式',
    `request_params` TEXT COMMENT '请求参数',
    `response_result` TEXT COMMENT '响应结果',
    `ip` VARCHAR(50) COMMENT 'IP地址',
    `location` VARCHAR(100) COMMENT '操作地点',
    `browser` VARCHAR(100) COMMENT '浏览器',
    `os` VARCHAR(100) COMMENT '操作系统',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0-失败，1-成功）',
    `error_msg` TEXT COMMENT '错误信息',
    `cost_time` BIGINT COMMENT '耗时（毫秒）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- =====================================================
-- 21. 工作日志表 (work_log)
-- =====================================================
CREATE TABLE IF NOT EXISTS `work_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `worker_id` BIGINT NOT NULL COMMENT '随访人员ID',
    `log_date` DATE NOT NULL COMMENT '日志日期',
    `log_type` TINYINT DEFAULT 1 COMMENT '日志类型（1-日常工作，2-随访记录，3-上门服务，4-会议培训，5-其他）',
    `title` VARCHAR(100) NOT NULL COMMENT '日志标题',
    `content` TEXT COMMENT '日志内容',
    `work_duration` INT COMMENT '工作时长（分钟）',
    `service_count` INT DEFAULT 0 COMMENT '服务人数',
    `followup_count` INT DEFAULT 0 COMMENT '随访次数',
    `visit_count` INT DEFAULT 0 COMMENT '上门次数',
    `problems` TEXT COMMENT '问题与困难',
    `next_plan` TEXT COMMENT '明日计划',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_worker_id` (`worker_id`),
    KEY `idx_log_date` (`log_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工作日志表';

-- =====================================================
-- 22. 诊疗记录表 (medical_record)
-- =====================================================
CREATE TABLE IF NOT EXISTS `medical_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elderly_id` BIGINT NOT NULL COMMENT '老年人ID（患者ID）',
    `doctor_id` BIGINT NOT NULL COMMENT '医生ID',
    `record_type` TINYINT DEFAULT 1 COMMENT '诊疗类型（1-门诊，2-复诊，3-会诊，4-远程诊疗，5-上门诊疗）',
    `visit_time` DATETIME NOT NULL COMMENT '就诊时间',
    `chief_complaint` TEXT COMMENT '主诉',
    `present_illness` TEXT COMMENT '现病史',
    `past_history` TEXT COMMENT '既往病史',
    `physical_exam` TEXT COMMENT '体格检查',
    `auxiliary_exam` TEXT COMMENT '辅助检查',
    `diagnosis` TEXT COMMENT '诊断结果',
    `diagnosis_code` VARCHAR(50) COMMENT '诊断编码（ICD-10）',
    `treatment_plan` TEXT COMMENT '治疗方案',
    `prescription` TEXT COMMENT '处方信息（JSON格式）',
    `doctor_advice` TEXT COMMENT '医嘱',
    `followup_advice` VARCHAR(500) COMMENT '随访建议',
    `next_visit_time` DATETIME COMMENT '下次复诊时间',
    `attachments` TEXT COMMENT '附件（JSON数组，检查报告等）',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0-草稿，1-已提交，2-已审核）',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_elderly_id` (`elderly_id`),
    KEY `idx_doctor_id` (`doctor_id`),
    KEY `idx_visit_time` (`visit_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='诊疗记录表';

-- =====================================================
-- 23. 医嘱表 (medical_order)
-- =====================================================
CREATE TABLE IF NOT EXISTS `medical_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elderly_id` BIGINT NOT NULL COMMENT '老年人ID（患者ID）',
    `doctor_id` BIGINT NOT NULL COMMENT '医生ID',
    `record_id` BIGINT COMMENT '关联诊疗记录ID',
    `order_type` TINYINT DEFAULT 1 COMMENT '医嘱类型（1-长期医嘱，2-临时医嘱，3-出院医嘱）',
    `content` TEXT COMMENT '医嘱内容',
    `medicine_name` VARCHAR(100) COMMENT '用药名称',
    `dosage` VARCHAR(50) COMMENT '剂量',
    `frequency` VARCHAR(50) COMMENT '频次（每日几次）',
    `usage` VARCHAR(100) COMMENT '用法',
    `start_time` DATETIME COMMENT '开始时间',
    `end_time` DATETIME COMMENT '结束时间',
    `status` TINYINT DEFAULT 0 COMMENT '状态（0-已开立，1-执行中，2-已停止，3-已完成）',
    `execute_note` TEXT COMMENT '执行说明',
    `stop_reason` VARCHAR(255) COMMENT '停止原因',
    `stop_time` DATETIME COMMENT '停止时间',
    `followup_frequency` VARCHAR(50) COMMENT '建议随访频率',
    `frequency_adjust_reason` VARCHAR(255) COMMENT '随访频率调整原因',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_elderly_id` (`elderly_id`),
    KEY `idx_doctor_id` (`doctor_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='医嘱表';

-- =====================================================
-- 24. 问诊表 (consultation)
-- =====================================================
CREATE TABLE IF NOT EXISTS `consultation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elderly_id` BIGINT NOT NULL COMMENT '老年人ID（患者ID）',
    `family_id` BIGINT NOT NULL COMMENT '家属ID（发起人）',
    `doctor_id` BIGINT COMMENT '医生ID',
    `consultation_type` TINYINT DEFAULT 1 COMMENT '问诊类型（1-图文问诊，2-视频问诊，3-电话问诊）',
    `chief_complaint` TEXT COMMENT '主诉/问题描述',
    `symptoms` TEXT COMMENT '症状描述',
    `images` TEXT COMMENT '附件图片（JSON数组）',
    `status` TINYINT DEFAULT 0 COMMENT '状态（0-待接诊，1-进行中，2-已完成，3-已取消）',
    `start_time` DATETIME COMMENT '开始时间',
    `end_time` DATETIME COMMENT '结束时间',
    `diagnosis` TEXT COMMENT '诊断结论',
    `suggestion` TEXT COMMENT '处理建议',
    `prescription` TEXT COMMENT '处方信息',
    `cancel_reason` VARCHAR(255) COMMENT '取消原因',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_elderly_id` (`elderly_id`),
    KEY `idx_family_id` (`family_id`),
    KEY `idx_doctor_id` (`doctor_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='问诊表';

-- =====================================================
-- 25. 问诊消息表 (consultation_message)
-- =====================================================
CREATE TABLE IF NOT EXISTS `consultation_message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `consultation_id` BIGINT NOT NULL COMMENT '问诊ID',
    `sender_id` BIGINT NOT NULL COMMENT '发送人ID',
    `sender_type` TINYINT NOT NULL COMMENT '发送人类型（1-家属，2-医生）',
    `message_type` TINYINT DEFAULT 1 COMMENT '消息类型（1-文字，2-图片，3-语音）',
    `content` TEXT COMMENT '消息内容',
    `attachment_url` VARCHAR(500) COMMENT '附件URL',
    `send_time` DATETIME NOT NULL COMMENT '发送时间',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读（0-未读，1-已读）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_consultation_id` (`consultation_id`),
    KEY `idx_sender_id` (`sender_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='问诊消息表';

-- =====================================================
-- 26. 系统配置表 (system_config)
-- =====================================================
CREATE TABLE IF NOT EXISTS `system_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `category` VARCHAR(50) NOT NULL COMMENT '配置分类（basic-基础，alert-预警，security-安全，backup-备份）',
    `config_key` VARCHAR(100) NOT NULL COMMENT '配置键',
    `config_value` TEXT COMMENT '配置值',
    `config_name` VARCHAR(100) COMMENT '配置名称',
    `description` VARCHAR(500) COMMENT '配置描述',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`),
    KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- =====================================================
-- 27. 备份记录表 (backup_record)
-- =====================================================
CREATE TABLE IF NOT EXISTS `backup_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `file_name` VARCHAR(255) NOT NULL COMMENT '备份文件名',
    `file_path` VARCHAR(500) COMMENT '备份文件路径',
    `file_size` BIGINT COMMENT '文件大小（字节）',
    `backup_type` TINYINT DEFAULT 1 COMMENT '备份类型（1-手动备份，2-自动备份）',
    `status` TINYINT DEFAULT 0 COMMENT '状态（0-备份中，1-成功，2-失败）',
    `description` VARCHAR(500) COMMENT '备份内容描述',
    `error_msg` TEXT COMMENT '错误信息',
    `operator_id` BIGINT COMMENT '操作人ID',
    `operator_name` VARCHAR(50) COMMENT '操作人姓名',
    `backup_time` DATETIME COMMENT '备份时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_backup_time` (`backup_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='备份记录表';

-- =====================================================
-- 28. 上门服务表 (home_service)
-- =====================================================
CREATE TABLE IF NOT EXISTS `home_service` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elderly_id` BIGINT NOT NULL COMMENT '老年人ID',
    `worker_id` BIGINT NOT NULL COMMENT '随访人员ID',
    `service_type` TINYINT NOT NULL COMMENT '服务类型（1-健康检查，2-用药指导，3-康复训练，4-心理疏导，5-生活照料，6-其他）',
    `service_source` TINYINT DEFAULT 2 COMMENT '服务来源（1-系统派单，2-人工创建，3-预警触发，4-医生建议）',
    `alert_id` BIGINT COMMENT '关联预警ID',
    `task_id` BIGINT COMMENT '关联随访任务ID',
    `plan_time` DATETIME NOT NULL COMMENT '计划服务时间',
    `start_time` DATETIME COMMENT '实际开始时间',
    `end_time` DATETIME COMMENT '实际结束时间',
    `service_address` VARCHAR(255) COMMENT '服务地址',
    `status` TINYINT DEFAULT 0 COMMENT '状态（0-待服务，1-进行中，2-已完成，3-已取消）',
    `description` TEXT COMMENT '服务描述/计划',
    `service_content` TEXT COMMENT '服务内容记录',
    `service_result` TEXT COMMENT '服务结果',
    `elderly_condition` TEXT COMMENT '老年人状态评估',
    `problems` TEXT COMMENT '发现的问题',
    `suggestions` TEXT COMMENT '后续建议',
    `duration` INT COMMENT '服务时长（分钟）',
    `priority` TINYINT DEFAULT 1 COMMENT '优先级（1-普通，2-重要，3-紧急）',
    `cancel_reason` VARCHAR(255) COMMENT '取消原因',
    `images` TEXT COMMENT '服务影像URL（JSON数组）',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_elderly_id` (`elderly_id`),
    KEY `idx_worker_id` (`worker_id`),
    KEY `idx_plan_time` (`plan_time`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='上门服务表';

-- =====================================================
-- 29. 社区医生关联表 (community_doctor)
-- 说明：建立社区与签约医生的关联关系，用于问诊自动分配
-- =====================================================
CREATE TABLE IF NOT EXISTS `community_doctor` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `community_id` BIGINT NOT NULL COMMENT '社区ID（关联grid_community）',
    `doctor_user_id` BIGINT NOT NULL COMMENT '医生用户ID（关联sys_user）',
    `is_primary` TINYINT DEFAULT 0 COMMENT '是否主责医生（0-否，1-是）',
    `specialty` VARCHAR(100) COMMENT '擅长领域',
    `service_start_date` DATE COMMENT '服务开始日期',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0-停止服务，1-服务中）',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_community_doctor` (`community_id`, `doctor_user_id`),
    KEY `idx_community_id` (`community_id`),
    KEY `idx_doctor_user_id` (`doctor_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='社区医生关联表';

-- =====================================================
-- 药品信息表 (med_drug)
-- =====================================================
CREATE TABLE IF NOT EXISTS `med_drug` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `drug_code` VARCHAR(50) NOT NULL COMMENT '药品编码',
    `drug_name` VARCHAR(100) NOT NULL COMMENT '药品名称',
    `drug_alias` VARCHAR(100) COMMENT '药品别名/通用名',
    `drug_category` VARCHAR(50) NOT NULL COMMENT '药品分类（降压药/降糖药/心血管药/精神类药/其他）',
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
-- 处方单表 (drug_prescription)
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
    `create_by` BIGINT DEFAULT NULL COMMENT '创建人ID',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_payment_order_id` (`payment_order_id`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_trans_no` (`trans_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支付流水表';

-- =====================================================
-- 初始化数据
-- =====================================================

-- 初始化角色
INSERT INTO `sys_role` (`role_name`, `role_code`, `description`, `sort_order`) VALUES
('系统管理员', 'admin', '系统管理员，拥有所有权限', 1),
('医生', 'doctor', '医生角色，负责诊疗和医嘱', 2),
('随访人员', 'followup', '随访人员/网格员，负责随访和数据采集', 3),
('家属', 'family', '家属角色，负责填报老年人健康数据', 4);

-- 初始化管理员账号（密码：123456，明文存储，仅供测试）
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `phone`, `role_code`, `status`) VALUES
('admin', '123456', '系统管理员', '13800000000', 'admin', 1),
('doctor001', '123456', '李医生', '13800000001', 'doctor', 1),
('followup001', '123456', '张护士', '13800000002', 'followup', 1),
('family001', '123456', '王小明', '13800000003', 'family', 1);

-- 初始化社区网格（树形结构示例）
INSERT INTO `grid_community` (`parent_id`, `name`, `code`, `level`, `sort_order`) VALUES
(0, '北京市', 'BJ', 1, 1),
(1, '海淀区', 'BJ-HD', 2, 1),
(2, '中关村街道', 'BJ-HD-ZGC', 3, 1),
(3, '科学院社区', 'BJ-HD-ZGC-KXY', 4, 1),
(4, '科学院社区网格1', 'BJ-HD-ZGC-KXY-01', 5, 1),
(4, '科学院社区网格2', 'BJ-HD-ZGC-KXY-02', 5, 2);

-- 初始化社区医生关联（将李医生分配到科学院社区）
INSERT INTO `community_doctor` (`community_id`, `doctor_user_id`, `is_primary`, `specialty`, `service_start_date`, `status`) VALUES
(4, 2, 1, '慢性病管理', '2024-01-01', 1);

-- 初始化药品目录测试数据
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

-- 初始化字典类型（重点人群/网格上报）
INSERT IGNORE INTO `dict_type` (`dict_type`, `dict_name`, `status`, `remark`) VALUES
('mental_disease_type', '精神疾病类型', 1, '精神障碍患者疾病分类'),
('person_type', '人员类型', 1, '重点人群人员类型'),
('severity_level', '病情严重程度', 1, '病情严重程度分级'),
('worker_level', '网格员级别', 1, '网格员级别分类'),
('report_type', '上报类型', 1, '网格员上报类型'),
('disease_category', '疾病类别', 1, '疾病类别分类'),
('urgency_level', '紧急程度', 1, '紧急程度分级');

-- 初始化重点人群与网格管理字典数据
INSERT IGNORE INTO `dict_data` (`dict_type`, `dict_code`, `dict_value`, `dict_label`, `sort_order`, `status`, `remark`) VALUES
('mental_disease_type', 'schizophrenia', 'schizophrenia', '精神分裂症', 1, 1, '重性精神疾病'),
('mental_disease_type', 'bipolar', 'bipolar', '双相情感障碍', 2, 1, '重性精神疾病'),
('mental_disease_type', 'paranoid', 'paranoid', '偏执性精神病', 3, 1, '重性精神疾病'),
('mental_disease_type', 'schizoaffective', 'schizoaffective', '分裂情感障碍', 4, 1, '重性精神疾病'),
('mental_disease_type', 'epilepsy', 'epilepsy', '癫痫所致精神障碍', 5, 1, '重性精神疾病'),
('mental_disease_type', 'retardation', 'retardation', '精神发育迟滞伴精神障碍', 6, 1, '重性精神疾病'),
('person_type', 'elderly', 'elderly', '普通老年人', 1, 1, '普通老年慢性病患者'),
('person_type', 'mental_disorder', 'mental_disorder', '精神障碍患者', 2, 1, '严重精神障碍患者'),
('severity_level', '1', '1', '轻度', 1, 1, '病情较轻'),
('severity_level', '2', '2', '中度', 2, 1, '病情中等'),
('severity_level', '3', '3', '重度', 3, 1, '病情严重'),
('worker_level', '1', '1', '社区级管理员', 1, 1, '负责整个社区的网格管理'),
('worker_level', '2', '2', '小区级网格员', 2, 1, '负责具体小区/楼栋的网格管理'),
('key_tag_code', 'mental_disorder', 'mental_disorder', '精神障碍', 1, 1, '重点人群标签'),
('key_tag_code', 'disabled', 'disabled', '失能', 2, 1, '重点人群标签'),
('key_tag_code', 'living_alone', 'living_alone', '独居', 3, 1, '重点人群标签'),
('key_tag_code', 'cognitive_impairment', 'cognitive_impairment', '认知障碍', 4, 1, '重点人群标签'),
('key_tag_code', 'mental_mild', 'mental_mild', '精神障碍-轻度', 5, 1, '严重程度标签-轻度'),
('key_tag_code', 'mental_moderate', 'mental_moderate', '精神障碍-中度', 6, 1, '严重程度标签-中度'),
('key_tag_code', 'mental_severe', 'mental_severe', '精神障碍-重度', 7, 1, '严重程度标签-重度'),
('mental_incident_type', 'aggressive', 'aggressive', '攻击性行为', 1, 1, '精神异常事件类型'),
('mental_incident_type', 'hallucination', 'hallucination', '幻觉', 2, 1, '精神异常事件类型'),
('mental_incident_type', 'delusion', 'delusion', '妄想', 3, 1, '精神异常事件类型'),
('mental_incident_type', 'lost_contact', 'lost_contact', '失联', 4, 1, '精神异常事件类型'),
('mental_incident_type', 'other', 'other', '其他', 5, 1, '精神异常事件类型'),
('mental_risk_level', 'low', 'low', '低风险', 1, 1, '精神风险等级'),
('mental_risk_level', 'medium', 'medium', '中风险', 2, 1, '精神风险等级'),
('mental_risk_level', 'high', 'high', '高风险', 3, 1, '精神风险等级'),
('mental_risk_level', 'urgent', 'urgent', '紧急', 4, 1, '精神风险等级'),
('report_type', 'disease', 'disease', '病情上报', 1, 1, '病情复杂需上级处理'),
('report_type', 'referral', 'referral', '转诊申请', 2, 1, '需要转诊到上级医院'),
('report_type', 'urgent', 'urgent', '紧急求助', 3, 1, '紧急情况需要立即处理'),
('disease_category', 'mental', 'mental', '精神类', 1, 1, '精神障碍相关'),
('disease_category', 'chronic', 'chronic', '慢性病类', 2, 1, '慢性病相关'),
('disease_category', 'other', 'other', '其他', 3, 1, '其他疾病'),
('urgency_level', '1', '1', '普通', 1, 1, '普通紧急程度'),
('urgency_level', '2', '2', '紧急', 2, 1, '较紧急'),
('urgency_level', '3', '3', '特急', 3, 1, '非常紧急'),
('key_tag_code', 'disease_schizophrenia', 'disease_schizophrenia', '精神分裂症', 10, 1, '病种标签'),
('key_tag_code', 'disease_bipolar', 'disease_bipolar', '双相情感障碍', 11, 1, '病种标签'),
('key_tag_code', 'disease_paranoid', 'disease_paranoid', '偏执性精神病', 12, 1, '病种标签'),
('key_tag_code', 'disease_schizoaffective', 'disease_schizoaffective', '分裂情感障碍', 13, 1, '病种标签'),
('key_tag_code', 'disease_epilepsy', 'disease_epilepsy', '癫痫所致精神障碍', 14, 1, '病种标签'),
('key_tag_code', 'disease_retardation', 'disease_retardation', '精神发育迟滞', 15, 1, '病种标签');

-- 初始化重点人群随访策略
INSERT INTO `tag_followup_policy` (`tag_code`, `tag_name`, `followup_interval_days`, `risk_threshold`, `alert_risk_level`, `status`) VALUES
('mental_disorder', '精神障碍', 7, 80, 'urgent', 1),
('disabled', '失能', 14, 70, 'high', 1),
('living_alone', '独居', 14, 60, 'high', 1),
('cognitive_impairment', '认知障碍', 10, 75, 'urgent', 1),
('mental_mild', '精神障碍-轻度', 90, 60, 'medium', 1),
('mental_moderate', '精神障碍-中度', 30, 70, 'high', 1),
('mental_severe', '精神障碍-重度', 14, 80, 'urgent', 1),
('disease_schizophrenia', '精神分裂症', 14, 75, 'high', 1),
('disease_bipolar', '双相情感障碍', 30, 70, 'high', 1),
('disease_paranoid', '偏执性精神病', 14, 75, 'high', 1),
('disease_schizoaffective', '分裂情感障碍', 14, 75, 'high', 1),
('disease_epilepsy', '癫痫所致精神障碍', 30, 65, 'medium', 1),
('disease_retardation', '精神发育迟滞', 30, 65, 'medium', 1);

-- 初始化慢性病类型（树形结构示例）
INSERT INTO `disease_type` (`parent_id`, `name`, `code`, `level`, `sort_order`) VALUES
(0, '心血管系统疾病', 'CVD', 1, 1),
(1, '高血压', 'CVD-HBP', 2, 1),
(2, '原发性高血压', 'CVD-HBP-P', 3, 1),
(2, '继发性高血压', 'CVD-HBP-S', 3, 2),
(1, '冠心病', 'CVD-CHD', 2, 2),
(0, '内分泌代谢疾病', 'EMD', 1, 2),
(6, '糖尿病', 'EMD-DM', 2, 1),
(7, '1型糖尿病', 'EMD-DM-T1', 3, 1),
(7, '2型糖尿病', 'EMD-DM-T2', 3, 2),
(0, '呼吸系统疾病', 'RSD', 1, 3),
(10, '慢性阻塞性肺疾病', 'RSD-COPD', 2, 1);

-- 初始化预警规则
INSERT INTO `alert_rule` (`rule_name`, `indicator`, `operator`, `threshold_min`, `threshold_max`, `risk_level`, `alert_message`, `suggestion`) VALUES
('高血压危急值', 'blood_pressure_high', 'gte', 180, NULL, 'high', '收缩压超过180mmHg，达到危急值', '立即就医或拨打急救电话'),
('高血压2级', 'blood_pressure_high', 'between', 140, 180, 'medium', '收缩压在140-180mmHg之间', '建议咨询医生调整用药方案'),
('低血压', 'blood_pressure_high', 'lt', 90, NULL, 'medium', '收缩压低于90mmHg', '注意休息，如有头晕请就医'),
('高血糖危急值', 'blood_sugar', 'gte', 16.7, NULL, 'high', '血糖超过16.7mmol/L', '立即就医检查'),
('高血糖', 'blood_sugar', 'between', 11.1, 16.7, 'medium', '血糖在11.1-16.7mmol/L之间', '建议调整饮食和用药'),
('低血糖', 'blood_sugar', 'lt', 3.9, NULL, 'high', '血糖低于3.9mmol/L', '立即进食含糖食物'),
('心率过快', 'heart_rate', 'gte', 120, NULL, 'medium', '心率超过120次/分', '注意休息，如持续过快请就医'),
('心率过慢', 'heart_rate', 'lt', 50, NULL, 'medium', '心率低于50次/分', '如有头晕等不适请就医');

-- 初始化权限菜单（树形结构示例）
INSERT INTO `sys_permission` (`parent_id`, `perm_name`, `perm_code`, `perm_type`, `path`, `icon`, `sort_order`) VALUES
-- 系统管理
(0, '系统管理', 'system', 1, '/admin', 'Setting', 1),
(1, '用户管理', 'system:user', 2, '/admin/user', 'User', 1),
(2, '用户查询', 'system:user:list', 3, NULL, NULL, 1),
(2, '用户新增', 'system:user:add', 3, NULL, NULL, 2),
(2, '用户修改', 'system:user:edit', 3, NULL, NULL, 3),
(2, '用户删除', 'system:user:delete', 3, NULL, NULL, 4),
(1, '角色管理', 'system:role', 2, '/admin/role', 'UserFilled', 2),
(1, '权限管理', 'system:permission', 2, '/admin/permission', 'Lock', 3),
-- 网格管理
(0, '网格管理', 'grid', 1, '/admin/grid', 'Grid', 2),
(9, '社区管理', 'grid:community', 2, '/admin/community', 'OfficeBuilding', 1),
(9, '网格员管理', 'grid:worker', 2, '/admin/worker', 'Avatar', 2),
-- 慢病管理
(0, '慢病管理', 'disease', 1, '/admin/disease', 'FirstAidKit', 3),
(12, '疾病分类', 'disease:type', 2, '/admin/disease', 'List', 1),
(12, '预警规则', 'disease:rule', 2, '/admin/alert-rule', 'Bell', 2);

-- =====================================================
-- 29. 通知表 (notification)
-- =====================================================
CREATE TABLE IF NOT EXISTS `notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '接收用户ID',
    `notify_type` VARCHAR(20) NOT NULL COMMENT '通知类型（alert-预警通知，task-任务通知，consult-问诊通知，system-系统通知）',
    `title` VARCHAR(200) NOT NULL COMMENT '通知标题',
    `content` TEXT COMMENT '通知内容',
    `biz_id` BIGINT COMMENT '关联业务ID',
    `biz_type` VARCHAR(50) COMMENT '关联业务类型（alert_event, followup_task, consultation等）',
    `priority` TINYINT DEFAULT 1 COMMENT '优先级（1-普通，2-重要，3-紧急）',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读（0-未读，1-已读）',
    `read_time` DATETIME COMMENT '阅读时间',
    `send_time` DATETIME NOT NULL COMMENT '发送时间',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_notify_type` (`notify_type`),
    KEY `idx_is_read` (`is_read`),
    KEY `idx_send_time` (`send_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知表';

-- =====================================================
-- 30. 转诊表 (referral)
-- =====================================================
CREATE TABLE IF NOT EXISTS `referral` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elderly_id` BIGINT NOT NULL COMMENT '老年人ID',
    `doctor_id` BIGINT NOT NULL COMMENT '转诊医生ID',
    `alert_id` BIGINT COMMENT '关联预警ID',
    `referral_type` TINYINT DEFAULT 1 COMMENT '转诊类型（1-门诊转诊，2-急诊转诊，3-住院转诊）',
    `target_hospital` VARCHAR(100) NOT NULL COMMENT '转诊医院',
    `target_department` VARCHAR(50) COMMENT '转诊科室',
    `target_doctor` VARCHAR(50) COMMENT '接诊医生',
    `referral_reason` TEXT COMMENT '转诊原因',
    `diagnosis` TEXT COMMENT '初步诊断',
    `urgency_level` TINYINT DEFAULT 1 COMMENT '紧急程度（1-一般，2-较急，3-紧急）',
    `referral_time` DATETIME NOT NULL COMMENT '转诊时间',
    `expected_time` DATETIME COMMENT '预计就诊时间',
    `status` TINYINT DEFAULT 0 COMMENT '状态（0-待转诊，1-已转诊，2-已接诊，3-已完成，4-已取消）',
    `result` TEXT COMMENT '转诊结果',
    `feedback` TEXT COMMENT '反馈信息',
    `complete_time` DATETIME COMMENT '完成时间',
    `cancel_reason` VARCHAR(255) COMMENT '取消原因',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_elderly_id` (`elderly_id`),
    KEY `idx_doctor_id` (`doctor_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='转诊表';

-- =====================================================
-- 31. 家属反馈表 (alert_family_feedback)
-- =====================================================
CREATE TABLE IF NOT EXISTS `alert_family_feedback` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `alert_id` BIGINT NOT NULL COMMENT '预警事件ID',
    `family_user_id` BIGINT NOT NULL COMMENT '家属用户ID',
    `elderly_id` BIGINT NOT NULL COMMENT '老年人ID',
    `feedback_type` TINYINT DEFAULT 1 COMMENT '反馈类型（1-确认处理结果，2-反馈问题，3-其他）',
    `is_confirmed` TINYINT DEFAULT 0 COMMENT '是否确认（0-未确认，1-已确认）',
    `satisfaction` TINYINT COMMENT '满意度（1-非常满意，2-满意，3-一般，4-不满意，5-非常不满意）',
    `feedback_content` TEXT COMMENT '反馈内容',
    `suggestions` TEXT COMMENT '建议',
    `feedback_time` DATETIME NOT NULL COMMENT '反馈时间',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_alert_id` (`alert_id`),
    KEY `idx_family_user_id` (`family_user_id`),
    KEY `idx_elderly_id` (`elderly_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='家属反馈表';

-- =====================================================
-- 32. AI 模型配置表 (ai_model_config)
-- =====================================================
CREATE TABLE IF NOT EXISTS `ai_model_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `config_key` VARCHAR(100) NOT NULL COMMENT '配置键',
    `config_value` TEXT NOT NULL COMMENT '配置值（JSON格式或简单值）',
    `config_type` VARCHAR(50) DEFAULT 'threshold' COMMENT '配置类型（threshold-阈值, weight-权重, param-参数）',
    `category` VARCHAR(50) NOT NULL COMMENT '分类（blood_pressure, blood_sugar, heart_rate, model）',
    `description` VARCHAR(255) COMMENT '配置说明',
    `value_type` VARCHAR(20) DEFAULT 'number' COMMENT '值类型（number, string, json, boolean）',
    `min_value` DECIMAL(10,2) COMMENT '最小允许值',
    `max_value` DECIMAL(10,2) COMMENT '最大允许值',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0-禁用，1-启用）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT COMMENT '创建人ID',
    `update_by` BIGINT COMMENT '更新人ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`),
    KEY `idx_category` (`category`),
    KEY `idx_config_type` (`config_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI模型配置表';

-- =====================================================
-- 33. AI 评估日志表 (ai_assessment_log)
-- =====================================================
CREATE TABLE IF NOT EXISTS `ai_assessment_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elderly_id` BIGINT NOT NULL COMMENT '老年人ID',
    `assessment_type` VARCHAR(50) NOT NULL COMMENT '评估类型（risk_assessment, trend_analysis, health_report）',
    `input_data` JSON COMMENT '输入数据',
    `result_data` JSON COMMENT '评估结果',
    `risk_level` VARCHAR(20) COMMENT '风险等级（low, medium, high）',
    `risk_score` DECIMAL(5,2) COMMENT '风险分数（0-100）',
    `model_version` VARCHAR(50) COMMENT '模型版本',
    `execution_time` INT COMMENT '执行耗时（毫秒）',
    `trigger_source` VARCHAR(50) COMMENT '触发来源（manual-手动, auto-自动, followup-随访）',
    `triggered_alert` TINYINT DEFAULT 0 COMMENT '是否触发预警（0-否，1-是）',
    `alert_event_id` BIGINT COMMENT '关联预警事件ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_elderly_id` (`elderly_id`),
    KEY `idx_assessment_type` (`assessment_type`),
    KEY `idx_risk_level` (`risk_level`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI评估日志表';

-- =====================================================
-- 34. AI 模型优化记录表 (ai_model_optimization)
-- =====================================================
CREATE TABLE IF NOT EXISTS `ai_model_optimization` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `model_name` VARCHAR(100) NOT NULL COMMENT '模型名称',
    `operation_type` VARCHAR(50) NOT NULL COMMENT '操作类型（threshold_update, weight_adjust, model_retrain, config_change）',
    `before_params` JSON COMMENT '修改前参数',
    `after_params` JSON COMMENT '修改后参数',
    `change_reason` VARCHAR(500) COMMENT '修改原因',
    `effect_description` VARCHAR(500) COMMENT '预期效果说明',
    `operator_id` BIGINT COMMENT '操作人ID',
    `operator_name` VARCHAR(50) COMMENT '操作人姓名',
    `status` TINYINT DEFAULT 1 COMMENT '状态（0-已回滚，1-生效中）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `remark` TEXT COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_model_name` (`model_name`),
    KEY `idx_operation_type` (`operation_type`),
    KEY `idx_operator_id` (`operator_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI模型优化记录表';

-- =====================================================
-- 35. AI 模型统计表 (ai_model_stats)
-- =====================================================
CREATE TABLE IF NOT EXISTS `ai_model_stats` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `stat_date` DATE NOT NULL COMMENT '统计日期',
    `assessment_type` VARCHAR(50) NOT NULL COMMENT '评估类型',
    `total_count` INT DEFAULT 0 COMMENT '总调用次数',
    `low_risk_count` INT DEFAULT 0 COMMENT '低风险次数',
    `medium_risk_count` INT DEFAULT 0 COMMENT '中风险次数',
    `high_risk_count` INT DEFAULT 0 COMMENT '高风险次数',
    `alert_triggered_count` INT DEFAULT 0 COMMENT '触发预警次数',
    `avg_execution_time` INT COMMENT '平均执行时间（毫秒）',
    `avg_risk_score` DECIMAL(5,2) COMMENT '平均风险分数',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_date_type` (`stat_date`, `assessment_type`),
    KEY `idx_stat_date` (`stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI模型统计表';

-- =====================================================
-- 36. 家属沟通消息表 (contact_message)
-- =====================================================
CREATE TABLE IF NOT EXISTS `contact_message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `elderly_id` BIGINT NOT NULL COMMENT '老年人ID（用于关联家属和随访人员）',
    `sender_id` BIGINT NOT NULL COMMENT '发送人ID',
    `sender_type` TINYINT NOT NULL COMMENT '发送人类型（1-家属，2-随访人员）',
    `receiver_id` BIGINT NOT NULL COMMENT '接收人ID',
    `receiver_type` TINYINT NOT NULL COMMENT '接收人类型（1-家属，2-随访人员）',
    `content` TEXT NOT NULL COMMENT '消息内容',
    `message_type` TINYINT DEFAULT 1 COMMENT '消息类型（1-文字，2-图片）',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读（0-未读，1-已读）',
    `send_time` DATETIME NOT NULL COMMENT '发送时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志',
    PRIMARY KEY (`id`),
    KEY `idx_elderly_id` (`elderly_id`),
    KEY `idx_sender_id` (`sender_id`),
    KEY `idx_receiver_id` (`receiver_id`),
    KEY `idx_send_time` (`send_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='家属沟通消息表';

-- =====================================================
-- 初始化 AI 模型配置数据
-- =====================================================

-- 血压阈值配置
INSERT INTO `ai_model_config` (`config_key`, `config_value`, `config_type`, `category`, `description`, `value_type`) VALUES
('bp_high_normal_min', '90', 'threshold', 'blood_pressure', '正常收缩压最小值（mmHg）', 'number'),
('bp_high_normal_max', '120', 'threshold', 'blood_pressure', '正常收缩压最大值（mmHg）', 'number'),
('bp_high_elevated_max', '130', 'threshold', 'blood_pressure', '血压升高上限（mmHg）', 'number'),
('bp_high_stage1_max', '140', 'threshold', 'blood_pressure', '高血压1级上限（mmHg）', 'number'),
('bp_high_stage2_max', '180', 'threshold', 'blood_pressure', '高血压2级上限（mmHg）', 'number'),
('bp_high_crisis', '180', 'threshold', 'blood_pressure', '高血压危急值（mmHg）', 'number'),
('bp_low_normal_min', '60', 'threshold', 'blood_pressure', '正常舒张压最小值（mmHg）', 'number'),
('bp_low_normal_max', '80', 'threshold', 'blood_pressure', '正常舒张压最大值（mmHg）', 'number'),
('bp_low_stage1_max', '90', 'threshold', 'blood_pressure', '高血压1级舒张压上限（mmHg）', 'number'),
('bp_low_crisis', '120', 'threshold', 'blood_pressure', '舒张压危急值（mmHg）', 'number'),
('bp_crisis_score', '40', 'weight', 'blood_pressure', '血压危急值风险分数', 'number'),
('bp_high_score', '25', 'weight', 'blood_pressure', '血压偏高风险分数', 'number'),
('bp_elevated_score', '15', 'weight', 'blood_pressure', '血压临界偏高风险分数', 'number'),
('bp_low_score', '20', 'weight', 'blood_pressure', '血压偏低风险分数', 'number');

-- 血糖阈值配置
INSERT INTO `ai_model_config` (`config_key`, `config_value`, `config_type`, `category`, `description`, `value_type`) VALUES
('bs_fasting_low', '3.9', 'threshold', 'blood_sugar', '空腹血糖低值（mmol/L）', 'number'),
('bs_fasting_normal_max', '6.1', 'threshold', 'blood_sugar', '空腹血糖正常上限（mmol/L）', 'number'),
('bs_fasting_elevated_max', '7.0', 'threshold', 'blood_sugar', '空腹血糖升高上限（mmol/L）', 'number'),
('bs_fasting_high_max', '11.1', 'threshold', 'blood_sugar', '空腹血糖高值上限（mmol/L）', 'number'),
('bs_fasting_very_high', '11.1', 'threshold', 'blood_sugar', '空腹血糖严重偏高值（mmol/L）', 'number'),
('bs_postprandial_low', '3.9', 'threshold', 'blood_sugar', '餐后血糖低值（mmol/L）', 'number'),
('bs_postprandial_normal_max', '7.8', 'threshold', 'blood_sugar', '餐后血糖正常上限（mmol/L）', 'number'),
('bs_postprandial_elevated_max', '11.1', 'threshold', 'blood_sugar', '餐后血糖升高上限（mmol/L）', 'number'),
('bs_postprandial_high_max', '16.7', 'threshold', 'blood_sugar', '餐后血糖高值上限（mmol/L）', 'number'),
('bs_postprandial_very_high', '16.7', 'threshold', 'blood_sugar', '餐后血糖严重偏高值（mmol/L）', 'number'),
('bs_very_high_score', '35', 'weight', 'blood_sugar', '血糖严重偏高风险分数', 'number'),
('bs_high_score', '25', 'weight', 'blood_sugar', '血糖偏高风险分数', 'number'),
('bs_elevated_score', '15', 'weight', 'blood_sugar', '血糖临界偏高风险分数', 'number'),
('bs_low_score', '30', 'weight', 'blood_sugar', '血糖过低风险分数', 'number');

-- 心率阈值配置
INSERT INTO `ai_model_config` (`config_key`, `config_value`, `config_type`, `category`, `description`, `value_type`) VALUES
('hr_very_low', '50', 'threshold', 'heart_rate', '心率过慢阈值（次/分）', 'number'),
('hr_low', '60', 'threshold', 'heart_rate', '心率偏慢阈值（次/分）', 'number'),
('hr_normal_max', '100', 'threshold', 'heart_rate', '心率正常上限（次/分）', 'number'),
('hr_high', '120', 'threshold', 'heart_rate', '心率过快阈值（次/分）', 'number'),
('hr_very_high_score', '30', 'weight', 'heart_rate', '心率过快风险分数', 'number'),
('hr_high_score', '15', 'weight', 'heart_rate', '心率偏快风险分数', 'number'),
('hr_very_low_score', '25', 'weight', 'heart_rate', '心率过慢风险分数', 'number'),
('hr_low_score', '10', 'weight', 'heart_rate', '心率偏慢风险分数', 'number');

-- 模型参数配置
INSERT INTO `ai_model_config` (`config_key`, `config_value`, `config_type`, `category`, `description`, `value_type`) VALUES
('risk_level_high_threshold', '60', 'param', 'model', '高风险等级分数阈值', 'number'),
('risk_level_medium_threshold', '30', 'param', 'model', '中风险等级分数阈值', 'number'),
('age_factor_80_score', '10', 'weight', 'model', '80岁以上年龄加分', 'number'),
('age_factor_70_score', '5', 'weight', 'model', '70-79岁年龄加分', 'number'),
('hypertension_history_score', '5', 'weight', 'model', '高血压病史加分', 'number'),
('diabetes_history_score', '5', 'weight', 'model', '糖尿病病史加分', 'number'),
('heart_disease_history_score', '10', 'weight', 'model', '心血管病史加分', 'number'),
('model_version', '1.0.0', 'param', 'model', '当前模型版本', 'string');

COMMIT;
