package com.imghub.service;

import com.imghub.dto.LoginDTO;
import com.imghub.dto.PageResult;
import com.imghub.dto.RegisterDTO;
import com.imghub.entity.User;

import java.util.Map;

public interface UserService {

    /** 注册并直接返回登录态 */
    Map<String, Object> register(RegisterDTO dto);

    /** 登录 */
    Map<String, Object> login(LoginDTO dto);

    User getByUsername(String username);

    void recordDownload(String username);

    void changePassword(String username, String oldPassword, String newPassword);

    PageResult<User> pageUsers(String keyword, Integer status, int page, int size);

    void updateStatus(Long id, Integer status);

    void deleteUser(Long id);

    Map<String, Object> getUserStats();
}