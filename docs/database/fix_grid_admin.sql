-- =====================================================
-- 修复社区管理员和网格员数据
-- 添加具体的操作者账号：grid_admin001 和 grid_worker001
-- =====================================================

USE yjxt;

-- 1. 添加缺失的角色
INSERT IGNORE INTO `sys_role` (`role_name`, `role_code`, `description`, `sort_order`) VALUES
('社区级网格管理员', 'grid_admin', '社区级管理员，负责整个社区的网格管理和数据统计', 5),
('小区级网格员', 'grid_worker', '小区级网格员，负责具体小区/楼栋的随访和数据采集', 6);

-- 2. 添加具体的社区管理员和网格员用户（密码：123456）
INSERT IGNORE INTO `sys_user` (`username`, `password`, `real_name`, `id_card`, `phone`, `email`, `gender`, `birth_date`, `role_code`, `status`, `create_time`) VALUES
-- 社区管理员（科学院社区）
('grid_admin001', '123456', '张管理员', '110101197510101234', '13800138001', 'admin@community.com', 1, '1975-10-10', 'grid_admin', 1, NOW()),
-- 小区级网格员（科学院社区网格1）
('grid_worker001', '123456', '李网格员', '110101198505052345', '13800138002', 'worker@community.com', 2, '1985-05-05', 'grid_worker', 1, NOW()),
-- 另一个网格员（科学院社区网格2）
('grid_worker002', '123456', '王网格员', '110101198808088888', '13800138003', 'worker2@community.com', 1, '1988-08-08', 'grid_worker', 1, NOW());

-- 3. 查看新添加的用户ID
SELECT '新添加的用户数据' as info;
SELECT id, username, real_name, role_code FROM `sys_user` WHERE `username` IN ('grid_admin001', 'grid_worker001', 'grid_worker002');

-- 4. 清空并重新插入 grid_worker 数据
DELETE FROM `worker_grid_scope`;
DELETE FROM `grid_worker`;

-- 5. 重新插入网格员数据（使用具体的新用户）
INSERT INTO `grid_worker` (`user_id`, `community_id`, `worker_no`, `work_area`, `entry_date`, `qualification`, `worker_level`, `status`, `create_time`)
SELECT
    u.id as user_id,
    4 as community_id,
    'AD001' as worker_no,
    '负责科学院社区整体管理工作，包括网格员调度和数据统计' as work_area,
    '2020-01-01' as entry_date,
    '社会工作师' as qualification,
    1 as worker_level,  -- 社区级
    1 as status,
    NOW() as create_time
FROM `sys_user` u WHERE u.username = 'grid_admin001'
UNION ALL
SELECT
    u.id,
    4,
    'GW001',
    '负责科学院社区网格1的老年人随访工作，约50户',
    '2022-03-01',
    '养老护理员中级',
    2,  -- 小区级
    1,
    NOW()
FROM `sys_user` u WHERE u.username = 'grid_worker001'
UNION ALL
SELECT
    u.id,
    4,
    'GW002',
    '负责科学院社区网格2的老年人随访工作，约45户',
    '2023-06-01',
    '健康管理师',
    2,
    1,
    NOW()
FROM `sys_user` u WHERE u.username = 'grid_worker002'
UNION ALL
-- 保留原来的随访人员作为网格员（如果存在）
SELECT
    u.id,
    4,
    'GW003',
    '负责科学院社区网格3的老年人随访工作',
    '2023-03-01',
    '养老护理员中级',
    2,
    1,
    NOW()
FROM `sys_user` u WHERE u.username = 'followup002' AND NOT EXISTS (SELECT 1 FROM (SELECT username FROM sys_user WHERE username IN ('grid_worker001', 'grid_worker002')) t)
UNION ALL
SELECT
    u.id,
    4,
    'GW004',
    '负责科学院社区网格4的老年人随访工作',
    '2023-06-01',
    '健康管理师',
    2,
    1,
    NOW()
FROM `sys_user` u WHERE u.username = 'followup003' AND NOT EXISTS (SELECT 1 FROM (SELECT username FROM sys_user WHERE username IN ('grid_worker001', 'grid_worker002')) t)
UNION ALL
SELECT
    u.id,
    8,
    'GW005',
    '负责科源社区网格1、2的老年人随访工作',
    '2022-01-01',
    '养老护理员高级',
    2,
    1,
    NOW()
FROM `sys_user` u WHERE u.username = 'followup004';

-- 6. 添加网格员管辖范围
INSERT INTO `worker_grid_scope` (`worker_id`, `small_grid_id`, `primary_flag`, `status`, `create_time`)
-- grid_worker001 负责网格1
SELECT gw.id, 5, 1, 1, NOW()
FROM `grid_worker` gw JOIN `sys_user` u ON gw.user_id = u.id WHERE u.username = 'grid_worker001'
UNION ALL
-- grid_worker002 负责网格2
SELECT gw.id, 6, 1, 1, NOW()
FROM `grid_worker` gw JOIN `sys_user` u ON gw.user_id = u.id WHERE u.username = 'grid_worker002'
UNION ALL
-- followup002（如果存在）负责网格3
SELECT gw.id, 7, 1, 1, NOW()
FROM `grid_worker` gw JOIN `sys_user` u ON gw.user_id = u.id WHERE u.username = 'followup002'
UNION ALL
-- followup003（如果存在）负责网格4
SELECT gw.id, 8, 1, 1, NOW()
FROM `grid_worker` gw JOIN `sys_user` u ON gw.user_id = u.id WHERE u.username = 'followup003'
UNION ALL
-- followup004 负责科源社区
SELECT gw.id, 9, 1, 1, NOW()
FROM `grid_worker` gw JOIN `sys_user` u ON gw.user_id = u.id WHERE u.username = 'followup004'
UNION ALL
SELECT gw.id, 10, 0, 1, NOW()
FROM `grid_worker` gw JOIN `sys_user` u ON gw.user_id = u.id WHERE u.username = 'followup004';

-- 7. 更新老年人档案中的 grid_worker_id
-- 网格1的老人分配给 grid_worker001
UPDATE `elderly_info` e
SET `grid_worker_id` = (
    SELECT gw.id FROM `grid_worker` gw
    JOIN `sys_user` u ON gw.user_id = u.id
    WHERE u.username = 'grid_worker001'
)
WHERE e.small_grid_id = 5;

-- 网格2的老人分配给 grid_worker002
UPDATE `elderly_info` e
SET `grid_worker_id` = (
    SELECT gw.id FROM `grid_worker` gw
    JOIN `sys_user` u ON gw.user_id = u.id
    WHERE u.username = 'grid_worker002'
)
WHERE e.small_grid_id = 6;

-- 网格3的老人分配给 followup002
UPDATE `elderly_info` e
SET `grid_worker_id` = (
    SELECT gw.id FROM `grid_worker` gw
    JOIN `sys_user` u ON gw.user_id = u.id
    WHERE u.username = 'followup002'
)
WHERE e.small_grid_id = 7;

-- 网格4的老人分配给 followup003
UPDATE `elderly_info` e
SET `grid_worker_id` = (
    SELECT gw.id FROM `grid_worker` gw
    JOIN `sys_user` u ON gw.user_id = u.id
    WHERE u.username = 'followup003'
)
WHERE e.small_grid_id = 8;

-- 8. 验证修复结果
SELECT '============================================' as info;
SELECT '新增用户账号信息' as info;
SELECT '============================================' as info;
SELECT
    username as '账号',
    real_name as '姓名',
    role_code as '角色',
    '123456' as '密码'
FROM `sys_user`
WHERE `username` IN ('grid_admin001', 'grid_worker001', 'grid_worker002');

SELECT '============================================' as info;
SELECT '网格员数据' as info;
SELECT '============================================' as info;
SELECT
    gw.worker_no as '工号',
    gw.worker_level as '级别(1=社区,2=小区)',
    u.username as '账号',
    u.real_name as '姓名',
    u.role_code as '角色',
    gc.name as '所属社区'
FROM `grid_worker` gw
JOIN `sys_user` u ON gw.user_id = u.id
LEFT JOIN `grid_community` gc ON gw.community_id = gc.id;

SELECT '============================================' as info;
SELECT '网格员管辖范围' as info;
SELECT '============================================' as info;
SELECT
    u.real_name as '网格员',
    gc.name as '管辖网格',
    wgs.primary_flag as '是否主责'
FROM `worker_grid_scope` wgs
JOIN `grid_worker` gw ON wgs.worker_id = gw.id
JOIN `sys_user` u ON gw.user_id = u.id
JOIN `grid_community` gc ON wgs.small_grid_id = gc.id;

SELECT '============================================' as info;
SELECT '修复完成！可使用以下账号登录：' as info;
SELECT '  社区管理员：grid_admin001 / 123456' as info;
SELECT '  网格员：grid_worker001 / 123456' as info;
SELECT '  网格员：grid_worker002 / 123456' as info;
SELECT '============================================' as info;
