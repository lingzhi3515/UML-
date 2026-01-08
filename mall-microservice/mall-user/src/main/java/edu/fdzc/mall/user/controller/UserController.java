package edu.fdzc.mall.user.controller;

import edu.fdzc.common.entity.Result;
import edu.fdzc.mall.user.entity.User;
import edu.fdzc.mall.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping("/login")
    public Result<User> login(@RequestParam String username, @RequestParam String password) {
        User user = userService.login(username, password);
        return user == null ? Result.error("用户名或者密码错误！") : Result.success(user);
    }
}