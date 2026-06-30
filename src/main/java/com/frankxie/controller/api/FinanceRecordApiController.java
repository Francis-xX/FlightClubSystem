package com.frankxie.controller.api;

import com.frankxie.common.Result;
import com.frankxie.pojo.FinanceRecord;
import com.frankxie.service.FinanceRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 财务报表 API
 */
@RestController
@RequestMapping("/api/finance")
public class FinanceRecordApiController {

    private static final Logger logger = LoggerFactory.getLogger(FinanceRecordApiController.class);

    @Autowired
    private FinanceRecordService financeRecordService;

    /** 查询所有财务记录 */
    @GetMapping
    public Result<List<FinanceRecord>> getAll() {
        try {
            return Result.success(financeRecordService.findAll());
        } catch (Exception e) {
            logger.error("查询财务记录失败", e);
            return Result.error("查询失败");
        }
    }

    /** 按日期范围查询 */
    @GetMapping("/range")
    public Result<List<FinanceRecord>> getByRange(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            return Result.success(financeRecordService.findByDateRange(startDate, endDate));
        } catch (Exception e) {
            logger.error("按日期范围查询失败", e);
            return Result.error("查询失败");
        }
    }

    /** 月度收支统计（近12个月） */
    @GetMapping("/monthly")
    public Result<List<Map<String, Object>>> getMonthly() {
        try {
            return Result.success(financeRecordService.getMonthlyStatistics());
        } catch (Exception e) {
            logger.error("月度统计失败", e);
            return Result.error("统计失败");
        }
    }

    /** 分类统计 */
    @GetMapping("/category")
    public Result<List<Map<String, Object>>> getCategory(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            if (startDate == null || startDate.isBlank()) {
                startDate = LocalDate.now().withDayOfYear(1).format(DateTimeFormatter.ISO_LOCAL_DATE);
            }
            if (endDate == null || endDate.isBlank()) {
                endDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
            }
            return Result.success(financeRecordService.getCategoryStatistics(startDate, endDate));
        } catch (Exception e) {
            logger.error("分类统计失败", e);
            return Result.error("统计失败");
        }
    }

    /** 汇总统计 */
    @GetMapping("/summary")
    public Result<Map<String, Object>> getSummary(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            if (startDate == null || startDate.isBlank()) {
                startDate = LocalDate.now().withDayOfYear(1).format(DateTimeFormatter.ISO_LOCAL_DATE);
            }
            if (endDate == null || endDate.isBlank()) {
                endDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
            }
            return Result.success(financeRecordService.getSummary(startDate, endDate));
        } catch (Exception e) {
            logger.error("汇总统计失败", e);
            return Result.error("统计失败");
        }
    }

    /** 添加财务记录 */
    @PostMapping
    public Result<Void> add(@RequestBody FinanceRecord record) {
        try {
            if (record.getRecordDate() == null || record.getAmount() == null) {
                return Result.error("日期和金额不能为空");
            }
            boolean ok = financeRecordService.addRecord(record);
            return ok ? Result.success("添加成功") : Result.error("添加失败");
        } catch (Exception e) {
            logger.error("添加财务记录失败", e);
            return Result.error("添加失败: " + e.getMessage());
        }
    }

    /** 删除财务记录 */
    @DeleteMapping("/{recordId}")
    public Result<Void> delete(@PathVariable Integer recordId) {
        try {
            boolean ok = financeRecordService.deleteRecord(recordId);
            return ok ? Result.success("删除成功") : Result.error("删除失败");
        } catch (Exception e) {
            logger.error("删除财务记录失败", e);
            return Result.error("删除失败");
        }
    }

    /** 同步充值记录到财务表 */
    @PostMapping("/sync-recharge")
    public Result<Map<String, Object>> syncRecharge() {
        try {
            int count = financeRecordService.syncFromRecharge();
            return Result.success("同步完成，共同步 " + count + " 条记录", Map.of("count", count));
        } catch (Exception e) {
            logger.error("同步充值记录失败", e);
            return Result.error("同步失败");
        }
    }
}
