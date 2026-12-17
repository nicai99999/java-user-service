package com.chaoyi.test_w2_9_20.dto;

import jakarta.validation.constraints.Pattern;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;

/**
 * 登录参数
 */
@Data
public class LoginDTO {

    @NotBlank(message = "用户名不能为空")
    @Pattern(regexp = "^[a-zA-Z0-9_]{4,16}$", message = "用户名格式不正确")
    private String username;

    @NotBlank(message = "用户名不能为空")
    @Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*\\d)[a-zA-Z0-9_]{6,18}$", message = "密码格式不正确")
    private String password;
}
