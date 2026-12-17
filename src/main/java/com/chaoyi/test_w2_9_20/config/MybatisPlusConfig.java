package com.chaoyi.test_w2_9_20.config;

import com.baomidou.mybatisplus.annotation.DbType;
//导入 DbType 枚举。它里面有很多数据库类型，比如 MYSQL、ORACLE、SQL_SERVER 等等。
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
//导入总拦截器。MP 的所有插件（分页、乐观锁、防全表更新等）都注册到这个"大盒子"里。
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
//导入分页插件本体。这就是那个"自动加 LIMIT + 算总数"的类。
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MybatisPlusConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 创建 MybatisPlusInterceptor 对象，这是 MP 提供的总拦截器,它内部维护一个 List<InnerInterceptor>,所有插件都往这个 list 里塞
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        // 把它塞进大盒子,创建分页插件对象,告诉它数据库是 MySQL
        return interceptor;
        //返回大盒子。Spring 拿到后注册到 MyBatis。
    }
}
