package com.chaoyi.test_w2_9_20.servcie.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chaoyi.test_w2_9_20.dto.UserPageDTO;
import com.chaoyi.test_w2_9_20.exception.BusinessException;
import com.chaoyi.test_w2_9_20.mapper.UserMapper;
import com.chaoyi.test_w2_9_20.pojo_enity.User;
import com.chaoyi.test_w2_9_20.servcie.UserService;
import com.chaoyi.test_w2_9_20.utils.JwtUtil;
import com.chaoyi.test_w2_9_20.utils.Md5Util;
import com.chaoyi.test_w2_9_20.utils.ThreadLocalUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;

    @Override
    public void register(String username, String password) {
        User byUsername = userMapper.findByUsername(username);
        if (byUsername != null) {
            throw new BusinessException(409 , "用户名已存在");
        }
        String md5Password = Md5Util.getMD5String(password);
        try {
            userMapper.register(username, md5Password);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(409, "用户名已存在");
        }
    }

    @Override
    public String login(String username, String password) {
        User user = userMapper.findByUsername(username);
        String md5Password = Md5Util.getMD5String(password);
        if (user == null || !md5Password.equals(user.getPassword())) {
            throw new BusinessException(401 , "用户名或密码错误");
        }

            Map<String, Object> claims = new HashMap<>();
            claims.put("username", user.getUsername());
            claims.put("userId", user.getId());
            String token = JwtUtil.genToken(claims);
            return token;
        }

    @Override
    public User getCurrentUser() {
        // 1. 从 ThreadLocal 取出当前登录用户信息
        Map<String, Object> claims = ThreadLocalUtil.get();
        Integer userId = (Integer) claims.get("userId");

        // 2. 根据 userId 查询用户
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(401  , "用户不存在");
        }

        // 3. 隐藏密码，不返回给前端
        user.setPassword(null);
        return user;
    }

    @Override
    public IPage<User> pageUsers(UserPageDTO dto) {
        Page<User> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        // Page<User>	具体分页对象，User 表示装的是用户数据
        // new Page<>(...)	构造，<> 是钻石运算符，自动推断类型
        // dto.getPageNum()	    从 DTO 取页码（比如 1）
        // dto.getPageSize()	从 DTO 取每页条数（比如 2）

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        // LambdaQueryWrapper	查询条件构造器，支持方法引用
        //      <User>	指定操作的表对应实体
        // new ...<>()	创建空条件
        if (dto.getUsername() != null && !dto.getUsername().isBlank()) {
            wrapper.like(User::getUsername, dto.getUsername());
        }
        //        dto.getUsername() != null	判空（防止 NPE）
        //        !dto.getUsername().isBlank()	判空格（"" 和 " " 都算空）
        //        wrapper.like(...)	生成 WHERE username LIKE '%值%'
        //        User::getUsername	方法引用，指向 username 字段
        //        dto.getUsername()	模糊匹配的值
        // 为什么用 if 包起来？
        // username 是可选参数 ,不传就不加条件 ,如果不用 if，会生成 WHERE username LIKE '%null%'，结果永远为空
        //like 生成的 SQL： WHERE username LIKE '%chao%'
        wrapper.orderByDesc(User::getId);
        // 生成的 SQL：ORDER BY id DESC。新用户在前，符合常见需求

        IPage<User> result = userMapper.selectPage(page, wrapper);
        //        userMapper.selectPage(...)	调用 BaseMapper 的分页方法
        //        page	告诉 MP "我要第 1 页 2 条"
        //        wrapper	查询条件
        //        IPage<User> result	接收结果

        result.getRecords().forEach(u -> u.setPassword(null));
        //        result.getRecords()	取当前页数据（List<User>）
        //        .forEach(...)	遍历每个元素
        //        u -> u.setPassword(null)	Lambda，把每个用户的密码置空
        return result;
    }

}
