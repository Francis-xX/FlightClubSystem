package com.frankxie;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class DatabaseStructureTest implements CommandLineRunner {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        try {
            // 测试数据库连接
            jdbcTemplate.execute("SELECT 1");
            System.out.println("数据库连接测试成功!");
            
            // 检查admin表结构
            System.out.println("\n===== 检查admin表结构 =====");
            List<Map<String, Object>> adminColumns = jdbcTemplate.queryForList(
                "SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, COLUMN_DEFAULT " +
                "FROM INFORMATION_SCHEMA.COLUMNS " +
                "WHERE TABLE_SCHEMA = 'gym_system' AND TABLE_NAME = 'admin' " +
                "ORDER BY ORDINAL_POSITION"
            );
            
            if (adminColumns.isEmpty()) {
                System.err.println("警告: admin表不存在或没有列!");
            } else {
                for (Map<String, Object> column : adminColumns) {
                    System.out.println(column.get("COLUMN_NAME") + " - " + 
                                      column.get("DATA_TYPE") + " - " + 
                                      "Nullable: " + column.get("IS_NULLABLE") + " - " + 
                                      "Default: " + column.get("COLUMN_DEFAULT"));
                }
            }
            
            // 检查member表结构
            System.out.println("\n===== 检查member表结构 =====");
            List<Map<String, Object>> memberColumns = jdbcTemplate.queryForList(
                "SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, COLUMN_DEFAULT " +
                "FROM INFORMATION_SCHEMA.COLUMNS " +
                "WHERE TABLE_SCHEMA = 'gym_system' AND TABLE_NAME = 'member' " +
                "ORDER BY ORDINAL_POSITION"
            );
            
            if (memberColumns.isEmpty()) {
                System.err.println("警告: member表不存在或没有列!");
            } else {
                for (Map<String, Object> column : memberColumns) {
                    System.out.println(column.get("COLUMN_NAME") + " - " + 
                                      column.get("DATA_TYPE") + " - " + 
                                      "Nullable: " + column.get("IS_NULLABLE") + " - " + 
                                      "Default: " + column.get("COLUMN_DEFAULT"));
                }
            }
            
            // 检查admin表中的数据
            System.out.println("\n===== 检查admin表数据 =====");
            List<Map<String, Object>> adminData = jdbcTemplate.queryForList("SELECT * FROM admin");
            System.out.println("admin表中有 " + adminData.size() + " 条记录");
            
            // 检查member表中的数据
            System.out.println("\n===== 检查member表数据 =====");
            List<Map<String, Object>> memberData = jdbcTemplate.queryForList("SELECT * FROM member");
            System.out.println("member表中有 " + memberData.size() + " 条记录");
            
        } catch (Exception e) {
            System.err.println("数据库测试失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
} 