package com.frankxie.controller.api;

import com.frankxie.common.Result;
import com.frankxie.pojo.ClassOrder;
import com.frankxie.pojo.ClassReview;
import com.frankxie.pojo.ClassTable;
import com.frankxie.service.ClassOrderService;
import com.frankxie.service.ClassReviewService;
import com.frankxie.service.ClassTableService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 课程管理 API 控制器
 * 提供课程信息查询、报名管理、课程评价等接口
 */
@RestController
@RequestMapping("/api")
public class ClassApiController {

    private static final Logger logger = LoggerFactory.getLogger(ClassApiController.class);
    private final ClassTableService classTableService;
    private final ClassOrderService classOrderService;
    private final ClassReviewService classReviewService;

    public ClassApiController(ClassTableService classTableService,
            ClassOrderService classOrderService,
            ClassReviewService classReviewService) {
        this.classTableService = classTableService;
        this.classOrderService = classOrderService;
        this.classReviewService = classReviewService;
    }

    @GetMapping("/classes")
    public Result<List<ClassTable>> getAllClasses() {
        try {
            List<ClassTable> classes = classTableService.findAll();
            for (ClassTable classTable : classes) {
                List<ClassOrder> enrollments = classOrderService.selectMemberOrderList(classTable.getClassId());
                classTable.setClassEnrolled(enrollments != null ? enrollments.size() : 0);
            }
            return Result.success(classes);
        } catch (Exception e) {
            logger.error("Error retrieving classes", e);
            return Result.error("获取课程列表失败");
        }
    }

    @GetMapping("/classes/{classId}")
    public Result<ClassTable> getClassById(@PathVariable Integer classId) {
        try {
            ClassTable classTable = classTableService.selectByClassId(classId);
            if (classTable != null) {
                return Result.success(classTable);
            }
            return Result.error("课程不存在");
        } catch (Exception e) {
            logger.error("Error retrieving class", e);
            return Result.error("查询课程失败");
        }
    }

    @PostMapping("/classes")
    public Result<Void> addClass(@RequestBody ClassTable classTable) {
        try {
            classTableService.insertClass(classTable);
            return Result.success("课程添加成功");
        } catch (Exception e) {
            logger.error("Error adding class", e);
            return Result.error("添加课程失败");
        }
    }

    @PutMapping("/classes/{classId}")
    public Result<Void> updateClass(@PathVariable Integer classId, @RequestBody ClassTable classTable) {
        try {
            classTable.setClassId(classId);
            classTableService.updateClass(classTable);
            return Result.success("课程信息更新成功");
        } catch (Exception e) {
            logger.error("Error updating class", e);
            return Result.error("更新课程信息失败");
        }
    }

    @DeleteMapping("/classes/{classId}")
    public Result<Void> deleteClass(@PathVariable Integer classId) {
        try {
            classTableService.deleteClassByClassId(classId);
            return Result.success("课程删除成功");
        } catch (Exception e) {
            logger.error("Error deleting class", e);
            return Result.error("删除课程失败");
        }
    }

    @GetMapping("/class-orders")
    public Result<List<ClassOrder>> getAllClassOrders() {
        try {
            List<ClassOrder> orders = classOrderService.findAll();
            return Result.success(orders);
        } catch (Exception e) {
            logger.error("Error retrieving class orders", e);
            return Result.error("获取课程订单失败");
        }
    }

    @PostMapping("/class-orders")
    public Result<Void> applyClass(@RequestBody ClassOrder classOrder) {
        try {
            classOrderService.insertClassOrder(classOrder);
            return Result.success("课程报名成功");
        } catch (Exception e) {
            logger.error("Error applying for class", e);
            return Result.error("课程报名失败");
        }
    }

    @GetMapping("/class-orders/member/{memberAccount}")
    public Result<List<ClassOrder>> getMemberClassOrders(@PathVariable String memberAccount) {
        try {
            List<ClassOrder> orders = classOrderService.selectClassOrdersWithReviewByMemberAccount(memberAccount);
            // 自动将超过24小时仍处于pending状态的订单标记为已完成
            java.util.Date now = new java.util.Date();
            long oneDayMs = 168 * 60 * 60 * 1000L;
            for (ClassOrder order : orders) {
                if ("pending".equals(order.getStatus()) || order.getStatus() == null) {
                    try {
                        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
                        java.util.Date orderDate = sdf.parse(order.getOrderDate());
                        if (orderDate != null && (now.getTime() - orderDate.getTime()) > oneDayMs) {
                            order.setStatus("completed");
                            order.setCompletedAt(now);
                            classOrderService.updateStatus(order);
                        }
                    } catch (Exception ignored) {
                        // 日期解析失败则跳过，不影响其他订单
                    }
                }
            }
            // 重新查询以获取含reviewed字段的最新数据
            orders = classOrderService.selectClassOrdersWithReviewByMemberAccount(memberAccount);
            return Result.success(orders);
        } catch (Exception e) {
            logger.error("Error retrieving member class orders for account: {}", memberAccount, e);
            return Result.error("获取会员课程订单失败");
        }
    }

    @GetMapping("/class-orders/class/{classId}")
    public Result<List<ClassOrder>> getClassEnrollments(@PathVariable Integer classId) {
        try {
            List<ClassOrder> enrollments = classOrderService.selectMemberOrderList(classId);
            return Result.success(enrollments);
        } catch (Exception e) {
            logger.error("Error retrieving enrollments for class: {}", classId, e);
            return Result.error("获取课程报名列表失败");
        }
    }

    @DeleteMapping("/class-orders/{orderId}")
    public Result<Void> cancelClassOrder(@PathVariable Integer orderId) {
        try {
            ClassOrder existingOrder = classOrderService.selectByClassOrderId(orderId);
            if (existingOrder == null) {
                return Result.error("课程订单不存在");
            }

            classOrderService.deleteByClassOrderId(orderId);
            logger.info("Class order canceled successfully: {}", orderId);
            return Result.success("取消报名成功");
        } catch (Exception e) {
            logger.error("Error canceling class order: {}", orderId, e);
            return Result.error("取消报名失败");
        }
    }

    @PutMapping("/class-orders/{orderId}/complete")
    public Result<Void> completeClassOrder(@PathVariable Integer orderId) {
        try {
            ClassOrder existingOrder = classOrderService.selectByClassOrderId(orderId);
            if (existingOrder == null) {
                return Result.error("课程订单不存在");
            }

            if ("completed".equals(existingOrder.getStatus())) {
                return Result.error("课程已经标记为完成");
            }

            existingOrder.setStatus("completed");
            existingOrder.setCompletedAt(new java.util.Date());
            classOrderService.updateStatus(existingOrder);

            logger.info("Class order marked as completed: {}", orderId);
            return Result.success("课程已标记为完成");
        } catch (Exception e) {
            logger.error("Error completing class order: {}", orderId, e);
            return Result.error("标记完成失败");
        }
    }

    @GetMapping("/class-orders/member/{memberAccount}/stats")
    public Result<Map<String, Object>> getMemberClassStats(@PathVariable String memberAccount) {
        try {
            Map<String, Object> stats = new HashMap<>();
            List<ClassOrder> allOrders = classOrderService.selectClassOrdersWithReviewByMemberAccount(memberAccount);
            stats.put("total", allOrders.size());

            long pendingCount = allOrders.stream()
                    .filter(order -> "pending".equals(order.getStatus()) || order.getStatus() == null)
                    .count();
            long completedCount = allOrders.stream()
                    .filter(order -> "completed".equals(order.getStatus()))
                    .count();
            long reviewedCount = allOrders.stream()
                    .filter(order -> Boolean.TRUE.equals(order.getReviewed()))
                    .count();

            stats.put("pending", pendingCount);
            stats.put("completed", completedCount);
            stats.put("reviewed", reviewedCount);

            return Result.success(stats);
        } catch (Exception e) {
            logger.error("Error getting member class stats: {}", memberAccount, e);
            return Result.error("获取统计失败");
        }
    }

    @PostMapping("/class-orders/{orderId}/review")
    public Result<Void> submitReview(@PathVariable Integer orderId, @RequestBody ClassReview classReview) {
        try {
            ClassOrder order = classOrderService.selectByClassOrderId(orderId);
            if (order == null) {
                return Result.error("课程订单不存在");
            }
            if (!"completed".equals(order.getStatus())) {
                return Result.error("课程未完成，暂不能评价");
            }
            if (Boolean.TRUE.equals(order.getReviewed()) || classReviewService.findByOrderId(orderId) != null) {
                return Result.error("该课程已评价，请勿重复提交");
            }
            if (classReview.getRating() == null || classReview.getRating() < 1 || classReview.getRating() > 5) {
                return Result.error("评分必须在1到5分之间");
            }

            classReview.setOrderId(orderId);
            classReview.setClassId(order.getClassId());
            classReview.setMemberAccount(order.getMemberAccount());
            classReview.setCoachName(order.getClassTeacher() != null && !order.getClassTeacher().isEmpty()
                    ? order.getClassTeacher()
                    : order.getCoach());

            classReviewService.addReview(classReview);
            return Result.success("课程评价提交成功");
        } catch (Exception e) {
            logger.error("Error submitting review for order: {}", orderId, e);
            return Result.error("提交课程评价失败");
        }
    }

    @GetMapping("/class-reviews/member/{memberAccount}")
    public Result<List<ClassReview>> getMemberReviews(@PathVariable String memberAccount) {
        try {
            return Result.success(classReviewService.findByMemberAccount(memberAccount));
        } catch (Exception e) {
            logger.error("Error retrieving member reviews: {}", memberAccount, e);
            return Result.error("获取我的评价失败");
        }
    }

    @GetMapping("/class-reviews/coach-ranking")
    public Result<List<Map<String, Object>>> getCoachRanking() {
        try {
            return Result.success(classReviewService.getCoachRanking());
        } catch (Exception e) {
            logger.error("Error retrieving coach ranking", e);
            return Result.error("获取教练评分排行榜失败");
        }
    }

    @GetMapping("/class-reviews/low-score-alerts")
    public Result<List<Map<String, Object>>> getLowScoreAlerts(
            @RequestParam(required = false, defaultValue = "2") Integer threshold) {
        try {
            return Result.success(classReviewService.getLowScoreAlerts(threshold));
        } catch (Exception e) {
            logger.error("Error retrieving low score alerts", e);
            return Result.error("获取差评预警失败");
        }
    }

    @PutMapping("/classes/{oldId}/change-id")
    public Result<Void> updateClassId(@PathVariable Integer oldId, @RequestParam Integer newId) {
        try {
            ClassTable existing = classTableService.selectByClassId(newId);
            if (existing != null) {
                return Result.error("新ID已存在，请使用其他ID");
            }

            classTableService.updateClassId(oldId, newId);
            return Result.success("课程ID修改成功");
        } catch (Exception e) {
            logger.error("Error updating class ID", e);
            return Result.error("修改课程ID失败: " + e.getMessage());
        }
    }
}
