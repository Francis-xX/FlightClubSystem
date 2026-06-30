package com.frankxie.service;

import com.frankxie.pojo.Attendance;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 考勤服务接口
 * 提供员工签到签退、考勤查询、月度统计等功能
 */
public interface AttendanceService {

    /** 员工上班签到 */
    Boolean checkIn(Integer employeeAccount);

    /** 员工下班签退 */
    Boolean checkOut(Integer employeeAccount);

    /** 查询所有考勤记录 */
    List<Attendance> findAll();

    /** 根据员工账号查询考勤记录 */
    List<Attendance> findByEmployeeAccount(Integer employeeAccount);

    /** 根据日期范围查询考勤记录 */
    List<Attendance> findByDateRange(LocalDate startDate, LocalDate endDate);

    /** 根据员工和日期范围查询 */
    List<Attendance> findByEmployeeAndDateRange(Integer employeeAccount, LocalDate startDate, LocalDate endDate);

    /** 获取员工某天的考勤记录 */
    Attendance getAttendanceByDate(Integer employeeAccount, LocalDate attendanceDate);

    /** 手动录入考勤记录 */
    Boolean createAttendance(Attendance attendance);

    /** 更新考勤记录 */
    Boolean updateAttendance(Attendance attendance);

    /** 删除考勤记录 */
    Boolean deleteAttendance(Integer attendanceId);

    /** 获取月度统计数据 */
    Map<String, Object> getMonthlyStats(Integer employeeAccount, Integer year, Integer month);

    /** 获取出勤率 */
    Double getAttendanceRate(Integer employeeAccount, Integer year, Integer month);

    /** 获取所有员工的月度统计 */
    List<Map<String, Object>> getAllMonthlyStats(Integer year, Integer month);
}
