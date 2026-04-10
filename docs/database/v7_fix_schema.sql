-- =======================================
-- v7: Schema 修复迁移脚本
-- 修复实体与数据库表结构不一致的问题
-- 执行方式：在 MySQL 中 source docs/database/v7_fix_schema.sql
-- =======================================

USE yjxt;

-- ============================================
-- 1. grid_report 表：补全 create_by / update_by
--    BaseEntity 的 FieldFill.INSERT / INSERT_UPDATE 会自动填充这两列
-- ============================================
ALTER TABLE grid_report
    ADD COLUMN IF NOT EXISTS create_by BIGINT DEFAULT NULL COMMENT '创建人ID' AFTER handle_time,
    ADD COLUMN IF NOT EXISTS update_by BIGINT DEFAULT NULL COMMENT '更新人ID' AFTER create_by;


-- ============================================
-- 2. payment_record 表：补全 create_by / update_by
--    同上，BaseEntity 自动填充
-- ============================================
ALTER TABLE payment_record
    ADD COLUMN IF NOT EXISTS create_by BIGINT DEFAULT NULL COMMENT '创建人ID' AFTER remark,
    ADD COLUMN IF NOT EXISTS update_by BIGINT DEFAULT NULL COMMENT '更新人ID' AFTER create_by;


-- ============================================
-- 3. alert_event 表：v6 已添加 alert_source / report_worker_id 列
--    但 Java 实体 AlertEvent 缺少对应字段，此处确保列存在即可
--    实体层需同步添加字段
-- ============================================
-- 列已由 v6 创建，此处仅做幂等保护
ALTER TABLE alert_event
    ADD COLUMN IF NOT EXISTS alert_source VARCHAR(20) DEFAULT 'system' COMMENT '预警来源：system-系统自动/grid_report-网格员上报',
    ADD COLUMN IF NOT EXISTS report_worker_id BIGINT DEFAULT NULL COMMENT '上报网格员ID';


-- ============================================
-- 4. mental_incident_report 表：确保处理人字段存在
--    v4 版本的 CREATE TABLE 包含这些列，但 v2 / feature 版本不含
--    如果先执行了 v2，则这三个列缺失
-- ============================================
ALTER TABLE mental_incident_report
    ADD COLUMN IF NOT EXISTS handler_id BIGINT DEFAULT NULL COMMENT '处理人ID',
    ADD COLUMN IF NOT EXISTS handle_remark VARCHAR(500) DEFAULT NULL COMMENT '处理备注',
    ADD COLUMN IF NOT EXISTS handle_time DATETIME DEFAULT NULL COMMENT '处理时间';


SELECT 'v7 Schema 修复完成' AS result;
