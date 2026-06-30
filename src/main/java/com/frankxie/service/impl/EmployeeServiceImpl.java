package com.frankxie.service.impl;

import com.frankxie.mapper.EmployeeMapper;
import com.frankxie.pojo.Employee;
import com.frankxie.service.EmployeeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.List;

/**
 * 员工服务实现类
 * 处理员工/教练的增删改查业务逻辑，包含参数校验和日志记录
 */
@Service
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeServiceImpl.class);

    @Autowired
    private EmployeeMapper employeeMapper;

    /**
     * Retrieves all employees.
     *
     * @return a list of all Employee entities
     */
    @Override
    public List<Employee> findAll() {
        logger.info("Retrieving all employees");
        return employeeMapper.findAll();
    }

    @Override
    public List<Employee> findCoachList() {
        logger.info("Retrieving coach employees");
        return employeeMapper.findCoachList();
    }

    /**
     * Deletes an employee by their account ID.
     *
     * @param employeeAccount the account ID of the employee to delete
     * @return true if the deletion is successful, false otherwise
     * @throws IllegalArgumentException if the employee account ID is null
     */
    @Override
    public Boolean deleteByEmployeeAccount(Integer employeeAccount) {
        Assert.notNull(employeeAccount, "Employee account ID cannot be null");
        logger.info("Deleting employee with account ID: {}", employeeAccount);
        int affectedRows = employeeMapper.deleteByEmployeeAccount(employeeAccount);
        boolean result = affectedRows > 0;
        if (result) {
            logger.info("Employee deleted successfully with account ID: {}", employeeAccount);
        } else {
            logger.warn("Failed to delete employee with account ID: {}", employeeAccount);
        }
        return result;
    }

    /**
     * Inserts a new employee.
     *
     * @param employee the Employee object to insert
     * @return true if the insertion is successful, false otherwise
     * @throws IllegalArgumentException if the input Employee object is null
     */
    @Override
    public Boolean insertEmployee(Employee employee) {
        Assert.notNull(employee, "Employee object cannot be null");
        logger.info("Inserting new employee with account ID: {}", employee.getEmployeeAccount());
        int affectedRows = employeeMapper.insertEmployee(employee);
        boolean result = affectedRows > 0;
        if (result) {
            logger.info("Employee inserted successfully with account ID: {}", employee.getEmployeeAccount());
        } else {
            logger.warn("Failed to insert employee with account ID: {}", employee.getEmployeeAccount());
        }
        return result;
    }

    /**
     * Updates an employee by their account ID.
     *
     * @param employee the Employee object with updated information
     * @return true if the update is successful, false otherwise
     * @throws IllegalArgumentException if the input Employee object or its account
     *                                  ID is null
     */
    @Override
    public Boolean updateMemberByEmployeeAccount(Employee employee) {
        Assert.notNull(employee, "Employee object cannot be null");
        Assert.notNull(employee.getEmployeeAccount(), "Employee account ID cannot be null");
        logger.info("Updating employee with account ID: {}", employee.getEmployeeAccount());
        int affectedRows = employeeMapper.updateEmployeeByEmployeeAccount(employee);
        boolean result = affectedRows > 0;
        if (result) {
            logger.info("Employee updated successfully with account ID: {}", employee.getEmployeeAccount());
        } else {
            logger.warn("Failed to update employee with account ID: {}", employee.getEmployeeAccount());
        }
        return result;
    }

    /**
     * Retrieves employees by their account ID.
     *
     * @param employeeAccount the account ID of the employee to query
     * @return a list of Employee entities associated with the account ID
     * @throws IllegalArgumentException if the employee account ID is null
     */
    @Override
    public List<Employee> selectByEmployeeAccount(Integer employeeAccount) {
        Assert.notNull(employeeAccount, "Employee account ID cannot be null");
        logger.info("Retrieving employee with account ID: {}", employeeAccount);
        return employeeMapper.selectByEmployeeAccount(employeeAccount);
    }

    /**
     * Retrieves the total count of employees.
     *
     * @return the total number of employees
     */
    @Override
    public Integer selectTotalCount() {
        logger.info("Retrieving total count of employees");
        return employeeMapper.selectTotalCount();
    }

    /**
     * Updates an employee's account ID (primary key).
     *
     * @param oldAccount the current account ID
     * @param newAccount the new account ID
     * @return true if the update is successful, false otherwise
     * @throws IllegalArgumentException if either account ID is null
     */
    @Override
    public Boolean updateEmployeeAccount(Integer oldAccount, Integer newAccount) {
        Assert.notNull(oldAccount, "Old employee account ID cannot be null");
        Assert.notNull(newAccount, "New employee account ID cannot be null");
        logger.info("Updating employee account from {} to {}", oldAccount, newAccount);
        int affectedRows = employeeMapper.updateEmployeeAccount(oldAccount, newAccount);
        boolean result = affectedRows > 0;
        if (result) {
            logger.info("Employee account updated successfully from {} to {}", oldAccount, newAccount);
        } else {
            logger.warn("Failed to update employee account from {} to {}", oldAccount, newAccount);
        }
        return result;
    }
}
