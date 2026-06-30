package com.frankxie.controller.api;

import com.frankxie.common.Result;
import com.frankxie.service.OperationLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 操作日志审计 REST API
 */
@RestController
@RequestMapping("/api/operation-logs")
public class OperationLogApiController {

    private static final Logger logger = LoggerFactory.getLogger(OperationLogApiController.class);

    private final OperationLogService operationLogService;

    public OperationLogApiController(OperationLogService operationLogService) {
        this.operationLogService = operationLogService;
    }

    /**
     * 分页查询操作日志（支持按操作人、模块、结果、时间范围过滤）
     */
    @GetMapping
    public Result<Map<String, Object>> getLogs(
            @RequestParam(required = false) String operator,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String result,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1")  int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        try {
            if (pageSize > 100) pageSize = 100;
            Map<String, Object> data = operationLogService.queryLogs(
                    operator, module, result, startDate, endDate, page, pageSize);
            return Result.success(data);
        } catch (Exception e) {
            logger.error("查询操作日志失败", e);
            return Result.error("查询操作日志失败: " + e.getMessage());
        }
    }

    /**
     * 删除单条日志
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteLog(@PathVariable Long id) {
        try {
            boolean ok = operationLogService.deleteById(id);
            return ok ? Result.success("删除成功") : Result.error("删除失败");
        } catch (Exception e) {
            logger.error("删除操作日志失败: id={}", id, e);
            return Result.error("删除失败: " + e.getMessage());
        }
    }

    /**
     * 清空全部日志（危险操作，需谨慎）
     */
    @DeleteMapping("/clear")
    public Result<Void> clearLogs() {
        try {
            boolean ok = operationLogService.deleteAll();
            return ok ? Result.success("日志已清空") : Result.error("清空失败");
        } catch (Exception e) {
            logger.error("清空操作日志失败", e);
            return Result.error("清空失败: " + e.getMessage());
        }
    }
}
