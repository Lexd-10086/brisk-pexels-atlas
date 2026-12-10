package com.imghub.exception;

import com.imghub.dto.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 统一异常出口。
 *
 * 说明：响应体仍是 {code,msg,data}，但 HTTP 状态码与 code 保持一致，
 * 这样浏览器、网关、监控都能正确识别失败，而不是"HTTP 200 但内容是错误"。
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    private static ResponseEntity<R<?>> fail(HttpStatus status, String msg) {
        R<?> body = new R<>();
        body.setCode(status.value());
        body.setMsg(msg);
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<R<?>> handleNotFound(NoResourceFoundException e) {
        // 访问不存在的接口只记一行，别再打整段堆栈
        log.warn("接口不存在: {}", e.getResourcePath());
        return fail(HttpStatus.NOT_FOUND, "接口不存在");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<R<?>> handleAccessDenied(AccessDeniedException e) {
        return fail(HttpStatus.FORBIDDEN, "没有权限执行该操作");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<R<?>> handleBadRequest(HttpMessageNotReadableException e) {
        log.warn("请求体解析失败: {}", e.getMessage());
        return fail(HttpStatus.BAD_REQUEST, "请求参数格式不正确");
    }

    /** 业务校验失败（密码错误、重复注册、分类下还有图片等） */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<R<?>> handleIllegalArgument(IllegalArgumentException e) {
        log.info("业务校验失败: {}", e.getMessage());
        return fail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<R<?>> handleRuntimeException(RuntimeException e) {
        log.warn("运行时异常: {}", e.getMessage());
        return fail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<R<?>> handleException(Exception e) {
        log.error("Unexpected error: {}", e.getMessage(), e);
        return fail(HttpStatus.INTERNAL_SERVER_ERROR, "服务器内部错误");
    }
}