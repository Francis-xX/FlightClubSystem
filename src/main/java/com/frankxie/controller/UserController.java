package com.frankxie.controller;

import com.frankxie.pojo.ClassOrder;
import com.frankxie.pojo.ClassTable;
import com.frankxie.pojo.Member;
import com.frankxie.pojo.Notification;
import com.frankxie.service.ClassOrderService;
import com.frankxie.service.ClassTableService;
import com.frankxie.service.MemberService;
import com.frankxie.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession; // 使用 jakarta.servlet 而非 javax.servlet (Spring Boot 3.x)
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

@Controller
@RequestMapping("/user")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final ClassTableService classTableService;
    private final MemberService memberService;
    private final ClassOrderService classOrderService;
    private final NotificationService notificationService;

    public UserController(ClassTableService classTableService, MemberService memberService,
            ClassOrderService classOrderService, NotificationService notificationService) {
        this.classTableService = classTableService;
        this.memberService = memberService;
        this.classOrderService = classOrderService;
        this.notificationService = notificationService;
    }

    // 跳转个人信息页面
    @GetMapping("/toUserInfo")
    public String toUserInformation(Model model, HttpSession session) {
        try {
            Member member = (Member) session.getAttribute("user");
            if (member == null) {
                logger.warn("Unauthorized access to user information page");
                model.addAttribute("msg", "请先登录！");
                return "userLogin";
            }
            model.addAttribute("member", member);
            // 计算 BMI 并传递到前端（kg / m^2）
            if (member.getMemberHeight() != null && member.getMemberWeight() != null && member.getMemberHeight() > 0) {
                double bmi = member.getMemberWeight() / Math.pow(member.getMemberHeight() / 100.0, 2);
                model.addAttribute("bmi", bmi);
            }
            logger.info("Navigated to user information page for account: {}", member.getMemberAccount());
            return "userInformation";
        } catch (Exception e) {
            logger.error("Error navigating to user information page", e);
            model.addAttribute("msg", "加载个人信息时发生错误，请重新登录！");
            return "userLogin";
        }
    }

    // 跳转修改个人信息页面
    @GetMapping("/toUpdateInfo")
    public String toUpdateUserInformation(HttpSession session, Model model) {
        try {
            Member member = (Member) session.getAttribute("user");
            if (member == null) {
                logger.warn("Unauthorized access to update information page");
                model.addAttribute("msg", "请先登录！");
                return "userLogin";
            }
            model.addAttribute("member", member);
            logger.info("Navigated to update information page for account: {}", member.getMemberAccount());
            return "updateUserInformation";
        } catch (Exception e) {
            logger.error("Error navigating to update information page", e);
            model.addAttribute("msg", "加载修改页面时发生错误，请重新登录！");
            return "userLogin";
        }
    }

    // 修改个人信息
    @PostMapping("/updateInfo")
    public String updateUserInformation(HttpSession session, @ModelAttribute("member") Member member,
            RedirectAttributes redirectAttributes) {
        try {
            Member currentMember = (Member) session.getAttribute("user");
            if (currentMember == null) {
                logger.warn("Unauthorized attempt to update information");
                redirectAttributes.addFlashAttribute("msg", "请先登录！");
                return "redirect:/user/toUserInfo";
            }

            // 保留不可修改的字段
            member.setMemberAccount(currentMember.getMemberAccount());
            member.setCardClass(currentMember.getCardClass());
            member.setCardBeginDate(currentMember.getCardBeginDate());
            member.setCardExpireDate(currentMember.getCardExpireDate());

            memberService.updateMemberByMemberAccount(member);
            session.setAttribute("user", member); // 更新会话中的用户信息
            redirectAttributes.addFlashAttribute("successMessage", "个人信息更新成功！");
            logger.info("User information updated for account: {}", currentMember.getMemberAccount());
        } catch (Exception e) {
            logger.error("Error updating user information for account: {}", member.getMemberAccount(), e);
            redirectAttributes.addFlashAttribute("errorMessage", "更新个人信息失败，请重试！");
        }
        return "redirect:/user/toUserInfo";
    }

    // 跳转我的课程页面
    @GetMapping("/toUserClass")
    public String toUserClass(Model model, HttpSession session) {
        try {
            Member member = (Member) session.getAttribute("user");
            if (member == null) {
                logger.warn("Unauthorized access to user class page");
                model.addAttribute("msg", "请先登录！");
                return "userLogin";
            }
            model.addAttribute("member", member);
            String memberAccount = member.getMemberAccount();
            List<ClassOrder> classOrderList = classOrderService.selectClassOrderByMemberAccount(memberAccount);
            model.addAttribute("classOrderList", classOrderList);
            logger.info("Navigated to user class page for account: {}", memberAccount);
            return "userClass";
        } catch (Exception e) {
            logger.error("Error navigating to user class page", e);
            model.addAttribute("msg", "加载课程页面时发生错误，请重新登录！");
            return "userLogin";
        }
    }

    // 退课
    @GetMapping("/delUserClass/{classOrderId}")
    public String deleteUserClass(@PathVariable("classOrderId") Integer classOrderId,
            RedirectAttributes redirectAttributes) {
        try {
            classOrderService.deleteByClassOrderId(classOrderId);
            redirectAttributes.addFlashAttribute("successMessage", "退课成功！");
            logger.info("Class order deleted with ID: {}", classOrderId);
        } catch (Exception e) {
            logger.error("Error deleting class order with ID: {}", classOrderId, e);
            redirectAttributes.addFlashAttribute("errorMessage", "退课失败，请重试！");
        }
        return "redirect:/user/toUserClass";
    }

    // 跳转报名选课页面
    @GetMapping("/toApplyClass")
    public String toUserApplyClass(Model model, HttpSession session) {
        try {
            Member member = (Member) session.getAttribute("user");
            if (member == null) {
                logger.warn("Unauthorized access to apply class page");
                model.addAttribute("msg", "请先登录！");
                return "userLogin";
            }
            List<ClassTable> classList = classTableService.findAll();
            model.addAttribute("member", member);
            model.addAttribute("classList", classList);
            logger.info("Navigated to apply class page for account: {}", member.getMemberAccount());
            return "userApplyClass";
        } catch (Exception e) {
            logger.error("Error navigating to apply class page", e);
            model.addAttribute("msg", "加载选课页面时发生错误，请重新登录！");
            return "userLogin";
        }
    }

    // 报名选课
    @GetMapping("/applyClass")
    public String userApplyClass(@RequestParam("classId") Integer classId, Model model,
            HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            Member member = (Member) session.getAttribute("user");
            if (member == null) {
                logger.warn("Unauthorized attempt to apply for class");
                redirectAttributes.addFlashAttribute("msg", "请先登录！");
                return "redirect:/user/toApplyClass";
            }

            ClassTable classTable = classTableService.selectByClassId(classId);
            if (classTable == null) {
                logger.warn("Class not found with ID: {}", classId);
                redirectAttributes.addFlashAttribute("errorMessage", "课程不存在！");
                return "redirect:/user/toApplyClass";
            }

            Integer classId1 = classTable.getClassId();
            String className = classTable.getClassName();
            String coach = classTable.getCoach();
            String classBegin = classTable.getClassBegin();
            String memberName = member.getMemberName();
            String memberAccount = member.getMemberAccount();

            ClassOrder classOrder = new ClassOrder(classId1, className, coach, memberName, memberAccount, classBegin);
            ClassOrder existingOrder = classOrderService.selectMemberByClassIdAndMemberAccount(classId1, memberAccount);

            if (existingOrder == null) {
                classOrderService.insertClassOrder(classOrder);
                redirectAttributes.addFlashAttribute("successMessage", "选课成功！");
                logger.info("Class applied successfully for member account: {} and class ID: {}", memberAccount,
                        classId);
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "您已报名此课程！");
                logger.warn("Duplicate class application for member account: {} and class ID: {}", memberAccount,
                        classId);
            }
        } catch (Exception e) {
            logger.error("Error applying class for class ID: {}", classId, e);
            redirectAttributes.addFlashAttribute("errorMessage", "选课失败，请重试！");
        }
        return "redirect:/user/toUserClass";
    }

    // 添加获取会员通知的API
    @GetMapping("/notifications")
    @ResponseBody
    public Object getNotifications(HttpSession session, HttpServletRequest request) {
        try {
            // 从会话中获取会员信息
            Member member = (Member) session.getAttribute("user");
            String memberAccount = null;

            if (member != null) {
                memberAccount = member.getMemberAccount();
                logger.info("从会话中获取到会员信息: {}, 账号: {}", member.getMemberName(), memberAccount);
            } else {
                // 如果user对象不存在，尝试从memberAccount属性获取
                memberAccount = (String) session.getAttribute("memberAccount");
                logger.info("从会话属性中获取会员账号: {}", memberAccount);
            }

            if (memberAccount == null) {
                logger.warn("Failed to get notifications: No member account found in session");
                return new HashMap<String, Object>() {
                    {
                        put("success", false);
                        put("message", "未登录或会话已过期");
                    }
                };
            }

            logger.info("Retrieving notifications for member account: {}", memberAccount);

            try {
                // 从数据库获取通知
                List<Notification> notifications = notificationService.findByMemberAccount(memberAccount);
                logger.info("从数据库获取到 {} 条通知", notifications.size());

                // 转换为前端格式
                List<Map<String, Object>> notificationsList = notificationService
                        .convertNotificationsForFrontend(notifications);
                logger.debug("转换为前端格式后的通知列表: {}", notificationsList);

                return new HashMap<String, Object>() {
                    {
                        put("success", true);
                        put("notifications", notificationsList);
                        put("count", notificationsList.size());
                    }
                };
            } catch (Exception e) {
                logger.error("获取通知列表时发生错误: {}", e.getMessage(), e);
                return new HashMap<String, Object>() {
                    {
                        put("success", false);
                        put("message", "获取通知列表失败: " + e.getMessage());
                        put("error", e.getClass().getName());
                    }
                };
            }
        } catch (Exception e) {
            logger.error("获取通知时发生未知错误: {}", e.getMessage(), e);
            return new HashMap<String, Object>() {
                {
                    put("success", false);
                    put("message", "获取通知失败: " + e.getMessage());
                    put("error", e.getClass().getName());
                    put("stackTrace", e.getStackTrace());
                }
            };
        }
    }

    // 标记通知为已读
    @PostMapping("/notification/markAsRead")
    @ResponseBody
    public Object markNotificationAsRead(@RequestParam("id") Integer id) {
        try {
            logger.info("Marking notification as read: {}", id);
            boolean result = notificationService.markAsRead(id);

            return new HashMap<String, Object>() {
                {
                    put("success", result);
                    put("message", result ? "已标记为已读" : "标记失败");
                }
            };
        } catch (Exception e) {
            logger.error("Error marking notification as read", e);
            return new HashMap<String, Object>() {
                {
                    put("success", false);
                    put("message", "操作失败: " + e.getMessage());
                }
            };
        }
    }

    // 标记所有通知为已读
    @PostMapping("/notification/markAllAsRead")
    @ResponseBody
    public Object markAllNotificationsAsRead(HttpSession session) {
        try {
            Member member = (Member) session.getAttribute("user");
            if (member == null) {
                return new HashMap<String, Object>() {
                    {
                        put("success", false);
                        put("message", "未登录");
                    }
                };
            }

            String memberAccount = member.getMemberAccount();
            logger.info("Marking all notifications as read for member: {}", memberAccount);

            boolean result = notificationService.markAllAsRead(memberAccount);

            return new HashMap<String, Object>() {
                {
                    put("success", result);
                    put("message", result ? "已全部标记为已读" : "操作失败");
                }
            };
        } catch (Exception e) {
            logger.error("Error marking all notifications as read", e);
            return new HashMap<String, Object>() {
                {
                    put("success", false);
                    put("message", "操作失败: " + e.getMessage());
                }
            };
        }
    }

    // 删除通知
    @PostMapping("/notification/delete")
    @ResponseBody
    public Object deleteNotification(@RequestParam("id") Integer id, HttpSession session) {
        try {
            Member member = (Member) session.getAttribute("user");
            if (member == null) {
                return new HashMap<String, Object>() {
                    {
                        put("success", false);
                        put("message", "未登录");
                    }
                };
            }

            logger.info("Deleting notification: {}", id);
            // 首先查询通知确保属于当前会员
            Notification notification = notificationService.findById(id);
            if (notification == null) {
                return new HashMap<String, Object>() {
                    {
                        put("success", false);
                        put("message", "通知不存在");
                    }
                };
            }

            // 验证通知所有者
            if (!notification.getMemberAccount().equals(member.getMemberAccount())) {
                logger.warn("Unauthorized deletion attempt: notification {} belongs to member {}, but request from {}",
                        id, notification.getMemberAccount(), member.getMemberAccount());
                return new HashMap<String, Object>() {
                    {
                        put("success", false);
                        put("message", "无权操作此通知");
                    }
                };
            }

            boolean result = notificationService.deleteById(id);

            return new HashMap<String, Object>() {
                {
                    put("success", result);
                    put("message", result ? "通知已删除" : "删除失败");
                }
            };
        } catch (Exception e) {
            logger.error("Error deleting notification", e);
            return new HashMap<String, Object>() {
                {
                    put("success", false);
                    put("message", "操作失败: " + e.getMessage());
                }
            };
        }
    }
}
