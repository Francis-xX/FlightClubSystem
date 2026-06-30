package com.frankxie.service;

import com.frankxie.pojo.FinanceRecord;
import java.util.List;
import java.util.Map;

/**
 * 财务记录服务接口
 * 提供财务数据的增删查、统计分析、以及与充值表的数据同步功能
 */
public interface FinanceRecordService {
    /** 新增财务记录 */
    boolean addRecord(FinanceRecord record);

    /** 删除财务记录 */
    boolean deleteRecord(Integer recordId);

    /** 查询所有财务记录 */
    List<FinanceRecord> findAll();

    /** 按日期范围查询财务记录 */
    List<FinanceRecord> findByDateRange(String startDate, String endDate);

    /** 获取月度收支统计 */
    List<Map<String, Object>> getMonthlyStatistics();

    /** 按分类统计收支（指定日期范围） */
    List<Map<String, Object>> getCategoryStatistics(String startDate, String endDate);

    /** 获取汇总统计数据（总收入/总支出/净利润） */
    Map<String, Object> getSummary(String startDate, String endDate);

    /** 将充值记录同步到财务表（避免重复） */
    int syncFromRecharge();
}
