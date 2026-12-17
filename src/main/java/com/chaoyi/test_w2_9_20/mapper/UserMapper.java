package com.chaoyi.test_w2_9_20.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chaoyi.test_w2_9_20.pojo_enity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    //继承 MP 的通用 Mapper,泛型，指定操作的是 User 实体对应的表

    @Select("SELECT * FROM user WHERE username = #{username}")
    public User findByUsername(String username);

    @Insert("INSERT INTO user(username, password) VALUES(#{username}, #{password})")
    int register(@Param("username") String username, @Param("password") String password);

    @Select("SELECT * FROM user WHERE id = #{id}")
    User findById(Integer id);
}
