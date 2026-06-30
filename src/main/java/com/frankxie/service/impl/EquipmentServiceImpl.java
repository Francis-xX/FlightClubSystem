package com.frankxie.service.impl;

import com.frankxie.mapper.EquipmentMapper;
import com.frankxie.pojo.Equipment;
import com.frankxie.service.EquipmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.Collections;
import java.util.List;

/**
 * 器材服务实现类
 * 处理健身器材的增删改查及ID变更等业务逻辑
 */
@Service
public class EquipmentServiceImpl implements EquipmentService {

    private static final Logger logger = LoggerFactory.getLogger(EquipmentServiceImpl.class);

    @Autowired
    private EquipmentMapper equipmentMapper;

    /**
     * Retrieves all equipment.
     *
     * @return a list of all Equipment entities
     */
    @Override
    public List<Equipment> findAll() {
        logger.info("Retrieving all equipment");
        return equipmentMapper.findAll();
    }

    /**
     * Deletes a equipment by its ID.
     *
     * @param equipmentId the ID of the equipment to delete
     * @return true if the deletion is successful, false otherwise
     * @throws IllegalArgumentException if the equipment ID is null
     */
    @Override
    public Boolean deleteByEquipmentId(Integer equipmentId) {
        Assert.notNull(equipmentId, "Equipment ID cannot be null");
        logger.info("Deleting equipment with ID: {}", equipmentId);
        int affectedRows = equipmentMapper.deleteByEquipmentId(equipmentId);
        boolean result = affectedRows > 0;
        if (result) {
            logger.info("Equipment deleted successfully with ID: {}", equipmentId);
        } else {
            logger.warn("Failed to delete equipment with ID: {}", equipmentId);
        }
        return result;
    }

    /**
     * Inserts a new equipment.
     *
     * @param equipment the Equipment object to insert
     * @return true if the insertion is successful, false otherwise
     * @throws IllegalArgumentException if the input Equipment object is null
     */
    @Override
    public Boolean insertEquipment(Equipment equipment) {
        Assert.notNull(equipment, "Equipment object cannot be null");
        logger.info("Inserting new equipment with ID: {}", equipment.getEquipmentId());
        int affectedRows = equipmentMapper.insertEquipment(equipment);
        boolean result = affectedRows > 0;
        if (result) {
            logger.info("Equipment inserted successfully with ID: {}", equipment.getEquipmentId());
        } else {
            logger.warn("Failed to insert equipment with ID: {}", equipment.getEquipmentId());
        }
        return result;
    }

    /**
     * Updates a equipment by its ID.
     *
     * @param equipment the Equipment object with updated information
     * @return true if the update is successful, false otherwise
     * @throws IllegalArgumentException if the input Equipment object or its ID is
     *                                  null
     */
    @Override
    public Boolean updateEquipmentByEquipmentId(Equipment equipment) {
        Assert.notNull(equipment, "Equipment object cannot be null");
        Assert.notNull(equipment.getEquipmentId(), "Equipment ID cannot be null");
        logger.info("Updating equipment with ID: {}", equipment.getEquipmentId());
        int affectedRows = equipmentMapper.updateEquipmentByEquipmentId(equipment);
        boolean result = affectedRows > 0;
        if (result) {
            logger.info("Equipment updated successfully with ID: {}", equipment.getEquipmentId());
        } else {
            logger.warn("Failed to update equipment with ID: {}", equipment.getEquipmentId());
        }
        return result;
    }

    /**
     * Retrieves equipment by its ID.
     *
     * @param equipmentId the ID of the equipment to query
     * @return a list containing the Equipment entity if found, or an empty list if
     *         not found
     * @throws IllegalArgumentException if the equipment ID is null
     */
    @Override
    public List<Equipment> selectByEquipmentId(Integer equipmentId) {
        Assert.notNull(equipmentId, "Equipment ID cannot be null");
        logger.info("Retrieving equipment with ID: {}", equipmentId);
        Equipment equipment = equipmentMapper.selectByEquipmentId(equipmentId);
        return equipment != null ? Collections.singletonList(equipment) : Collections.emptyList();
    }

    /**
     * Retrieves the total count of equipment.
     *
     * @return the total number of equipment
     */
    @Override
    public Integer selectTotalCount() {
        logger.info("Retrieving total count of equipment");
        return equipmentMapper.selectTotalCount();
    }

    /**
     * Updates equipment ID (primary key).
     *
     * @param oldId the current equipment ID
     * @param newId the new equipment ID
     * @return true if the update is successful, false otherwise
     * @throws IllegalArgumentException if either ID is null
     */
    @Override
    public Boolean updateEquipmentId(Integer oldId, Integer newId) {
        Assert.notNull(oldId, "Old equipment ID cannot be null");
        Assert.notNull(newId, "New equipment ID cannot be null");
        logger.info("Updating equipment ID from {} to {}", oldId, newId);
        int affectedRows = equipmentMapper.updateEquipmentId(oldId, newId);
        boolean result = affectedRows > 0;
        if (result) {
            logger.info("Equipment ID updated successfully from {} to {}", oldId, newId);
        } else {
            logger.warn("Failed to update equipment ID from {} to {}", oldId, newId);
        }
        return result;
    }
}
