package com.frankxie.pojo;

/**
 * 课程信息实体类
 *
 * 健身房提供各种团体课程——瑜伽、动感单车、有氧操、搏击操等。
 * 每门课程都有自己的上课时间、授课教练、容纳人数等信息，全部在这个类里管理。
 *
 * 关于课程容量管理：
 * - classCapacity：课程最大容纳人数，这是场地和安全考虑的限制
 * - classEnrolled：当前已报名人数，每有会员报名就加1，取消报名就减1
 * 当 classEnrolled >= classCapacity 时，课程就满员了，不能再接受新的报名。
 *
 * 教练资质相关字段（coachCertificationCount 等）不是课程表本身的字段，
 * 而是通过关联查询教练资质表后填充进来的。我这样设计是为了让前端展示课程列表时，
 * 能够同时显示教练的专业资质信息，增加会员对课程的信任度。
 */
public class ClassTable {

    // 课程ID，主键自增
    private Integer classId;
    // 课程名称，如"瑜伽入门"、"动感单车"、"搏击操"
    private String className;
    // 授课教练姓名
    private String classTeacher;
    // 课程开始日期，格式为 yyyy-MM-dd
    private String classBegin;
    // 上课时间段，如"09:00-10:30"、"19:00-20:00"
    private String classTime;
    // 课程最大容纳人数
    private Integer classCapacity;
    // 当前已报名人数
    private Integer classEnrolled;
    // 课程简介/描述
    private String classDescription;
    // 教练名称（冗余字段，和 classTeacher 类似，保留是为了兼容旧代码）
    private String coach;

    // ===== 以下字段通过关联查询教练资质表获取 =====

    // 该课程教练持有的有效资质数量
    private Integer coachCertificationCount;
    // 教练的最高资质等级
    private String coachCertifiedLevel;
    // 教练资质展示文本，前端直接显示
    private String coachCertificationDisplay;
    // 教练是否持有有效资质
    private Boolean coachCertified;

    public ClassTable() {
    }

    public ClassTable(Integer classId, String className, String classTeacher, String classBegin,
            String classTime, Integer classCapacity, Integer classEnrolled,
            String classDescription, String coach) {
        this.classId = classId;
        this.className = className;
        this.classTeacher = classTeacher;
        this.classBegin = classBegin;
        this.classTime = classTime;
        this.classCapacity = classCapacity;
        this.classEnrolled = classEnrolled;
        this.classDescription = classDescription;
        this.coach = coach;
    }

    // ==================== Getter / Setter ====================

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

    public String getClassTeacher() {
        return classTeacher;
    }

    public void setClassTeacher(String classTeacher) {
        this.classTeacher = classTeacher;
    }

    public String getClassBegin() {
        return classBegin;
    }

    public void setClassBegin(String classBegin) {
        this.classBegin = classBegin;
    }

    public String getClassTime() {
        return classTime;
    }

    public void setClassTime(String classTime) {
        this.classTime = classTime;
    }

    public Integer getClassCapacity() {
        return classCapacity;
    }

    public void setClassCapacity(Integer classCapacity) {
        this.classCapacity = classCapacity;
    }

    public Integer getClassEnrolled() {
        return classEnrolled;
    }

    public void setClassEnrolled(Integer classEnrolled) {
        this.classEnrolled = classEnrolled;
    }

    public String getClassDescription() {
        return classDescription;
    }

    public void setClassDescription(String classDescription) {
        this.classDescription = classDescription;
    }

    public String getCoach() {
        return coach;
    }

    public void setCoach(String coach) {
        this.coach = coach;
    }

    public Integer getCoachCertificationCount() {
        return coachCertificationCount;
    }

    public void setCoachCertificationCount(Integer coachCertificationCount) {
        this.coachCertificationCount = coachCertificationCount;
    }

    public String getCoachCertifiedLevel() {
        return coachCertifiedLevel;
    }

    public void setCoachCertifiedLevel(String coachCertifiedLevel) {
        this.coachCertifiedLevel = coachCertifiedLevel;
    }

    public String getCoachCertificationDisplay() {
        return coachCertificationDisplay;
    }

    public void setCoachCertificationDisplay(String coachCertificationDisplay) {
        this.coachCertificationDisplay = coachCertificationDisplay;
    }

    public Boolean getCoachCertified() {
        return coachCertified;
    }

    public void setCoachCertified(Boolean coachCertified) {
        this.coachCertified = coachCertified;
    }

    @Override
    public String toString() {
        return "ClassTable{" +
                "classId=" + classId +
                ", className='" + className + '\'' +
                ", classTeacher='" + classTeacher + '\'' +
                ", classBegin='" + classBegin + '\'' +
                ", classTime='" + classTime + '\'' +
                ", classCapacity=" + classCapacity +
                ", classEnrolled=" + classEnrolled +
                ", classDescription='" + classDescription + '\'' +
                ", coach='" + coach + '\'' +
                ", coachCertificationCount=" + coachCertificationCount +
                ", coachCertifiedLevel='" + coachCertifiedLevel + '\'' +
                ", coachCertificationDisplay='" + coachCertificationDisplay + '\'' +
                ", coachCertified=" + coachCertified +
                '}';
    }
}
