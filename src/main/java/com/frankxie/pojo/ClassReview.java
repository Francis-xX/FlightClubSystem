package com.frankxie.pojo;

import java.util.Date;

/**
 * 课程评价实体类
 *
 * 会员完成一节课后，可以对这次课程体验进行评价。
 * 这个功能对健身房运营非常重要——通过评价数据，管理员可以了解：
 * - 哪些课程最受欢迎，哪些需要改进
 * - 哪位教练教得好，哪位需要培训
 * - 会员的真实感受和建议
 *
 * 评价包含两部分：
 * 1. 评分（rating）：1-5分的打分，方便做量化统计
 * 2. 文字评价（reviewContent）：具体的反馈和建议
 *
 * 每条评价都关联了一个课程订单（orderId），确保只有真正上过课的会员才能评价，
 * 而且一个订单只能评价一次，防止刷评。
 *
 * className、classTime、memberName 这些是通过关联查询填充的冗余字段，
 * 方便管理员在查看评价列表时直接看到相关信息，不用再跳转去查。
 */
public class ClassReview {

    // 评价ID，主键自增
    private Integer reviewId;
    // 关联的课程订单ID，确保评价和实际上课记录挂钩
    private Integer orderId;
    // 课程ID
    private Integer classId;
    // 评价人的会员账号
    private String memberAccount;
    // 被评价的教练姓名
    private String coachName;
    // 评分：1-5分，5分最高。前端通常用星星图标来展示
    private Integer rating;
    // 文字评价内容，会员写的具体反馈
    private String reviewContent;
    // 评价创建时间
    private Date createdAt;

    // ===== 通过关联查询填充的展示字段 =====
    // 课程名称
    private String className;
    // 上课时间
    private String classTime;
    // 评价人的会员姓名
    private String memberName;

    // ==================== Getter / Setter ====================

    public Integer getReviewId() {
        return reviewId;
    }

    public void setReviewId(Integer reviewId) {
        this.reviewId = reviewId;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public Integer getClassId() {
        return classId;
    }

    public void setClassId(Integer classId) {
        this.classId = classId;
    }

    public String getMemberAccount() {
        return memberAccount;
    }

    public void setMemberAccount(String memberAccount) {
        this.memberAccount = memberAccount;
    }

    public String getCoachName() {
        return coachName;
    }

    public void setCoachName(String coachName) {
        this.coachName = coachName;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getReviewContent() {
        return reviewContent;
    }

    public void setReviewContent(String reviewContent) {
        this.reviewContent = reviewContent;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getClassTime() {
        return classTime;
    }

    public void setClassTime(String classTime) {
        this.classTime = classTime;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }
}
