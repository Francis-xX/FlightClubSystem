package com.frankxie.pojo;

import com.frankxie.annotation.Sensitive;
import com.frankxie.annotation.SensitiveType;

import java.util.Date;

/**
 * 会员实体类
 * - 基本信息：姓名、性别、年龄、身高、体重等
 * - 联系方式：手机号、邮箱（这些是敏感信息，我用 @Sensitive 注解标记了）
 * - 会员卡信息：卡类型、开始日期、到期日期
 *
 * 会员通过 memberAccount（会员账号）登录系统，可以查看自己的信息、报名课程、
 * 查看健身记录等。这个账号是唯一标识，不能重复。
 *
 * 关于敏感数据脱敏：
 * 我在 memberPhone 和 email 字段上加了 @Sensitive 注解，
 * 这样当会员信息被序列化成 JSON 返回给前端时，这些字段会被自动打码处理，
 * 比如手机号显示成 138****5678，保护会员隐私。
 */
public class Member {

    // 会员账号，作为主键和登录凭证。我把它设计成 String 类型是为了兼容各种格式的账号
    private String memberAccount;
    // 登录密码，存储的是加密后的密文
    private String memberPassword;
    // 会员姓名，用于展示和称呼
    private String memberName;
    // 性别：男/女
    private String memberGender;
    // 年龄，用于健身计划推荐时参考
    private Integer memberAge;
    // 身高（厘米），用于计算 BMI 等健身指标
    private Double memberHeight;
    // 体重（公斤），同样用于健身数据分析
    private Double memberWeight;
    // 手机号，标记为敏感字段，JSON 输出时自动脱敏
    @Sensitive(SensitiveType.PHONE)
    private String memberPhone;
    // 邮箱，同样是敏感字段
    @Sensitive(SensitiveType.EMAIL)
    private String email;
    // 会员卡类型：月卡、季卡、年卡等
    private String cardClass;
    // 会员卡生效日期
    private Date cardBeginDate;
    // 会员卡到期日期，系统会定期检查这个字段，在快到期时发送提醒通知
    private Date cardExpireDate;

    /**
     * 默认构造函数
     */
    public Member() {
    }

    // ==================== Getter / Setter ====================

    public String getMemberAccount() {
        return memberAccount;
    }

    public void setMemberAccount(String memberAccount) {
        this.memberAccount = memberAccount;
    }

    /**
     * 兼容旧代码的 Integer 版本 setter。
     * 系统早期版本可能把账号设计成了整数类型，为了向后兼容保留这个方法。
     */
    public void setMemberAccount(Integer memberAccount) {
        this.memberAccount = memberAccount != null ? String.valueOf(memberAccount) : null;
    }

    public String getMemberPassword() {
        return memberPassword;
    }

    public void setMemberPassword(String memberPassword) {
        this.memberPassword = memberPassword;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public String getMemberGender() {
        return memberGender;
    }

    public void setMemberGender(String memberGender) {
        this.memberGender = memberGender;
    }

    public Integer getMemberAge() {
        return memberAge;
    }

    public void setMemberAge(Integer memberAge) {
        this.memberAge = memberAge;
    }

    public Double getMemberHeight() {
        return memberHeight;
    }

    public void setMemberHeight(Double memberHeight) {
        this.memberHeight = memberHeight;
    }

    public Double getMemberWeight() {
        return memberWeight;
    }

    public void setMemberWeight(Double memberWeight) {
        this.memberWeight = memberWeight;
    }

    public String getMemberPhone() {
        return memberPhone;
    }

    public void setMemberPhone(String memberPhone) {
        this.memberPhone = memberPhone;
    }

    /**
     * 兼容旧代码的 Long 版本 setter
     */
    public void setMemberPhone(Long memberPhone) {
        this.memberPhone = memberPhone != null ? String.valueOf(memberPhone) : null;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCardClass() {
        return cardClass;
    }

    public void setCardClass(String cardClass) {
        this.cardClass = cardClass;
    }

    /**
     * 兼容旧代码的 Integer 版本 setter
     */
    public void setCardClass(Integer cardClass) {
        this.cardClass = cardClass != null ? String.valueOf(cardClass) : null;
    }

    public Date getCardBeginDate() {
        return cardBeginDate;
    }

    public void setCardBeginDate(Date cardBeginDate) {
        this.cardBeginDate = cardBeginDate;
    }

    public Date getCardExpireDate() {
        return cardExpireDate;
    }

    public void setCardExpireDate(Date cardExpireDate) {
        this.cardExpireDate = cardExpireDate;
    }

    /**
     * 兼容旧代码的 cardTime getter，现在已弃用
     */
    @Deprecated
    public String getCardTime() {
        return cardBeginDate != null ? cardBeginDate.toString() : null;
    }

    /**
     * 兼容旧代码的 cardTime setter，现在已弃用
     */
    @Deprecated
    public void setCardTime(String cardTime) {
        // 保留兼容性，但不做实际处理
    }

    /**
     * toString 方法中密码字段用 [PROTECTED] 替代，防止日志泄露
     */
    @Override
    public String toString() {
        return "Member{" +
                "memberAccount='" + memberAccount + '\'' +
                ", memberPassword='[PROTECTED]'" +
                ", memberName='" + memberName + '\'' +
                ", memberGender='" + memberGender + '\'' +
                ", memberAge=" + memberAge +
                ", memberHeight=" + memberHeight +
                ", memberWeight=" + memberWeight +
                ", memberPhone='" + memberPhone + '\'' +
                ", email='" + email + '\'' +
                ", cardClass='" + cardClass + '\'' +
                ", cardBeginDate=" + cardBeginDate +
                ", cardExpireDate=" + cardExpireDate +
                '}';
    }
}
