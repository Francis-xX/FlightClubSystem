package com.frankxie.controller.api;

import com.frankxie.common.Result;
import com.frankxie.pojo.FitnessRecord;
import com.frankxie.service.FitnessRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 会员健身数据记录 API
 */
@RestController
@RequestMapping("/api/fitness")
public class FitnessRecordApiController {

    private static final Logger logger = LoggerFactory.getLogger(FitnessRecordApiController.class);

    @Autowired
    private FitnessRecordService fitnessRecordService;

    /** 查询会员所有健身记录 */
    @GetMapping("/member/{memberAccount}")
    public Result<List<FitnessRecord>> getByMember(@PathVariable String memberAccount) {
        try {
            List<FitnessRecord> list = fitnessRecordService.findByMemberAccount(memberAccount);
            return Result.success(list);
        } catch (Exception e) {
            logger.error("查询健身记录失败", e);
            return Result.error("查询失败: " + e.getMessage());
        }
    }

    /** 查询所有会员最新一条健身记录（管理端） */
    @GetMapping("/latest-all")
    public Result<List<FitnessRecord>> getLatestAll() {
        try {
            List<FitnessRecord> list = fitnessRecordService.findLatestRecordOfAllMembers();
            return Result.success(list);
        } catch (Exception e) {
            logger.error("查询失败", e);
            return Result.error("查询失败");
        }
    }

    /** 添加健身记录 */
    @PostMapping
    public Result<Void> add(@RequestBody FitnessRecord record) {
        try {
            if (record.getMemberAccount() == null || record.getRecordDate() == null) {
                return Result.error("会员账号和记录日期不能为空");
            }
            boolean ok = fitnessRecordService.addRecord(record);
            return ok ? Result.success("记录添加成功") : Result.error("添加失败");
        } catch (Exception e) {
            logger.error("添加健身记录失败", e);
            return Result.error("添加失败: " + e.getMessage());
        }
    }

    /** 更新健身记录 */
    @PutMapping("/{recordId}")
    public Result<Void> update(@PathVariable Integer recordId, @RequestBody FitnessRecord record) {
        try {
            record.setRecordId(recordId);
            boolean ok = fitnessRecordService.updateRecord(record);
            return ok ? Result.success("更新成功") : Result.error("更新失败");
        } catch (Exception e) {
            logger.error("更新健身记录失败", e);
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    /** 删除健身记录 */
    @DeleteMapping("/{recordId}")
    public Result<Void> delete(@PathVariable Integer recordId) {
        try {
            boolean ok = fitnessRecordService.deleteRecord(recordId);
            return ok ? Result.success("删除成功") : Result.error("删除失败");
        } catch (Exception e) {
            logger.error("删除健身记录失败", e);
            return Result.error("删除失败: " + e.getMessage());
        }
    }
}
