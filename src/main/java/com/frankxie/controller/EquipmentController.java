package com.frankxie.controller;

import com.frankxie.pojo.Equipment;
import com.frankxie.service.EquipmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;


@Controller
@RequestMapping("/equipment")
public class EquipmentController {

    private static final Logger logger = LoggerFactory.getLogger(EquipmentController.class);

    private final EquipmentService equipmentService;

    @Autowired
    public EquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    // 查询所有器材
    @GetMapping("/selEquipment")
    public String selectEquipment(Model model) {
        try {
            List<Equipment> equipmentList = equipmentService.findAll();
            model.addAttribute("equipmentList", equipmentList);
            logger.info("Successfully retrieved equipment list, size: {}", equipmentList.size());
            return "selectEquipment";
        } catch (Exception e) {
            logger.error("Error retrieving equipment list", e);
            model.addAttribute("errorMessage", "Failed to load equipment list.");
            return "error";
        }
    }

    // 删除器材
    @GetMapping("/delEquipment/{equipmentId}")
    public String deleteEquipment(@PathVariable("equipmentId") Integer equipmentId, RedirectAttributes redirectAttributes) {
        try {
            equipmentService.deleteByEquipmentId(equipmentId);
            redirectAttributes.addFlashAttribute("successMessage", "Equipment deleted successfully.");
            logger.info("Equipment deleted with ID: {}", equipmentId);
        } catch (Exception e) {
            logger.error("Error deleting equipment with ID: {}", equipmentId, e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete equipment.");
        }
        return "redirect:/equipment/selEquipment";
    }

    // 跳转到修改器材页面
    @GetMapping("/toUpdateEquipment/{equipmentId}")
    public String toUpdateEquipment(@PathVariable("equipmentId") Integer equipmentId, Model model) {
        try {
            List<Equipment> equipmentList = equipmentService.selectByEquipmentId(equipmentId);
            if (equipmentList != null && !equipmentList.isEmpty()) {
                model.addAttribute("equipment", equipmentList.get(0)); // 假设返回单个对象
                logger.info("Navigated to update page for equipment ID: {}", equipmentId);
            } else {
                model.addAttribute("errorMessage", "Equipment not found.");
                logger.warn("Equipment not found with ID: {}", equipmentId);
                return "error";
            }
            return "updateEquipment";
        } catch (Exception e) {
            logger.error("Error navigating to update page for equipment ID: {}", equipmentId, e);
            model.addAttribute("errorMessage", "Failed to load equipment data.");
            return "error";
        }
    }

    // 修改器材
    @PostMapping("/updateEquipment")
    public String updateEquipment(@ModelAttribute("equipment") Equipment equipment, RedirectAttributes redirectAttributes) {
        try {
            equipmentService.updateEquipmentByEquipmentId(equipment);
            redirectAttributes.addFlashAttribute("successMessage", "Equipment updated successfully.");
            logger.info("Equipment updated with ID: {}", equipment.getEquipmentId());
        } catch (Exception e) {
            logger.error("Error updating equipment with ID: {}", equipment.getEquipmentId(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update equipment.");
        }
        return "redirect:/equipment/selEquipment";
    }

    // 跳转到新增器材页面
    @GetMapping("/toAddEquipment")
    public String toAddEquipment(Model model) {
        model.addAttribute("equipment", new Equipment()); // 为表单提供空对象
        return "addEquipment";
    }

    // 新增器材
    @PostMapping("/addEquipment")
    public String addEquipment(@ModelAttribute("equipment") Equipment equipment, RedirectAttributes redirectAttributes) {
        try {
            equipmentService.insertEquipment(equipment);
            redirectAttributes.addFlashAttribute("successMessage", "Equipment added successfully.");
            logger.info("Equipment added successfully.");
        } catch (Exception e) {
            logger.error("Error adding equipment", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to add equipment.");
        }
        return "redirect:/equipment/selEquipment";
    }
}
