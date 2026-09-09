package com.sky.service;

import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.dto.PasswordEditDTO;
import com.sky.entity.Employee;
import com.sky.result.PageResult;
import com.sky.result.Result;

public interface EmployeeService {

    /**
     * 员工登录
     * @param employeeLoginDTO
     * @return
     */
    Employee login(EmployeeLoginDTO employeeLoginDTO);


    /**
     * 员工注册
     * @param employeeDTO
     * @return
     */
    void save(EmployeeDTO employeeDTO);

    /**
     * 列表查询
     * @param employeePageQueryDTO
     * @return
     */
    PageResult  pageQuery(EmployeePageQueryDTO employeePageQueryDTO);


    /**
     * 修改帐号状态
     * @param status
     * @return
     */
    void updateStatus(Long id, Integer status);

    /**
     * 查询用户信息回显
     * @param  id
     * @return Employee
     */
    Employee ListById(Long id);

    /**
     * 修改用户
     * @param  employeeDTO
     * @return Employee
     */
    void updateByUser(EmployeeDTO employeeDTO);

    /**
     * 修改密码
     * @param passwordEditDTO
     */
    void editPassword(PasswordEditDTO passwordEditDTO);
}
