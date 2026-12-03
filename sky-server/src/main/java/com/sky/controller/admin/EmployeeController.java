package com.sky.controller.admin;

import com.sky.constant.JwtClaimsConstant;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.dto.PasswordEditDTO;
import com.sky.entity.Employee;
import com.sky.properties.JwtProperties;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.EmployeeService;
import com.sky.utils.JwtUtil;
import com.sky.vo.EmployeeLoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * 员工管理
 */
@RestController
@RequestMapping("/admin/employee")
@Slf4j
@Api(tags = "员工管理")
@Validated
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private JwtProperties jwtProperties;

    /**
     * 登录
     *
     * @param employeeLoginDTO
     * @return
     */
    @PostMapping("/login")
    public Result<EmployeeLoginVO> login(@Valid @RequestBody EmployeeLoginDTO employeeLoginDTO) {
        log.info("员工登录：{}", employeeLoginDTO);

        Employee employee = employeeService.login(employeeLoginDTO);

        //登录成功后，生成jwt令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.EMP_ID, employee.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims);

        EmployeeLoginVO employeeLoginVO = EmployeeLoginVO.builder()
                .id(employee.getId())
                .userName(employee.getUsername())
                .name(employee.getName())
                .token(token)
                .build();

        return Result.success(employeeLoginVO);
    }

    /**
     * 退出
     *
     * @return
     */
    @PostMapping("/logout")
    public Result<String> logout() {
        return Result.success();
    }

    /*
    *注册
    * */
    @PostMapping
    public Result save(@Valid @RequestBody EmployeeDTO employeeDTO){
        log.info("用户注册信息{}",employeeDTO);

        employeeService.save(employeeDTO);

        return Result.success();
    }

    //分页查询
    @GetMapping("/page")
    public Result<PageResult> page(EmployeePageQueryDTO employeePageQueryDTO){
        log.info("员工分页查询信息{}",employeePageQueryDTO);
        PageResult result= employeeService.pageQuery(employeePageQueryDTO);
        return   Result.success(result);
    }


    //账号的启用或者停止

    @PostMapping("/status/{status}")
    public Result updateStatus(@RequestParam Long id ,@PathVariable Integer status){

         employeeService.updateStatus(id, status);
        return Result.success();
    }

//根据员工id查询
@GetMapping("/{id}")
public Result<Employee>  ListById (@PathVariable Long id ){

    Employee employee = employeeService.ListById(id);
    log.error("员工信息查询完之后返回给前端的信息{}",employee);
    return Result.success(employee);
}
//修改员工
    @PutMapping
    public Result  updateByUser(@Valid @RequestBody EmployeeDTO employeeDTO){

        employeeService.updateByUser(employeeDTO);

        return Result.success();
    }


    //修改密码
    @PutMapping("/editPassword")
    public Result  editPassword(@Valid @RequestBody PasswordEditDTO passwordEditDTO){

        employeeService.editPassword(passwordEditDTO);

        return Result.success();
    }





}
