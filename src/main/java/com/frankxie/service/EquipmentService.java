package com.frankxie.service;

import com.frankxie.pojo.Equipment;

import java.util.List;

/**
 * 器材服务接口
 * 提供健身器材的增删改查操作
 */
public interface EquipmentService {

    /** 查询所有器材 */
    List<Equipment> findAll();

    /** 根据ID删除器材 */
    Boolean deleteByEquipmentId(Integer equipmentId);

    /** 添加器材 */
    Boolean insertEquipment(Equipment equipment);

    /** 根据ID修改器材信息 */
    Boolean updateEquipmentByEquipmentId(Equipment equipment);

    /** 根据ID查询器材 */
    List<Equipment> selectByEquipmentId(Integer equipmentId);

    /** 查询器材总数 */
    Integer selectTotalCount();

    /** 修改器材ID（主键） */
    Boolean updateEquipmentId(Integer oldId, Integer newId);

}
