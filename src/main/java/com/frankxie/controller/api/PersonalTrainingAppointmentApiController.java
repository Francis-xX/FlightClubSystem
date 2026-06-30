package com.frankxie.controller.api;

import com.frankxie.common.Result;
import com.frankxie.pojo.Employee;
import com.frankxie.pojo.PersonalTrainingAppointment;
import com.frankxie.service.EmployeeService;
import com.frankxie.service.PersonalTrainingAppointmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/personal-training")
public class PersonalTrainingAppointmentApiController {

    private static final Logger logger = LoggerFactory.getLogger(PersonalTrainingAppointmentApiController.class);

    private final PersonalTrainingAppointmentService appointmentService;
    private final EmployeeService employeeService;

    public PersonalTrainingAppointmentApiController(PersonalTrainingAppointmentService appointmentService,
                                                    EmployeeService employeeService) {
        this.appointmentService = appointmentService;
        this.employeeService = employeeService;
    }

    @GetMapping("/coaches")
    public Result<List<Employee>> getCoachList() {
        try {
            List<Employee> coaches = employeeService.findCoachList();
            return Result.success(coaches);
        } catch (Exception e) {
            logger.error("Error retrieving coach list", e);
            return Result.error("获取教练列表失败");
        }
    }

    @GetMapping("/appointments")
    public Result<List<PersonalTrainingAppointment>> getAllAppointments() {
        try {
            return Result.success(appointmentService.findAll());
        } catch (Exception e) {
            logger.error("Error retrieving all personal training appointments", e);
            return Result.error("获取私教预约列表失败");
        }
    }

    @GetMapping("/appointments/member/{memberAccount}")
    public Result<List<PersonalTrainingAppointment>> getMemberAppointments(@PathVariable String memberAccount) {
        try {
            return Result.success(appointmentService.getMemberAppointments(memberAccount));
        } catch (Exception e) {
            logger.error("Error retrieving appointments for member {}", memberAccount, e);
            return Result.error("获取会员预约记录失败");
        }
    }

    @PostMapping("/appointments")
    public Result<Void> createAppointment(@RequestBody PersonalTrainingAppointment appointment) {
        try {
            appointmentService.createAppointment(appointment);
            return Result.success("私教预约成功");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            logger.error("Error creating personal training appointment", e);
            return Result.error("创建私教预约失败");
        }
    }

    @PutMapping("/appointments/{appointmentId}")
    public Result<Void> updateAppointment(@PathVariable Integer appointmentId,
                                          @RequestBody PersonalTrainingAppointment appointment) {
        try {
            appointment.setAppointmentId(appointmentId);
            appointmentService.updateAppointment(appointment);
            return Result.success("预约更新成功");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            logger.error("Error updating personal training appointment {}", appointmentId, e);
            return Result.error("更新预约失败");
        }
    }

    @PutMapping("/appointments/{appointmentId}/status")
    public Result<Void> updateAppointmentStatus(@PathVariable Integer appointmentId,
                                                @RequestParam String status) {
        try {
            appointmentService.updateStatus(appointmentId, status);
            return Result.success("预约状态更新成功");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            logger.error("Error updating personal training appointment status {}", appointmentId, e);
            return Result.error("更新预约状态失败");
        }
    }

    @DeleteMapping("/appointments/{appointmentId}")
    public Result<Void> deleteAppointment(@PathVariable Integer appointmentId) {
        try {
            appointmentService.deleteById(appointmentId);
            return Result.success("预约删除成功");
        } catch (Exception e) {
            logger.error("Error deleting personal training appointment {}", appointmentId, e);
            return Result.error("删除预约失败");
        }
    }
}
