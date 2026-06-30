package com.frankxie.controller.api;

import com.frankxie.common.Result;
import com.frankxie.mapper.AdminMapper;
import com.frankxie.pojo.Admin;
import com.frankxie.pojo.Member;
import com.frankxie.pojo.ClassOrder;
import com.frankxie.service.MemberService;
import com.frankxie.service.ClassOrderService;
import com.frankxie.service.ClassReviewService;
import com.frankxie.service.EmployeeService;
import com.frankxie.service.EquipmentService;
import com.frankxie.util.JwtUtil;
import com.frankxie.util.SensitiveUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 管理员 API 控制器
 * 提供管理员个人信息管理、仪表板数据统计、会员端用户信息查询等接口
 */
@RestController
@RequestMapping("/api/admin")
public class AdminApiController {

    private static final Logger logger = LoggerFactory.getLogger(AdminApiController.class);
    private final MemberService memberService;
    private final ClassOrderService classOrderService;
    private final ClassReviewService classReviewService;
    private final EmployeeService employeeService;
    private final EquipmentService equipmentService;
    private final JwtUtil jwtUtil;
    private final AdminMapper adminMapper;

    public AdminApiController(MemberService memberService,
            ClassOrderService classOrderService, ClassReviewService classReviewService, EmployeeService employeeService,
            EquipmentService equipmentService, JwtUtil jwtUtil, AdminMapper adminMapper) {
        this.memberService = memberService;
        this.classOrderService = classOrderService;
        this.classReviewService = classReviewService;
        this.employeeService = employeeService;
        this.equipmentService = equipmentService;
        this.jwtUtil = jwtUtil;
        this.adminMapper = adminMapper;
    }

    /**
     * 获取统计数据
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        try {
            Map<String, Object> statistics = new HashMap<>();

            int memberTotal = memberService.findAll().size();
            int employeeTotal = employeeService.findAll().size();
            int humanTotal = memberTotal + employeeTotal;
            int equipmentTotal = equipmentService.findAll().size();

            LocalDate now = LocalDate.now();
            LocalDate thirtyDaysLater = now.plusDays(30);

            int expiringMembersCount = (int) memberService.findAll().stream()
                    .filter(member -> {
                        if (member.getCardExpireDate() == null)
                            return false;
                        try {
                            LocalDate deadline = member.getCardExpireDate().toInstant()
                                    .atZone(java.time.ZoneId.systemDefault())
                                    .toLocalDate();
                            return !deadline.isBefore(now) && !deadline.isAfter(thirtyDaysLater);
                        } catch (Exception e) {
                            return false;
                        }
                    })
                    .count();

            statistics.put("humanTotal", humanTotal);
            statistics.put("memberTotal", memberTotal);
            statistics.put("employeeTotal", employeeTotal);
            statistics.put("equipmentTotal", equipmentTotal);
            statistics.put("expiringMembersCount", expiringMembersCount);
            statistics.put("coachRanking", classReviewService.getCoachRanking());
            statistics.put("lowScoreAlerts", classReviewService.getLowScoreAlerts(2));

            return Result.success(statistics);
        } catch (Exception e) {
            logger.error("Error getting statistics", e);
            return Result.error("获取统计数据失败");
        }
    }

    /**
     * 获取图表数据
     */
    @GetMapping("/chart-data")
    public Result<Map<String, Object>> getChartData() {
        try {
            Map<String, Object> result = new HashMap<>();

            List<Map<String, Object>> memberGrowthData = new ArrayList<>();
            LocalDate now = LocalDate.now();
            List<Member> allMembers = memberService.findAll();

            for (int i = 5; i >= 0; i--) {
                LocalDate monthDate = now.minusMonths(i);
                String monthLabel = monthDate.format(DateTimeFormatter.ofPattern("yyyy年MM月"));

                int memberCount = (int) allMembers.stream()
                        .filter(member -> {
                            if (member.getCardTime() == null)
                                return false;
                            try {
                                LocalDate cardTime = LocalDate.parse(member.getCardTime(),
                                        DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                                return !cardTime.isAfter(monthDate);
                            } catch (Exception e) {
                                return false;
                            }
                        })
                        .count();

                Map<String, Object> monthData = new HashMap<>();
                monthData.put("month", monthLabel);
                monthData.put("count", memberCount);
                memberGrowthData.add(monthData);
            }

            List<Map<String, Object>> classParticipationData = new ArrayList<>();
            List<ClassOrder> allClassOrders = classOrderService.findAll();

            Map<String, Long> classCountMap = allClassOrders.stream()
                    .collect(Collectors.groupingBy(ClassOrder::getClassName, Collectors.counting()));

            for (Map.Entry<String, Long> entry : classCountMap.entrySet()) {
                Map<String, Object> classData = new HashMap<>();
                classData.put("name", entry.getKey());
                classData.put("count", entry.getValue().intValue());
                classParticipationData.add(classData);
            }

            result.put("memberGrowth", memberGrowthData);
            result.put("classParticipation", classParticipationData);

            return Result.success(result);
        } catch (Exception e) {
            logger.error("Error getting chart data", e);
            return Result.error("获取图表数据失败");
        }
    }

    /**
     * 获取管理员个人资料（从 admin 表查询，与登录账号一致）
     */
    @GetMapping("/profile")
    public Result<Map<String, Object>> getProfile(HttpServletRequest request) {
        try {
            String account = extractAccount(request);
            if (account == null) {
                return Result.error("无法识别当前登录用户");
            }
            Admin admin = adminMapper.selectByAccount(account);
            if (admin == null) {
                return Result.error("管理员信息不存在");
            }
            Map<String, Object> data = new HashMap<>();
            data.put("adminAccount", admin.getAdminAccount());
            data.put("adminName", admin.getAdminName());
            data.put("adminGender", admin.getAdminGender());
            data.put("adminAge", admin.getAdminAge());
            data.put("adminPhone", SensitiveUtil.maskPhone(admin.getAdminPhone()));
            return Result.success(data);
        } catch (Exception e) {
            logger.error("Error getting admin profile", e);
            return Result.error("获取个人资料失败");
        }
    }

    /**
     * 更新管理员个人资料（写入 admin 表，按 token 账号定位记录）
     */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody Map<String, Object> body,
            HttpServletRequest request) {
        try {
            String account = extractAccount(request);
            if (account == null) {
                return Result.error("无法识别当前登录用户");
            }
            Admin admin = new Admin();
            admin.setAdminAccount(account);
            admin.setAdminName((String) body.get("adminName"));
            admin.setAdminGender((String) body.get("adminGender"));
            Object age = body.get("adminAge");
            if (age != null) {
                admin.setAdminAge(Integer.parseInt(age.toString()));
            }
            admin.setAdminPhone((String) body.get("adminPhone"));
            adminMapper.updateAdmin(admin);
            return Result.success("个人资料更新成功");
        } catch (Exception e) {
            logger.error("Error updating admin profile", e);
            return Result.error("更新个人资料失败");
        }
    }

    /**
     * 修改密码（校验 admin 表中的当前密码后更新）
     */
    @PostMapping("/change-password")
    public Result<Void> changePassword(@RequestBody Map<String, String> params,
            HttpServletRequest request) {
        try {
            String currentPassword = params.get("currentPassword");
            String newPassword = params.get("newPassword");
            if (currentPassword == null || newPassword == null || newPassword.length() < 6) {
                return Result.error("参数不合法");
            }
            String account = extractAccount(request);
            if (account == null) {
                return Result.error("无法识别当前登录用户");
            }
            // 校验当前密码
            Admin check = new Admin();
            check.setAdminAccount(account);
            check.setAdminPassword(currentPassword);
            Admin verified = adminMapper.selectByAccountAndPassword(check);
            if (verified == null) {
                return Result.error("当前密码不正确");
            }
            // 更新密码
            Admin updateAdmin = new Admin();
            updateAdmin.setAdminAccount(account);
            updateAdmin.setAdminPassword(newPassword);
            adminMapper.updateAdmin(updateAdmin);
            return Result.success("密码修改成功");
        } catch (Exception e) {
            logger.error("Error changing password", e);
            return Result.error("修改密码失败");
        }
    }

    /**
     * 从请求头 Authorization Bearer token 中提取账号
     */
    private String extractAccount(HttpServletRequest request) {
        try {
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                return jwtUtil.getAccountFromToken(token);
            }
        } catch (Exception e) {
            logger.warn("Failed to extract account from token", e);
        }
        return null;
    }

    /**
     * 获取系统设置
     */
    @GetMapping("/settings")
    public Result<Map<String, Object>> getSettings() {
        try {
            Map<String, Object> settings = new HashMap<>();
            settings.put("gymName", "默认搏击俱乐部");
            settings.put("contactEmail", "gym@example.com");
            settings.put("contactPhone", "12345678901");
            settings.put("defaultMembershipDays", 30);
            settings.put("allowSelfRegister", true);
            settings.put("maxLoginAttempts", 5);
            settings.put("enableLogging", false);
            return Result.success(settings);
        } catch (Exception e) {
            logger.error("Error getting settings", e);
            return Result.error("获取系统设置失败");
        }
    }

    /**
     * 保存系统设置
     */
    @PostMapping("/settings")
    public Result<Void> saveSettings(@RequestBody Map<String, Object> settings) {
        try {
            logger.info("保存设置: {}", settings);
            return Result.success("设置保存成功");
        } catch (Exception e) {
            logger.error("Error saving settings", e);
            return Result.error("保存设置失败");
        }
    }
}
