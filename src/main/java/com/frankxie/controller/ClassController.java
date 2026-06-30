package com.frankxie.controller;

import com.frankxie.pojo.ClassOrder;
import com.frankxie.pojo.ClassTable;
import com.frankxie.service.ClassOrderService;
import com.frankxie.service.ClassTableService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/class")
public class ClassController {

    private static final Logger logger = LoggerFactory.getLogger(ClassController.class);

    private final ClassTableService classTableService;
    private final ClassOrderService classOrderService;

    public ClassController(ClassTableService classTableService, ClassOrderService classOrderService) {
        this.classTableService = classTableService;
        this.classOrderService = classOrderService;
    }

    // 查询所有课程
    @GetMapping("/selClass")
    public String selectClass(Model model) {
        try {
            List<ClassTable> classList = classTableService.findAll();
            model.addAttribute("classList", classList);
            logger.info("Successfully retrieved class list, size: {}", classList.size());
            return "selectClass";
        } catch (Exception e) {
            logger.error("Error retrieving class list", e);
            model.addAttribute("errorMessage", "获取课程列表失败。");
            return "selectClass";
        }
    }

    // 跳转到新增课程页面
    @GetMapping("/toAddClass")
    public String toAddClass(Model model) {
        model.addAttribute("classTable", new ClassTable()); // 为表单提供空对象
        return "addClass";
    }

    // 新增课程
    @PostMapping("/addClass")
    public String addClass(@ModelAttribute("classTable") ClassTable classTable, RedirectAttributes redirectAttributes) {
        try {
            // 验证课程ID是否为空或小于等于0
            if (classTable.getClassId() == null || classTable.getClassId() <= 0) {
                redirectAttributes.addFlashAttribute("errorMessage", "添加失败：课程编号必须大于0。");
                logger.warn("Attempted to add class with invalid ID: {}", classTable.getClassId());
                return "redirect:/class/toAddClass";
            }
            
            // 验证课程ID是否已存在
            ClassTable existingClass = classTableService.selectByClassId(classTable.getClassId());
            if (existingClass != null) {
                redirectAttributes.addFlashAttribute("errorMessage", "添加失败：课程编号 " + classTable.getClassId() + " 已存在。");
                logger.warn("Attempted to add class with duplicate ID: {}", classTable.getClassId());
                return "redirect:/class/toAddClass";
            }
            
            // 验证必填字段
            if (classTable.getClassName() == null || classTable.getClassName().trim().isEmpty() ||
                classTable.getClassBegin() == null || classTable.getClassBegin().trim().isEmpty() ||
                classTable.getClassTime() == null || classTable.getClassTime().trim().isEmpty() ||
                classTable.getCoach() == null || classTable.getCoach().trim().isEmpty()) {
                
                redirectAttributes.addFlashAttribute("errorMessage", "添加失败：请填写所有必填字段。");
                logger.warn("Attempted to add class with missing required fields: {}", classTable);
                return "redirect:/class/toAddClass";
            }
            
            // 添加课程
            classTableService.insertClass(classTable);
            redirectAttributes.addFlashAttribute("successMessage", "课程添加成功！");
            logger.info("Class added successfully with ID: {}", classTable.getClassId());
            return "redirect:/class/selClass";
        } catch (Exception e) {
            logger.error("Error adding class", e);
            redirectAttributes.addFlashAttribute("errorMessage", "添加课程失败：" + e.getMessage());
            return "redirect:/class/toAddClass";
        }
    }

    // 删除课程
    @GetMapping("/delClass/{classId}")
    public String deleteClass(@PathVariable("classId") Integer classId, RedirectAttributes redirectAttributes) {
        try {
            // 检查课程是否存在
            ClassTable existingClass = classTableService.selectByClassId(classId);
            if (existingClass == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "删除失败：课程不存在。");
                return "redirect:/class/selClass";
            }
            
            // 删除课程及相关报名信息
            classTableService.deleteClassByClassId(classId);
            classTableService.deleteOrderByClassId(classId);
            redirectAttributes.addFlashAttribute("successMessage", "课程删除成功！");
            logger.info("Class deleted with ID: {}", classId);
        } catch (Exception e) {
            logger.error("Error deleting class with ID: {}", classId, e);
            redirectAttributes.addFlashAttribute("errorMessage", "删除课程失败：" + e.getMessage());
        }
        return "redirect:/class/selClass";
    }

    // 跳转到修改课程页面
    @GetMapping("/toUpdateClass/{classId}")
    public String toUpdateClass(@PathVariable("classId") Integer classId, Model model, RedirectAttributes redirectAttributes) {
        try {
            ClassTable classToUpdate = classTableService.selectByClassId(classId);
            if (classToUpdate == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "课程不存在。");
                return "redirect:/class/selClass";
            }
            
            model.addAttribute("classTable", classToUpdate);
            logger.info("Navigated to update page for class ID: {}", classId);
            return "updateClass";
        } catch (Exception e) {
            logger.error("Error navigating to update page for class ID: {}", classId, e);
            redirectAttributes.addFlashAttribute("errorMessage", "加载课程信息失败：" + e.getMessage());
            return "redirect:/class/selClass";
        }
    }

    // 执行修改课程操作
    @PostMapping("/updateClass")
    public String updateClass(@ModelAttribute("classTable") ClassTable classTable, RedirectAttributes redirectAttributes) {
        try {
            // 验证课程是否存在
            ClassTable existingClass = classTableService.selectByClassId(classTable.getClassId());
            if (existingClass == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "更新失败：课程不存在。");
                return "redirect:/class/selClass";
            }
            
            // 验证必填字段
            if (classTable.getClassName() == null || classTable.getClassName().trim().isEmpty() ||
                classTable.getClassBegin() == null || classTable.getClassBegin().trim().isEmpty() ||
                classTable.getClassTime() == null || classTable.getClassTime().trim().isEmpty() ||
                classTable.getCoach() == null || classTable.getCoach().trim().isEmpty()) {
                
                redirectAttributes.addFlashAttribute("errorMessage", "更新失败：请填写所有必填字段。");
                return "redirect:/class/toUpdateClass/" + classTable.getClassId();
            }
            
            // 更新课程
            classTableService.updateClass(classTable);
            redirectAttributes.addFlashAttribute("successMessage", "课程更新成功！");
            logger.info("Class updated with ID: {}", classTable.getClassId());
        } catch (Exception e) {
            logger.error("Error updating class with ID: {}", classTable.getClassId(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "更新课程失败：" + e.getMessage());
            return "redirect:/class/toUpdateClass/" + classTable.getClassId();
        }
        return "redirect:/class/selClass";
    }

    // 查询课程报名信息
    @GetMapping("/selClassOrder")
    public String selectClassOrder(@RequestParam("classId") Integer classId, Model model, RedirectAttributes redirectAttributes) {
        try {
            // 验证课程是否存在
            ClassTable existingClass = classTableService.selectByClassId(classId);
            if (existingClass == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "课程不存在。");
                return "redirect:/class/selClass";
            }
            
            List<ClassOrder> classOrderList = classOrderService.selectMemberOrderList(classId);
            model.addAttribute("classOrderList", classOrderList);
            model.addAttribute("classInfo", existingClass);
            logger.info("Successfully retrieved order list for class ID: {}, size: {}", classId, classOrderList.size());
            return "selectClassOrder";
        } catch (Exception e) {
            logger.error("Error retrieving order list for class ID: {}", classId, e);
            redirectAttributes.addFlashAttribute("errorMessage", "获取报名信息失败：" + e.getMessage());
            return "redirect:/class/selClass";
        }
    }

    // 取消报名
    @GetMapping("/cancelOrder")
    public String cancelOrder(@RequestParam("classOrderId") Integer classOrderId,
                              @RequestParam("classId") Integer classId,
                              RedirectAttributes redirectAttributes) {
        try {
            // 验证报名信息是否存在
            ClassOrder existingOrder = classOrderService.selectByClassOrderId(classOrderId);
            if (existingOrder == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "取消失败：报名信息不存在。");
                return "redirect:/class/selClassOrder?classId=" + classId;
            }
            
            // 取消报名
            classOrderService.deleteByClassOrderId(classOrderId);
            redirectAttributes.addFlashAttribute("successMessage", "成功取消报名！");
            logger.info("Order canceled with ID: {}", classOrderId);
        } catch (Exception e) {
            logger.error("Error canceling order with ID: {}", classOrderId, e);
            redirectAttributes.addFlashAttribute("errorMessage", "取消报名失败：" + e.getMessage());
        }
        return "redirect:/class/selClassOrder?classId=" + classId;
    }
}