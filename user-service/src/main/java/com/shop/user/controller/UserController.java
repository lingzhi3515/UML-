package com.shop.user.controller;

import com.shop.user.dto.LoginDTO;
import com.shop.user.dto.UserVO;
import com.shop.user.entity.User;
import com.shop.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginDTO loginDTO) {
        // 调用服务层验证登录
        User user = userService.login(loginDTO.getUsername(), loginDTO.getPassword());

        if (user == null) {
            // 登录失败
            Map<String, Object> error = new HashMap<>();
            error.put("code", 400);
            error.put("message", "用户名或密码错误");
            error.put("data", null);
            return ResponseEntity.badRequest().body(error);
        }

        // 登录成功，返回用户信息
        UserVO userVO = new UserVO(user.getId(), user.getUsername(), user.getNickname());

        Map<String, Object> success = new HashMap<>();
        success.put("code", 200);
        success.put("message", "登录成功");
        success.put("data", userVO);

        return ResponseEntity.ok(success);
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getUser(@PathVariable Long id) {
        User user = userService.getUserById(id);

        if (user == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("code", 404);
            error.put("message", "用户不存在");
            error.put("data", null);
            return ResponseEntity.status(404).body(error);
        }

        // 移除密码，只返回必要信息
        user.setPassword(null);

        Map<String, Object> success = new HashMap<>();
        success.put("code", 200);
        success.put("message", "成功");
        success.put("data", user);

        return ResponseEntity.ok(success);
    }

    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("User Service is running!");
    }
}