package com.frankxie.pojo;

import java.util.Date;

/**
 * 私教预约实体类
 *
 * 除了团体课程，健身房还提供一对一的私人教练服务。
 * 会员可以预约自己喜欢的教练，在约定的时间进行专属训练指导。
 * 这个类就是管理这些私教预约记录的。
 *
 * 私教预约的流程是：
 * 1. 会员在前端选择教练、日期、时间段，提交预约申请
 * 2. 系统创建一条预约记录，status = "待确认"
 * 3. 教练或管理员确认预约 → status = "已确认"
 * 4. 到了约定时间，完成训练 → status = "已完成"
 * 5. 会员也可以取消预约 → status = "已取消"
 *
 * memberName、coachName 等字段是通过关联查询填充的，
 * 这样前端展示预约列表时不用再额外请求会员和教练的详细信息。
 */
public class PersonalTrainingAppointment {

    // 预约ID，主键自增
    private Integer appointmentId;
    // 预约会员的账号
    private String memberAccount;
    // 预约的教练工号
    private Integer coachAccount;
    // 预约日期，格式 yyyy-MM-dd
    private String appointmentDate;
    // 开始时间，格式 HH:mm
    private String startTime;
    // 结束时间，格式 HH:mm
    private String endTime;
    // 预约状态：待确认/已确认/已完成/已取消
    private String status;
    // 备注信息，会员可以说明训练目标、身体状况等
    private String remarks;
    // 记录创建时间
    private Date createdAt;
    // 记录最后更新时间
    private Date updatedAt;

    // ===== 通过关联查询填充的展示字段 =====
    // 会员姓名
    private String memberName;
    // 教练姓名
    private String coachName;
    // 教练联系电话，方便会员联系
    private String coachPhone;
    // 教练岗位/专长
    private String coachPosition;

    // ==================== Getter / Setter ====================

    public Integer getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Integer appointmentId) {
        this.appointmentId = appointmentId;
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
        this.memberAccount = memberAccount != null ? String.valueOf(memberAccount) : null;
    }

    public Integer getCoachAccount() {
        return coachAccount;
    }

    public void setCoachAccount(Integer coachAccount) {
        this.coachAccount = coachAccount;
    }

    public String getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(String appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public String getCoachName() {
        return coachName;
    }

    public void setCoachName(String coachName) {
        this.coachName = coachName;
    }

    public String getCoachPhone() {
        return coachPhone;
    }

    public void setCoachPhone(String coachPhone) {
        this.coachPhone = coachPhone;
    }

    public String getCoachPosition() {
        return coachPosition;
    }

    public void setCoachPosition(String coachPosition) {
        this.coachPosition = coachPosition;
    }
}
