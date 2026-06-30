package com.frankxie.service.impl;

import com.frankxie.mapper.FitnessRecordMapper;
import com.frankxie.pojo.FitnessRecord;
import com.frankxie.service.FitnessRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 健身记录服务实现类
 * 处理会员体测数据的增删改查，帮助追踪健身效果变化趋势
 */
@Service
public class FitnessRecordServiceImpl implements FitnessRecordService {

    private static final Logger logger = LoggerFactory.getLogger(FitnessRecordServiceImpl.class);

    @Autowired
    private FitnessRecordMapper fitnessRecordMapper;

    @Override
    public boolean addRecord(FitnessRecord record) {
        try {
            int rows = fitnessRecordMapper.insert(record);
            logger.info("添加健身记录成功，会员: {}, 日期: {}", record.getMemberAccount(), record.getRecordDate());
            return rows > 0;
        } catch (Exception e) {
            logger.error("添加健身记录失败", e);
            return false;
        }
    }

    @Override
    public boolean updateRecord(FitnessRecord record) {
        try {
            int rows = fitnessRecordMapper.update(record);
            logger.info("更新健身记录成功，ID: {}", record.getRecordId());
            return rows > 0;
        } catch (Exception e) {
            logger.error("更新健身记录失败", e);
            return false;
        }
    }

    @Override
    public boolean deleteRecord(Integer recordId) {
        try {
            int rows = fitnessRecordMapper.deleteById(recordId);
            logger.info("删除健身记录成功，ID: {}", recordId);
            return rows > 0;
        } catch (Exception e) {
            logger.error("删除健身记录失败，ID: {}", recordId, e);
            return false;
        }
    }

    @Override
    public List<FitnessRecord> findByMemberAccount(String memberAccount) {
        try {
            List<FitnessRecord> list = fitnessRecordMapper.findByMemberAccount(memberAccount);
            return list != null ? list : Collections.emptyList();
        } catch (Exception e) {
            logger.error("查询健身记录失败，会员: {}", memberAccount, e);
            return Collections.emptyList();
        }
    }

    @Override
    public FitnessRecord findById(Integer recordId) {
        return fitnessRecordMapper.findById(recordId);
    }

    @Override
    public List<FitnessRecord> findLatestRecordOfAllMembers() {
        try {
            return fitnessRecordMapper.findLatestRecordOfAllMembers();
        } catch (Exception e) {
            logger.error("查询所有会员最新健身记录失败", e);
            return Collections.emptyList();
        }
    }
}
