package com.frankxie.service.impl;

import com.frankxie.mapper.PersonalTrainingAppointmentMapper;
import com.frankxie.pojo.PersonalTrainingAppointment;
import com.frankxie.service.PersonalTrainingAppointmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class PersonalTrainingAppointmentServiceImpl implements PersonalTrainingAppointmentService {

    private static final Logger logger = LoggerFactory.getLogger(PersonalTrainingAppointmentServiceImpl.class);

    private final PersonalTrainingAppointmentMapper appointmentMapper;

    public PersonalTrainingAppointmentServiceImpl(PersonalTrainingAppointmentMapper appointmentMapper) {
        this.appointmentMapper = appointmentMapper;
    }

    @Override
    public List<PersonalTrainingAppointment> findAll() {
        return appointmentMapper.findAll();
    }

    @Override
    public List<PersonalTrainingAppointment> getMemberAppointments(String memberAccount) {
        Assert.hasText(memberAccount, "Member account cannot be empty");
        return appointmentMapper.selectByMemberAccount(memberAccount);
    }

    @Override
    public List<PersonalTrainingAppointment> getCoachAppointments(Integer coachAccount) {
        Assert.notNull(coachAccount, "Coach account cannot be null");
        return appointmentMapper.selectByCoachAccount(coachAccount);
    }

    @Override
    public PersonalTrainingAppointment getById(Integer appointmentId) {
        Assert.notNull(appointmentId, "Appointment id cannot be null");
        return appointmentMapper.selectById(appointmentId);
    }

    @Override
    public Boolean createAppointment(PersonalTrainingAppointment appointment) {
        validateAppointment(appointment, null);
        appointment.setStatus(StringUtils.hasText(appointment.getStatus()) ? appointment.getStatus() : "pending");
        int affectedRows = appointmentMapper.insertAppointment(appointment);
        logger.info("Created personal training appointment for member {} with coach {}", appointment.getMemberAccount(), appointment.getCoachAccount());
        return affectedRows > 0;
    }

    @Override
    public Boolean updateAppointment(PersonalTrainingAppointment appointment) {
        Assert.notNull(appointment, "Appointment cannot be null");
        Assert.notNull(appointment.getAppointmentId(), "Appointment id cannot be null");
        validateAppointment(appointment, appointment.getAppointmentId());
        if (!StringUtils.hasText(appointment.getStatus())) {
            appointment.setStatus("pending");
        }
        int affectedRows = appointmentMapper.updateAppointment(appointment);
        logger.info("Updated personal training appointment {}", appointment.getAppointmentId());
        return affectedRows > 0;
    }

    @Override
    public Boolean updateStatus(Integer appointmentId, String status) {
        Assert.notNull(appointmentId, "Appointment id cannot be null");
        Assert.hasText(status, "Status cannot be empty");
        int affectedRows = appointmentMapper.updateStatus(appointmentId, status);
        logger.info("Updated appointment {} status to {}", appointmentId, status);
        return affectedRows > 0;
    }

    @Override
    public Boolean deleteById(Integer appointmentId) {
        Assert.notNull(appointmentId, "Appointment id cannot be null");
        int affectedRows = appointmentMapper.deleteById(appointmentId);
        logger.info("Deleted personal training appointment {}", appointmentId);
        return affectedRows > 0;
    }

    private void validateAppointment(PersonalTrainingAppointment appointment, Integer excludeAppointmentId) {
        Assert.notNull(appointment, "Appointment cannot be null");
        Assert.hasText(appointment.getMemberAccount(), "Member account cannot be empty");
        Assert.notNull(appointment.getCoachAccount(), "Coach account cannot be null");
        Assert.hasText(appointment.getAppointmentDate(), "Appointment date cannot be empty");
        Assert.hasText(appointment.getStartTime(), "Start time cannot be empty");
        Assert.hasText(appointment.getEndTime(), "End time cannot be empty");

        LocalTime startTime = parseTime(appointment.getStartTime(), "开始时间格式错误，请使用 HH:mm");
        LocalTime endTime = parseTime(appointment.getEndTime(), "结束时间格式错误，请使用 HH:mm");
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("结束时间必须晚于开始时间");
        }

        List<PersonalTrainingAppointment> conflicts = appointmentMapper.selectConflictAppointments(
                appointment.getCoachAccount(),
                appointment.getAppointmentDate(),
                appointment.getStartTime(),
                appointment.getEndTime(),
                excludeAppointmentId);
        if (!conflicts.isEmpty()) {
            throw new IllegalArgumentException("该教练在所选时间段已有预约，请更换时间或教练");
        }
    }

    private LocalTime parseTime(String value, String errorMessage) {
        try {
            return LocalTime.parse(value);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(errorMessage);
        }
    }
}
