package com.frankxie.service.impl;

import com.frankxie.mapper.ClassTableMapper;
import com.frankxie.pojo.ClassTable;
import com.frankxie.service.ClassTableService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.List;

/**
 * 课程服务实现类
 * 处理课程的增删改查、课程ID变更以及关联报名记录的级联操作
 */
@Service
public class ClassTableServiceImpl implements ClassTableService {

    private static final Logger logger = LoggerFactory.getLogger(ClassTableServiceImpl.class);

    @Autowired
    private ClassTableMapper classTableMapper;

    /**
     * Retrieves all class tables.
     *
     * @return a list of all ClassTable entities
     */
    @Override
    public List<ClassTable> findAll() {
        logger.info("Retrieving all class tables");
        return classTableMapper.findAll();
    }

    @Override
    public Boolean updateClass(ClassTable classTable) {
        return classTableMapper.updateClass(classTable) > 0;
    }

    /**
     * Deletes a class by its ID.
     *
     * @param classId the ID of the class to delete
     * @return true if the deletion is successful, false otherwise
     * @throws IllegalArgumentException if the class ID is null
     */
    @Override
    public Boolean deleteClassByClassId(Integer classId) {
        Assert.notNull(classId, "Class ID cannot be null");
        logger.info("Deleting class with ID: {}", classId);
        int affectedRows = classTableMapper.deleteClassByClassId(classId);
        boolean result = affectedRows > 0;
        if (result) {
            logger.info("Class deleted successfully with ID: {}", classId);
        } else {
            logger.warn("Failed to delete class with ID: {}", classId);
        }
        return result;
    }

    /**
     * Inserts a new class.
     *
     * @param classTable the ClassTable object to insert
     * @return true if the insertion is successful, false otherwise
     * @throws IllegalArgumentException if the input ClassTable object is null
     */
    @Override
    public Boolean insertClass(ClassTable classTable) {
        Assert.notNull(classTable, "ClassTable object cannot be null");
        logger.info("Inserting new class: {}", classTable.getClassName());
        int affectedRows = classTableMapper.insertClass(classTable);
        boolean result = affectedRows > 0;
        if (result) {
            logger.info("Class inserted successfully: {}", classTable.getClassName());
        } else {
            logger.warn("Failed to insert class: {}", classTable.getClassName());
        }
        return result;
    }

    /**
     * Retrieves a class by its ID.
     *
     * @param classId the ID of the class to query
     * @return the ClassTable entity if found, null otherwise
     * @throws IllegalArgumentException if the class ID is null
     */
    @Override
    public ClassTable selectByClassId(Integer classId) {
        Assert.notNull(classId, "Class ID cannot be null");
        logger.info("Retrieving class with ID: {}", classId);
        return classTableMapper.selectByClassId(classId);
    }

    /**
     * Deletes orders associated with a class ID.
     *
     * @param classId the ID of the class whose orders are to be deleted
     * @return true if the deletion is successful, false otherwise
     * @throws IllegalArgumentException if the class ID is null
     */
    @Override
    public Boolean deleteOrderByClassId(Integer classId) {
        Assert.notNull(classId, "Class ID cannot be null");
        logger.info("Deleting orders for class with ID: {}", classId);
        int affectedRows = classTableMapper.deleteOrderByClassId(classId);
        boolean result = affectedRows > 0;
        if (result) {
            logger.info("Orders deleted successfully for class ID: {}", classId);
        } else {
            logger.warn("Failed to delete orders for class ID: {}", classId);
        }
        return result;
    }

    /**
     * Updates class ID (primary key).
     *
     * @param oldId the current class ID
     * @param newId the new class ID
     * @return true if the update is successful, false otherwise
     * @throws IllegalArgumentException if either ID is null
     */
    @Override
    public Boolean updateClassId(Integer oldId, Integer newId) {
        Assert.notNull(oldId, "Old class ID cannot be null");
        Assert.notNull(newId, "New class ID cannot be null");
        logger.info("Updating class ID from {} to {}", oldId, newId);

        // 先更新class_order表中的外键引用
        classTableMapper.updateClassOrderClassId(oldId, newId);

        // 再更新class_table表中的主键
        int affectedRows = classTableMapper.updateClassId(oldId, newId);
        boolean result = affectedRows > 0;
        if (result) {
            logger.info("Class ID updated successfully from {} to {}", oldId, newId);
        } else {
            logger.warn("Failed to update class ID from {} to {}", oldId, newId);
        }
        return result;
    }
}
