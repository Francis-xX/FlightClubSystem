package com.frankxie.pojo;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 教练资质认证实体类
 *
 * 健身行业对教练的专业资质有严格要求，持证上岗是基本操作。
 * 这个类管理的就是教练们的各种资质证书信息——健身教练证、瑜伽教练证、普拉提证等。
 *
 * 一个教练可以拥有多个资质证书，每个证书都有自己的有效期。
 * 系统会跟踪证书的到期状态，快到期时提醒管理员和教练本人及时续证。
 *
 * 资质审核流程：
 * 1. 管理员录入教练的证书信息 → reviewStatus = "待审核"
 * 2. 上级管理员审核 → reviewStatus = "已通过" 或 "已拒绝"
 * 3. 审核通过后，教练在课程列表中就会显示资质标识，增加会员信任
 *
 * daysRemaining 和 expiryStatus 是计算字段，不存在数据库中：
 * - daysRemaining：距离到期还有多少天（负数表示已过期）
 * - expiryStatus：到期状态描述，如"正常"、"即将到期"、"已过期"
 */
public class CoachCertification {

    // 资质认证ID，主键自增
    private Integer certificationId;
    // 所属教练的工号
    private Integer employeeAccount;
    // 教练姓名（关联查询填充，方便展示）
    private String employeeName;
    // 教练岗位（关联查询填充）
    private String staff;
    // 证书名称，如"中国健美协会健身教练证"
    private String certificationName;
    // 证书类型：健身教练证、瑜伽教练证、普拉提教练证、营养师证等
    private String certificationType;
    // 证书编号，唯一标识一本证书
    private String certificationNumber;
    // 证书颁发日期
    private LocalDate issueDate;
    // 证书到期日期，系统会监控这个字段做到期提醒
    private LocalDate expiryDate;
    // 颁发机构，如"中国健美协会"、"国家体育总局"
    private String issuingOrganization;
    // 证书扫描件/照片的存储路径，用于核实真伪
    private String certificateUrl;
    // 教练等级：初级/中级/高级，影响能带的课程类型和私教定价
    private String coachLevel;
    // 审核状态：待审核/已通过/已拒绝
    private String reviewStatus;
    // 审核人的管理员账号
    private String reviewerAccount;
    // 审核时间
    private LocalDateTime reviewTime;
    // 审核备注，通过/拒绝的原因说明
    private String reviewRemarks;

    // ===== 计算字段，不存在数据库中，由业务逻辑填充 =====
    // 距离到期的天数，负数表示已过期
    private Integer daysRemaining;
    // 到期状态描述：正常/即将到期(30天内)/已过期
    private String expiryStatus;

    // 记录创建时间
    private LocalDateTime createdAt;
    // 记录最后更新时间
    private LocalDateTime updatedAt;

    public CoachCertification() {
    }

    /**
     * 新建资质认证时的便捷构造器。
     * 注意：新建时审核状态默认设为"待审核"，需要上级审核通过后才生效。
     */
    public CoachCertification(Integer employeeAccount, String certificationName, String certificationType,
                              String certificationNumber, LocalDate issueDate, LocalDate expiryDate,
                              String issuingOrganization, String certificateUrl, String coachLevel) {
        this.employeeAccount = employeeAccount;
        this.certificationName = certificationName;
        this.certificationType = certificationType;
        this.certificationNumber = certificationNumber;
        this.issueDate = issueDate;
        this.expiryDate = expiryDate;
        this.issuingOrganization = issuingOrganization;
        this.certificateUrl = certificateUrl;
        this.coachLevel = coachLevel;
        this.reviewStatus = "待审核";
    }

    // ==================== Getter / Setter ====================

    public Integer getCertificationId() {
        return certificationId;
    }

    public void setCertificationId(Integer certificationId) {
        this.certificationId = certificationId;
    }

    public Integer getEmployeeAccount() {
        return employeeAccount;
    }

    public void setEmployeeAccount(Integer employeeAccount) {
        this.employeeAccount = employeeAccount;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getStaff() {
        return staff;
    }

    public void setStaff(String staff) {
        this.staff = staff;
    }

    public String getCertificationName() {
        return certificationName;
    }

    public void setCertificationName(String certificationName) {
        this.certificationName = certificationName;
    }

    public String getCertificationType() {
        return certificationType;
    }

    public void setCertificationType(String certificationType) {
        this.certificationType = certificationType;
    }

    public String getCertificationNumber() {
        return certificationNumber;
    }

    public void setCertificationNumber(String certificationNumber) {
        this.certificationNumber = certificationNumber;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getIssuingOrganization() {
        return issuingOrganization;
    }

    public void setIssuingOrganization(String issuingOrganization) {
        this.issuingOrganization = issuingOrganization;
    }

    public String getCertificateUrl() {
        return certificateUrl;
    }

    public void setCertificateUrl(String certificateUrl) {
        this.certificateUrl = certificateUrl;
    }

    public String getCoachLevel() {
        return coachLevel;
    }

    public void setCoachLevel(String coachLevel) {
        this.coachLevel = coachLevel;
    }

    public String getReviewStatus() {
        return reviewStatus;
    }

    public void setReviewStatus(String reviewStatus) {
        this.reviewStatus = reviewStatus;
    }

    public String getReviewerAccount() {
        return reviewerAccount;
    }

    public void setReviewerAccount(String reviewerAccount) {
        this.reviewerAccount = reviewerAccount;
    }

    public LocalDateTime getReviewTime() {
        return reviewTime;
    }

    public void setReviewTime(LocalDateTime reviewTime) {
        this.reviewTime = reviewTime;
    }

    public String getReviewRemarks() {
        return reviewRemarks;
    }

    public void setReviewRemarks(String reviewRemarks) {
        this.reviewRemarks = reviewRemarks;
    }

    public Integer getDaysRemaining() {
        return daysRemaining;
    }

    public void setDaysRemaining(Integer daysRemaining) {
        this.daysRemaining = daysRemaining;
    }

    public String getExpiryStatus() {
        return expiryStatus;
    }

    public void setExpiryStatus(String expiryStatus) {
        this.expiryStatus = expiryStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "CoachCertification{" +
                "certificationId=" + certificationId +
                ", employeeAccount=" + employeeAccount +
                ", employeeName='" + employeeName + '\'' +
                ", staff='" + staff + '\'' +
                ", certificationName='" + certificationName + '\'' +
                ", certificationType='" + certificationType + '\'' +
                ", certificationNumber='" + certificationNumber + '\'' +
                ", issueDate=" + issueDate +
                ", expiryDate=" + expiryDate +
                ", issuingOrganization='" + issuingOrganization + '\'' +
                ", certificateUrl='" + certificateUrl + '\'' +
                ", coachLevel='" + coachLevel + '\'' +
                ", reviewStatus='" + reviewStatus + '\'' +
                ", reviewerAccount='" + reviewerAccount + '\'' +
                ", reviewTime=" + reviewTime +
                ", reviewRemarks='" + reviewRemarks + '\'' +
                ", daysRemaining=" + daysRemaining +
                ", expiryStatus='" + expiryStatus + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
