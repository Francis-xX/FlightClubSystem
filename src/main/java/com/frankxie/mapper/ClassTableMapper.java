package com.frankxie.mapper;

import com.frankxie.pojo.ClassTable;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


@Mapper
public interface ClassTableMapper {


    List<ClassTable> findAll();


    int deleteClassByClassId(Integer classId);

    int insertClass(ClassTable classTable);

    int updateClass(ClassTable classTable);

    ClassTable selectByClassId(Integer classId);

    int deleteOrderByClassId(Integer classId);

    int updateClassId(Integer oldId, Integer newId);

    int updateClassOrderClassId(Integer oldId, Integer newId);
}
