-- 创建通知表
CREATE TABLE IF NOT EXISTS notification (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '通知ID',
    notification_type VARCHAR(50) NOT NULL COMMENT '通知类型(info/warning/danger)',
    title VARCHAR(200) NOT NULL COMMENT '通知标题',
    message TEXT NOT NULL COMMENT '通知内容',
    member_account VARCHAR(50) NOT NULL COMMENT '会员账号',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    is_read BOOLEAN DEFAULT FALSE COMMENT '是否已读',
    FOREIGN KEY (member_account) REFERENCES member(member_account) ON DELETE CASCADE
) COMMENT='通知表';

-- 插入测试通知数据
INSERT INTO notification (notification_type, title, message, member_account, is_read) VALUES
('info', '欢迎加入搏击俱乐部', '您好！欢迎成为我们的会员，祝您训练愉快！', '2025009867', FALSE),
('warning', '会员卡即将到期', '您的会员卡将于30天后到期，请及时续费。', '2025009867', FALSE),
('info', '新课程上线通知', '我们推出了全新的瑜伽课程，欢迎报名参加！', '2025009867', TRUE);
