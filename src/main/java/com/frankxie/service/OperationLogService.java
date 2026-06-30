package com.frankxie.service;

import com.frankxie.pojo.OperationLog;

import java.util.List;
import java.util.Map;

/**
 * 操作日志服务接口
 * 提供操作日志的记录、查询和清理功能，用于系统审计和行为追踪
 */
public interface OperationLogService {

    /** 记录一条完整的操作日志 */
    void log(String operator, String operatorType, String module,
             String action, String target, String detail,
             String ipAddress, String result);

    /** 快捷记录管理员成功操作日志 */
    void logAdmin(String operator, String module, String action, String target, String detail);

    /** 快捷记录管理员失败操作日志 */
    void logAdminFail(String operator, String module, String action, String target, String detail);

    /** 分页+过滤条件查询日志列表 */
    Map<String, Object> queryLogs(String operator, String module, String result,
                                  String startDate, String endDate,
                                  int page, int pageSize);

    /** 删除单条日志 */
    boolean deleteById(Long id);

    /** 清空全部日志 */
    boolean deleteAll();
}
