package com.frankxie.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 员工考勤记录实体类
 *
 * 我用这个类来记录健身房每位员工（包括教练、前台等）的每日出勤情况。
 * 所以考勤管理是很重要的一环。
 *
 * 每条考勤记录包含了：签到时间、签退时间、出勤日期、出勤状态和工作时长。
 * 状态字段（status）的值有几种：正常、迟到、早退、缺勤。
 * 系统会根据签到/签退时间和预设的工作时间自动判定状态。
 *
 * 关于时间格式注解：
 * - @JsonFormat 控制的是 JSON 序列化时的输出格式（后端→前端）
 * - @DateTimeFormat 控制的是表单/URL参数绑定时的解析格式（前端→后端）
 * 两者需要配合使用才能保证前后端时间数据的正确传递。
 */
public class Attendance {

    // 考勤记录ID，主键自增
    private Integer attendanceId;
    // 员工工号，关联 employee 表
    private Integer employeeAccount;

    // 签到时间——员工到达健身房时打卡记录的时间点
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime checkInTime;

    // 签退时间——员工下班离开时打卡记录的时间点
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime checkOutTime;

    // 出勤日期，一天只有一条记录。用 LocalDate 而不是 LocalDateTime 是因为这里只需要日期部分
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate attendanceDate;

    // 出勤状态：正常/迟到/早退/缺勤。由系统根据打卡时间自动判定
    private String status;
    // 工作时长，单位是分钟。通过签退时间减去签到时间计算得出
    private Integer duration;
    // 备注信息，比如迟到原因、请假说明等
    private String remarks;

    // 记录创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    // 记录最后更新时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    public Attendance() {
    }

    public Attendance(Integer employeeAccount, LocalDateTime checkInTime, LocalDateTime checkOutTime,
                      LocalDate attendanceDate, String status, Integer duration, String remarks) {
        this.employeeAccount = employeeAccount;
        this.checkInTime = checkInTime;
        this.checkOutTime = checkOutTime;
        this.attendanceDate = attendanceDate;
        this.status = status;
        this.duration = duration;
        this.remarks = remarks;
    }

    public Integer getAttendanceId() {
        return attendanceId;
    }

    public void setAttendanceId(Integer attendanceId) {
        this.attendanceId = attendanceId;
    }

    public Integer getEmployeeAccount() {
        return employeeAccount;
    }

    public void setEmployeeAccount(Integer employeeAccount) {
        this.employeeAccount = employeeAccount;
    }

    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }

    public void setCheckInTime(LocalDateTime checkInTime) {
        this.checkInTime = checkInTime;
    }

    public LocalDateTime getCheckOutTime() {
        return checkOutTime;
    }

    public void setCheckOutTime(LocalDateTime checkOutTime) {
        this.checkOutTime = checkOutTime;
    }

    public LocalDate getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(LocalDate attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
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
        return "Attendance{" +
                "attendanceId=" + attendanceId +
                ", employeeAccount=" + employeeAccount +
                ", checkInTime=" + checkInTime +
                ", checkOutTime=" + checkOutTime +
                ", attendanceDate=" + attendanceDate +
                ", status='" + status + '\'' +
                ", duration=" + duration +
                ", remarks='" + remarks + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
