package com.frankxie.mapper;

import com.frankxie.pojo.OperationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 操作日志 Mapper 接口
 * 负责操作日志的存储和查询，支持分页、条件过滤和批量删除
 */
@Mapper
@Repository
public interface OperationLogMapper {

    /** 插入一条操作日志 */
    int insert(OperationLog log);

    /** 查询全部日志（按时间倒序） */
    List<OperationLog> findAll();

    /** 分页查询 */
    List<OperationLog> findPage(@Param("offset") int offset, @Param("limit") int limit);

    /** 统计总数 */
    int countAll();

    /** 按模块/操作人/结果/日期范围过滤查询 */
    List<OperationLog> findByFilter(
            @Param("operator") String operator,
            @Param("module")   String module,
            @Param("result")   String result,
            @Param("startDate") String startDate,
            @Param("endDate")   String endDate,
            @Param("offset")   int offset,
            @Param("limit")    int limit);

    /** 按过滤条件统计总数 */
    int countByFilter(
            @Param("operator") String operator,
            @Param("module")   String module,
            @Param("result")   String result,
            @Param("startDate") String startDate,
            @Param("endDate")   String endDate);

    /** 删除指定ID的日志 */
    int deleteById(@Param("id") Long id);

    /** 清空全部日志 */
    int deleteAll();
}
