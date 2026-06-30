package com.frankxie.controller;

import com.frankxie.pojo.ClassTable;
import com.frankxie.pojo.Employee;
import com.frankxie.service.ClassTableService;
import com.frankxie.service.EmployeeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 会员端搜索控制器
 */
@Controller
public class UserSearchController {

    private static final Logger logger = LoggerFactory.getLogger(UserSearchController.class);

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private ClassTableService classTableService;

    /**
     * 会员端搜索功能
     * @param query 搜索关键词
     * @param model 模型
     * @return 搜索结果页面
     */
    @GetMapping("/user/search")
    public String search(@RequestParam(value = "query", required = false) String query, 
                         Model model, 
                         HttpSession session) {
        logger.info("执行会员端搜索，关键词: {}", query);
        
        // 检查会员是否已登录
        if (session.getAttribute("user") == null) {
            logger.warn("未登录用户尝试搜索，重定向到登录页面");
            return "redirect:/toUserLogin";
        }
        
        if (query == null || query.trim().isEmpty()) {
            model.addAttribute("errorMessage", "请输入搜索关键词");
            return "userSearchResults";
        }
        
        // 记录搜索关键词
        model.addAttribute("searchQuery", query);
        
        // 搜索教练员工
        List<Employee> allEmployees = employeeService.findAll();
        List<Employee> matchedEmployees = allEmployees.stream()
                .filter(employee -> matchesEmployee(employee, query))
                .collect(Collectors.toList());
        logger.info("教练搜索结果: {} 条，总教练数: {}", matchedEmployees.size(), allEmployees.size());
        
        // 搜索课程
        List<ClassTable> allClasses = classTableService.findAll();
        List<ClassTable> matchedClasses = allClasses.stream()
                .filter(classTable -> matchesClass(classTable, query))
                .collect(Collectors.toList());
        logger.info("课程搜索结果: {} 条，总课程数: {}", matchedClasses.size(), allClasses.size());
        
        // 统计搜索结果数量
        Map<String, Integer> resultCounts = new HashMap<>();
        resultCounts.put("employees", matchedEmployees.size());
        resultCounts.put("classes", matchedClasses.size());
        
        int totalResults = matchedEmployees.size() + matchedClasses.size();
        
        // 添加搜索结果到模型
        model.addAttribute("employees", matchedEmployees);
        model.addAttribute("classes", matchedClasses);
        model.addAttribute("resultCounts", resultCounts);
        model.addAttribute("totalResults", totalResults);
        
        logger.info("会员端搜索完成，找到 {} 条结果", totalResults);
        
        return "userSearchResults";
    }
    
    /**
     * 检查员工是否匹配搜索关键词
     */
    private boolean matchesEmployee(Employee employee, String query) {
        String lowerQuery = query.toLowerCase();
        return (employee.getEmployeeName() != null && employee.getEmployeeName().toLowerCase().contains(lowerQuery)) ||
               (employee.getStaff() != null && employee.getStaff().toLowerCase().contains(lowerQuery));
    }
    
    /**
     * 检查课程是否匹配搜索关键词
     */
    private boolean matchesClass(ClassTable classTable, String query) {
        String lowerQuery = query.toLowerCase();
        return (classTable.getClassName() != null && classTable.getClassName().toLowerCase().contains(lowerQuery)) ||
               (classTable.getCoach() != null && classTable.getCoach().toLowerCase().contains(lowerQuery));
    }
}