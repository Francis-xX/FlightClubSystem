package com.frankxie.controller;

import com.frankxie.mapper.NotificationMapper;
import com.frankxie.pojo.Member;
import com.frankxie.pojo.Notification;
import com.frankxie.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpSession;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/test")
public class TestController {

    private static final Logger logger = LoggerFactory.getLogger(TestController.class);
    private final NotificationService notificationService;
    private final NotificationMapper notificationMapper;

    public TestController(NotificationService notificationService, NotificationMapper notificationMapper) {
        this.notificationService = notificationService;
        this.notificationMapper = notificationMapper;
        logger.info("TestController initialized with notificationService: {}", notificationService);
        logger.info("TestController initialized with notificationMapper: {}", notificationMapper);
    }

    @GetMapping("/notification/create")
    @ResponseBody
    public Object testCreateNotification() {
        try {
            logger.info("Testing notification creation...");

            // 创建测试通知
            Notification notification = new Notification();
            notification.setNotificationType("test");
            notification.setTitle("测试通知");
            notification.setMessage("这是一条测试通知，用于验证通知系统是否正常工作。");
            notification.setMemberAccount("202100001"); // 使用固定的测试账号
            notification.setCreateTime(new Date());
            notification.setIsRead(false);

            boolean result = notificationService.addNotification(notification);

            if (result) {
                logger.info("Test notification created successfully");
                return new HashMap<String, Object>() {
                    {
                        put("success", true);
                        put("message", "测试通知创建成功");
                    }
                };
            } else {
                logger.error("Failed to create test notification");
                return new HashMap<String, Object>() {
                    {
                        put("success", false);
                        put("message", "测试通知创建失败");
                    }
                };
            }
        } catch (Exception e) {
            logger.error("Error in test notification creation", e);
            return new HashMap<String, Object>() {
                {
                    put("success", false);
                    put("message", "测试通知创建错误: " + e.getMessage());
                    put("error", e.toString());
                    put("stacktrace", e.getStackTrace());
                }
            };
        }
    }

    @GetMapping("/notification/list")
    @ResponseBody
    public Object testListNotifications() {
        try {
            logger.info("Testing notification listing...");

            // 查询测试账号的通知
            List<Notification> notifications = notificationService.findByMemberAccount("202100001");

            logger.info("Found {} notifications for test account", notifications.size());

            // 转换为前端格式
            List<Map<String, Object>> notificationsList = notificationService
                    .convertNotificationsForFrontend(notifications);

            return new HashMap<String, Object>() {
                {
                    put("success", true);
                    put("count", notifications.size());
                    put("notifications", notificationsList);
                }
            };
        } catch (Exception e) {
            logger.error("Error in test notification listing", e);
            return new HashMap<String, Object>() {
                {
                    put("success", false);
                    put("message", "测试通知列表获取错误: " + e.getMessage());
                    put("error", e.toString());
                    put("stacktrace", e.getStackTrace());
                }
            };
        }
    }

    @GetMapping("/notification/table-exists")
    @ResponseBody
    public Object testTableExists() {
        try {
            logger.info("Testing if notification table exists...");

            Integer count = notificationMapper.testTableExists();
            boolean exists = (count != null && count > 0);

            logger.info("Notification table exists: {}", exists);

            return new HashMap<String, Object>() {
                {
                    put("success", true);
                    put("table_exists", exists);
                    put("count", count);
                }
            };
        } catch (Exception e) {
            logger.error("Error checking if notification table exists", e);
            return new HashMap<String, Object>() {
                {
                    put("success", false);
                    put("message", "检查通知表是否存在时出错: " + e.getMessage());
                    put("error", e.toString());
                    put("stacktrace", e.getStackTrace());
                }
            };
        }
    }

    @GetMapping("/session-info")
    @ResponseBody
    public Object getSessionInfo(HttpSession session) {
        try {
            logger.info("Getting session information...");

            // 获取会话中的用户信息
            Member member = (Member) session.getAttribute("user");
            String memberAccount = (String) session.getAttribute("memberAccount");

            Map<String, Object> sessionInfo = new HashMap<>();
            sessionInfo.put("sessionId", session.getId());
            sessionInfo.put("memberFromUserAttr", member != null ? member.getMemberAccount() : null);
            sessionInfo.put("memberFromAccountAttr", memberAccount);
            sessionInfo.put("isUserLoggedIn", member != null);

            if (member != null) {
                sessionInfo.put("memberName", member.getMemberName());
                sessionInfo.put("memberPhone", member.getMemberPhone());
                sessionInfo.put("cardExpireDate", member.getCardExpireDate());
            }

            // 获取所有会话属性
            Map<String, Object> allAttributes = new HashMap<>();
            Enumeration<String> attrNames = session.getAttributeNames();
            while (attrNames.hasMoreElements()) {
                String name = attrNames.nextElement();
                Object value = session.getAttribute(name);
                allAttributes.put(name, value != null ? value.toString() : "null");
            }
            sessionInfo.put("allAttributes", allAttributes);

            return new HashMap<String, Object>() {
                {
                    put("success", true);
                    put("session_info", sessionInfo);
                }
            };
        } catch (Exception e) {
            logger.error("Error getting session information", e);
            return new HashMap<String, Object>() {
                {
                    put("success", false);
                    put("message", "获取会话信息时出错: " + e.getMessage());
                    put("error", e.toString());
                    put("stackTrace", e.getStackTrace());
                }
            };
        }
    }
}