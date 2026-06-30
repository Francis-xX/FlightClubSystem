package com.frankxie.service.impl;

import com.frankxie.mapper.CoachCertificationMapper;
import com.frankxie.pojo.CoachCertification;
import com.frankxie.service.CoachCertificationService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 教练资质认证服务实现类
 * 处理教练资质的审核、到期预警、统计分析等业务逻辑
 */
@Service
public class CoachCertificationServiceImpl implements CoachCertificationService {

    private final CoachCertificationMapper certificationMapper;

    public CoachCertificationServiceImpl(CoachCertificationMapper certificationMapper) {
        this.certificationMapper = certificationMapper;
    }

    @Override
    public Boolean addCertification(CoachCertification certification) {
        if (certification.getReviewStatus() == null || certification.getReviewStatus().trim().isEmpty()) {
            certification.setReviewStatus("待审核");
        }
        return certificationMapper.insertCertification(certification) > 0;
    }

    @Override
    public List<CoachCertification> findAll() {
        return certificationMapper.findAll();
    }

    @Override
    public List<CoachCertification> findByEmployeeAccount(Integer employeeAccount) {
        return certificationMapper.findByEmployeeAccount(employeeAccount);
    }

    @Override
    public List<CoachCertification> findByReviewStatus(String reviewStatus) {
        return certificationMapper.findByReviewStatus(reviewStatus);
    }

    @Override
    public List<CoachCertification> findPendingCertifications() {
        return certificationMapper.findPendingCertifications();
    }

    @Override
    public CoachCertification findById(Integer certificationId) {
        return certificationMapper.findById(certificationId);
    }

    @Override
    public Boolean updateCertification(CoachCertification certification) {
        return certificationMapper.updateCertification(certification) > 0;
    }

    @Override
    public Boolean reviewCertification(Integer certificationId, String reviewStatus, String reviewerAccount, String reviewRemarks) {
        return certificationMapper.reviewCertification(certificationId, reviewStatus, reviewerAccount, reviewRemarks) > 0;
    }

    @Override
    public Boolean deleteCertification(Integer certificationId) {
        return certificationMapper.deleteCertification(certificationId) > 0;
    }

    @Override
    public List<CoachCertification> findExpiringCertifications() {
        return certificationMapper.findExpiringCertifications();
    }

    @Override
    public List<CoachCertification> findExpiredCertifications() {
        return certificationMapper.findExpiredCertifications();
    }

    @Override
    public Map<String, Object> getCertificationOverview() {
        List<CoachCertification> all = certificationMapper.findAll();
        long pendingCount = all.stream().filter(item -> "待审核".equals(item.getReviewStatus())).count();
        long approvedCount = all.stream().filter(item -> "已通过".equals(item.getReviewStatus())).count();
        long rejectedCount = all.stream().filter(item -> "已拒绝".equals(item.getReviewStatus())).count();
        long expiringSoonCount = all.stream().filter(item -> item.getDaysRemaining() != null && item.getDaysRemaining() >= 0 && item.getDaysRemaining() <= 30).count();
        long expiredCount = all.stream().filter(item -> item.getDaysRemaining() != null && item.getDaysRemaining() < 0).count();

        Map<String, Object> overview = new HashMap<>();
        overview.put("totalCount", all.size());
        overview.put("pendingCount", pendingCount);
        overview.put("approvedCount", approvedCount);
        overview.put("rejectedCount", rejectedCount);
        overview.put("expiringSoonCount", expiringSoonCount);
        overview.put("expiredCount", expiredCount);
        return overview;
    }
}
