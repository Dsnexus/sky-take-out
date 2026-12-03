package com.sky.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;

@Data
public class PasswordEditDTO implements Serializable {

    //员工id
    private Long empId;

    //旧密码
    @NotBlank(message = "旧密码不能为空")
    private String oldPassword;

    //新密码
    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 20, message = "新密码长度需在6-20位之间")
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "密码只能包含数字或字母")
    private String newPassword;

}
