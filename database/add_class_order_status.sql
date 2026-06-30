-- 课程完成状态功能 - 数据库迁移脚本
-- 执行日期: 2025-11-22

-- 1. 添加状态字段到 class_order 表
ALTER TABLE class_order 
ADD COLUMN status VARCHAR(20) DEFAULT 'pending' COMMENT '课程状态：pending-待上课, completed-已完成, cancelled-已取消';

-- 2. 添加完成时间字段
ALTER TABLE class_order
ADD COLUMN completed_at TIMESTAMP NULL COMMENT '完成时间';

-- 3. 更新现有数据的状态为 pending
UPDATE class_order SET status = 'pending' WHERE status IS NULL;

-- 4. 创建索引以提高查询性能
CREATE INDEX idx_class_order_status ON class_order(status);

-- 验证
SELECT 'Migration completed successfully!' AS message;
SELECT COUNT(*) AS total_orders, status, COUNT(*) AS count_by_status 
FROM class_order 
GROUP BY status;
