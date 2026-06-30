package com.frankxie.controller;

import com.frankxie.pojo.Member;
import com.frankxie.service.MemberService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import java.util.concurrent.ConcurrentHashMap;
import com.frankxie.mapper.MemberMapper;
import com.frankxie.service.NotificationService;
import com.frankxie.pojo.Notification;
import java.util.concurrent.atomic.AtomicInteger;

@Controller
@RequestMapping("/member")
public class MemberController {

    private static final Logger logger = LoggerFactory.getLogger(MemberController.class);

    private final MemberService memberService;
    private final MemberMapper memberMapper;
    private final NotificationService notificationService;

    public MemberController(MemberService memberService, MemberMapper memberMapper,
            NotificationService notificationService) {
        this.memberService = memberService;
        this.memberMapper = memberMapper;
        this.notificationService = notificationService;
    }

    // 查询会员
    @GetMapping("/selMember")
    public String selectMember(Model model) {
        try {
            List<Member> memberList = memberService.findAll();
            model.addAttribute("memberList", memberList);
            logger.info("Successfully retrieved member list, size: {}", memberList.size());
            return "selectMember";
        } catch (Exception e) {
            logger.error("Error retrieving member list", e);
            model.addAttribute("errorMessage", "Failed to load member list.");
            return "error";
        }
    }

    // 跳转新增会员页面
    @GetMapping("/toAddMember")
    public String toAddMember(Model model) {
        model.addAttribute("member", new Member()); // 为表单提供空对象
        return "addMember";
    }

    // 新增会员
    @PostMapping("/addMember")
    public String addMember(@ModelAttribute("member") Member member,
            @RequestParam(value = "cardExpireDate", required = false) String cardExpireDateStr,
            RedirectAttributes redirectAttributes) {
        try {
            // 会员账号&卡号随机生成
            Random random = new Random();
            String accountPrefix = "2025";
            StringBuilder accountBuilder = new StringBuilder(accountPrefix);
            for (int i = 0; i < 6; i++) {
                accountBuilder.append(random.nextInt(10));
            }
            String memberAccount = accountBuilder.toString();

            // 初始密码
            String password = "123456";

            // 获取当前日期
            LocalDate currentDate = LocalDate.now();
            Date beginDate = java.sql.Date.valueOf(currentDate);

            // 设置会员卡到期时间
            Date expireDate;
            if (cardExpireDateStr != null && !cardExpireDateStr.isEmpty()) {
                try {
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                    expireDate = dateFormat.parse(cardExpireDateStr);
                } catch (ParseException e) {
                    logger.error("Error parsing date: {}", cardExpireDateStr, e);
                    Calendar calendar = Calendar.getInstance();
                    calendar.add(Calendar.YEAR, 1);
                    expireDate = calendar.getTime();
                }
            } else {
                Calendar calendar = Calendar.getInstance();
                calendar.add(Calendar.YEAR, 1);
                expireDate = calendar.getTime();
            }

            // 设置会员信息
            member.setMemberAccount(memberAccount);
            member.setMemberPassword(password);
            member.setCardBeginDate(beginDate);
            member.setCardExpireDate(expireDate);

            memberService.insertMember(member);
            redirectAttributes.addFlashAttribute("successMessage", "会员添加成功，会员卡号: " + memberAccount);
            logger.info("Member added successfully with account: {}", memberAccount);
        } catch (Exception e) {
            logger.error("Error adding member", e);
            redirectAttributes.addFlashAttribute("errorMessage", "添加会员失败: " + e.getMessage());
        }
        return "redirect:/member/selMember";
    }

    // 删除会员
    @GetMapping("/delMember/{memberAccount}")
    public String deleteMember(@PathVariable("memberAccount") String memberAccount,
            RedirectAttributes redirectAttributes) {
        try {
            memberService.deleteByMemberAccount(memberAccount);
            redirectAttributes.addFlashAttribute("successMessage", "Member deleted successfully.");
            logger.info("Member deleted with account: {}", memberAccount);
        } catch (Exception e) {
            logger.error("Error deleting member with account: {}", memberAccount, e);
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete member.");
        }
        return "redirect:/member/selMember";
    }

    // 跳转会员修改页面
    @GetMapping("/toUpdateMember/{memberAccount}")
    public String toUpdateMember(@PathVariable("memberAccount") String memberAccount, Model model) {
        try {
            List<Member> memberList = memberService.selectByMemberAccount(memberAccount);
            if (memberList != null && !memberList.isEmpty()) {
                model.addAttribute("member", memberList.get(0)); // 假设返回单个对象
                logger.info("Navigated to update page for member account: {}", memberAccount);
            } else {
                model.addAttribute("errorMessage", "Member not found.");
                logger.warn("Member not found with account: {}", memberAccount);
                return "error";
            }
            return "updateMember";
        } catch (Exception e) {
            logger.error("Error navigating to update page for member account: {}", memberAccount, e);
            model.addAttribute("errorMessage", "Failed to load member data.");
            return "error";
        }
    }

    // 修改会员信息
    @PostMapping("/updateMember")
    public String updateMember(@ModelAttribute Member member,
            @RequestParam(value = "cardExpireDate", required = false) String cardExpireDateStr,
            RedirectAttributes redirectAttributes) {
        try {
            // 处理到期日期
            if (cardExpireDateStr != null && !cardExpireDateStr.isEmpty()) {
                try {
                    // 将字符串日期转换为 Date 对象
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                    dateFormat.setLenient(false); // 严格模式
                    Date expireDate = dateFormat.parse(cardExpireDateStr);
                    member.setCardExpireDate(expireDate);
                } catch (ParseException e) {
                    logger.error("Error parsing date: {}", cardExpireDateStr, e);
                    // 如果转换失败，保持原有日期不变
                    List<Member> existingMembers = memberService.selectByMemberAccount(member.getMemberAccount());
                    if (!existingMembers.isEmpty()) {
                        member.setCardExpireDate(existingMembers.get(0).getCardExpireDate());
                    }
                }
            } else {
                // 如果没有提供日期，保持原有日期不变
                List<Member> existingMembers = memberService.selectByMemberAccount(member.getMemberAccount());
                if (!existingMembers.isEmpty()) {
                    member.setCardExpireDate(existingMembers.get(0).getCardExpireDate());
                }
            }

            memberService.updateMemberByMemberAccount(member);
            redirectAttributes.addFlashAttribute("successMessage", "会员信息更新成功");
            logger.info("Member updated with account: {}", member.getMemberAccount());
        } catch (Exception e) {
            logger.error("Error updating member with account: {}", member.getMemberAccount(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "更新会员信息失败: " + e.getMessage());
        }
        return "redirect:/member/selMember";
    }

    // 跳转会员卡查询页面
    @GetMapping("/toSelByCard")
    public String toSelectByCardId() {
        return "selectByMemberAccount";
    }

    // 根据会员卡号查询 (GET 方法)
    @GetMapping("/selByCard")
    public String selectByCardId(Model model,
            @RequestParam(value = "memberAccount", required = false) String memberAccount) {
        try {
            if (memberAccount != null) {
                List<Member> memberList = memberService.selectByMemberAccount(memberAccount);
                if (memberList != null && !memberList.isEmpty()) {
                    model.addAttribute("memberList", memberList);
                    logger.info("Member found with account: {}", memberAccount);
                } else {
                    String message = "会员卡号不存在！";
                    model.addAttribute("noMessage", message);
                    logger.warn("Member not found with account: {}", memberAccount);
                }
            }
            return "selectByMemberAccount";
        } catch (Exception e) {
            logger.error("Error searching member with account: {}", memberAccount, e);
            model.addAttribute("errorMessage", "Failed to search member.");
            return "selectByMemberAccount";
        }
    }

    // 根据会员卡号查询 (POST 方法 - 新增)
    @PostMapping("/selByCard")
    public String selectByCardIdPost(Model model,
            @RequestParam(value = "memberAccount", required = false) String memberAccount) {
        try {
            if (memberAccount != null) {
                List<Member> memberList = memberService.selectByMemberAccount(memberAccount);
                if (memberList != null && !memberList.isEmpty()) {
                    model.addAttribute("memberList", memberList);
                    logger.info("Member found with account: {}", memberAccount);
                } else {
                    String message = "会员卡号不存在！";
                    model.addAttribute("noMessage", message);
                    logger.warn("Member not found with account: {}", memberAccount);
                }
            }
            return "selectByMemberAccount";
        } catch (Exception e) {
            logger.error("Error searching member with account: {}", memberAccount, e);
            model.addAttribute("errorMessage", "Failed to search member.");
            return "selectByMemberAccount";
        }
    }

    // 查询即将到期会员
    @GetMapping("/expiring")
    public String findExpiringMembers(Model model,
            @RequestParam(value = "days", defaultValue = "30") int days) {
        try {
            if (days <= 0) {
                days = 30; // 使用默认值
            }

            List<Member> expiringMembers = memberService.findExpiringMembers(days);
            model.addAttribute("expiringMembers", expiringMembers);
            model.addAttribute("days", days);
            logger.info("Retrieved {} members with cards expiring in the next {} days",
                    expiringMembers.size(), days);
            return "expiringMembers";
        } catch (Exception e) {
            logger.error("Error retrieving expiring members", e);
            model.addAttribute("errorMessage", "获取即将到期会员信息失败: " + e.getMessage());
            return "error";
        }
    }

    // 处理发送会员到期提醒
    @PostMapping("/sendReminder")
    @ResponseBody
    public Object sendExpirationReminder(
            @RequestParam("memberAccount") String memberAccount,
            @RequestParam("message") String message,
            HttpServletRequest request) {
        try {
            logger.info("收到发送提醒请求: memberAccount={}, message={}", memberAccount, message);

            if (memberAccount == null) {
                logger.warn("发送提醒失败: 会员账号为空");
                return new HashMap<String, Object>() {
                    {
                        put("success", false);
                        put("message", "会员账号不能为空");
                    }
                };
            }

            // 查找会员信息
            List<Member> members = memberService.selectByMemberAccount(memberAccount);
            if (members == null || members.isEmpty()) {
                logger.warn("Cannot send reminder: member not found with account {}", memberAccount);
                return new HashMap<String, Object>() {
                    {
                        put("success", false);
                        put("message", "会员不存在");
                    }
                };
            }

            Member member = members.get(0);
            logger.info("找到会员: {}, 电话: {}", member.getMemberName(), member.getMemberPhone());

            try {
                // 创建通知实体并保存到数据库
                Notification notification = new Notification();
                notification.setNotificationType("expiration");
                notification.setNotificationTitle("会员卡到期提醒");
                notification.setNotificationContent(message);
                notification.setMemberAccount(memberAccount);

                logger.debug("准备保存通知: {}", notification);

                boolean result = notificationService.addNotification(notification);

                logger.info("通知保存结果: {}", result);

                if (result) {
                    logger.info("Successfully sent reminder to member: {}, phone: {}",
                            memberAccount, member.getMemberPhone());

                    return new HashMap<String, Object>() {
                        {
                            put("success", true);
                            put("message", "提醒已成功发送");
                        }
                    };
                } else {
                    logger.error("Failed to save notification to database for member: {}", memberAccount);
                    return new HashMap<String, Object>() {
                        {
                            put("success", false);
                            put("message", "系统错误：无法保存通知");
                        }
                    };
                }
            } catch (Exception e) {
                logger.error("保存通知时发生错误: {}", e.getMessage(), e);
                return new HashMap<String, Object>() {
                    {
                        put("success", false);
                        put("message", "保存通知失败: " + e.getMessage());
                        put("error", e.getClass().getName());
                    }
                };
            }
        } catch (Exception e) {
            logger.error("Error sending reminder to member {}: {}", memberAccount, e.getMessage(), e);
            return new HashMap<String, Object>() {
                {
                    put("success", false);
                    put("message", "发送失败: " + e.getMessage());
                    put("error", e.getClass().getName());
                    put("stackTrace", e.getStackTrace());
                }
            };
        }
    }

    // 批量发送到期提醒给即将到期会员
    @PostMapping("/sendBatchReminders")
    @ResponseBody
    public Object sendBatchReminders(
            @RequestParam(value = "days", defaultValue = "30") Integer days,
            @RequestParam(value = "messageTemplate", required = false) String messageTemplate) {
        try {
            logger.info("收到批量发送提醒请求，筛选{}天内到期的会员", days);

            // 获取即将到期会员列表
            List<Member> expiringMembers = memberService.findExpiringMembers(days);

            if (expiringMembers.isEmpty()) {
                logger.info("没有找到即将到期的会员");
                return new HashMap<String, Object>() {
                    {
                        put("success", true);
                        put("message", "当前没有即将到期的会员");
                        put("count", 0);
                    }
                };
            }

            logger.info("找到 {} 位即将到期的会员", expiringMembers.size());

            // 默认消息模板
            if (messageTemplate == null || messageTemplate.trim().isEmpty()) {
                messageTemplate = "尊敬的{name}会员，您好！\n\n您的会员卡将于{expireDate}到期，为了不影响您的训练体验，请及时续费。\n\n感谢您对我们搏击俱乐部的支持！";
            }

            final List<String> successList = new ArrayList<>();
            final List<String> failList = new ArrayList<>();
            final AtomicInteger successCount = new AtomicInteger(0);
            final AtomicInteger failCount = new AtomicInteger(0);

            // 为每个会员发送通知
            for (Member member : expiringMembers) {
                try {
                    // 准备消息内容，替换模板变量
                    String personalized = messageTemplate
                            .replace("{name}", member.getMemberName())
                            .replace("{expireDate}",
                                    new SimpleDateFormat("yyyy-MM-dd").format(member.getCardExpireDate()));

                    // 创建通知对象
                    Notification notification = new Notification();
                    notification.setNotificationType("expiration");
                    notification.setNotificationTitle("会员卡即将到期");
                    notification.setNotificationContent(personalized);
                    notification.setMemberAccount(member.getMemberAccount());

                    // 保存通知
                    boolean result = notificationService.addNotification(notification);

                    if (result) {
                        successCount.incrementAndGet();
                        successList.add(member.getMemberName() + "(" + member.getMemberAccount() + ")");
                        logger.info("成功发送提醒给会员: {}", member.getMemberAccount());
                    } else {
                        failCount.incrementAndGet();
                        failList.add(member.getMemberName() + "(" + member.getMemberAccount() + ")");
                        logger.error("发送提醒失败，会员: {}", member.getMemberAccount());
                    }
                } catch (Exception e) {
                    failCount.incrementAndGet();
                    failList.add(member.getMemberName() + "(" + member.getMemberAccount() + ")");
                    logger.error("为会员 {} 发送通知时出错: {}", member.getMemberAccount(), e.getMessage());
                }
            }

            return new HashMap<String, Object>() {
                {
                    put("success", true);
                    put("message", String.format("批量发送完成: %d 成功, %d 失败", successCount.get(), failCount.get()));
                    put("totalCount", expiringMembers.size());
                    put("successCount", successCount.get());
                    put("failCount", failCount.get());
                    put("successList", successList);
                    put("failList", failList);
                }
            };

        } catch (Exception e) {
            logger.error("批量发送提醒时发生错误: {}", e.getMessage(), e);
            return new HashMap<String, Object>() {
                {
                    put("success", false);
                    put("message", "批量发送失败: " + e.getMessage());
                    put("error", e.getClass().getName());
                }
            };
        }
    }
}
