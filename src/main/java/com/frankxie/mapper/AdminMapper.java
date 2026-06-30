package com.frankxie.mapper;

import com.frankxie.pojo.Admin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


@Mapper
public interface AdminMapper {


    Admin selectByAccountAndPassword(Admin admin);


    Admin selectByAccount(@Param("adminAccount") String adminAccount);


    List<Admin> findAll();


    int insertAdmin(Admin admin);


    int updateAdmin(Admin admin);


    int deleteByAccount(String adminAccount);


    int incrementLoginFails(@Param("adminAccount") String adminAccount);


    int resetLoginFails(@Param("adminAccount") String adminAccount);


    int lockAccount(@Param("adminAccount") String adminAccount);


    int unlockAccount(@Param("adminAccount") String adminAccount);
}
