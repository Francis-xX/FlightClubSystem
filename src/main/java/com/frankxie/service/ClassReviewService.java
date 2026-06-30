package com.frankxie.service;

import com.frankxie.pojo.ClassReview;

import java.util.List;
import java.util.Map;

/**
 * 课程评价服务接口
 * 提供课程评价的新增、查询，以及教练评分排行和低分预警统计
 */
public interface ClassReviewService {

    /** 新增课程评价 */
    boolean addReview(ClassReview classReview);

    /** 根据订单ID查询评价 */
    ClassReview findByOrderId(Integer orderId);

    /** 查询某个会员的所有评价 */
    List<ClassReview> findByMemberAccount(String memberAccount);

    /** 获取教练评分排行榜 */
    List<Map<String, Object>> getCoachRanking();

    /** 获取低分预警列表 */
    List<Map<String, Object>> getLowScoreAlerts(Integer threshold);
}
