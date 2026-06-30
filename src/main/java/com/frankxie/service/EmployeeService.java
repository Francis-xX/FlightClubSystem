package com.frankxie.service;

import com.frankxie.pojo.Employee;

import java.util.List;

/**
 * 员工服务接口
 * 提供员工/教练的增删改查等业务操作
 */
public interface EmployeeService {

    /** 查询所有员工 */
    List<Employee> findAll();

    /** 查询所有教练（岗位为教练的员工） */
    List<Employee> findCoachList();

    /** 根据员工账号删除员工 */
    Boolean deleteByEmployeeAccount(Integer employeeAccount);

    /** 添加新员工 */
    Boolean insertEmployee(Employee employee);

    /** 根据员工账号修改员工信息 */
    Boolean updateMemberByEmployeeAccount(Employee employee);

    /** 根据员工账号查询员工 */
    List<Employee> selectByEmployeeAccount(Integer employeeAccount);

    /** 查询员工总数 */
    Integer selectTotalCount();

    /** 修改员工账号（主键） */
    Boolean updateEmployeeAccount(Integer oldAccount, Integer newAccount);

}
