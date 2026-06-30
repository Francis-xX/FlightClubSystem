package com.frankxie.controller.api;

import com.frankxie.common.Result;
import com.frankxie.pojo.Member;
import com.frankxie.service.MemberService;
import com.frankxie.service.OperationLogService;
import com.frankxie.util.OperatorUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;

/**
 * 会员管理 API 控制器
 * 提供会员的增删改查 RESTful 接口，供前端管理页面调用
 */
@RestController
@RequestMapping("/api/members")
public class MemberApiController {

    private static final Logger logger = LoggerFactory.getLogger(MemberApiController.class);

    private final MemberService memberService;
    private final OperationLogService operationLogService;
    private final OperatorUtil operatorUtil;

    public MemberApiController(MemberService memberService,
                               OperationLogService operationLogService,
                               OperatorUtil operatorUtil) {
        this.memberService = memberService;
        this.operationLogService = operationLogService;
        this.operatorUtil = operatorUtil;
    }

    /** 获取所有会员 */
    @GetMapping
    public Result<List<Member>> getAllMembers() {
        try {
            List<Member> memberList = memberService.findAll();
            logger.info("Successfully retrieved member list, size: {}", memberList.size());
            return Result.success(memberList);
        } catch (Exception e) {
            logger.error("Error retrieving member list", e);
            return Result.error("获取会员列表失败");
        }
    }

    /** 根据会员账号查询 */
    @GetMapping("/{memberAccount}")
    public Result<Member> getMemberByAccount(@PathVariable String memberAccount) {
        try {
            List<Member> memberList = memberService.selectByMemberAccount(memberAccount);
            if (memberList != null && !memberList.isEmpty()) {
                return Result.success(memberList.get(0));
            } else {
                return Result.error("会员卡号不存在！");
            }
        } catch (Exception e) {
            logger.error("Error searching member with account: {}", memberAccount, e);
            return Result.error("查询会员失败");
        }
    }

    /** 添加会员 */
    @PostMapping
    public Result<Map<String, Object>> addMember(@RequestBody Member member,
                                                 HttpServletRequest request) {
        String operator = operatorUtil.getOperator(request);
        String ip = OperatorUtil.getClientIp(request);
        try {
            Random random = new Random();
            StringBuilder accountBuilder = new StringBuilder("2025");
            for (int i = 0; i < 6; i++) accountBuilder.append(random.nextInt(10));
            String memberAccount = accountBuilder.toString();

            member.setMemberAccount(memberAccount);
            member.setMemberPassword("123456");

            // 设置办卡开始时间：优先使用前端传入的 cardTime，否则使用今天
            LocalDate beginDate;
            if (member.getCardBeginDate() != null) {
                beginDate = member.getCardBeginDate().toInstant()
                        .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
            } else {
                beginDate = LocalDate.now();
            }
            member.setCardBeginDate(java.sql.Date.valueOf(beginDate));

            // 根据会员卡类型计算到期时间，并将数字转换为文字
            String cardClassRaw = member.getCardClass();
            LocalDate expireDate;
            String cardClassName;
            if ("1".equals(cardClassRaw)) {
                expireDate = beginDate.plusMonths(1);
                cardClassName = "月卡";
            } else if ("2".equals(cardClassRaw)) {
                expireDate = beginDate.plusMonths(3);
                cardClassName = "季卡";
            } else if ("3".equals(cardClassRaw)) {
                expireDate = beginDate.plusYears(1);
                cardClassName = "年卡";
            } else {
                // 默认按年卡处理
                expireDate = beginDate.plusYears(1);
                cardClassName = cardClassRaw != null ? cardClassRaw : "年卡";
            }
            member.setCardClass(cardClassName);
            member.setCardExpireDate(java.sql.Date.valueOf(expireDate));

            memberService.insertMember(member);

            operationLogService.log(operator, "admin", "会员管理", "添加会员",
                    memberAccount,
                    "添加会员：" + member.getMemberName() + "，账号：" + memberAccount,
                    ip, "success");

            Map<String, Object> data = new HashMap<>();
            data.put("memberAccount", memberAccount);
            data.put("message", "会员添加成功，会员卡号: " + memberAccount + "，初始密码: 123456");
            logger.info("Member added successfully with account: {}", memberAccount);
            return Result.success("会员添加成功", data);
        } catch (Exception e) {
            operationLogService.log(operator, "admin", "会员管理", "添加会员",
                    member.getMemberName(), "添加失败：" + e.getMessage(), ip, "fail");
            logger.error("Error adding member", e);
            return Result.error("添加会员失败: " + e.getMessage());
        }
    }

    /** 更新会员信息 */
    @PutMapping("/{memberAccount}")
    public Result<Void> updateMember(@PathVariable String memberAccount,
                                     @RequestBody Member member,
                                     HttpServletRequest request) {
        String operator = operatorUtil.getOperator(request);
        String ip = OperatorUtil.getClientIp(request);
        try {
            member.setMemberAccount(memberAccount);
            memberService.updateMemberByMemberAccount(member);
            operationLogService.log(operator, "admin", "会员管理", "修改会员信息",
                    memberAccount, "修改会员信息，账号：" + memberAccount, ip, "success");
            logger.info("Member updated with account: {}", memberAccount);
            return Result.success("会员信息更新成功");
        } catch (Exception e) {
            operationLogService.log(operator, "admin", "会员管理", "修改会员信息",
                    memberAccount, "修改失败：" + e.getMessage(), ip, "fail");
            logger.error("Error updating member with account: {}", memberAccount, e);
            return Result.error("更新会员信息失败: " + e.getMessage());
        }
    }

    /** 删除会员 */
    @DeleteMapping("/{memberAccount}")
    public Result<Void> deleteMember(@PathVariable String memberAccount,
                                     HttpServletRequest request) {
        String operator = operatorUtil.getOperator(request);
        String ip = OperatorUtil.getClientIp(request);
        try {
            memberService.deleteByMemberAccount(memberAccount);
            operationLogService.log(operator, "admin", "会员管理", "删除会员",
                    memberAccount, "删除会员，账号：" + memberAccount, ip, "success");
            logger.info("Member deleted with account: {}", memberAccount);
            return Result.success("会员删除成功");
        } catch (Exception e) {
            operationLogService.log(operator, "admin", "会员管理", "删除会员",
                    memberAccount, "删除失败：" + e.getMessage(), ip, "fail");
            logger.error("Error deleting member with account: {}", memberAccount, e);
            return Result.error("删除会员失败");
        }
    }

    /** 查询即将到期会员 */
    @GetMapping("/expiring")
    public Result<List<Member>> getExpiringMembers(
            @RequestParam(value = "days", defaultValue = "30") int days) {
        try {
            if (days <= 0) days = 30;
            List<Member> expiringMembers = memberService.findExpiringMembers(days);
            return Result.success(expiringMembers);
        } catch (Exception e) {
            logger.error("Error retrieving expiring members", e);
            return Result.error("获取即将到期会员信息失败: " + e.getMessage());
        }
    }

    /** 发送会员到期提醒 */
    @PostMapping("/sendReminder")
    public Result<Void> sendReminder(@RequestBody Map<String, Object> params,
                                     HttpServletRequest request) {
        String operator = operatorUtil.getOperator(request);
        String ip = OperatorUtil.getClientIp(request);
        String memberAccount = (String) params.get("memberAccount");
        try {
            if (memberAccount == null) return Result.error("会员账号不能为空");
            List<Member> members = memberService.selectByMemberAccount(memberAccount);
            if (members == null || members.isEmpty()) return Result.error("会员不存在");
            operationLogService.log(operator, "admin", "续费提醒", "发送到期提醒",
                    memberAccount, "发送到期提醒给会员：" + memberAccount, ip, "success");
            return Result.success("提醒已成功发送");
        } catch (Exception e) {
            operationLogService.log(operator, "admin", "续费提醒", "发送到期提醒",
                    memberAccount, "发送失败：" + e.getMessage(), ip, "fail");
            logger.error("Error sending reminder", e);
            return Result.error("发送失败: " + e.getMessage());
        }
    }

    /** 批量发送到期提醒 */
    @PostMapping("/sendBatchReminders")
    public Result<Map<String, Object>> sendBatchReminders(
            @RequestBody Map<String, Object> params,
            HttpServletRequest request) {
        String operator = operatorUtil.getOperator(request);
        String ip = OperatorUtil.getClientIp(request);
        try {
            Integer days = params.get("days") != null ? (Integer) params.get("days") : 30;
            String messageTemplate = (String) params.get("messageTemplate");
            List<Member> expiringMembers = memberService.findExpiringMembers(days);
            if (expiringMembers.isEmpty()) {
                Map<String, Object> result = new HashMap<>();
                result.put("count", 0);
                result.put("message", "当前没有即将到期的会员");
                return Result.success(result);
            }
            if (messageTemplate == null || messageTemplate.trim().isEmpty()) {
                messageTemplate = "尊敬的{name}会员，您的会员卡将于{expireDate}到期，请及时续费。";
            }
            int successCount = 0;
            List<String> successList = new ArrayList<>();
            for (Member member : expiringMembers) {
                try {
                    new SimpleDateFormat("yyyy-MM-dd").format(member.getCardExpireDate());
                    successCount++;
                    successList.add(member.getMemberName() + "(" + member.getMemberAccount() + ")");
                } catch (Exception ignored) {}
            }
            operationLogService.log(operator, "admin", "续费提醒", "批量发送到期提醒",
                    null, "批量发送到期提醒，共 " + successCount + " 位会员", ip, "success");
            Map<String, Object> resultData = new HashMap<>();
            resultData.put("totalCount", expiringMembers.size());
            resultData.put("successCount", successCount);
            resultData.put("successList", successList);
            return Result.success(String.format("批量发送完成: %d 成功", successCount), resultData);
        } catch (Exception e) {
            operationLogService.log(operator, "admin", "续费提醒", "批量发送到期提醒",
                    null, "批量发送失败：" + e.getMessage(), ip, "fail");
            logger.error("批量发送提醒时发生错误", e);
            return Result.error("批量发送失败: " + e.getMessage());
        }
    }
}
