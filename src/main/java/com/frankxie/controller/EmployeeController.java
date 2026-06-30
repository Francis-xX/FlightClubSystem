package com.frankxie.controller;

import com.frankxie.pojo.Employee;
import com.frankxie.service.EmployeeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;


@Controller
@RequestMapping("/employee")
public class EmployeeController {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeController.class);

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // 查询所有员工
    @GetMapping("/selEmployee")
    public String selectEmployee(Model model) {
        try {
            List<Employee> employeeList = employeeService.findAll();
            model.addAttribute("employeeList", employeeList);
            logger.info("Successfully retrieved employee list, size: {}", employeeList.size());
            return "selectEmployee";
        } catch (Exception e) {
            logger.error("Error retrieving employee list", e);
            model.addAttribute("errorMessage", "Failed to load employee list.");
            return "error";
        }
    }

    // 跳转到新增员工页面
    @GetMapping("/toAddEmployee")
    public String toAddEmployee(Model model) {
        model.addAttribute("employee", new Employee()); // 为表单提供空对象
        return "addEmployee";
    }

    // 新增员工
    @PostMapping("/addEmployee")
    public String addEmployee(@ModelAttribute("employee") Employee employee, RedirectAttributes redirectAttributes) {
        try {
            // 工号随机生成
            Random random = new Random();
            String accountPrefix = "1010";
            StringBuilder accountBuilder = new StringBuilder(accountPrefix);
            for (int i = 0; i < 5; i++) {
                accountBuilder.append(random.nextInt(10));
            }
            Integer employeeAccount = Integer.valueOf(accountBuilder.toString());


            LocalDate currentDate = LocalDate.now();
            String entryTime = currentDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            employee.setEmployeeAccount(employeeAccount);
            employee.setEntryTime(entryTime);

            employeeService.insertEmployee(employee);
            redirectAttributes.addFlashAttribute("successMessage", "Employee added successfully with account: " + employeeAccount);
            logger.info("Employee added successfully with account: {}", employeeAccount);
        } catch (Exception e) {
            logger.error("Error adding employee", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to add employee.");
        }
        return "redirect:/employee/selEmployee";
    }

    // 删除员工
    @GetMapping("/delEmployee/{employeeAccount}")
    public String deleteEmployee(@PathVariable("employeeAccount") Integer employeeAccount, RedirectAttributes redirectAttributes) {
        try {
            employeeService.deleteByEmployeeAccount(employeeAccount);
            redirectAttributes.addFlashAttribute("successMessage", "Employee deleted successfully.");
            logger.info("Employee deleted with account: {}", employeeAccount);
        } catch (Exception e) {
            logger.error("Error deleting employee with account: {}", employeeAccount, e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete employee.");
        }
        return "redirect:/employee/selEmployee";
    }

    // 跳转到员工修改页面
    @GetMapping("/toUpdateEmployee/{employeeAccount}")
    public String toUpdateEmployee(@PathVariable("employeeAccount") Integer employeeAccount, Model model) {
        try {
            List<Employee> employeeList = employeeService.selectByEmployeeAccount(employeeAccount);
            if (employeeList != null && !employeeList.isEmpty()) {
                model.addAttribute("employee", employeeList.get(0)); // 假设返回单个对象
                logger.info("Navigated to update page for employee account: {}", employeeAccount);
            } else {
                model.addAttribute("errorMessage", "Employee not found.");
                logger.warn("Employee not found with account: {}", employeeAccount);
                return "error";
            }
            return "updateEmployee";
        } catch (Exception e) {
            logger.error("Error navigating to update page for employee account: {}", employeeAccount, e);
            model.addAttribute("errorMessage", "Failed to load employee data.");
            return "error";
        }
    }

    // 修改员工信息
    @PostMapping("/updateEmployee")
    public String updateEmployee(@ModelAttribute("employee") Employee employee, RedirectAttributes redirectAttributes) {
        try {
            employeeService.updateMemberByEmployeeAccount(employee);
            redirectAttributes.addFlashAttribute("successMessage", "Employee updated successfully.");
            logger.info("Employee updated with account: {}", employee.getEmployeeAccount());
        } catch (Exception e) {
            logger.error("Error updating employee with account: {}", employee.getEmployeeAccount(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update employee.");
        }
        return "redirect:/employee/selEmployee";
    }
}
