package com.frankxie.controller;

import com.frankxie.pojo.Admin;
import com.frankxie.pojo.Member;
import com.frankxie.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.servlet.http.HttpSession; // 使用 jakarta.servlet 而非 javax.servlet (Spring Boot 3.x)
import java.util.List;

@Controller
public class LoginController {

    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);

    private final MemberService memberService;
    private final AdminService adminService;
    private final EmployeeService employeeService;
    private final EquipmentService equipmentService;
    private final LoginSecurityService loginSecurityService;

    public LoginController(MemberService memberService, AdminService adminService,
            EmployeeService employeeService, EquipmentService equipmentService,
            LoginSecurityService loginSecurityService) {
        this.memberService = memberService;
        this.adminService = adminService;
        this.employeeService = employeeService;
        this.equipmentService = equipmentService;
        this.loginSecurityService = loginSecurityService;
    }

    // 主页、跳转管理员登录页面
    @GetMapping("/")
    public String toAdminLogin() {
        return "login";
    }

    // 跳转会员登录页面
    @GetMapping("/toUserLogin")
    public String toUserLogin() {
        return "userLogin";
    }

    // 管理员登录
    @PostMapping("/adminLogin")
    public String adminLogin(@ModelAttribute("admin") Admin admin, Model model, HttpSession session) {
        try {
            // 检查账号是否存在
            if (admin.getAdminAccount() == null) {
                model.addAttribute("msg", "请输入管理员账号！");
                return "login";
            }

            // 检查账号是否被锁定
            if (loginSecurityService.isAdminAccountLocked(admin.getAdminAccount())) {
                // 尝试解锁账号（如果锁定时间已过期）
                boolean unlocked = loginSecurityService.checkAndUnlockAdminAccount(admin.getAdminAccount());
                if (!unlocked) {
                    model.addAttribute("msg", "账号已被锁定，请稍后再试或联系系统管理员！");
                    logger.warn("Locked admin account attempted login: {}", admin.getAdminAccount());
                    return "login";
                }
            }

            Admin admin1 = adminService.adminLogin(admin);
            if (admin1 != null) {
                // 登录成功，重置失败次数
                loginSecurityService.resetAdminLoginFailures(admin.getAdminAccount());

                // 会员人数
                Integer memberTotal = memberService.selectTotalCount();
                model.addAttribute("memberTotal", memberTotal);
                session.setAttribute("memberTotal", memberTotal);

                // 员工人数
                Integer employeeTotal = employeeService.selectTotalCount();
                model.addAttribute("employeeTotal", employeeTotal);
                session.setAttribute("employeeTotal", employeeTotal);

                // 俱乐部总人数
                Integer humanTotal = memberTotal + employeeTotal;
                model.addAttribute("humanTotal", humanTotal);
                session.setAttribute("humanTotal", humanTotal);

                // 器材数
                Integer equipmentTotal = equipmentService.selectTotalCount();
                model.addAttribute("equipmentTotal", equipmentTotal);
                session.setAttribute("equipmentTotal", equipmentTotal);

                // 查询即将到期的会员数量（30天内）
                List<Member> expiringMembers = memberService.findExpiringMembers(30);
                model.addAttribute("expiringMembersCount", expiringMembers.size());

                // 记录管理员登录信息
                session.setAttribute("admin", admin1);
                logger.info("Admin login successful for account: {}", admin.getAdminAccount());
                return "adminMain";
            } else {
                // 登录失败，增加失败次数
                boolean locked = loginSecurityService.handleAdminLoginFailure(admin.getAdminAccount());

                if (locked) {
                    model.addAttribute("msg", "登录失败次数过多，账号已被锁定，请稍后再试！");
                } else {
                    model.addAttribute("msg", "您输入的账号或密码有误，请重新输入！");
                }

                logger.warn("Admin login failed for account: {}", admin.getAdminAccount());
                return "login";
            }
        } catch (Exception e) {
            logger.error("Error during admin login for account: {}",
                    admin.getAdminAccount() != null ? admin.getAdminAccount() : "unknown", e);
            model.addAttribute("msg", "登录过程中发生错误，请稍后再试！");
            return "login";
        }
    }

    // 会员登录
    @PostMapping("/userLogin")
    public String userLogin(@ModelAttribute("member") Member member, Model model, HttpSession session) {
        try {
            // 检查账号是否存在
            if (member.getMemberAccount() == null) {
                model.addAttribute("msg", "请输入会员账号！");
                return "userLogin";
            }

            // 检查账号是否被锁定
            if (loginSecurityService.isMemberAccountLocked(member.getMemberAccount())) {
                // 尝试解锁账号（如果锁定时间已过期）
                boolean unlocked = loginSecurityService.checkAndUnlockMemberAccount(member.getMemberAccount());
                if (!unlocked) {
                    model.addAttribute("msg", "账号已被锁定，请稍后再试或联系管理员！");
                    logger.warn("Locked member account attempted login: {}", member.getMemberAccount());
                    return "userLogin";
                }
            }

            Member member1 = memberService.userLogin(member);
            if (member1 != null) {
                // 登录成功，重置失败次数
                loginSecurityService.resetMemberLoginFailures(member.getMemberAccount());

                model.addAttribute("member", member1);
                session.setAttribute("user", member1);
                // 将会员账号存储到会话中，用于通知系统
                session.setAttribute("memberAccount", member1.getMemberAccount());
                logger.info("User login successful for account: {}", member.getMemberAccount());
                return "userMain";
            } else {
                // 登录失败，增加失败次数
                boolean locked = loginSecurityService.handleMemberLoginFailure(member.getMemberAccount());

                if (locked) {
                    model.addAttribute("msg", "登录失败次数过多，账号已被锁定，请稍后再试！");
                } else {
                    model.addAttribute("msg", "您输入的账号或密码有误，请重新输入！");
                }

                logger.warn("User login failed for account: {}", member.getMemberAccount());
                return "userLogin";
            }
        } catch (Exception e) {
            logger.error("Error during user login for account: {}",
                    member.getMemberAccount() != null ? member.getMemberAccount() : "unknown", e);
            model.addAttribute("msg", "登录过程中发生错误，请稍后再试！");
            return "userLogin";
        }
    }

    // 跳转管理员主页
    @GetMapping("/toAdminMain")
    public String toAdminMain(Model model, HttpSession session) {
        try {
            // 检查是否已登录
            if (session.getAttribute("admin") == null) {
                logger.warn("Unauthorized access to admin main page");
                model.addAttribute("msg", "请先登录！");
                return "login";
            }

            Integer memberTotal = (Integer) session.getAttribute("memberTotal");
            Integer employeeTotal = (Integer) session.getAttribute("employeeTotal");
            Integer humanTotal = (Integer) session.getAttribute("humanTotal");
            Integer equipmentTotal = (Integer) session.getAttribute("equipmentTotal");

            // 如果会话中数据丢失，重新查询
            if (memberTotal == null || employeeTotal == null || equipmentTotal == null) {
                memberTotal = memberService.selectTotalCount();
                employeeTotal = employeeService.selectTotalCount();
                humanTotal = memberTotal + employeeTotal;
                equipmentTotal = equipmentService.selectTotalCount();

                session.setAttribute("memberTotal", memberTotal);
                session.setAttribute("employeeTotal", employeeTotal);
                session.setAttribute("humanTotal", humanTotal);
                session.setAttribute("equipmentTotal", equipmentTotal);
                logger.info("Refreshed admin dashboard data from database");
            }

            // 查询即将到期的会员数量（30天内）
            List<Member> expiringMembers = memberService.findExpiringMembers(30);
            model.addAttribute("expiringMembersCount", expiringMembers.size());

            model.addAttribute("memberTotal", memberTotal);
            model.addAttribute("employeeTotal", employeeTotal);
            model.addAttribute("humanTotal", humanTotal);
            model.addAttribute("equipmentTotal", equipmentTotal);
            return "adminMain";
        } catch (Exception e) {
            logger.error("Error navigating to admin main page", e);
            model.addAttribute("msg", "加载主页数据时发生错误，请重新登录！");
            return "login";
        }
    }

    // 跳转会员主页
    @GetMapping("/toUserMain")
    public String toUserMain(Model model, HttpSession session) {
        try {
            // 检查是否已登录
            Member member = (Member) session.getAttribute("user");
            if (member == null) {
                logger.warn("Unauthorized access to user main page");
                model.addAttribute("msg", "请先登录！");
                return "userLogin";
            }

            model.addAttribute("member", member);
            return "userMain";
        } catch (Exception e) {
            logger.error("Error navigating to user main page", e);
            model.addAttribute("msg", "加载主页数据时发生错误，请重新登录！");
            return "userLogin";
        }
    }
}
