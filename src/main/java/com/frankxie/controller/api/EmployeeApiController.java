package com.frankxie.controller.api;

import com.frankxie.common.Result;
import com.frankxie.pojo.Employee;
import com.frankxie.service.EmployeeService;
import com.frankxie.service.OperationLogService;
import com.frankxie.util.OperatorUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 员工管理 API 控制器
 * 提供员工/教练的增删改查 RESTful 接口，包含操作日志记录
 */
@RestController
@RequestMapping("/api/employees")
public class EmployeeApiController {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeApiController.class);
    private final EmployeeService employeeService;
    private final OperationLogService operationLogService;
    private final OperatorUtil operatorUtil;

    public EmployeeApiController(EmployeeService employeeService,
                                 OperationLogService operationLogService,
                                 OperatorUtil operatorUtil) {
        this.employeeService = employeeService;
        this.operationLogService = operationLogService;
        this.operatorUtil = operatorUtil;
    }

    @GetMapping
    public Result<List<Employee>> getAllEmployees() {
        try {
            return Result.success(employeeService.findAll());
        } catch (Exception e) {
            logger.error("Error retrieving employees", e);
            return Result.error("获取员工列表失败");
        }
    }

    @GetMapping("/{employeeAccount}")
    public Result<Employee> getEmployeeByAccount(@PathVariable Integer employeeAccount) {
        try {
            List<Employee> employees = employeeService.selectByEmployeeAccount(employeeAccount);
            if (employees != null && !employees.isEmpty()) return Result.success(employees.get(0));
            return Result.error("员工不存在");
        } catch (Exception e) {
            logger.error("Error retrieving employee", e);
            return Result.error("查询员工失败");
        }
    }

    @PostMapping
    public Result<Void> addEmployee(@RequestBody Employee employee,
                                    HttpServletRequest request) {
        String operator = operatorUtil.getOperator(request);
        String ip = OperatorUtil.getClientIp(request);
        try {
            employeeService.insertEmployee(employee);
            operationLogService.log(operator, "admin", "员工管理", "添加员工",
                    String.valueOf(employee.getEmployeeAccount()),
                    "添加员工：" + employee.getEmployeeName(), ip, "success");
            return Result.success("员工添加成功");
        } catch (Exception e) {
            operationLogService.log(operator, "admin", "员工管理", "添加员工",
                    employee.getEmployeeName(), "添加失败：" + e.getMessage(), ip, "fail");
            logger.error("Error adding employee", e);
            return Result.error("添加员工失败");
        }
    }

    @PutMapping("/{employeeAccount}")
    public Result<Void> updateEmployee(@PathVariable Integer employeeAccount,
                                       @RequestBody Employee employee,
                                       HttpServletRequest request) {
        String operator = operatorUtil.getOperator(request);
        String ip = OperatorUtil.getClientIp(request);
        try {
            employee.setEmployeeAccount(employeeAccount);
            employeeService.updateMemberByEmployeeAccount(employee);
            operationLogService.log(operator, "admin", "员工管理", "修改员工信息",
                    String.valueOf(employeeAccount),
                    "修改员工信息，工号：" + employeeAccount, ip, "success");
            return Result.success("员工信息更新成功");
        } catch (Exception e) {
            operationLogService.log(operator, "admin", "员工管理", "修改员工信息",
                    String.valueOf(employeeAccount), "修改失败：" + e.getMessage(), ip, "fail");
            logger.error("Error updating employee", e);
            return Result.error("更新员工信息失败");
        }
    }

    @DeleteMapping("/{employeeAccount}")
    public Result<Void> deleteEmployee(@PathVariable Integer employeeAccount,
                                       HttpServletRequest request) {
        String operator = operatorUtil.getOperator(request);
        String ip = OperatorUtil.getClientIp(request);
        try {
            employeeService.deleteByEmployeeAccount(employeeAccount);
            operationLogService.log(operator, "admin", "员工管理", "删除员工",
                    String.valueOf(employeeAccount),
                    "删除员工，工号：" + employeeAccount, ip, "success");
            return Result.success("员工删除成功");
        } catch (Exception e) {
            operationLogService.log(operator, "admin", "员工管理", "删除员工",
                    String.valueOf(employeeAccount), "删除失败：" + e.getMessage(), ip, "fail");
            logger.error("Error deleting employee", e);
            return Result.error("删除员工失败");
        }
    }

    @PutMapping("/{oldAccount}/change-account")
    public Result<Void> updateEmployeeAccount(@PathVariable Integer oldAccount,
                                              @RequestParam Integer newAccount,
                                              HttpServletRequest request) {
        String operator = operatorUtil.getOperator(request);
        String ip = OperatorUtil.getClientIp(request);
        try {
            List<Employee> existing = employeeService.selectByEmployeeAccount(newAccount);
            if (existing != null && !existing.isEmpty()) return Result.error("新账号已存在，请使用其他账号");
            employeeService.updateEmployeeAccount(oldAccount, newAccount);
            operationLogService.log(operator, "admin", "员工管理", "修改员工工号",
                    oldAccount + "→" + newAccount,
                    "员工工号从 " + oldAccount + " 修改为 " + newAccount, ip, "success");
            return Result.success("员工账号修改成功");
        } catch (Exception e) {
            operationLogService.log(operator, "admin", "员工管理", "修改员工工号",
                    String.valueOf(oldAccount), "修改失败：" + e.getMessage(), ip, "fail");
            logger.error("Error updating employee account", e);
            return Result.error("修改员工账号失败: " + e.getMessage());
        }
    }
}
