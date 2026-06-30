package com.frankxie.pojo;

import java.util.Date;

/**
 * 会员充值记录实体类
 * 记录会员的每次充值/续费操作，包括充值金额、类型、支付方式及到期日期变化
 */
public class Recharge {

    private Integer rechargeId;          // 充值记录ID
    private String memberAccount;        // 会员账号
    private Double rechargeAmount;       // 充值金额
    private String rechargeType;         // 充值类型：月卡/季卡/年卡
    private Integer rechargeDuration;    // 充值时长（天）
    private Date rechargeDate;           // 充值日期
    private String paymentMethod;        // 支付方式：现金/微信/支付宝
    private String paymentStatus;        // 支付状态
    private Date oldExpireDate;          // 充值前的到期日期
    private Date newExpireDate;          // 充值后的新到期日期
    private String remark;               // 备注
    private Date createdAt;
    private Date updatedAt;

    public Recharge() {
    }

    public Recharge(String memberAccount, Double rechargeAmount, String rechargeType, 
                    Integer rechargeDuration, String paymentMethod, Date oldExpireDate, Date newExpireDate) {
        this.memberAccount = memberAccount;
        this.rechargeAmount = rechargeAmount;
        this.rechargeType = rechargeType;
        this.rechargeDuration = rechargeDuration;
        this.paymentMethod = paymentMethod;
        this.oldExpireDate = oldExpireDate;
        this.newExpireDate = newExpireDate;
        this.paymentStatus = "已到账";
    }

    public Integer getRechargeId() { return rechargeId; }
    public void setRechargeId(Integer rechargeId) { this.rechargeId = rechargeId; }

    public String getMemberAccount() { return memberAccount; }
    public void setMemberAccount(String memberAccount) { this.memberAccount = memberAccount; }

    public Double getRechargeAmount() { return rechargeAmount; }
    public void setRechargeAmount(Double rechargeAmount) { this.rechargeAmount = rechargeAmount; }

    public String getRechargeType() { return rechargeType; }
    public void setRechargeType(String rechargeType) { this.rechargeType = rechargeType; }

    public Integer getRechargeDuration() { return rechargeDuration; }
    public void setRechargeDuration(Integer rechargeDuration) { this.rechargeDuration = rechargeDuration; }

    public Date getRechargeDate() { return rechargeDate; }
    public void setRechargeDate(Date rechargeDate) { this.rechargeDate = rechargeDate; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public Date getOldExpireDate() { return oldExpireDate; }
    public void setOldExpireDate(Date oldExpireDate) { this.oldExpireDate = oldExpireDate; }

    public Date getNewExpireDate() { return newExpireDate; }
    public void setNewExpireDate(Date newExpireDate) { this.newExpireDate = newExpireDate; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "Recharge{" +
                "rechargeId=" + rechargeId +
                ", memberAccount='" + memberAccount + '\'' +
                ", rechargeAmount=" + rechargeAmount +
                ", rechargeType='" + rechargeType + '\'' +
                ", rechargeDuration=" + rechargeDuration +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", paymentStatus='" + paymentStatus + '\'' +
                '}';
    }
}
