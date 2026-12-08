package com.example.traveljava.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 入门版用户服务：用户数据存在内存 Map 里，后端重启就清空
 * 后续升级：换成 MySQL + MyBatis，把 Map 操作改成 SQL 即可，接口不用动
 */
@Service
public class UserService {

    // key=用户名 value=密码
    private final Map<String, String> users = new ConcurrentHashMap<>();

    /**
     * 注册：用户名已被占用返回 false
     */
    public boolean register(String username, String password) {
        // putIfAbsent：不存在才放入，存在返回旧值，天然防重复注册
        return users.putIfAbsent(username, password) == null;
    }

    /**
     * 登录：用户名存在且密码一致才算成功
     */
    public boolean login(String username, String password) {
        return password.equals(users.get(username));
    }
}
