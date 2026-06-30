package com.frankxie.service;

import com.frankxie.pojo.CoachCertification;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 教练资质认证服务接口
 * 提供教练资质证书的增删改查、审核管理、到期预警及统计分析功能
 */
public interface CoachCertificationService {

    /** 新增资质认证记录 */
    Boolean addCertification(CoachCertification certification);

    /** 查询所有资质认证 */
    List<CoachCertification> findAll();

    /** 根据员工账号查询其资质 */
    List<CoachCertification> findByEmployeeAccount(Integer employeeAccount);

    /** 根据审核状态查询 */
    List<CoachCertification> findByReviewStatus(String reviewStatus);

    /** 查询待审核的资质 */
    List<CoachCertification> findPendingCertifications();

    /** 根据ID查询资质详情 */
    CoachCertification findById(Integer certificationId);

    /** 更新资质信息 */
    Boolean updateCertification(CoachCertification certification);

    /** 审核资质（通过/拒绝） */
    Boolean reviewCertification(Integer certificationId, String reviewStatus, String reviewerAccount, String reviewRemarks);

    /** 删除资质 */
    Boolean deleteCertification(Integer certificationId);

    /** 查询即将过期的资质（30天内） */
    List<CoachCertification> findExpiringCertifications();

    /** 查询已过期的资质 */
    List<CoachCertification> findExpiredCertifications();

    /** 获取资质总览统计 */
    Map<String, Object> getCertificationOverview();

    /** 获取指定员工的资质统计 */
    default Map<String, Object> getCertificationStats(Integer employeeAccount) {
        List<CoachCertification> certifications = findByEmployeeAccount(employeeAccount);
        Map<String, Object> stats = new HashMap<>();
        stats.put("employeeAccount", employeeAccount);
        stats.put("totalCertifications", certifications.size());
        stats.put("approvedCount", certifications.stream().filter(c -> "已通过".equals(c.getReviewStatus())).count());
        stats.put("pendingCount", certifications.stream().filter(c -> "待审核".equals(c.getReviewStatus())).count());
        stats.put("rejectedCount", certifications.stream().filter(c -> "已拒绝".equals(c.getReviewStatus())).count());

        String highestLevel = certifications.stream()
                .filter(c -> "已通过".equals(c.getReviewStatus()))
                .map(CoachCertification::getCoachLevel)
                .filter(level -> level != null && !level.isEmpty())
                .max(Comparator.comparingInt(this::getLevelRank))
                .orElse("无");
        stats.put("highestLevel", highestLevel);
        return stats;
    }

    /** 获取所有员工的资质统计 */
    default List<Map<String, Object>> getAllCertificationStats() {
        return findAll().stream()
                .map(CoachCertification::getEmployeeAccount)
                .filter(account -> account != null)
                .distinct()
                .map(this::getCertificationStats)
                .collect(Collectors.toList());
    }

    /** 等级排序辅助方法 */
    default int getLevelRank(String level) {
        switch (level) {
            case "高级": return 3;
            case "中级": return 2;
            case "初级": return 1;
            default: return 0;
        }
    }
}
