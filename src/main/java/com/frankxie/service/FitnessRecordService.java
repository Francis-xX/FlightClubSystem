package com.frankxie.service;

import com.frankxie.pojo.FitnessRecord;
import java.util.List;

/**
 * 健身记录服务接口
 * 提供会员体测数据的增删改查功能，用于追踪健身效果
 */
public interface FitnessRecordService {
    /** 新增健身记录 */
    boolean addRecord(FitnessRecord record);
    
    /** 更新健身记录 */
    boolean updateRecord(FitnessRecord record);
    
    /** 删除健身记录 */
    boolean deleteRecord(Integer recordId);
    
    /** 查询会员的所有健身记录 */
    List<FitnessRecord> findByMemberAccount(String memberAccount);
    
    /** 根据ID查询健身记录 */
    FitnessRecord findById(Integer recordId);
    
    /** 查询所有会员的最新一条健身记录（管理端用） */
    List<FitnessRecord> findLatestRecordOfAllMembers();
}
