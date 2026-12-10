package com.imghub.service;

import com.imghub.dto.LoginDTO;
import java.util.Map;

public interface AdminService {
    Map<String, Object> login(LoginDTO loginDTO);

    /** 用首页的每日密钥直接换后台 token */
    Map<String, Object> loginByKey(String key);

    Map<String, Object> getStats();
}
