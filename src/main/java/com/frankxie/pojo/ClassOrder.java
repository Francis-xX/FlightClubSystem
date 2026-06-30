package com.frankxie.pojo;

import java.util.Date;

/**
 * 课程报名订单实体类
 *
 * 当会员想要参加某门课程时，就会产生一条报名订单记录。
 * 这个类就是用来管理"谁报了什么课"这件事的。
 *
 * 订单状态的流转是这样的：
 * 1. 会员报名成功 → status = "pending"（待上课）
 * 2. 课程结束后 → status = "completed"（已完成），同时记录完成时间
 * 3. 会员取消报名 → status = "cancelled"（已取消）
 *
 * 课程完成后，会员还可以对这次课程体验进行评价（reviewed 字段标记是否已评价）。
 * 这个评价机制能帮助健身房了解教练的教学质量和课程的受欢迎程度。
 *
 * 关于字段设计的一些说明：
 * - orderId 和 classOrderId 是同一个东西，保留两个是为了兼容旧版代码
 * - memberAccount 设计成 String 类型是为了兼容性，但也提供了 Integer 版本的 setter
 * - className、classTeacher、classTime 这些是通过 JOIN 课程表获取的冗余字段，
 *   省得前端每次都要再请求一次课程详情
 */
public class ClassOrder {

    // 订单ID，主键自增（新版字段名）
    private Integer orderId;
    // 订单ID（旧版字段名，为了兼容保留）
    private Integer classOrderId;

    // 报名会员的账号
    private String memberAccount;
    // 报名的课程ID，关联 class_table 表
    private Integer classId;
    // 报名日期
    private String orderDate;

    // 订单状态：pending-待上课, completed-已完成, cancelled-已取消
    private String status;
    // 课程完成的时间点
    private Date completedAt;
    // 是否已评价。课程完成后会员可以打分和写评语
    private Boolean reviewed;

    // ===== 以下字段通过 JOIN class_table 表获取，不是本表的直接字段 =====

    // 课程名称
    private String className;
    // 授课教练
    private String classTeacher;
    // 上课时间段
    private String classTime;

    // ===== 以下是旧版遗留字段，部分功能和上面重复 =====

    // 教练名称（旧版字段）
    private String coach;
    // 会员姓名
    private String memberName;
    // 课程开始日期
    private String classBegin;
    // 下单时间
    private String orderTime;

    public ClassOrder() {
    }

    /**
     * 旧版构造器，创建报名记录时使用
     */
    public ClassOrder(Integer classId, String className, String coach, String memberName, String memberAccount,
            String classBegin) {
        this.classId = classId;
        this.className = className;
        this.coach = coach;
        this.memberName = memberName;
        this.memberAccount = memberAccount;
        this.classBegin = classBegin;
    }

    // ==================== Getter / Setter ====================

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
        this.classOrderId = orderId; // 同步旧字段，保持数据一致
    }

    public Integer getClassOrderId() {
        return classOrderId;
    }

    public void setClassOrderId(Integer classOrderId) {
        this.classOrderId = classOrderId;
    }

    public Integer getClassId() {
        return classId;
    }

    public void setClassId(Integer classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getCoach() {
        return coach;
    }

    public void setCoach(String coach) {
        this.coach = coach;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public String getMemberAccount() {
        return memberAccount;
    }

    public void setMemberAccount(String memberAccount) {
        this.memberAccount = memberAccount;
    }

    /**
     * 兼容旧代码的 Integer 版本 setter
     */
    public void setMemberAccount(Integer memberAccount) {
        this.memberAccount = memberAccount != null ? memberAccount.toString() : null;
    }

    public String getClassBegin() {
        return classBegin;
    }

    public void setClassBegin(String classBegin) {
        this.classBegin = classBegin;
    }

    public String getOrderTime() {
        return orderTime;
    }

    public void setOrderTime(String orderTime) {
        this.orderTime = orderTime;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(String orderDate) {
        this.orderDate = orderDate;
    }

    public String getClassTeacher() {
        return classTeacher;
    }

    public void setClassTeacher(String classTeacher) {
        this.classTeacher = classTeacher;
    }

    public String getClassTime() {
        return classTime;
    }

    public void setClassTime(String classTime) {
        this.classTime = classTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Date completedAt) {
        this.completedAt = completedAt;
    }

    public Boolean getReviewed() {
        return reviewed;
    }

    public void setReviewed(Boolean reviewed) {
        this.reviewed = reviewed;
    }

    @Override
    public String toString() {
        return "ClassOrder{" +
                "classOrderId=" + classOrderId +
                ", classId=" + classId +
                ", className='" + className + '\'' +
                ", coach='" + coach + '\'' +
                ", memberName='" + memberName + '\'' +
                ", memberAccount=" + memberAccount +
                ", classBegin='" + classBegin + '\'' +
                '}';
    }
}
