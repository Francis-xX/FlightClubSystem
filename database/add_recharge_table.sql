-- ========================================
-- 充值续费表 (Recharge)
-- ========================================
CREATE TABLE IF NOT EXISTS recharge (
    recharge_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '充值ID',
    member_account VARCHAR(50) NOT NULL COMMENT '会员账号',
    recharge_amount DECIMAL(10,2) NOT NULL COMMENT '充值金额',
    recharge_type VARCHAR(50) NOT NULL COMMENT '充值类型(月卡/季卡/年卡)',
    recharge_duration INT NOT NULL COMMENT '续费时长(天数)',
    recharge_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '充值时间',
    payment_method VARCHAR(50) COMMENT '支付方式(现金/支付宝/微信)',
    payment_status VARCHAR(20) DEFAULT '已到账' COMMENT '支付状态(待支付/已到账/已取消)',
    old_expire_date DATE COMMENT '原到期日期',
    new_expire_date DATE COMMENT '新到期日期',
    remark TEXT COMMENT '备注',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (member_account) REFERENCES member(member_account) ON DELETE CASCADE,
    INDEX idx_member_account (member_account),
    INDEX idx_recharge_date (recharge_date),
    INDEX idx_payment_status (payment_status)
) COMMENT='充值续费表';

-- 创建充值统计视图
CREATE OR REPLACE VIEW v_recharge_summary AS
SELECT 
    DATE(recharge_date) AS recharge_date,
    COUNT(*) AS total_count,
    SUM(recharge_amount) AS total_amount,
    SUM(CASE WHEN payment_status = '已到账' THEN 1 ELSE 0 END) AS success_count,
    SUM(CASE WHEN payment_status = '已到账' THEN recharge_amount ELSE 0 END) AS success_amount
FROM recharge
GROUP BY DATE(recharge_date)
ORDER BY recharge_date DESC;

-- 创建会员充值历史视图
CREATE OR REPLACE VIEW v_member_recharge_history AS
SELECT 
    r.recharge_id,
    r.member_account,
    m.member_name,
    m.member_phone,
    r.recharge_amount,
    r.recharge_type,
    r.recharge_duration,
    r.recharge_date,
    r.payment_method,
    r.payment_status,
    r.old_expire_date,
    r.new_expire_date
FROM recharge r
LEFT JOIN member m ON r.member_account = m.member_account
ORDER BY r.recharge_date DESC;
