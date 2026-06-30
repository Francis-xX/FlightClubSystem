package com.frankxie.service.impl;

import com.frankxie.mapper.AttendanceMapper;
import com.frankxie.mapper.EmployeeMapper;
import com.frankxie.pojo.Attendance;
import com.frankxie.pojo.Employee;
import com.frankxie.service.AttendanceService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 考勤服务实现类
 * 处理员工签到签退、考勤记录管理、月度统计及出勤率计算
 */
@Service
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceMapper attendanceMapper;
    private final EmployeeMapper employeeMapper;

    public AttendanceServiceImpl(AttendanceMapper attendanceMapper, EmployeeMapper employeeMapper) {
        this.attendanceMapper = attendanceMapper;
        this.employeeMapper = employeeMapper;
    }

    @Override
    public Boolean checkIn(Integer employeeAccount) {
        LocalDate today = LocalDate.now();
        Attendance existing = attendanceMapper.findByEmployeeAndDate(employeeAccount, today);

        if (existing != null && existing.getCheckInTime() != null) {
            return false;
        }

        Attendance attendance = existing != null ? existing : new Attendance();
        attendance.setEmployeeAccount(employeeAccount);
        attendance.setAttendanceDate(today);
        attendance.setCheckInTime(LocalDateTime.now());
        if (attendance.getStatus() == null || attendance.getStatus().isEmpty()) {
            attendance.setStatus("正常");
        }
        recalculateAttendance(attendance);

        if (existing != null) {
            attendance.setAttendanceId(existing.getAttendanceId());
            return attendanceMapper.updateAttendance(attendance) > 0;
        }
        return attendanceMapper.insertAttendance(attendance) > 0;
    }

    @Override
    public Boolean checkOut(Integer employeeAccount) {
        LocalDate today = LocalDate.now();
        Attendance attendance = attendanceMapper.findByEmployeeAndDate(employeeAccount, today);

        if (attendance == null || attendance.getCheckInTime() == null) {
            return false;
        }

        attendance.setCheckOutTime(LocalDateTime.now());
        recalculateAttendance(attendance);
        return attendanceMapper.updateAttendance(attendance) > 0;
    }

    @Override
    public List<Attendance> findAll() {
        return sortAttendances(attendanceMapper.findAll());
    }

    @Override
    public List<Attendance> findByEmployeeAccount(Integer employeeAccount) {
        return sortAttendances(attendanceMapper.findByEmployeeAccount(employeeAccount));
    }

    @Override
    public List<Attendance> findByDateRange(LocalDate startDate, LocalDate endDate) {
        return sortAttendances(attendanceMapper.findByDateRange(startDate, endDate));
    }

    @Override
    public List<Attendance> findByEmployeeAndDateRange(Integer employeeAccount, LocalDate startDate, LocalDate endDate) {
        return sortAttendances(attendanceMapper.findByEmployeeAndDateRange(employeeAccount, startDate, endDate));
    }

    @Override
    public Attendance getAttendanceByDate(Integer employeeAccount, LocalDate attendanceDate) {
        return attendanceMapper.findByEmployeeAndDate(employeeAccount, attendanceDate);
    }

    @Override
    public Boolean createAttendance(Attendance attendance) {
        normalizeAttendance(attendance);
        Attendance existing = attendanceMapper.findByEmployeeAndDate(attendance.getEmployeeAccount(), attendance.getAttendanceDate());
        if (existing != null) {
            attendance.setAttendanceId(existing.getAttendanceId());
            return attendanceMapper.updateAttendance(attendance) > 0;
        }
        return attendanceMapper.insertAttendance(attendance) > 0;
    }

    @Override
    public Boolean updateAttendance(Attendance attendance) {
        normalizeAttendance(attendance);
        return attendanceMapper.updateAttendance(attendance) > 0;
    }

    @Override
    public Boolean deleteAttendance(Integer attendanceId) {
        return attendanceMapper.deleteAttendance(attendanceId) > 0;
    }

    @Override
    public Map<String, Object> getMonthlyStats(Integer employeeAccount, Integer year, Integer month) {
        List<Attendance> records = findByEmployeeAndDateRange(
                employeeAccount,
                LocalDate.of(year, month, 1),
                LocalDate.of(year, month, YearMonth.of(year, month).lengthOfMonth())
        );
        return buildEmployeeStats(employeeAccount, records, year, month, null);
    }

    @Override
    public Double getAttendanceRate(Integer employeeAccount, Integer year, Integer month) {
        Map<String, Object> stats = getMonthlyStats(employeeAccount, year, month);
        Object rate = stats.get("attendanceRate");
        return rate instanceof Number ? ((Number) rate).doubleValue() : 0.0;
    }

    @Override
    public List<Map<String, Object>> getAllMonthlyStats(Integer year, Integer month) {
        List<Employee> employees = employeeMapper.findAll();
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = LocalDate.of(year, month, YearMonth.of(year, month).lengthOfMonth());
        List<Attendance> allRecords = attendanceMapper.findByDateRange(startDate, endDate);
        Map<Integer, List<Attendance>> groupedByEmployee = allRecords.stream()
                .collect(Collectors.groupingBy(Attendance::getEmployeeAccount));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Employee employee : employees) {
            List<Attendance> records = groupedByEmployee.getOrDefault(employee.getEmployeeAccount(), new ArrayList<>());
            result.add(buildEmployeeStats(employee.getEmployeeAccount(), records, year, month, employee.getEmployeeName()));
        }
        return result;
    }

    private void normalizeAttendance(Attendance attendance) {
        if (attendance.getAttendanceDate() == null) {
            if (attendance.getCheckInTime() != null) {
                attendance.setAttendanceDate(attendance.getCheckInTime().toLocalDate());
            } else if (attendance.getCheckOutTime() != null) {
                attendance.setAttendanceDate(attendance.getCheckOutTime().toLocalDate());
            }
        }
        recalculateAttendance(attendance);
    }

    private void recalculateAttendance(Attendance attendance) {
        if (attendance.getCheckInTime() != null && attendance.getCheckOutTime() != null) {
            long minutes = ChronoUnit.MINUTES.between(attendance.getCheckInTime(), attendance.getCheckOutTime());
            attendance.setDuration((int) Math.max(minutes, 0));
            if (attendance.getStatus() == null || attendance.getStatus().isEmpty() || "缺勤".equals(attendance.getStatus())) {
                attendance.setStatus("正常");
            }
        } else {
            attendance.setDuration(null);
            if (attendance.getStatus() == null || attendance.getStatus().isEmpty()) {
                attendance.setStatus("缺勤");
            }
        }
    }

    private List<Attendance> sortAttendances(List<Attendance> records) {
        return records.stream()
                .sorted(Comparator.comparing(Attendance::getAttendanceDate, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(Attendance::getAttendanceId, Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
    }

    private Map<String, Object> buildEmployeeStats(Integer employeeAccount, List<Attendance> records, Integer year, Integer month, String employeeName) {
        long presentDays = records.stream().filter(this::isPresent).count();
        long absentDays = records.stream().filter(record -> "缺勤".equals(record.getStatus()) || (!isPresent(record) && record.getCheckInTime() == null && record.getCheckOutTime() == null)).count();
        long lateDays = records.stream().filter(record -> "迟到".equals(record.getStatus())).count();
        long earlyLeaveDays = records.stream().filter(record -> "早退".equals(record.getStatus())).count();
        double totalHours = records.stream()
                .map(Attendance::getDuration)
                .filter(duration -> duration != null)
                .mapToInt(Integer::intValue)
                .sum() / 60.0;
        double attendanceRate = records.isEmpty() ? 0.0 : presentDays * 100.0 / records.size();

        Map<String, Object> stats = new HashMap<>();
        stats.put("employeeAccount", employeeAccount);
        stats.put("employeeName", employeeName);
        stats.put("year", year);
        stats.put("month", month);
        stats.put("totalDays", records.size());
        stats.put("presentDays", presentDays);
        stats.put("normalDays", presentDays);
        stats.put("lateDays", lateDays);
        stats.put("earlyLeaveDays", earlyLeaveDays);
        stats.put("absentDays", absentDays);
        stats.put("totalHours", totalHours);
        stats.put("totalWorkHours", totalHours);
        stats.put("attendanceRate", Math.round(attendanceRate * 10.0) / 10.0);
        return stats;
    }

    private boolean isPresent(Attendance record) {
        return record.getCheckInTime() != null && record.getCheckOutTime() != null;
    }
}
