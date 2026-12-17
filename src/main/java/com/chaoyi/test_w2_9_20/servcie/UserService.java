package com.chaoyi.test_w2_9_20.servcie;

import com.baomidou.mybatisplus.core.metadata.IPage;
//导入 IPage。这是分页结果的接口（不是实现类），用来作为返回值类型。
//接口暴露给外部，实现隐藏，这是工程规范
import com.chaoyi.test_w2_9_20.dto.UserPageDTO;
import com.chaoyi.test_w2_9_20.pojo_enity.User;

public interface UserService {
    public void register(String username, String password);

    String login(String username, String password);

    User getCurrentUser();

    IPage<User> pageUsers(UserPageDTO dto);
    //返回类型：IPage<User>，表示分页结果，里面装 User 对象，参数：分页参数
}
