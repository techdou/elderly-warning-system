-- =====================================================
-- 增量更新脚本：新增社区医生关联表
-- 用于实现医患自动匹配功能
-- 执行前请确保已连接到 yjxt 数据库
-- =====================================================

USE yjxt;

-- =====================================================
-- 1. 创建社区医生关联表 (community_doctor)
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
-- 2. 初始化社区医生关联数据
-- 将李医生(id=2)分配到科学院社区(id=4)
-- =====================================================
INSERT INTO `community_doctor` (`community_id`, `doctor_user_id`, `is_primary`, `specialty`, `service_start_date`, `status`) 
VALUES (4, 2, 1, '慢性病管理', '2024-01-01', 1)
ON DUPLICATE KEY UPDATE 
    `is_primary` = VALUES(`is_primary`),
    `specialty` = VALUES(`specialty`),
    `update_time` = NOW();

-- =====================================================
-- 完成提示
-- =====================================================
SELECT '社区医生关联表创建成功，医患自动匹配功能已启用！' AS '执行结果';
