-- =======================================
-- 数据修复脚本：统一种子数据 + 补充缺失政策
-- 说明：v2/v4/feature 三个脚本对同一政策的阈值/级别不一致，
--       此脚本统一为基础标签值，并补充缺失的病种/严重程度标签政策
-- 执行方式：source docs/database/v6_fix_seed_data.sql
-- =======================================

USE yjxt;

-- -------------------------------------------
-- 1. 统一基础标签随访政策（mental_disorder）
-- -------------------------------------------
INSERT INTO tag_followup_policy (tag_code, tag_name, followup_interval_days, risk_threshold, alert_risk_level, status)
VALUES
    ('mental_disorder', '精神障碍', 7, 80, 'urgent', 1),
    ('disabled', '失能', 14, 70, 'high', 1),
    ('living_alone', '独居', 14, 60, 'high', 1),
    ('cognitive_impairment', '认知障碍', 10, 75, 'urgent', 1)
ON DUPLICATE KEY UPDATE
    tag_name = VALUES(tag_name),
    followup_interval_days = VALUES(followup_interval_days),
    risk_threshold = VALUES(risk_threshold),
    alert_risk_level = VALUES(alert_risk_level),
    status = VALUES(status);

-- -------------------------------------------
-- 2. 统一严重程度标签随访政策
-- -------------------------------------------
INSERT INTO tag_followup_policy (tag_code, tag_name, followup_interval_days, risk_threshold, alert_risk_level, status)
VALUES
    ('mental_mild', '精神障碍-轻度', 90, 60, 'medium', 1),
    ('mental_moderate', '精神障碍-中度', 30, 70, 'high', 1),
    ('mental_severe', '精神障碍-重度', 14, 80, 'urgent', 1)
ON DUPLICATE KEY UPDATE
    tag_name = VALUES(tag_name),
    followup_interval_days = VALUES(followup_interval_days),
    risk_threshold = VALUES(risk_threshold),
    alert_risk_level = VALUES(alert_risk_level),
    status = VALUES(status);

-- -------------------------------------------
-- 3. 统一病种标签随访政策
-- -------------------------------------------
INSERT INTO tag_followup_policy (tag_code, tag_name, followup_interval_days, risk_threshold, alert_risk_level, status)
VALUES
    ('disease_schizophrenia', '精神分裂症', 14, 75, 'high', 1),
    ('disease_bipolar', '双相情感障碍', 30, 70, 'high', 1),
    ('disease_paranoid', '偏执性精神病', 14, 75, 'high', 1),
    ('disease_schizoaffective', '分裂情感障碍', 14, 75, 'high', 1),
    ('disease_epilepsy', '癫痫所致精神障碍', 30, 65, 'medium', 1),
    ('disease_retardation', '精神发育迟滞', 30, 65, 'medium', 1)
ON DUPLICATE KEY UPDATE
    tag_name = VALUES(tag_name),
    followup_interval_days = VALUES(followup_interval_days),
    risk_threshold = VALUES(risk_threshold),
    alert_risk_level = VALUES(alert_risk_level),
    status = VALUES(status);

-- -------------------------------------------
-- 4. 补充缺失的字典数据：严重程度标签 + 病种标签
-- -------------------------------------------
INSERT IGNORE INTO dict_data (dict_type, dict_label, dict_value, sort_order, status, remark)
VALUES
    ('key_tag_code', '精神障碍-轻度', 'mental_mild', 5, 1, '严重程度标签-轻度'),
    ('key_tag_code', '精神障碍-中度', 'mental_moderate', 6, 1, '严重程度标签-中度'),
    ('key_tag_code', '精神障碍-重度', 'mental_severe', 7, 1, '严重程度标签-重度'),
    ('key_tag_code', '精神分裂症', 'disease_schizophrenia', 10, 1, '病种标签'),
    ('key_tag_code', '双相情感障碍', 'disease_bipolar', 11, 1, '病种标签'),
    ('key_tag_code', '偏执性精神病', 'disease_paranoid', 12, 1, '病种标签'),
    ('key_tag_code', '分裂情感障碍', 'disease_schizoaffective', 13, 1, '病种标签'),
    ('key_tag_code', '癫痫所致精神障碍', 'disease_epilepsy', 14, 1, '病种标签'),
    ('key_tag_code', '精神发育迟滞', 'disease_retardation', 15, 1, '病种标签');

SELECT '种子数据统一修复完成' AS result;
