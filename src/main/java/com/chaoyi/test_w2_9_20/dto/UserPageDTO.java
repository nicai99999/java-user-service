package com.chaoyi.test_w2_9_20.dto;

import jakarta.validation.constraints.Min;
//导入 @Min 注解。这是 Jakarta Validation（Spring Boot 3 用的校验规范）提供的，用来校验数字最小值。
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UserPageDTO {

    @Min(value = 1, message = "页码最小为1")
    //校验：值 < 1 时抛异常,校验失败时返回给前端的提示
    private Integer pageNum = 1;
    //int 默认值是 0,如果前端不传，字段就是 0,@Min(1) 会拦截，报"页码最小为1"

    @Min(value = 1, message = "每页至少1条")
    private Integer pageSize = 10;

    private String username;
    //可选字段，用于模糊查询。
}
