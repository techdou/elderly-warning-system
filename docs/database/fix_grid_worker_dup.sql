-- =====================================================
-- 修复 grid_worker 表中 user_id 重复的数据
-- 原因：fix_grid_admin.sql 可能被多次执行，导致同一 user_id
--       存在多条记录，引发 selectOne() 返回多行异常
-- =====================================================

USE yjxt;

-- 1. 查看当前重复情况
SELECT '===== 重复的 grid_worker 记录 =====' AS info;
SELECT user_id, COUNT(*) AS cnt, GROUP_CONCAT(id) AS ids
FROM grid_worker
WHERE deleted = 0
GROUP BY user_id
HAVING cnt > 1;

-- 2. 删除重复记录，只保留每个 user_id 下 id 最小的那一条
-- 先删除关联的 worker_grid_scope 记录
DELETE wgs FROM worker_grid_scope wgs
INNER JOIN grid_worker gw ON wgs.worker_id = gw.id
WHERE gw.deleted = 0
  AND gw.id NOT IN (
    SELECT min_id FROM (
      SELECT MIN(id) AS min_id
      FROM grid_worker
      WHERE deleted = 0
      GROUP BY user_id
    ) t
  );

-- 删除重复的 grid_worker 记录（保留 id 最小的）
DELETE FROM grid_worker
WHERE deleted = 0
  AND id NOT IN (
    SELECT min_id FROM (
      SELECT MIN(id) AS min_id
      FROM grid_worker
      WHERE deleted = 0
      GROUP BY user_id
    ) t
  );

-- 3. 验证修复结果（每个 user_id 应该只有一条记录）
SELECT '===== 修复后验证 =====' AS info;
SELECT user_id, COUNT(*) AS cnt
FROM grid_worker
WHERE deleted = 0
GROUP BY user_id
HAVING cnt > 1;

SELECT '===== 当前 grid_worker 数据 =====' AS info;
SELECT
    gw.id,
    gw.user_id,
    u.username,
    u.real_name,
    gw.worker_level,
    gw.community_id,
    gc.name AS community_name,
    gw.worker_no
FROM grid_worker gw
LEFT JOIN sys_user u ON gw.user_id = u.id
LEFT JOIN grid_community gc ON gw.community_id = gc.id
WHERE gw.deleted = 0
ORDER BY gw.id;

SELECT '===== 修复完成 =====' AS info;
