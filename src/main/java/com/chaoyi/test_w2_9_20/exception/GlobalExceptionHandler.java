package com.chaoyi.test_w2_9_20.exception;

import com.chaoyi.test_w2_9_20.pojo_enity.Result;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

//    @ExceptionHandler(MethodArgumentNotValidException.class)
//    //参数校验失败，Spring 自带，不用自己定义
//    public Result<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
//        return Result.error(e.getBindingResult().getFieldError().getDefaultMessage());
//    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Void>> handleMethodArgumentNotValidException(
        MethodArgumentNotValidException e) {
    String message = e.getBindingResult().getAllErrors().get(0).getDefaultMessage();
    log.warn("参数校验失败: {}", message);
    return ResponseEntity.badRequest().body(Result.error(400, message));
}

    @ExceptionHandler(BindException.class)
    public ResponseEntity<Result<Void>> handleBindException(BindException e) {
        String message = e.getBindingResult().getAllErrors().get(0).getDefaultMessage();
        log.warn("参数绑定失败: {}", message);
        return ResponseEntity.badRequest().body(Result.error(400, message));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Result<Void>> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException e) {
        log.warn("请求体无法解析: {}", e.getMessage());
        return ResponseEntity.badRequest().body(Result.error(400, "请求体格式错误"));
        // 固定 400 的简写
        // 等价于
        // ResponseEntity.status(HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusinessException(BusinessException e) {
        // 方法返回一整个 HTTP 响应，body 类型是 Result<Void>
        HttpStatus status = HttpStatus.resolve(e.getCode());
        // 把 409/401/400 转成 HttpStatus 枚举；转不了返回 null
        if (status == null) {
            // 兜底，避免非法数字
            status = HttpStatus.BAD_REQUEST;
        }
        log.warn("业务异常: {}", e.getMessage());
        return ResponseEntity.status(status)
                // 设置 HTTP 状态码
                .body(Result.error(e.getCode(), e.getMessage()));
                // 返回 HTTP 响应体
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleException(Exception e) {
        log.error("未处理异常", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.error(500, "服务器错误"));
    }
}
