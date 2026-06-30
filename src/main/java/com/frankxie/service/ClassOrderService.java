package com.frankxie.service;

import com.frankxie.pojo.ClassOrder;

import java.util.List;

/**
 * 课程报名服务接口
 * 提供会员报名课程、查询报名记录、取消报名等功能
 */
public interface ClassOrderService {

    /** 查询所有报名记录 */
    List<ClassOrder> findAll();

    /** 新增课程报名 */
    Boolean insertClassOrder(ClassOrder classOrder);

    /** 根据会员账号查询其报名的课程 */
    List<ClassOrder> selectClassOrderByMemberAccount(String memberAccount);

    /** 取消报名（根据报名ID删除） */
    Boolean deleteByClassOrderId(Integer classOrderId);

    /** 检查会员是否已报名指定课程 */
    ClassOrder selectMemberByClassIdAndMemberAccount(Integer classId, String memberAccount);

    /** 根据课程ID查询所有报名该课程的会员 */
    List<ClassOrder> selectMemberOrderList(Integer classId);

    /** 根据报名ID查询报名详情 */
    ClassOrder selectByClassOrderId(Integer classOrderId);

    /** 更新课程订单状态 */
    Boolean updateStatus(ClassOrder classOrder);

    /** 查询会员课程订单（包含评价状态） */
    List<ClassOrder> selectClassOrdersWithReviewByMemberAccount(String memberAccount);

}
