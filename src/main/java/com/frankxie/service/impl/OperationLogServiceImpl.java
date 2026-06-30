package com.frankxie.service.impl;

import com.frankxie.mapper.OperationLogMapper;
import com.frankxie.pojo.OperationLog;
import com.frankxie.service.OperationLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class OperationLogServiceImpl implements OperationLogService {

    private static final Logger logger = LoggerFactory.getLogger(OperationLogServiceImpl.class);

    private final OperationLogMapper operationLogMapper;

    public OperationLogServiceImpl(OperationLogMapper operationLogMapper) {
        this.operationLogMapper = operationLogMapper;
    }

    @Override
    @Async
    public void log(String operator, String operatorType, String module,
                    String action, String target, String detail,
                    String ipAddress, String result) {
        try {
            OperationLog log = new OperationLog();
            log.setOperator(operator != null ? operator : "system");
            log.setOperatorType(operatorType != null ? operatorType : "admin");
            log.setModule(module);
            log.setAction(action);
            log.setTarget(target);
            log.setDetail(detail);
            log.setIpAddress(ipAddress);
            log.setResult(result != null ? result : "success");
            operationLogMapper.insert(log);
        } catch (Exception e) {
            logger.error("记录操作日志失败: module={}, action={}, error={}", module, action, e.getMessage());
        }
    }

    @Override
    public void logAdmin(String operator, String module, String action, String target, String detail) {
        log(operator, "admin", module, action, target, detail, null, "success");
    }

    @Override
    public void logAdminFail(String operator, String module, String action, String target, String detail) {
        log(operator, "admin", module, action, target, detail, null, "fail");
    }

    @Override
    public Map<String, Object> queryLogs(String operator, String module, String result,
                                         String startDate, String endDate,
                                         int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        List<OperationLog> list = operationLogMapper.findByFilter(operator, module, result,
                startDate, endDate, offset, pageSize);
        int total = operationLogMapper.countByFilter(operator, module, result, startDate, endDate);

        // 格式化时间字段为字符串，方便前端展示
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        List<Map<String, Object>> rows = new ArrayList<>();
        for (OperationLog log : list) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", log.getId());
            row.put("operator", log.getOperator());
            row.put("operatorType", log.getOperatorType());
            row.put("module", log.getModule());
            row.put("action", log.getAction());
            row.put("target", log.getTarget());
            row.put("detail", log.getDetail());
            row.put("ipAddress", log.getIpAddress());
            row.put("result", log.getResult());
            row.put("createTime", log.getCreateTime() != null ? sdf.format(log.getCreateTime()) : "");
            rows.add(row);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("list", rows);
        data.put("total", total);
        data.put("page", page);
        data.put("pageSize", pageSize);
        return data;
    }

    @Override
    public boolean deleteById(Long id) {
        try {
            return operationLogMapper.deleteById(id) > 0;
        } catch (Exception e) {
            logger.error("删除操作日志失败: id={}", id, e);
            return false;
        }
    }

    @Override
    public boolean deleteAll() {
        try {
            operationLogMapper.deleteAll();
            return true;
        } catch (Exception e) {
            logger.error("清空操作日志失败", e);
            return false;
        }
    }
}
