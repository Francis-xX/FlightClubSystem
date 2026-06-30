package com.frankxie.mapper;

import com.frankxie.pojo.ClassOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ClassOrderMapper {


    List<ClassOrder> findAll();


    int insertClassOrder(ClassOrder classOrder);


    List<ClassOrder> selectClassOrderByMemberAccount(String memberAccount);


    int deleteByClassOrderId(Integer classOrderId);


    ClassOrder selectMemberByClassIdAndMemberAccount(@Param("classId") Integer classId,
            @Param("memberAccount") String memberAccount);


    List<ClassOrder> selectMemberOrderList(Integer classId);


    ClassOrder selectByClassOrderId(Integer classOrderId);


    int updateStatus(ClassOrder classOrder);


    List<ClassOrder> selectClassOrdersWithReviewByMemberAccount(String memberAccount);
}
