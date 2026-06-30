package com.frankxie;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseUpdater implements CommandLineRunner {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        try {
            System.out.println("开始更新数据库表结构...");

            // 检查admin表是否存在login_fails字段
            boolean adminNeedsUpdate = !columnExists("admin", "login_fails");
            if (adminNeedsUpdate) {
                System.out.println("正在更新admin表...");
                jdbcTemplate.execute(
                        "ALTER TABLE `admin` " +
                                "ADD COLUMN `login_fails` int(11) NOT NULL DEFAULT 0 COMMENT '登录失败次数' AFTER `admin_phone`, " +
                                "ADD COLUMN `is_locked` tinyint(1) NOT NULL DEFAULT 0 COMMENT '账号是否锁定' AFTER `login_fails`, " +
                                "ADD COLUMN `lock_time` datetime NULL DEFAULT NULL COMMENT '账号锁定时间' AFTER `is_locked`");
                jdbcTemplate.execute("UPDATE `admin` SET `login_fails` = 0, `is_locked` = 0, `lock_time` = NULL");
                System.out.println("admin表更新完成!");
            } else {
                System.out.println("admin表已经包含所需字段，无需更新");
            }

            // 检查member表是否存在login_fails字段
            boolean memberNeedsUpdate = !columnExists("member", "login_fails");
            if (memberNeedsUpdate) {
                System.out.println("正在更新member表...");
                jdbcTemplate.execute(
                        "ALTER TABLE `member` " +
                                "ADD COLUMN `login_fails` int(11) NOT NULL DEFAULT 0 COMMENT '登录失败次数' AFTER `card_expire_date`, " +
                                "ADD COLUMN `is_locked` tinyint(1) NOT NULL DEFAULT 0 COMMENT '账号是否锁定' AFTER `login_fails`, " +
                                "ADD COLUMN `lock_time` datetime NULL DEFAULT NULL COMMENT '账号锁定时间' AFTER `is_locked`");
                jdbcTemplate.execute("UPDATE `member` SET `login_fails` = 0, `is_locked` = 0, `lock_time` = NULL");
                System.out.println("member表更新完成!");
            } else {
                System.out.println("member表已经包含所需字段，无需更新");
            }

            System.out.println("数据库表结构更新完成!");

            // 创建新功能表
            createNewFeatureTables();

        } catch (Exception e) {
            System.err.println("更新数据库表结构失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 创建新功能所需的数据库表（启动时自动建表）
     */
    private void createNewFeatureTables() {
        try {
            // 1. 创建会员健身数据记录表
            if (!tableExists("member_fitness_record")) {
                System.out.println("正在创建 member_fitness_record 表...");
                jdbcTemplate.execute(
                    "CREATE TABLE member_fitness_record (" +
                    "  record_id INT PRIMARY KEY AUTO_INCREMENT," +
                    "  member_account VARCHAR(50) NOT NULL," +
                    "  record_date DATE NOT NULL," +
                    "  weight DECIMAL(5,2)," +
                    "  body_fat_rate DECIMAL(5,2)," +
                    "  muscle_mass DECIMAL(5,2)," +
                    "  bmi DECIMAL(5,2)," +
                    "  chest_circumference DECIMAL(5,2)," +
                    "  waist_circumference DECIMAL(5,2)," +
                    "  hip_circumference DECIMAL(5,2)," +
                    "  notes TEXT," +
                    "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP," +
                    "  FOREIGN KEY (member_account) REFERENCES member(member_account) ON DELETE CASCADE" +
                    ")");
                System.out.println("member_fitness_record 表创建完成!");
            } else {
                System.out.println("member_fitness_record 表已存在，跳过");
            }

            // 2. 创建财务记录表
            if (!tableExists("finance_record")) {
                System.out.println("正在创建 finance_record 表...");
                jdbcTemplate.execute(
                    "CREATE TABLE finance_record (" +
                    "  record_id INT PRIMARY KEY AUTO_INCREMENT," +
                    "  record_date DATE NOT NULL," +
                    "  record_type VARCHAR(50) NOT NULL," +
                    "  category VARCHAR(50) NOT NULL," +
                    "  amount DECIMAL(15,2) NOT NULL," +
                    "  description VARCHAR(255)," +
                    "  related_account VARCHAR(50)," +
                    "  operator VARCHAR(50)," +
                    "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")");
                System.out.println("finance_record 表创建完成!");
            } else {
                System.out.println("finance_record 表已存在，跳过");
            }

            // 3. 创建续费提醒配置表
            if (!tableExists("renewal_reminder_config")) {
                System.out.println("正在创建 renewal_reminder_config 表...");
                jdbcTemplate.execute(
                    "CREATE TABLE renewal_reminder_config (" +
                    "  config_id INT PRIMARY KEY AUTO_INCREMENT," +
                    "  days_before INT NOT NULL," +
                    "  reminder_level VARCHAR(20) NOT NULL," +
                    "  message_template TEXT NOT NULL," +
                    "  is_enabled TINYINT(1) DEFAULT 1," +
                    "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
                    ")");
                jdbcTemplate.update(
                    "INSERT INTO renewal_reminder_config (days_before, reminder_level, message_template, is_enabled) VALUES" +
                    " (30, 'info',    '尊敬的{name}会员，您的会员卡将于{days}天后（{expireDate}）到期，请注意安排续费时间。', 1)," +
                    " (14, 'warning', '尊敬的{name}会员，您的会员卡将于{days}天后（{expireDate}）到期，请尽快办理续费手续。', 1)," +
                    " (7,  'warning', '尊敬的{name}会员，您的会员卡即将在{days}天后（{expireDate}）到期！请及时续费，避免影响正常使用。', 1)," +
                    " (3,  'danger',  '亲爱的{name}会员，您的会员卡还有{days}天（{expireDate}）到期！请立即续费，以免中断服务。', 1)," +
                    " (1,  'danger',  '紧急提醒！{name}会员，您的会员卡明天（{expireDate}）即将到期！请今天务必办理续费，谢谢！', 1)");
                System.out.println("renewal_reminder_config 表创建完成!");
            } else {
                System.out.println("renewal_reminder_config 表已存在，跳过");
            }

            System.out.println("新功能数据库表初始化完成!");
        } catch (Exception e) {
            System.err.println("创建新功能表时出错: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 检查表是否存在
     */
    private boolean tableExists(String tableName) {
        try {
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES " +
                "WHERE TABLE_SCHEMA = 'gym_system' AND TABLE_NAME = ?",
                Integer.class, tableName);
            return count != null && count > 0;
        } catch (Exception e) {
            System.err.println("检查表是否存在时出错: " + e.getMessage());
            return false;
        }
    }

    /**
     * 检查表中是否存在指定列
     */
    private boolean columnExists(String tableName, String columnName) {
        try {
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS " +
                            "WHERE TABLE_SCHEMA = 'gym_system' AND TABLE_NAME = ? AND COLUMN_NAME = ?",
                    Integer.class, tableName, columnName);
            return count != null && count > 0;
        } catch (Exception e) {
            System.err.println("检查列是否存在时出错: " + e.getMessage());
            return false;
        }
    }
}
