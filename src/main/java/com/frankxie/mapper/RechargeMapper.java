package com.frankxie.mapper;

import com.frankxie.pojo.Recharge;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 充值记录 Mapper 接口
 * 负责会员充值/续费记录的增删改查及统计操作
 */
@Mapper
public interface RechargeMapper {

    /** 插入充值记录 */
    int insertRecharge(Recharge recharge);

    /** 根据充值ID查询 */
    Recharge selectById(Integer rechargeId);

    /** 根据会员账号查询充值历史 */
    List<Recharge> selectByMemberAccount(@Param("memberAccount") String memberAccount);

    /** 查询所有充值记录 */
    List<Recharge> selectAll();

    /** 查询指定日期范围内的充值记录 */
    List<Recharge> selectByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

    /** 查询已到账的充值记录 */
    List<Recharge> selectSuccessfulRecharges();

    /** 统计充值总额 */
    Double sumRechargeAmount();

    /** 统计已到账充值总额 */
    Double sumSuccessfulRechargeAmount();

    /** 统计充值笔数 */
    Integer countRecharges();

    /** 统计已到账充值笔数 */
    Integer countSuccessfulRecharges();

    /** 更新充值记录 */
    int updateRecharge(Recharge recharge);

    /** 删除充值记录 */
    int deleteById(Integer rechargeId);
}
