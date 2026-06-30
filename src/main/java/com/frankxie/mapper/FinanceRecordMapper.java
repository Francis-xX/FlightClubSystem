package com.frankxie.mapper;

import com.frankxie.pojo.FinanceRecord;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface FinanceRecordMapper {

    /** 插入财务记录 */
    @Insert("INSERT INTO finance_record (record_date, record_type, category, amount, description, related_account, operator) " +
            "VALUES (#{recordDate}, #{recordType}, #{category}, #{amount}, #{description}, #{relatedAccount}, #{operator})")
    @Options(useGeneratedKeys = true, keyProperty = "recordId")
    int insert(FinanceRecord record);

    /** 删除记录 */
    @Delete("DELETE FROM finance_record WHERE record_id=#{recordId}")
    int deleteById(Integer recordId);

    /** 查询所有记录（降序） */
    @Select("SELECT record_id, record_date, record_type, category, amount, description, related_account, operator, created_at " +
            "FROM finance_record ORDER BY record_date DESC, created_at DESC")
    @Results(id = "financeResultMap", value = {
            @Result(property = "recordId",      column = "record_id"),
            @Result(property = "recordDate",    column = "record_date"),
            @Result(property = "recordType",    column = "record_type"),
            @Result(property = "category",      column = "category"),
            @Result(property = "amount",        column = "amount"),
            @Result(property = "description",   column = "description"),
            @Result(property = "relatedAccount",column = "related_account"),
            @Result(property = "operator",      column = "operator"),
            @Result(property = "createdAt",     column = "created_at")
    })
    List<FinanceRecord> findAll();

    /** 按日期范围查询 */
    @Select("SELECT record_id, record_date, record_type, category, amount, description, related_account, operator, created_at " +
            "FROM finance_record " +
            "WHERE record_date BETWEEN #{startDate} AND #{endDate} " +
            "ORDER BY record_date DESC")
    @ResultMap("financeResultMap")
    List<FinanceRecord> findByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);

    /** 按月份统计收入和支出 */
    @Select("SELECT DATE_FORMAT(record_date, '%Y-%m') AS month, " +
            "SUM(CASE WHEN record_type='收入' THEN amount ELSE 0 END) AS totalIncome, " +
            "SUM(CASE WHEN record_type='支出' THEN amount ELSE 0 END) AS totalExpense, " +
            "SUM(CASE WHEN record_type='收入' THEN amount ELSE -amount END) AS netProfit " +
            "FROM finance_record " +
            "WHERE record_date >= DATE_SUB(CURDATE(), INTERVAL 12 MONTH) " +
            "GROUP BY DATE_FORMAT(record_date, '%Y-%m') " +
            "ORDER BY month ASC")
    List<Map<String, Object>> getMonthlyStatistics();

    /** 按分类统计（指定日期范围），使用驼峰别名保证前端字段一致 */
    @Select("SELECT category, record_type AS recordType, " +
            "SUM(amount) AS totalAmount, COUNT(*) AS recordCount " +
            "FROM finance_record " +
            "WHERE record_date BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY category, record_type " +
            "ORDER BY totalAmount DESC")
    List<Map<String, Object>> getCategoryStatistics(@Param("startDate") String startDate, @Param("endDate") String endDate);

    /** 汇总统计（指定日期范围） */
    @Select("SELECT " +
            "SUM(CASE WHEN record_type='收入' THEN amount ELSE 0 END) AS totalIncome, " +
            "SUM(CASE WHEN record_type='支出' THEN amount ELSE 0 END) AS totalExpense, " +
            "SUM(CASE WHEN record_type='收入' THEN amount ELSE -amount END) AS netProfit, " +
            "COUNT(*) AS totalRecords " +
            "FROM finance_record " +
            "WHERE record_date BETWEEN #{startDate} AND #{endDate}")
    Map<String, Object> getSummary(@Param("startDate") String startDate, @Param("endDate") String endDate);

    /** 同步充值记录到财务表（避免重复插入，按 recharge_id 去重） */
    @Insert("INSERT INTO finance_record (record_date, record_type, category, amount, description, related_account, operator) " +
            "SELECT DATE(r.recharge_date), '收入', '会员充值', r.recharge_amount, " +
            "CONCAT(r.recharge_type, ' 续费', r.recharge_duration, '天 #', r.recharge_id), r.member_account, 'system' " +
            "FROM recharge r WHERE r.payment_status='已到账' " +
            "AND NOT EXISTS (" +
            "  SELECT 1 FROM finance_record f " +
            "  WHERE f.category='会员充值' " +
            "  AND f.description LIKE CONCAT('%#', r.recharge_id)" +
            ")")
    int syncFromRecharge();
}
