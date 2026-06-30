package com.frankxie.service.impl;

import com.frankxie.mapper.ClassReviewMapper;
import com.frankxie.pojo.ClassReview;
import com.frankxie.service.ClassReviewService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class ClassReviewServiceImpl implements ClassReviewService {

    private static final Logger logger = LoggerFactory.getLogger(ClassReviewServiceImpl.class);

    private final ClassReviewMapper classReviewMapper;

    public ClassReviewServiceImpl(ClassReviewMapper classReviewMapper) {
        this.classReviewMapper = classReviewMapper;
    }

    @Override
    public boolean addReview(ClassReview classReview) {
        Assert.notNull(classReview, "ClassReview cannot be null");
        int rows = classReviewMapper.insert(classReview);
        logger.info("Add class review, orderId: {}", classReview.getOrderId());
        return rows > 0;
    }

    @Override
    public ClassReview findByOrderId(Integer orderId) {
        Assert.notNull(orderId, "OrderId cannot be null");
        return classReviewMapper.selectByOrderId(orderId);
    }

    @Override
    public List<ClassReview> findByMemberAccount(String memberAccount) {
        Assert.notNull(memberAccount, "Member account cannot be null");
        List<ClassReview> reviews = classReviewMapper.selectByMemberAccount(memberAccount);
        return reviews != null ? reviews : Collections.emptyList();
    }

    @Override
    public List<Map<String, Object>> getCoachRanking() {
        List<Map<String, Object>> ranking = classReviewMapper.selectCoachRanking();
        return ranking != null ? ranking : Collections.emptyList();
    }

    @Override
    public List<Map<String, Object>> getLowScoreAlerts(Integer threshold) {
        Integer safeThreshold = threshold == null ? 2 : threshold;
        List<Map<String, Object>> alerts = classReviewMapper.selectLowScoreAlerts(safeThreshold);
        return alerts != null ? alerts : Collections.emptyList();
    }
}
