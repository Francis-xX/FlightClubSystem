package com.frankxie.service;

import com.frankxie.pojo.ClassTable;

import java.util.List;

/**
 * 课程服务接口
 * 提供课程的增删改查及课程ID变更操作
 */
public interface ClassTableService {

    /** 查询所有课程 */
    List<ClassTable> findAll();

    /** 根据ID删除课程 */
    Boolean deleteClassByClassId(Integer classId);

    /** 添加课程 */
    Boolean insertClass(ClassTable classTable);

    /** 根据ID查询课程 */
    ClassTable selectByClassId(Integer classId);

    /** 根据课程ID删除相关的报名记录 */
    Boolean deleteOrderByClassId(Integer classId);

    /** 修改课程信息 */
    Boolean updateClass(ClassTable classTable);

    /** 修改课程ID（主键） */
    Boolean updateClassId(Integer oldId, Integer newId);

}
