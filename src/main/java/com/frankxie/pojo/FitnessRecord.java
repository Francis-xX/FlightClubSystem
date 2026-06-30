package com.frankxie.pojo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 会员健身数据记录实体类
 *
 * 这是我为了帮助会员追踪自己健身效果而设计的数据模型。
 * 会员每隔一段时间可以来健身房做一次体测，记录下当前的各项身体指标，
 * 系统会把这些数据存起来，帮助会员看到自己的身体变化趋势。
 *
 * 记录的指标包括：
 * - 体重和体脂率：最基本的健身效果指标
 * - 肌肉量：力量训练效果的直接体现
 * - BMI：身体质量指数，判断体重是否在健康范围
 * - 三围（胸围、腰围、臀围）：身材变化的直观数据
 *
 * 前端会把这些数据绘制成折线图，让会员直观地看到自己的进步。
 * 比如刚办卡时体脂25%，三个月后降到20%，这种可视化的反馈对会员的锻炼积极性帮助很大。
 *
 * 所有数值字段都用 BigDecimal 类型，是因为身体数据需要精确到小数点后一两位，
 * 用 Double 会有浮点精度问题（比如 60.1kg 可能变成 60.09999...）。
 */
public class FitnessRecord {

    // 记录ID，主键自增
    private Integer recordId;
    // 会员账号，标识这条记录属于哪个会员
    private String memberAccount;
    // 测量日期
    private LocalDate recordDate;
    // 体重，单位：千克(kg)
    private BigDecimal weight;
    // 体脂率，单位：百分比(%)。一般男性15-20%为健康，女性20-25%为健康
    private BigDecimal bodyFatRate;
    // 肌肉量，单位：千克(kg)
    private BigDecimal muscleMass;
    // BMI 指数 = 体重(kg) / 身高(m)的平方。18.5-24.9 为正常范围
    private BigDecimal bmi;
    // 胸围，单位：厘米(cm)
    private BigDecimal chestCircumference;
    // 腰围，单位：厘米(cm)。腰围是判断内脏脂肪的重要指标
    private BigDecimal waistCircumference;
    // 臀围，单位：厘米(cm)
    private BigDecimal hipCircumference;
    // 备注，可以记录当天的身体状态、训练感受等
    private String notes;
    // 记录创建时间
    private LocalDateTime createdAt;
    // 记录最后更新时间
    private LocalDateTime updatedAt;

    // 非数据库字段，通过关联查询 member 表获取，方便前端展示
    private String memberName;

    public FitnessRecord() {}

    // ==================== Getter / Setter ====================

    public Integer getRecordId() { return recordId; }
    public void setRecordId(Integer recordId) { this.recordId = recordId; }

    public String getMemberAccount() { return memberAccount; }
    public void setMemberAccount(String memberAccount) { this.memberAccount = memberAccount; }

    public LocalDate getRecordDate() { return recordDate; }
    public void setRecordDate(LocalDate recordDate) { this.recordDate = recordDate; }

    public BigDecimal getWeight() { return weight; }
    public void setWeight(BigDecimal weight) { this.weight = weight; }

    public BigDecimal getBodyFatRate() { return bodyFatRate; }
    public void setBodyFatRate(BigDecimal bodyFatRate) { this.bodyFatRate = bodyFatRate; }

    public BigDecimal getMuscleMass() { return muscleMass; }
    public void setMuscleMass(BigDecimal muscleMass) { this.muscleMass = muscleMass; }

    public BigDecimal getBmi() { return bmi; }
    public void setBmi(BigDecimal bmi) { this.bmi = bmi; }

    public BigDecimal getChestCircumference() { return chestCircumference; }
    public void setChestCircumference(BigDecimal chestCircumference) { this.chestCircumference = chestCircumference; }

    public BigDecimal getWaistCircumference() { return waistCircumference; }
    public void setWaistCircumference(BigDecimal waistCircumference) { this.waistCircumference = waistCircumference; }

    public BigDecimal getHipCircumference() { return hipCircumference; }
    public void setHipCircumference(BigDecimal hipCircumference) { this.hipCircumference = hipCircumference; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }

    @Override
    public String toString() {
        return "FitnessRecord{" +
                "recordId=" + recordId +
                ", memberAccount='" + memberAccount + '\''+
                ", recordDate=" + recordDate +
                ", weight=" + weight +
                ", bodyFatRate=" + bodyFatRate +
                ", bmi=" + bmi +
                '}';
    }
}
