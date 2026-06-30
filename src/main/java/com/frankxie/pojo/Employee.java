package com.frankxie.pojo;

import com.frankxie.annotation.Sensitive;
import com.frankxie.annotation.SensitiveType;

/**
 * 员工/教练实体类
 *
 * 在我们的业务场景里，教练是最核心的员工角色——会员报课时会看教练是谁，
 * 私教预约也需要指定教练。所以除了基本信息外，我还加入了教练资质相关的字段。
 *
 * 关于教练资质认证：
 * 为了让会员对教练的专业能力有信心，系统支持教练资质证书管理。
 * 这里的 approvedCertificationCount、highestCertifiedLevel 等字段
 * 不是直接存在 employee 表里的，而是通过关联查询 coach_certification 表计算出来的。
 * 我把它们放在实体类里是为了方便前端一次性拿到所有需要展示的信息。
 *
 * employeeAccount 是员工的唯一编号，类似工号，用 Integer 类型足够了。
 */
public class Employee {

    // 员工工号，主键，也是登录账号
    private Integer employeeAccount;
    // 登录密码
    private String employeePassword;
    // 员工姓名
    private String employeeName;
    // 性别
    private String employeeGender;
    // 年龄
    private Integer employeeAge;
    // 联系电话，标记为敏感字段防止泄露
    @Sensitive(SensitiveType.PHONE)
    private String employeePhone;
    // 岗位/职位：教练、前台、保洁、经理等
    private String staff;
    // 月薪（元）
    private Double salary;
    // 入职时间
    private String entryTime;
    // 备注信息，可以记录一些特殊说明
    private String employeeMessage;

    // ===== 以下字段不是数据库表的直接字段，而是通过关联查询填充的 =====

    // 该教练已通过审核的资质证书数量
    private Integer approvedCertificationCount;
    // 该教练的最高认证等级（初级/中级/高级）
    private String highestCertifiedLevel;
    // 资质展示文本，用于前端直接显示，比如"高级教练(3项认证)"
    private String certificationDisplay;
    // 是否持有有效资质证书（至少有一个通过审核的证书就算）
    private Boolean certified;

    public Employee() {
    }

    /**
     * 全参构造器（不含关联查询字段），创建基本的员工信息时使用
     */
    public Employee(Integer employeeAccount, String employeePassword, String employeeName, String employeeGender,
            Integer employeeAge, String employeePhone, String staff, Double salary,
            String entryTime, String employeeMessage) {
        this.employeeAccount = employeeAccount;
        this.employeePassword = employeePassword;
        this.employeeName = employeeName;
        this.employeeGender = employeeGender;
        this.employeeAge = employeeAge;
        this.employeePhone = employeePhone;
        this.staff = staff;
        this.salary = salary;
        this.entryTime = entryTime;
        this.employeeMessage = employeeMessage;
    }

    // ==================== Getter / Setter ====================

    public Integer getEmployeeAccount() {
        return employeeAccount;
    }

    public void setEmployeeAccount(Integer employeeAccount) {
        this.employeeAccount = employeeAccount;
    }

    public String getEmployeePassword() {
        return employeePassword;
    }

    public void setEmployeePassword(String employeePassword) {
        this.employeePassword = employeePassword;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getEmployeeGender() {
        return employeeGender;
    }

    public void setEmployeeGender(String employeeGender) {
        this.employeeGender = employeeGender;
    }

    public Integer getEmployeeAge() {
        return employeeAge;
    }

    public void setEmployeeAge(Integer employeeAge) {
        this.employeeAge = employeeAge;
    }

    public String getEmployeePhone() {
        return employeePhone;
    }

    public void setEmployeePhone(String employeePhone) {
        this.employeePhone = employeePhone;
    }

    public String getStaff() {
        return staff;
    }

    public void setStaff(String staff) {
        this.staff = staff;
    }

    public Double getSalary() {
        return salary;
    }

    public void setSalary(Double salary) {
        this.salary = salary;
    }

    public String getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(String entryTime) {
        this.entryTime = entryTime;
    }

    public String getEmployeeMessage() {
        return employeeMessage;
    }

    public void setEmployeeMessage(String employeeMessage) {
        this.employeeMessage = employeeMessage;
    }

    public Integer getApprovedCertificationCount() {
        return approvedCertificationCount;
    }

    public void setApprovedCertificationCount(Integer approvedCertificationCount) {
        this.approvedCertificationCount = approvedCertificationCount;
    }

    public String getHighestCertifiedLevel() {
        return highestCertifiedLevel;
    }

    public void setHighestCertifiedLevel(String highestCertifiedLevel) {
        this.highestCertifiedLevel = highestCertifiedLevel;
    }

    public String getCertificationDisplay() {
        return certificationDisplay;
    }

    public void setCertificationDisplay(String certificationDisplay) {
        this.certificationDisplay = certificationDisplay;
    }

    public Boolean getCertified() {
        return certified;
    }

    public void setCertified(Boolean certified) {
        this.certified = certified;
    }

    @Override
    public String toString() {
        return "Employee{" +
                "employeeAccount=" + employeeAccount +
                ", employeePassword='" + employeePassword + '\'' +
                ", employeeName='" + employeeName + '\'' +
                ", employeeGender='" + employeeGender + '\'' +
                ", employeeAge=" + employeeAge +
                ", employeePhone='" + employeePhone + '\'' +
                ", staff='" + staff + '\'' +
                ", salary=" + salary +
                ", entryTime='" + entryTime + '\'' +
                ", employeeMessage='" + employeeMessage + '\'' +
                ", approvedCertificationCount=" + approvedCertificationCount +
                ", highestCertifiedLevel='" + highestCertifiedLevel + '\'' +
                ", certificationDisplay='" + certificationDisplay + '\'' +
                ", certified=" + certified +
                '}';
    }
}
