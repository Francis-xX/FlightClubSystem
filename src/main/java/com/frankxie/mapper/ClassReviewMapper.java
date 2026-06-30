package com.frankxie.mapper;

import com.frankxie.pojo.ClassReview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 课程评价 Mapper 接口
 * 负责课程评价的新增、查询，以及教练评分排行榜和低分预警的统计查询
 */
@Mapper
public interface ClassReviewMapper {

    /** 新增课程评价 */
    int insert(ClassReview classReview);

    /** 根据订单ID查询评价（每个订单只能评价一次） */
    ClassReview selectByOrderId(Integer orderId);

    /** 查询某个会员的所有评价 */
    List<ClassReview> selectByMemberAccount(String memberAccount);

    /** 教练评分排行榜统计 */
    List<Map<String, Object>> selectCoachRanking();

    /** 低分预警：查询平均分低于指定阈值的教练/课程 */
    List<Map<String, Object>> selectLowScoreAlerts(@Param("threshold") Integer threshold);
}
