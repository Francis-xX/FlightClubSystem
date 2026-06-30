package com.frankxie.controller.api;

import com.frankxie.common.Result;
import com.frankxie.pojo.Recharge;
import com.frankxie.service.RechargeService;
import com.frankxie.service.OperationLogService;
import com.frankxie.util.OperatorUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.*;

@RestController
@RequestMapping("/api/recharge")
public class RechargeApiController {

    private static final Logger logger = LoggerFactory.getLogger(RechargeApiController.class);

    private final RechargeService rechargeService;
    private final OperationLogService operationLogService;
    private final OperatorUtil operatorUtil;

    public RechargeApiController(RechargeService rechargeService,
                                 OperationLogService operationLogService,
                                 OperatorUtil operatorUtil) {
        this.rechargeService = rechargeService;
        this.operationLogService = operationLogService;
        this.operatorUtil = operatorUtil;
    }

    /** 获取充值套餐列表 */
    @GetMapping("/packages")
    public Result<Map<String, Object>> getRechargePackages() {
        try {
            Map<String, Object> packages = new HashMap<>();
            Map<String, Object> monthCard = new HashMap<>();
            monthCard.put("type", "月卡"); monthCard.put("duration", 30);
            monthCard.put("price", 99.0); monthCard.put("description", "30天有效期");
            packages.put("月卡", monthCard);
            Map<String, Object> quarterCard = new HashMap<>();
            quarterCard.put("type", "季卡"); quarterCard.put("duration", 90);
            quarterCard.put("price", 249.0); quarterCard.put("description", "90天有效期，优惠价格");
            packages.put("季卡", quarterCard);
            Map<String, Object> yearCard = new HashMap<>();
            yearCard.put("type", "年卡"); yearCard.put("duration", 365);
            yearCard.put("price", 899.0); yearCard.put("description", "365天有效期，最优惠");
            packages.put("年卡", yearCard);
            return Result.success(packages);
        } catch (Exception e) {
            logger.error("Error retrieving recharge packages", e);
            return Result.error("获取充值套餐失败");
        }
    }

    /** 会员充值续费 */
    @PostMapping("/renew")
    public Result<Map<String, Object>> rechargeAndRenew(@RequestBody Map<String, Object> params,
                                                        HttpServletRequest request) {
        String operator = operatorUtil.getOperator(request);
        String ip = OperatorUtil.getClientIp(request);
        String memberAccount = (String) params.get("memberAccount");
        String rechargeType  = (String) params.get("rechargeType");
        String paymentMethod = (String) params.get("paymentMethod");
        String remark        = (String) params.get("remark");
        try {
            if (memberAccount == null || memberAccount.trim().isEmpty())
                return Result.error("会员账号不能为空");
            if (rechargeType == null || rechargeType.trim().isEmpty())
                return Result.error("充值类型不能为空");
            if (paymentMethod == null || paymentMethod.trim().isEmpty())
                paymentMethod = "现金";

            Boolean success = rechargeService.rechargeAndRenew(memberAccount, rechargeType, paymentMethod, remark);
            if (success) {
                operationLogService.log(operator, "admin", "充值管理", "会员充值续费",
                        memberAccount,
                        "充值类型：" + rechargeType + "，支付方式：" + paymentMethod,
                        ip, "success");
                Map<String, Object> data = new HashMap<>();
                data.put("memberAccount", memberAccount);
                data.put("rechargeType", rechargeType);
                data.put("paymentMethod", paymentMethod);
                data.put("timestamp", new Date());
                return Result.success("充值续费成功", data);
            } else {
                operationLogService.log(operator, "admin", "充值管理", "会员充值续费",
                        memberAccount, "充值失败，账号可能不存在", ip, "fail");
                return Result.error("充值续费失败，请检查会员账号是否正确");
            }
        } catch (Exception e) {
            operationLogService.log(operator, "admin", "充值管理", "会员充值续费",
                    memberAccount, "充值异常：" + e.getMessage(), ip, "fail");
            logger.error("Error processing recharge", e);
            return Result.error("充值续费失败: " + e.getMessage());
        }
    }

    /** 获取会员充值历史 */
    @GetMapping("/history/{memberAccount}")
    public Result<List<Map<String, Object>>> getMemberRechargeHistory(@PathVariable String memberAccount) {
        try {
            List<Recharge> recharges = rechargeService.selectByMemberAccount(memberAccount);
            List<Map<String, Object>> result = new ArrayList<>();
            SimpleDateFormat sdf  = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");
            for (Recharge r : recharges) {
                Map<String, Object> item = new HashMap<>();
                item.put("rechargeId",      r.getRechargeId());
                item.put("rechargeType",    r.getRechargeType());
                item.put("rechargeAmount",  r.getRechargeAmount());
                item.put("rechargeDuration",r.getRechargeDuration());
                item.put("rechargeDate",    sdf.format(r.getRechargeDate()));
                item.put("paymentMethod",   r.getPaymentMethod());
                item.put("paymentStatus",   r.getPaymentStatus());
                item.put("oldExpireDate",   r.getOldExpireDate() != null ? sdf2.format(r.getOldExpireDate()) : "无");
                item.put("newExpireDate",   sdf2.format(r.getNewExpireDate()));
                result.add(item);
            }
            return Result.success(result);
        } catch (Exception e) {
            logger.error("Error retrieving recharge history for member: {}", memberAccount, e);
            return Result.error("获取充值历史失败");
        }
    }

    /** 获取所有充值记录（管理员） */
    @GetMapping("/all")
    public Result<List<Map<String, Object>>> getAllRecharges() {
        try {
            List<Recharge> recharges = rechargeService.selectAll();
            List<Map<String, Object>> result = new ArrayList<>();
            SimpleDateFormat sdf  = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");
            for (Recharge r : recharges) {
                Map<String, Object> item = new HashMap<>();
                item.put("rechargeId",      r.getRechargeId());
                item.put("memberAccount",   r.getMemberAccount());
                item.put("rechargeType",    r.getRechargeType());
                item.put("rechargeAmount",  r.getRechargeAmount());
                item.put("rechargeDuration",r.getRechargeDuration());
                item.put("rechargeDate",    sdf.format(r.getRechargeDate()));
                item.put("paymentMethod",   r.getPaymentMethod());
                item.put("paymentStatus",   r.getPaymentStatus());
                item.put("newExpireDate",   sdf2.format(r.getNewExpireDate()));
                result.add(item);
            }
            return Result.success(result);
        } catch (Exception e) {
            logger.error("Error retrieving all recharge records", e);
            return Result.error("获取充值记录失败");
        }
    }

    /** 获取充值统计信息 */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getRechargeStatistics() {
        try {
            Map<String, Object> stats = new HashMap<>();
            Integer totalCount   = rechargeService.countRecharges();
            Integer successCount = rechargeService.countSuccessfulRecharges();
            Double  totalAmount  = rechargeService.sumRechargeAmount();
            Double  successAmt   = rechargeService.sumSuccessfulRechargeAmount();
            stats.put("totalCount",   totalCount);
            stats.put("successCount", successCount);
            stats.put("totalAmount",  String.format("%.2f", totalAmount));
            stats.put("successAmount",String.format("%.2f", successAmt));
            stats.put("pendingCount", totalCount - successCount);
            stats.put("pendingAmount",String.format("%.2f", totalAmount - successAmt));
            return Result.success(stats);
        } catch (Exception e) {
            logger.error("Error retrieving recharge statistics", e);
            return Result.error("获取统计信息失败");
        }
    }

    /** 获取成功充值记录（已到账） */
    @GetMapping("/successful")
    public Result<List<Map<String, Object>>> getSuccessfulRecharges() {
        try {
            List<Recharge> recharges = rechargeService.selectSuccessfulRecharges();
            List<Map<String, Object>> result = new ArrayList<>();
            SimpleDateFormat sdf  = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");
            for (Recharge r : recharges) {
                Map<String, Object> item = new HashMap<>();
                item.put("rechargeId",    r.getRechargeId());
                item.put("memberAccount", r.getMemberAccount());
                item.put("rechargeType",  r.getRechargeType());
                item.put("rechargeAmount",r.getRechargeAmount());
                item.put("rechargeDate",  sdf.format(r.getRechargeDate()));
                item.put("paymentMethod", r.getPaymentMethod());
                item.put("newExpireDate", sdf2.format(r.getNewExpireDate()));
                result.add(item);
            }
            return Result.success(result);
        } catch (Exception e) {
            logger.error("Error retrieving successful recharge records", e);
            return Result.error("获取已到账充值记录失败");
        }
    }
}
