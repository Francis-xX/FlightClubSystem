package com.frankxie.controller.api;

import com.frankxie.common.Result;
import com.frankxie.pojo.Equipment;
import com.frankxie.service.EquipmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 器材管理 API 控制器
 * 提供健身器材的增删改查 RESTful 接口
 */
@RestController
@RequestMapping("/api/equipment")
public class EquipmentApiController {

    private static final Logger logger = LoggerFactory.getLogger(EquipmentApiController.class);
    private final EquipmentService equipmentService;

    public EquipmentApiController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @GetMapping
    public Result<List<Equipment>> getAllEquipment() {
        try {
            List<Equipment> equipment = equipmentService.findAll();
            return Result.success(equipment);
        } catch (Exception e) {
            logger.error("Error retrieving equipment", e);
            return Result.error("获取器材列表失败");
        }
    }

    @GetMapping("/{equipmentId}")
    public Result<Equipment> getEquipmentById(@PathVariable Integer equipmentId) {
        try {
            List<Equipment> equipmentList = equipmentService.selectByEquipmentId(equipmentId);
            if (equipmentList != null && !equipmentList.isEmpty()) {
                return Result.success(equipmentList.get(0));
            }
            return Result.error("器材不存在");
        } catch (Exception e) {
            logger.error("Error retrieving equipment", e);
            return Result.error("查询器材失败");
        }
    }

    @PostMapping
    public Result<Void> addEquipment(@RequestBody Equipment equipment) {
        try {
            equipmentService.insertEquipment(equipment);
            return Result.success("器材添加成功");
        } catch (Exception e) {
            logger.error("Error adding equipment", e);
            return Result.error("添加器材失败");
        }
    }

    @PutMapping("/{equipmentId}")
    public Result<Void> updateEquipment(@PathVariable Integer equipmentId, @RequestBody Equipment equipment) {
        try {
            equipment.setEquipmentId(equipmentId);
            equipmentService.updateEquipmentByEquipmentId(equipment);
            return Result.success("器材信息更新成功");
        } catch (Exception e) {
            logger.error("Error updating equipment", e);
            return Result.error("更新器材信息失败");
        }
    }

    @DeleteMapping("/{equipmentId}")
    public Result<Void> deleteEquipment(@PathVariable Integer equipmentId) {
        try {
            equipmentService.deleteByEquipmentId(equipmentId);
            return Result.success("器材删除成功");
        } catch (Exception e) {
            logger.error("Error deleting equipment", e);
            return Result.error("删除器材失败");
        }
    }

    /**
     * 修改器材ID（主键）
     */
    @PutMapping("/{oldId}/change-id")
    public Result<Void> updateEquipmentId(
            @PathVariable Integer oldId,
            @RequestParam Integer newId) {
        try {
            // 检查新ID是否已存在
            List<Equipment> existing = equipmentService.selectByEquipmentId(newId);
            if (existing != null && !existing.isEmpty()) {
                return Result.error("新ID已存在，请使用其他ID");
            }

            // 执行ID修改
            equipmentService.updateEquipmentId(oldId, newId);
            return Result.success("器材ID修改成功");
        } catch (Exception e) {
            logger.error("Error updating equipment ID", e);
            return Result.error("修改器材ID失败: " + e.getMessage());
        }
    }
}
