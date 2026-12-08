package com.example.traveljava.controller;

import com.example.traveljava.dto.LoginDTO;
import com.example.traveljava.service.UserService;
import com.example.traveljava.utils.JwtUtils;
import com.example.traveljava.vo.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final JwtUtils jwtUtils;

    /**
     * 注册：成功后直接签发 token（注册即登录，省一次登录请求）
     * data 里放的就是 token 字符串
     */
    @PostMapping("/register")
    public Result<String> register(@Valid @RequestBody LoginDTO loginDTO) {
        boolean ok = userService.register(loginDTO.getUsername(), loginDTO.getPassword());
        if (!ok) {
            return Result.fail(400, "用户名已存在");
        }
        return Result.ok(jwtUtils.generateToken(loginDTO.getUsername()));
    }

    /**
     * 登录：校验通过签发 token，data 里放 token 字符串
     */
    @PostMapping("/login")
    public Result<String> login(@Valid @RequestBody LoginDTO loginDTO) {
        boolean ok = userService.login(loginDTO.getUsername(), loginDTO.getPassword());
        if (!ok) {
            return Result.fail(400, "用户名或密码错误");
        }
        return Result.ok(jwtUtils.generateToken(loginDTO.getUsername()));
    }
}
