-- ========================================
-- 搏击俱乐部管理系统数据库
-- Boxing Club Management System Database
-- Database Name: gym_system
-- ========================================

DROP DATABASE IF EXISTS gym_system;
CREATE DATABASE gym_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gym_system;

-- ========================================
-- 1. 管理员表 (Admin)
-- ========================================
CREATE TABLE admin (
    admin_account VARCHAR(50) PRIMARY KEY COMMENT '管理员账号',
    admin_password VARCHAR(100) NOT NULL COMMENT '密码',
    admin_name VARCHAR(50) COMMENT '姓名',
    admin_gender VARCHAR(10) COMMENT '性别',
    admin_age INT COMMENT '年龄',
    admin_phone VARCHAR(20) COMMENT '电话',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='管理员表';

-- ========================================
-- 2. 管理员用户表 (AdminUser) - 用于系统管理
-- ========================================
CREATE TABLE admin_user (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    name VARCHAR(50) COMMENT '姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '电话',
    avatar_path VARCHAR(255) COMMENT '头像路径',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='管理员用户表';

-- ========================================
-- 3. 会员表 (Member)
-- ========================================
CREATE TABLE member (
    member_account VARCHAR(50) PRIMARY KEY COMMENT '会员账号',
    member_password VARCHAR(100) NOT NULL COMMENT '密码',
    member_name VARCHAR(50) NOT NULL COMMENT '姓名',
    member_gender VARCHAR(10) COMMENT '性别',
    member_age INT COMMENT '年龄',
    member_height DECIMAL(5,2) COMMENT '身高(cm)',
    member_weight DECIMAL(5,2) COMMENT '体重(kg)',
    member_phone VARCHAR(20) COMMENT '电话',
    email VARCHAR(100) COMMENT '邮箱',
    card_class VARCHAR(50) COMMENT '会员卡类型',
    card_begin_date DATE COMMENT '办卡日期',
    card_expire_date DATE COMMENT '到期日期',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='会员表';

-- ========================================
-- 4. 员工表 (Employee)
-- ========================================
CREATE TABLE employee (
    employee_account INT PRIMARY KEY AUTO_INCREMENT COMMENT '员工账号',
    employee_password VARCHAR(100) DEFAULT '123456' COMMENT '密码',
    employee_name VARCHAR(50) NOT NULL COMMENT '姓名',
    employee_gender VARCHAR(10) COMMENT '性别',
    employee_age INT COMMENT '年龄',
    employee_phone VARCHAR(20) COMMENT '电话',
    staff VARCHAR(50) COMMENT '职位',
    salary DECIMAL(10,2) COMMENT '薪资',
    entry_time DATE COMMENT '入职时间',
    employee_message TEXT COMMENT '备注',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='员工表';

-- ========================================
-- 5. 课程表 (ClassTable)
-- ========================================
CREATE TABLE class_table (
    class_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '课程ID',
    class_name VARCHAR(100) NOT NULL COMMENT '课程名称',
    class_teacher VARCHAR(50) COMMENT '教练',
    class_begin VARCHAR(50) COMMENT '开始时间（废弃字段，保留兼容）',
    class_time VARCHAR(100) COMMENT '上课时间',
    class_capacity INT DEFAULT 20 COMMENT '课程容量',
    class_enrolled INT DEFAULT 0 COMMENT '已报名人数',
    class_description TEXT COMMENT '课程描述',
    coach VARCHAR(50) COMMENT '教练（兼容字段）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='课程表';

-- ========================================
-- 6. 课程订单表 (ClassOrder)
-- ========================================
CREATE TABLE class_order (
    order_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    member_account VARCHAR(50) NOT NULL COMMENT '会员账号',
    class_id INT NOT NULL COMMENT '课程ID',
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
    FOREIGN KEY (member_account) REFERENCES member(member_account) ON DELETE CASCADE,
    FOREIGN KEY (class_id) REFERENCES class_table(class_id) ON DELETE CASCADE
) COMMENT='课程订单表';

-- ========================================
-- 7. 器材表 (Equipment)
-- ========================================
CREATE TABLE equipment (
    equipment_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '器材ID',
    equipment_name VARCHAR(100) NOT NULL COMMENT '器材名称',
    equipment_type VARCHAR(50) COMMENT '器材类型',
    equipment_quantity INT DEFAULT 1 COMMENT '数量',
    equipment_location VARCHAR(100) COMMENT '位置',
    equipment_status VARCHAR(20) DEFAULT '正常' COMMENT '状态',
    equipment_purchase_date DATE COMMENT '购买日期',
    equipment_notes TEXT COMMENT '备注',
    equipment_message TEXT COMMENT '备注（兼容字段）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT='器材表';

-- ========================================
-- 8. 通知表 (Notification)
-- ========================================
CREATE TABLE notification (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '通知ID',
    notification_type VARCHAR(50) NOT NULL COMMENT '通知类型(info/warning/danger)',
    title VARCHAR(200) NOT NULL COMMENT '通知标题',
    message TEXT NOT NULL COMMENT '通知内容',
    member_account VARCHAR(50) NOT NULL COMMENT '会员账号',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    is_read BOOLEAN DEFAULT FALSE COMMENT '是否已读',
    FOREIGN KEY (member_account) REFERENCES member(member_account) ON DELETE CASCADE
) COMMENT='通知表';

-- ========================================
-- 初始化数据
-- ========================================

-- 插入管理员数据
INSERT INTO admin (admin_account, admin_password, admin_name, admin_gender, admin_age, admin_phone) VALUES
('1001', '123456', '管理员', '男', 35, '13800138000');

-- 插入管理员用户数据
INSERT INTO admin_user (username, password, name, email, phone) VALUES
('admin', '123456', '系统管理员', 'admin@gym.com', '13800138000');

-- 插入会员数据
INSERT INTO member (member_account, member_password, member_name, member_gender, member_age, member_height, member_weight, member_phone, email, card_class, card_begin_date, card_expire_date) VALUES
('2025009867', '123456', 'Cat', '男', 18, 180.00, 68.00, '16652326936', 'cat@example.com', '月卡', '2025-11-21', '2026-11-21'),
('2025001001', '123456', '张三', '男', 25, 175.00, 70.00, '13900139001', 'zhangsan@example.com', '年卡', '2025-01-01', '2026-01-01'),
('2025001002', '123456', '李四', '女', 28, 165.00, 55.00, '13900139002', 'lisi@example.com', '季卡', '2025-09-01', '2025-12-01'),
('2025001003', '123456', '王五', '男', 30, 178.00, 75.00, '13900139003', 'wangwu@example.com', '月卡', '2025-11-15', '2025-12-15'),
('2025001004', '123456', '赵六', '女', 22, 160.00, 50.00, '13900139004', 'zhaoliu@example.com', '年卡', '2025-06-01', '2026-06-01');

-- 插入员工数据
INSERT INTO employee (employee_name, employee_gender, employee_age, employee_phone, staff, salary, entry_time, employee_message) VALUES
('教练1', '女', 26, '13700137001', '健身教练', 8000.00, '2024-01-15', '专业瑜伽教练'),
('教练2', '男', 30, '13700137002', '健身教练', 9000.00, '2023-06-01', '力量训练专家'),
('保洁1', '女', 48, '13700137003', '保洁员', 4000.00, '2024-03-01', '负责一楼清洁'),
('保洁2', '女', 48, '13700137004', '保洁员', 4000.00, '2024-03-01', '负责二楼清洁'),
('教练3', '男', 30, '13700137005', '健身教练', 8500.00, '2024-02-01', '动感单车教练'),
('教练4', '男', 24, '13700137006', '健身教练', 7500.00, '2024-08-01', '新人教练'),
('帅丰', '男', 21, '13700137007', '前台', 5000.00, '2024-05-01', '前台接待'),
('张三', '男', 22, '13700137008', '销售', 6000.00, '2024-04-01', '会员销售');

-- 插入课程数据
INSERT INTO class_table (class_name, class_teacher, class_time, class_capacity, class_enrolled, class_description, coach) VALUES
('减肥操', '教练1', '88分钟', 30, 15, '高强度有氧运动，帮助快速燃烧脂肪', '教练1'),
('增肌', '教练2', '60分钟', 20, 12, '力量训练课程，增强肌肉力量', '教练2'),
('瑜伽', '教练1', '90分钟', 25, 18, '舒缓身心，提高柔韧性', '教练1'),
('减脂', '教练3', '90分钟', 30, 20, '综合有氧训练，科学减脂', '教练3'),
('运动康复', '教练2', '45分钟', 15, 8, '运动损伤康复训练', '教练2'),
('综合格斗', '教练4', '60分钟', 20, 10, '格斗技巧训练', '教练4'),
('塑形', '教练1', '60分钟', 25, 15, '塑造完美身材', '教练1'),
('普拉提', '教练1', '60分钟', 20, 12, '核心力量训练', '教练1'),
('爵士舞', '教练3', '90分钟', 30, 22, '时尚爵士舞蹈', '教练3'),
('杠铃操', '教练2', '100分钟', 25, 18, '杠铃力量训练', '教练2'),
('动感单车', '教练3', '45分钟', 35, 28, '高强度单车训练', '教练3'),
('健美操', '教练1', '60分钟', 30, 20, '健美塑形操', '教练1');

-- 插入器材数据
INSERT INTO equipment (equipment_name, equipment_type, equipment_quantity, equipment_location, equipment_status, equipment_purchase_date, equipment_notes) VALUES
('跑步机', '有氧器材', 15, '一楼有氧区', '正常', '2024-01-15', '品牌：Life Fitness'),
('动感单车', '有氧器材', 20, '一楼单车房', '正常', '2024-01-15', '品牌：Schwinn'),
('椭圆机', '有氧器材', 10, '一楼有氧区', '正常', '2024-02-01', ''),
('划船机', '有氧器材', 5, '一楼有氧区', '维修中', '2024-02-01', '需要保养'),
('史密斯机', '力量器材', 3, '二楼力量区', '正常', '2024-01-20', ''),
('哑铃架', '力量器材', 2, '二楼力量区', '正常', '2024-01-20', '含1-50kg哑铃'),
('杠铃', '自由重量', 10, '二楼自由重量区', '正常', '2024-01-20', '奥林匹克标准杠铃'),
('卧推架', '力量器材', 4, '二楼力量区', '正常', '2024-01-25', ''),
('深蹲架', '力量器材', 3, '二楼力量区', '正常', '2024-01-25', ''),
('龙门架', '力量器材', 2, '二楼力量区', '正常', '2024-02-01', '多功能训练器'),
('瑜伽垫', '其他', 50, '三楼瑜伽房', '正常', '2024-01-10', ''),
('壶铃', '自由重量', 30, '二楼自由重量区', '正常', '2024-01-20', '8-32kg各种规格');

-- ========================================
-- 创建索引以提高查询性能
-- ========================================
CREATE INDEX idx_member_expire ON member(card_expire_date);
CREATE INDEX idx_member_phone ON member(member_phone);
CREATE INDEX idx_class_order_member ON class_order(member_account);
CREATE INDEX idx_class_order_class ON class_order(class_id);
CREATE INDEX idx_equipment_status ON equipment(equipment_status);
CREATE INDEX idx_equipment_type ON equipment(equipment_type);
CREATE INDEX idx_employee_staff ON employee(staff);

-- ========================================
-- 创建视图
-- ========================================

-- 即将到期会员视图（7天内）
CREATE VIEW v_expiring_members_7days AS
SELECT 
    m.*,
    DATEDIFF(m.card_expire_date, CURDATE()) AS days_remaining
FROM member m
WHERE m.card_expire_date >= CURDATE()
  AND DATEDIFF(m.card_expire_date, CURDATE()) <= 7
ORDER BY days_remaining ASC;

-- 即将到期会员视图（30天内）
CREATE VIEW v_expiring_members_30days AS
SELECT 
    m.*,
    DATEDIFF(m.card_expire_date, CURDATE()) AS days_remaining
FROM member m
WHERE m.card_expire_date >= CURDATE()
  AND DATEDIFF(m.card_expire_date, CURDATE()) <= 30
ORDER BY days_remaining ASC;

-- 课程报名统计视图
CREATE VIEW v_class_enrollment AS
SELECT 
    ct.class_id,
    ct.class_name,
    ct.class_teacher,
    ct.class_time,
    ct.class_capacity,
    ct.class_enrolled,
    (ct.class_capacity - ct.class_enrolled) AS available_slots,
    CASE 
        WHEN ct.class_enrolled >= ct.class_capacity THEN '已满'
        ELSE '可报名'
    END AS status
FROM class_table ct;

-- 器材统计视图
CREATE VIEW v_equipment_summary AS
SELECT 
    equipment_type,
    COUNT(*) AS total_items,
    SUM(equipment_quantity) AS total_quantity,
    SUM(CASE WHEN equipment_status = '正常' THEN equipment_quantity ELSE 0 END) AS normal_quantity,
    SUM(CASE WHEN equipment_status = '维修中' THEN equipment_quantity ELSE 0 END) AS maintenance_quantity,
    SUM(CASE WHEN equipment_status = '报废' THEN equipment_quantity ELSE 0 END) AS scrapped_quantity
FROM equipment
GROUP BY equipment_type;

-- 员工统计视图
CREATE VIEW v_employee_summary AS
SELECT 
    staff AS position,
    COUNT(*) AS employee_count,
    AVG(salary) AS avg_salary,
    MIN(salary) AS min_salary,
    MAX(salary) AS max_salary
FROM employee
GROUP BY staff;

-- ========================================
-- 完成
-- ========================================
SELECT 'Database gym_system created successfully!' AS message;
SELECT '所有表、索引和视图已创建完成' AS status;
