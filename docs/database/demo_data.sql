-- =====================================================
-- 老年人慢性病监测预警系统 - 模拟真实使用数据
-- 说明：本SQL包含真实的模拟数据，用于演示和测试
-- =====================================================

USE yjxt;

-- =====================================================
-- 1. 扩展角色和用户数据
-- =====================================================

-- 添加更多系统用户（密码：123456）
INSERT IGNORE INTO `sys_user` (`username`, `password`, `real_name`, `id_card`, `phone`, `email`, `gender`, `birth_date`, `role_code`, `status`, `create_time`) VALUES
-- 医生
('doctor002', '123456', '王医生', '110101198001011234', '13800000004', 'wang@hospital.com', 1, '1980-01-01', 'doctor', 1, NOW()),
('doctor003', '123456', '赵医生', '110101198502022345', '13800000005', 'zhao@hospital.com', 2, '1985-02-02', 'doctor', 1, NOW()),
-- 随访人员/网格员
('followup002', '123456', '刘护士', '110101199003033456', '13800000006', 'liu@community.com', 2, '1990-03-03', 'followup', 1, NOW()),
('followup003', '123456', '陈护工', '110101198804044567', '13800000007', 'chen@community.com', 1, '1988-04-04', 'followup', 1, NOW()),
('followup004', '123456', '李阿姨', '110101197505055678', '13800000008', 'li@community.com', 2, '1975-05-05', 'followup', 1, NOW()),
-- 家属
('family002', '123456', '张大明', '110101197006066789', '13800000009', 'zhang@family.com', 1, '1970-06-06', 'family', 1, NOW()),
('family003', '123456', '王小华', '110101197507077890', '13800000010', 'wang@family.com', 2, '1975-07-07', 'family', 1, NOW()),
('family004', '123456', '李秀英', '110101198208089012', '13800000011', 'li@family.com', 2, '1982-08-08', 'family', 1, NOW()),
('family005', '123456', '赵建国', '110101196009099123', '13800000012', 'zhao@family.com', 1, '1960-09-09', 'family', 1, NOW()),
-- 网格员管理员
('gridadmin001', '123456', '社区管理员', '110101197510101234', '13800000013', 'admin@community.com', 1, '1975-10-10', 'grid_admin', 1, NOW());

-- =====================================================
-- 2. 扩展社区网格数据
-- =====================================================

-- 添加更多社区网格
INSERT IGNORE INTO `grid_community` (`parent_id`, `name`, `code`, `level`, `address`, `leader_name`, `leader_phone`, `sort_order`, `status`, `create_time`) VALUES
-- 在海淀区下添加更多街道
(2, '学院路街道', 'BJ-HD-XYL', 3, '北京市海淀区学院路', '街道主任张', '13911111111', 2, 1, NOW()),
(2, '清华园街道', 'BJ-HD-QHY', 3, '北京市海淀区清华园', '街道主任王', '13911111112', 3, 1, NOW()),
-- 在中关村街道下添加更多社区
(3, '科源社区', 'BJ-HD-ZGC-KY', 4, '北京市海淀区中关村科源大厦', '社区主任李', '13911111113', 2, 1, NOW()),
(3, '科春社区', 'BJ-HD-ZGC-KC', 4, '北京市海淀区中关村科春路', '社区主任赵', '13911111114', 3, 1, NOW()),
-- 在科学院社区下添加更多网格
(4, '科学院社区网格3', 'BJ-HD-ZGC-KXY-03', 5, '北京市海淀区中关村科学院小区3号楼', '网格员王', '13911111115', 3, 1, NOW()),
(4, '科学院社区网格4', 'BJ-HD-ZGC-KXY-04', 5, '北京市海淀区中关村科学院小区4号楼', '网格员陈', '13911111116', 4, 1, NOW()),
-- 在科源社区下添加网格
(8, '科源社区网格1', 'BJ-HD-ZGC-KY-01', 5, '北京市海淀区科源小区1号楼', '网格员刘', '13911111117', 1, 1, NOW()),
(8, '科源社区网格2', 'BJ-HD-ZGC-KY-02', 5, '北京市海淀区科源小区2号楼', '网格员周', '13911111118', 2, 1, NOW());

-- =====================================================
-- 3. 添加网格员信息
-- =====================================================

INSERT IGNORE INTO `grid_worker` (`user_id`, `community_id`, `worker_no`, `work_area`, `entry_date`, `qualification`, `worker_level`, `status`, `create_time`) VALUES
-- 张护士 - 科学院社区网格员（小区级）
(5, 4, 'GW2024002', '负责科学院社区网格1、2的老年人随访工作', '2023-03-01', '养老护理员中级', 2, 1, NOW()),
-- 陈护工 - 科学院社区网格员（小区级）
(6, 4, 'GW2024003', '负责科学院社区网格3、4的老年人随访工作', '2023-06-01', '健康管理师', 2, 1, NOW()),
-- 李阿姨 - 科源社区网格员（小区级）
(7, 8, 'GW2024004', '负责科源社区网格1、2的老年人随访工作', '2022-01-01', '养老护理员高级', 2, 1, NOW()),
-- 社区管理员 - 科学院社区管理员（社区级）
(12, 4, 'GW2024001', '负责科学院社区整体管理工作', '2020-01-01', '社会工作师', 1, 1, NOW());

-- 添加网格员管辖范围
INSERT IGNORE INTO `worker_grid_scope` (`worker_id`, `small_grid_id`, `primary_flag`, `status`, `create_time`) VALUES
(1, 5, 1, 1, NOW()),  -- 张护士主责科学院社区网格1
(1, 6, 0, 1, NOW()),  -- 张护士协管科学院社区网格2
(2, 7, 1, 1, NOW()),  -- 陈护工主责科学院社区网格3
(2, 8, 0, 1, NOW()),  -- 陈护工协管科学院社区网格4
(3, 9, 1, 1, NOW()),  -- 李阿姨主责科源社区网格1
(3, 10, 0, 1, NOW()); -- 李阿姨协管科源社区网格2

-- =====================================================
-- 4. 添加老年人档案数据（20位老年人）
-- =====================================================

INSERT IGNORE INTO `elderly_info` (`name`, `gender`, `birth_date`, `id_card`, `phone`, `emergency_phone`, `community_id`, `small_grid_id`, `address`, `grid_worker_id`, `living_alone`, `key_person`, `person_type`, `mental_disease`, `severity_level`, `risk_level`, `need_guardian`, `self_care_ability`, `health_file_no`, `blood_type`, `marital_status`, `education`, `occupation`, `insurance_type`, `status`, `remark`, `create_time`) VALUES
-- 普通老年人
('王大爷', 1, '1950-03-15', '110101195003151234', '13811111111', '13811111112', 4, 5, '北京市海淀区中关村科学院小区1号楼2单元301', 1, 0, 0, 'elderly', NULL, NULL, NULL, 0, 1, 'HJ20240001', 'A', 3, 2, '退休教师', 1, 1, '患有高血压10年，规律服药', NOW()),
('李奶奶', 2, '1948-07-20', '110101194807202345', '13822222222', '13822222223', 4, 5, '北京市海淀区中关村科学院小区1号楼1单元102', 1, 1, 1, 'elderly', NULL, NULL, NULL, 0, 2, 'HJ20240002', 'B', 3, 2, '退休工人', 1, 1, '独居老人，患有糖尿病，需重点关注', NOW()),
('张爷爷', 1, '1945-11-08', '110101194511083456', '13833333333', '13833333334', 4, 6, '北京市海淀区中关村科学院小区2号楼3单元502', 1, 0, 0, 'elderly', NULL, NULL, NULL, 0, 1, 'HJ20240003', 'O', 1, 3, '退休工程师', 1, 1, '身体状况良好，定期体检', NOW()),
('赵婆婆', 2, '1952-01-25', '110101195201254567', '13844444444', '13844444445', 4, 6, '北京市海淀区中关村科学院小区2号楼2单元201', 1, 0, 0, 'elderly', NULL, NULL, NULL, 0, 1, 'HJ20240004', 'AB', 1, 2, '退休医生', 1, 1, '原内科医生，自我保健意识强', NOW()),
('刘大爷', 1, '1943-09-10', '110101194309105678', '13855555555', '13855555556', 4, 7, '北京市海淀区中关村科学院小区3号楼1单元401', 2, 0, 1, 'elderly', NULL, NULL, NULL, 0, 2, 'HJ20240005', 'A', 3, 1, '退休农民', 2, 1, '高血压+冠心病，行动不便', NOW()),
('陈奶奶', 2, '1946-05-18', '110101194605186789', '13866666666', '13866666667', 4, 7, '北京市海淀区中关村科学院小区3号楼2单元302', 2, 1, 1, 'elderly', NULL, NULL, NULL, 0, 3, 'HJ20240006', 'B', 3, 1, '家庭主妇', 1, 1, '独居，失能老人，需上门服务', NOW()),
('杨爷爷', 1, '1940-12-03', '110101194012037890', '13877777777', '13877777778', 4, 8, '北京市海淀区中关村科学院小区4号楼1单元101', 2, 0, 0, 'elderly', NULL, NULL, NULL, 0, 2, 'HJ20240007', 'O', 1, 2, '退休干部', 1, 1, '慢阻肺患者，需定期随访', NOW()),
('周婆婆', 2, '1949-08-30', '110101194908309012', '13888888888', '13888888889', 4, 8, '北京市海淀区中关村科学院小区4号楼3单元402', 2, 0, 0, 'elderly', NULL, NULL, NULL, 0, 1, 'HJ20240008', 'A', 2, 3, '退休会计', 1, 1, '糖尿病患者，控制良好', NOW()),
-- 科源社区老年人
('吴大爷', 1, '1944-04-12', '110101194404121234', '13899999999', '13899999990', 8, 9, '北京市海淀区科源小区1号楼1单元301', 3, 0, 0, 'elderly', NULL, NULL, NULL, 0, 1, 'HJ20240009', 'B', 1, 3, '退休教授', 1, 1, '身体健康，爱好书法', NOW()),
('郑奶奶', 2, '1951-06-22', '110101195106222345', '13900000000', '13900000001', 8, 9, '北京市海淀区科源小区1号楼2单元202', 3, 1, 1, 'elderly', NULL, NULL, NULL, 0, 2, 'HJ20240010', 'A', 3, 2, '退休护士', 1, 1, '独居，轻度高血压', NOW()),
('孙爷爷', 1, '1942-10-05', '110101194210053456', '13911111110', '13911111111', 8, 10, '北京市海淀区科源小区2号楼1单元501', 3, 0, 1, 'elderly', NULL, NULL, NULL, 0, 2, 'HJ20240011', 'O', 1, 1, '退休工人', 2, 1, '脑卒中后遗症，左侧肢体偏瘫', NOW()),
('钱婆婆', 2, '1947-02-28', '110101194702284567', '13922222220', '13922222221', 8, 10, '北京市海淀区科源小区2号楼2单元103', 3, 0, 0, 'elderly', NULL, NULL, NULL, 0, 1, 'HJ20240012', 'AB', 1, 2, '退休教师', 1, 1, '患有骨质疏松，需注意防跌倒', NOW()),
-- 精神障碍患者（重点人群）
('马先生', 1, '1960-08-15', '110101196008155678', '13933333330', '13933333331', 4, 5, '北京市海淀区中关村科学院小区1号楼3单元401', 1, 0, 1, 'mental_disorder', 'schizophrenia', 2, 2, 1, 1, 'HJ20240013', 'A', 2, 3, '病退职工', 1, 1, '精神分裂症，病情稳定，规律服药', NOW()),
('何女士', 2, '1965-03-20', '110101196503206789', '13944444440', '13944444441', 4, 6, '北京市海淀区中关村科学院小区2号楼1单元301', 1, 1, 1, 'mental_disorder', 'bipolar', 3, 3, 1, 2, 'HJ20240014', 'B', 3, 3, '无业', 1, 1, '双相情感障碍，重度，独居需重点关注', NOW()),
('林大爷', 1, '1958-11-30', '110101195811307890', '13955555550', '13955555551', 4, 7, '北京市海淀区中关村科学院小区3号楼3单元202', 2, 0, 1, 'mental_disorder', 'epilepsy', 1, 1, 1, 1, 'HJ20240015', 'O', 1, 2, '病退工人', 1, 1, '癫痫所致精神障碍，轻度，病情稳定', NOW()),
('许阿姨', 2, '1962-05-08', '110101196205089012', '13966666660', '13966666661', 4, 8, '北京市海淀区中关村科学院小区4号楼2单元301', 2, 0, 1, 'mental_disorder', 'paranoid', 2, 2, 1, 1, 'HJ20240016', 'A', 1, 2, '病退职员', 1, 1, '偏执性精神病，中度，有被害妄想', NOW()),
('朱先生', 1, '1955-12-25', '110101195512259123', '13977777770', '13977777771', 8, 9, '北京市海淀区科源小区1号楼3单元102', 3, 0, 1, 'mental_disorder', 'retardation', 2, 2, 1, 2, 'HJ20240017', 'B', 2, 1, '福利厂工人', 1, 1, '精神发育迟滞伴精神障碍，中度', NOW()),
('施女士', 2, '1968-07-12', '110101196807122345', '13988888880', '13988888881', 8, 10, '北京市海淀区科源小区2号楼3单元401', 3, 1, 1, 'mental_disorder', 'schizoaffective', 3, 3, 1, 2, 'HJ20240018', 'O', 3, 2, '无业', 1, 1, '分裂情感障碍，重度，独居需紧急关注', NOW()),
-- 失能老人
('罗大爷', 1, '1941-04-03', '110101194104034567', '13999999990', '13999999991', 4, 5, '北京市海淀区中关村科学院小区1号楼2单元501', 1, 0, 1, 'elderly', NULL, NULL, NULL, 0, 3, 'HJ20240019', 'A', 3, 1, '退休工人', 1, 1, '重度失能，卧床，需全面照护', NOW()),
('唐奶奶', 2, '1939-09-18', '110101193909186789', '13011111111', '13011111112', 8, 9, '北京市海淀区科源小区1号楼1单元201', 3, 1, 1, 'elderly', NULL, NULL, NULL, 0, 3, 'HJ20240020', 'B', 3, 1, '退休农民', 2, 1, '重度失能，失智，独居需紧急关注', NOW());

-- =====================================================
-- 5. 添加家属绑定关系
-- =====================================================

INSERT IGNORE INTO `family_binding` (`family_user_id`, `elderly_id`, `relationship`, `is_primary`, `bindtime`, `status`, `auth_status`, `confirm_time`, `can_fill_report`, `can_receive_alert`, `can_view_medical_order`, `create_time`) VALUES
-- family001 (王小明) 绑定多位老人
(4, 1, '子女', 1, NOW(), 1, 1, NOW(), 1, 1, 1, NOW()),  -- 王大爷的儿子
(4, 2, '子女', 1, NOW(), 1, 1, NOW(), 1, 1, 1, NOW()),  -- 李奶奶的女儿
-- family002 (张大明)
(8, 3, '子女', 1, NOW(), 1, 1, NOW(), 1, 1, 1, NOW()),  -- 张爷爷的儿子
(8, 13, '兄弟', 1, NOW(), 1, 1, NOW(), 1, 1, 1, NOW()), -- 马先生的兄弟
-- family003 (王小华)
(9, 4, '子女', 1, NOW(), 1, 1, NOW(), 1, 1, 1, NOW()),  -- 赵婆婆的女儿
(9, 14, '姐妹', 1, NOW(), 1, 1, NOW(), 1, 1, 1, NOW()), -- 何女士的姐妹
-- family004 (李秀英)
(10, 5, '子女', 1, NOW(), 1, 1, NOW(), 1, 1, 1, NOW()), -- 刘大爷的儿媳
(10, 6, '子女', 1, NOW(), 1, 1, NOW(), 1, 1, 1, NOW()), -- 陈奶奶的女儿
-- family005 (赵建国)
(11, 7, '子女', 1, NOW(), 1, 1, NOW(), 1, 1, 1, NOW()), -- 杨爷爷的儿子
(11, 15, '兄弟', 1, NOW(), 1, 1, NOW(), 1, 1, 1, NOW()), -- 林大爷的兄弟
-- 更多绑定
(4, 19, '子女', 1, NOW(), 1, 1, NOW(), 1, 1, 1, NOW()), -- 罗大爷的儿子
(9, 20, '子女', 1, NOW(), 1, 1, NOW(), 1, 1, 1, NOW()); -- 唐奶奶的女儿

-- =====================================================
-- 6. 添加老年人慢性病关联
-- =====================================================

INSERT IGNORE INTO `elderly_chronic_disease` (`elderly_id`, `disease_type_id`, `diagnosis_date`, `diagnosis_hospital`, `severity`, `current_status`, `treatment_plan`, `remark`, `create_time`) VALUES
-- 王大爷 - 高血压
(1, 3, '2014-05-10', '海淀医院', 2, 2, '每日服用氨氯地平片5mg，定期监测血压', '控制尚可', NOW()),
-- 李奶奶 - 糖尿病
(2, 8, '2010-08-15', '北京协和医院', 2, 2, '二甲双胍0.5g每日2次，格列美脲2mg每日1次', '需监测血糖', NOW()),
-- 刘大爷 - 高血压+冠心病
(5, 3, '2008-03-20', '海淀医院', 2, 2, '硝苯地平控释片30mg每日1次，阿司匹林100mg每日1次', '合并用药', NOW()),
(5, 5, '2012-07-10', '北京安贞医院', 2, 2, '氯吡格雷75mg每日1次，阿托伐他汀20mg每晚1次', 'PCI术后', NOW()),
-- 陈奶奶 - 糖尿病
(6, 8, '2015-11-05', '社区医院', 3, 3, '胰岛素治疗，每日两次注射', '控制不佳', NOW()),
-- 杨爷爷 - 慢阻肺
(7, 12, '2018-02-28', '北京朝阳医院', 2, 2, '沙美特罗替卡松吸入剂每日2次', '需定期复查肺功能', NOW()),
-- 周婆婆 - 糖尿病
(8, 8, '2012-09-12', '海淀医院', 1, 1, '二甲双胍0.5g每日2次', '控制良好', NOW()),
-- 郑奶奶 - 高血压
(10, 3, '2016-04-20', '社区医院', 1, 1, '氨氯地平片5mg每日1次', '轻度高血压', NOW()),
-- 孙爷爷 - 脑卒中后遗症
(11, 3, '2015-06-18', '北京宣武医院', 2, 2, '降压药+康复训练', '左侧肢体偏瘫', NOW()),
-- 钱婆婆 - 骨质疏松
(12, 8, '2018-08-30', '北京积水潭医院', 2, 2, '钙片+维生素D', '防跌倒', NOW());

-- =====================================================
-- 7. 添加老年人标签
-- =====================================================

INSERT IGNORE INTO `elderly_tag` (`elderly_id`, `tag_code`, `tag_name`, `status`, `create_time`) VALUES
-- 精神障碍标签
(13, 'mental_disorder', '精神障碍', 1, NOW()),
(13, 'disease_schizophrenia', '精神分裂症', 1, NOW()),
(13, 'mental_moderate', '精神障碍-中度', 1, NOW()),
(14, 'mental_disorder', '精神障碍', 1, NOW()),
(14, 'disease_bipolar', '双相情感障碍', 1, NOW()),
(14, 'living_alone', '独居', 1, NOW()),
(14, 'mental_severe', '精神障碍-重度', 1, NOW()),
(15, 'mental_disorder', '精神障碍', 1, NOW()),
(15, 'disease_epilepsy', '癫痫所致精神障碍', 1, NOW()),
(16, 'mental_disorder', '精神障碍', 1, NOW()),
(16, 'disease_paranoid', '偏执性精神病', 1, NOW()),
(17, 'mental_disorder', '精神障碍', 1, NOW()),
(17, 'disease_retardation', '精神发育迟滞', 1, NOW()),
(18, 'mental_disorder', '精神障碍', 1, NOW()),
(18, 'disease_schizoaffective', '分裂情感障碍', 1, NOW()),
(18, 'living_alone', '独居', 1, NOW()),
(18, 'mental_severe', '精神障碍-重度', 1, NOW()),
-- 重点人群标签
(2, 'living_alone', '独居', 1, NOW()),
(6, 'disabled', '失能', 1, NOW()),
(6, 'living_alone', '独居', 1, NOW()),
(19, 'disabled', '失能', 1, NOW()),
(20, 'disabled', '失能', 1, NOW()),
(20, 'living_alone', '独居', 1, NOW()),
(20, 'cognitive_impairment', '认知障碍', 1, NOW()),
(11, 'disabled', '失能', 1, NOW());

-- =====================================================
-- 8. 添加健康记录数据（30天内的记录）
-- =====================================================

INSERT IGNORE INTO `health_record` (`elderly_id`, `blood_pressure_high`, `blood_pressure_low`, `blood_sugar`, `blood_sugar_type`, `heart_rate`, `temperature`, `blood_oxygen`, `weight`, `height`, `bmi`, `record_time`, `data_source`, `recorder_id`, `remark`, `create_time`) VALUES
-- 王大爷 - 血压记录
(1, 145, 92, NULL, NULL, 78, 36.5, 97, 72.5, 170.0, 25.1, DATE_SUB(NOW(), INTERVAL 1 DAY), 2, 3, '随访测量', NOW()),
(1, 138, 88, NULL, NULL, 75, 36.4, 98, NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 7 DAY), 2, 3, '随访测量', NOW()),
(1, 142, 90, NULL, NULL, 80, 36.6, 97, 72.0, 170.0, 24.9, DATE_SUB(NOW(), INTERVAL 14 DAY), 2, 3, '随访测量', NOW()),
-- 李奶奶 - 血糖记录
(2, 130, 80, 8.5, 2, 76, 36.5, 98, 58.0, 155.0, 24.1, DATE_SUB(NOW(), INTERVAL 1 DAY), 1, 4, '餐后血糖', NOW()),
(2, NULL, NULL, 7.2, 1, NULL, NULL, NULL, NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 3 DAY), 1, 4, '空腹血糖', NOW()),
(2, 128, 82, 9.1, 2, 74, 36.4, 97, 58.5, 155.0, 24.3, DATE_SUB(NOW(), INTERVAL 10 DAY), 2, 3, '随访测量', NOW()),
-- 张爷爷 - 正常记录
(3, 125, 78, 5.6, 1, 72, 36.5, 99, 68.0, 168.0, 24.1, DATE_SUB(NOW(), INTERVAL 2 DAY), 2, 3, '随访测量', NOW()),
-- 赵婆婆 - 正常记录
(4, 118, 75, 5.2, 1, 70, 36.4, 99, 55.0, 158.0, 22.0, DATE_SUB(NOW(), INTERVAL 5 DAY), 2, 3, '随访测量', NOW()),
-- 刘大爷 - 高血压
(5, 165, 95, NULL, NULL, 82, 36.6, 95, 75.0, 165.0, 27.6, DATE_SUB(NOW(), INTERVAL 1 DAY), 2, 3, '血压偏高', NOW()),
(5, 158, 92, NULL, NULL, 80, 36.5, 96, NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 5 DAY), 2, 3, '随访测量', NOW()),
-- 陈奶奶 - 糖尿病（血糖控制不佳）
(6, 135, 85, 12.5, 2, 78, 36.5, 96, 62.0, 160.0, 24.2, DATE_SUB(NOW(), INTERVAL 1 DAY), 2, 3, '血糖偏高', NOW()),
(6, NULL, NULL, 11.8, 1, NULL, NULL, NULL, NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 4 DAY), 2, 3, '空腹血糖偏高', NOW()),
-- 杨爷爷 - 慢阻肺
(7, 132, 80, 5.8, 1, 88, 36.4, 93, 65.0, 172.0, 22.0, DATE_SUB(NOW(), INTERVAL 2 DAY), 2, 3, '心率偏快', NOW()),
-- 周婆婆 - 正常
(8, 128, 82, 6.8, 2, 74, 36.5, 98, 60.0, 162.0, 22.9, DATE_SUB(NOW(), INTERVAL 3 DAY), 2, 3, '控制良好', NOW()),
-- 马先生 - 精神障碍患者
(13, 130, 85, 5.5, 1, 76, 36.5, 98, 70.0, 175.0, 22.9, DATE_SUB(NOW(), INTERVAL 2 DAY), 2, 3, '病情稳定', NOW()),
-- 何女士 - 精神障碍患者
(14, 135, 88, 6.2, 1, 82, 36.6, 97, 58.0, 160.0, 22.7, DATE_SUB(NOW(), INTERVAL 1 DAY), 2, 3, '需关注', NOW()),
-- 高风险记录（触发预警）
(1, 185, 105, NULL, NULL, 95, 37.2, 92, NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 3 DAY), 1, 4, '血压异常高', NOW()),
(2, NULL, NULL, 17.5, 2, NULL, NULL, NULL, NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 5 DAY), 1, 4, '血糖异常高', NOW()),
(6, NULL, NULL, 3.2, 1, 110, 36.8, 94, NULL, NULL, NULL, DATE_SUB(NOW(), INTERVAL 7 DAY), 2, 3, '低血糖', NOW());

-- =====================================================
-- 9. 添加用药记录
-- =====================================================

INSERT IGNORE INTO `medication_record` (`elderly_id`, `medicine_name`, `medicine_type`, `dosage`, `frequency`, `usage_method`, `start_date`, `end_date`, `prescriber`, `hospital`, `status`, `remark`, `create_time`) VALUES
-- 王大爷用药
(1, '氨氯地平片', '降压药', '5mg', '每日1次', '晨起口服', '2020-01-01', NULL, '李医生', '海淀医院', 1, '规律服用', NOW()),
-- 李奶奶用药
(2, '二甲双胍片', '降糖药', '0.5g', '每日2次', '随餐口服', '2018-03-15', NULL, '王医生', '协和医院', 1, '控制血糖', NOW()),
(2, '格列美脲片', '降糖药', '2mg', '每日1次', '早餐前口服', '2018-03-15', NULL, '王医生', '协和医院', 1, '控制血糖', NOW()),
-- 刘大爷用药
(5, '硝苯地平控释片', '降压药', '30mg', '每日1次', '晨起口服', '2015-06-01', NULL, '赵医生', '海淀医院', 1, '规律服用', NOW()),
(5, '阿司匹林肠溶片', '抗血小板药', '100mg', '每日1次', '晚餐后口服', '2012-07-15', NULL, '赵医生', '安贞医院', 1, '预防血栓', NOW()),
(5, '氯吡格雷片', '抗血小板药', '75mg', '每日1次', '晨起口服', '2012-07-15', NULL, '赵医生', '安贞医院', 1, 'PCI术后用药', NOW()),
-- 陈奶奶用药
(6, '门冬胰岛素', '胰岛素', '10单位', '每日2次', '皮下注射', '2020-01-01', NULL, '李医生', '社区医院', 1, '餐前注射', NOW()),
-- 杨爷爷用药
(7, '沙美特罗替卡松吸入剂', '呼吸系统药', '1吸', '每日2次', '吸入', '2019-05-20', NULL, '王医生', '朝阳医院', 1, '规律使用', NOW()),
-- 精神障碍患者用药
(13, '氟哌啶醇片', '精神类药', '2mg', '每日2次', '口服', '2015-01-01', NULL, '赵医生', '精神卫生中心', 1, '维持治疗', NOW()),
(14, '碳酸锂缓释片', '精神类药', '0.3g', '每日2次', '口服', '2018-06-01', NULL, '赵医生', '精神卫生中心', 1, '情绪稳定', NOW()),
(14, '利培酮片', '精神类药', '1mg', '每日2次', '口服', '2018-06-01', NULL, '赵医生', '精神卫生中心', 1, '维持治疗', NOW()),
(15, '丙戊酸钠片', '抗癫痫药', '0.2g', '每日3次', '口服', '2016-03-01', NULL, '王医生', '精神卫生中心', 1, '控制癫痫', NOW()),
(16, '喹硫平片', '精神类药', '100mg', '每日1次', '睡前口服', '2017-08-01', NULL, '赵医生', '精神卫生中心', 1, '维持治疗', NOW()),
(17, '氟哌啶醇片', '精神类药', '2mg', '每日1次', '口服', '2010-01-01', NULL, '王医生', '精神卫生中心', 1, '维持治疗', NOW()),
(18, '奥氮平片', '精神类药', '5mg', '每日1次', '睡前口服', '2019-02-01', NULL, '赵医生', '精神卫生中心', 1, '维持治疗', NOW()),
(18, '丙戊酸镁缓释片', '情绪稳定剂', '0.25g', '每日2次', '口服', '2019-02-01', NULL, '赵医生', '精神卫生中心', 1, '情绪稳定', NOW());

-- =====================================================
-- 10. 添加症状记录
-- =====================================================

INSERT IGNORE INTO `symptom_record` (`elderly_id`, `symptom_type`, `description`, `severity`, `onset_time`, `duration`, `trigger_factor`, `relief_method`, `reporter_id`, `is_urgent`, `remark`, `create_time`) VALUES
-- 王大爷 - 头晕
(1, '头晕', '晨起感觉头晕，血压偏高', 2, DATE_SUB(NOW(), INTERVAL 3 DAY), '约2小时', '晨起后', '休息后缓解', 3, 0, '建议监测血压', NOW()),
-- 李奶奶 - 乏力
(2, '乏力', '感觉全身乏力，血糖波动', 1, DATE_SUB(NOW(), INTERVAL 5 DAY), '半天', '餐后', '休息', 4, 0, '建议调整用药', NOW()),
-- 刘大爷 - 胸闷
(5, '胸闷', '活动后胸闷气短', 2, DATE_SUB(NOW(), INTERVAL 7 DAY), '持续', '活动后', '休息', 3, 1, '建议心内科就诊', NOW()),
-- 陈奶奶 - 低血糖症状
(6, '出冷汗', '出冷汗、心慌', 2, DATE_SUB(NOW(), INTERVAL 7 DAY), '30分钟', '用药后未及时进食', '进食后缓解', 3, 1, '注意用药后及时进食', NOW()),
-- 杨爷爷 - 呼吸困难
(7, '呼吸困难', '活动后呼吸困难加重', 2, DATE_SUB(NOW(), INTERVAL 10 DAY), '持续', '活动', '休息', 3, 0, '慢阻肺症状', NOW()),
-- 何女士 - 精神症状
(14, '情绪波动', '近日情绪波动较大', 2, DATE_SUB(NOW(), INTERVAL 2 DAY), '持续', '环境变化', '安抚', 3, 0, '需精神科随访', NOW()),
(14, '失眠', '连续三天睡眠不佳', 2, DATE_SUB(NOW(), INTERVAL 2 DAY), '连续3天', '情绪因素', '药物辅助', 3, 0, '调整用药', NOW());

-- =====================================================
-- 11. 添加预警事件
-- =====================================================

INSERT IGNORE INTO `alert_event` (`elderly_id`, `rule_id`, `health_record_id`, `alert_type`, `risk_level`, `title`, `description`, `trigger_value`, `threshold_range`, `alert_time`, `status`, `ai_assessment`, `ai_suggestion`, `alert_source`, `create_time`) VALUES
-- 王大爷高血压预警
(1, 1, 15, 'blood_pressure', 'high', '高血压危急值预警', '收缩压达到185mmHg，超过危急值阈值', '185/105', '>=180', DATE_SUB(NOW(), INTERVAL 3 DAY), 2, '患者血压处于高危水平，需立即干预', '建议立即联系患者，确认当前状况，必要时拨打急救电话', 'system', NOW()),
-- 李奶奶高血糖预警
(2, 5, 16, 'blood_sugar', 'high', '高血糖危急值预警', '餐后血糖达到17.5mmol/L，超过危急值', '17.5', '>=16.7', DATE_SUB(NOW(), INTERVAL 5 DAY), 2, '血糖严重超标，存在酮症酸中毒风险', '建议立即联系患者，询问是否有恶心、呕吐等症状，建议就医', 'system', NOW()),
-- 陈奶奶低血糖预警
(6, 7, 17, 'blood_sugar', 'high', '低血糖预警', '空腹血糖3.2mmol/L，低于安全阈值', '3.2', '<3.9', DATE_SUB(NOW(), INTERVAL 7 DAY), 2, '血糖过低，存在意识障碍风险', '建议立即联系患者，确认是否进食，必要时上门查看', 'system', NOW()),
-- 刘大爷血压偏高
(5, 2, NULL, 'blood_pressure', 'medium', '血压偏高预警', '收缩压165mmHg，血压控制不佳', '165/95', '140-180', DATE_SUB(NOW(), INTERVAL 1 DAY), 1, '血压控制不理想，存在心血管风险', '建议加强随访，评估用药依从性，必要时调整治疗方案', 'system', NOW()),
-- 何女士精神异常预警（网格员上报）
(14, NULL, NULL, 'mental_risk', 'high', '精神障碍患者异常', '家属反映患者近日情绪波动大，有伤人倾向', '风险等级高', '高风险', DATE_SUB(NOW(), INTERVAL 2 DAY), 1, '患者情绪不稳定，存在伤人风险', '建议增加随访频次，联系精神科医生评估', 'grid_report', NOW()),
-- 施女士高风险预警（网格员上报）
(18, NULL, NULL, 'mental_risk', 'urgent', '重度精神障碍患者失联', '独居重度精神障碍患者失联24小时', '紧急', '紧急', DATE_SUB(NOW(), INTERVAL 1 DAY), 1, '患者独居且病情严重，失联风险极高', '建议立即上门查看，必要时联系警方协助', 'grid_report', NOW());

-- =====================================================
-- 12. 添加预警处置记录
-- =====================================================

INSERT IGNORE INTO `alert_handle` (`alert_id`, `handler_id`, `handler_type`, `handle_type`, `handle_content`, `handle_result`, `handle_time`, `next_action`, `remark`, `create_time`) VALUES
-- 王大爷高血压预警处置
(1, 2, 'doctor', 'contact', '电话联系患者家属', '患者家属已带患者就医，调整用药方案', DATE_SUB(NOW(), INTERVAL 3 DAY), '继续监测血压', '处置及时', NOW()),
(1, 3, 'followup', 'visit', '上门随访', '患者血压已稳定，按时服药', DATE_SUB(NOW(), INTERVAL 2 DAY), '定期随访', '恢复良好', NOW()),
-- 李奶奶高血糖预警处置
(2, 2, 'doctor', 'contact', '电话联系家属', '家属带患者就医，调整胰岛素用量', DATE_SUB(NOW(), INTERVAL 5 DAY), '监测血糖', '已调整方案', NOW()),
-- 陈奶奶低血糖处置
(3, 3, 'followup', 'visit', '立即上门查看', '患者已进食，症状缓解，叮嘱用药后及时进食', DATE_SUB(NOW(), INTERVAL 7 DAY), '加强健康教育', '处置及时', NOW()),
-- 刘大爷血压偏高处置
(4, 3, 'followup', 'visit', '上门随访', '患者血压仍偏高，用药依从性良好', DATE_SUB(NOW(), INTERVAL 1 DAY), '建议医生调整用药', '需医生介入', NOW()),
-- 何女士精神异常处置
(5, 3, 'followup', 'contact', '联系家属', '家属正在安抚，情况暂时稳定', DATE_SUB(NOW(), INTERVAL 2 DAY), '精神科随访', '密切关注', NOW()),
(5, 4, 'doctor', 'contact', '联系精神科医生', '建议增加药量，密切观察', DATE_SUB(NOW(), INTERVAL 1 DAY), '增加随访频次', '医生已介入', NOW());

-- =====================================================
-- 13. 添加随访任务
-- =====================================================

INSERT IGNORE INTO `followup_task` (`elderly_id`, `worker_id`, `task_type`, `task_source`, `alert_id`, `plan_time`, `actual_time`, `status`, `priority`, `task_scene`, `description`, `complete_remark`, `create_time`) VALUES
-- 已完成任务
(1, 3, 1, 1, NULL, DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY), 2, 1, 'normal', '定期随访，血压监测', '血压控制尚可，继续规律服药', NOW()),
(2, 3, 1, 1, NULL, DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 10 DAY), 2, 2, 'key_population', '重点人群定期随访', '血糖控制一般，需加强监测', NOW()),
(13, 3, 2, 3, NULL, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), 2, 2, 'mental_risk', '精神障碍患者随访', '病情稳定，规律服药', NOW()),
(14, 3, 2, 3, NULL, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), 2, 3, 'mental_risk', '精神障碍患者随访', '情绪波动，需关注', NOW()),
-- 待执行任务
(5, 3, 2, 3, 4, DATE_ADD(NOW(), INTERVAL 1 DAY), NULL, 0, 2, 'key_population', '血压异常随访', NULL, NOW()),
(6, 3, 2, 3, NULL, DATE_ADD(NOW(), INTERVAL 2 DAY), NULL, 0, 3, 'key_population', '独居失能老人定期随访', NULL, NOW()),
(15, 2, 1, 1, NULL, DATE_ADD(NOW(), INTERVAL 3 DAY), NULL, 0, 2, 'mental_risk', '精神障碍患者定期随访', NULL, NOW()),
(19, 1, 1, 1, NULL, DATE_ADD(NOW(), INTERVAL 1 DAY), NULL, 0, 3, 'key_population', '重度失能老人上门随访', NULL, NOW()),
(20, 3, 2, 3, 6, DATE_ADD(NOW(), INTERVAL 1 DAY), NULL, 1, 3, 'mental_risk', '紧急上门查看失联老人', NULL, NOW()),
-- 执行中任务
(18, 2, 2, 3, 6, DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_SUB(NOW(), INTERVAL 2 HOUR), 1, 3, 'mental_risk', '紧急上门查找失联患者', NULL, NOW());

-- =====================================================
-- 14. 添加随访记录
-- =====================================================

INSERT IGNORE INTO `followup_record` (`task_id`, `elderly_id`, `worker_id`, `followup_method`, `followup_time`, `health_status`, `medication_compliance`, `lifestyle_status`, `mental_status`, `content`, `suggestion`, `problems`, `measures`, `next_followup_advice`, `remark`, `create_time`) VALUES
-- 王大爷随访记录
(1, 1, 3, 2, DATE_SUB(NOW(), INTERVAL 7 DAY), 2, 1, 1, 1, '血压145/92mmHg，心率78次/分，一般情况可', '继续规律服药，低盐饮食', '血压偶有波动', '加强血压监测', '两周后随访', '随访完成', NOW()),
-- 李奶奶随访记录
(2, 2, 3, 2, DATE_SUB(NOW(), INTERVAL 10 DAY), 2, 2, 2, 1, '血糖控制一般，餐后血糖8.5mmol/L', '建议调整饮食，规律用药', '血糖控制不理想', '建议医生调整方案', '一周后随访', '需重点关注', NOW()),
-- 马先生随访记录
(3, 13, 3, 2, DATE_SUB(NOW(), INTERVAL 5 DAY), 1, 1, 1, 1, '病情稳定，规律服药，无异常行为', '继续规律服药，定期复诊', '无', '无', '两周后随访', '病情稳定', NOW()),
-- 何女士随访记录
(4, 14, 3, 2, DATE_SUB(NOW(), INTERVAL 3 DAY), 2, 1, 2, 2, '近日情绪波动，睡眠不佳，有焦虑表现', '建议精神科复诊，考虑调整用药', '情绪波动，睡眠障碍', '已联系精神科医生', '增加随访频次', '需密切关注', NOW()),
-- 电话随访记录
(1, 3, 3, 1, DATE_SUB(NOW(), INTERVAL 14 DAY), 1, 1, 1, 1, '电话随访，一般情况良好', '继续保持', '无', '无', '定期随访', '电话随访', NOW()),
(2, 4, 3, 1, DATE_SUB(NOW(), INTERVAL 12 DAY), 1, 1, 1, 1, '电话随访，血压正常，无不适', '继续保持健康生活方式', '无', '无', '定期随访', '电话随访', NOW());

-- =====================================================
-- 15. 添加上门服务记录
-- =====================================================

INSERT IGNORE INTO `home_service` (`elderly_id`, `worker_id`, `service_type`, `service_source`, `alert_id`, `task_id`, `plan_time`, `start_time`, `end_time`, `service_address`, `status`, `description`, `service_content`, `service_result`, `elderly_condition`, `problems`, `suggestions`, `duration`, `priority`, `images`, `remark`, `create_time`) VALUES
-- 已完成服务
(2, 3, 1, 1, NULL, NULL, DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 9 DAY, INTERVAL 30 MINUTE), '北京市海淀区中关村科学院小区1号楼1单元102', 2, '为独居老人进行健康检查和血压监测', '测量血压、血糖，询问用药情况，健康宣教', '服务完成，血压130/80mmHg，血糖控制一般', '一般情况可，精神状态良好', '血糖控制不理想', '建议调整饮食，规律用药', 90, 2, '["service01.jpg","service02.jpg"]', '独居老人需重点关注', NOW()),
(6, 3, 5, 1, NULL, NULL, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY, INTERVAL 45 MINUTE), '北京市海淀区中关村科学院小区3号楼2单元302', 2, '为失能老人提供生活照料服务', '协助进食、翻身、擦洗、测量生命体征', '服务完成，生命体征平稳', '卧床，需全面照护', '失能状态，需长期照护', '建议家属考虑长期护理方案', 45, 3, '["service03.jpg"]', '重度失能老人', NOW()),
(13, 3, 3, 1, NULL, 3, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY, INTERVAL 60 MINUTE), '北京市海淀区中关村科学院小区1号楼3单元401', 2, '精神障碍患者随访', '询问服药情况，观察精神状态，心理支持', '服务完成，病情稳定', '精神状态稳定，配合治疗', '无', '继续规律服药，定期复诊', 60, 2, '["service04.jpg"]', '病情稳定', NOW()),
(19, 1, 5, 1, NULL, NULL, DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY, INTERVAL 60 MINUTE), '北京市海淀区中关村科学院小区1号楼2单元501', 2, '重度失能老人上门护理', '褥疮护理、翻身拍背、鼻饲护理', '服务完成，无异常情况', '卧床，多处褥疮', '褥疮护理困难', '建议专业护理机构介入', 60, 3, '["service05.jpg"]', '需专业护理', NOW()),
-- 待服务
(5, 3, 1, 3, 4, NULL, DATE_ADD(NOW(), INTERVAL 1 DAY), NULL, NULL, '北京市海淀区中关村科学院小区3号楼1单元401', 0, '血压异常上门随访', NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, NULL, '优先处理', NOW()),
(20, 3, 3, 3, 6, NULL, DATE_SUB(NOW(), INTERVAL 1 HOUR), NULL, NULL, '北京市海淀区科源小区1号楼1单元201', 0, '紧急上门查看失联老人', NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, NULL, '紧急任务', NOW()),
-- 进行中服务
(18, 2, 3, 3, 6, NULL, DATE_SUB(NOW(), INTERVAL 2 HOUR), DATE_SUB(NOW(), INTERVAL 2 HOUR), NULL, '北京市海淀区科源小区2号楼3单元401', 1, '紧急上门查找失联患者', '正在上门查找', NULL, NULL, NULL, NULL, NULL, 3, NULL, NULL, '进行中', NOW());

-- =====================================================
-- 16. 添加工作日志
-- =====================================================

INSERT IGNORE INTO `work_log` (`worker_id`, `log_date`, `log_type`, `title`, `content`, `work_duration`, `service_count`, `followup_count`, `visit_count`, `problems`, `next_plan`, `remark`, `create_time`) VALUES
-- 张护士工作日志
(3, DATE_SUB(NOW(), INTERVAL 1 DAY), 1, '日常随访工作', '完成5位老人的电话随访，2位上门随访', 480, 7, 5, 2, '部分老人血压控制不佳', '继续跟进血压异常老人', NULL, NOW()),
(3, DATE_SUB(NOW(), INTERVAL 2 DAY), 3, '上门服务记录', '为陈奶奶提供生活照料服务', 45, 1, 0, 1, NULL, NULL, NULL, NOW()),
(3, DATE_SUB(NOW(), INTERVAL 3 DAY), 2, '随访任务完成', '完成何女士的上门随访，情绪波动需关注', 120, 1, 1, 1, '精神障碍患者情绪波动', '增加随访频次，联系医生', NULL, NOW()),
(3, DATE_SUB(NOW(), INTERVAL 5 DAY), 3, '重点人群服务', '为李奶奶提供健康检查和血糖监测', 90, 1, 0, 1, '血糖控制不理想', '建议医生调整方案', NULL, NOW()),
-- 陈护工工作日志
(2, DATE_SUB(NOW(), INTERVAL 1 DAY), 1, '网格巡查', '巡查负责网格，了解老人情况', 360, 4, 3, 1, '施女士失联需查找', '继续跟进失联人员', NULL, NOW()),
(2, DATE_SUB(NOW(), INTERVAL 2 DAY), 2, '定期随访', '完成精神障碍患者随访', 180, 3, 3, 0, '林大爷病情稳定', '按计划继续随访', NULL, NOW()),
-- 李阿姨工作日志
(6, DATE_SUB(NOW(), INTERVAL 1 DAY), 1, '科源社区巡查', '巡查科源社区网格，电话联系老人', 420, 5, 4, 1, '孙爷爷行动不便', '增加上门频次', NULL, NOW()),
(6, DATE_SUB(NOW(), INTERVAL 3 DAY), 3, '上门服务', '为孙爷爷提供康复指导', 60, 1, 0, 1, '偏瘫康复进度慢', '继续康复训练', NULL, NOW());

-- =====================================================
-- 17. 添加精神状态评估记录
-- =====================================================

INSERT IGNORE INTO `mental_assessment` (`elderly_id`, `assessor_id`, `emotion_stability`, `sleep_quality`, `impulse_behavior`, `cognitive_status`, `mental_risk_level`, `assessment_time`, `remark`, `create_time`) VALUES
-- 马先生评估
(13, 3, 2, 2, 2, 2, 'low', DATE_SUB(NOW(), INTERVAL 5 DAY), '病情稳定，配合治疗', NOW()),
(13, 3, 2, 2, 2, 2, 'low', DATE_SUB(NOW(), INTERVAL 30 DAY), '病情稳定', NOW()),
-- 何女士评估
(14, 3, 3, 4, 3, 3, 'high', DATE_SUB(NOW(), INTERVAL 3 DAY), '情绪波动，睡眠差', NOW()),
(14, 3, 2, 3, 2, 2, 'medium', DATE_SUB(NOW(), INTERVAL 20 DAY), '病情基本稳定', NOW()),
-- 林大爷评估
(15, 2, 2, 2, 2, 3, 'low', DATE_SUB(NOW(), INTERVAL 10 DAY), '病情稳定', NOW()),
-- 许阿姨评估
(16, 2, 3, 3, 3, 3, 'medium', DATE_SUB(NOW(), INTERVAL 15 DAY), '有被害妄想，需关注', NOW()),
-- 朱先生评估
(17, 3, 3, 2, 2, 4, 'medium', DATE_SUB(NOW(), INTERVAL 12 DAY), '认知功能较差', NOW()),
-- 施女士评估
(18, 2, 4, 4, 4, 4, 'urgent', DATE_SUB(NOW(), INTERVAL 1 DAY), '病情严重，失联风险高', NOW()),
(18, 2, 3, 3, 3, 3, 'high', DATE_SUB(NOW(), INTERVAL 15 DAY), '病情不稳定', NOW());

-- =====================================================
-- 18. 添加精神异常事件上报
-- =====================================================

INSERT IGNORE INTO `mental_incident_report` (`elderly_id`, `reporter_id`, `incident_type`, `severity_level`, `urgent`, `incident_time`, `description`, `status`, `handler_id`, `handle_remark`, `handle_time`, `remark`, `create_time`) VALUES
-- 何女士情绪波动上报
(14, 3, 'aggressive', 'high', 0, DATE_SUB(NOW(), INTERVAL 2 DAY), '家属反映患者近日情绪波动大，有言语攻击行为', 2, 4, '已联系精神科医生，建议调整用药', DATE_SUB(NOW(), INTERVAL 1 DAY), '需持续关注', NOW()),
-- 施女士失联上报
(18, 3, 'lost_contact', 'urgent', 1, DATE_SUB(NOW(), INTERVAL 1 DAY), '独居重度精神障碍患者失联24小时，电话无人接听', 1, 2, NULL, NULL, '紧急查找中', NOW()),
-- 许阿姨妄想症状上报
(16, 2, 'delusion', 'medium', 0, DATE_SUB(NOW(), INTERVAL 10 DAY), '患者反映有人要害她，被害妄想加重', 2, 4, '已联系医生，建议复诊', DATE_SUB(NOW(), INTERVAL 9 DAY), '病情波动', NOW()),
-- 朱先生幻觉上报
(17, 3, 'hallucination', 'medium', 0, DATE_SUB(NOW(), INTERVAL 20 DAY), '患者称听到有人说话，幻觉症状', 2, 4, '已调整用药', DATE_SUB(NOW(), INTERVAL 19 DAY), '症状已缓解', NOW());

-- =====================================================
-- 19. 添加网格员上报记录
-- =====================================================

INSERT IGNORE INTO `grid_report` (`elderly_id`, `report_worker_id`, `report_type`, `disease_category`, `report_content`, `urgency_level`, `status`, `handler_id`, `handle_result`, `handle_time`, `create_time`) VALUES
-- 病情上报
(14, 3, 'disease', 'mental', '精神障碍患者何女士近日情绪波动大，需要上级关注', 2, 2, 4, '已联系精神科医生处理', DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),
-- 紧急求助
(18, 3, 'urgent', 'mental', '重度精神障碍患者施女士失联24小时，紧急求助', 3, 1, 2, NULL, NULL, NOW()),
-- 转诊申请
(5, 3, 'referral', 'chronic', '刘大爷血压控制不佳，建议转诊心内科', 2, 0, NULL, NULL, NULL, NOW()),
-- 普通病情上报
(6, 3, 'disease', 'chronic', '陈奶奶血糖控制不理想，需医生指导', 2, 2, 2, '已建议调整胰岛素用量', DATE_SUB(NOW(), INTERVAL 5 DAY), NOW());

-- =====================================================
-- 20. 添加诊疗记录
-- =====================================================

INSERT IGNORE INTO `medical_record` (`elderly_id`, `doctor_id`, `record_type`, `visit_time`, `chief_complaint`, `present_illness`, `past_history`, `physical_exam`, `diagnosis`, `diagnosis_code`, `treatment_plan`, `doctor_advice`, `followup_advice`, `next_visit_time`, `status`, `remark`, `create_time`) VALUES
-- 王大爷门诊
(1, 2, 1, DATE_SUB(NOW(), INTERVAL 30 DAY), '高血压复诊', '患者高血压病史10年，规律服药，近期血压偶有波动', '高血压病史10年', 'BP: 140/90mmHg，HR: 75次/分，心肺听诊无异常', '原发性高血压', 'I10', '继续氨氯地平5mg qd', '低盐饮食，规律服药，定期监测血压', '两周后复查血压', DATE_ADD(NOW(), INTERVAL 14 DAY), 1, '病情稳定', NOW()),
-- 李奶奶门诊
(2, 2, 1, DATE_SUB(NOW(), INTERVAL 20 DAY), '糖尿病复诊', '糖尿病病史多年，血糖控制一般', '糖尿病病史', '血糖：空腹7.8，餐后11.2', '2型糖尿病', 'E11', '调整降糖方案', '饮食控制，规律用药，监测血糖', '一周后复查血糖', DATE_ADD(NOW(), INTERVAL 7 DAY), 1, '需加强血糖控制', NOW()),
-- 刘大爷门诊
(5, 4, 1, DATE_SUB(NOW(), INTERVAL 15 DAY), '高血压+冠心病复诊', '高血压、冠心病多年，近期活动后胸闷', '高血压、冠心病，PCI术后', 'BP: 160/95mmHg，心界不大，心率80次/分', '高血压2级，冠心病PCI术后', 'I10,I25', '调整降压方案，加用单硝酸异山梨酯', '低盐低脂饮食，避免剧烈运动', '一周后复查', DATE_ADD(NOW(), INTERVAL 7 DAY), 1, '血压控制不佳', NOW()),
-- 何女士精神科门诊
(14, 4, 1, DATE_SUB(NOW(), INTERVAL 10 DAY), '双相情感障碍复诊', '情绪不稳定，时有焦虑', '双相情感障碍病史', '精神检查：情绪不稳，焦虑明显', '双相情感障碍', 'F31', '调整情绪稳定剂用量', '规律服药，定期复诊', '两周后复查', DATE_ADD(NOW(), INTERVAL 14 DAY), 1, '病情波动', NOW());

-- =====================================================
-- 21. 添加医嘱记录
-- =====================================================

INSERT IGNORE INTO `medical_order` (`elderly_id`, `doctor_id`, `record_id`, `order_type`, `content`, `medicine_name`, `dosage`, `frequency`, `usage`, `start_time`, `status`, `followup_frequency`, `remark`, `create_time`) VALUES
-- 王大爷医嘱
(1, 2, 1, 1, '氨氯地平片5mg每日1次口服', '氨氯地平片', '5mg', '每日1次', '口服', DATE_SUB(NOW(), INTERVAL 30 DAY), 1, '每两周随访1次', '长期医嘱', NOW()),
-- 李奶奶医嘱
(2, 2, 2, 1, '二甲双胍片0.5g每日2次随餐口服', '二甲双胍片', '0.5g', '每日2次', '随餐口服', DATE_SUB(NOW(), INTERVAL 20 DAY), 1, '每周随访1次', '长期医嘱', NOW()),
(2, 2, 2, 1, '格列美脲片2mg每日1次早餐前口服', '格列美脲片', '2mg', '每日1次', '早餐前口服', DATE_SUB(NOW(), INTERVAL 20 DAY), 1, '每周随访1次', '长期医嘱', NOW()),
-- 刘大爷医嘱
(5, 4, 3, 1, '硝苯地平控释片30mg每日1次晨起口服', '硝苯地平控释片', '30mg', '每日1次', '晨起口服', DATE_SUB(NOW(), INTERVAL 15 DAY), 1, '每周随访1次', '长期医嘱', NOW()),
(5, 4, 3, 1, '单硝酸异山梨酯片20mg每日2次口服', '单硝酸异山梨酯片', '20mg', '每日2次', '口服', DATE_SUB(NOW(), INTERVAL 15 DAY), 1, '每周随访1次', '新增医嘱', NOW()),
-- 何女士医嘱
(14, 4, 4, 1, '碳酸锂缓释片0.3g每日2次口服', '碳酸锂缓释片', '0.3g', '每日2次', '口服', DATE_SUB(NOW(), INTERVAL 10 DAY), 1, '每周随访1次', '调整用量', NOW()),
(14, 4, 4, 1, '利培酮片1mg每日2次口服', '利培酮片', '1mg', '每日2次', '口服', DATE_SUB(NOW(), INTERVAL 10 DAY), 1, '每周随访1次', '维持治疗', NOW());

-- =====================================================
-- 22. 添加问诊记录
-- =====================================================

INSERT IGNORE INTO `consultation` (`elderly_id`, `family_id`, `doctor_id`, `consultation_type`, `chief_complaint`, `symptoms`, `status`, `start_time`, `end_time`, `diagnosis`, `suggestion`, `create_time`) VALUES
-- 已完成问诊
(1, 4, 2, 1, '血压最近有点高，需要调整药吗？', '血压145/92，偶有头晕', 2, DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 10 DAY, INTERVAL 10 MINUTE), '血压控制尚可', '继续目前用药，加强监测，如持续高于140/90再考虑调整', NOW()),
(2, 4, 2, 1, '餐后血糖8.5，正常吗？', '血糖餐后8.5，无其他不适', 2, DATE_SUB(NOW(), INTERVAL 15 DAY), DATE_SUB(NOW(), INTERVAL 15 DAY, INTERVAL 15 MINUTE), '血糖控制一般', '餐后血糖目标<10，目前尚可，继续目前方案', NOW()),
(5, 10, 4, 1, '最近活动后胸闷，需要换药吗？', '活动后胸闷气短，血压160/95', 2, DATE_SUB(NOW(), INTERVAL 12 DAY), DATE_SUB(NOW(), INTERVAL 12 DAY, INTERVAL 20 MINUTE), '心功能不全可能', '建议心内科就诊，调整用药，避免剧烈运动', NOW()),
-- 进行中的问诊
(14, 9, 4, 1, '最近情绪不稳定，睡不好', '情绪波动，失眠，焦虑', 1, DATE_SUB(NOW(), INTERVAL 1 HOUR), NULL, NULL, NULL, NOW()),
-- 待接诊问诊
(6, 10, NULL, 1, '血糖控制不好，怎么办？', '血糖偏高，饮食控制不佳', 0, NULL, NULL, NULL, NULL, NOW());

-- =====================================================
-- 23. 添加处方记录
-- =====================================================

INSERT IGNORE INTO `drug_prescription` (`prescription_no`, `elderly_id`, `doctor_id`, `consultation_id`, `diagnosis`, `total_amount`, `status`, `issue_time`, `valid_days`, `remark`, `create_time`) VALUES
('RX20240001', 1, 2, 1, '原发性高血压', 35.80, 1, DATE_SUB(NOW(), INTERVAL 10 DAY), 3, '氨氯地平片1盒', NOW()),
('RX20240002', 2, 2, 2, '2型糖尿病', 47.50, 1, DATE_SUB(NOW(), INTERVAL 15 DAY), 3, '二甲双胍+格列美脲', NOW()),
('RX20240003', 5, 4, 3, '高血压+冠心病', 156.80, 0, DATE_SUB(NOW(), INTERVAL 12 DAY), 3, '硝苯地平+单硝酸异山梨酯+氯吡格雷', NOW()),
('RX20240004', 13, 4, NULL, '精神分裂症', 37.20, 1, DATE_SUB(NOW(), INTERVAL 20 DAY), 7, '氟哌啶醇片', NOW()),
('RX20240005', 14, 4, NULL, '双相情感障碍', 79.00, 1, DATE_SUB(NOW(), INTERVAL 18 DAY), 7, '碳酸锂+利培酮', NOW());

-- 添加处方明细
INSERT IGNORE INTO `drug_prescription_item` (`prescription_id`, `drug_id`, `drug_name`, `specification`, `quantity`, `unit`, `dosage`, `frequency`, `usage_method`, `unit_price`, `subtotal`, `remark`, `create_time`) VALUES
(1, 1, '氨氯地平片', '5mg×28片/盒', 1, '盒', '5mg', '每日1次', '晨起口服', 35.80, 35.80, NULL, NOW()),
(2, 3, '二甲双胍片', '0.5g×48片/盒', 1, '盒', '0.5g', '每日2次', '随餐口服', 18.60, 18.60, NULL, NOW()),
(2, 4, '格列美脲片', '2mg×15片/盒', 1, '盒', '2mg', '每日1次', '早餐前口服', 28.90, 28.90, NULL, NOW()),
(3, 2, '硝苯地平控释片', '30mg×7片/盒', 4, '盒', '30mg', '每日1次', '晨起口服', 42.50, 170.00, NULL, NOW()),
(4, 8, '氟哌啶醇片', '2mg×100片/瓶', 3, '瓶', '2mg', '每日2次', '口服', 12.40, 37.20, NULL, NOW()),
(5, 10, '碳酸锂缓释片', '0.3g×30片/盒', 2, '盒', '0.3g', '每日2次', '口服', 22.30, 44.60, NULL, NOW()),
(5, 9, '利培酮片', '1mg×30片/盒', 1, '盒', '1mg', '每日2次', '口服', 56.70, 56.70, NULL, NOW());

-- =====================================================
-- 24. 添加系统配置
-- =====================================================

INSERT IGNORE INTO `system_config` (`category`, `config_key`, `config_value`, `config_name`, `description`, `create_time`) VALUES
('basic', 'system.name', '老年人慢性病监测预警系统', '系统名称', '系统显示名称', NOW()),
('basic', 'system.version', 'v2.0', '系统版本', '当前系统版本', NOW()),
('alert', 'alert.blood_pressure.high', '140', '高血压阈值', '收缩压高压预警阈值', NOW()),
('alert', 'alert.blood_pressure.low', '90', '低血压阈值', '收缩压低压预警阈值', NOW()),
('alert', 'alert.blood_sugar.high', '11.1', '高血糖阈值', '血糖高预警阈值', NOW()),
('alert', 'alert.blood_sugar.low', '3.9', '低血糖阈值', '血糖低预警阈值', NOW()),
('alert', 'alert.heart_rate.high', '100', '心率过快阈值', '心率过快预警阈值', NOW()),
('alert', 'alert.heart_rate.low', '60', '心率过慢阈值', '心率过慢预警阈值', NOW()),
('security', 'password.min_length', '6', '密码最小长度', '密码最小长度要求', NOW()),
('security', 'login.max_retry', '5', '登录最大重试次数', '登录失败最大重试次数', NOW()),
('backup', 'backup.auto_enable', 'false', '自动备份', '是否启用自动备份', NOW()),
('backup', 'backup.auto_interval', '7', '自动备份间隔', '自动备份间隔天数', NOW());

-- =====================================================
-- 25. 添加AI模型配置
-- =====================================================

INSERT IGNORE INTO `ai_model_config` (`config_key`, `config_value`, `config_type`, `category`, `description`, `value_type`, `min_value`, `max_value`, `status`, `create_time`) VALUES
('bp_high_threshold', '140', 'threshold', 'blood_pressure', '收缩压高压阈值', 'number', 120, 200, 1, NOW()),
('bp_low_threshold', '90', 'threshold', 'blood_pressure', '收缩压低压阈值', 'number', 60, 120, 1, NOW()),
('bs_high_threshold', '11.1', 'threshold', 'blood_sugar', '血糖高阈值', 'number', 7.0, 20.0, 1, NOW()),
('bs_low_threshold', '3.9', 'threshold', 'blood_sugar', '血糖低阈值', 'number', 2.0, 6.0, 1, NOW()),
('hr_high_threshold', '100', 'threshold', 'heart_rate', '心率快阈值', 'number', 80, 150, 1, NOW()),
('hr_low_threshold', '60', 'threshold', 'heart_rate', '心率慢阈值', 'number', 40, 80, 1, NOW()),
('model_version', 'v1.0', 'param', 'model', '模型版本', 'string', NULL, NULL, 1, NOW()),
('risk_weights', '{"bp":0.3,"bs":0.3,"hr":0.2,"age":0.2}', 'param', 'model', '风险评估权重', 'json', NULL, NULL, 1, NOW());

-- =====================================================
-- 26. 添加通知记录
-- =====================================================

INSERT IGNORE INTO `notification` (`user_id`, `notify_type`, `title`, `content`, `biz_id`, `biz_type`, `priority`, `is_read`, `read_time`, `send_time`, `create_time`) VALUES
-- 给医生的预警通知
(2, 'alert', '高血压危急值预警', '患者王大爷血压达到185/105mmHg，需立即处理', 1, 'alert_event', 3, 1, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), NOW()),
(2, 'alert', '高血糖危急值预警', '患者李奶奶血糖达到17.5mmol/L，需立即处理', 2, 'alert_event', 3, 1, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), NOW()),
-- 给随访人员的任务通知
(3, 'task', '新随访任务', '您有新的随访任务：王大爷血压异常随访', 5, 'followup_task', 2, 0, NULL, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),
(3, 'task', '紧急随访任务', '您有紧急随访任务：陈奶奶上门随访', 6, 'followup_task', 3, 0, NULL, DATE_SUB(NOW(), INTERVAL 5 DAY), NOW()),
-- 给家属的预警通知
(4, 'alert', '血压异常提醒', '您关注的王大爷血压异常，请关注', 1, 'alert_event', 2, 1, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), NOW()),
(4, 'alert', '血糖异常提醒', '您关注的李奶奶血糖异常，请关注', 2, 'alert_event', 2, 1, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY), NOW()),
-- 系统通知
(2, 'system', '系统维护通知', '系统将于本周日凌晨2点进行维护', NULL, 'system', 1, 0, NULL, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),
(3, 'system', '随访任务提醒', '您本周有5个随访任务待完成', NULL, 'system', 1, 0, NULL, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW());

-- =====================================================
-- 27. 添加AI评估日志
-- =====================================================

INSERT IGNORE INTO `ai_assessment_log` (`elderly_id`, `assessment_type`, `input_data`, `result_data`, `risk_level`, `risk_score`, `model_version`, `execution_time`, `trigger_source`, `triggered_alert`, `alert_event_id`, `create_time`) VALUES
(1, 'risk_assessment', '{"bp_high":145,"bp_low":92,"age":74}', '{"risk_factors":["血压偏高"],"suggestions":["加强监测"]}', 'medium', 65.5, 'v1.0', 150, 'auto', 0, NULL, DATE_SUB(NOW(), INTERVAL 7 DAY)),
(2, 'risk_assessment', '{"bs":8.5,"bp_high":130,"age":76}', '{"risk_factors":["血糖偏高"],"suggestions":["调整饮食"]}', 'medium', 60.2, 'v1.0', 120, 'auto', 0, NULL, DATE_SUB(NOW(), INTERVAL 10 DAY)),
(1, 'risk_assessment', '{"bp_high":185,"bp_low":105,"age":74}', '{"risk_factors":["血压危急值"],"suggestions":["立即就医"]}', 'high', 95.0, 'v1.0', 180, 'auto', 1, 1, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(2, 'risk_assessment', '{"bs":17.5,"age":76}', '{"risk_factors":["血糖危急值"],"suggestions":["立即就医"]}', 'high', 92.5, 'v1.0', 160, 'auto', 1, 2, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(14, 'risk_assessment', '{"mental_status":"unstable","medication_compliance":"good"}', '{"risk_factors":["情绪波动"],"suggestions":["增加随访"]}', 'high', 78.5, 'v1.0', 200, 'followup', 0, NULL, DATE_SUB(NOW(), INTERVAL 3 DAY));

-- =====================================================
-- 数据插入完成
-- =====================================================

SELECT CONCAT('数据初始化完成！共插入：',
    (SELECT COUNT(*) FROM sys_user WHERE id > 4), '位用户, ',
    (SELECT COUNT(*) FROM grid_community WHERE id > 6), '个社区网格, ',
    (SELECT COUNT(*) FROM elderly_info), '位老年人, ',
    (SELECT COUNT(*) FROM family_binding WHERE id > 6), '条家属绑定, ',
    (SELECT COUNT(*) FROM elderly_chronic_disease), '条慢性病记录, ',
    (SELECT COUNT(*) FROM health_record), '条健康记录, ',
    (SELECT COUNT(*) FROM medication_record), '条用药记录, ',
    (SELECT COUNT(*) FROM symptom_record), '条症状记录, ',
    (SELECT COUNT(*) FROM alert_event), '条预警事件, ',
    (SELECT COUNT(*) FROM alert_handle), '条预警处置, ',
    (SELECT COUNT(*) FROM followup_task), '条随访任务, ',
    (SELECT COUNT(*) FROM followup_record), '条随访记录, ',
    (SELECT COUNT(*) FROM home_service), '条上门服务, ',
    (SELECT COUNT(*) FROM work_log), '条工作日志, ',
    (SELECT COUNT(*) FROM mental_assessment), '条精神评估, ',
    (SELECT COUNT(*) FROM mental_incident_report), '条精神事件, ',
    (SELECT COUNT(*) FROM grid_report), '条网格上报, ',
    (SELECT COUNT(*) FROM medical_record), '条诊疗记录, ',
    (SELECT COUNT(*) FROM medical_order), '条医嘱, ',
    (SELECT COUNT(*) FROM consultation), '条问诊, ',
    (SELECT COUNT(*) FROM drug_prescription), '条处方'
) AS '数据统计';
