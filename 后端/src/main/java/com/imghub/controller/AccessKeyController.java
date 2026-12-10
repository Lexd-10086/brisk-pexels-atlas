package com.imghub.controller;

import com.imghub.dto.R;
import com.imghub.util.DailyKeyUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 后台入口的每日密钥。
 *
 * 前端在首页点 10 次 logo、再敲 "admin"，会调 /today 拿到今天的密钥；
 * 把密钥拼进首页地址（?key=XXXX）或直接贴进后台登录页，就能进后台。
 *
 * 注意：这个密钥是「藏起来」，不是「锁起来」——真正的门禁还是 JWT + 管理员密码。
 * 它防的是随手乱逛的人，不是防会看网络请求的人。
 */
@RestController
@RequestMapping("/api/access-key")
public class AccessKeyController {

    @Autowired
    private DailyKeyUtil dailyKey;

    /** 今天的密钥（含口径说明：几点失效） */
    @GetMapping("/today")
    public R<Map<String, Object>> today() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("key", dailyKey.todayKey());
        data.put("date", dailyKey.today());
        data.put("expireAt", dailyKey.expireAt().toString());
        return R.ok(data);
    }

    /** 校验一串密钥是否还算数 */
    @GetMapping("/verify")
    public R<Boolean> verify(@RequestParam(required = false) String key) {
        return R.ok(dailyKey.isValid(key));
    }

    /** 兼容旧版的 POST 校验 */
    @PostMapping("/verify")
    public R<Boolean> verifyPost(@RequestBody(required = false) Map<String, String> body) {
        return R.ok(dailyKey.isValid(body != null ? body.get("key") : null));
    }
}