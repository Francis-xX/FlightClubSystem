package com.frankxie.mapper;

import com.frankxie.pojo.Equipment;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


@Mapper
public interface EquipmentMapper {


    List<Equipment> findAll();


    int deleteByEquipmentId(Integer equipmentId);


    int insertEquipment(Equipment equipment);


    int updateEquipmentByEquipmentId(Equipment equipment);


    Equipment selectByEquipmentId(Integer equipmentId);

    Integer selectTotalCount();

    int updateEquipmentId(Integer oldId, Integer newId);
}
