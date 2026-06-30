-- ========================================
-- 新增功能：会员健身数据追踪 + 财务报表 + 续费提醒增强
-- ========================================

USE gym_system;

-- ========================================
-- 1. 会员健身数据记录表 (member_fitness_record)
-- ========================================
CREATE TABLE IF NOT EXISTS member_fitness_record (
    record_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    member_account VARCHAR(50) NOT NULL COMMENT '会员账号',
    record_date DATE NOT NULL COMMENT '记录日期',
    weight DECIMAL(5,2) COMMENT '体重(kg)',
    body_fat_rate DECIMAL(5,2) COMMENT '体脂率(%)',
    muscle_mass DECIMAL(5,2) COMMENT '肌肉量(kg)',
    bmi DECIMAL(5,2) COMMENT 'BMI指数',
    chest_circumference DECIMAL(5,2) COMMENT '胸围(cm)',
    waist_circumference DECIMAL(5,2) COMMENT '腰围(cm)',
    hip_circumference DECIMAL(5,2) COMMENT '臀围(cm)',
    notes TEXT COMMENT '备注',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (member_account) REFERENCES member(member_account) ON DELETE CASCADE,
    INDEX idx_fitness_member (member_account),
    INDEX idx_fitness_date (record_date)
) COMMENT='会员健身数据记录表';

-- ========================================
-- 2. 财务记录表 (finance_record)
-- ========================================
CREATE TABLE IF NOT EXISTS finance_record (
    record_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    record_date DATE NOT NULL COMMENT '日期',
    record_type VARCHAR(50) NOT NULL COMMENT '类型：收入/支出',
    category VARCHAR(50) NOT NULL COMMENT '分类：会员充值/私教课/器材/工资/水电/维护',
    amount DECIMAL(15,2) NOT NULL COMMENT '金额',
    description VARCHAR(255) COMMENT '描述',
    related_account VARCHAR(50) COMMENT '关联账号（会员/员工）',
    operator VARCHAR(50) COMMENT '操作员',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_finance_date (record_date),
    INDEX idx_finance_type (record_type),
    INDEX idx_finance_category (category)
) COMMENT='财务记录表';

-- ========================================
-- 3. 续费提醒配置表 (renewal_reminder_config)
-- ========================================
CREATE TABLE IF NOT EXISTS renewal_reminder_config (
    config_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID',
    days_before INT NOT NULL COMMENT '提前天数',
    reminder_level VARCHAR(20) NOT NULL COMMENT '提醒级别：info/warning/danger',
    message_template TEXT NOT NULL COMMENT '消息模板',
    is_enabled TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='续费提醒配置表';

-- 插入默认续费提醒配置
INSERT INTO renewal_reminder_config (days_before, reminder_level, message_template, is_enabled) VALUES
(30, 'info',    '尊敬的{name}会员，您的会员卡将于{days}天后（{expireDate}）到期，请注意安排续费时间。', 1),
(14, 'warning', '尊敬的{name}会员，您的会员卡将于{days}天后（{expireDate}）到期，请尽快办理续费手续。', 1),
(7,  'warning', '尊敬的{name}会员，您的会员卡即将在{days}天后（{expireDate}）到期！请及时续费，避免影响正常使用。', 1),
(3,  'danger',  '亲爱的{name}会员，您的会员卡还有{days}天（{expireDate}）到期！请立即续费，以免中断服务。', 1),
(1,  'danger',  '紧急提醒！{name}会员，您的会员卡明天（{expireDate}）即将到期！请今天务必办理续费，谢谢！', 1);

-- ========================================
-- 4. 从现有充值记录同步部分财务数据（示例数据）
-- ========================================
INSERT INTO finance_record (record_date, record_type, category, amount, description, related_account, operator)
SELECT 
    DATE(recharge_date),
    '收入',
    '会员充值',
    recharge_amount,
    CONCAT(recharge_type, ' - 延期', recharge_duration, '个月'),
    member_account,
    'system'
FROM recharge
WHERE payment_status = '已到账'
LIMIT 100;

-- ========================================
-- 5. 插入示例健身数据
-- ========================================
INSERT INTO member_fitness_record 
    (member_account, record_date, weight, body_fat_rate, muscle_mass, bmi, chest_circumference, waist_circumference, hip_circumference, notes)
VALUES
    ('2025009867', '2026-01-01', 68.0, 20.5, 52.0, 20.99, 90.0, 75.0, 92.0, '入会初始数据'),
    ('2025009867', '2026-02-01', 67.2, 19.8, 52.5, 20.74, 91.0, 74.0, 91.5, '一个月后数据'),
    ('2025009867', '2026-03-01', 66.5, 19.0, 53.0, 20.52, 92.0, 73.0, 91.0, '两个月后数据'),
    ('2025001001', '2026-01-01', 70.0, 18.0, 55.0, 22.86, 96.0, 80.0, 95.0, '入会初始数据'),
    ('2025001001', '2026-02-01', 69.0, 17.5, 55.5, 22.53, 97.0, 79.0, 94.5, '一个月后数据'),
    ('2025001002', '2026-01-01', 55.0, 25.0, 38.0, 20.20, 82.0, 65.0, 88.0, '入会初始数据'),
    ('2025001002', '2026-02-01', 54.0, 24.2, 38.5, 19.83, 82.5, 64.0, 87.5, '一个月后数据');

-- ========================================
-- 完成
-- ========================================
SELECT '新功能数据库表创建完成！' AS message;
