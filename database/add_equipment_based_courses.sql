-- ========================================
-- 基于器材的教练和课程补充数据
-- 根据现有器材（有氧、力量、搏击）添加相应教练和课程
-- ========================================

USE gym_system;

-- ========================================
-- 1. 添加专业教练
-- ========================================

-- 有氧训练教练
INSERT INTO employee (employee_name, employee_gender, employee_age, employee_phone, staff, salary, entry_time, employee_message) VALUES
('有氧教练1', '女', 28, '13700137020', '有氧教练', 9500.00, '2023-03-01', '专业有氧训练教练，擅长跑步机、动感单车、椭圆机训练'),
('有氧教练2', '男', 32, '13700137021', '有氧教练', 10000.00, '2022-08-15', 'HIIT高强度间歇训练专家，划船机训练认证教练');

-- 力量训练教练
INSERT INTO employee (employee_name, employee_gender, employee_age, employee_phone, staff, salary, entry_time, employee_message) VALUES
('力量教练1', '男', 35, '13700137022', '力量教练', 12000.00, '2021-05-10', '专业力量举教练，擅长史密斯机、深蹲架、卧推架训练'),
('力量教练2', '女', 29, '13700137023', '力量教练', 11000.00, '2023-01-20', '女性力量训练专家，龙门架与自由重量训练认证');

-- 搏击专项教练（补充）
INSERT INTO employee (employee_name, employee_gender, employee_age, employee_phone, staff, salary, entry_time, employee_message) VALUES
('拳击教练3', '男', 31, '13700137024', '搏击教练', 13000.00, '2022-04-01', '前职业拳击手，擅长沙袋训练与速度球训练'),
('搏击体能教练', '男', 27, '13700137025', '搏击教练', 10500.00, '2023-06-15', '搏击专项体能训练，跳绳与核心力量训练专家');

-- ========================================
-- 2. 添加基于器材的课程
-- ========================================

-- 有氧器材课程
INSERT INTO class_table (class_name, class_teacher, class_time, class_capacity, class_enrolled, class_description, coach) VALUES
('跑步机燃脂训练', '有氧教练1', '周一 06:00-07:00', 15, 0, '利用跑步机进行科学燃脂训练，适合减脂人群', '有氧教练1'),
('动感单车极限挑战', '有氧教练1', '周三 18:30-19:30', 20, 0, '高强度动感单车训练，提升心肺功能与耐力', '有氧教练1'),
('椭圆机塑形课', '有氧教练2', '周五 07:00-08:00', 10, 0, '低冲击有氧训练，保护关节的同时塑造身材', '有氧教练2'),
('划船机全身训练', '有氧教练2', '周六 09:00-10:00', 8, 0, '全身协调训练，提升核心力量与心肺耐力', '有氧教练2');

-- 力量器材课程
INSERT INTO class_table (class_name, class_teacher, class_time, class_capacity, class_enrolled, class_description, coach) VALUES
('史密斯机增肌课', '力量教练1', '周二 19:00-20:00', 12, 0, '利用史密斯机进行安全高效的增肌训练', '力量教练1'),
('深蹲与硬拉专项', '力量教练1', '周四 19:30-20:30', 10, 0, '深蹲架与杠铃训练，打造强壮下肢', '力量教练1'),
('卧推进阶训练', '力量教练1', '周六 16:00-17:00', 12, 0, '卧推架专项训练，提升胸肌力量与维度', '力量教练1'),
('龙门架塑形课', '力量教练2', '周三 10:00-11:00', 15, 0, '利用龙门架进行多角度肌肉雕刻', '力量教练2'),
('女性力量启蒙', '力量教练2', '周五 19:00-20:00', 12, 0, '专为女性设计的力量训练入门课程', '力量教练2'),
('哑铃全身塑形', '力量教练2', '周日 15:00-16:00', 15, 0, '哑铃多功能训练，雕刻全身线条', '力量教练2'),
('壶铃功能性训练', '力量教练1', '周日 10:00-11:00', 12, 0, '壶铃摆动、深蹲等功能性力量训练', '力量教练1');

-- 搏击器材专项课程
INSERT INTO class_table (class_name, class_teacher, class_time, class_capacity, class_enrolled, class_description, coach) VALUES
('重型沙袋力量打击', '拳击教练3', '周一 20:00-21:00', 15, 0, '利用重型拳击沙袋进行力量与耐力训练', '拳击教练3'),
('速度球反应训练', '拳击教练3', '周三 17:00-18:00', 12, 0, '速度球训练提升手速、节奏感与反应能力', '拳击教练3'),
('擂台实战技巧', '拳击教练3', '周五 20:00-21:30', 10, 0, '在拳击擂台上进行实战对抗与技巧训练', '拳击教练3'),
('拳击跳绳训练营', '搏击体能教练', '周二 06:30-07:30', 20, 0, '专业拳击跳绳训练，提升协调性与心肺功能', '搏击体能教练'),
('搏击核心力量', '搏击体能教练', '周四 18:00-19:00', 15, 0, '针对搏击运动的核心力量与稳定性训练', '搏击体能教练'),
('拳击护具实战', '拳击教练3', '周六 18:00-19:30', 12, 0, '佩戴全套护具进行安全实战对抗训练', '拳击教练3');

-- ========================================
-- 3. 验证插入结果
-- ========================================

-- 查看新增教练
SELECT employee_account, employee_name, staff, salary, entry_time, employee_message
FROM employee
WHERE employee_account > (SELECT MAX(employee_account) FROM employee WHERE employee_account < 1000)
ORDER BY employee_account DESC
LIMIT 10;

-- 查看新增课程
SELECT class_id, class_name, class_teacher, class_time, class_capacity, class_description
FROM class_table
WHERE class_id > 19
ORDER BY class_id;

-- 按教练统计课程数量
SELECT class_teacher, COUNT(*) AS course_count
FROM class_table
GROUP BY class_teacher
ORDER BY course_count DESC;

-- ========================================
-- 完成
-- ========================================
SELECT '已添加6位专业教练和17门基于器材的课程' AS message;
SELECT CONCAT('教练总数: ', COUNT(*), '人') AS total_coaches FROM employee;
SELECT CONCAT('课程总数: ', COUNT(*), '门') AS total_courses FROM class_table;
