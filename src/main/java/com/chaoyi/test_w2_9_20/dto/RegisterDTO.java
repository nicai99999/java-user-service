package com.chaoyi.test_w2_9_20.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 注册参数
 */
@Data
public class RegisterDTO {

    /** 用户名：4-16位字母、数字、下划线 */
    @NotBlank(message = "用户名不能为空")
    @Pattern(regexp = "^[a-zA-Z0-9_]{4,16}$", message = "用户名格式不正确")
    private String username;

    /** 密码：6-18位，至少包含字母和数字 */
    @NotBlank(message = "密码不能为空")
    @Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*\\d)[a-zA-Z0-9_]{6,18}$", message = "密码格式不正确")
    private String password;
}