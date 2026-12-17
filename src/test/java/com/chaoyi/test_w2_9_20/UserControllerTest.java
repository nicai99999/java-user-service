package com.chaoyi.test_w2_9_20;

import com.chaoyi.test_w2_9_20.mapper.UserMapper;
import com.chaoyi.test_w2_9_20.pojo_enity.User;
import com.chaoyi.test_w2_9_20.servcie.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserService userService;

    private String uniqueUsername() {
        return "t" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    @Test
    void registerSuccess() throws Exception {
        String username = uniqueUsername();
        String body = "{\"username\":\"" + username + "\",\"password\":\"abc123\"}";

        mockMvc.perform(post("/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("注册成功"));

        User saved = userMapper.findByUsername(username);
        assertNotNull(saved);
    }

    // TODO 用例 2：重复注册 -> 409
    // 1. String username = uniqueUsername();
    // 2. userService.register(username, "abc123");
    // 3. POST /user/register 同一个 username/password
    // 4. andExpect(status().isConflict())
    //    andExpect(jsonPath("$.code").value(409))
    //    andExpect(jsonPath("$.message").value("用户名已存在"));
    @Test
    void registerDuplicate() throws Exception {
        String username = uniqueUsername();
        //生成全局唯一用户名，若用固定用户名，多次执行测试或与其他测试方法共享数据库时会相互污染。唯一用户名保证测试可重复执行，互不干扰
        String body = "{\"username\":\"" + username + "\",\"password\":\"abc123\"}";
        userService.register(username, "abc123");

        mockMvc.perform(post("/user/register")
                //：Spring 提供的测试工具，模拟浏览器发送 HTTP 请求，不需要真正启动 Tomcat 服务器
                        .contentType(MediaType.APPLICATION_JSON)
                //告诉服务端请求体是 JSON 格式
                        .content(body))
                //将前面拼好的 JSON 字符串作为请求体发送
                .andExpect(status().isConflict())
                //对响应进行断言
                //断言 HTTP 状态码为 409 Conflict
                .andExpect(jsonPath("$.code").value(409))
                //jsonPath("$.code")：用 JsonPath 语法解析响应 JSON
                //.value(409)：断言该字段的值等于 409
                .andExpect(jsonPath("$.message").value("用户名已存在"));

        User saved = userMapper.findByUsername(username);
        assertNotNull(saved);
    }

    // TODO 用例 3：登录密码错 -> 401
    // 1. String username = uniqueUsername();
    // 2. userService.register(username, "abc123");
    // 3. POST /user/login，password 换成 "wrong123"
    // 4. andExpect(status().isUnauthorized())
    //    andExpect(jsonPath("$.code").value(401))
    //    andExpect(jsonPath("$.message").value("用户名或密码错误"));
    @Test
    void loginPasswordWrong() throws Exception {
        String username = uniqueUsername();
        String body = "{\"username\":\"" + username + "\",\"password\":\"wrong123\"}";

        userService.register(username, "abc123");
        mockMvc.perform(post("/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.message").value("用户名或密码错误"));

        User saved = userMapper.findByUsername(username);
        assertNotNull(saved);
    }
}