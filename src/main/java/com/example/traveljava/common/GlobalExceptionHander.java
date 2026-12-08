package com.example.traveljava.common;

import com.example.traveljava.vo.Result;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
//拦截控制器中所有抛出的异常
public class GlobalExceptionHander {
    @ExceptionHandler(MethodArgumentNotValidException.class) //处理参数校验异常
    public Result<Void> handler(MethodArgumentNotValidException e){
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(","));
        return Result.fail(400,message);
    }
}
