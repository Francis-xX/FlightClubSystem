package com.frankxie.controller;

import com.frankxie.common.Result;
import com.frankxie.pojo.Admin;
import com.frankxie.pojo.Member;
import com.frankxie.service.*;
import com.frankxie.service.ClassReviewService;
import com.frankxie.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 认证控制器
 * 处理管理员和会员的登录、登出以及仪表板统计数据获取
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final MemberService memberService;
    private final AdminService adminService;
    private final EmployeeService employeeService;
    private final EquipmentService equipmentService;
    private final LoginSecurityService loginSecurityService;
    private final ClassReviewService classReviewService;
    private final JwtUtil jwtUtil;

    public AuthController(MemberService memberService, AdminService adminService,
            EmployeeService employeeService, EquipmentService equipmentService,
            LoginSecurityService loginSecurityService, ClassReviewService classReviewService, JwtUtil jwtUtil) {
        this.memberService = memberService;
        this.adminService = adminService;
        this.employeeService = employeeService;
        this.equipmentService = equipmentService;
        this.loginSecurityService = loginSecurityService;
        this.classReviewService = classReviewService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 管理员登录
     */
    @PostMapping("/admin/login")
    public Result<Map<String, Object>> adminLogin(@RequestBody Admin admin) {
        try {
            // 检查账号是否存在
            if (admin.getAdminAccount() == null) {
                return Result.error("请输入管理员账号！");
            }

            // 检查账号是否被锁定
            if (loginSecurityService.isAdminAccountLocked(admin.getAdminAccount())) {
                boolean unlocked = loginSecurityService.checkAndUnlockAdminAccount(admin.getAdminAccount());
                if (!unlocked) {
                    logger.warn("Locked admin account attempted login: {}", admin.getAdminAccount());
                    return Result.error("账号已被锁定，请稍后再试或联系系统管理员！");
                }
            }

            Admin admin1 = adminService.adminLogin(admin);
            if (admin1 != null) {
                // 登录成功，重置失败次数
                loginSecurityService.resetAdminLoginFailures(admin.getAdminAccount());

                // 生成JWT Token
                String token = jwtUtil.generateToken(admin1.getAdminAccount().toString(), "admin");

                // 准备响应数据
                Map<String, Object> data = new HashMap<>();
                data.put("token", token);

                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("adminAccount", admin1.getAdminAccount());
                data.put("userInfo", userInfo);

                logger.info("Admin login successful for account: {}", admin.getAdminAccount());
                return Result.success("登录成功", data);
            } else {
                // 登录失败，增加失败次数
                boolean locked = loginSecurityService.handleAdminLoginFailure(admin.getAdminAccount());

                if (locked) {
                    return Result.error("登录失败次数过多，账号已被锁定，请稍后再试！");
                } else {
                    return Result.error("您输入的账号或密码有误，请重新输入！");
                }
            }
        } catch (Exception e) {
            logger.error("Error during admin login for account: {}",
                    admin.getAdminAccount() != null ? admin.getAdminAccount() : "unknown", e);
            return Result.error("登录过程中发生错误，请稍后再试！");
        }
    }

    /**
     * 会员登录
     */
    @PostMapping("/user/login")
    public Result<Map<String, Object>> userLogin(@RequestBody Member member) {
        try {
            // 检查账号是否存在
            if (member.getMemberAccount() == null) {
                return Result.error("请输入会员账号！");
            }

            // 检查账号是否被锁定
            if (loginSecurityService.isMemberAccountLocked(member.getMemberAccount())) {
                boolean unlocked = loginSecurityService.checkAndUnlockMemberAccount(member.getMemberAccount());
                if (!unlocked) {
                    logger.warn("Locked member account attempted login: {}", member.getMemberAccount());
                    return Result.error("账号已被锁定，请稍后再试或联系管理员！");
                }
            }

            Member member1 = memberService.userLogin(member);
            if (member1 != null) {
                // 登录成功，重置失败次数
                loginSecurityService.resetMemberLoginFailures(member.getMemberAccount());

                // 生成JWT Token - memberAccount is already String, no need for toString()
                String token = jwtUtil.generateToken(member1.getMemberAccount(), "user");

                // 准备响应数据
                Map<String, Object> data = new HashMap<>();
                data.put("token", token);

                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("memberAccount", member1.getMemberAccount());
                userInfo.put("memberName", member1.getMemberName());
                userInfo.put("memberGender", member1.getMemberGender());
                userInfo.put("memberAge", member1.getMemberAge());
                userInfo.put("memberPhone", member1.getMemberPhone());
                userInfo.put("memberHeight", member1.getMemberHeight());
                userInfo.put("memberWeight", member1.getMemberWeight());
                userInfo.put("cardBeginDate", member1.getCardBeginDate());
                userInfo.put("cardClass", member1.getCardClass());
                userInfo.put("cardExpireDate", member1.getCardExpireDate());
                data.put("userInfo", userInfo);

                logger.info("User login successful for account: {}", member.getMemberAccount());
                return Result.success("登录成功", data);
            } else {
                // 登录失败，增加失败次数
                boolean locked = loginSecurityService.handleMemberLoginFailure(member.getMemberAccount());

                if (locked) {
                    return Result.error("登录失败次数过多，账号已被锁定，请稍后再试！");
                } else {
                    return Result.error("您输入的账号或密码有误，请重新输入！");
                }
            }
        } catch (Exception e) {
            logger.error("Error during user login for account: {}",
                    member.getMemberAccount() != null ? member.getMemberAccount() : "unknown", e);
            return Result.error("登录过程中发生错误，请稍后再试！");
        }
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success("退出登录成功");
    }

    /**
     * 获取统计数据（用于管理员仪表板）
     */
    @GetMapping("/admin/statistics")
    public Result<Map<String, Object>> getStatistics() {
        try {
            Map<String, Object> statistics = new HashMap<>();

            // 会员人数
            Integer memberTotal = memberService.selectTotalCount();
            statistics.put("memberTotal", memberTotal);

            // 员工人数
            Integer employeeTotal = employeeService.selectTotalCount();
            statistics.put("employeeTotal", employeeTotal);

            // 俱乐部总人数
            Integer humanTotal = memberTotal + employeeTotal;
            statistics.put("humanTotal", humanTotal);

            // 器材数
            Integer equipmentTotal = equipmentService.selectTotalCount();
            statistics.put("equipmentTotal", equipmentTotal);

            // 查询即将到期的会员数量（30天内）
            List<Member> expiringMembers = memberService.findExpiringMembers(30);
            statistics.put("expiringMembersCount", expiringMembers.size());

            // 课程差评预警（评分 <= 2 分）
            statistics.put("lowScoreAlerts", classReviewService.getLowScoreAlerts(2));

            return Result.success(statistics);
        } catch (Exception e) {
            logger.error("Error getting statistics", e);
            return Result.error("获取统计数据失败");
        }
    }
}
