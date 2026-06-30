-- 课程评价功能 - 数据库迁移脚本
-- 执行前请先备份数据库

CREATE TABLE IF NOT EXISTS class_review (
    review_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '评价ID',
    order_id INT NOT NULL UNIQUE COMMENT '课程订单ID，每次上课仅允许评价一次',
    class_id INT NOT NULL COMMENT '课程ID',
    member_account VARCHAR(50) NOT NULL COMMENT '会员账号',
    coach_name VARCHAR(100) NOT NULL COMMENT '教练名称',
    rating INT NOT NULL COMMENT '评分，1-5分',
    review_content VARCHAR(500) NULL COMMENT '文字评价',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
    CONSTRAINT chk_class_review_rating CHECK (rating >= 1 AND rating <= 5)
);

CREATE INDEX idx_class_review_member ON class_review(member_account);
CREATE INDEX idx_class_review_coach ON class_review(coach_name);
CREATE INDEX idx_class_review_rating ON class_review(rating);
CREATE INDEX idx_class_review_created_at ON class_review(created_at);

SELECT 'class_review migration completed successfully!' AS message;
