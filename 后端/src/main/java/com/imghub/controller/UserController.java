package com.imghub.controller;

import com.imghub.dto.LoginDTO;
import com.imghub.dto.R;
import com.imghub.dto.RegisterDTO;
import com.imghub.entity.User;
import com.imghub.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public R<?> register(@RequestBody RegisterDTO dto) {
        return R.ok(userService.register(dto));
    }

    @PostMapping("/login")
    public R<?> login(@RequestBody LoginDTO dto) {
        return R.ok(userService.login(dto));
    }

    /** 当前登录用户信息（前端刷新页面后靠它恢复登录态） */
    @GetMapping("/me")
    public R<?> me(Authentication authentication) {
        User user = userService.getByUsername(authentication.getName());
        if (user == null) {
            return R.unauthorized();
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            return R.fail("账号已被禁用");
        }
        return R.ok(user);
    }

    @PutMapping("/password")
    public R<?> changePassword(@RequestBody Map<String, String> body, Authentication authentication) {
        userService.changePassword(authentication.getName(), body.get("oldPassword"), body.get("newPassword"));
        return R.ok();
    }
}