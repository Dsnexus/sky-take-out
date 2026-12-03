package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.PasswordConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.dto.PasswordEditDTO;
import com.sky.entity.Employee;
import com.sky.exception.AccountLockedException;
import com.sky.exception.AccountNotFoundException;
import com.sky.exception.PasswordEditFailedException;
import com.sky.exception.PasswordErrorException;
import com.sky.mapper.EmployeeMapper;
import com.sky.result.PageResult;
import com.sky.service.EmployeeService;
import com.sky.utils.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeServiceImpl.class);
    @Autowired
    private EmployeeMapper employeeMapper;

    /**
     * 员工登录
     *
     * @param employeeLoginDTO
     * @return
     */
    public Employee login(EmployeeLoginDTO employeeLoginDTO) {
        String username = employeeLoginDTO.getUsername();
        String password = employeeLoginDTO.getPassword();

        //1、根据用户名查询数据库中的数据
        Employee employee = employeeMapper.getByUsername(username);

        //2、处理各种异常情况（用户名不存在、密码不对、账号被锁定）
        if (employee == null) {
            //账号不存在
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }
        // 校验密码（BCrypt，兼容历史 MD5）
        if (!PasswordUtil.matches(password, employee.getPassword())) {
            //密码错误
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        // 历史 MD5 密文登录成功后自动升级为 BCrypt
        if (PasswordUtil.needsUpgrade(employee.getPassword())) {
            Employee upgrade = Employee.builder()
                    .id(employee.getId())
                    .password(PasswordUtil.encode(password))
                    .build();
            employeeMapper.update(upgrade);
            employee.setPassword(upgrade.getPassword());
        }

        if (employee.getStatus() == StatusConstant.DISABLE) {
            //账号被锁定
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        //3、返回实体对象
        return employee;
    }

    /*
     *  用户注册
     * */
    @Override
    public void save(EmployeeDTO employeeDTO) {
        Employee employee = new Employee();
        BeanUtils.copyProperties(employeeDTO, employee);
        employee.setStatus(StatusConstant.ENABLE);
        employee.setPassword(PasswordUtil.encode(PasswordConstant.DEFAULT_PASSWORD));
       // employee.setCreateTime(LocalDateTime.now());
       // employee.setUpdateTime(LocalDateTime.now());
       // employee.setCreateUser(BaseContext.getCurrentId());
       // employee.setUpdateUser(BaseContext.getCurrentId());
        employeeMapper.insert(employee);


    }

    @Override
    public PageResult pageQuery(EmployeePageQueryDTO employeePageQueryDTO) {
        PageHelper.startPage(employeePageQueryDTO.getPage(), employeePageQueryDTO.getPageSize());
        Page<Employee> page = employeeMapper.pageQuery(employeePageQueryDTO);
        Long total = page.getTotal();
        List<Employee> records = page.getResult();
        return new PageResult(total, records);
    }

    //账号锁定与启用
    @Override
    public void updateStatus(Long id, Integer status) {
        Employee employee = Employee.builder()
                .id(id)
                .status(status)
                .build();
        employeeMapper.update(employee);


    }

    @Override
    public Employee ListById(Long id) {

        Employee employee = employeeMapper.ListById(id);
        return employee;
    }

    @Override
    public void updateByUser(EmployeeDTO employeeDTO) {
        log.info("进行修改操作时前端传来的数据{}", employeeDTO);
        Employee employee = new Employee();
        log.info("编辑员工信息{}", employeeDTO);
        BeanUtils.copyProperties(employeeDTO, employee);
       // employee.setUpdateTime(LocalDateTime.now());
        //employee.setUpdateUser(BaseContext.getCurrentId());
        employeeMapper.update(employee);
    }


    //修改密码
    @Override
    public void editPassword(PasswordEditDTO passwordEditDTO) {
        //先获取当前用户查询当前用户是否存在
        Employee employee = employeeMapper.ListById(BaseContext.getCurrentId());
        log.info("查询密码{}", employee);
        if (employee == null) {
            throw    new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }
//判断旧密码输入是否正确
        if (!PasswordUtil.matches(passwordEditDTO.getOldPassword(), employee.getPassword())) {
            throw new PasswordErrorException(MessageConstant.PASSWORD_NOTEQUALS);
        }
        String newPassword = passwordEditDTO.getNewPassword();
        //判断新密码长度
        if (  newPassword == null ||newPassword.length() < 6|| newPassword.length() > 20) {
            throw  new PasswordEditFailedException(MessageConstant.PASSWORD_NOTEQUALS);
        }
        //判断新密码是否有大小写
        if (!newPassword.matches("^[a-zA-Z0-9]+$")) {
            throw new PasswordEditFailedException(MessageConstant.PASSWORD_Number_CHAR);
        }
// 判断新密码和旧密码是否相同
        if (newPassword.equals(passwordEditDTO.getOldPassword())) {
            throw new PasswordEditFailedException(MessageConstant.PASSWORD_NEW_OLD);
        }

        employee.setPassword(PasswordUtil.encode(newPassword));
        employee.setUpdateTime(LocalDateTime.now());
        employee.setUpdateUser(BaseContext.getCurrentId());
        employeeMapper.update(employee);
    }

}
