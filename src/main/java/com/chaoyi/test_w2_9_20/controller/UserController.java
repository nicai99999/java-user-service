package com.chaoyi.test_w2_9_20.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chaoyi.test_w2_9_20.dto.LoginDTO;
import com.chaoyi.test_w2_9_20.dto.RegisterDTO;
import com.chaoyi.test_w2_9_20.dto.UserPageDTO;
import com.chaoyi.test_w2_9_20.pojo_enity.Result;
import com.chaoyi.test_w2_9_20.pojo_enity.User;
import com.chaoyi.test_w2_9_20.servcie.UserService;
import jakarta.validation.constraints.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;
    @PostMapping("/register")
    public Result<Void> register(@RequestBody @Validated RegisterDTO dto) {
        userService.register(dto.getUsername(), dto.getPassword());
        return Result.success("注册成功", null);
    }
    @PostMapping("/login")
    public Result<String> login(@RequestBody @Validated LoginDTO dto) {
        String token = userService.login(dto.getUsername(), dto.getPassword());
        return Result.success( "登陆成功",token);
    }
    @GetMapping("/info")
    public Result<User> getUserInfo() {
        User user = userService.getCurrentUser();
        return Result.success(user);
    }

    @GetMapping("/page")
    public Result<IPage<User>> pageUsers(@Validated @ModelAttribute UserPageDTO dto) {
        IPage<User> pageUsers = userService.pageUsers(dto);
        //调用 Service 拿结果。注意返回类型是 IPage，和接口一致。
        return Result.success(pageUsers);
    }
}
