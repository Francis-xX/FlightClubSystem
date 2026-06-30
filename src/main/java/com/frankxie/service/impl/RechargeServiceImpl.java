package com.frankxie.service.impl;

import com.frankxie.mapper.RechargeMapper;
import com.frankxie.mapper.MemberMapper;
import com.frankxie.pojo.Recharge;
import com.frankxie.pojo.Member;
import com.frankxie.service.RechargeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class RechargeServiceImpl implements RechargeService {

    private static final Logger logger = LoggerFactory.getLogger(RechargeServiceImpl.class);

    private final RechargeMapper rechargeMapper;
    private final MemberMapper memberMapper;

    public RechargeServiceImpl(RechargeMapper rechargeMapper, MemberMapper memberMapper) {
        this.rechargeMapper = rechargeMapper;
        this.memberMapper = memberMapper;
    }

    // 充值套餐配置
    private static final Map<String, Map<String, Object>> RECHARGE_PACKAGES = new HashMap<>();

    static {
        // 月卡
        Map<String, Object> monthCard = new HashMap<>();
        monthCard.put("name", "月卡");
        monthCard.put("duration", 30);
        monthCard.put("price", 99.0);
        RECHARGE_PACKAGES.put("月卡", monthCard);

        // 季卡
        Map<String, Object> quarterCard = new HashMap<>();
        quarterCard.put("name", "季卡");
        quarterCard.put("duration", 90);
        quarterCard.put("price", 249.0);
        RECHARGE_PACKAGES.put("季卡", quarterCard);

        // 年卡
        Map<String, Object> yearCard = new HashMap<>();
        yearCard.put("name", "年卡");
        yearCard.put("duration", 365);
        yearCard.put("price", 899.0);
        RECHARGE_PACKAGES.put("年卡", yearCard);
    }

    @Override
    public Boolean insertRecharge(Recharge recharge) {
        try {
            int result = rechargeMapper.insertRecharge(recharge);
            return result > 0;
        } catch (Exception e) {
            logger.error("Error inserting recharge record", e);
            return false;
        }
    }

    @Override
    public Recharge selectById(Integer rechargeId) {
        try {
            return rechargeMapper.selectById(rechargeId);
        } catch (Exception e) {
            logger.error("Error selecting recharge by id: {}", rechargeId, e);
            return null;
        }
    }

    @Override
    public List<Recharge> selectByMemberAccount(String memberAccount) {
        try {
            return rechargeMapper.selectByMemberAccount(memberAccount);
        } catch (Exception e) {
            logger.error("Error selecting recharge by member account: {}", memberAccount, e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<Recharge> selectAll() {
        try {
            return rechargeMapper.selectAll();
        } catch (Exception e) {
            logger.error("Error selecting all recharge records", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<Recharge> selectByDateRange(Date startDate, Date endDate) {
        try {
            return rechargeMapper.selectByDateRange(startDate, endDate);
        } catch (Exception e) {
            logger.error("Error selecting recharge by date range", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<Recharge> selectSuccessfulRecharges() {
        try {
            return rechargeMapper.selectSuccessfulRecharges();
        } catch (Exception e) {
            logger.error("Error selecting successful recharge records", e);
            return new ArrayList<>();
        }
    }

    @Override
    public Double sumRechargeAmount() {
        try {
            Double sum = rechargeMapper.sumRechargeAmount();
            return sum != null ? sum : 0.0;
        } catch (Exception e) {
            logger.error("Error summing recharge amount", e);
            return 0.0;
        }
    }

    @Override
    public Double sumSuccessfulRechargeAmount() {
        try {
            Double sum = rechargeMapper.sumSuccessfulRechargeAmount();
            return sum != null ? sum : 0.0;
        } catch (Exception e) {
            logger.error("Error summing successful recharge amount", e);
            return 0.0;
        }
    }

    @Override
    public Integer countRecharges() {
        try {
            Integer count = rechargeMapper.countRecharges();
            return count != null ? count : 0;
        } catch (Exception e) {
            logger.error("Error counting recharge records", e);
            return 0;
        }
    }

    @Override
    public Integer countSuccessfulRecharges() {
        try {
            Integer count = rechargeMapper.countSuccessfulRecharges();
            return count != null ? count : 0;
        } catch (Exception e) {
            logger.error("Error counting successful recharge records", e);
            return 0;
        }
    }

    @Override
    public Boolean updateRecharge(Recharge recharge) {
        try {
            int result = rechargeMapper.updateRecharge(recharge);
            return result > 0;
        } catch (Exception e) {
            logger.error("Error updating recharge record", e);
            return false;
        }
    }

    @Override
    public Boolean deleteById(Integer rechargeId) {
        try {
            int result = rechargeMapper.deleteById(rechargeId);
            return result > 0;
        } catch (Exception e) {
            logger.error("Error deleting recharge record: {}", rechargeId, e);
            return false;
        }
    }

    @Override
    @Transactional
    public Boolean rechargeAndRenew(String memberAccount, String rechargeType, String paymentMethod, String remark) {
        try {
            logger.info("Starting recharge process for member: {}, type: {}, method: {}", 
                    memberAccount, rechargeType, paymentMethod);
            
            // 1. 查询会员信息
            Member member = memberMapper.selectByMemberAccount(memberAccount);
            if (member == null) {
                logger.warn("Member not found: {}", memberAccount);
                return false;
            }

            logger.info("Found member: {}, current expire date: {}", member.getMemberName(), member.getCardExpireDate());
            
            Date oldExpireDate = member.getCardExpireDate();

            // 2. 获取充值套餐信息
            Map<String, Object> packageInfo = getRechargePackage(rechargeType);
            if (packageInfo == null) {
                logger.warn("Invalid recharge type: {}", rechargeType);
                return false;
            }

            Integer duration = (Integer) packageInfo.get("duration");
            Double price = (Double) packageInfo.get("price");
            logger.info("Package info - duration: {} days, price: ¥{}", duration, price);

            // 3. 计算新的到期日期
            LocalDate currentDate = LocalDate.now();
            LocalDate baseDate = oldExpireDate != null ? 
                    new java.sql.Date(oldExpireDate.getTime()).toLocalDate() : currentDate;

            // 如果原卡已过期，从今天开始计算；否则从原到期日期继续计算
            if (baseDate.isBefore(currentDate)) {
                logger.info("Original card expired, calculating from today");
                baseDate = currentDate;
            } else {
                logger.info("Original card not expired, calculating from expire date");
            }

            LocalDate newExpireDate = baseDate.plus(duration, ChronoUnit.DAYS);
            logger.info("New expire date calculated: {}", newExpireDate);

            // 4. 创建充值记录
            Recharge recharge = new Recharge();
            recharge.setMemberAccount(memberAccount);
            recharge.setRechargeAmount(price);
            recharge.setRechargeType(rechargeType);
            recharge.setRechargeDuration(duration);
            recharge.setPaymentMethod(paymentMethod);
            recharge.setPaymentStatus("已到账");
            recharge.setOldExpireDate(oldExpireDate);
            recharge.setNewExpireDate(java.sql.Date.valueOf(newExpireDate));
            recharge.setRemark(remark);

            // 5. 保存充值记录
            logger.info("Inserting recharge record...");
            int insertResult = rechargeMapper.insertRecharge(recharge);
            if (insertResult <= 0) {
                logger.error("Failed to insert recharge record for member: {}", memberAccount);
                return false;
            }
            logger.info("Recharge record inserted successfully, ID: {}", recharge.getRechargeId());

            // 6. 更新会员卡到期日期
            logger.info("Updating member card expire date...");
            member.setCardExpireDate(java.sql.Date.valueOf(newExpireDate));
            member.setCardClass(rechargeType);
            int updateResult = memberMapper.updateMemberByMemberAccount(member);
            if (updateResult <= 0) {
                logger.error("Failed to update member card expire date for member: {}", memberAccount);
                return false;
            }
            logger.info("Member card updated successfully");

            logger.info("Successfully recharged and renewed for member: {}, new expire date: {}", 
                    memberAccount, newExpireDate);
            return true;

        } catch (Exception e) {
            logger.error("Error in rechargeAndRenew for member: {}", memberAccount, e);
            return false;
        }
    }

    @Override
    public Map<String, Object> getRechargePackage(String rechargeType) {
        return RECHARGE_PACKAGES.get(rechargeType);
    }
}
