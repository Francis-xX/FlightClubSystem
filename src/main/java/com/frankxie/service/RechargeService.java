package com.frankxie.service;

import com.frankxie.pojo.Recharge;
import java.util.Date;
import java.util.List;

/**
 * 充值服务接口
 * 提供会员充值续费的核心业务功能，包括充值记录管理、统计查询和套餐信息获取
 */
public interface RechargeService {

    /** 创建充值记录 */
    Boolean insertRecharge(Recharge recharge);

    /** 根据充值ID查询 */
    Recharge selectById(Integer rechargeId);

    /** 根据会员账号查询充值历史 */
    List<Recharge> selectByMemberAccount(String memberAccount);

    /** 查询所有充值记录 */
    List<Recharge> selectAll();

    /** 查询指定日期范围内的充值记录 */
    List<Recharge> selectByDateRange(Date startDate, Date endDate);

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
    Boolean updateRecharge(Recharge recharge);

    /** 删除充值记录 */
    Boolean deleteById(Integer rechargeId);

    /** 会员充值续费（核心业务方法：创建充值记录并延长会员卡有效期） */
    Boolean rechargeAndRenew(String memberAccount, String rechargeType, String paymentMethod, String remark);

    /** 获取充值套餐信息（金额和天数） */
    java.util.Map<String, Object> getRechargePackage(String rechargeType);
}
