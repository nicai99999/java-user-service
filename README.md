# Java 用户管理服务

基于 Spring Boot 3 + MyBatis-Plus + MySQL 的用户管理后端，提供注册、登录、JWT 鉴权、分页查询 4 个接口。

## 技术栈

- Java 17
- Spring Boot 3.5.4
- MyBatis-Plus 3.5.7
- MySQL 8
- java-jwt 4.4.0
- Lombok
- JUnit 5 + MockMvc

## 功能

- 用户注册：参数校验、用户名唯一性检查、密码 MD5 存储（学习用）
- 用户登录：校验密码并签发 JWT，有效期 12 小时
- 登录态校验：`LoginInterceptor` 拦截受保护接口，支持 `Bearer` token
- 分页查询：支持按用户名模糊查询，默认每页 10 条，最大 100 条
- 统一返回：`Result<T>` + 全局异常处理，区分 400/401/409/500

## 接口

| 方法 | 路径 | 鉴权 | 请求 | 成功 | 常见错误 |
|---|---|---|---|---|---|
| POST | `/user/register` | 否 | `{"username","password"}` | 200 `{"code":200,"message":"注册成功"}` | 400 参数错；409 用户名已存在 |
| POST | `/user/login` | 否 | `{"username","password"}` | 200，`data` 为 token | 400 参数错；401 用户名或密码错误 |
| GET | `/user/info` | 是 | `Authorization: Bearer <token>` | 200 用户信息（password=null） | 401 未登录/token 无效 |
| GET | `/user/page` | 是 | `?pageNum=1&pageSize=10&username=可选` | 200 `records/total/size/current/pages` | 400 参数错；401 未登录 |

## 运行

### 1. 初始化数据库

执行 [`schema.sql`](src/main/resources/db/schema.sql)。

### 2. 配置

修改 `src/main/resources/application.yml` 的 `url`、`username`、`password`。不要提交真实密钥。

### 3. 启动

```bash
mvn spring-boot:run
```

启动后访问 http://localhost:8080。

## 测试

```bash
mvn test
```

`UserControllerTest` 包含 3 个接口测试：注册成功、重复注册、登录密码错误。

## 认证说明

登录成功后返回 `data` 中的 JWT，后续请求需要带：

```http
Authorization: Bearer <token>
```

token 有效期 12 小时。未登录或 token 无效返回 401 + JSON。

## 已知问题与后续

- 密码使用 MD5，生产应换成 BCrypt。
- JWT 密钥目前硬编码，后续移入配置或环境变量。
- 暂无 refresh token。