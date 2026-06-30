package com.frankxie.mapper;

import com.frankxie.pojo.Employee;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


@Mapper
public interface EmployeeMapper {


    List<Employee> findAll();


    List<Employee> findCoachList();


    int deleteByEmployeeAccount(Integer employeeAccount);


    int insertEmployee(Employee employee);


    int updateEmployeeByEmployeeAccount(Employee employee);


    List<Employee> selectByEmployeeAccount(Integer employeeAccount);


    Integer selectTotalCount();

    int updateEmployeeAccount(Integer oldAccount, Integer newAccount);
}
