-- ========================================
-- ID修改功能完整实现指南
-- ========================================

/*
 * 功能说明：
 * 本系统已实现员工账号、器材ID、课程ID的修改功能
 * 
 * API端点：
 * 1. PUT /api/employees/{oldAccount}/change-account?newAccount={newAccount}
 * 2. PUT /api/equipment/{oldId}/change-id?newId={newId}
 * 3. PUT /api/classes/{oldId}/change-id?newId={newId}
 * 
 * 注意事项：
 * - 修改主键ID时会自动检查新ID是否已存在
 * - 如果存在外键约束，需要先处理关联数据
 * - 建议在低峰期进行ID修改操作
 */

USE gym_system;

-- ========================================
-- 方案1：重置AUTO_INCREMENT（推荐）
-- ========================================
-- 这种方式不修改现有数据，只影响新添加的记录

-- 重置员工账号起始值为100
ALTER TABLE employee AUTO_INCREMENT = 100;

-- 重置器材ID起始值为100
ALTER TABLE equipment AUTO_INCREMENT = 100;

-- 重置课程ID起始值为100
ALTER TABLE class_table AUTO_INCREMENT = 100;

-- 验证当前AUTO_INCREMENT值
SELECT 
    TABLE_NAME,
    AUTO_INCREMENT
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'gym_system'
  AND TABLE_NAME IN ('employee', 'equipment', 'class_table');

-- ========================================
-- 方案2：批量修改现有ID（谨慎使用）
-- ========================================
-- 注意：直接修改主键可能导致约束冲突，建议使用API逐个修改

-- 示例：将员工账号从旧值改为新值
-- UPDATE employee SET employee_account = 新账号 WHERE employee_account = 旧账号;

-- 示例：将器材ID从旧值改为新值
-- UPDATE equipment SET equipment_id = 新ID WHERE equipment_id = 旧ID;

-- 示例：将课程ID从旧值改为新值
-- 注意：需要先更新class_order表中的外键引用
-- UPDATE class_order SET class_id = 新ID WHERE class_id = 旧ID;
-- UPDATE class_table SET class_id = 新ID WHERE class_id = 旧ID;

-- ========================================
-- 方案3：清空表并重新插入（最彻底）
-- ========================================
-- 警告：此操作会删除所有数据，请先备份！

-- 备份数据
-- CREATE TABLE employee_backup AS SELECT * FROM employee;
-- CREATE TABLE equipment_backup AS SELECT * FROM equipment;
-- CREATE TABLE class_table_backup AS SELECT * FROM class_table;

-- 清空表
-- TRUNCATE TABLE employee;
-- TRUNCATE TABLE equipment;
-- TRUNCATE TABLE class_table;

-- 重置AUTO_INCREMENT
-- ALTER TABLE employee AUTO_INCREMENT = 1;
-- ALTER TABLE equipment AUTO_INCREMENT = 1;
-- ALTER TABLE class_table AUTO_INCREMENT = 1;

-- 重新插入数据（ID会自动从1开始）
-- INSERT INTO employee SELECT * FROM employee_backup;

-- ========================================
-- 查询当前ID使用情况
-- ========================================

-- 查看员工账号分布
SELECT 
    MIN(employee_account) AS min_account,
    MAX(employee_account) AS max_account,
    COUNT(*) AS total_employees
FROM employee;

-- 查看器材ID分布
SELECT 
    MIN(equipment_id) AS min_id,
    MAX(equipment_id) AS max_id,
    COUNT(*) AS total_equipment
FROM equipment;

-- 查看课程ID分布
SELECT 
    MIN(class_id) AS min_id,
    MAX(class_id) AS max_id,
    COUNT(*) AS total_classes
FROM class_table;

-- 查找ID间隙（可用于填补）
SELECT 
    t1.employee_account + 1 AS gap_start,
    MIN(t2.employee_account) - 1 AS gap_end
FROM employee t1
LEFT JOIN employee t2 ON t1.employee_account < t2.employee_account
GROUP BY t1.employee_account
HAVING gap_start < MIN(t2.employee_account);

-- ========================================
-- 完成
-- ========================================
SELECT '请根据实际需求选择合适的方案' AS message;
SELECT '推荐使用方案1（重置AUTO_INCREMENT）或通过前端API逐个修改ID' AS recommendation;
