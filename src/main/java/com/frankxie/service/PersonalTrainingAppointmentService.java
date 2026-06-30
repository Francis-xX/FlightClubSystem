package com.frankxie.service;

import com.frankxie.pojo.PersonalTrainingAppointment;

import java.util.List;

/**
 * 私教预约服务接口
 * 提供私教课预约的增删改查及状态管理功能
 */
public interface PersonalTrainingAppointmentService {

    /** 查询所有预约记录 */
    List<PersonalTrainingAppointment> findAll();

    /** 获取指定会员的所有预约 */
    List<PersonalTrainingAppointment> getMemberAppointments(String memberAccount);

    /** 获取指定教练的所有预约 */
    List<PersonalTrainingAppointment> getCoachAppointments(Integer coachAccount);

    /** 根据ID获取预约详情 */
    PersonalTrainingAppointment getById(Integer appointmentId);

    /** 创建预约（含时间冲突检测） */
    Boolean createAppointment(PersonalTrainingAppointment appointment);

    /** 更新预约信息 */
    Boolean updateAppointment(PersonalTrainingAppointment appointment);

    /** 更新预约状态 */
    Boolean updateStatus(Integer appointmentId, String status);

    /** 删除预约 */
    Boolean deleteById(Integer appointmentId);
}
