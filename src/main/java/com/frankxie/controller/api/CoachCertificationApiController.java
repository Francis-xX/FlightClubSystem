package com.frankxie.controller.api;

import com.frankxie.common.Result;
import com.frankxie.pojo.CoachCertification;
import com.frankxie.service.CoachCertificationService;
import com.frankxie.service.OperationLogService;
import com.frankxie.util.OperatorUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/coach-certifications")
public class CoachCertificationApiController {

    private static final Logger logger = LoggerFactory.getLogger(CoachCertificationApiController.class);
    private final CoachCertificationService certificationService;
    private final OperationLogService operationLogService;
    private final OperatorUtil operatorUtil;

    public CoachCertificationApiController(CoachCertificationService certificationService,
                                           OperationLogService operationLogService,
                                           OperatorUtil operatorUtil) {
        this.certificationService = certificationService;
        this.operationLogService = operationLogService;
        this.operatorUtil = operatorUtil;
    }

    @GetMapping
    public Result<List<CoachCertification>> getAllCertifications() {
        try {
            return Result.success(certificationService.findAll());
        } catch (Exception e) {
            logger.error("Error retrieving certifications", e);
            return Result.error("获取教练资质列表失败");
        }
    }

    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        try {
            return Result.success(certificationService.getCertificationOverview());
        } catch (Exception e) {
            logger.error("Error retrieving certification overview", e);
            return Result.error("获取资质概览失败");
        }
    }

    @GetMapping("/pending")
    public Result<List<CoachCertification>> getPendingCertifications() {
        try {
            return Result.success(certificationService.findPendingCertifications());
        } catch (Exception e) {
            logger.error("Error retrieving pending certifications", e);
            return Result.error("获取待审核资质失败");
        }
    }

    @GetMapping("/expiring")
    public Result<List<CoachCertification>> getExpiringCertifications() {
        try {
            return Result.success(certificationService.findExpiringCertifications());
        } catch (Exception e) {
            logger.error("Error retrieving expiring certifications", e);
            return Result.error("获取即将过期资质失败");
        }
    }

    @GetMapping("/expired")
    public Result<List<CoachCertification>> getExpiredCertifications() {
        try {
            return Result.success(certificationService.findExpiredCertifications());
        } catch (Exception e) {
            logger.error("Error retrieving expired certifications", e);
            return Result.error("获取已过期资质失败");
        }
    }

    @PostMapping
    public Result<Void> addCertification(@RequestBody CoachCertification certification,
                                         HttpServletRequest request) {
        String operator = operatorUtil.getOperator(request);
        String ip = OperatorUtil.getClientIp(request);
        try {
            certification.setReviewStatus("待审核");
            certification.setReviewerAccount(null);
            certification.setReviewRemarks(null);
            certification.setReviewTime(null);
            certificationService.addCertification(certification);
            operationLogService.log(operator, "admin", "教练资质认证", "新增资质",
                    String.valueOf(certification.getEmployeeAccount()),
                    "新增资质：" + certification.getCertificationName(), ip, "success");
            return Result.success("资质提交成功，等待审核");
        } catch (Exception e) {
            operationLogService.log(operator, "admin", "教练资质认证", "新增资质",
                    String.valueOf(certification.getEmployeeAccount()), "新增失败：" + e.getMessage(), ip, "fail");
            logger.error("Error adding certification", e);
            return Result.error("新增资质失败");
        }
    }

    @PutMapping("/{certificationId}")
    public Result<Void> updateCertification(@PathVariable Integer certificationId,
                                            @RequestBody CoachCertification certification,
                                            HttpServletRequest request) {
        String operator = operatorUtil.getOperator(request);
        String ip = OperatorUtil.getClientIp(request);
        try {
            CoachCertification existing = certificationService.findById(certificationId);
            if (existing == null) {
                return Result.error("资质记录不存在");
            }
            certification.setCertificationId(certificationId);
            certification.setReviewStatus(existing.getReviewStatus());
            certification.setReviewerAccount(existing.getReviewerAccount());
            certification.setReviewTime(existing.getReviewTime());
            certification.setReviewRemarks(existing.getReviewRemarks());
            certificationService.updateCertification(certification);
            operationLogService.log(operator, "admin", "教练资质认证", "编辑资质",
                    String.valueOf(certificationId),
                    "编辑资质：" + certification.getCertificationName(), ip, "success");
            return Result.success("资质信息更新成功");
        } catch (Exception e) {
            operationLogService.log(operator, "admin", "教练资质认证", "编辑资质",
                    String.valueOf(certificationId), "编辑失败：" + e.getMessage(), ip, "fail");
            logger.error("Error updating certification", e);
            return Result.error("更新资质失败");
        }
    }

    @PutMapping("/{certificationId}/review")
    public Result<Void> reviewCertification(@PathVariable Integer certificationId,
                                            @RequestBody Map<String, String> payload,
                                            HttpServletRequest request) {
        String operator = operatorUtil.getOperator(request);
        String ip = OperatorUtil.getClientIp(request);
        try {
            CoachCertification existing = certificationService.findById(certificationId);
            if (existing == null) {
                return Result.error("资质记录不存在");
            }
            String reviewStatus = payload.get("reviewStatus");
            String reviewRemarks = payload.get("reviewRemarks");
            if (!"已通过".equals(reviewStatus) && !"已拒绝".equals(reviewStatus)) {
                return Result.error("审核状态不合法");
            }
            certificationService.reviewCertification(certificationId, reviewStatus, operator, reviewRemarks);
            operationLogService.log(operator, "admin", "教练资质认证", "审核资质",
                    String.valueOf(certificationId),
                    reviewStatus + "：" + existing.getCertificationName(), ip, "success");
            return Result.success("审核操作已完成");
        } catch (Exception e) {
            operationLogService.log(operator, "admin", "教练资质认证", "审核资质",
                    String.valueOf(certificationId), "审核失败：" + e.getMessage(), ip, "fail");
            logger.error("Error reviewing certification", e);
            return Result.error("审核资质失败");
        }
    }

    @DeleteMapping("/{certificationId}")
    public Result<Void> deleteCertification(@PathVariable Integer certificationId,
                                            HttpServletRequest request) {
        String operator = operatorUtil.getOperator(request);
        String ip = OperatorUtil.getClientIp(request);
        try {
            CoachCertification existing = certificationService.findById(certificationId);
            if (existing == null) {
                return Result.error("资质记录不存在");
            }
            certificationService.deleteCertification(certificationId);
            operationLogService.log(operator, "admin", "教练资质认证", "删除资质",
                    String.valueOf(certificationId),
                    "删除资质：" + existing.getCertificationName(), ip, "success");
            return Result.success("资质删除成功");
        } catch (Exception e) {
            operationLogService.log(operator, "admin", "教练资质认证", "删除资质",
                    String.valueOf(certificationId), "删除失败：" + e.getMessage(), ip, "fail");
            logger.error("Error deleting certification", e);
            return Result.error("删除资质失败");
        }
    }
}
