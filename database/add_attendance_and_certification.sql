-- ========================================
-- 添加考勤管理和教练资质审核功能
-- ========================================

USE gym_system;

-- ========================================
-- 1. 考勤记录表 (Attendance)
-- ========================================
CREATE TABLE IF NOT EXISTS attendance (
    attendance_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '考勤ID',
    employee_account INT NOT NULL COMMENT '员工账号',
    check_in_time DATETIME COMMENT '打卡时间',
    check_out_time DATETIME COMMENT '下班时间',
    attendance_date DATE NOT NULL COMMENT '考勤日期',
    status VARCHAR(20) DEFAULT '正常' COMMENT '考勤状态(正常/迟到/早退/缺勤)',
    duration INT COMMENT '工作时长(分钟)',
    remarks TEXT COMMENT '备注',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (employee_account) REFERENCES employee(employee_account) ON DELETE CASCADE,
    UNIQUE KEY unique_employee_date (employee_account, attendance_date)
) COMMENT='考勤记录表';

-- ========================================
-- 2. 教练资质表 (CoachCertification)
-- ========================================
CREATE TABLE IF NOT EXISTS coach_certification (
    certification_id INT PRIMARY KEY AUTO_INCREMENT COMMENT '资质ID',
    employee_account INT NOT NULL COMMENT '员工账号',
    certification_name VARCHAR(100) NOT NULL COMMENT '资质名称',
    certification_type VARCHAR(50) COMMENT '资质类型(健身教练证/瑜伽证/普拉提证等)',
    certification_number VARCHAR(100) UNIQUE COMMENT '证书编号',
    issue_date DATE COMMENT '颁发日期',
    expiry_date DATE COMMENT '过期日期',
    issuing_organization VARCHAR(100) COMMENT '颁发机构',
    certificate_url VARCHAR(255) COMMENT '证书文件路径',
    coach_level VARCHAR(20) DEFAULT '初级' COMMENT '教练等级(初级/中级/高级)',
    review_status VARCHAR(20) DEFAULT '待审核' COMMENT '审核状态(待审核/已通过/已拒绝)',
    reviewer_account VARCHAR(50) COMMENT '审核人账号',
    review_time DATETIME COMMENT '审核时间',
    review_remarks TEXT COMMENT '审核备注',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (employee_account) REFERENCES employee(employee_account) ON DELETE CASCADE
) COMMENT='教练资质表';

-- ========================================
-- 3. 创建索引（避免删除外键依赖索引）
-- ========================================
SET @idx_count = (
    SELECT COUNT(1)
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = 'attendance'
      AND index_name = 'idx_attendance_date'
);
SET @sql = IF(@idx_count = 0, 'CREATE INDEX idx_attendance_date ON attendance(attendance_date)', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @idx_count = (
    SELECT COUNT(1)
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = 'attendance'
      AND index_name = 'idx_attendance_status'
);
SET @sql = IF(@idx_count = 0, 'CREATE INDEX idx_attendance_status ON attendance(status)', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @idx_count = (
    SELECT COUNT(1)
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = 'coach_certification'
      AND index_name = 'idx_certification_status'
);
SET @sql = IF(@idx_count = 0, 'CREATE INDEX idx_certification_status ON coach_certification(review_status)', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @idx_count = (
    SELECT COUNT(1)
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = 'coach_certification'
      AND index_name = 'idx_certification_expiry'
);
SET @sql = IF(@idx_count = 0, 'CREATE INDEX idx_certification_expiry ON coach_certification(expiry_date)', 'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 说明：employee_account 上的索引通常会被外键自动创建或复用，不能直接删除后重建

-- ========================================
-- 4. 创建视图
-- ========================================

-- 月度考勤统计视图
CREATE OR REPLACE VIEW v_attendance_monthly AS
SELECT 
    e.employee_account,
    e.employee_name,
    e.staff,
    YEAR(a.attendance_date) AS year,
    MONTH(a.attendance_date) AS month,
    COUNT(*) AS total_days,
    SUM(CASE WHEN a.status = '正常' THEN 1 ELSE 0 END) AS normal_days,
    SUM(CASE WHEN a.status = '迟到' THEN 1 ELSE 0 END) AS late_days,
    SUM(CASE WHEN a.status = '早退' THEN 1 ELSE 0 END) AS early_leave_days,
    SUM(CASE WHEN a.status = '缺勤' THEN 1 ELSE 0 END) AS absent_days,
    ROUND(SUM(CASE WHEN a.status = '正常' THEN 1 ELSE 0 END) / COUNT(*) * 100, 2) AS attendance_rate
FROM employee e
LEFT JOIN attendance a ON e.employee_account = a.employee_account
GROUP BY e.employee_account, e.employee_name, e.staff, YEAR(a.attendance_date), MONTH(a.attendance_date);

-- 教练资质过期提醒视图
CREATE OR REPLACE VIEW v_certification_expiring AS
SELECT 
    cc.certification_id,
    e.employee_account,
    e.employee_name,
    cc.certification_name,
    cc.expiry_date,
    DATEDIFF(cc.expiry_date, CURDATE()) AS days_remaining,
    CASE 
        WHEN DATEDIFF(cc.expiry_date, CURDATE()) < 0 THEN '已过期'
        WHEN DATEDIFF(cc.expiry_date, CURDATE()) <= 30 THEN '即将过期'
        ELSE '有效'
    END AS expiry_status
FROM coach_certification cc
JOIN employee e ON cc.employee_account = e.employee_account
WHERE cc.review_status = '已通过'
ORDER BY cc.expiry_date ASC;

-- 教练资质统计视图
CREATE OR REPLACE VIEW v_certification_summary AS
SELECT 
    e.employee_account,
    e.employee_name,
    COUNT(*) AS total_certifications,
    SUM(CASE WHEN cc.review_status = '已通过' THEN 1 ELSE 0 END) AS approved_count,
    SUM(CASE WHEN cc.review_status = '待审核' THEN 1 ELSE 0 END) AS pending_count,
    SUM(CASE WHEN cc.review_status = '已拒绝' THEN 1 ELSE 0 END) AS rejected_count,
    MAX(cc.coach_level) AS highest_level
FROM employee e
LEFT JOIN coach_certification cc ON e.employee_account = cc.employee_account
WHERE e.staff = '健身教练'
GROUP BY e.employee_account, e.employee_name;

SELECT 'Attendance and Certification tables created successfully!' AS message;
