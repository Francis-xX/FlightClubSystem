package com.frankxie.controller;

import com.frankxie.common.Result;
import com.frankxie.pojo.Attendance;
import com.frankxie.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/attendance")
@CrossOrigin
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @PostMapping("/check-in/{employeeAccount}")
    public Result<Void> checkIn(@PathVariable Integer employeeAccount) {
        Boolean success = attendanceService.checkIn(employeeAccount);
        if (success) {
            return Result.success("打卡成功");
        } else {
            return Result.error("打卡失败，请检查是否已打卡");
        }
    }

    @PostMapping("/check-out/{employeeAccount}")
    public Result<Void> checkOut(@PathVariable Integer employeeAccount) {
        Boolean success = attendanceService.checkOut(employeeAccount);
        if (success) {
            return Result.success("下班打卡成功");
        } else {
            return Result.error("下班打卡失败，请先打卡上班");
        }
    }

    @PostMapping
    public Result<Void> createAttendance(@RequestBody Attendance attendance) {
        Boolean success = attendanceService.createAttendance(attendance);
        if (success) {
            return Result.success("录入成功");
        } else {
            return Result.error("录入失败");
        }
    }

    @GetMapping("/all")
    public Result<List<Attendance>> findAll() {
        List<Attendance> list = attendanceService.findAll();
        return Result.success(list);
    }

    @GetMapping("/employee/{employeeAccount}")
    public Result<List<Attendance>> findByEmployeeAccount(@PathVariable Integer employeeAccount) {
        List<Attendance> list = attendanceService.findByEmployeeAccount(employeeAccount);
        return Result.success(list);
    }

    @GetMapping("/range")
    public Result<List<Attendance>> findByDateRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        List<Attendance> list = attendanceService.findByDateRange(startDate, endDate);
        return Result.success(list);
    }

    @GetMapping("/employee/{employeeAccount}/range")
    public Result<List<Attendance>> findByEmployeeAndDateRange(
            @PathVariable Integer employeeAccount,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        List<Attendance> list = attendanceService.findByEmployeeAndDateRange(employeeAccount, startDate, endDate);
        return Result.success(list);
    }

    @GetMapping("/employee/{employeeAccount}/date/{date}")
    public Result<Attendance> getAttendanceByDate(
            @PathVariable Integer employeeAccount,
            @PathVariable @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        Attendance attendance = attendanceService.getAttendanceByDate(employeeAccount, date);
        return Result.success(attendance);
    }

    @PutMapping("/{attendanceId}")
    public Result<Void> updateAttendance(@PathVariable Integer attendanceId, @RequestBody Attendance attendance) {
        attendance.setAttendanceId(attendanceId);
        Boolean success = attendanceService.updateAttendance(attendance);
        if (success) {
            return Result.success("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }

    @DeleteMapping("/{attendanceId}")
    public Result<Void> deleteAttendance(@PathVariable Integer attendanceId) {
        Boolean success = attendanceService.deleteAttendance(attendanceId);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }

    @GetMapping("/stats/monthly/{employeeAccount}/{year}/{month}")
    public Result<Map<String, Object>> getMonthlyStats(
            @PathVariable Integer employeeAccount,
            @PathVariable Integer year,
            @PathVariable Integer month) {
        Map<String, Object> stats = attendanceService.getMonthlyStats(employeeAccount, year, month);
        return Result.success(stats);
    }

    @GetMapping("/rate/{employeeAccount}/{year}/{month}")
    public Result<Double> getAttendanceRate(
            @PathVariable Integer employeeAccount,
            @PathVariable Integer year,
            @PathVariable Integer month) {
        Double rate = attendanceService.getAttendanceRate(employeeAccount, year, month);
        return Result.success(rate);
    }

    @GetMapping("/stats/all/{year}/{month}")
    public Result<List<Map<String, Object>>> getAllMonthlyStats(
            @PathVariable Integer year,
            @PathVariable Integer month) {
        List<Map<String, Object>> stats = attendanceService.getAllMonthlyStats(year, month);
        return Result.success(stats);
    }
}