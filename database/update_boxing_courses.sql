    class_name = '拳击基础训练',
    class_teacher = '拳击教练1',
    class_time = '周一 19:00-20:30',
    class_capacity = 30,
    class_description = '入门拳击技巧，拳套使用、基本步伐与防守',
    coach = '拳击教练1'
WHERE class_id = 1;

UPDATE class_table SET 
    class_name = '泰拳技巧',
    class_teacher = '踢拳教练',
    class_time = '周二 19:00-20:00',
    class_capacity = 20,
    class_description = '泰拳基础技术，膝击、肘击与踢腿训练',
    coach = '踢拳教练'
WHERE class_id = 2;

UPDATE class_table SET 
    class_name = '拳击进阶',
    class_teacher = '拳击教练1',
    class_time = '周三 19:00-20:30',
    class_capacity = 25,
    class_description = '提升拳速、组合拳与实战对抗技巧',
    coach = '拳击教练1'
WHERE class_id = 3;

UPDATE class_table SET 
    class_name = '综合格斗（MMA）',
    class_teacher = '踢拳教练',
    class_time = '周四 20:00-21:30',
    class_capacity = 30,
    class_description = '融合拳击、踢拳、柔术等多种格斗技术',
    coach = '踢拳教练'
WHERE class_id = 4;

UPDATE class_table SET 
    class_name = '拳击体能训练',
    class_teacher = '拳击教练2',
    class_time = '周五 18:00-18:45',
    class_capacity = 15,
    class_description = '专注体能、耐力与爆发力的专项训练',
    coach = '拳击教练2'
WHERE class_id = 5;

UPDATE class_table SET 
    class_name = '女子防身术',
    class_teacher = '拳击教练2',
    class_time = '周六 14:00-15:00',
    class_capacity = 20,
    class_description = '专为女性设计的防身技巧与实战应用',
    coach = '拳击教练2'
WHERE class_id = 6;

UPDATE class_table SET 
    class_name = '拳击速度训练',
    class_teacher = '拳击教练1',
    class_time = '周日 10:00-11:00',
    class_capacity = 25,
    class_description = '提升出拳速度、反应能力与步伐灵活性',
    coach = '拳击教练1'
WHERE class_id = 7;

UPDATE class_table SET 
    class_name = '散打基础',
    class_teacher = '拳击教练1',
    class_time = '周一 20:30-21:30',
    class_capacity = 20,
    class_description = '中国传统散打技术，拳腿摔结合',
    coach = '拳击教练1'
WHERE class_id = 8;

UPDATE class_table SET 
    class_name = '拳击实战对抗',
    class_teacher = '踢拳教练',
    class_time = '周二 20:00-21:30',
    class_capacity = 30,
    class_description = '实战对抗演练，提升实战应对能力',
    coach = '踢拳教练'
WHERE class_id = 9;

UPDATE class_table SET 
    class_name = '自由搏击',
    class_teacher = '拳击教练2',
    class_time = '周三 20:30-22:10',
    class_capacity = 25,
    class_description = '自由搏击技术训练，拳腿组合与战术',
    coach = '拳击教练2'
WHERE class_id = 10;

UPDATE class_table SET 
    class_name = '拳击沙袋训练',
    class_teacher = '踢拳教练',
    class_time = '周四 18:00-18:45',
    class_capacity = 35,
    class_description = '沙袋打击训练，提升力量与耐力',
    coach = '踢拳教练'
WHERE class_id = 11;

UPDATE class_table SET 
    class_name = '青少年拳击',
    class_teacher = '拳击教练1',
    class_time = '周六 15:00-16:00',
    class_capacity = 30,
    class_description = '适合青少年的拳击启蒙课程',
    coach = '拳击教练1'
WHERE class_id = 12;

-- 注意：课程ID 13-19 是新增的搏击课程，已经存在，无需修改
-- 13: 拳击基础班 - 拳击教练1 - 周一 19:00-20:30
-- 14: 拳击进阶班 - 拳击教练1 - 周三 19:00-20:30
-- 15: 女子拳击班 - 拳击教练2 - 周二 18:00-19:30
-- 16: 踢拳基础班 - 踢拳教练 - 周四 20:00-21:30
-- 17: 综合格斗（MMA） - 踢拳教练 - 周五 19:00-21:00
-- 18: 拳击体能训练 - 拳击教练1 - 周六 10:00-11:30
-- 19: 拳击实战对抗 - 拳击教练1 - 周日 16:00-18:00

-- 验证更新结果
SELECT class_id, class_name, class_teacher, class_time, class_capacity, class_enrolled
FROM class_table
ORDER BY class_id;

-- ========================================
-- 完成
-- ========================================
SELECT '课程数据已更新为搏击俱乐部主题' AS message;
