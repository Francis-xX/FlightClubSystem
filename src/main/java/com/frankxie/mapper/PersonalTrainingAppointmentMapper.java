package com.frankxie.mapper;

import com.frankxie.pojo.PersonalTrainingAppointment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 私教预约 Mapper 接口
 * 负责私教预约记录的增删改查，包括冲突检测（防止同一教练同一时段被重复预约）
 */
@Mapper
public interface PersonalTrainingAppointmentMapper {

    /** 查询所有预约记录 */
    List<PersonalTrainingAppointment> findAll();

    /** 根据会员账号查询其所有预约 */
    List<PersonalTrainingAppointment> selectByMemberAccount(String memberAccount);

    /** 根据教练工号查询其所有预约 */
    List<PersonalTrainingAppointment> selectByCoachAccount(Integer coachAccount);

    /** 根据预约ID查询详情 */
    PersonalTrainingAppointment selectById(Integer appointmentId);

    /** 检测时间冲突：查询同一教练在指定日期和时间段内是否已有其他预约 */
    List<PersonalTrainingAppointment> selectConflictAppointments(
            @Param("coachAccount") Integer coachAccount,
            @Param("appointmentDate") String appointmentDate,
            @Param("startTime") String startTime,
            @Param("endTime") String endTime,
            @Param("excludeAppointmentId") Integer excludeAppointmentId);

    /** 新增预约 */
    int insertAppointment(PersonalTrainingAppointment appointment);

    /** 更新预约信息 */
    int updateAppointment(PersonalTrainingAppointment appointment);

    /** 更新预约状态 */
    int updateStatus(@Param("appointmentId") Integer appointmentId, @Param("status") String status);

    /** 删除预约 */
    int deleteById(Integer appointmentId);
}
