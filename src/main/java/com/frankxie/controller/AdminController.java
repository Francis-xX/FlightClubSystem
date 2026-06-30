package com.frankxie.controller;

import com.frankxie.pojo.AdminUser;
import com.frankxie.service.AdminUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpSession;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

import com.frankxie.pojo.Member;
import com.frankxie.pojo.ClassOrder;
import com.frankxie.service.MemberService;
import com.frankxie.service.ClassOrderService;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminUserService adminUserService;

    @Autowired
    private MemberService memberService;

    @Autowired
    private ClassOrderService classOrderService;

    @Value("${app.upload.avatar-dir}")
    private String avatarUploadDir;

    // 处理根路径 / 的方法，返回管理员登录页面
    @GetMapping("/")
    public String homePage() {
        return "login"; // 假设管理员登录页面视图文件为 login.html
    }

    // 处理 /login 的方法，返回管理员登录页面
    @GetMapping("/login")
    public String adminLoginPage() {
        return "login"; // 假设管理员登录页面视图文件为 login.html
    }

    // 处理 /logout 的方法，退出登录并重定向到主页
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        // 清除会话信息
        session.invalidate();
        // 重定向到主页
        return "redirect:/";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("welcomeMessage", "欢迎回来，管理员！");

        // 获取会员总数
        Integer memberTotal = memberService.selectTotalCount();
        model.addAttribute("memberTotal", memberTotal);

        // 获取即将到期的会员数量（30天内）
        List<Member> expiringMembers = memberService.findExpiringMembers(30);
        model.addAttribute("expiringMembersCount", expiringMembers.size());

        // 其他数据，实际项目中应该从服务层获取
        model.addAttribute("humanTotal", 100); // 示例数据
        model.addAttribute("employeeTotal", 10);
        model.addAttribute("equipmentTotal", 50);
        model.addAttribute("lastUpdateTime", "2025-05-31 22:00:00");
        return "adminMain";
    }

    @GetMapping("/profile")
    public String profile(Model model) {
        // 假设当前管理员ID为1，实际项目中应从会话或认证信息中获取
        AdminUser adminUser = adminUserService.getAdminUserById(1);
        if (adminUser == null) {
            // 如果数据库中没有数据，使用默认值
            model.addAttribute("adminName", "管理员");
            model.addAttribute("adminUsername", "admin");
            model.addAttribute("adminEmail", "admin@example.com");
            model.addAttribute("adminPhone", "12345678901");
            model.addAttribute("avatarPath", null);
            model.addAttribute("lastLogin", "2025-05-31 21:00:00");
        } else {
            model.addAttribute("adminName", adminUser.getName());
            model.addAttribute("adminUsername", adminUser.getUsername());
            model.addAttribute("adminEmail", adminUser.getEmail());
            model.addAttribute("adminPhone", adminUser.getPhone());
            model.addAttribute("avatarPath", adminUser.getAvatarPath());
            model.addAttribute("lastLogin",
                    adminUser.getLastLogin() != null ? adminUser.getLastLogin().toString() : "未知");
        }
        return "admin/profile";
    }

    @GetMapping("/profile/edit")
    public String editProfile(Model model) {
        AdminUser adminUser = adminUserService.getAdminUserById(1);
        if (adminUser == null) {
            model.addAttribute("adminName", "管理员");
            model.addAttribute("adminEmail", "admin@example.com");
            model.addAttribute("adminPhone", "12345678901");
            model.addAttribute("avatarPath", null);
        } else {
            model.addAttribute("adminName", adminUser.getName());
            model.addAttribute("adminEmail", adminUser.getEmail());
            model.addAttribute("adminPhone", adminUser.getPhone());
            model.addAttribute("avatarPath", adminUser.getAvatarPath());
        }
        return "admin/editProfile";
    }

    @PostMapping("/profile/save")
    public String saveProfile(
            @RequestParam("adminName") String adminName,
            @RequestParam("adminEmail") String adminEmail,
            @RequestParam("adminPhone") String adminPhone,
            @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile,
            RedirectAttributes redirectAttributes) {
        try {
            // 假设当前管理员ID为1，实际项目中应从会话获取
            AdminUser adminUser = adminUserService.getAdminUserById(1);
            if (adminUser == null) {
                adminUser = new AdminUser();
                adminUser.setId(1);
                adminUser.setUsername("admin");
            }

            // 更新基本信息
            adminUser.setName(adminName);
            adminUser.setEmail(adminEmail);
            adminUser.setPhone(adminPhone);

            // 处理头像上传
            if (avatarFile != null && !avatarFile.isEmpty()) {
                // 创建上传目录
                File uploadDir = new File(avatarUploadDir);
                if (!uploadDir.exists()) {
                    uploadDir.mkdirs();
                }

                // 生成唯一文件名
                String originalFilename = avatarFile.getOriginalFilename();
                String fileExtension = originalFilename != null
                        ? originalFilename.substring(originalFilename.lastIndexOf("."))
                        : ".jpg";
                String newFilename = "admin_" + adminUser.getId() + "_" + UUID.randomUUID().toString() + fileExtension;

                // 保存文件到服务器
                Path filePath = Paths.get(avatarUploadDir, newFilename);
                Files.write(filePath, avatarFile.getBytes());

                // 更新头像路径
                adminUser.setAvatarPath("/" + avatarUploadDir + newFilename);
            }

            // 保存到数据库
            adminUserService.updateAdminUser(adminUser);
            redirectAttributes.addFlashAttribute("successMsg", "个人信息已更新！");
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("errorMsg", "头像上传失败：" + e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "保存信息失败：" + e.getMessage());
        }
        return "redirect:/admin/profile";
    }

    @GetMapping("/profile/changePassword")
    public String changePassword() {
        return "admin/changePassword";
    }

    @PostMapping("/profile/updatePassword")
    public String updatePassword(
            @RequestParam("currentPassword") String currentPassword,
            @RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmPassword,
            RedirectAttributes redirectAttributes) {
        // 实际项目中应验证当前密码并更新新密码
        redirectAttributes.addFlashAttribute("successMsg", "密码已成功更新！");
        return "redirect:/admin/profile";
    }

    @GetMapping("/settings")
    public String settings(Model model) {
        // 模拟从数据库加载的设置数据，实际项目中应从服务层获取
        Map<String, Object> settings = new HashMap<>();
        settings.put("gymName", "默认搏击俱乐部");
        settings.put("contactEmail", "gym@example.com");
        settings.put("contactPhone", "12345678901");
        settings.put("defaultMembershipDays", 30);
        settings.put("allowSelfRegister", true);
        settings.put("maxLoginAttempts", 5);
        settings.put("enableLogging", false);

        model.addAttribute("pageTitle", "系统设置");
        model.addAttribute("settings", settings);
        return "admin/settings";
    }

    @PostMapping("/settings/save")
    public String saveSettings(
            @RequestParam("gymName") String gymName,
            @RequestParam("contactEmail") String contactEmail,
            @RequestParam("contactPhone") String contactPhone,
            @RequestParam("defaultMembershipDays") int defaultMembershipDays,
            @RequestParam(value = "allowSelfRegister", defaultValue = "false") boolean allowSelfRegister,
            @RequestParam("maxLoginAttempts") int maxLoginAttempts,
            @RequestParam(value = "enableLogging", defaultValue = "false") boolean enableLogging,
            RedirectAttributes redirectAttributes) {
        // 这里可以添加保存设置的逻辑，例如更新数据库中的配置
        System.out.println("保存设置：");
        System.out.println("俱乐部名称: " + gymName);
        System.out.println("联系邮箱: " + contactEmail);
        System.out.println("联系电话: " + contactPhone);
        System.out.println("默认会员有效期: " + defaultMembershipDays);
        System.out.println("允许自助注册: " + allowSelfRegister);
        System.out.println("最大登录尝试次数: " + maxLoginAttempts);
        System.out.println("启用详细日志: " + enableLogging);

        redirectAttributes.addFlashAttribute("successMsg", "设置已成功保存！");
        return "redirect:/admin/settings";
    }

    @GetMapping("/member/query")
    public String memberQueryPage(Model model) {
        model.addAttribute("pageTitle", "会员查询");
        return "admin/memberQuery"; // 假设视图文件为 memberQuery.html
    }

    @PostMapping("/member/query")
    public String memberQuery(
            @RequestParam(value = "memberId", required = false) String memberId,
            @RequestParam(value = "memberName", required = false) String memberName,
            Model model) {
        // 这里可以添加查询会员的逻辑，例如调用服务层方法
        // 目前仅模拟查询结果
        model.addAttribute("pageTitle", "会员查询结果");
        model.addAttribute("queryResult", "查询条件 - 会员ID: " + (memberId != null ? memberId : "未指定") +
                ", 会员姓名: " + (memberName != null ? memberName : "未指定"));
        return "admin/memberQuery"; // 返回相同的视图，显示查询结果
    }

    /**
     * 获取图表数据的API
     * 
     * @return 包含会员增长和课程参与数据的JSON
     */
    @GetMapping("/api/chart-data")
    @ResponseBody
    public Map<String, Object> getChartData() {
        Map<String, Object> result = new HashMap<>();

        // 获取会员增长数据（最近6个月）
        List<Map<String, Object>> memberGrowthData = new ArrayList<>();
        LocalDate now = LocalDate.now();

        // 获取所有会员
        List<Member> allMembers = memberService.findAll();

        // 按月统计会员数据
        for (int i = 5; i >= 0; i--) {
            LocalDate monthDate = now.minusMonths(i);
            String monthLabel = monthDate.format(DateTimeFormatter.ofPattern("yyyy年MM月"));

            // 计算该月之前注册的会员数量
            int memberCount = (int) allMembers.stream()
                    .filter(member -> {
                        if (member.getCardBeginDate() == null)
                            return false;
                        try {
                            // 将Date类型转换为LocalDate
                            LocalDate cardBeginDate = member.getCardBeginDate().toInstant()
                                    .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                            return !cardBeginDate.isAfter(monthDate);
                        } catch (Exception e) {
                            return false; // 如果日期转换失败，则忽略该会员
                        }
                    })
                    .count();

            Map<String, Object> monthData = new HashMap<>();
            monthData.put("month", monthLabel);
            monthData.put("count", memberCount);
            memberGrowthData.add(monthData);
        }

        // 获取课程参与数据
        List<Map<String, Object>> classParticipationData = new ArrayList<>();

        // 从数据库获取所有课程订单
        List<ClassOrder> allClassOrders = classOrderService.findAll();

        // 按课程名称分组并计数
        Map<String, Long> classCountMap = allClassOrders.stream()
                .collect(Collectors.groupingBy(ClassOrder::getClassName, Collectors.counting()));

        // 转换为前端需要的格式
        for (Map.Entry<String, Long> entry : classCountMap.entrySet()) {
            Map<String, Object> classData = new HashMap<>();
            classData.put("name", entry.getKey());
            classData.put("count", entry.getValue().intValue());
            classParticipationData.add(classData);
        }

        result.put("memberGrowth", memberGrowthData);
        result.put("classParticipation", classParticipationData);
        result.put("lastUpdateTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        return result;
    }

}
