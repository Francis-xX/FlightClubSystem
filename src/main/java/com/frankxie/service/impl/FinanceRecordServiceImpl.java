package com.frankxie.service.impl;

import com.frankxie.mapper.FinanceRecordMapper;
import com.frankxie.pojo.FinanceRecord;
import com.frankxie.service.FinanceRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class FinanceRecordServiceImpl implements FinanceRecordService {

    private static final Logger logger = LoggerFactory.getLogger(FinanceRecordServiceImpl.class);

    @Autowired
    private FinanceRecordMapper financeRecordMapper;

    @Override
    public boolean addRecord(FinanceRecord record) {
        try {
            int rows = financeRecordMapper.insert(record);
            logger.info("添加财务记录成功: {} {}", record.getRecordType(), record.getAmount());
            return rows > 0;
        } catch (Exception e) {
            logger.error("添加财务记录失败", e);
            return false;
        }
    }

    @Override
    public boolean deleteRecord(Integer recordId) {
        try {
            return financeRecordMapper.deleteById(recordId) > 0;
        } catch (Exception e) {
            logger.error("删除财务记录失败，ID: {}", recordId, e);
            return false;
        }
    }

    @Override
    public List<FinanceRecord> findAll() {
        try {
            return financeRecordMapper.findAll();
        } catch (Exception e) {
            logger.error("查询所有财务记录失败", e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<FinanceRecord> findByDateRange(String startDate, String endDate) {
        try {
            return financeRecordMapper.findByDateRange(startDate, endDate);
        } catch (Exception e) {
            logger.error("按日期范围查询财务记录失败", e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<Map<String, Object>> getMonthlyStatistics() {
        try {
            return financeRecordMapper.getMonthlyStatistics();
        } catch (Exception e) {
            logger.error("获取月度统计失败", e);
            return Collections.emptyList();
        }
    }

    @Override
    public List<Map<String, Object>> getCategoryStatistics(String startDate, String endDate) {
        try {
            return financeRecordMapper.getCategoryStatistics(startDate, endDate);
        } catch (Exception e) {
            logger.error("获取分类统计失败", e);
            return Collections.emptyList();
        }
    }

    @Override
    public Map<String, Object> getSummary(String startDate, String endDate) {
        try {
            return financeRecordMapper.getSummary(startDate, endDate);
        } catch (Exception e) {
            logger.error("获取汇总统计失败", e);
            return Collections.emptyMap();
        }
    }

    @Override
    public int syncFromRecharge() {
        try {
            int count = financeRecordMapper.syncFromRecharge();
            logger.info("同步充值记录到财务表，共同步 {} 条", count);
            return count;
        } catch (Exception e) {
            logger.error("同步充值记录失败", e);
            return 0;
        }
    }
}
