package com.frankxie.mapper;

import com.frankxie.pojo.Attendance;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Mapper
@Repository
public interface AttendanceMapper {

    // 插入考勤记录
    @Insert("INSERT INTO attendance (employee_account, check_in_time, check_out_time, attendance_date, status, duration, remarks) " +
            "VALUES (#{employeeAccount}, #{checkInTime}, #{checkOutTime}, #{attendanceDate}, #{status}, #{duration}, #{remarks})")
    @Options(useGeneratedKeys = true, keyProperty = "attendanceId")
    Integer insertAttendance(Attendance attendance);

    // 查询所有考勤记录
    @Select("SELECT * FROM attendance ORDER BY attendance_date DESC")
    List<Attendance> findAll();

    // 根据员工账号查询考勤记录
    @Select("SELECT * FROM attendance WHERE employee_account = #{employeeAccount} ORDER BY attendance_date DESC")
    List<Attendance> findByEmployeeAccount(Integer employeeAccount);

    // 根据日期范围查询考勤记录
    @Select("SELECT * FROM attendance WHERE attendance_date BETWEEN #{startDate} AND #{endDate} ORDER BY attendance_date DESC")
    List<Attendance> findByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // 根据员工和日期范围查询
    @Select("SELECT * FROM attendance WHERE employee_account = #{employeeAccount} AND attendance_date BETWEEN #{startDate} AND #{endDate} ORDER BY attendance_date DESC")
    List<Attendance> findByEmployeeAndDateRange(@Param("employeeAccount") Integer employeeAccount, 
                                                 @Param("startDate") LocalDate startDate, 
                                                 @Param("endDate") LocalDate endDate);

    // 根据日期查询特定员工的考勤
    @Select("SELECT * FROM attendance WHERE employee_account = #{employeeAccount} AND attendance_date = #{attendanceDate}")
    Attendance findByEmployeeAndDate(@Param("employeeAccount") Integer employeeAccount, 
                                     @Param("attendanceDate") LocalDate attendanceDate);

    // 更新考勤记录
    @Update("UPDATE attendance SET check_in_time = #{checkInTime}, check_out_time = #{checkOutTime}, " +
            "status = #{status}, duration = #{duration}, remarks = #{remarks}, updated_at = NOW() " +
            "WHERE attendance_id = #{attendanceId}")
    Integer updateAttendance(Attendance attendance);

    // 删除考勤记录
    @Delete("DELETE FROM attendance WHERE attendance_id = #{attendanceId}")
    Integer deleteAttendance(Integer attendanceId);

    // 查询月度统计
    @Select("SELECT * FROM v_attendance_monthly WHERE employee_account = #{employeeAccount} AND year = #{year} AND month = #{month}")
    List<Attendance> getMonthlyStats(@Param("employeeAccount") Integer employeeAccount, 
                                     @Param("year") Integer year, 
                                     @Param("month") Integer month);

    // 查询员工某月的出勤率
    @Select("SELECT ROUND(SUM(CASE WHEN status = '正常' THEN 1 ELSE 0 END) / COUNT(*) * 100, 2) " +
            "FROM attendance WHERE employee_account = #{employeeAccount} AND YEAR(attendance_date) = #{year} AND MONTH(attendance_date) = #{month}")
    Double getAttendanceRate(@Param("employeeAccount") Integer employeeAccount, 
                             @Param("year") Integer year, 
                             @Param("month") Integer month);
}
