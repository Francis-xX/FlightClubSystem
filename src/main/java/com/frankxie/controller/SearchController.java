package com.frankxie.controller;

import com.frankxie.pojo.ClassTable;
import com.frankxie.pojo.Employee;
import com.frankxie.pojo.Equipment;
import com.frankxie.pojo.Member;
import com.frankxie.service.ClassTableService;
import com.frankxie.service.EmployeeService;
import com.frankxie.service.EquipmentService;
import com.frankxie.service.MemberService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 搜索控制器
 */
@Controller
public class SearchController {

    private static final Logger logger = LoggerFactory.getLogger(SearchController.class);

    @Autowired
    private MemberService memberService;

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private EquipmentService equipmentService;

    @Autowired
    private ClassTableService classTableService;

    /**
     * 全局搜索功能
     * 
     * @param query 搜索关键词
     * @param model 模型
     * @return 搜索结果页面
     */
    @GetMapping("/search")
    public String search(@RequestParam(value = "query", required = false) String query, Model model) {
        logger.info("执行搜索，关键词: {}", query);

        if (query == null || query.trim().isEmpty()) {
            model.addAttribute("errorMessage", "请输入搜索关键词");
            return "searchResults";
        }

        // 记录搜索关键词
        model.addAttribute("searchQuery", query);

        // 搜索会员
        List<Member> allMembers = memberService.findAll();
        List<Member> matchedMembers = allMembers.stream()
                .filter(member -> matchesMember(member, query))
                .collect(Collectors.toList());
        logger.info("会员搜索结果: {} 条，总会员数: {}", matchedMembers.size(), allMembers.size());

        // 搜索员工
        List<Employee> allEmployees = employeeService.findAll();
        List<Employee> matchedEmployees = allEmployees.stream()
                .filter(employee -> matchesEmployee(employee, query))
                .collect(Collectors.toList());
        logger.info("员工搜索结果: {} 条，总员工数: {}", matchedEmployees.size(), allEmployees.size());

        // 搜索器材
        List<Equipment> allEquipment = equipmentService.findAll();
        List<Equipment> matchedEquipment = allEquipment.stream()
                .filter(equipment -> matchesEquipment(equipment, query))
                .collect(Collectors.toList());
        logger.info("器材搜索结果: {} 条，总器材数: {}", matchedEquipment.size(), allEquipment.size());

        // 记录所有匹配的器材信息，用于调试
        if (!matchedEquipment.isEmpty()) {
            logger.info("匹配的器材详情:");
            matchedEquipment.forEach(equipment -> logger.info("ID: {}, 名称: {}, 位置: {}, 正常: {}, 维修: {}, 报废: {}, 备注: {}",
                    equipment.getEquipmentId(),
                    equipment.getEquipmentName(),
                    equipment.getEquipmentLocation(),
                    equipment.getNormalQuantity(),
                    equipment.getMaintenanceQuantity(),
                    equipment.getScrappedQuantity(),
                    equipment.getEquipmentMessage()));
        }

        // 搜索课程
        List<ClassTable> allClasses = classTableService.findAll();
        List<ClassTable> matchedClasses = allClasses.stream()
                .filter(classTable -> matchesClass(classTable, query))
                .collect(Collectors.toList());
        logger.info("课程搜索结果: {} 条，总课程数: {}", matchedClasses.size(), allClasses.size());

        // 统计搜索结果数量
        Map<String, Integer> resultCounts = new HashMap<>();
        resultCounts.put("members", matchedMembers.size());
        resultCounts.put("employees", matchedEmployees.size());
        resultCounts.put("equipment", matchedEquipment.size());
        resultCounts.put("classes", matchedClasses.size());

        int totalResults = matchedMembers.size() + matchedEmployees.size() +
                matchedEquipment.size() + matchedClasses.size();

        // 添加搜索结果到模型
        model.addAttribute("members", matchedMembers);
        model.addAttribute("employees", matchedEmployees);
        model.addAttribute("equipment", matchedEquipment);
        model.addAttribute("classes", matchedClasses);
        model.addAttribute("resultCounts", resultCounts);
        model.addAttribute("totalResults", totalResults);

        logger.info("搜索完成，找到 {} 条结果", totalResults);

        return "searchResults";
    }

    /**
     * 检查会员是否匹配搜索关键词
     */
    private boolean matchesMember(Member member, String query) {
        String lowerQuery = query.toLowerCase();
        return (member.getMemberName() != null && member.getMemberName().toLowerCase().contains(lowerQuery)) ||
                (member.getMemberAccount() != null && member.getMemberAccount().toString().contains(lowerQuery)) ||
                (member.getMemberPhone() != null && member.getMemberPhone().toString().contains(lowerQuery));
    }

    /**
     * 检查员工是否匹配搜索关键词
     */
    private boolean matchesEmployee(Employee employee, String query) {
        String lowerQuery = query.toLowerCase();
        return (employee.getEmployeeName() != null && employee.getEmployeeName().toLowerCase().contains(lowerQuery)) ||
                (employee.getEmployeeAccount() != null && employee.getEmployeeAccount().toString().contains(lowerQuery))
                ||
                (employee.getStaff() != null && employee.getStaff().toLowerCase().contains(lowerQuery)) ||
                (employee.getEmployeeMessage() != null
                        && employee.getEmployeeMessage().toLowerCase().contains(lowerQuery));
    }

    /**
     * 检查器材是否匹配搜索关键词
     */
    private boolean matchesEquipment(Equipment equipment, String query) {
        String lowerQuery = query.toLowerCase();
        return (equipment.getEquipmentName() != null && equipment.getEquipmentName().toLowerCase().contains(lowerQuery))
                ||
                (equipment.getEquipmentLocation() != null
                        && equipment.getEquipmentLocation().toLowerCase().contains(lowerQuery))
                ||
                (equipment.getEquipmentType() != null
                        && equipment.getEquipmentType().toLowerCase().contains(lowerQuery))
                ||
                (equipment.getEquipmentMessage() != null
                        && equipment.getEquipmentMessage().toLowerCase().contains(lowerQuery));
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