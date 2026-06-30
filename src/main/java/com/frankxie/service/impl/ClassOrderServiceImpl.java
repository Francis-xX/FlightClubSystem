package com.frankxie.service.impl;

import com.frankxie.mapper.ClassOrderMapper;
import com.frankxie.pojo.ClassOrder;
import com.frankxie.service.ClassOrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.List;

/**
 * 课程报名服务实现类
 * 处理会员课程报名、取消、状态更新等业务逻辑
 */
@Service
public class ClassOrderServiceImpl implements ClassOrderService {

    private static final Logger logger = LoggerFactory.getLogger(ClassOrderServiceImpl.class);

    @Autowired
    private ClassOrderMapper classOrderMapper;

    /**
     * Retrieves all class orders.
     *
     * @return a list of all ClassOrder entities
     */
    @Override
    public List<ClassOrder> findAll() {
        logger.info("Retrieving all class orders");
        return classOrderMapper.findAll();
    }

    /**
     * Inserts a new class order.
     *
     * @param classOrder the ClassOrder object to insert
     * @return true if the insertion is successful, false otherwise
     * @throws IllegalArgumentException if the input ClassOrder object is null
     */
    @Override
    public Boolean insertClassOrder(ClassOrder classOrder) {
        Assert.notNull(classOrder, "ClassOrder object cannot be null");
        logger.info("Inserting new class order for member account: {}", classOrder.getMemberAccount());
        int affectedRows = classOrderMapper.insertClassOrder(classOrder);
        boolean result = affectedRows > 0;
        if (result) {
            logger.info("Class order inserted successfully for member account: {}", classOrder.getMemberAccount());
        } else {
            logger.warn("Failed to insert class order for member account: {}", classOrder.getMemberAccount());
        }
        return result;
    }

    /**
     * Retrieves class orders by member account.
     *
     * @param memberAccount the member account to query
     * @return a list of ClassOrder entities associated with the member account
     * @throws IllegalArgumentException if the member account is null
     */
    @Override
    public List<ClassOrder> selectClassOrderByMemberAccount(String memberAccount) {
        Assert.notNull(memberAccount, "Member account cannot be null");
        logger.info("Retrieving class orders for member account: {}", memberAccount);
        return classOrderMapper.selectClassOrderByMemberAccount(memberAccount);
    }

    /**
     * Deletes a class order by its ID.
     *
     * @param classOrderId the ID of the class order to delete
     * @return true if the deletion is successful, false otherwise
     * @throws IllegalArgumentException if the class order ID is null
     */
    @Override
    public Boolean deleteByClassOrderId(Integer classOrderId) {
        Assert.notNull(classOrderId, "Class order ID cannot be null");
        logger.info("Deleting class order with ID: {}", classOrderId);
        int affectedRows = classOrderMapper.deleteByClassOrderId(classOrderId);
        boolean result = affectedRows > 0;
        if (result) {
            logger.info("Class order deleted successfully with ID: {}", classOrderId);
        } else {
            logger.warn("Failed to delete class order with ID: {}", classOrderId);
        }
        return result;
    }

    /**
     * Retrieves a class order by class ID and member account.
     *
     * @param classId       the ID of the class
     * @param memberAccount the member account to query
     * @return the ClassOrder entity if found, null otherwise
     * @throws IllegalArgumentException if class ID or member account is null
     */
    @Override
    public ClassOrder selectMemberByClassIdAndMemberAccount(Integer classId, String memberAccount) {
        Assert.notNull(classId, "Class ID cannot be null");
        Assert.notNull(memberAccount, "Member account cannot be null");
        logger.info("Retrieving class order for class ID: {} and member account: {}", classId, memberAccount);
        return classOrderMapper.selectMemberByClassIdAndMemberAccount(classId, memberAccount);
    }

    /**
     * Retrieves a list of class orders by class ID.
     *
     * @param classId the ID of the class to query
     * @return a list of ClassOrder entities associated with the class ID
     * @throws IllegalArgumentException if class ID is null
     */
    @Override
    public List<ClassOrder> selectMemberOrderList(Integer classId) {
        Assert.notNull(classId, "Class ID cannot be null");
        logger.info("Retrieving member order list for class ID: {}", classId);
        return classOrderMapper.selectMemberOrderList(classId);
    }

    /**
     * Retrieves a class order by its ID.
     *
     * @param classOrderId the ID of the class order to retrieve
     * @return the ClassOrder entity if found, null otherwise
     * @throws IllegalArgumentException if the class order ID is null
     */
    @Override
    public ClassOrder selectByClassOrderId(Integer classOrderId) {
        Assert.notNull(classOrderId, "Class order ID cannot be null");
        logger.info("Retrieving class order with ID: {}", classOrderId);
        return classOrderMapper.selectByClassOrderId(classOrderId);
    }

    /**
     * Updates the status of a class order.
     *
     * @param classOrder the ClassOrder object with updated status
     * @return true if the update is successful, false otherwise
     */
    @Override
    public Boolean updateStatus(ClassOrder classOrder) {
        Assert.notNull(classOrder, "ClassOrder object cannot be null");
        Assert.notNull(classOrder.getOrderId(), "Order ID cannot be null");
        logger.info("Updating status for class order ID: {}", classOrder.getOrderId());
        int affectedRows = classOrderMapper.updateStatus(classOrder);
        boolean result = affectedRows > 0;
        if (result) {
            logger.info("Class order status updated successfully for ID: {}", classOrder.getOrderId());
        } else {
            logger.warn("Failed to update class order status for ID: {}", classOrder.getOrderId());
        }
        return result;
    }

    @Override
    public List<ClassOrder> selectClassOrdersWithReviewByMemberAccount(String memberAccount) {
        Assert.notNull(memberAccount, "Member account cannot be null");
        logger.info("Retrieving class orders with review status for member account: {}", memberAccount);
        return classOrderMapper.selectClassOrdersWithReviewByMemberAccount(memberAccount);
    }
}
